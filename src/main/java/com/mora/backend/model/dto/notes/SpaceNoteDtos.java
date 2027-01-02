package com.mora.backend.model.dto.notes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class SpaceNoteDtos {
    private SpaceNoteDtos() {}

    public record SourceRequest(Long messageId, Long documentId, Integer pageNumber,
                                @jakarta.validation.Valid UpdateRequest initialUpdate) {}
    public record Source(Long messageId, Long documentId, Integer pageNumber, String label, boolean available) {}
    public record Note(Long id, String title, Instant updatedAt, boolean canDelete, Source source) {}
    public record Workspace(String spaceName, boolean canWrite, List<Note> notes) {}
    public record Update(long revision, UUID updateId, String data) {}
    public record Snapshot(Note note, boolean canWrite, List<Update> updates, boolean hasMore) {}
    public record UpdateRequest(@NotNull UUID updateId, @NotBlank @Size(max = 524288) String data,
                                @NotNull Long revision, @Size(max = 160) String title) {}
    public record Acknowledgment(long revision) {}
}
