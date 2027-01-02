package com.mora.backend.service;

import com.mora.backend.exception.*;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import com.mora.backend.service.impl.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.*;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DataJpaTest(properties = {
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop", "spring.sql.init.mode=never"
})
@Import(DocumentServiceImpl.class)
class DocumentLimitsTest {
    @Autowired EntityManager em;
    @Autowired DocumentService service;
    @Autowired TransactionTemplate tx;
    @Autowired DocumentRepository documents;
    @Autowired SpaceRepository spaces;
    @MockitoBean UserService users;
    @MockitoBean BillingService billing;
    @MockitoBean DocumentAsyncProcessor processor;
    @MockitoBean StorageService storage;
    User owner;
    Space space;
    byte[] pdf = "%PDF-1.7".getBytes();

    void setup(PlanTier tier, int count) {
        owner = User.builder().email(java.util.UUID.randomUUID() + "@example.org").fullName("Owner")
                .role(Role.ROLE_USER).planTier(tier).password("unused").build();
        em.persist(owner);
        space = Space.builder().user(owner).name("Space").build();
        em.persist(space);
        for (int i=0; i<count; i++) em.persist(Document.builder().space(space).uploadedBy(owner)
                .name(i+".pdf").storageUrl("unused").contentType("application/pdf").status(DocumentStatus.FAILED).build());
        when(users.getCurrentUser()).thenReturn(owner);
    }

    Document upload() { return service.uploadDocument(space.getId(), "test.pdf", pdf, "application/pdf"); }

    @ParameterizedTest @EnumSource(PlanTier.class)
    void lastSlot(PlanTier tier) {
        int limit = switch(tier) {case FREE -> 10; case PRO -> 15; case TEAM -> 20;};
        setup(tier, limit-1);
        assertEquals(DocumentStatus.UPLOADING, upload().getStatus());
        assertEquals(ErrorCode.SPACE_DOCUMENT_LIMIT_REACHED, assertThrows(AppException.class, this::upload).getErrorCode());
        verify(billing, times(1)).requireCanUseAi(any(), any());
    }

    @Test void sizeBoundary() {
        setup(PlanTier.FREE, 0);
        pdf = java.util.Arrays.copyOf(pdf, 15*1024*1024);
        assertEquals(15728640L, upload().getFileSize());
        pdf = java.util.Arrays.copyOf(pdf, pdf.length+1);
        assertEquals(ErrorCode.DOCUMENT_TOO_LARGE, assertThrows(AppException.class, this::upload).getErrorCode());
    }

    @Test void invalidFile() {
        setup(PlanTier.TEAM, 0);
        pdf = new byte[0];
        assertEquals(ErrorCode.MISSING_REQUEST_DATA, assertThrows(AppException.class, this::upload).getErrorCode());
        pdf = "wrong".getBytes();
        assertEquals(ErrorCode.INVALID_FILE_FORMAT, assertThrows(AppException.class, this::upload).getErrorCode());
        verifyNoInteractions(billing, processor);
    }

    @Test void downgradeAndAdminActor() {
        setup(PlanTier.TEAM, 18);
        owner.setScheduledPlanTier(PlanTier.FREE);
        owner.setPlanPeriodEndsAt(java.time.LocalDateTime.now().minusDays(1));
        when(users.getCurrentUser()).thenReturn(User.builder().role(Role.ROLE_ADMIN).build());
        assertEquals(ErrorCode.SPACE_DOCUMENT_LIMIT_REACHED, assertThrows(AppException.class, this::upload).getErrorCode());
        assertEquals(18, documents.countBySpaceId(space.getId()));
        verifyNoInteractions(billing, processor);
    }

    @Test void teamEditorUsesFreeOwnerLimit() {
        setup(PlanTier.FREE, 10);
        User editor = User.builder().email("editor@example.org").fullName("Editor").role(Role.ROLE_USER)
                .planTier(PlanTier.TEAM).password("unused").build();
        em.persist(editor);
        em.persist(SpaceMember.builder().space(space).user(editor).role(SpaceRole.EDITOR).build());
        when(users.getCurrentUser()).thenReturn(editor);
        var error = assertThrows(AppException.class, this::upload);
        assertEquals(ErrorCode.SPACE_DOCUMENT_LIMIT_REACHED, error.getErrorCode());
        assertEquals(java.util.Map.of("documentCount", 10L, "maxDocumentsPerSpace", 10), error.getDetails());
        verifyNoInteractions(billing, processor);
    }

    @Test void deleteReleasesSlotAndUpgradeAllowsMore() {
        setup(PlanTier.FREE, 10);
        documents.delete(documents.findBySpaceId(space.getId()).getFirst());
        assertNotNull(upload());
        owner.setPlanTier(PlanTier.PRO);
        assertNotNull(upload());
    }

    @Test void adminOwner() {
        setup(PlanTier.FREE, 20);
        owner.setRole(Role.ROLE_ADMIN);
        assertNotNull(upload());
    }

    @Test @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void concurrentUploads() throws Exception {
        tx.executeWithoutResult(status -> setup(PlanTier.FREE, 9));
        var start = new CyclicBarrier(2);
        Callable<Boolean> attempt = () -> {
            start.await(5, TimeUnit.SECONDS);
            try { upload(); return true; }
            catch (AppException ex) { assertEquals(ErrorCode.SPACE_DOCUMENT_LIMIT_REACHED, ex.getErrorCode()); return false; }
        };
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(attempt);
            var second = executor.submit(attempt);
            assertNotEquals(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS));
            assertEquals(10, documents.countBySpaceId(space.getId()));
            verify(processor).processDocumentAsync(any(), any(), any(), any(), any());
        }
    }
}
