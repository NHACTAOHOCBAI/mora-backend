package com.mora.backend.service;

import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.entity.AuthProvider;
import com.mora.backend.model.entity.Role;
import com.mora.backend.model.entity.User;
import com.mora.backend.repository.UserRepository;
import com.mora.backend.security.AccountSessions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GoogleSignInTest {
    private final UserRepository users = mock(UserRepository.class);
    private final AccountSessions sessions = mock(AccountSessions.class);
    private final PasswordEncoder passwords = mock(PasswordEncoder.class);
    private final JwtDecoder decoder = mock(JwtDecoder.class);
    private GoogleSignIn signIn;

    @BeforeEach
    void setUp() {
        var transactionManager = mock(PlatformTransactionManager.class);
        when(transactionManager.getTransaction(any())).thenAnswer(call -> new SimpleTransactionStatus());
        signIn = new GoogleSignIn("mora-client", users, sessions, passwords, transactionManager);
        ReflectionTestUtils.setField(signIn, "decoder", decoder);
    }

    @Test
    void createsGoogleAccountWithoutAcceptingLegalDocumentsForTheUser() {
        when(decoder.decode("credential")).thenReturn(claims("mora-client", Instant.now().plusSeconds(60)));
        when(passwords.encode(anyString())).thenReturn("unused-password-hash");
        when(users.saveAndFlush(any(User.class))).thenAnswer(call -> {
            User user = call.getArgument(0);
            user.setId(42L);
            return user;
        });
        when(sessions.issue(any(), eq(false))).thenReturn("mora-session");

        assertEquals("mora-session", signIn.login("credential").getToken());
        verify(users).saveAndFlush(argThat(user -> user.getAuthProvider() == AuthProvider.GOOGLE
                && user.getRole() == Role.ROLE_USER
                && user.getEmail().equals("learner@gmail.com")
                && user.getEmailVerifiedAt() != null
                && user.getTermsAcceptedVersion() == null
                && user.getPrivacyAcceptedVersion() == null));
    }

    @Test
    void findsReturningUserBySubjectEvenWhenEmailHasChanged() {
        when(decoder.decode("credential")).thenReturn(claims("mora-client", Instant.now().plusSeconds(60)));
        when(users.findByGoogleSubject("google-user")).thenReturn(Optional.of(User.builder()
                .id(42L).emailVerifiedAt(java.time.LocalDateTime.now()).googleSubject("google-user").email("old@gmail.com")
                .role(Role.ROLE_USER).password("unused-password-hash").build()));
        when(sessions.issue(any(), eq(false))).thenReturn("mora-session");

        assertEquals("old@gmail.com", signIn.login("credential").getEmail());
        verify(users, never()).existsByEmailIgnoreCase(anyString());
        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void doesNotUseExistingAccountByEmail() {
        when(decoder.decode("credential")).thenReturn(claims("mora-client", Instant.now().plusSeconds(60)));
        when(users.existsByEmailIgnoreCase("learner@gmail.com")).thenReturn(true);

        assertEquals(ErrorCode.GOOGLE_EMAIL_IN_USE,
                assertThrows(AppException.class, () -> signIn.login("credential")).getErrorCode());
        verifyNoInteractions(sessions);
    }

    @Test
    void rejectsWrongAudienceAndExpiredCredentialsBeforeAccountLookup() {
        when(decoder.decode("credential")).thenReturn(
                claims("other-client", Instant.now().plusSeconds(60)),
                claims("mora-client", Instant.now().minusSeconds(1)));

        for (int attempt = 0; attempt < 2; attempt++) {
            assertEquals(ErrorCode.GOOGLE_CREDENTIAL_INVALID,
                    assertThrows(AppException.class, () -> signIn.login("credential")).getErrorCode());
        }
        verifyNoInteractions(users, sessions);
    }

    private Jwt claims(String audience, Instant expiresAt) {
        return Jwt.withTokenValue("credential").header("alg", "RS256")
                .issuer("https://accounts.google.com").subject("google-user")
                .audience(List.of(audience)).expiresAt(expiresAt)
                .claim("email", "Learner@gmail.com").claim("email_verified", true).build();
    }
}
