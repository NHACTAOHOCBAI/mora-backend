package com.mora.backend.repository;

import com.mora.backend.model.entity.UserSession;
import org.springframework.data.jpa.repository.*;
import java.time.Instant;
import java.util.*;

public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {
    List<UserSession> findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByLastActiveAtDesc(Long userId, Instant now);

    @Modifying @Query("update UserSession s set s.lastActiveAt=:now where s.id=:id and s.revokedAt is null and s.lastActiveAt<:before")
    void touch(UUID id, Instant now, Instant before);

    @Modifying @Query("delete from UserSession s where s.revokedAt<:cutoff or s.expiresAt<:cutoff")
    void purge(Instant cutoff);
}
