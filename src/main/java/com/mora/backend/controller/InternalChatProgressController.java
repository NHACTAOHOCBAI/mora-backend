package com.mora.backend.controller;

import com.mora.backend.service.AiChatProgress;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/internal/chat-progress")
public class InternalChatProgressController {
    private final AiChatProgress progress;
    @Value("${ai-settings.internal-key}")
    private String internalKey;

    @PostMapping
    public ResponseEntity<Void> update(@RequestHeader(value = "X-AI-Service-Key", required = false) String supplied,
                                       @RequestBody Update request) {
        if (internalKey == null || internalKey.isBlank() || supplied == null ||
                !MessageDigest.isEqual(internalKey.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(401).build();
        }
        if (request.requestId() == null || !progress.report(request.requestId(), request.stage())) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.noContent().build();
    }

    public record Update(UUID requestId, String stage) {}
}
