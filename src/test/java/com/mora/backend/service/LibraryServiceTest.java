package com.mora.backend.service;

import com.mora.backend.exception.AppException;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import com.mora.backend.service.LibraryService.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DataJpaTest(properties = {
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop", "spring.sql.init.mode=never"
})
@Import(LibraryService.class)
class LibraryServiceTest {
    @Autowired EntityManager em;
    @Autowired LibraryService library;
    @MockitoBean UserService current;
    User owner, viewer;
    Space shared;
    SpaceMember member;
    Long doc;
    final Filter all = new Filter("", null, Status.ALL, 0, 12);

    User account(String name) {
        var user = User.builder().email(name + "@example.org").fullName(name).role(Role.ROLE_USER).password("unused").build();
        em.persist(user);
        return user;
    }

    Long pdf(Space space, User uploader) {
        var d = Document.builder().space(space).uploadedBy(uploader).name("Lesson.pdf").storageUrl("unused")
            .contentType("application/pdf").status(DocumentStatus.READY).build();
        em.persist(d);
        em.persist(DocumentPage.builder().document(d).pageNumber(1).text("sample").build());
        return d.getId();
    }

    @BeforeEach void init() {
        owner = account("Owner");
        viewer = account("Viewer");
        shared = Space.builder().user(owner).name("A").build();
        em.persist(shared);
        member = SpaceMember.builder().space(shared).user(viewer).role(SpaceRole.VIEWER).build();
        em.persist(member);
        doc = pdf(shared, owner);
        var other = Space.builder().user(owner).name("B").build();
        em.persist(other);
        pdf(other, owner);
        when(current.getCurrentUser()).thenReturn(viewer);
    }

    @Test void filtersBeforeCounting() {
        assertEquals(1, library.spaces().size());
        var filter = new Filter("LESS", shared.getId(), Status.READY, 0, 1);
        var result = library.documents(filter, Tab.ALL, Sort.NAME, false);
        assertEquals(1, result.getMeta().getPagination().getTotal());
        assertEquals(doc, result.getData().getFirst().id());
        assertEquals(1, result.getData().getFirst().pageCount());
        assertTrue(library.documents(all, Tab.UPLOADED, Sort.SIZE, false).getData().isEmpty());
        when(current.getCurrentUser()).thenReturn(owner);
        assertEquals(2, library.documents(all, Tab.UPLOADED, Sort.NEWEST, false).getData().size());
    }

    @Test void personalStateAndBookmarks() {
        library.favorite(doc, true);
        assertNull(library.state(doc).lastOpenedAt());
        library.progress(doc, 4, 6);
        library.bookmark(doc, 4, "Memory");
        library.bookmark(doc, 4, "Duplicate");
        library.bookmark(doc, 1, "");
        var items = library.documents(all, Tab.FAVORITES, Sort.RECENTLY_OPENED, true).getData();
        assertEquals(4, items.getFirst().lastReadPage());
        assertEquals(2, items.getFirst().bookmarkCount());
        assertEquals("Trang 1", library.documentBookmarks(doc).getFirst().label());
        var mark = library.bookmarks(new Filter("memory", null, Status.ALL, 0, 12)).getData().getFirst();
        library.rename(mark.id(), "New");
        assertEquals("New", library.documentBookmarks(doc).getLast().label());
        library.delete(mark.id());
        assertEquals(1, library.documentBookmarks(doc).size());
        when(current.getCurrentUser()).thenReturn(owner);
        assertTrue(library.bookmarks(all).getData().isEmpty());
        assertFalse(library.state(doc).favorite());
        assertNull(library.state(doc).lastReadPage());
    }

    @Test void cannotChangeSomeoneElsesBookmark() {
        library.bookmark(doc, 1, "Private");
        var id = library.documentBookmarks(doc).getFirst().id();
        when(current.getCurrentUser()).thenReturn(owner);
        assertThrows(AppException.class, () -> library.delete(id));
    }

    @Test void revocation() {
        library.favorite(doc, true);
        library.bookmark(doc, 1, "");
        em.remove(member);
        em.flush();
        assertTrue(library.documents(all, Tab.ALL, Sort.NEWEST, false).getData().isEmpty());
        assertTrue(library.bookmarks(all).getData().isEmpty());
        assertThrows(AppException.class, () -> library.state(doc));
    }

    @Test void deleteCascades() {
        library.progress(doc, 1, 1);
        library.bookmark(doc, 1, "");
        em.createQuery("delete DocumentPage p where p.document.id = :id").setParameter("id", doc).executeUpdate();
        em.clear();
        em.remove(em.find(Document.class, doc));
        em.flush();
        em.clear();
        assertEquals(0L, em.createQuery("select count(b) from DocumentBookmark b", Long.class).getSingleResult());
        assertEquals(0L, em.createQuery("select count(s) from DocumentUserState s", Long.class).getSingleResult());
    }

    @Test void invalidPage() {
        assertThrows(AppException.class, () -> library.progress(doc, 9, 2));
    }
}
