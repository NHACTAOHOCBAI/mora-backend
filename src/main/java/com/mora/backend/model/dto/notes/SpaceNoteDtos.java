package com.mora.backend.model.dto.notes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class SpaceNoteDtos {
    private SpaceNoteDtos() {}

    public record Note(Long id, String title, Instant updatedAt, boolean canDelete) {}
    public record Workspace(String spaceName, boolean canWrite, List<Note> notes) {}
    public record Update(long revision, UUID updateId, String data) {}
    public record Snapshot(Note note, boolean canWrite, List<Update> updates, boolean hasMore) {}
    public record TitleRequest(@NotBlank @Size(max = 160) String title) {}
    public record UpdateRequest(@NotNull UUID updateId, @NotBlank @Size(max = 524288) String data) {}
    public record Acknowledgment(long revision) {}
    public record Changed(Long noteId, long revision, String kind, UUID updateId) {}
}
