package com.mora.backend.service.impl;

import com.mora.backend.client.AiServiceClient;
import com.mora.backend.model.dto.response.DocumentOutline;
import com.mora.backend.model.dto.response.DocumentSummary;
import com.mora.backend.model.entity.Document;
import com.mora.backend.model.entity.DocumentStatus;
import com.mora.backend.model.entity.Space;
import com.mora.backend.repository.DocumentPageRepository;
import com.mora.backend.repository.DocumentRepository;
import com.mora.backend.repository.SpaceRepository;
import com.mora.backend.service.BillingService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class DocumentArtifactRefreshServiceTest {
    private final DocumentRepository documents = mock(DocumentRepository.class);
    private final SpaceRepository spaces = mock(SpaceRepository.class);
    private final BillingService billing = mock(BillingService.class);
    private final DocumentAsyncProcessor processor = mock(DocumentAsyncProcessor.class);
    private final AiServiceClient ai = mock(AiServiceClient.class);
    private final DocumentArtifactRefreshService service = new DocumentArtifactRefreshService(
            documents, spaces, billing, mock(com.mora.backend.service.UserService.class), processor,
            new DocumentOutlineService(documents, mock(DocumentPageRepository.class), ai),
            new DocumentSummaryService(documents, ai));
    private final Document document = Document.builder().id(7L).status(DocumentStatus.READY)
            .contentType("application/pdf").storageUrl("https://storage/lesson.pdf").build();

    @Test
    void returnsTheStoredOutlineAndSummaryWithoutStartingGeneration() {
        document.setOutlineStatus(DocumentOutline.Status.READY);
        document.setOutlineJson("""
                {"status":"READY","source":"AI","items":[{"title":"Introduction","pageNumber":2,"level":1}]}""");
        document.setSummaryStatus(DocumentSummary.Status.READY);
        document.setSummaryJson("""
                {"overview":"Overview","keyPoints":[{"text":"First point","pageNumbers":[2]}]}""");

        assertEquals(List.of(new DocumentOutline.Item("Introduction", 2, 1)), service.refreshOutline(document).items());
        assertEquals(List.of(new DocumentSummary.KeyPoint("First point", List.of(2))),
                service.refreshSummary(document).keyPoints());
        verifyNoInteractions(documents, spaces, billing, mock(com.mora.backend.service.UserService.class), processor, ai);
    }

    @Test
    void startsGenerationForMissingArtifactsOnAnExistingPdf() {
        var space = Space.builder().id(3L).build();
        when(spaces.findWithOwnerByDocumentId(7L)).thenReturn(Optional.of(space));
        when(documents.claimOutline(eq(7L), eq(DocumentStatus.READY), eq(DocumentOutline.Status.PENDING),
                eq(DocumentOutline.Status.READY), any(), any())).thenReturn(1);
        when(documents.claimSummary(eq(7L), eq(DocumentStatus.READY), eq(DocumentSummary.Status.PENDING),
                eq(DocumentSummary.Status.READY), any(), any())).thenReturn(1);

        assertEquals(DocumentOutline.Status.PENDING, service.refreshOutline(document).status());
        assertEquals(DocumentSummary.Status.PENDING, service.refreshSummary(document).status());
        verify(processor).generateRequestedOutline(eq(7L), eq(3L), eq(document.getStorageUrl()), any());
        verify(processor).generateRequestedSummary(eq(7L), eq(3L), any());
    }
}
