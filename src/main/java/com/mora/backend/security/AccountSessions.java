package com.mora.backend.security;

import com.mora.backend.exception.*;
import com.mora.backend.model.entity.UserSession;
import com.mora.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.*;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor @Transactional
public class AccountSessions {
    private final UserSessionRepository sessions;
    private final UserRepository users;
    private final JwtTokenProvider jwt;
    private final ApplicationEventPublisher events;

    public record Current(UUID id, boolean impersonation) {}
    public record Device(UUID id, boolean current, boolean impersonation, String device,
                         Instant createdAt, Instant lastActiveAt, Instant expiresAt) {}

    public static Current current() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getDetails() instanceof Current c)) throw new AppException(ErrorCode.UNAUTHENTICATED);
        return c;
    }

    public static void requireOwner() {
        if (current().impersonation()) throw new AppException(ErrorCode.UNAUTHORIZED);
    }

    static String describe(String agent) {
        if (agent == null) return "Thiết bị chưa xác định";
        String browser = agent.contains("Edg") ? "Edge" : agent.contains("OPR/") ? "Opera" :
            agent.matches(".*(Firefox|FxiOS)/.*") ? "Firefox" : agent.matches(".*(Chrome|CriOS)/.*") ? "Chrome" :
            agent.contains("Safari") ? "Safari" : "Trình duyệt khác";
        String os = agent.contains("Android") ? "Android" : agent.contains("iPhone") ? "iOS" :
            agent.contains("iPad") ? "iPadOS" : agent.contains("Windows") ? "Windows" :
            agent.contains("Macintosh") ? "macOS" : agent.contains("Linux") ? "Linux" : "Hệ điều hành khác";
        String kind = agent.contains("Mobile") && !os.equals("iPadOS") ? "Điện thoại" :
            os.equals("iPadOS") || os.equals("Android") ? "Máy tính bảng" : "Máy tính";
        return kind + " · " + browser + " trên " + os;
    }

    public String issue(UserDetails details, boolean impersonation) {
        var user = users.findForPasswordReset(Long.valueOf(details.getUsername())).orElseThrow();
        if (!user.isActive() || !(details instanceof AccountPrincipal p) || p.getCredentialVersion() != user.getCredentialVersion())
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        var row = new UserSession();
        row.setUser(user);
        row.setImpersonation(impersonation);
        row.setDevice(describe(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs
            ? attrs.getRequest().getHeader("User-Agent") : null));
        var now = Instant.now();
        row.setCreatedAt(now);
        row.setLastActiveAt(now);
        row.setExpiresAt(now.plusMillis(jwt.lifetime()));
        return jwt.generateToken(sessions.save(row).getId(), p);
    }

    public Current validate(JwtTokenProvider.Token token, UserDetails user) {
        if (!token.matches(user)) throw new AppException(ErrorCode.UNAUTHENTICATED);
        var id = token.sessionId();
        var row = sessions.findById(id).orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        var now = Instant.now();
        if (!row.getUser().getId().toString().equals(user.getUsername()) || row.getRevokedAt() != null
                || !row.getExpiresAt().isAfter(now)) throw new AppException(ErrorCode.UNAUTHENTICATED);
        if (row.getLastActiveAt().isBefore(now.minusSeconds(300))) sessions.touch(id, now, now.minusSeconds(300));
        return new Current(id, row.isImpersonation());
    }

    private List<UserSession> active(Long uid) {
        return sessions.findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByLastActiveAtDesc(uid, Instant.now());
    }

    public List<Device> list(Long uid) {
        requireOwner();
        return active(uid).stream().map(s -> new Device(s.getId(), s.getId().equals(current().id()),
            s.isImpersonation(), s.getDevice(), s.getCreatedAt(), s.getLastActiveAt(), s.getExpiresAt())).toList();
    }

    public void revoke(Long uid, UUID id) {
        if (id != null) {
            requireOwner();
            if (id.equals(current().id())) throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        }
        var row = sessions.findById(id == null ? current().id() : id)
            .filter(s -> s.getUser().getId().equals(uid)).orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));
        end(row);
    }

    private void end(UserSession s) {
        s.setRevokedAt(Instant.now());
        events.publishEvent(new SessionSockets.Revoked(s.getId()));
    }

    public void revokeAll(Long uid) {
        active(uid).forEach(this::end);
    }

    @Scheduled(cron="0 30 3 * * *")
    public void purge() { sessions.purge(Instant.now().minus(Duration.ofDays(30))); }
}
