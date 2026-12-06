package com.mora.backend.controller;

import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.entity.AiTraceSetting;
import com.mora.backend.model.entity.Role;
import com.mora.backend.model.entity.User;
import com.mora.backend.repository.*;
import com.mora.backend.service.AiTraceStore;
import com.mora.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AiTraceController {
    private final AiTraceRunRepository runs;
    private final AiTraceSettingRepository settings;
    private final SpaceRepository spaces;
    private final SpaceMemberRepository members;
    private final UserService users;
    private final AiTraceStore store;

    @Value("${ai-settings.internal-key}")
    private String internalKey;

    public record Run(UUID requestId, String question, String status, Instant startedAt, Instant finishedAt) {}
    public record Overview(boolean enabled, boolean canManage, List<Run> runs) {}
    public record Detail(Run run, List<AiTraceStore.Event> events, String completeness) {}
    public record Receipt(String via) {}
    public record Setting(boolean enabled) {}
    public record Batch(UUID requestId, List<AiTraceStore.Event> events) {}

    @GetMapping("/api/spaces/{spaceId}/ai-traces")
    @Transactional(readOnly = true)
    public Overview list(@PathVariable Long spaceId) {
        var user = requireAccess(spaceId);
        boolean admin = user.getRole() == Role.ROLE_ADMIN;
        return new Overview(settings.existsById(spaceId), admin,
                runs.recent(spaceId, admin ? null : user.getId(), AiTraceStore.cutoff(), PageRequest.of(0, 50))
                        .stream().map(run -> summary(run.getId(), run.getQuestion(), run.getStatus(),
                                run.getStartedAt(), run.getFinishedAt())).toList());
    }

    @GetMapping("/api/spaces/{spaceId}/ai-traces/{requestId}")
    @Transactional(readOnly = true)
    public ResponseEntity<Detail> read(@PathVariable Long spaceId, @PathVariable UUID requestId) {
        var user = requireAccess(spaceId);
        return runs.findById(requestId).filter(run -> spaceId.equals(run.getSpaceId())
                        && !run.getStartedAt().isBefore(AiTraceStore.cutoff())
                        && (user.getRole() == Role.ROLE_ADMIN || user.getId().equals(run.getUserId())))
                .map(run -> {
                    var events = store.readEvents(run);
                    return ResponseEntity.ok(new Detail(summary(run.getId(), run.getQuestion(), run.getStatus(),
                            run.getStartedAt(), run.getFinishedAt()), events, AiTraceStore.completeness(events)));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/api/spaces/{spaceId}/ai-traces/{requestId}/receipt")
    @Transactional(readOnly = true)
    public ResponseEntity<Void> receipt(@PathVariable Long spaceId, @PathVariable UUID requestId,
                                       @RequestBody Receipt receipt) {
        var user = requireAccess(spaceId);
        if (!"history".equals(receipt.via()) && !"websocket".equals(receipt.via())) {
            return ResponseEntity.badRequest().build();
        }
        return store.confirmReceipt(requestId, spaceId, user.getId(), receipt.via())
                ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PutMapping("/api/spaces/{spaceId}/ai-traces/settings")
    @Transactional
    public Setting configure(@PathVariable Long spaceId, @RequestBody Setting setting) {
        if (requireAccess(spaceId).getRole() != Role.ROLE_ADMIN) throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        if (setting.enabled()) settings.save(new AiTraceSetting(spaceId));
        else settings.deleteById(spaceId);
        return setting;
    }

    @PostMapping("/api/internal/chat-trace")
    public ResponseEntity<Void> append(@RequestHeader(value = "X-AI-Service-Key", required = false) String key,
                                       @RequestBody Batch batch) {
        if (internalKey == null || internalKey.isBlank() || key == null
                || !MessageDigest.isEqual(internalKey.trim().getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(401).build();
        }
        if (batch.requestId() == null || batch.events() == null || batch.events().size() > AiTraceStore.MAX_EVENTS) {
            return ResponseEntity.badRequest().build();
        }
        store.append(batch.requestId(), batch.events());
        return ResponseEntity.noContent().build();
    }

    private User requireAccess(Long spaceId) {
        var user = users.getCurrentUser();
        var space = spaces.findById(spaceId).orElseThrow(() -> new AppException(ErrorCode.SPACE_NOT_FOUND));
        if (user.getRole() != Role.ROLE_ADMIN && !user.getId().equals(space.getUser().getId())
                && members.findBySpaceIdAndUserId(spaceId, user.getId()).isEmpty()) {
            throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        }
        return user;
    }

    private static Run summary(UUID id, String question, String status, Instant started, Instant finished) {
        return new Run(id, question, AiTraceStore.status(status, started), started, finished);
    }
}
