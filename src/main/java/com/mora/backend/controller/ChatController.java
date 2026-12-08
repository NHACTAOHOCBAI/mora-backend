package com.mora.backend.controller;

import com.mora.backend.model.dto.request.GroupChatMessageRequest;
import com.mora.backend.model.dto.request.SpaceChatRequest;
import com.mora.backend.model.dto.response.ApiResponse;
import com.mora.backend.model.dto.response.ChatMessageResponse;
import com.mora.backend.model.dto.response.SpaceChatResponse;
import com.mora.backend.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Chat API", description = "Các API liên quan đến Hỏi đáp/Hội thoại với không gian học tập và Chat nhóm")
public class ChatController {

    private final ChatService chatService;
    private final com.mora.backend.service.ChatTurnService chatTurnService;

    @PostMapping("/space/message")
    @Operation(summary = "Gửi tin nhắn trao đổi giữa các thành viên trong nhóm (Không gọi AI)")
    public ResponseEntity<ApiResponse<ChatMessageResponse>> sendGroupMessage(@Valid @RequestBody GroupChatMessageRequest request) {
        ChatMessageResponse response = chatService.sendGroupMessage(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<ChatMessageResponse>builder()
                        .message("Gửi tin nhắn nhóm thành công")
                        .result(response)
                        .build()
        );
    }

    @PostMapping("/space")
    @Operation(summary = "Hỏi đáp trên Không gian học tập sử dụng mô hình AI RAG (@AI Trigger hoặc phím tắt)")
    public ResponseEntity<ApiResponse<SpaceChatResponse>> chatWithSpace(@Valid @RequestBody SpaceChatRequest request) {
        var requestId = request.getRequestId() == null ? UUID.randomUUID() : request.getRequestId();
        String previous = MDC.get("chat_request_id");
        MDC.put("chat_request_id", requestId.toString());
        long started = System.nanoTime();
        log.info("chat.received request_id={} space_id={} stage=http outcome=started", requestId, request.getSpaceId());
        try {
            SpaceChatResponse response = chatTurnService.execute(request);
            log.info("chat.completed request_id={} space_id={} stage=http outcome=returned answer_found={} elapsed_ms={}",
                    requestId, request.getSpaceId(), response.isAnswerFound(),
                    TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started));
            return ResponseEntity.ok(
                    ApiResponse.<SpaceChatResponse>builder()
                            .message("Hỏi đáp trên không gian học tập thành công")
                            .result(response)
                            .build()
            );
        } catch (RuntimeException error) {
            var code = error instanceof AppException appError ? appError.getErrorCode() : null;
            String outcome = code == ErrorCode.CHAT_REQUEST_CONFLICT ? "conflict"
                    : code == ErrorCode.CHAT_REQUEST_PROCESSING ? "processing" : "error";
            log.warn("chat.completed request_id={} space_id={} stage=http outcome={} reason={} elapsed_ms={}",
                    requestId, request.getSpaceId(), outcome, code == null ? error.getClass().getSimpleName() : code,
                    TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started));
            throw error;
        } finally {
            if (previous == null) MDC.remove("chat_request_id");
            else MDC.put("chat_request_id", previous);
        }
    }

    @GetMapping("/space/{spaceId}")
    @Operation(summary = "Lấy toàn bộ lịch sử cuộc trò chuyện của một Không gian học tập (gồm chat nhóm và AI)")
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> getSpaceChatHistory(@PathVariable("spaceId") Long spaceId) {
        List<ChatMessageResponse> history = chatService.getSpaceChatHistory(spaceId);
        return ResponseEntity.ok(
                ApiResponse.<List<ChatMessageResponse>>builder()
                        .message("Lấy lịch sử chat của không gian học tập thành công")
                        .result(history)
                        .build()
        );
    }

    @DeleteMapping("/space/{spaceId}")
    @Operation(summary = "Xóa lịch sử cuộc trò chuyện của một Không gian học tập (Chỉ OWNER hoặc ADMIN)")
    public ResponseEntity<ApiResponse<Void>> clearSpaceChatHistory(@PathVariable("spaceId") Long spaceId) {
        chatService.clearSpaceChatHistory(spaceId);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .message("Xóa lịch sử chat của không gian học tập thành công")
                        .build()
        );
    }
}
