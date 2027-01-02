package com.mora.backend.service;

import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.dto.response.AuthResponse;
import com.mora.backend.model.entity.Role;
import com.mora.backend.model.entity.User;
import com.mora.backend.repository.UserRepository;
import com.mora.backend.security.AccountPrincipal;
import com.mora.backend.security.AccountSessions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class GoogleSignIn {
    private static final Set<String> ISSUERS = Set.of("https://accounts.google.com", "accounts.google.com");

    private final String clientId;
    private final JwtDecoder decoder;
    private final UserRepository users;
    private final AccountSessions sessions;
    private final PasswordEncoder passwords;
    private final TransactionTemplate transactions;

    public GoogleSignIn(@Value("${auth.google.client-id:}") String clientId, UserRepository users,
                        AccountSessions sessions, PasswordEncoder passwords,
                        PlatformTransactionManager transactionManager) {
        this.clientId = clientId.strip();
        this.decoder = this.clientId.isEmpty() ? null : NimbusJwtDecoder
                .withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs").build();
        this.users = users;
        this.sessions = sessions;
        this.passwords = passwords;
        this.transactions = new TransactionTemplate(transactionManager);
    }

    public AuthResponse login(String credential) {
        Jwt identity = verify(credential);
        AuthResponse result = authenticate(identity);
        if (result == null) throw new AppException(ErrorCode.EMAIL_NOT_VERIFIED);
        return result;
    }

    private AuthResponse authenticate(Jwt identity) {
        try {
            return transactions.execute(status -> {
                User user = users.findByGoogleSubject(identity.getSubject())
                        .orElseGet(() -> createAccount(identity));
                return issueSession(user);
            });
        } catch (DataIntegrityViolationException conflict) {
            // Another request can commit the first sign-in or a registration for this email.
            return transactions.execute(status -> {
                var existing = users.findByGoogleSubject(identity.getSubject());
                if (existing.isPresent()) return issueSession(existing.get());
                if (users.existsByEmailIgnoreCase(email(identity))) {
                    throw new AppException(ErrorCode.GOOGLE_EMAIL_IN_USE);
                }
                throw conflict;
            });
        }
    }

    private Jwt verify(String credential) {
        if (decoder == null) throw new AppException(ErrorCode.GOOGLE_SIGN_IN_UNAVAILABLE);
        Jwt identity;
        try {
            identity = decoder.decode(credential);
        } catch (JwtException | IllegalArgumentException invalid) {
            throw new AppException(ErrorCode.GOOGLE_CREDENTIAL_INVALID);
        }
        String issuer = identity.getClaimAsString("iss");
        String subject = identity.getSubject();
        if (issuer == null || !ISSUERS.contains(issuer)
                || identity.getAudience() == null || !identity.getAudience().contains(clientId)
                || identity.getExpiresAt() == null || !identity.getExpiresAt().isAfter(Instant.now())
                || subject == null || subject.isBlank() || subject.length() > 255) {
            throw new AppException(ErrorCode.GOOGLE_CREDENTIAL_INVALID);
        }
        return identity;
    }

    private User createAccount(Jwt identity) {
        String email = email(identity);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new AppException(ErrorCode.GOOGLE_EMAIL_IN_USE);
        }
        String name = identity.getClaimAsString("name");
        if (name == null || name.isBlank()) name = "Thành viên Mora";
        name = name.strip();
        if (name.codePointCount(0, name.length()) > 100) {
            name = name.substring(0, name.offsetByCodePoints(0, 100));
        }
        String hostedDomain = identity.getClaimAsString("hd");
        boolean googleManagesEmail = email.endsWith("@gmail.com")
                || (hostedDomain != null && !hostedDomain.isBlank());
        return users.saveAndFlush(User.builder()
                .googleSubject(identity.getSubject())
                .email(email)
                .fullName(name)
                .role(Role.ROLE_USER)
                .emailVerifiedAt(googleManagesEmail ? LocalDateTime.now() : null)
                .password(passwords.encode(UUID.randomUUID().toString()))
                .build());
    }

    private static String email(Jwt identity) {
        String email = identity.getClaimAsString("email");
        if (!Boolean.TRUE.equals(identity.getClaimAsBoolean("email_verified")) || email == null
                || email.isBlank() || email.length() > 100) {
            throw new AppException(ErrorCode.GOOGLE_CREDENTIAL_INVALID);
        }
        return email.toLowerCase(Locale.ROOT);
    }

    private AuthResponse issueSession(User user) {
        if (!user.isActive()) throw new AppException(ErrorCode.ACCOUNT_LOCKED);
        // Commit a new account before reporting the verification requirement.
        if (user.getEmailVerifiedAt() == null) return null;
        return AuthResponse.builder()
                .token(sessions.issue(new AccountPrincipal(user), false))
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();
    }
}
