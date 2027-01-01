package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@org.hibernate.annotations.DynamicUpdate
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @jakarta.persistence.Column(length=12)

    public String displayName() {
        return fullName == null || fullName.isBlank() ? "Thành viên" : fullName;
    }


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Column(name = "google_subject", unique = true, length = 255)
    private String googleSubject;

    public AuthProvider getAuthProvider() {
        return googleSubject == null ? AuthProvider.LOCAL : AuthProvider.GOOGLE;
    }

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "credential_version", nullable = false)
    @org.hibernate.annotations.ColumnDefault("0")
    private long credentialVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_tier", nullable = false, length = 20)
    @Builder.Default
    private PlanTier planTier = PlanTier.FREE;

    @Enumerated(EnumType.STRING)
    @Column(name = "scheduled_plan_tier", length = 20)
    private PlanTier scheduledPlanTier;

    private Boolean downgradeBlocked;

    @Column(name = "plan_period_started_at")
    private LocalDateTime planPeriodStartedAt;

    @Column(name = "plan_period_ends_at")
    private LocalDateTime planPeriodEndsAt;

    @Column(name = "terms_accepted_version", length = 20)
    private String termsAcceptedVersion;

    @Column(name = "terms_accepted_at")
    private LocalDateTime termsAcceptedAt;

    @Column(name = "privacy_accepted_version", length = 20)
    private String privacyAcceptedVersion;

    @Column(name = "privacy_accepted_at")
    private LocalDateTime privacyAcceptedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime emailVerifiedAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
