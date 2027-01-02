package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.*;
import java.time.Instant;

@Entity @jakarta.persistence.Table(name="user_preferences") @Getter @Setter
public class UserPreferences {
    @Id @Column(name="user_id") private Long id;
    @MapsId @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id")
    @OnDelete(action=OnDeleteAction.CASCADE) private User user;
    public enum Theme { LIGHT, DARK, SYSTEM }
    @Enumerated(EnumType.STRING) private Theme theme = Theme.SYSTEM;
    private boolean spaceInvitation = true;
    private boolean spaceMembers = true;
    private boolean documentReady = true;
    private boolean documentFailed = true;
    private boolean studySets = true;
    private boolean aiQuota = true;
    @CreationTimestamp private Instant createdAt;
    @UpdateTimestamp private Instant updatedAt;

    public boolean allows(NotificationType type) {
        return switch (type) {
            case PLAN_REQUESTED, PLAN_APPROVED, PLAN_REJECTED, ADMIN_SPACE_NOTICE, ADMIN_DOCUMENT_NOTICE -> true;
            case SPACE_INVITATION -> spaceInvitation;
            case SPACE_MEMBER_JOINED, SPACE_MEMBER_LEFT, SPACE_MEMBER_REMOVED -> spaceMembers;
            case DOCUMENT_READY -> documentReady;
            case DOCUMENT_FAILED -> documentFailed;
            case QUIZ_CREATED, FLASHCARD_CREATED -> studySets;
            case AI_QUOTA_WARNING, AI_QUOTA_EXHAUSTED -> aiQuota;
        };
    }
}
