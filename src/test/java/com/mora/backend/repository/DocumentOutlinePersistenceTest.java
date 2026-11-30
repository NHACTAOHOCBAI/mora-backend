package com.mora.backend.repository;

import com.mora.backend.model.dto.response.DocumentOutline.Status;
import com.mora.backend.model.entity.Document;
import com.mora.backend.model.entity.DocumentStatus;
import com.mora.backend.model.entity.Role;
import com.mora.backend.model.entity.Space;
import com.mora.backend.model.entity.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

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
    void persistsOutlineWithoutChangingReadinessOrLettingLaterDocumentSavesOverwriteIt() {
        var owner = User.builder().email("outline@example.test").password("unused")
                .fullName("Outline Test").role(Role.ROLE_USER).build();
        entityManager.persist(owner);
        var space = Space.builder().name("Outline workspace").user(owner).build();
        entityManager.persist(space);
        var stale = documents.saveAndFlush(Document.builder().name("Lesson.pdf").storageUrl("https://example.test/lesson")
                .space(space).status(DocumentStatus.READY).outlineStatus(Status.PENDING).build());
        entityManager.clear();

        String outline = "{\"status\":\"READY\",\"source\":\"BOOKMARK\",\"items\":[]}";
        assertEquals(1, documents.finishOutline(stale.getId(), Status.PENDING, Status.READY, outline));
        assertEquals(0, documents.finishOutline(stale.getId(), Status.PENDING, Status.FAILED, null));
        stale.setName("Renamed.pdf");
        documents.saveAndFlush(stale);
        entityManager.clear();

        var loaded = documents.findById(stale.getId()).orElseThrow();
        assertEquals(Status.READY, loaded.getOutlineStatus());
        assertEquals(outline, loaded.getOutlineJson());
        assertEquals(DocumentStatus.READY, loaded.getStatus());
    }
}
