package com.mora.backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mora.backend.client.AiServiceClient;
import com.mora.backend.exception.AppException;
import com.mora.backend.model.dto.response.DocumentOutline;
import com.mora.backend.model.dto.response.DocumentOutline.Source;
import com.mora.backend.model.dto.response.DocumentOutline.Status;
import com.mora.backend.model.entity.Document;
import com.mora.backend.model.entity.DocumentPage;
import com.mora.backend.model.entity.Role;
import com.mora.backend.model.entity.Space;
import com.mora.backend.model.entity.User;
import com.mora.backend.repository.DocumentRepository;
import com.mora.backend.repository.DocumentPageRepository;
import com.mora.backend.repository.SpaceMemberRepository;
import com.mora.backend.service.UserService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DocumentOutlineServiceTest {
    final DocumentRepository documents = mock(DocumentRepository.class);
    final AiServiceClient ai = mock(AiServiceClient.class);
    final DocumentPageRepository pagesRepository = mock(DocumentPageRepository.class);
    final DocumentOutlineService service = new DocumentOutlineService(documents, pagesRepository, ai);

    @Test
    void preservesBookmarkLevelsAndPhysicalPageNumbers() throws Exception {
        service.generate(7L, 3L, pdf(true));
        var outline = savedOutline();
        assertEquals(Source.BOOKMARK, outline.source());
        assertEquals(List.of(new DocumentOutline.Item("Chapter", 2, 1),
                new DocumentOutline.Item("Section", 3, 2)), outline.items());
        verifyNoInteractions(ai);
        verifyNoInteractions(pagesRepository);
    }

    @Test
    void fallsBackToCleanHeadingsWhenAiRejectsTheDocument() throws Exception {
        var pages = List.of(page(1, "# Chapter\n## Section"), page(2, "# CHAPTER\n## 04."),
                page(3, "# Next chapter\n## Section"));
        when(pagesRepository.findByDocumentIdOrderByPageNumberAsc(7L)).thenReturn(pages);
        when(ai.generateOutline(7L, 3L, pages)).thenReturn(List.of(new DocumentOutline.Item("Invalid", 99, 1)));
        service.generate(7L, 3L, pdf(false));
        var outline = savedOutline();
        assertEquals(Source.HEADING, outline.source());
        assertEquals(List.of(new DocumentOutline.Item("Chapter", 1, 1),
                new DocumentOutline.Item("Section", 1, 2), new DocumentOutline.Item("Next chapter", 3, 1),
                new DocumentOutline.Item("Section", 3, 2)), outline.items());
    }

    @Test
    void aiFailureOnlyMarksOutlineFailed() throws Exception {
        var pages = List.of(page(1, "Slide text"));
        when(pagesRepository.findByDocumentIdOrderByPageNumberAsc(7L)).thenReturn(pages);
        when(ai.generateOutline(7L, 3L, pages)).thenThrow(new IllegalStateException("timeout"));
        service.generate(7L, 3L, pdf(false));
        verify(documents).finishOutline(7L, Status.PENDING, Status.FAILED, null);
        verify(documents, never()).save(any());
    }

    @Test
    void documentLookupRejectsOutsidersBeforeReturningOutline() {
        var members = mock(SpaceMemberRepository.class);
        var users = mock(UserService.class);
        var owner = User.builder().id(1L).role(Role.ROLE_USER).build();
        var document = Document.builder().id(7L).space(Space.builder().id(3L).user(owner).build()).build();
        when(documents.findById(7L)).thenReturn(Optional.of(document));
        when(users.getCurrentUser()).thenReturn(User.builder().id(2L).role(Role.ROLE_USER).build());
        var lookup = new DocumentServiceImpl(documents, null, null, null, members, null, null, users, null);
        var summaries = mock(DocumentSummaryService.class);
        var refresh = mock(DocumentArtifactRefreshService.class);
        var controller = new com.mora.backend.controller.DocumentController(lookup, service, summaries, refresh);
        assertThrows(AppException.class, () -> lookup.getDocumentById(7L));
        assertThrows(AppException.class, () -> controller.getSummary(7L));
        assertThrows(AppException.class, () -> controller.refreshOutline(7L));
        assertThrows(AppException.class, () -> controller.refreshSummary(7L));
        verifyNoInteractions(summaries, refresh);
        when(users.getCurrentUser()).thenReturn(owner);
        assertSame(document, lookup.getDocumentById(7L));
    }

    private DocumentOutline savedOutline() throws Exception {
        var json = ArgumentCaptor.forClass(String.class);
        verify(documents).finishOutline(eq(7L), eq(Status.PENDING), eq(Status.READY), json.capture());
        return new ObjectMapper().readValue(json.getValue(), DocumentOutline.class);
    }

    private static DocumentPage page(int index, String text) {
        return DocumentPage.builder().pageNumber(index).text(text).build();
    }

    private static byte[] pdf(boolean bookmarked) throws Exception {
        try (var document = new PDDocument(); var bytes = new ByteArrayOutputStream()) {
            for (int i = 0; i < 3; i++) document.addPage(new PDPage());
            if (bookmarked) {
                var root = new PDDocumentOutline();
                document.getDocumentCatalog().setDocumentOutline(root);
                var chapter = new PDOutlineItem();
                chapter.setTitle("Chapter");
                chapter.setDestination(document.getPage(1));
                root.addLast(chapter);
                var section = new PDOutlineItem();
                section.setTitle("Section");
                section.setDestination(document.getPage(2));
                chapter.addLast(section);
            }
            document.save(bytes);
            return bytes.toByteArray();
        }
    }
}
