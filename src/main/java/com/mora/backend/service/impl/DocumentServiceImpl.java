package com.mora.backend.service.impl;

import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.DocumentPageRepository;
import com.mora.backend.repository.DocumentRepository;
import com.mora.backend.repository.SpaceMemberRepository;
import com.mora.backend.repository.SpaceRepository;
import com.mora.backend.service.DocumentService;
import com.mora.backend.service.StorageService;
import com.mora.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentPageRepository documentPageRepository;
    private final com.mora.backend.repository.StudySetDocumentRepository studySetDocumentRepository;
    private final SpaceRepository spaceRepository;
    private final SpaceMemberRepository spaceMemberRepository;
    private final StorageService storageService;
    private final DocumentAsyncProcessor documentAsyncProcessor;
    private final UserService userService;
    private final com.mora.backend.service.BillingService billingService;

    @Override
    @Transactional
    public Document uploadDocument(Long spaceId, String name, byte[] content, String contentType) {
        log.info("Creating upload placeholder document: name={}, size={}, contentType={}, spaceId={}", name, content.length, contentType, spaceId);

        User currentUser = userService.getCurrentUser();

        if (content.length > PlanTier.MAX_DOCUMENT_BYTES) throw new AppException(ErrorCode.DOCUMENT_TOO_LARGE);
        if (content.length == 0) throw new AppException(ErrorCode.MISSING_REQUEST_DATA);
        if (name == null || !name.toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")
                || !"application/pdf".equalsIgnoreCase(contentType)
                || !new String(content, 0, Math.min(5, content.length), java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-")) {
            throw new AppException(ErrorCode.INVALID_FILE_FORMAT);
        }
        Space space = spaceRepository.findForUpdate(spaceId)
                .orElseThrow(() -> new AppException(ErrorCode.SPACE_NOT_FOUND));

        SpaceRole userRole = getUserRole(space, currentUser);
        if (currentUser.getRole() != Role.ROLE_ADMIN && (userRole == null || userRole == SpaceRole.VIEWER)) {
            log.warn("User {} has role {} in space {}, cannot upload documents", currentUser.getEmail(), userRole, spaceId);
            throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        }

        Integer limit = com.mora.backend.service.DocumentLimits.forSpace(space, spaceRepository);
        if (limit != null) {
            long count = documentRepository.countBySpaceId(spaceId);
            if (count >= limit) {
                throw new AppException(ErrorCode.SPACE_DOCUMENT_LIMIT_REACHED,
                        "Không gian đã đạt giới hạn tài liệu (%d/%d PDF).".formatted(count, limit),
                        java.util.Map.of("documentCount", count, "maxDocumentsPerSpace", limit));
            }
        }
        billingService.requireCanUseAi(space, currentUser);

        // 1. Create and save document metadata with status UPLOADING
        Document doc = Document.builder()
                .name(name)
                .storageUrl("") // temp URL, updated in async process
                .fileSize((long) content.length)
                .contentType(contentType)
                .space(space)
                .uploadedBy(currentUser)
                .status(DocumentStatus.UPLOADING)
                .outlineStatus("application/pdf".equalsIgnoreCase(contentType)
                        ? com.mora.backend.model.dto.response.DocumentOutline.Status.PENDING : null)
                .summaryStatus("application/pdf".equalsIgnoreCase(contentType)
                        ? com.mora.backend.model.dto.response.DocumentSummary.Status.PENDING : null)
                .build();
        doc = documentRepository.save(doc);
        space.setLastActivityAt(LocalDateTime.now());
        spaceRepository.save(space);
        final Long documentId = doc.getId();

        // 2. Trigger asynchronous processing AFTER transaction commits
        org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
            new org.springframework.transaction.support.TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    documentAsyncProcessor.processDocumentAsync(
                            documentId, 
                            spaceId, 
                            content, 
                            name, 
                            contentType
                    );
                }
            }
        );

        return doc;
    }

    @Override
    @Transactional
    public void retryFailedPdf(Long documentId) {
        Document doc = documentRepository.findByIdForUpdate(documentId)
                .orElseThrow(() -> new AppException(ErrorCode.DOCUMENT_NOT_FOUND));

        User currentUser = userService.getCurrentUser();
        SpaceRole role = getUserRole(doc.getSpace(), currentUser);
        if (role == null || role == SpaceRole.VIEWER) {
            throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        }
        if (doc.getStatus() != DocumentStatus.FAILED || !"application/pdf".equalsIgnoreCase(doc.getContentType())
                || doc.getStorageUrl() == null || doc.getStorageUrl().isBlank()) {
            throw new AppException(ErrorCode.DOCUMENT_RETRY_UNAVAILABLE);
        }
        billingService.requireCanUseAi(doc.getSpace(), currentUser);

        doc.setStatus(DocumentStatus.PARSING);
        documentRepository.save(doc);

        Long spaceId = doc.getSpace().getId();
        org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
                new org.springframework.transaction.support.TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        try {
                            documentAsyncProcessor.retryPdfAsync(documentId, spaceId);
                        } catch (TaskRejectedException error) {
                            documentRepository.restoreFailedRetry(documentId, DocumentStatus.FAILED, DocumentStatus.PARSING);
                            throw new AppException(ErrorCode.DOCUMENT_RETRY_BUSY);
                        }
                    }
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Document getDocumentById(Long documentId) {
        var document = documentRepository.findById(documentId)
                .orElseThrow(() -> new AppException(ErrorCode.DOCUMENT_NOT_FOUND));
        var user = userService.getCurrentUser();
        if (user.getRole() != Role.ROLE_ADMIN && getUserRole(document.getSpace(), user) == null) {
            throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        }
        return document;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Document> getDocumentsBySpace(Long spaceId) {
        User user = userService.getCurrentUser();
        Space space = spaceRepository.findById(spaceId).orElseThrow(() -> new AppException(ErrorCode.SPACE_NOT_FOUND));
        if (getUserRole(space, user) == null) throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        return documentRepository.findBySpaceId(spaceId);
    }

    @Override
    @Transactional
    public void deleteDocument(Long documentId) {
        Document doc = documentRepository.findByIdForUpdate(documentId)
                .orElseThrow(() -> new AppException(ErrorCode.DOCUMENT_NOT_FOUND));

        User currentUser = userService.getCurrentUser();
        Space space = doc.getSpace();
        SpaceRole userRole = getUserRole(space, currentUser);

        boolean isUploader = doc.getUploadedBy() != null && doc.getUploadedBy().getId().equals(currentUser.getId());
        boolean isOwner = userRole == SpaceRole.OWNER || currentUser.getRole() == Role.ROLE_ADMIN;

        if (!isOwner && !isUploader) {
            log.warn("User {} is neither owner nor uploader of doc {}, deletion denied", currentUser.getEmail(), documentId);
            throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        }

        if (doc.getStatus() != DocumentStatus.READY && doc.getStatus() != DocumentStatus.FAILED) {
            throw new AppException(ErrorCode.DOCUMENT_PROCESSING);
        }

        // 1. Delete from storage
        String storageUrl = doc.getStorageUrl();
        if (storageUrl != null && !storageUrl.isBlank()) {
            String fileKey = storageUrl.substring(storageUrl.lastIndexOf("/") + 1);
            storageService.deleteFile(fileKey);
        }

        // 2. Detach it from shared study sets, then delete pages and document.
        studySetDocumentRepository.deleteByDocumentId(documentId);
        documentPageRepository.deleteByDocumentId(documentId);
        documentRepository.delete(doc);
        space.setLastActivityAt(LocalDateTime.now());
        spaceRepository.save(space);
        log.info("Deleted document and pages for ID: {}", documentId);
    }

    private SpaceRole getUserRole(Space space, User user) {
        if (user == null || space == null) return null;
        if (user.getRole() == Role.ROLE_ADMIN) return SpaceRole.OWNER;
        if (space.getUser() != null && space.getUser().getId().equals(user.getId())) return SpaceRole.OWNER;

        Optional<SpaceMember> memberOpt = spaceMemberRepository.findBySpaceIdAndUserId(space.getId(), user.getId());
        return memberOpt.map(SpaceMember::getRole).orElse(null);
    }
}
