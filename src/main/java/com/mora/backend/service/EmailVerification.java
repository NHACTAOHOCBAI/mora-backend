package com.mora.backend.service;

import com.mora.backend.exception.*;
import com.mora.backend.model.entity.EmailVerificationToken;
import com.mora.backend.repository.UserRepository;
import jakarta.persistence.EntityManager;
import java.security.SecureRandom;
import java.time.*;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.mora.backend.service.impl.PasswordRecoveryServiceImpl.hash;

@Service @Transactional @RequiredArgsConstructor
public class EmailVerification {
    private final UserRepository users;
    private final EntityManager em;
    private final Clock clock;
    private final PasswordRecoveryMail mail;
    private final SecureRandom random = new SecureRandom();

    public void send(Long uid) {
        var user = users.findForPasswordReset(uid).orElseThrow();
        if (user.getEmailVerifiedAt() != null) throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        var now = clock.instant();
        var recent = em.createQuery("from EmailVerificationToken t where t.user.id=:uid and t.createdAt>:since", EmailVerificationToken.class)
            .setParameter("uid", uid).setParameter("since", now.minusSeconds(3600)).getResultList();
        if (recent.size() >= 5 || recent.stream().anyMatch(t -> t.getCreatedAt().isAfter(now.minusSeconds(60))))
            throw new AppException(ErrorCode.RECOVERY_RATE_LIMITED);
        recent.stream().filter(t -> t.getInvalidatedAt() == null).forEach(t -> t.setInvalidatedAt(now));
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        var token = new EmailVerificationToken();
        token.setUser(user);
        token.setTokenHash(hash(raw));
        token.setCreatedAt(now);
        token.setExpiresAt(now.plusSeconds(1800));
        em.persist(token);
        mail.verifyEmail(user.getEmail(), raw);
    }

    public void verify(String raw) {
        if (raw == null || !raw.matches("[A-Za-z0-9_-]{43}")) throw new AppException(ErrorCode.EMAIL_LINK_INVALID);
        var uid = em.createQuery("select t.user.id from EmailVerificationToken t where t.tokenHash=:digest", Long.class)
            .setParameter("digest", hash(raw)).getSingleResultOrNull();
        if (uid == null) throw new AppException(ErrorCode.EMAIL_LINK_INVALID);
        var user = users.findForPasswordReset(uid).orElseThrow(() -> new AppException(ErrorCode.EMAIL_LINK_INVALID));
        var token = em.createQuery("from EmailVerificationToken t where t.tokenHash=:digest", EmailVerificationToken.class)
            .setParameter("digest", hash(raw)).getSingleResultOrNull();
        var now = clock.instant();
        if (!user.isActive() || user.getEmailVerifiedAt() != null || token == null || token.getUsedAt() != null
                || token.getInvalidatedAt() != null || !token.getExpiresAt().isAfter(now))
            throw new AppException(ErrorCode.EMAIL_LINK_INVALID);
        token.setUsedAt(now);
        user.setEmailVerifiedAt(LocalDateTime.now(clock));
    }

    @org.springframework.scheduling.annotation.Scheduled(cron="0 0 4 * * *")
    public void purge() {
        em.createQuery("delete from EmailVerificationToken t where t.expiresAt<:cutoff")
            .setParameter("cutoff", clock.instant().minusSeconds(86400)).executeUpdate();
    }
}
