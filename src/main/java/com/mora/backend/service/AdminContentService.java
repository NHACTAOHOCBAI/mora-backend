package com.mora.backend.service;

import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.NotificationRepository;
import com.mora.backend.repository.SpaceMemberRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminContentService {
    public enum Kind {
        spaces, documents
    }

    public record Request(String message) {}
    public record TrashItem(long id, String name) {}

    private final EntityManager em;
    private final JdbcTemplate jdbc;
    private final SpaceMemberRepository members;
    private final NotificationRepository inbox;
    private final NotificationDelivery delivery;
    private final UserService users;

    public List<TrashItem> trash(Kind kind) {
        String sql = "select id, name from " + kind.name() + " where trashed_at is not null";
        if (kind == Kind.documents) sql += " and space_id in (select id from spaces where trashed_at is null)";
        return jdbc.query(sql + " order by trashed_at desc, id desc",
            (rs, row) -> new TrashItem(rs.getLong("id"), rs.getString("name")));
    }

    @Transactional
    public void restore(Kind kind, long id) {
        String sql = "update " + kind.name() + " set trashed_at = null where id = ? and trashed_at is not null";
        if (kind == Kind.documents) sql += " and space_id in (select id from spaces where trashed_at is null)";
        if (jdbc.update(sql, id) != 1) throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
    }

    @Transactional
    public void moveToTrash(Kind kind, long id, Request request) {
        String reason = request.message() == null ? "" : request.message().strip();
        if (reason.isBlank() || reason.length() > 1000) throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        boolean isSpace = kind == Kind.spaces;
        Document doc = null;
        Space space;
        String name;
        if (isSpace) {
            space = em.find(Space.class, id, LockModeType.PESSIMISTIC_WRITE);
            if (space == null) throw new AppException(ErrorCode.SPACE_NOT_FOUND);
            name = space.getName();
        } else {
            doc = em.find(Document.class, id, LockModeType.PESSIMISTIC_WRITE);
            if (doc == null) throw new AppException(ErrorCode.DOCUMENT_NOT_FOUND);
            space = doc.getSpace();
            name = doc.getName();
        }

        Set<Long> recipients = new LinkedHashSet<>();
        if (isSpace || doc.getUploadedBy() == null) {
            if (space.getUser() != null) recipients.add(space.getUser().getId());
        } else {
            recipients.add(doc.getUploadedBy().getId());
        }
        if (isSpace) {
            members.findBySpaceId(id).forEach(member -> recipients.add(member.getUser().getId()));
        }
        // Background workers need their document to stay visible until they persist the result.
        boolean processing = isSpace
            ? !em.createQuery("select d.id from Document d where d.space = :space and d.status in :statuses", Long.class)
                .setParameter("space", space).setParameter("statuses", List.of(DocumentStatus.UPLOADING,
                    DocumentStatus.PARSING, DocumentStatus.INDEXING)).setMaxResults(1).getResultList().isEmpty()
            : doc.getStatus() != DocumentStatus.READY && doc.getStatus() != DocumentStatus.FAILED;
        if (processing) throw new AppException(ErrorCode.CONTENT_PROCESSING);
        jdbc.update("update " + kind.name() + " set trashed_at = current_timestamp where id = ?", id);

        String title = (isSpace ? "Không gian " : "Tài liệu ") + "“" + name + "” đã bị khóa";
        String body = "Lý do: " + reason
            + "\nBạn có thể liên hệ quản trị viên để yêu cầu khôi phục.";
        var actor = users.getCurrentUser();
        for (long recipient : recipients) {
            var notice = inbox.save(Notification.builder().recipient(em.getReference(User.class, recipient))
                .actor(actor).type(isSpace ? NotificationType.ADMIN_SPACE_NOTICE : NotificationType.ADMIN_DOCUMENT_NOTICE)
                .metadata(Map.of("title", title, "message", body)).eventKey(UUID.randomUUID().toString())
                .createdAt(Instant.now()).build());
            delivery.signal(recipient, notice.getId(), "NOTIFICATION_CREATED");
        }
    }
}
