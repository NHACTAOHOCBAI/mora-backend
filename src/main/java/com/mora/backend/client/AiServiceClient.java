package com.mora.backend.client;

import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mora.backend.service.AiUsageService;
import com.mora.backend.service.AiTraceStore;
import com.mora.backend.model.dto.response.DocumentOutline;
import com.mora.backend.model.dto.response.DocumentSummary;
import com.mora.backend.model.entity.DocumentPage;

@Component
@Slf4j
public class AiServiceClient {

    private final AiUsageService usage;
    private final AiTraceStore traces;

    private final RestTemplate restTemplate = createRestTemplate(Duration.ofMinutes(10));
    private final RestTemplate pdfParseRestTemplate;

    public AiServiceClient(AiUsageService usage, AiTraceStore traces,
                           @Value("${ai-service.pdf-parse-read-timeout-seconds}") long pdfParseReadTimeoutSeconds) {
        if (pdfParseReadTimeoutSeconds <= 0) {
            throw new IllegalArgumentException("AI_PDF_PARSE_READ_TIMEOUT_SECONDS must be positive");
        }
        this.usage = usage;
        this.traces = traces;
        this.pdfParseRestTemplate = createRestTemplate(Duration.ofSeconds(pdfParseReadTimeoutSeconds));
    }

    private static RestTemplate createRestTemplate(Duration readTimeout) {
        var factory = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(readTimeout);
        return new RestTemplate(factory);
    }

    @Value("${ai-service.url:http://localhost:8000}")
    private String aiServiceUrl;

    @Value("${ai-settings.internal-key}")
    private String internalKey;

    public static class PythonChatRequest {
        public String question;
        @JsonProperty("request_id")
        public java.util.UUID requestId;
        @JsonProperty("progress_id")
        public java.util.UUID progressId;
        @JsonProperty("space_id")
        public Long spaceId;
        @JsonProperty("document_id")
        public Long documentId;
        @JsonProperty("document_ids")
        public List<Long> documentIds;
        @JsonProperty("document_scope_explicit")
        public boolean documentScopeExplicit;
        @JsonProperty("trace_enabled")
        public boolean traceEnabled;
        @JsonProperty("document_names")
        public Map<Long, String> documentNames;
        @JsonProperty("user_id")
        public Long userId;
        @JsonProperty("page_access_token")
        public String pageAccessToken;
        public List<HistoryItem> history;
        @JsonProperty("chat_summary")
        public String chatSummary;

        public static class HistoryItem {
            public String sender;
            public String text;
        }
    }

    public static class PythonChatResponse {
        public boolean answerFound;
        public String answer;
        public List<Citation> citations;
        public List<AiUsageService.UsageItem> usage;

        public static class Citation {
            public int pageNumber;
            public String quote;
            public Long documentId;
            public String documentName;
        }
    }

    public PythonChatResponse callChat(PythonChatRequest request) {
        String url = aiServiceUrl + "/api/chat";
        try {
            Object body = request;
            if (internalKey != null && !internalKey.isBlank()) {
                var headers = new org.springframework.http.HttpHeaders();
                headers.set("X-AI-Service-Key", internalKey.trim());
                body = new org.springframework.http.HttpEntity<>(request, headers);
            }
            PythonChatResponse response = restTemplate.postForObject(url, body, PythonChatResponse.class);
            if (response != null) {
                traceChatMilestone(request, 400, "dispatch", "done", null);
                traceChatMilestone(request, 401, "usage", "running", null);
                try {
                    usage.record(response.usage, request.spaceId, request.documentId);
                    traceChatMilestone(request, 402, "usage", "done", "save");
                } catch (RuntimeException error) {
                    traceChatMilestone(request, 402, "usage", "failed", "result");
                    throw error;
                }
            }
            return response;
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            log.error("chat.ai_http request_id={} space_id={} stage=ai outcome=error http_status={}",
                    request.requestId, request.spaceId, e.getStatusCode().value());
            throw new AppException(ErrorCode.AI_ENGINE_ERROR);
        } catch (Exception e) {
            log.error("chat.ai_http request_id={} space_id={} stage=ai outcome=error error_type={}",
                    request.requestId, request.spaceId, e.getClass().getSimpleName());
            throw new AppException(ErrorCode.AI_ENGINE_ERROR);
        }
    }

    private void traceChatMilestone(PythonChatRequest request, int sequence, String step, String state, String target) {
        if (!request.traceEnabled) return;
        try {
            traces.milestone(request.requestId, sequence, step, state, target, Map.of());
        } catch (RuntimeException error) {
            log.debug("Could not record AI trace step {}", step);
        }
    }

    public static class PythonConfigValidationResponse {
        public boolean valid;
        public List<Check> checks;
        public static class Check { public String name; public boolean valid; public String message; }
    }

    public PythonConfigValidationResponse validateConfiguration() {
        try {
            PythonConfigValidationResponse response = restTemplate.postForObject(
                    aiServiceUrl + "/api/config/validate", null, PythonConfigValidationResponse.class);
            if (response != null) return response;
        } catch (Exception error) {
            log.warn("Could not validate AI configuration through AI service", error);
        }
        PythonConfigValidationResponse unavailable = new PythonConfigValidationResponse();
        unavailable.valid = false;
        PythonConfigValidationResponse.Check check = new PythonConfigValidationResponse.Check();
        check.name = "Kết nối Mora";
        check.valid = false;
        check.message = "Không thể kết nối AI service để kiểm tra cấu hình.";
        unavailable.checks = List.of(check);
        return unavailable;
    }

    public static class PythonSummarizeRequest {
        public List<PythonChatRequest.HistoryItem> history;
        @JsonProperty("previous_summary")
        public String previousSummary;

    }

    public static class PythonSummarizeResponse {
        public String summary;
        public List<AiUsageService.UsageItem> usage;
    }

    public PythonSummarizeResponse callSummarize(PythonSummarizeRequest request) {
        String url = aiServiceUrl + "/api/chat/summarize";
        try {
            PythonSummarizeResponse response = restTemplate.postForObject(url, request, PythonSummarizeResponse.class);
            if (response != null) usage.record(response.usage, null, null);
            return response;
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            log.error("Failed to call Python AI service /api/chat/summarize. Error response: {}", e.getResponseBodyAsString(), e);
            throw new AppException(ErrorCode.AI_ENGINE_ERROR);
        } catch (Exception e) {
            log.error("Failed to call Python AI service /api/chat/summarize", e);
            throw new AppException(ErrorCode.AI_ENGINE_ERROR);
        }
    }

    public static class PythonPageResponse {
        public int pageNumber;
        public String text;
    }

    public static class PythonParseResponse {
        public String status;
        public List<PythonPageResponse> pages;
        public List<AiUsageService.UsageItem> usage;
    }

    public List<PythonPageResponse> parsePdf(byte[] pdfBytes, String fileName) {
        String url = aiServiceUrl + "/api/parse";

        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.MULTIPART_FORM_DATA);

        org.springframework.util.LinkedMultiValueMap<String, Object> body = new org.springframework.util.LinkedMultiValueMap<>();
        org.springframework.core.io.ByteArrayResource fileResource = new org.springframework.core.io.ByteArrayResource(pdfBytes) {
            @Override
            public String getFilename() {
                return fileName;
            }
        };
        body.add("file", fileResource);

        org.springframework.http.HttpEntity<org.springframework.util.LinkedMultiValueMap<String, Object>> requestEntity =
                new org.springframework.http.HttpEntity<>(body, headers);

        try {
            PythonParseResponse response = pdfParseRestTemplate.postForObject(url, requestEntity, PythonParseResponse.class);
            if (response != null && "success".equalsIgnoreCase(response.status)
                    && response.pages != null && !response.pages.isEmpty()) {
                int expectedPage = 1;
                for (var page : response.pages) {
                    if (page == null || page.pageNumber != expectedPage++ || page.text == null || page.text.isBlank()) {
                        throw new AppException(ErrorCode.PDF_PROCESSING_FAILED);
                    }
                }
                usage.record(response.usage, null, null);
                return response.pages;
            }
            throw new AppException(ErrorCode.PDF_PROCESSING_FAILED);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to parse PDF through Python AI service", e);
            throw new AppException(ErrorCode.PDF_PROCESSING_FAILED);
        }
    }

    public void indexDocument(Long documentId, Long spaceId, String documentName, List<com.mora.backend.model.entity.DocumentPage> pages) {
        String url = aiServiceUrl + "/api/index";
        
        List<Map<String, Object>> pagesPayload = pages.stream()
                .map(p -> Map.of(
                        "pageNumber", (Object) p.getPageNumber(),
                        "text", (Object) (p.getText() == null ? "" : p.getText())
                ))
                .toList();

        Map<String, Object> request = new java.util.HashMap<>();
        request.put("documentId", documentId);
        request.put("spaceId", spaceId);
        request.put("documentName", documentName);
        request.put("pages", pagesPayload);

        try {
            PythonIndexResponse response = restTemplate.postForObject(url, request, PythonIndexResponse.class);
            if (response != null) usage.record(response.usage, spaceId, documentId);
            log.info("Successfully requested Python AI service to index document ID: {}", documentId);
        } catch (Exception e) {
            log.error("Failed to request Python AI service to index document ID: {}", documentId, e);
            throw new AppException(ErrorCode.AI_ENGINE_ERROR);
        }
    }

    public List<DocumentOutline.Item> generateOutline(Long documentId, Long spaceId, List<DocumentPage> pages) {
        var payload = pages.stream()
                .map(page -> Map.of("pageNumber", page.getPageNumber(), "text", page.getText() == null ? "" : page.getText()))
                .toList();
        var headers = new org.springframework.http.HttpHeaders();
        headers.set("X-AI-Service-Key", internalKey);
        var request = new org.springframework.http.HttpEntity<>(Map.of("pages", payload), headers);
        var response = restTemplate.postForObject(aiServiceUrl + "/api/outline", request, PythonOutlineResponse.class);
        if (response == null || response.items() == null) throw new AppException(ErrorCode.AI_ENGINE_ERROR);
        usage.record(response.usage(), spaceId, documentId);
        return response.items();
    }

    public record PythonOutlineResponse(List<DocumentOutline.Item> items, List<AiUsageService.UsageItem> usage) {}

    public DocumentSummary.Content generateDocumentSummary(Long documentId, Long spaceId, List<DocumentPage> pages) {
        var payload = pages.stream()
                .map(page -> Map.of("pageNumber", page.getPageNumber(), "text", page.getText()))
                .toList();
        var headers = new org.springframework.http.HttpHeaders();
        headers.set("X-AI-Service-Key", internalKey);
        var request = new org.springframework.http.HttpEntity<>(Map.of("pages", payload), headers);
        var response = restTemplate.postForObject(aiServiceUrl + "/api/document-summary", request,
                PythonDocumentSummaryResponse.class);
        if (response == null) throw new AppException(ErrorCode.AI_ENGINE_ERROR);
        usage.record(response.usage(), spaceId, documentId);
        if (response.status() == DocumentSummary.Status.UNAVAILABLE) return null;
        if (response.status() != DocumentSummary.Status.READY || response.summary() == null) {
            throw new AppException(ErrorCode.AI_ENGINE_ERROR);
        }
        return response.summary();
    }

    public record PythonDocumentSummaryResponse(DocumentSummary.Status status, DocumentSummary.Content summary,
                                                List<AiUsageService.UsageItem> usage) {}

    public static class PythonStudyGenerateRequest {
        public Long spaceId;
        public List<Long> documentIds;
        public Integer cardCount;
        public List<StudyContextItem> context;
        public static class StudyContextItem { public Long documentId; public String documentName; public Integer pageNumber; public String text; }
    }
    public static class PythonStudyGenerateResponse {
        public String title;
        public List<StudyFlashcard> flashcards;
        public List<StudyQuizQuestion> quizQuestions;
        public List<AiUsageService.UsageItem> usage;
        public static class StudyCitation { public Long documentId; public String documentName; public Integer pageNumber; public String quote; }
        public static class StudyFlashcard { public String front; public String back; public StudyCitation citation; }
        public static class StudyQuizQuestion { public String question; public List<String> options; public Integer correctOptionIndex; public String explanation; public StudyCitation citation; }
    }

    public PythonStudyGenerateResponse generateStudySet(PythonStudyGenerateRequest request) {
        try {
            PythonStudyGenerateResponse response = restTemplate.postForObject(aiServiceUrl + "/api/study/generate", request, PythonStudyGenerateResponse.class);
            if (response != null) usage.record(response.usage, request.spaceId, null);
            return response;
        } catch (Exception e) {
            log.error("Failed to generate study set through Python AI service", e);
            throw new AppException(ErrorCode.AI_ENGINE_ERROR);
        }
    }

    public static class PythonIndexResponse { public String status; public List<AiUsageService.UsageItem> usage; }
}
