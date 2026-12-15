package com.mora.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.time.Instant;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @PostConstruct
    void validateConfiguration() {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET must contain at least 32 bytes");
        }
        if (jwtExpiration <= 0) {
            throw new IllegalStateException("JWT_EXPIRATION_MS must be greater than zero");
        }
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = this.secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public record Token(String userId, UUID sessionId, long credentialVersion, Instant expiry) {
        public boolean matches(UserDetails details) {
            return details instanceof AccountPrincipal account && account.isEnabled()
                    && userId.equals(account.getUsername()) && credentialVersion == account.getCredentialVersion()
                    && expiry.isAfter(Instant.now());
        }
    }

    public Token parse(String token) {
        Claims claims = extractAllClaims(token);
        if (!Integer.valueOf(3).equals(claims.get("tokenVersion", Integer.class)))
            throw new IllegalArgumentException("Please sign in again");
        Long.parseLong(claims.getSubject());
        return new Token(claims.getSubject(), UUID.fromString(claims.get("sid", String.class)),
                claims.get("credentialVersion", Number.class).longValue(), claims.getExpiration().toInstant());
    }

    public long lifetime() { return jwtExpiration; }

    public String generateToken(UUID sessionId, AccountPrincipal account) {
        return Jwts.builder()
                .claim("sid", sessionId.toString())
                .claim("tokenVersion", 3)
                .claim("credentialVersion", account.getCredentialVersion())
                .subject(account.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey())
                .compact();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
