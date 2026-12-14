package com.mora.backend.service;

import com.mora.backend.exception.*;
import com.mora.backend.model.dto.response.PageResponse;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.SpaceMemberRepository;
import jakarta.persistence.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

@Service @RequiredArgsConstructor
@Transactional(readOnly = true)
public class LibraryService {
    private final EntityManager em;
    private final UserService users;
    private final SpaceMemberRepository members;

    public enum Tab { ALL, FAVORITES, UPLOADED }
    public enum Status { ALL, READY, PROCESSING, FAILED }
    public enum Sort { NEWEST, RECENTLY_OPENED, NAME, SIZE }
    public record SpaceOption(Long id, String name) {}

    public List<SpaceOption> spaces() {
        return em.createQuery("""
            select s.id, s.name from Space s where s.user.id = :uid or exists
            (select 1 from SpaceMember m where m.user.id = :uid and m.space = s)
            order by lower(s.name), s.id
            """, SpaceOption.class).setParameter("uid", users.getCurrentUser().getId()).getResultList();
    }

    public record Filter(String q, Long spaceId, Status status, int page, int size) {}
    public record Item(Long id, String name, Long spaceId, String spaceName, Long fileSize,
                       Integer pageCount, DocumentStatus status, String uploadedByName,
                       boolean uploadedByMe, boolean favorite, Integer lastReadPage,
                       Instant lastOpenedAt, Long bookmarkCount, LocalDateTime createdAt) {}
    public record Bookmark(Long id, Long documentId, String documentName, Long spaceId,
                           String spaceName, int pageNumber, String label, Instant createdAt) {}
    public record State(boolean favorite, Integer lastReadPage, Instant lastOpenedAt, Integer pageCount) {}

    private static final String ACCESS = """
         where lower(d.contentType) = 'application/pdf'
         and (s.user.id = :uid or exists (select 1 from SpaceMember m where m.space = s and m.user.id = :uid))
        """;
    private static final String BOOKMARK = """
        select b.id, d.id, d.name, s.id, s.name, b.pageNumber, b.label, b.createdAt
        """;
    private static final String BOOKMARK_FROM = " from DocumentBookmark b join b.document d join d.space s ";
    private static final String ITEM = """
        select d.id, d.name, s.id, s.name, d.fileSize,
        coalesce(st.pageCount, (select max(p.pageNumber) from DocumentPage p where p.document = d)),
        d.status, uploader.fullName, case when uploader.id = :uid then true else false end,
        coalesce(st.favorite, false), st.lastReadPage, st.lastOpenedAt,
        (select count(b.id) from DocumentBookmark b where b.document = d and b.user.id = :uid), d.createdAt
        """;

    public PageResponse<Item> documents(Filter filter, Tab tab, Sort sort, boolean recent) {
        String from = """
             from Document d join d.space s left join d.uploadedBy uploader
             left join DocumentUserState st on st.document = d and st.user.id = :uid
            """ + ACCESS + switch (tab) {
            case FAVORITES -> " and st.favorite = true";
            case UPLOADED -> " and uploader.id = :uid";
            case ALL -> "";
        };
        if (recent) from += " and st.lastOpenedAt is not null";
        String order = switch (sort) {
            case NEWEST -> "d.createdAt desc";
            case RECENTLY_OPENED -> "st.lastOpenedAt desc nulls last";
            case NAME -> "lower(d.name)";
            case SIZE -> "d.fileSize desc nulls last";
        };
        return page(Item.class, ITEM, from, order + ", d.id desc", filter);
    }

    public PageResponse<Bookmark> bookmarks(Filter filter) {
        return page(Bookmark.class, BOOKMARK, BOOKMARK_FROM + ACCESS + " and b.user.id = :uid",
            "b.createdAt desc, b.id desc", filter);
    }

    private <T> PageResponse<T> page(Class<T> type, String fields, String from, String order, Filter f) {
        if (f.size < 1 || f.size > 100 || f.page < 0 || f.page > Integer.MAX_VALUE / f.size)
            throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        Map<String,Object> args = new HashMap<>();
        args.put("uid", users.getCurrentUser().getId());
        if (f.spaceId != null) {
            from += " and s.id = :space";
            args.put("space", f.spaceId);
        }
        if (f.q != null && !f.q.isBlank()) {
            args.put("q", f.q.strip());
            from += type == Bookmark.class
                ? " and (locate(lower(:q), lower(d.name)) > 0 or locate(lower(:q), lower(b.label)) > 0)"
                : " and locate(lower(:q), lower(d.name)) > 0";
        }
        if (f.status != Status.ALL) {
            from += " and d.status in :statuses";
            args.put("statuses", f.status == Status.PROCESSING
                ? List.of(DocumentStatus.UPLOADING, DocumentStatus.PARSING, DocumentStatus.INDEXING)
                : List.of(DocumentStatus.valueOf(f.status.name())));
        }
        var rows = em.createQuery(fields + from + " order by " + order, type);
        var count = em.createQuery("select count(d.id)" + from, Long.class);
        args.forEach((key, value) -> { rows.setParameter(key, value); count.setParameter(key, value); });
        return new PageResponse<>(rows.setFirstResult(f.page * f.size).setMaxResults(f.size).getResultList(),
            new PageResponse.Meta(new PageResponse.Pagination(count.getSingleResult(), f.page, f.size)));
    }

    private Document requireDocument(User user, Long id) {
        var doc = em.find(Document.class, id);
        if (doc == null || !"application/pdf".equalsIgnoreCase(doc.getContentType()))
            throw new AppException(ErrorCode.DOCUMENT_NOT_FOUND);
        Space space = doc.getSpace();
        if ((space.getUser() == null || !user.getId().equals(space.getUser().getId()))
            && !members.existsBySpaceIdAndUserId(space.getId(), user.getId()))
            throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        return doc;
    }

    private DocumentUserState lookup(User user, Document doc) {
        return em.createQuery("from DocumentUserState st where st.user = :u and st.document = :d", DocumentUserState.class)
            .setParameter("u", user).setParameter("d", doc).getResultStream().findFirst().orElseGet(() -> {
                var st = new DocumentUserState();
                st.setUser(user);
                st.setDocument(doc);
                return st;
            });
    }

    private State view(DocumentUserState st) {
        return new State(st.isFavorite(), st.getLastReadPage(), st.getLastOpenedAt(), st.getPageCount());
    }

    public State state(Long id) {
        User user = users.getCurrentUser();
        return view(lookup(user, requireDocument(user, id)));
    }

    // Serialize creation of personal rows across simultaneous tabs for the same account.
    private User writer() {
        return em.find(User.class, users.getCurrentUser().getId(), LockModeType.PESSIMISTIC_WRITE);
    }

    @Transactional
    public State favorite(Long id, boolean favorite) {
        User user = writer();
        var st = lookup(user, requireDocument(user, id));
        st.setFavorite(favorite);
        if (st.getId() == null) em.persist(st);
        return view(st);
    }

    @Transactional
    public State progress(Long id, int page, int pages) {
        User user = writer();
        Document doc = requireDocument(user, id);
        if (page < 1 || pages < page || doc.getStatus() != DocumentStatus.READY)
            throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        var st = lookup(user, doc);
        st.setLastReadPage(page);
        st.setPageCount(pages);
        st.setLastOpenedAt(Instant.now());
        if (st.getId() == null) em.persist(st);
        return view(st);
    }

    public List<Bookmark> documentBookmarks(Long id) {
        User user = users.getCurrentUser();
        requireDocument(user, id);
        return em.createQuery(BOOKMARK + BOOKMARK_FROM + "where b.user = :u and d.id = :id order by b.pageNumber", Bookmark.class)
            .setParameter("u", user).setParameter("id", id).getResultList();
    }

    private String label(String input, int page) {
        if (input == null || input.isBlank()) return "Trang " + page;
        if (input.length() > 200) throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        return input.strip();
    }

    @Transactional
    public void bookmark(Long id, int page, String name) {
        User user = writer();
        Document doc = requireDocument(user, id);
        Integer pages = lookup(user, doc).getPageCount();
        if (pages == null) pages = em.createQuery("select max(p.pageNumber) from DocumentPage p where p.document = :d", Integer.class)
            .setParameter("d", doc).getSingleResult();
        if (doc.getStatus() != DocumentStatus.READY || page < 1 || pages == null || page > pages)
            throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        if (!em.createQuery("select b.id from DocumentBookmark b where b.user = :u and b.document = :d and b.pageNumber = :p", Long.class)
            .setParameter("u", user).setParameter("d", doc).setParameter("p", page).getResultList().isEmpty()) return;
        var b = new DocumentBookmark();
        b.setUser(user);
        b.setDocument(doc);
        b.setLabel(label(name, page));
        b.setPageNumber(page);
        em.persist(b);
    }

    private DocumentBookmark owned(Long id) {
        User user = users.getCurrentUser();
        var b = em.find(DocumentBookmark.class, id);
        if (b == null || !user.getId().equals(b.getUser().getId()))
            throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        requireDocument(user, b.getDocument().getId());
        return b;
    }

    @Transactional
    public void rename(Long id, String name) {
        var b = owned(id);
        b.setLabel(label(name, b.getPageNumber()));
    }

    @Transactional
    public void delete(Long id) { em.remove(owned(id)); }
}
