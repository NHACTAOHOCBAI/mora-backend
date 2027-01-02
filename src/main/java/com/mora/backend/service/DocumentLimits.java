package com.mora.backend.service;

import com.mora.backend.model.entity.*;
import com.mora.backend.repository.SpaceRepository;
import java.time.LocalDateTime;

public final class DocumentLimits {
    private DocumentLimits() {}

    // Project a due downgrade in read-only views without changing the billing cycle.
    public static Integer forSpace(Space space, SpaceRepository spaces) {
        User owner = space.getUser();
        if (owner == null) return PlanTier.FREE.getMaxDocumentsPerSpace();
        if (owner.getRole() == Role.ROLE_ADMIN) return null;
        PlanTier plan = owner.getPlanTier() == null ? PlanTier.FREE : owner.getPlanTier();
        PlanTier next = owner.getScheduledPlanTier();
        if (next != null && owner.getPlanPeriodEndsAt() != null
                && !owner.getPlanPeriodEndsAt().isAfter(LocalDateTime.now())
                && spaces.countByUserId(owner.getId()) <= next.getMaxOwnedSpaces()) {
            plan = next;
        }
        return plan.getMaxDocumentsPerSpace();
    }
}
