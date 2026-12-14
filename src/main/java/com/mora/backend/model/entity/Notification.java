package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "notifications",
    uniqueConstraints = @UniqueConstraint(columnNames = {"recipient_id", "event_key"}),
    indexes = {
        @Index(columnList = "recipient_id,deleted_at,created_at,id"),
        @Index(columnList = "recipient_id,deleted_at,read_at")
    })
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User recipient;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User actor;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private NotificationType type;
    private Long spaceId;
    private Long targetId;
    @Column(name = "event_key", nullable = false)
    private String eventKey;
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String,String> metadata;
    @Column(name = "read_at")
    private Instant readAt;
    @Column(name = "deleted_at")
    private Instant deletedAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
