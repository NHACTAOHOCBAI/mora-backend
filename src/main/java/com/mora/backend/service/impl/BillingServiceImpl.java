package com.mora.backend.service.impl;
import com.mora.backend.exception.*;
import com.mora.backend.model.dto.request.PlanChangeRequest;
import com.mora.backend.model.dto.response.*;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import com.mora.backend.service.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service @RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {
    private final UserRepository users;
    private final SpaceRepository spaces;
    private final AiUsageEventRepository usage;
    private final PlanUpgradeRepository upgrades;
    private final PlanChangeHistoryRepository history;
    private final jakarta.persistence.EntityManager entityManager;

    @Override
    public List<PlanResponse> getPlans() {
        return Arrays.stream(PlanTier.values()).map(p -> PlanResponse.builder()
                .maxDocumentsPerSpace(p.getMaxDocumentsPerSpace()).code(p).name(p.getDisplayName()).maxOwnedSpaces(p.getMaxOwnedSpaces())
                .tokenLimit(p.getMonthlyTokenLimit()).build()).toList();
    }

    @Override
    @Transactional
    public EntitlementResponse getEntitlement(User user) {
        return response(refresh(user, false));
    }

    @Override
    @Transactional
    public EntitlementResponse changePlan(User actor, PlanChangeRequest request, String source) {
        User user = refresh(actor, true);
        if (isAdmin(user)) throw new AppException(ErrorCode.UNAUTHORIZED);
        PlanTier target = request.plan();
        PlanTier current = user.getPlanTier();
        if (target.ordinal() > current.ordinal() && !"admin".equals(source) && !"approval".equals(source))
            throw new AppException(ErrorCode.UNAUTHORIZED);
        if (target == current || target == user.getScheduledPlanTier()) return response(user);
        var pending = upgrades.findByUserIdAndStatus(user.getId(), PlanUpgrade.Status.PENDING);
        if ("admin".equals(source)) pending.ifPresent(PlanUpgrade::cancel);
        else if (pending.isPresent()) throw new AppException(ErrorCode.UPGRADE_CONFLICT);
        if (target.ordinal() > current.ordinal()) {
            activate(user, target, source, LocalDateTime.now());
        } else {
            if (owned(user) > target.getMaxOwnedSpaces()) throw new AppException(ErrorCode.PLAN_DOWNGRADE_BLOCKED);
            user.setScheduledPlanTier(target);
        }
        user.setDowngradeBlocked(false);
        return response(user);
    }

    @Override
    @Transactional
    public EntitlementResponse cancelScheduledPlan(User actor) {
        User user = refresh(actor, true);
        if (isAdmin(user)) throw new AppException(ErrorCode.UNAUTHORIZED);
        user.setScheduledPlanTier(null);
        user.setDowngradeBlocked(false);
        return response(user);
    }

    @Override
    @Transactional
    public void requireCanCreateSpace(User user) {
        if (isAdmin(user)) return;
        User current = refresh(user, true);
        if (owned(current) >= current.getPlanTier().getMaxOwnedSpaces()) {
            throw new AppException(ErrorCode.SPACE_QUOTA_EXCEEDED);
        }
    }

    @Override
    @Transactional
    public AiAllowance requireCanUseAi(Space space, User actor) {
        User owner = space.getUser();
        if (owner == null) return AiAllowance.NO_OWNER;
        if (isAdmin(owner) || isAdmin(actor)) return AiAllowance.ADMIN_EXEMPT;
        User current = refresh(owner, false);
        if (used(current) >= current.getPlanTier().getMonthlyTokenLimit()) {
            String message = "Space đã hết hạn mức AI. Hạn mức được cấp lại ngày "
                    + current.getPlanPeriodEndsAt().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ".";
            if (actor == null || !current.getId().equals(actor.getId())) {
                message += " Vui lòng liên hệ chủ Space.";
            } else if (current.getPlanTier() != PlanTier.TEAM) {
                message += " Bạn có thể nâng gói trong mục Gói sử dụng.";
            }
            throw new AppException(ErrorCode.AI_TOKEN_QUOTA_EXCEEDED, message);
        }
        return AiAllowance.WITHIN_QUOTA;
    }

    private boolean isAdmin(User user) {
        return user != null && user.getRole() == Role.ROLE_ADMIN;
    }

    private User refresh(User actor, boolean lock) {
        User user = users.findById(actor.getId()).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now();
        if (!lock && (isAdmin(user) || active(user, now))) return user;
        // Re-read after acquiring the lock so concurrent requests see the winning change.
        entityManager.refresh(user, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
        if (isAdmin(user) || active(user, now)) return user;
        PlanTier current = Objects.requireNonNullElse(user.getPlanTier(), PlanTier.FREE);
        PlanTier next = user.getScheduledPlanTier();
        if (next != null && owned(user) > next.getMaxOwnedSpaces()) {
            user.setDowngradeBlocked(true);
            next = null;
        }
        LocalDateTime start = user.getPlanPeriodEndsAt();
        if (start == null || start.isAfter(now)) start = now;
        while (!start.plusMonths(1).isAfter(now)) start = start.plusMonths(1);
        activate(user, next == null ? current : next, "scheduled", start);
        return user;
    }

    private boolean active(User user, LocalDateTime now) {
        return user.getPlanTier() != null && user.getPlanPeriodStartedAt() != null
                && user.getPlanPeriodEndsAt() != null && user.getPlanPeriodEndsAt().isAfter(now);
    }

    private void activate(User user, PlanTier next, String source, LocalDateTime start) {
        PlanTier before = user.getPlanTier();
        user.setPlanTier(next);
        user.setScheduledPlanTier(null);
        user.setPlanPeriodStartedAt(start);
        user.setPlanPeriodEndsAt(start.plusMonths(1));
        if (before != null && before != next) {
            history.save(PlanChangeHistory.builder().userId(user.getId())
                    .fromPlan(before).toPlan(next).source(source).build());
        }
    }

    private long owned(User user) {
        return spaces.countByUserId(user.getId());
    }

    private long used(User user) {
        return usage.sumTokensByUserAndCreatedAtGreaterThanEqual(user.getId(), user.getPlanPeriodStartedAt());
    }

    private EntitlementResponse response(User user) {
        var result = EntitlementResponse.builder().ownedSpaces(owned(user));
        if (isAdmin(user)) return result.unlimited(true).planName("Quản trị viên").build();
        upgrades.findByUserIdAndStatus(user.getId(), PlanUpgrade.Status.PENDING)
                .ifPresent(r -> result.pendingUpgrade(UpgradeView.of(r)));
        long tokens = used(user);
        PlanTier plan = user.getPlanTier();
        return result.maxDocumentsPerSpace(plan.getMaxDocumentsPerSpace()).plan(plan).planName(plan.getDisplayName()).maxOwnedSpaces(plan.getMaxOwnedSpaces())
                .tokenLimit(plan.getMonthlyTokenLimit()).tokensUsed(tokens)
                .tokensRemaining(Math.max(0, plan.getMonthlyTokenLimit() - tokens))
                .periodStartedAt(user.getPlanPeriodStartedAt()).periodEndsAt(user.getPlanPeriodEndsAt())
                .downgradeBlocked(Boolean.TRUE.equals(user.getDowngradeBlocked()))
                .scheduledPlan(user.getScheduledPlanTier()).build();
    }
}
