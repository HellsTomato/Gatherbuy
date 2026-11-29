package com.gatherbuy.repository;

import com.gatherbuy.domain.PurchaseParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PurchaseParticipantRepository extends JpaRepository<PurchaseParticipant, UUID> {

    long countByPurchaseIdAndUserId(UUID purchaseId, UUID userId);

    @Query("SELECT COUNT(pp) FROM PurchaseParticipant pp WHERE pp.purchaseId = :purchaseId")
    long countByPurchaseId(@Param("purchaseId") UUID purchaseId);

    @Query("SELECT pp FROM PurchaseParticipant pp WHERE pp.purchaseId = :purchaseId AND pp.userId = :userId")
    Optional<PurchaseParticipant> findByPurchaseIdAndUserId(
        @Param("purchaseId") UUID purchaseId,
        @Param("userId") UUID userId
    );

    boolean existsByPurchaseIdAndUserId(UUID purchaseId, UUID userId);

    List<PurchaseParticipant> findByPurchaseIdOrderByJoinedAtAsc(UUID purchaseId);

    List<PurchaseParticipant> findByUserIdOrderByJoinedAtDesc(UUID userId);

    @Query("SELECT pp.purchaseId FROM PurchaseParticipant pp WHERE pp.userId = :userId")
    List<UUID> findPurchaseIdsByUserId(@Param("userId") UUID userId);

    void deleteByPurchaseIdAndUserId(UUID purchaseId, UUID userId);
}
