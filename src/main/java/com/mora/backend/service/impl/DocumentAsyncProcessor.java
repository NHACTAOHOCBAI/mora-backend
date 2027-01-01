package com.mora.backend.service.impl;

import com.mora.backend.service.NotificationDelivery;

import com.mora.backend.client.AiServiceClient;
import com.mora.backend.model.dto.response.DocumentSummary;
import com.mora.backend.model.dto.response.DocumentOutline;
import com.mora.backend.model.entity.Document;
import com.mora.backend.model.entity.DocumentPage;
import com.mora.backend.model.entity.DocumentStatus;
import com.mora.backend.repository.DocumentPageRepository;
import com.mora.backend.repository.DocumentRepository;
import com.mora.backend.service.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentAsyncProcessor {
    private final NotificationDelivery notifications;

    private final DocumentRepository documentRepository;
    private final DocumentPageRepository documentPageRepository;
    private final StorageService storageService;
    private final AiServiceClient aiServiceClient;
    private final DocumentOutlineService outlineService;
    private final DocumentSummaryService summaryService;

    @Async("aiTaskExecutor")
    public void processDocumentAsync(
            Long documentId, 
            Long spaceId, 
            byte[] content, 
            String originalName, 
            String contentType
    ) {
        processDocument(documentId, spaceId, content, originalName, contentType, false);
    }

    @Async("aiTaskExecutor")
    public void retryPdfAsync(Long documentId, Long spaceId) {
        processDocument(documentId, spaceId, null, null, "application/pdf", true);
    }

    @Async("aiTaskExecutor")
    public void generateRequestedOutline(Long id, Long spaceId, String storageUrl, LocalDateTime requestedAt) {
        byte[] pdf = null;
        try {
            pdf = storageService.downloadFile(storageUrl);
        } catch (RuntimeException error) {
            log.warn("Could not load PDF {} for bookmarks. Trying stored page text.", id, error);
        }
        outlineService.generate(id, spaceId, pdf, requestedAt);
    }

    @Async("aiTaskExecutor")
    public void generateRequestedSummary(Long id, Long spaceId, LocalDateTime requestedAt) {
        List<DocumentPage> pages;
        try {
            pages = documentPageRepository.findByDocumentIdOrderByPageNumberAsc(id);
        } catch (RuntimeException error) {
            log.warn("Could not load PDF pages for summary {}", id, error);
            documentRepository.finishRequestedSummary(id, DocumentStatus.READY, DocumentSummary.Status.PENDING,
                    DocumentSummary.Status.FAILED, null, requestedAt);
            return;
        }
        summaryService.generate(id, spaceId, pages, requestedAt);
    }

    private void saveResult(Document doc, Long spaceId, String attempt) {
        try {
            notifications.completeDocument(doc, spaceId, attempt);
        } catch (RuntimeException error) {
            log.error("Could not notify uploader of document {}", doc.getId(), error);
            documentRepository.save(doc);
        }
    }

    private void processDocument(Long documentId, Long spaceId, byte[] content, String originalName,
            String contentType, boolean retry) {
        log.info("Starting async processing for document ID: {}", documentId);
        Document doc = documentRepository.findById(documentId).orElse(null);
        if (doc == null) {
            log.error("Document with ID {} not found for async processing", documentId);
            return;
        }

        String attempt = UUID.randomUUID().toString();
        List<DocumentPage> pages = new ArrayList<>();
        try {
            if (retry) {
                originalName = doc.getName();
                content = storageService.downloadFile(doc.getStorageUrl());
                pages.addAll(documentPageRepository.findByDocumentIdOrderByPageNumberAsc(documentId));
            } else {
                String fileKey = UUID.randomUUID().toString() + "_" + originalName;
                doc.setStorageUrl(storageService.uploadFile(fileKey, content, contentType));
                doc.setStatus(DocumentStatus.PARSING);
                doc.setFailureCode(null);
                doc.setFailureMessage(null);
                doc.setFailedAt(null);
                doc = documentRepository.save(doc);
            }

            if (pages.isEmpty()) {
                pages.addAll(extractPages(doc, spaceId, content, originalName, contentType));
            }

            // Update status to INDEXING
            doc.setStatus(DocumentStatus.INDEXING);
            doc = documentRepository.save(doc);

            // 3. Call Python AI Service to Index (indexing vector & keywords)
            aiServiceClient.indexDocument(doc.getId(), spaceId, doc.getName(), pages);

            // Update status to READY
            doc.setStatus(DocumentStatus.READY);
            doc.setFailureCode(null);
            doc.setFailureMessage(null);
            doc.setFailedAt(null);
            saveResult(doc, spaceId, attempt);
            log.info("Async processing completed successfully for document ID: {}", documentId);

        } catch (Exception e) {
            log.error("Error occurred during async processing of document ID: {}", documentId, e);
            doc.setStatus(DocumentStatus.FAILED);
            doc.setFailureCode("PROCESSING_FAILED");
            doc.setFailureMessage("Không thể xử lý tài liệu. Vui lòng kiểm tra định dạng tệp hoặc thử lại sau.");
            doc.setFailedAt(LocalDateTime.now());
            saveResult(doc, spaceId, attempt);
            return;
        }

        if ("application/pdf".equalsIgnoreCase(contentType)) {
            try {
                outlineService.generate(documentId, spaceId, content);
            } finally {
                if (doc.getSummaryStatus() == DocumentSummary.Status.PENDING) {
                    summaryService.generate(documentId, spaceId, pages);
                }
            }
        }
    }

    private List<DocumentPage> extractPages(Document doc, Long spaceId, byte[] content, String originalName, String contentType) {
        List<DocumentPage> pages = new ArrayList<>();
        if ("application/pdf".equalsIgnoreCase(contentType)) {
            List<AiServiceClient.PythonPageResponse> parsedPages = aiServiceClient.parsePdf(content, originalName, spaceId, doc.getId());
            for (AiServiceClient.PythonPageResponse pPage : parsedPages) {
                DocumentPage page = DocumentPage.builder()
                        .document(doc)
                        .pageNumber(pPage.pageNumber)
                        .text(pPage.text != null ? pPage.text.trim() : "")
                        .build();
                pages.add(page);
            }
            log.info("Extracted and structured {} pages via Python Parser for document ID: {}", pages.size(), doc.getId());
        } else {
            DocumentPage page = DocumentPage.builder()
                    .document(doc)
                    .pageNumber(1)
                    .text(new String(content))
                    .build();
            pages.add(page);
        }
        documentPageRepository.saveAll(pages);
        return pages;
    }
}
