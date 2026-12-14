package com.mora.backend.repository;

import com.mora.backend.model.entity.*;
import java.util.*;
import java.time.Instant;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    long countByRecipientIdAndDeletedAtIsNullAndReadAtIsNull(Long user);
    boolean existsByRecipientIdAndEventKey(Long user, String key);
    Optional<Notification> findByRecipientIdAndEventKey(Long user, String key);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Notification> findByIdAndRecipientIdAndDeletedAtIsNull(Long id, Long user);

    @Query("""
        select n from Notification n where n.recipient.id = :uid and n.deletedAt is null
        and (:unread = false or n.readAt is null) and n.type in :types
        and (n.createdAt < :time or (n.createdAt = :time and n.id < :id))
        order by n.createdAt desc, n.id desc
        """)
    List<Notification> inbox(Long uid, boolean unread, Collection<NotificationType> types,
                             Instant time, Long id, Pageable page);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Notification n set n.readAt = :now where n.recipient.id = :uid and n.deletedAt is null and n.readAt is null")
    int readAll(Long uid, Instant now);
}
