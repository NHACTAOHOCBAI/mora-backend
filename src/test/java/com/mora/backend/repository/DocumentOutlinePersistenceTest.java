package com.mora.backend.repository;

import com.mora.backend.model.dto.response.DocumentOutline.Status;
import com.mora.backend.model.dto.response.DocumentSummary;
import com.mora.backend.model.entity.Document;
import com.mora.backend.model.entity.DocumentStatus;
import com.mora.backend.model.entity.Role;
import com.mora.backend.model.entity.Space;
import com.mora.backend.model.entity.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest(properties = {
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class DocumentOutlinePersistenceTest {
    @Autowired EntityManager entityManager;
    @Autowired DocumentRepository documents;

    @Test
    void persistsOutlineAndSummaryWithoutLettingLaterDocumentSavesOverwriteThem() {
        var owner = User.builder().email("outline@example.test").password("unused")
                .fullName("Outline Test").role(Role.ROLE_USER).build();
        entityManager.persist(owner);
        var space = Space.builder().name("Outline workspace").user(owner).build();
        entityManager.persist(space);
        var stale = documents.saveAndFlush(Document.builder().name("Lesson.pdf").storageUrl("https://example.test/lesson")
                .space(space).status(DocumentStatus.READY).outlineStatus(Status.PENDING)
                .summaryStatus(DocumentSummary.Status.PENDING).build());
        entityManager.clear();

        String outline = "{\"status\":\"READY\",\"source\":\"BOOKMARK\",\"items\":[]}";
        assertEquals(1, documents.finishOutline(stale.getId(), Status.PENDING, Status.READY, outline));
        assertEquals(0, documents.finishOutline(stale.getId(), Status.PENDING, Status.FAILED, null));
        var pending = DocumentSummary.Status.PENDING;
        var ready = DocumentSummary.Status.READY;
        String summary = "{\"overview\":\"Introduction\",\"keyPoints\":[]}";
        assertEquals(1, documents.finishSummary(stale.getId(), pending, DocumentStatus.READY, ready, summary));
        assertEquals(0, documents.finishSummary(stale.getId(), pending, DocumentStatus.READY,
                DocumentSummary.Status.FAILED, null));
        stale.setName("Renamed.pdf");
        documents.saveAndFlush(stale);
        entityManager.clear();

        var loaded = documents.findById(stale.getId()).orElseThrow();
        assertEquals(Status.READY, loaded.getOutlineStatus());
        assertEquals(outline, loaded.getOutlineJson());
        assertEquals(ready, loaded.getSummaryStatus());
        assertEquals(summary, loaded.getSummaryJson());
        assertEquals(DocumentStatus.READY, loaded.getStatus());

        var now = LocalDateTime.now().withNano(0);
        var cutoff = now.minusMinutes(20);
        assertEquals(0, documents.claimSummary(loaded.getId(), DocumentStatus.READY, pending, ready, now, cutoff));
        assertEquals(0, documents.claimOutline(loaded.getId(), DocumentStatus.READY,
                Status.PENDING, Status.READY, now, cutoff));

        var legacy = documents.saveAndFlush(Document.builder().name("Legacy.pdf").storageUrl("https://example.test/legacy")
                .space(space).status(DocumentStatus.READY).build());
        Long id = legacy.getId();
        assertEquals(1, documents.claimSummary(id, DocumentStatus.READY, pending, ready, now, cutoff));
        assertEquals(0, documents.claimSummary(id, DocumentStatus.READY, pending, ready, now, cutoff));
        assertEquals(0, documents.finishRequestedSummary(id, DocumentStatus.READY, pending, ready,
                summary, now.minusSeconds(1)));
        assertEquals(1, documents.finishRequestedSummary(id, DocumentStatus.READY, pending,
                DocumentSummary.Status.FAILED, null, now));
        var retry = now.plusSeconds(1);
        assertEquals(1, documents.claimSummary(id, DocumentStatus.READY, pending, ready, retry, cutoff));
        assertEquals(0, documents.finishRequestedSummary(id, DocumentStatus.READY, pending, ready, summary, now));
        assertEquals(1, documents.finishRequestedSummary(id, DocumentStatus.READY, pending, ready, summary, retry));

        assertEquals(1, documents.claimOutline(id, DocumentStatus.READY, Status.PENDING, Status.READY, now, cutoff));
        assertEquals(0, documents.claimOutline(id, DocumentStatus.READY, Status.PENDING, Status.READY, now, cutoff));
        assertEquals(0, documents.finishOutline(id, Status.PENDING, Status.READY, outline));
        assertEquals(1, documents.finishRequestedOutline(id, DocumentStatus.READY, Status.PENDING, Status.READY,
                outline, now));
    }
}
