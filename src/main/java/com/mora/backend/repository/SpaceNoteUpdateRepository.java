package com.mora.backend.repository;

import com.mora.backend.model.entity.SpaceNoteUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpaceNoteUpdateRepository extends JpaRepository<SpaceNoteUpdate, Long> {
    List<SpaceNoteUpdate> findTop24ByNoteIdAndRevisionGreaterThanAndRevisionLessThanEqualOrderByRevisionAsc(
            Long noteId, long after, long through);
    Optional<SpaceNoteUpdate> findByNoteIdAndUpdateId(Long noteId, UUID updateId);
}
