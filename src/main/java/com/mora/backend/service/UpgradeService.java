package com.mora.backend.service;

import com.mora.backend.exception.*;
import com.mora.backend.model.entity.*;
import com.mora.backend.model.entity.PlanUpgrade.Status;
import com.mora.backend.model.dto.request.PlanChangeRequest;
import com.mora.backend.model.dto.response.UpgradeView;
import com.mora.backend.repository.PlanUpgradeRepository;
import jakarta.persistence.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import java.time.LocalDateTime;
import java.util.*;

@Service @RequiredArgsConstructor @Transactional
public class UpgradeService {
    private final PlanUpgradeRepository requests;
    private final EntityManager em;
    private final BillingService billing;
    private final NotificationDelivery delivery;
    private final UserService users;

    private User admin() {
        User actor = users.getCurrentUser();
        if (actor.getRole() != Role.ROLE_ADMIN) throw new AppException(ErrorCode.UNAUTHORIZED);
        return actor;
    }

    // Always lock the account first, including when two admins review the same request.
    private User lock(Long id) {
        User user = em.find(User.class, id);
        if (user == null) throw new AppException(ErrorCode.USER_NOT_FOUND);
        em.refresh(user, LockModeType.PESSIMISTIC_WRITE);
        return user;
    }

    private PlanUpgrade pending(Long uid, Long id) {
        return requests.findByUserIdAndStatus(uid, Status.PENDING)
                .filter(r -> r.getId().equals(id)).orElseThrow(() -> new AppException(ErrorCode.UPGRADE_CONFLICT));
    }

    public UpgradeView submit(PlanTier target) {
        User user = lock(users.getCurrentUser().getId());
        var entitlement = billing.getEntitlement(user);
        if (entitlement.isUnlimited() || target == null || target.ordinal() <= user.getPlanTier().ordinal())
            throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        if (user.getScheduledPlanTier() != null || entitlement.getPendingUpgrade() != null)
            throw new AppException(ErrorCode.UPGRADE_CONFLICT);
        var request = requests.save(PlanUpgrade.builder().user(user).currentPlan(user.getPlanTier())
                .requestedPlan(target).status(Status.PENDING).createdAt(LocalDateTime.now()).build());
        delivery.upgrade(request);
        return UpgradeView.of(request);
    }

    public UpgradeView cancel(Long id) {
        var user = lock(users.getCurrentUser().getId());
        var request = pending(user.getId(), id);
        request.cancel();
        return UpgradeView.of(request);
    }

    public UpgradeView review(Long id, boolean approve, String reason) {
        User reviewer = admin();
        User user = lock(requests.ownerId(id).orElseThrow(() -> new AppException(ErrorCode.UPGRADE_NOT_FOUND)));
        var request = pending(user.getId(), id);
        if (approve) {
            billing.getEntitlement(user);
            if (user.getRole() == Role.ROLE_ADMIN || !user.isActive() || user.getPlanTier() != request.getCurrentPlan()
                    || user.getScheduledPlanTier() != null) throw new AppException(ErrorCode.UPGRADE_CONFLICT);
            request.setStatus(Status.APPROVED);
            billing.changePlan(user, new PlanChangeRequest(request.getRequestedPlan()), "approval");
        } else {
            if (reason == null || reason.isBlank() || reason.length() > 500)
                throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
            request.setStatus(Status.REJECTED);
            request.setRejectionReason(reason.strip());
        }
        request.setReviewer(reviewer);
        request.setReviewedAt(LocalDateTime.now());
        delivery.upgrade(request);
        return UpgradeView.of(request);
    }

    public record Results(List<UpgradeView> items, long total) {}

    @Transactional(readOnly=true)
    public Results list(boolean all, Status status, PlanTier plan, String q, int page, int limit) {
        if (page < 0 || page > 1000000 || limit < 1 || limit > 50) throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        if (all) admin();
        var sort = Sort.by(status == Status.PENDING ? Sort.Direction.ASC : Sort.Direction.DESC, "createdAt", "id");
        var paging = PageRequest.of(page, limit, sort);
        var rows = all ? requests.search(status, plan, q.strip(), paging)
                : requests.findByUserId(users.getCurrentUser().getId(), paging);
        return new Results(rows.map(UpgradeView::of).getContent(), rows.getTotalElements());
    }

    @Transactional(readOnly=true)
    public UpgradeView detail(Long id) {
        admin();
        return UpgradeView.of(requests.findById(id).orElseThrow(() -> new AppException(ErrorCode.UPGRADE_NOT_FOUND)));
    }

    @Transactional(readOnly=true)
    public Map<Status, Long> stats() {
        admin();
        var totals = new EnumMap<Status, Long>(Status.class);
        for (Status status : Status.values()) totals.put(status, requests.countByStatus(status));
        return totals;
    }
}
