package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="plan_upgrade_requests")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class PlanUpgrade {
    public enum Status { PENDING, APPROVED, REJECTED, CANCELLED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="user_id") private User user;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private PlanTier currentPlan;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private PlanTier requestedPlan;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Status status;
    @Column(nullable=false) private LocalDateTime createdAt;
    @ManyToOne @JoinColumn(name="reviewed_by") private User reviewer;
    private LocalDateTime reviewedAt;
    @Column(length=500) private String rejectionReason;
    private LocalDateTime cancelledAt;

    public void cancel() {
        status = Status.CANCELLED;
        cancelledAt = LocalDateTime.now();
    }
}
