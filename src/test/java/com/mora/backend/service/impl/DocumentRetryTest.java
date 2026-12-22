package com.mora.backend.service.impl;

import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.entity.Document;
import com.mora.backend.model.entity.DocumentStatus;
import com.mora.backend.model.entity.Role;
import com.mora.backend.model.entity.Space;
import com.mora.backend.model.entity.SpaceMember;
import com.mora.backend.model.entity.SpaceRole;
import com.mora.backend.model.entity.User;
import com.mora.backend.repository.DocumentRepository;
import com.mora.backend.repository.SpaceMemberRepository;
import com.mora.backend.service.BillingService;
import com.mora.backend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DocumentRetryTest {
    private final DocumentRepository documents = mock(DocumentRepository.class);
    private final SpaceMemberRepository members = mock(SpaceMemberRepository.class);
    private final DocumentAsyncProcessor processor = mock(DocumentAsyncProcessor.class);
    private final UserService users = mock(UserService.class);
    private final BillingService billing = mock(BillingService.class);
    private final DocumentServiceImpl service = new DocumentServiceImpl(
            documents, null, null, null, members, null, processor, users, billing);
    private final Space space = Space.builder().id(1L).build();
    private final Document document = Document.builder().id(7L).space(space)
            .contentType("application/pdf").storageUrl("https://storage/lesson.pdf")
            .status(DocumentStatus.FAILED).build();

    @BeforeEach
    void setUp() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(2L).role(Role.ROLE_USER).build());
        when(documents.findByIdForUpdate(7L)).thenReturn(Optional.of(document));
    }

    @Test
    void schedulesOneRetryAfterCommitAndRejectsAnotherWhileProcessing() {
        setRole(SpaceRole.EDITOR);
        TransactionSynchronizationManager.initSynchronization();
        try {
            service.retryFailedPdf(7L);

            assertEquals(DocumentStatus.PARSING, document.getStatus());
            assertEquals(ErrorCode.DOCUMENT_RETRY_UNAVAILABLE,
                    assertThrows(AppException.class, () -> service.retryFailedPdf(7L)).getErrorCode());
            verifyNoInteractions(processor);
            var callbacks = TransactionSynchronizationManager.getSynchronizations();
            assertEquals(1, callbacks.size());
            callbacks.getFirst().afterCommit();
            verify(processor).retryPdfAsync(7L, 1L);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void deniesViewerAndPdfWithoutStoredOriginal() {
        setRole(SpaceRole.VIEWER);
        assertEquals(ErrorCode.SPACE_ACCESS_DENIED,
                assertThrows(AppException.class, () -> service.retryFailedPdf(7L)).getErrorCode());
        setRole(SpaceRole.EDITOR);
        document.setStorageUrl("");
        assertEquals(ErrorCode.DOCUMENT_RETRY_UNAVAILABLE,
                assertThrows(AppException.class, () -> service.retryFailedPdf(7L)).getErrorCode());
        assertEquals(DocumentStatus.FAILED, document.getStatus());
        verifyNoInteractions(processor, billing);
    }

    private void setRole(SpaceRole role) {
        when(members.findBySpaceIdAndUserId(1L, 2L))
                .thenReturn(Optional.of(SpaceMember.builder().role(role).build()));
    }
}
