package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.Instant;
import java.util.UUID;

@Entity @Getter @Setter
@Table(name="user_sessions", indexes=@Index(name="idx_user_sessions_active", columnList="user_id,revoked_at,expires_at"))
public class UserSession {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id")
    @OnDelete(action=OnDeleteAction.CASCADE)
    private User user;
    private boolean impersonation;
    private String device;
    private Instant createdAt;
    private Instant lastActiveAt;
    @Column(name="expires_at") private Instant expiresAt;
    @Column(name="revoked_at") private Instant revokedAt;
}
