package com.gatherbuy.repository;

import com.gatherbuy.domain.GroupPurchase;
import com.gatherbuy.domain.PurchaseStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GroupPurchaseRepository extends JpaRepository<GroupPurchase, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT gp FROM GroupPurchase gp WHERE gp.id = :id")
    Optional<GroupPurchase> findByIdForUpdate(@Param("id") UUID id);

    List<GroupPurchase> findByCreatorIdOrderByCreatedAtDesc(UUID creatorId);

    List<GroupPurchase> findByStatusInOrderByCreatedAtDesc(List<PurchaseStatus> statuses);

    @Query("SELECT gp FROM GroupPurchase gp WHERE gp.deadline < :now AND gp.status IN :statuses")
    List<GroupPurchase> findExpiredPurchases(@Param("now") Instant now, @Param("statuses") List<PurchaseStatus> statuses);
}
