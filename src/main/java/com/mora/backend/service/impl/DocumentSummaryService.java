package com.mora.backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mora.backend.client.AiServiceClient;
import com.mora.backend.model.dto.response.DocumentSummary;
import com.mora.backend.model.dto.response.DocumentSummary.Status;
import com.mora.backend.model.entity.Document;
import com.mora.backend.model.entity.DocumentPage;
import com.mora.backend.model.entity.DocumentStatus;
import com.mora.backend.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentSummaryService {
    static final int PENDING_MINUTES = 20;
    private final DocumentRepository documents;
    private final AiServiceClient ai;
    private final ObjectMapper mapper = new ObjectMapper();

    public void generate(Long id, Long spaceId, List<DocumentPage> pages) {
        generate(id, spaceId, pages, null);
    }

    void generate(Long id, Long spaceId, List<DocumentPage> pages, LocalDateTime requestedAt) {
        Status status;
        String json = null;
        try {
            var summary = ai.generateDocumentSummary(id, spaceId, pages);
            status = summary == null ? Status.UNAVAILABLE : Status.READY;
            if (summary != null) json = mapper.writeValueAsString(summary);
        } catch (Exception error) {
            log.warn("Could not generate summary for PDF {}", id, error);
            status = Status.FAILED;
        }
        if (requestedAt == null) {
            documents.finishSummary(id, Status.PENDING, DocumentStatus.READY, status, json);
        } else {
            documents.finishRequestedSummary(id, DocumentStatus.READY, Status.PENDING, status, json, requestedAt);
        }
    }

    public DocumentSummary read(Document document) {
        var status = document.getSummaryStatus();
        if (status == null || document.getStatus() == DocumentStatus.FAILED) {
            status = Status.UNAVAILABLE;
        } else if (status == Status.READY) {
            try {
                var summary = mapper.readValue(document.getSummaryJson(), DocumentSummary.Content.class);
                return new DocumentSummary(status, summary.overview(), summary.keyPoints());
            } catch (Exception error) {
                log.warn("Could not read summary for PDF {}", document.getId(), error);
                status = Status.FAILED;
            }
        } else if (status == Status.PENDING && pendingSince(document) != null
                && pendingSince(document).isBefore(LocalDateTime.now().minusMinutes(PENDING_MINUTES))) {
            status = Status.FAILED;
        }
        return new DocumentSummary(status, null, List.of());
    }

    private LocalDateTime pendingSince(Document document) {
        return document.getSummaryRequestedAt() == null ? document.getUpdatedAt() : document.getSummaryRequestedAt();
    }
}
