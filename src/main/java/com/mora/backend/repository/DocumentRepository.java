package com.mora.backend.repository;

import com.mora.backend.model.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import com.mora.backend.model.entity.DocumentStatus;
import com.mora.backend.model.dto.response.DocumentOutline;
import com.mora.backend.model.dto.response.DocumentSummary;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    long countBySpaceId(Long spaceId);
    List<Document> findBySpaceId(Long spaceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Document d where d.id = :id")
    Optional<Document> findByIdForUpdate(@Param("id") Long id);

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Modifying
    @Query("update Document d set d.status = :failed where d.id = :id and d.status = :parsing")
    void restoreFailedRetry(Long id, DocumentStatus failed, DocumentStatus parsing);

    @Query("SELECT d FROM Document d WHERE (:search IS NULL OR :search = '' OR LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "AND (:status IS NULL OR d.status = :status) AND (:spaceId IS NULL OR d.space.id = :spaceId) " +
            "AND (:uploaderId IS NULL OR d.uploadedBy.id = :uploaderId)")
    Page<Document> searchForAdmin(@Param("search") String search, @Param("status") DocumentStatus status,
                                  @Param("spaceId") Long spaceId, @Param("uploaderId") Long uploaderId, Pageable pageable);

    List<Document> findByUploadedById(Long uploadedById);

    @Transactional
    @Modifying
    @Query("update Document d set d.outlineStatus = :status, d.outlineJson = :json "
            + "where d.id = :id and d.outlineStatus = :pending and d.outlineRequestedAt is null")
    int finishOutline(@Param("id") Long id, @Param("pending") DocumentOutline.Status pending,
                      @Param("status") DocumentOutline.Status status, @Param("json") String json);

    @Transactional
    @Modifying
    @Query("update Document d set d.summaryStatus = :status, d.summaryJson = :json "
            + "where d.id = :id and d.summaryStatus = :pending and d.status = :ready and d.summaryRequestedAt is null")
    int finishSummary(@Param("id") Long id, @Param("pending") DocumentSummary.Status pending,
                      @Param("ready") DocumentStatus ready, @Param("status") DocumentSummary.Status status,
                      @Param("json") String json);

    @Transactional
    @Modifying
    @Query("update Document d set d.outlineStatus = :pending, d.outlineRequestedAt = :now "
            + "where d.id = :id and d.status = :ready and (d.outlineStatus is null "
            + "or (d.outlineStatus <> :complete and (d.outlineStatus <> :pending "
            + "or coalesce(d.outlineRequestedAt, d.updatedAt) < :cutoff)))")
    int claimOutline(Long id, DocumentStatus ready, DocumentOutline.Status pending,
                     DocumentOutline.Status complete, LocalDateTime now, LocalDateTime cutoff);

    @Transactional
    @Modifying
    @Query("update Document d set d.summaryStatus = :pending, d.summaryRequestedAt = :now "
            + "where d.id = :id and d.status = :ready and (d.summaryStatus is null "
            + "or (d.summaryStatus <> :complete and (d.summaryStatus <> :pending "
            + "or coalesce(d.summaryRequestedAt, d.updatedAt) < :cutoff)))")
    int claimSummary(Long id, DocumentStatus ready, DocumentSummary.Status pending,
                     DocumentSummary.Status complete, LocalDateTime now, LocalDateTime cutoff);

    @Transactional
    @Modifying
    @Query("update Document d set d.outlineStatus = :status, d.outlineJson = :json "
            + "where d.id = :id and d.outlineStatus = :pending and d.outlineRequestedAt = :requestedAt "
            + "and d.status = :ready")
    int finishRequestedOutline(Long id, DocumentStatus ready, DocumentOutline.Status pending,
                               DocumentOutline.Status status, String json, LocalDateTime requestedAt);

    @Transactional
    @Modifying
    @Query("update Document d set d.summaryStatus = :status, d.summaryJson = :json "
            + "where d.id = :id and d.summaryStatus = :pending and d.summaryRequestedAt = :requestedAt "
            + "and d.status = :ready")
    int finishRequestedSummary(Long id, DocumentStatus ready, DocumentSummary.Status pending,
                               DocumentSummary.Status status, String json, LocalDateTime requestedAt);
}
