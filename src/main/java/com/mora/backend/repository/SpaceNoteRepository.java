package com.mora.backend.repository;

import com.mora.backend.model.entity.SpaceNote;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SpaceNoteRepository extends JpaRepository<SpaceNote, Long> {
    List<SpaceNote> findBySpaceIdOrderByUpdatedAtDescIdDesc(Long spaceId);
    Optional<SpaceNote> findByIdAndSpaceId(Long id, Long spaceId);

    Optional<SpaceNote> findBySpaceIdAndMessageId(Long spaceId, Long messageId);
    Optional<SpaceNote> findBySpaceIdAndDocumentIdAndPageNumber(Long spaceId, Long documentId, Integer pageNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from SpaceNote n where n.id = :id and n.space.id = :spaceId")
    Optional<SpaceNote> findForUpdate(Long id, Long spaceId);
}
