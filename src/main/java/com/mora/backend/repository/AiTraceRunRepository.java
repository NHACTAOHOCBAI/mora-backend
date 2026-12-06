package com.mora.backend.repository;

import com.mora.backend.model.entity.AiTraceRun;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AiTraceRunRepository extends JpaRepository<AiTraceRun, UUID> {
    interface Summary {
        UUID getId();
        String getQuestion();
        String getStatus();
        Instant getStartedAt();
        Instant getFinishedAt();
    }

    @Query("""
            select r.id as id, r.question as question, r.status as status,
                   r.startedAt as startedAt, r.finishedAt as finishedAt
            from AiTraceRun r where r.spaceId = :spaceId and r.startedAt >= :since
            and (:userId is null or r.userId = :userId) order by r.startedAt desc
            """)
    List<Summary> recent(@Param("spaceId") Long spaceId, @Param("userId") Long userId,
                         @Param("since") Instant since, Pageable limit);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from AiTraceRun r where r.id = :id")
    Optional<AiTraceRun> lockById(@Param("id") UUID id);

    @Modifying
    @Query("delete from AiTraceRun r where r.startedAt < :cutoff")
    int purge(@Param("cutoff") Instant cutoff);
}
