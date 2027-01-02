package com.mora.backend.service;

import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import static com.mora.backend.model.entity.NotificationType.*;

@Service @RequiredArgsConstructor @Slf4j
public class NotificationDelivery {
    private final NotificationRepository inbox;
    private final SpaceMemberRepository members;
    private final ApplicationEventPublisher events;
    private final SimpMessagingTemplate socket;
    private final EntityManager em;
    private final BillingService billing;

    public record Change(Long userId, Long id, String event) {}

    public void signal(Long uid, Long id, String event) {
        events.publishEvent(new Change(uid, id, event));
    }

    @TransactionalEventListener
    public void send(Change change) {
        try {
            socket.convertAndSendToUser(change.userId().toString(), "/queue/notifications", change);
        } catch (RuntimeException e) {
            log.warn("Notification refresh failed for {}", change.id(), e);
        }
    }

    private void create(Long uid, User actor, NotificationType type, Long space, Long target, String key) {
        if (uid == null) return;
        var preferences = em.find(UserPreferences.class, uid);
        if (preferences != null && !preferences.allows(type)) {
            signal(uid, null, "NOTIFICATION_UPDATED");
            return;
        }
        if (inbox.existsByRecipientIdAndEventKey(uid, key)) return;
        insert(uid, actor, type, space, target, key);
    }

    private void insert(Long uid, User actor, NotificationType type, Long space, Long target, String key) {
        Notification n = inbox.save(Notification.builder().recipient(em.getReference(User.class, uid))
            .actor(actor).type(type).spaceId(space).targetId(target).eventKey(key)
            .createdAt(Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS)).build());
        signal(uid, n.getId(), "NOTIFICATION_CREATED");
    }

    public void upgrade(PlanUpgrade request) {
        String plan = request.getRequestedPlan().getDisplayName();
        if (request.getStatus() == PlanUpgrade.Status.PENDING) {
            String message = request.getUser().displayName() + " yêu cầu nâng từ "
                    + request.getCurrentPlan().getDisplayName() + " lên " + plan + ".";
            em.createQuery("select u from User u where u.role = :role and u.active = true", User.class)
                    .setParameter("role", Role.ROLE_ADMIN).getResultList()
                    .forEach(admin -> planNotice(admin, request, PLAN_REQUESTED, message));
        } else {
            boolean approved = request.getStatus() == PlanUpgrade.Status.APPROVED;
            planNotice(request.getUser(), request, approved ? PLAN_APPROVED : PLAN_REJECTED,
                    "Yêu cầu nâng lên " + plan + (approved ? " đã được duyệt. Gói mới đã có hiệu lực."
                    : " đã bị từ chối. Xem lý do trong lịch sử yêu cầu."));
        }
    }

    private void planNotice(User recipient, PlanUpgrade request, NotificationType type, String message) {
        var notice = inbox.save(Notification.builder().recipient(recipient).type(type).targetId(request.getId())
                .eventKey("plan:" + request.getId() + ":" + type)
                .metadata(java.util.Map.of("title", "Yêu cầu nâng gói", "message", message))
                .createdAt(Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS)).build());
        signal(recipient.getId(), notice.getId(), "PLAN_UPDATED");
    }

    public void invitation(SpaceMemberInvitation invite) {
        Long uid = invite.getInvitee().getId();
        String key = "invite:" + invite.getId();
        if (invite.getStatus() == InvitationStatus.PENDING) {
            create(uid, invite.getInviter(), SPACE_INVITATION, invite.getSpace().getId(), invite.getId(), key);
        } else {
            inbox.findByRecipientIdAndEventKey(uid, key).ifPresentOrElse(n -> {
                n.setReadAt(Instant.now());
                signal(uid, n.getId(), "NOTIFICATION_UPDATED");
            }, () -> signal(uid, null, "NOTIFICATION_UPDATED"));
        }
    }

    private void broadcast(List<Long> recipients, User actor, NotificationType type, Long sid, Long target, String key) {
        if (recipients.isEmpty()) return;
        var excluded = new HashSet<>(em.createQuery(
            "select n.recipient.id from Notification n where n.recipient.id in :ids and n.eventKey=:key", Long.class)
            .setParameter("ids", recipients).setParameter("key", key).getResultList());
        em.createQuery("from UserPreferences p where p.id in :ids", UserPreferences.class)
            .setParameter("ids", recipients).getResultList().stream().filter(p -> !p.allows(type)).forEach(p -> {
                excluded.add(p.getId());
                signal(p.getId(), null, "NOTIFICATION_UPDATED");
            });
        for (Long uid : recipients) if (!excluded.contains(uid)) insert(uid, actor, type, sid, target, key);
    }

    public void joined(SpaceMember joined) {
        Long sid = joined.getSpace().getId();
        broadcast(members.findBySpaceId(sid).stream().filter(m -> m.getRole() != SpaceRole.VIEWER)
            .map(m -> m.getUser().getId()).filter(id -> !id.equals(joined.getUser().getId())).toList(),
            joined.getUser(), SPACE_MEMBER_JOINED, sid, joined.getId(), "join:" + joined.getId());
    }

    public void departed(SpaceMember member, User actor) {
        Space space = member.getSpace();
        Long uid = member.getUser().getId();
        if (!uid.equals(actor.getId())) {
            create(uid, actor, SPACE_MEMBER_REMOVED, space.getId(), null, "removed:" + member.getId());
        } else if (space.getUser() != null && !space.getUser().getId().equals(uid)) {
            create(space.getUser().getId(), actor, SPACE_MEMBER_LEFT, space.getId(), null, "left:" + member.getId());
        }
        signal(uid, null, "NOTIFICATION_UPDATED");
    }

    public void study(StudySet set) {
        Long sid = set.getSpace().getId();
        // A single generated set can contain both cards and questions.
        NotificationType type = set.getQuizQuestions().isEmpty() ? FLASHCARD_CREATED : QUIZ_CREATED;
        broadcast(members.findBySpaceId(sid).stream().map(m -> m.getUser().getId())
            .filter(id -> !id.equals(set.getCreatedBy().getId())).toList(), set.getCreatedBy(), type, sid,
            set.getId(), "study:" + set.getId());
    }

    @Transactional
    public void completeDocument(Document doc, Long sid, String attempt) {
        em.merge(doc);
        if (doc.getUploadedBy() == null) return;
        Long uid = doc.getUploadedBy().getId();
        if (members.existsBySpaceIdAndUserId(sid, uid))
            create(uid, null, doc.getStatus() == DocumentStatus.READY ? DOCUMENT_READY : DOCUMENT_FAILED,
                sid, doc.getId(), "pdf:" + doc.getId() + ":" + attempt);
    }

    public void quota(Long uid, long added) {
        if (uid == null) return;
        // Serialize threshold checks across all Spaces billed to the same owner.
        User owner = em.find(User.class, uid, LockModeType.PESSIMISTIC_WRITE);
        if (owner == null || owner.getRole() == Role.ROLE_ADMIN) return;
        var plan = billing.getEntitlement(owner);
        NotificationType type = threshold(plan.getTokensUsed(), plan.getTokenLimit());
        // Re-enabling alerts must not replay a threshold crossed while muted.
        if (type != null && type != threshold(plan.getTokensUsed() - added, plan.getTokenLimit())) create(uid, null, type, null, null, type + ":" + plan.getPeriodStartedAt().truncatedTo(java.time.temporal.ChronoUnit.SECONDS));
    }

    static NotificationType threshold(long used, long limit) {
        if (used >= limit) return AI_QUOTA_EXHAUSTED;
        return used * 5 >= limit * 4 ? AI_QUOTA_WARNING : null;
    }
}
