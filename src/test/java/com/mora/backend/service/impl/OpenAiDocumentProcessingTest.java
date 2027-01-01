package com.mora.backend.service.impl;

import com.mora.backend.client.AiServiceClient;
import com.mora.backend.model.dto.response.DocumentSummary;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import com.mora.backend.service.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpenAiDocumentProcessingTest {
    @Mock DocumentRepository documents;
    @Mock DocumentPageRepository pages;
    @Mock StorageService storage;
    @Mock AiServiceClient ai;
    @Mock DocumentOutlineService outlines;
    @Mock DocumentSummaryService summaries;
    Document document;

    @BeforeEach
    void setup() {
        document = Document.builder().id(7L).name("lesson.txt")
                .space(Space.builder().id(1L).build()).build();
        when(documents.findById(7L)).thenReturn(Optional.of(document));
    }

    private DocumentAsyncProcessor processor() {
        return new DocumentAsyncProcessor(org.mockito.Mockito.mock(com.mora.backend.service.NotificationDelivery.class), documents, pages, storage, ai,
                outlines, summaries);
    }

    private void setupUpload() {
        when(documents.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(storage.uploadFile(anyString(), any(), anyString())).thenReturn("https://storage/lesson.txt");
    }

    @Test
    void uploadWithoutPersonalAiSettingsBecomesReadyOnlyAfterIndexing() {
        setupUpload();
        doAnswer(invocation -> {
            assertEquals(DocumentStatus.INDEXING, document.getStatus());
            return null;
        }).when(ai).indexDocument(eq(7L), eq(1L), eq("lesson.txt"), anyList());
        processor().processDocumentAsync(7L, 1L, "lesson".getBytes(), "lesson.txt", "text/plain");
        assertEquals(DocumentStatus.READY, document.getStatus());
        verify(ai).indexDocument(eq(7L), eq(1L), eq("lesson.txt"), anyList());
    }

    @Test
    void startsPdfOutlineAndSummaryAfterDocumentIsReady() {
        setupUpload();
        document.setSummaryStatus(DocumentSummary.Status.PENDING);
        byte[] pdf = {1, 2};
        var page = new AiServiceClient.PythonPageResponse();
        page.pageNumber = 1;
        page.text = "Introduction";
        when(ai.parsePdf(pdf, "lesson.pdf", 1L, 7L)).thenReturn(List.of(page));
        doAnswer(invocation -> {
            assertEquals(DocumentStatus.READY, document.getStatus());
            return null;
        }).when(outlines).generate(7L, 1L, pdf);
        doAnswer(invocation -> {
            assertEquals(DocumentStatus.READY, document.getStatus());
            return null;
        }).when(summaries).generate(eq(7L), eq(1L), anyList());
        processor().processDocumentAsync(7L, 1L, pdf, "lesson.pdf", "application/pdf");
        var order = inOrder(pages, ai, outlines, summaries);
        order.verify(ai).parsePdf(pdf, "lesson.pdf", 1L, 7L);
        order.verify(pages).saveAll(argThat(saved ->
                saved.iterator().next().getPageNumber() == 1
                        && saved.iterator().next().getText().equals("Introduction")));
        order.verify(ai).indexDocument(eq(7L), eq(1L), anyString(), anyList());
        order.verify(outlines).generate(7L, 1L, pdf);
        order.verify(summaries).generate(eq(7L), eq(1L), argThat(saved ->
                saved.size() == 1 && "Introduction".equals(saved.getFirst().getText())));
    }

    @Test
    void failedPdfParseDoesNotPersistPagesOrIndex() {
        setupUpload();
        document.setSummaryStatus(DocumentSummary.Status.PENDING);
        byte[] pdf = {1, 2};
        when(ai.parsePdf(pdf, "lesson.pdf", 1L, 7L)).thenThrow(new IllegalStateException("page 2 unreadable"));
        processor().processDocumentAsync(7L, 1L, pdf, "lesson.pdf", "application/pdf");
        assertEquals(DocumentStatus.FAILED, document.getStatus());
        verifyNoInteractions(pages, outlines, summaries);
        verify(ai, never()).indexDocument(anyLong(), anyLong(), anyString(), anyList());
    }

    @Test
    void failedEmbeddingNeverMarksDocumentReady() {
        setupUpload();
        doThrow(new IllegalStateException("index failure")).when(ai)
                .indexDocument(eq(7L), eq(1L), anyString(), anyList());
        processor().processDocumentAsync(7L, 1L, "lesson".getBytes(), "lesson.txt", "text/plain");
        assertEquals(DocumentStatus.FAILED, document.getStatus());
    }

    @Test
    void retryUsesOriginalPdfAndKeepsDocumentIdentity() {
        String storedUrl = "https://storage/lesson.pdf";
        document.setStorageUrl(storedUrl);
        document.setName("lesson.pdf");
        document.setStatus(DocumentStatus.PARSING);
        byte[] pdf = {1, 2};
        var parsed = new AiServiceClient.PythonPageResponse();
        parsed.pageNumber = 1;
        parsed.text = "Recovered text";
        when(storage.downloadFile(storedUrl)).thenReturn(pdf);
        when(ai.parsePdf(pdf, "lesson.pdf", 1L, 7L)).thenReturn(List.of(parsed));
        when(documents.save(document)).thenReturn(document);

        processor().retryPdfAsync(7L, 1L);

        assertEquals(DocumentStatus.READY, document.getStatus());
        assertEquals(storedUrl, document.getStorageUrl());
        verify(ai).indexDocument(eq(7L), eq(1L), eq("lesson.pdf"), anyList());
        verify(storage, never()).uploadFile(anyString(), any(), anyString());
    }

    @Test
    void retryAfterIndexingFailureDoesNotCreateDuplicatePages() {
        String storedUrl = "https://storage/lesson.pdf";
        document.setStorageUrl(storedUrl);
        document.setStatus(DocumentStatus.PARSING);
        var savedPages = List.of(DocumentPage.builder().pageNumber(1).text("Saved text").build());
        when(storage.downloadFile(storedUrl)).thenReturn(new byte[] {1});
        when(pages.findByDocumentIdOrderByPageNumberAsc(7L)).thenReturn(savedPages);
        when(documents.save(document)).thenReturn(document);

        processor().retryPdfAsync(7L, 1L);

        assertEquals(DocumentStatus.READY, document.getStatus());
        verify(ai).indexDocument(7L, 1L, "lesson.txt", savedPages);
        verify(ai, never()).parsePdf(any(), anyString(), any(), any());
        verify(pages, never()).saveAll(any());
    }

    @Test
    void reindexReusesSavedPagesAndCanBeRepeated() {
        var savedPages = List.of(DocumentPage.builder().pageNumber(2).text("Saved text").build());
        when(pages.findByDocumentIdOrderByPageNumberAsc(7L)).thenReturn(savedPages);
        var service = new DocumentReindexServiceImpl(documents, pages, ai);
        service.reindex(7L);
        service.reindex(7L);
        verify(ai, times(2)).indexDocument(7L, 1L, "lesson.txt", savedPages);
        verifyNoInteractions(storage);
        verify(pages, never()).saveAll(any());
        assertEquals(DocumentStatus.READY, document.getStatus());
    }

    @Test
    void failedReindexDoesNotSetReady() {
        document.setStatus(DocumentStatus.FAILED);
        var savedPages = List.of(DocumentPage.builder().pageNumber(1).text("Saved").build());
        when(pages.findByDocumentIdOrderByPageNumberAsc(7L)).thenReturn(savedPages);
        doThrow(new IllegalStateException("quota")).when(ai).indexDocument(7L, 1L, "lesson.txt", savedPages);
        assertThrows(IllegalStateException.class, () -> new DocumentReindexServiceImpl(documents, pages, ai).reindex(7L));
        assertEquals(DocumentStatus.FAILED, document.getStatus());
        verify(documents, never()).save(any());
    }
}
