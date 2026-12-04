package com.mora.backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mora.backend.client.AiServiceClient;
import com.mora.backend.model.dto.response.DocumentOutline;
import com.mora.backend.model.dto.response.DocumentOutline.Item;
import com.mora.backend.model.dto.response.DocumentOutline.Source;
import com.mora.backend.model.dto.response.DocumentOutline.Status;
import com.mora.backend.model.entity.Document;
import com.mora.backend.model.entity.DocumentPage;
import com.mora.backend.model.entity.DocumentStatus;
import com.mora.backend.repository.DocumentRepository;
import com.mora.backend.repository.DocumentPageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.text.Normalizer;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentOutlineService {
    static final int PENDING_MINUTES = 15;
    private static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s+(.+?)\\s*#*$");
    private static final int MAX_BOOKMARKS = 1000;
    private static final int MAX_BOOKMARK_DEPTH = 12;
    private final DocumentRepository documents;
    private final DocumentPageRepository documentPages;
    private final AiServiceClient ai;
    private final ObjectMapper mapper = new ObjectMapper();

    public void generate(Long id, Long spaceId, byte[] pdf) {
        generate(id, spaceId, pdf, null);
    }

    void generate(Long id, Long spaceId, byte[] pdf, LocalDateTime requestedAt) {
        Status status;
        String json = null;
        try {
            var outline = build(id, spaceId, pdf);
            status = outline.status();
            if (status == Status.READY) json = mapper.writeValueAsString(outline);
        } catch (Exception error) {
            log.warn("Could not generate outline for PDF {}", id, error);
            status = Status.FAILED;
        }
        if (requestedAt == null) {
            documents.finishOutline(id, Status.PENDING, status, json);
        } else {
            documents.finishRequestedOutline(id, DocumentStatus.READY, Status.PENDING, status, json, requestedAt);
        }
    }

    public DocumentOutline read(Document document) {
        var status = document.getStatus() == DocumentStatus.FAILED ? Status.UNAVAILABLE : document.getOutlineStatus();
        if (status == Status.READY) {
            try {
                return mapper.readValue(document.getOutlineJson(), DocumentOutline.class);
            } catch (Exception error) {
                log.warn("Could not read outline for PDF {}", document.getId(), error);
                status = Status.FAILED;
            }
        } else if (status == Status.PENDING && pendingSince(document) != null
                && pendingSince(document).isBefore(LocalDateTime.now().minusMinutes(PENDING_MINUTES))) {
            status = Status.FAILED;
        }
        return new DocumentOutline(status == null ? Status.UNAVAILABLE : status, null, List.of());
    }

    private LocalDateTime pendingSince(Document document) {
        return document.getOutlineRequestedAt() == null ? document.getUpdatedAt() : document.getOutlineRequestedAt();
    }

    private DocumentOutline build(Long id, Long spaceId, byte[] pdf) {
        var items = bookmarks(pdf);
        if (!items.isEmpty()) return new DocumentOutline(Status.READY, Source.BOOKMARK, items);
        var ordered = documentPages.findByDocumentIdOrderByPageNumberAsc(id);
        if (ordered.stream().noneMatch(page -> page.getText() != null && !page.getText().isBlank())) {
            return new DocumentOutline(Status.UNAVAILABLE, null, List.of());
        }
        try {
            items = ai.generateOutline(id, spaceId, ordered);
            if (items.isEmpty() || !validOutline(items, ordered)) {
                throw new IllegalStateException("Invalid AI outline");
            }
        } catch (RuntimeException error) {
            items = headings(ordered);
            if (items.isEmpty()) throw error;
            return new DocumentOutline(Status.READY, Source.HEADING, items);
        }
        return new DocumentOutline(Status.READY, Source.AI, items);
    }

    private boolean validOutline(List<Item> items, List<DocumentPage> pages) {
        var allowed = new HashSet<Integer>();
        pages.forEach(page -> allowed.add(page.getPageNumber()));
        int previousPage = 0, previousLevel = 0;
        for (Item item : items) {
            if (item == null || item.title() == null || !usableTitle(item.title())
                    || !allowed.contains(item.pageNumber()) || item.pageNumber() < previousPage
                    || item.level() < 1 || item.level() > Math.min(3, previousLevel + 1)) return false;
            previousPage = item.pageNumber();
            previousLevel = item.level();
        }
        return true;
    }

    private static boolean usableTitle(String title) {
        return title.codePoints().anyMatch(Character::isLetter)
                && !title.toLowerCase(Locale.ROOT).startsWith("copyright")
                && !title.stripLeading().startsWith("©");
    }

    private List<Item> bookmarks(byte[] pdf) {
        if (pdf == null) return List.of();
        try (var document = Loader.loadPDF(pdf)) {
            var outline = document.getDocumentCatalog().getDocumentOutline();
            if (outline == null) return List.of();
            var items = new ArrayList<Item>();
            Set<COSDictionary> seen = Collections.newSetFromMap(new IdentityHashMap<>());
            visit(document, outline.getFirstChild(), 1, 1, seen, items);
            return items;
        } catch (IOException | RuntimeException error) {
            log.debug("Could not extract native PDF bookmarks", error);
            return List.of();
        }
    }

    private void visit(PDDocument document, PDOutlineItem first, int level, int depth,
                       Set<COSDictionary> seen, List<Item> items) {
        if (depth > MAX_BOOKMARK_DEPTH) return;
        for (var node = first; node != null && seen.size() < MAX_BOOKMARKS
                && seen.add(node.getCOSObject()); node = node.getNextSibling()) {
            String title = node.getTitle();
            int page = 0;
            try {
                var destination = node.findDestinationPage(document);
                if (destination != null) page = document.getPages().indexOf(destination) + 1;
            } catch (IOException | RuntimeException error) {
                log.debug("Skipping invalid PDF bookmark destination");
            }
            boolean valid = title != null && !title.isBlank() && page > 0;
            if (valid) items.add(new Item(title.strip(), page, level));
            visit(document, node.getFirstChild(), valid ? level + 1 : level, depth + 1, seen, items);
        }
    }

    private List<Item> headings(List<DocumentPage> pages) {
        record Heading(String title, int page, int depth) {}
        var headings = new ArrayList<Heading>();
        for (var page : pages) {
            if (page.getText() == null) continue;
            for (String line : page.getText().lines().toList()) {
                var match = HEADING.matcher(line.strip());
                if (match.matches() && usableTitle(match.group(2)) && match.group(2).length() <= 160) {
                    headings.add(new Heading(match.group(2).strip(), page.getPageNumber(), match.group(1).length()));
                }
            }
        }
        if (headings.isEmpty()) return List.of();
        long covered = headings.stream().map(Heading::page).distinct().count();
        if (covered < (pages.size() + 1) / 2) return List.of();
        int band = Math.max(1, (pages.size() + 2) / 3);
        if (headings.getFirst().page() > pages.get(band - 1).getPageNumber()
                || headings.getLast().page() < pages.get(pages.size() - band).getPageNumber()) {
            return List.of();
        }
        int topDepth = headings.stream().mapToInt(Heading::depth).min().orElse(1);
        var items = new ArrayList<Item>();
        var parents = new ArrayList<String>();
        var seen = new HashSet<List<String>>();
        List<String> emittedParents = List.of();
        for (var heading : headings) {
            int level = Math.min(3, Math.min(heading.depth() - topDepth + 1, parents.size() + 1));
            parents.subList(level - 1, parents.size()).clear();
            String titleKey = Normalizer.normalize(heading.title(), Normalizer.Form.NFC)
                    .toLowerCase(Locale.ROOT).replaceFirst("^\\d+(?:\\.\\d+)*\\.?\\s+", "")
                    .replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
            parents.add(titleKey);
            var path = List.copyOf(parents);
            if (seen.add(path) && emittedParents.size() >= level - 1
                    && emittedParents.subList(0, level - 1).equals(path.subList(0, level - 1))) {
                items.add(new Item(heading.title(), heading.page(), level));
                emittedParents = path;
            }
        }
        return validOutline(items, pages) ? items : List.of();
    }
}
