package com.mora.backend.service;

import com.mora.backend.model.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Short-lived capability used only by the AI service to read pages for one chat turn. */
@Component
public class ChatPageAccessToken {
    private static final String PURPOSE = "chat-pages";
    private final SecretKey key;
    private final long ttlSeconds;

    public ChatPageAccessToken(@Value("${ai-service.page-token-secret:${jwt.secret}}") String secret,
                               @Value("${ai-service.page-token-ttl-seconds:600}") long ttlSeconds) {
        try {
            key = Keys.hmacShaKeyFor(MessageDigest.getInstance("SHA-256")
                    .digest(secret.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException("Cannot initialize page token key", e); }
        this.ttlSeconds = ttlSeconds;
    }

    public String issue(User user, Long spaceId, List<Long> documentIds, UUID requestId) {
        Instant now = Instant.now();
        return Jwts.builder().claim("purpose", PURPOSE).subject(String.valueOf(user.getId())).issuedAt(java.util.Date.from(now))
                .expiration(java.util.Date.from(now.plusSeconds(ttlSeconds))).claim("spaceId", spaceId)
                .claim("documentIds", documentIds).claim("requestId", String.valueOf(requestId))
                .signWith(key).compact();
    }

    public Claims verify(String token) { return Jwts.parser().require("purpose", PURPOSE).verifyWith(key).build().parseSignedClaims(token).getPayload(); }
}
