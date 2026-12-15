package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.Instant;

@Entity @Getter @Setter
@Table(name="email_verification_tokens", indexes=@Index(name="idx_email_verification_user", columnList="user_id,created_at"))
public class EmailVerificationToken {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id")
    @OnDelete(action=OnDeleteAction.CASCADE) private User user;
    @Column(unique=true, nullable=false, length=64) private String tokenHash;
    @Column(name="created_at") private Instant createdAt;
    private Instant expiresAt;
    private Instant usedAt;
    private Instant invalidatedAt;
}
