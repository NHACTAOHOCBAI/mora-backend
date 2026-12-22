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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpaceNoteService {
    private final SpaceRepository spaces;
    private final SpaceNoteRepository notes;
    private final SpaceNoteUpdateRepository updates;
    private final SpaceService spaceService;
    private final UserService users;
    private final SimpMessagingTemplate messaging;

    @Transactional(readOnly = true)
    public Workspace list(Long spaceId) {
        var access = access(spaceId);
        var items = notes.findBySpaceIdOrderByUpdatedAtDescIdDesc(spaceId).stream()
                .map(note -> describe(note, access)).toList();
        return new Workspace(access.space().getName(), access.canWrite(), items);
    }

    @Transactional
    public Note create(Long spaceId) {
        var access = access(spaceId);
        access.requireWrite();
        var note = notes.save(SpaceNote.builder()
                .space(access.space()).createdBy(access.user()).title("Ghi chú chưa có tiêu đề")
                .updatedAt(Instant.now()).build());
        announce(spaceId, note, "metadata", null);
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
    public Note rename(Long spaceId, Long noteId, TitleRequest request) {
        var access = access(spaceId);
        access.requireWrite();
        var note = lockedNote(spaceId, noteId);
        note.setTitle(request.title().strip());
        note.setUpdatedAt(Instant.now());
        announce(spaceId, note, "metadata", null);
        return describe(note, access);
    }

    @Transactional
    public void delete(Long spaceId, Long noteId) {
        var access = access(spaceId);
        var note = lockedNote(spaceId, noteId);
        if (!canDelete(note, access)) throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        notes.delete(note);
        announce(spaceId, note, "deleted", null);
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
        long revision = note.getRevision() + 1;
        note.setRevision(revision);
        note.setUpdatedAt(Instant.now());
        updates.save(SpaceNoteUpdate.builder()
                .note(note).revision(revision).updateId(request.updateId()).payload(payload).build());
        announce(spaceId, note, "content", request.updateId());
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
        return new Note(note.getId(), note.getTitle(), note.getUpdatedAt(), canDelete(note, access));
    }

    private boolean canDelete(SpaceNote note, Access access) {
        return access.role() == SpaceRole.OWNER || (access.canWrite() && note.getCreatedBy() != null
                && access.user().getId().equals(note.getCreatedBy().getId()));
    }

    private void announce(Long spaceId, SpaceNote note, String kind, UUID updateId) {
        var event = new Changed(note.getId(), note.getRevision(), kind, updateId);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    messaging.convertAndSend("/topic/spaces/" + spaceId + "/notes", event);
                } catch (MessagingException error) {
                    log.warn("Note change committed without realtime delivery in space {}", spaceId, error);
                }
            }
        });
    }

    private record Access(Space space, User user, SpaceRole role) {
        boolean canWrite() { return role == SpaceRole.OWNER || role == SpaceRole.EDITOR; }
        void requireWrite() {
            if (!canWrite()) throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        }
    }
}
