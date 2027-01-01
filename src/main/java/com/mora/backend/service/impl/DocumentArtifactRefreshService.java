package com.mora.backend.service.impl;

import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.dto.response.DocumentOutline;
import com.mora.backend.model.dto.response.DocumentSummary;
import com.mora.backend.model.entity.Document;
import com.mora.backend.model.entity.DocumentStatus;
import com.mora.backend.repository.DocumentRepository;
import com.mora.backend.repository.SpaceRepository;
import com.mora.backend.service.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentArtifactRefreshService {
    private final DocumentRepository documents;
    private final SpaceRepository spaces;
    private final BillingService billing;
    private final com.mora.backend.service.UserService users;
    private final DocumentAsyncProcessor processor;
    private final DocumentOutlineService outlines;
    private final DocumentSummaryService summaries;

    public DocumentOutline refreshOutline(Document document) {
        var stored = outlines.read(document);
        if (!canRequest(document) || stored.status() == DocumentOutline.Status.READY
                || stored.status() == DocumentOutline.Status.PENDING) return stored;

        var id = document.getId();
        var spaceId = checkQuota(id);
        var now = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        var pending = DocumentOutline.Status.PENDING;
        if (documents.claimOutline(id, DocumentStatus.READY, pending, DocumentOutline.Status.READY,
                now, now.minusMinutes(DocumentOutlineService.PENDING_MINUTES)) == 0) {
            return outlines.read(latest(id));
        }
        try {
            processor.generateRequestedOutline(id, spaceId, document.getStorageUrl(), now);
        } catch (TaskRejectedException error) {
            documents.finishRequestedOutline(id, DocumentStatus.READY, pending,
                    DocumentOutline.Status.FAILED, null, now);
            return outlines.read(latest(id));
        }
        return new DocumentOutline(pending, null, List.of());
    }

    public DocumentSummary refreshSummary(Document document) {
        var stored = summaries.read(document);
        if (!canRequest(document) || stored.status() == DocumentSummary.Status.READY
                || stored.status() == DocumentSummary.Status.PENDING) return stored;

        var id = document.getId();
        var spaceId = checkQuota(id);
        var now = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        var pending = DocumentSummary.Status.PENDING;
        if (documents.claimSummary(id, DocumentStatus.READY, pending, DocumentSummary.Status.READY,
                now, now.minusMinutes(DocumentSummaryService.PENDING_MINUTES)) == 0) {
            return summaries.read(latest(id));
        }
        try {
            processor.generateRequestedSummary(id, spaceId, now);
        } catch (TaskRejectedException error) {
            documents.finishRequestedSummary(id, DocumentStatus.READY, pending,
                    DocumentSummary.Status.FAILED, null, now);
            return summaries.read(latest(id));
        }
        return new DocumentSummary(pending, null, List.of());
    }

    private boolean canRequest(Document document) {
        return document.getStatus() == DocumentStatus.READY
                && "application/pdf".equalsIgnoreCase(document.getContentType());
    }

    private Long checkQuota(Long documentId) {
        var space = spaces.findWithOwnerByDocumentId(documentId)
                .orElseThrow(() -> new AppException(ErrorCode.DOCUMENT_NOT_FOUND));
        billing.requireCanUseAi(space, users.getCurrentUser());
        return space.getId();
    }

    private Document latest(Long id) {
        return documents.findById(id).orElseThrow(() -> new AppException(ErrorCode.DOCUMENT_NOT_FOUND));
    }
}
