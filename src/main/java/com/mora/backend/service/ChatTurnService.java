package com.mora.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.dto.request.SpaceChatRequest;
import com.mora.backend.model.dto.response.SpaceChatResponse;
import com.mora.backend.model.entity.Role;
import com.mora.backend.repository.SpaceRepository;
import com.mora.backend.repository.SpaceMemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/** Persistent claim for a user/space/request. Each claim is committed before AI work starts. */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatTurnService {
    private final JdbcTemplate jdbc;
    private final PlatformTransactionManager transactions;
    private final UserService users;
    private final ChatService chat;
    // Spring Boot 4 configures Jackson 3 for HTTP. This service uses Jackson 2
    // only for stable persistence hashing and stored-response deserialization.
    private final ObjectMapper mapper = new ObjectMapper();
    private final SpaceRepository spaces;
    private final SpaceMemberRepository members;

    @Value("${ai-service.chat-turn-lease-seconds:900}")
    void configureLease(long seconds) {
        if (seconds <= 610) throw new IllegalArgumentException("Chat turn lease must exceed the AI client timeouts");
        leaseSeconds = seconds;
    }

    private long leaseSeconds = 900;

    public SpaceChatResponse execute(SpaceChatRequest request) {
        if (request.getRequestId() == null) return chat.chatWithSpace(request);
        var principal = users.getCurrentUser();
        long user = principal.getId();
        var accessTransaction = new TransactionTemplate(transactions);
        accessTransaction.executeWithoutResult(status -> {
            var space = spaces.findById(request.getSpaceId()).orElseThrow(() -> new AppException(ErrorCode.SPACE_NOT_FOUND));
            if (principal.getRole() != Role.ROLE_ADMIN &&
                    (space.getUser() == null || !space.getUser().getId().equals(user)) &&
                    members.findBySpaceIdAndUserId(request.getSpaceId(), user).isEmpty())
                throw new AppException(ErrorCode.UNAUTHORIZED);
        });
        String id = request.getRequestId().toString();
        String hash;
        try {
            var input = mapper.writeValueAsBytes(java.util.Arrays.asList(request.getQuestion(), request.getDocumentIds(), request.getHistory()));
            hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input));
        } catch (Exception e) { throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER); }
        var tx = new TransactionTemplate(transactions);
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        var attempt = UUID.randomUUID();
        var claim = tx.execute(status -> {
            int inserted = jdbc.update("""
                    INSERT INTO ai_chat_turns (user_id, space_id, request_id, content_hash, status, attempt_id, lease_expires_at)
                    VALUES (?, ?, ?, ?, 'PROCESSING', ?, ?) ON CONFLICT DO NOTHING
                    """, user, request.getSpaceId(), id, hash, attempt.toString(),
                    OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(leaseSeconds));
            var row = jdbc.queryForMap("""
                    SELECT content_hash, status, response_json,
                           (lease_expires_at IS NULL OR lease_expires_at <= CURRENT_TIMESTAMP) AS expired
                    FROM ai_chat_turns WHERE user_id=? AND space_id=? AND request_id=? FOR UPDATE
                    """, user, request.getSpaceId(), id);
            if (!hash.equals(row.get("content_hash"))) throw new AppException(ErrorCode.CHAT_REQUEST_CONFLICT);
            if (inserted == 1) return "CLAIMED";
            String state = (String) row.get("status");
            if ("COMPLETED".equals(state)) return (String) row.get("response_json");
            if ("FAILED".equals(state) || Boolean.TRUE.equals(row.get("expired"))) {
                jdbc.update("""
                        UPDATE ai_chat_turns SET status='PROCESSING', attempt_id=?, lease_expires_at=?
                        WHERE user_id=? AND space_id=? AND request_id=?
                        """, attempt.toString(), OffsetDateTime.now(ZoneOffset.UTC).plusSeconds(leaseSeconds),
                        user, request.getSpaceId(), id);
                return "CLAIMED";
            }
            return "PROCESSING";
        });
        if (!"CLAIMED".equals(claim) && !"PROCESSING".equals(claim)) {
            try {
                var response = mapper.readValue(claim, SpaceChatResponse.class);
                log.info("chat.replayed request_id={} space_id={} stage=claim outcome=cached", id, request.getSpaceId());
                return response;
            }
            catch (Exception e) { throw new AppException(ErrorCode.AI_ENGINE_ERROR); }
        }
        if ("PROCESSING".equals(claim)) throw new AppException(ErrorCode.CHAT_REQUEST_PROCESSING);
        try {
            return chat.chatWithSpace(request, attempt);
        } catch (RuntimeException e) {
            try {
                tx.executeWithoutResult(status -> jdbc.update("""
                        UPDATE ai_chat_turns SET status='FAILED', lease_expires_at=NULL
                        WHERE user_id=? AND space_id=? AND request_id=? AND status='PROCESSING' AND attempt_id=?
                        """, user, request.getSpaceId(), id, attempt.toString()));
            } catch (RuntimeException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
    }
}
