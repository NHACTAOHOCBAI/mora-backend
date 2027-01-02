package com.mora.backend.service;

import com.mora.backend.exception.*;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import static com.mora.backend.model.entity.NotificationType.*;

@Service @RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationInbox {
    private final NotificationRepository inbox;
    private final NotificationDelivery delivery;
    private final UserService users;
    private final SpaceMemberRepository members;
    private final DocumentRepository documents;
    private final StudySetRepository studySets;
    private final SpaceMemberInvitationRepository invitations;

    public enum Category {
        ALL(NotificationType.values()),
        SPACE(ADMIN_SPACE_NOTICE, SPACE_INVITATION, SPACE_MEMBER_JOINED, SPACE_MEMBER_LEFT, SPACE_MEMBER_REMOVED),
        DOCUMENT(ADMIN_DOCUMENT_NOTICE, DOCUMENT_READY, DOCUMENT_FAILED),
        STUDY(FLASHCARD_CREATED, QUIZ_CREATED),
        QUOTA(PLAN_REQUESTED, PLAN_APPROVED, PLAN_REJECTED, AI_QUOTA_WARNING, AI_QUOTA_EXHAUSTED);
        final List<NotificationType> types;
        Category(NotificationType... types) { this.types = List.of(types); }
    }

    public record Item(Long id, NotificationType type, String title, String message,
        Long spaceId, String spaceName, Long targetId, boolean read, boolean available,
        Instant createdAt, InvitationStatus invitationStatus, String actorName, String actorAvatarUrl) {}
    public record Page(List<Item> items, String nextCursor) {}

    public long unread() {
        return inbox.countByRecipientIdAndDeletedAtIsNullAndReadAtIsNull(users.getCurrentUser().getId());
    }

    public Page list(Category category, boolean unread, int size, String cursor) {
        Long uid = users.getCurrentUser().getId();
        if (size < 1 || size > 50) throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        Instant time = Instant.parse("9999-12-31T00:00:00Z");
        long id = Long.MAX_VALUE;
        if (cursor != null) {
            try {
                String[] parts = cursor.split("_", 2);
                time = Instant.parse(parts[0]);
                id = Long.parseLong(parts[1]);
            } catch (RuntimeException e) {
                throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
            }
        }
        var rows = inbox.inbox(uid, unread, category.types, time, id, PageRequest.of(0, size + 1));
        String next = null;
        if (rows.size() > size) {
            var last = rows.get(size - 1);
            next = last.getCreatedAt() + "_" + last.getId();
        }
        return new Page(rows.stream().limit(size).map(n -> present(n, uid)).toList(), next);
    }

    private Item present(Notification n, Long uid) {
        Long target = n.getTargetId();
        Long sid = n.getSpaceId();
        String title, message, spaceName = null;
        InvitationStatus status = null;
        switch (n.getType()) {
            case AI_QUOTA_WARNING, AI_QUOTA_EXHAUSTED -> {
                title = "Hạn mức AI";
                message = n.getType() == AI_QUOTA_WARNING ? "Bạn đã sử dụng 80% hạn mức AI trong kỳ."
                    : "Bạn đã sử dụng hết hạn mức AI trong kỳ.";
            }
            case PLAN_REQUESTED, PLAN_APPROVED, PLAN_REJECTED, ADMIN_SPACE_NOTICE, ADMIN_DOCUMENT_NOTICE -> {
                title = n.getMetadata().get("title");
                message = n.getMetadata().get("message");
            }
            case SPACE_MEMBER_REMOVED -> {
                title = "Thay đổi thành viên";
                message = "Bạn không còn là thành viên của một không gian học tập.";
                sid = null;
            }
            case SPACE_INVITATION -> {
                var invite = invitations.findById(target).orElse(null);
                if (invite == null || !uid.equals(invite.getInvitee().getId())) return unavailable(n);
                status = invite.getStatus();
                title = "Lời mời tham gia Space";
                if (status == InvitationStatus.PENDING) {
                    spaceName = invite.getSpace().getName();
                    message = actor(n) + " đã mời bạn tham gia " + spaceName + ".";
                } else {
                    if (status == InvitationStatus.ACCEPTED && members.existsBySpaceIdAndUserId(sid, uid)) {
                        spaceName = invite.getSpace().getName();
                    } else {
                        sid = null;
                    }
                    message = switch (status) {
                        case ACCEPTED -> "Bạn đã chấp nhận lời mời.";
                        case DECLINED -> "Bạn đã từ chối lời mời.";
                        default -> "Lời mời không còn hiệu lực.";
                    };
                }
            }
            default -> {
                var member = members.findBySpaceIdAndUserId(sid, uid).orElse(null);
                if (member == null) return unavailable(n);
                spaceName = member.getSpace().getName();
                switch (n.getType()) {
                    case SPACE_MEMBER_LEFT, SPACE_MEMBER_JOINED -> {
                        if (member.getRole() == SpaceRole.VIEWER ||
                           (n.getType() == SPACE_MEMBER_LEFT && member.getRole() != SpaceRole.OWNER)) return unavailable(n);
                        title = "Thành viên Space";
                        message = actor(n) + (n.getType() == SPACE_MEMBER_LEFT ? " đã rời nhóm." : " đã tham gia nhóm.");
                    }
                    case DOCUMENT_READY, DOCUMENT_FAILED -> {
                        var doc = documents.findById(target).orElse(null);
                        if (doc == null || !sid.equals(doc.getSpace().getId())) return unavailable(n);
                        boolean ready = n.getType() == DOCUMENT_READY;
                        title = ready ? "Tài liệu đã sẵn sàng" : "Xử lý tài liệu thất bại";
                        message = ready ? doc.getName() + " đã sẵn sàng để hỏi đáp với Mora."
                            : "Không thể xử lý " + doc.getName() + ". Vui lòng kiểm tra tài liệu.";
                    }
                    case FLASHCARD_CREATED, QUIZ_CREATED -> {
                        var set = studySets.findById(target).orElse(null);
                        if (set == null || !sid.equals(set.getSpace().getId())) return unavailable(n);
                        title = n.getType() == FLASHCARD_CREATED ? "Flashcard mới" : "Bộ ôn tập mới";
                        message = actor(n) + " đã tạo " + set.getTitle() + ".";
                    }
                    default -> throw new IllegalStateException();
                }
            }
        }
        // Only disclose the actor while the invitation or membership still grants access.
        User person = sid == null ? null : n.getActor();
        return new Item(n.getId(), n.getType(), title, message, sid, spaceName, target,
            n.getReadAt() != null, true, n.getCreatedAt(), status,
            person == null ? null : person.displayName(), person == null ? null : person.getAvatarUrl());
    }

    private String actor(Notification n) {
        return n.getActor() == null || n.getActor().getFullName() == null ? "Một thành viên" : n.getActor().getFullName();
    }

    private Item unavailable(Notification n) {
        return new Item(n.getId(), n.getType(), "Nội dung không khả dụng",
            "Nội dung đã bị xóa hoặc bạn không còn quyền xem.", null, null, null,
            n.getReadAt() != null, false, n.getCreatedAt(), null, null, null);
    }

    public enum Action { READ, UNREAD, DELETED }

    @Transactional
    public Item update(Long id, Action action) {
        Long uid = users.getCurrentUser().getId();
        var n = inbox.findByIdAndRecipientIdAndDeletedAtIsNull(id, uid)
            .orElseThrow(() -> new AppException(ErrorCode.INVALID_REQUEST_PARAMETER));
        switch (action) {
            case READ -> n.setReadAt(Instant.now());
            case UNREAD -> n.setReadAt(null);
            case DELETED -> n.setDeletedAt(Instant.now());
        }
        delivery.signal(uid, id, "NOTIFICATION_" + action);
        return action == Action.DELETED ? null : present(n, uid);
    }

    @Transactional
    public void readAll() {
        Long uid = users.getCurrentUser().getId();
        if (inbox.readAll(uid, Instant.now()) > 0) delivery.signal(uid, null, "NOTIFICATIONS_READ_ALL");
    }
}
