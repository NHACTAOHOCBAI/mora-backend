package com.mora.backend.model.dto.response;

import com.mora.backend.model.entity.*;
import java.time.LocalDateTime;

public record UpgradeView(Long id, Long userId, String name, String email, PlanTier currentPlan,
        PlanTier requestedPlan, PlanUpgrade.Status status, LocalDateTime createdAt,
        String reviewedBy, LocalDateTime reviewedAt, String rejectionReason, LocalDateTime cancelledAt) {
    public static UpgradeView of(PlanUpgrade r) {
        User owner = r.getUser();
        return new UpgradeView(r.getId(), owner.getId(), owner.displayName(), owner.getEmail(),
            r.getCurrentPlan(), r.getRequestedPlan(), r.getStatus(), r.getCreatedAt(),
            r.getReviewer() == null ? null : r.getReviewer().displayName(), r.getReviewedAt(),
            r.getRejectionReason(), r.getCancelledAt());
    }
}
