package com.mora.backend.service;

import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.dto.notes.SpaceNoteDtos.*;
import com.mora.backend.model.entity.Space;
import com.mora.backend.model.entity.SpaceNote;
import com.mora.backend.model.entity.SpaceNoteUpdate;
import com.mora.backend.model.entity.SpaceRole;
import com.mora.backend.model.entity.User;
import com.mora.backend.repository.SpaceNoteRepository;
import com.mora.backend.repository.SpaceNoteUpdateRepository;
import com.mora.backend.repository.SpaceRepository;
import com.mora.backend.repository.ChatMessageRepository;
import com.mora.backend.repository.DocumentRepository;
import com.mora.backend.repository.DocumentPageRepository;
import com.mora.backend.model.entity.ChatMessage;
import com.mora.backend.model.entity.Document;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class SpaceNoteService {
    private final SpaceRepository spaces;
    private final SpaceNoteRepository notes;
    private final SpaceNoteUpdateRepository updates;
    private final ChatMessageRepository messages;
    private final DocumentRepository documents;
    private final DocumentPageRepository pages;
    private final SpaceService spaceService;
    private final UserService users;

    @Transactional(readOnly = true)
    public Workspace list(Long spaceId) {
        var access = access(spaceId);
        var rows = notes.findBySpaceIdOrderByUpdatedAtDescIdDesc(spaceId);
        var sources = sources(rows);
        var items = rows.stream().map(note -> describe(note, access, sources)).toList();
        return new Workspace(access.space().getName(), access.canWrite(), items);
    }

    @Transactional
    public Note open(Long spaceId, SourceRequest source) {
        var access = access(spaceId);
        spaces.findForUpdate(spaceId).orElseThrow(() -> new AppException(ErrorCode.SPACE_NOT_FOUND));
        Long messageId = source.messageId(), documentId = source.documentId();
        Integer page = source.pageNumber();
        java.util.Optional<SpaceNote> existing;
        if (messageId != null && documentId == null && page == null) {
            messages.findById(messageId).filter(m -> m.getSpace() != null && spaceId.equals(m.getSpace().getId())
                    && ("assistant".equals(m.getSender()) || "user".equals(m.getSender()))).orElseThrow(SpaceNoteService::invalidSource);
            existing = notes.findBySpaceIdAndMessageId(spaceId, messageId);
        } else if (messageId == null && documentId != null && page != null && page > 0) {
            documents.findById(documentId).filter(d -> spaceId.equals(d.getSpace().getId())
                    && "application/pdf".equalsIgnoreCase(d.getContentType())).orElseThrow(SpaceNoteService::invalidSource);
            if (!pages.existsByDocumentIdAndPageNumber(documentId, page)) throw invalidSource();
            existing = notes.findBySpaceIdAndDocumentIdAndPageNumber(spaceId, documentId, page);
        } else {
            throw invalidSource();
        }
        var note = existing.orElseGet(() -> {
            access.requireWrite();
            var created = notes.save(SpaceNote.builder()
                .space(access.space()).createdBy(access.user()).title("Ghi chú chưa có tiêu đề")
                .messageId(messageId).documentId(documentId).pageNumber(page)
                .updatedAt(Instant.now()).build());
            return created;
        });
        if (source.initialUpdate() != null) append(spaceId, note.getId(), source.initialUpdate());
        return describe(note, access);
    }

    @Transactional(readOnly = true)
    public Snapshot read(Long spaceId, Long noteId, long after) {
        if (after < 0) throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        var access = access(spaceId);
        var note = notes.findByIdAndSpaceId(noteId, spaceId)
                .orElseThrow(() -> new AppException(ErrorCode.SPACE_NOTE_NOT_FOUND));
        var page = updates.findTop24ByNoteIdAndRevisionGreaterThanAndRevisionLessThanEqualOrderByRevisionAsc(
                noteId, after, note.getRevision()).stream()
                .map(update -> new Update(update.getRevision(), update.getUpdateId(),
                        Base64.getEncoder().encodeToString(update.getPayload()))).toList();
        long last = page.isEmpty() ? after : page.getLast().revision();
        return new Snapshot(describe(note, access), access.canWrite(), page, last < note.getRevision());
    }

    @Transactional
    public void delete(Long spaceId, Long noteId) {
        var access = access(spaceId);
        var note = lockedNote(spaceId, noteId);
        if (!canDelete(note, access)) throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        notes.delete(note);
    }

    @Transactional
    public Acknowledgment append(Long spaceId, Long noteId, UpdateRequest request) {
        var access = access(spaceId);
        access.requireWrite();
        byte[] payload;
        try {
            payload = Base64.getDecoder().decode(request.data());
        } catch (IllegalArgumentException error) {
            throw new AppException(ErrorCode.MALFORMED_REQUEST);
        }
        if (payload.length == 0) throw new AppException(ErrorCode.MALFORMED_REQUEST);
        var note = lockedNote(spaceId, noteId);
        var existing = updates.findByNoteIdAndUpdateId(noteId, request.updateId());
        if (existing.isPresent()) {
            var previous = existing.get();
            if (!Arrays.equals(payload, previous.getPayload())) {
                throw new AppException(ErrorCode.SPACE_NOTE_UPDATE_CONFLICT);
            }
            return new Acknowledgment(previous.getRevision());
        }
        if (request.revision() != note.getRevision()) {
            throw new AppException(ErrorCode.SPACE_NOTE_UPDATE_CONFLICT);
        }
        if (request.title() != null) {
            if (request.title().isBlank()) throw invalidSource();
            note.setTitle(request.title().strip());
        }
        long revision = note.getRevision() + 1;
        note.setRevision(revision);
        note.setUpdatedAt(Instant.now());
        updates.save(SpaceNoteUpdate.builder()
                .note(note).revision(revision).updateId(request.updateId()).payload(payload).build());
        return new Acknowledgment(revision);
    }

    private SpaceNote lockedNote(Long spaceId, Long noteId) {
        return notes.findForUpdate(noteId, spaceId)
                .orElseThrow(() -> new AppException(ErrorCode.SPACE_NOTE_NOT_FOUND));
    }

    private Access access(Long spaceId) {
        var user = users.getCurrentUser();
        var space = spaces.findById(spaceId).orElseThrow(() -> new AppException(ErrorCode.SPACE_NOT_FOUND));
        var role = spaceService.getUserRoleInSpace(spaceId, user);
        if (role == null) throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        return new Access(space, user, role);
    }

    private Note describe(SpaceNote note, Access access) {
        return describe(note, access, sources(List.of(note)));
    }

    private static AppException invalidSource() {
        return new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
    }

    private record Sources(Map<Long, ChatMessage> messages, Map<Long, Document> documents) {}

    private Sources sources(List<SpaceNote> rows) {
        var messageIds = rows.stream().map(SpaceNote::getMessageId).filter(Objects::nonNull).distinct().toList();
        var documentIds = rows.stream().map(SpaceNote::getDocumentId).filter(Objects::nonNull).distinct().toList();
        return new Sources(messages.findAllById(messageIds).stream().collect(Collectors.toMap(ChatMessage::getId, Function.identity())),
                documents.findAllById(documentIds).stream().collect(Collectors.toMap(Document::getId, Function.identity())));
    }

    private Note describe(SpaceNote note, Access access, Sources sources) {
        Source source = null;
        if (note.getMessageId() != null) {
            var message = sources.messages().get(note.getMessageId());
            String excerpt = message == null ? null : message.getText().strip();
            if (excerpt != null && excerpt.length() > 100) excerpt = excerpt.substring(0, 100) + "…";
            if (message != null) {
                String author = "assistant".equals(message.getSender()) ? "Mora"
                        : message.getUser() == null ? "Thành viên" : message.getUser().getFullName();
                excerpt = author + " · " + excerpt;
            }
            source = new Source(note.getMessageId(), null, null, excerpt, message != null);
        } else if (note.getDocumentId() != null) {
            var doc = sources.documents().get(note.getDocumentId());
            source = new Source(null, note.getDocumentId(), note.getPageNumber(), doc == null ? null : doc.getName(), doc != null);
        }
        return new Note(note.getId(), note.getTitle(), note.getUpdatedAt(), canDelete(note, access), source);
    }

    private boolean canDelete(SpaceNote note, Access access) {
        return access.role() == SpaceRole.OWNER || (access.canWrite() && note.getCreatedBy() != null
                && access.user().getId().equals(note.getCreatedBy().getId()));
    }

    private record Access(Space space, User user, SpaceRole role) {
        boolean canWrite() { return role == SpaceRole.OWNER || role == SpaceRole.EDITOR; }
        void requireWrite() {
            if (!canWrite()) throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        }
    }
}
