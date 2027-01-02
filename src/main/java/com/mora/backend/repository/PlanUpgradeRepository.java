package com.mora.backend.repository;

import com.mora.backend.model.entity.*;
import com.mora.backend.model.entity.PlanUpgrade.Status;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface PlanUpgradeRepository extends JpaRepository<PlanUpgrade, Long> {
    Optional<PlanUpgrade> findByUserIdAndStatus(Long userId, Status status);
    @Query("select r.user.id from PlanUpgrade r where r.id = :id")
    Optional<Long> ownerId(Long id);
    long countByStatus(Status status);
    Page<PlanUpgrade> findByUserId(Long userId, Pageable pageable);

    @Query("""
        select r from PlanUpgrade r join r.user u
        where (:status is null or r.status = :status)
        and (:plan is null or r.requestedPlan = :plan)
        and (lower(u.fullName) like lower(concat('%', :q, '%'))
          or lower(u.email) like lower(concat('%', :q, '%')))
        """)
    Page<PlanUpgrade> search(Status status, PlanTier plan, String q, Pageable pageable);
}
