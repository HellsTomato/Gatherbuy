package com.gatherbuy.service;

import com.gatherbuy.domain.GroupPurchase;
import com.gatherbuy.domain.PurchaseParticipant;
import com.gatherbuy.domain.PurchaseStatus;
import com.gatherbuy.exception.BusinessException;
import com.gatherbuy.exception.ResourceNotFoundException;
import com.gatherbuy.repository.GroupPurchaseRepository;
import com.gatherbuy.repository.PurchaseParticipantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PurchaseService {

    private final GroupPurchaseRepository purchaseRepository;
    private final PurchaseParticipantRepository participantRepository;
    private final NotificationService notificationService;

    @Transactional
    public GroupPurchase createPurchase(
            UUID creatorId,
            String title,
            String description,
            String productName,
            String productImageUrl,
            String productUrl,
            BigDecimal pricePerParticipant,
            String currencyCode,
            Integer minParticipants,
            Integer maxParticipants,
            Instant deadline
    ) {
        log.info("Creating purchase: {} by user: {}", title, creatorId);

        validatePurchaseData(pricePerParticipant, minParticipants, maxParticipants, deadline);

        GroupPurchase purchase = GroupPurchase.builder()
                .title(title)
                .description(description)
                .productName(productName)
                .productImageUrl(productImageUrl)
                .productUrl(productUrl)
                .pricePerParticipant(pricePerParticipant)
                .currencyCode(currencyCode)
                .minParticipants(minParticipants)
                .maxParticipants(maxParticipants)
                .status(PurchaseStatus.OPEN)
                .creatorId(creatorId)
                .deadline(deadline)
                .build();

        GroupPurchase savedPurchase = purchaseRepository.save(purchase);

        // Creator automatically joins as participant
        PurchaseParticipant creatorParticipant = PurchaseParticipant.builder()
                .purchaseId(savedPurchase.getId())
                .userId(creatorId)
                .build();
        participantRepository.save(creatorParticipant);

        // Recalculate status after creator joins
        recalculateStatus(savedPurchase);

        log.info("Successfully created purchase: {} with id: {}", savedPurchase.getTitle(), savedPurchase.getId());
        return savedPurchase;
    }

    @Transactional(readOnly = true)
    public GroupPurchase getPurchase(UUID purchaseId) {
        return purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("GroupPurchase", purchaseId.toString()));
    }

    @Transactional(readOnly = true)
    public List<GroupPurchase> listActivePurchases() {
        List<PurchaseStatus> activeStatuses = List.of(
                PurchaseStatus.OPEN,
                PurchaseStatus.READY,
                PurchaseStatus.FULL
        );
        return purchaseRepository.findByStatusInOrderByCreatedAtDesc(activeStatuses);
    }

    @Transactional(readOnly = true)
    public List<GroupPurchase> getCreatedPurchases(UUID userId) {
        return purchaseRepository.findByCreatorIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<GroupPurchase> getJoinedPurchases(UUID userId) {
        List<UUID> purchaseIds = participantRepository.findPurchaseIdsByUserId(userId);
        return purchaseRepository.findAllById(purchaseIds);
    }

    @Transactional
    public GroupPurchase updatePurchase(
            UUID purchaseId,
            UUID userId,
            String title,
            String description,
            String productImageUrl,
            String productUrl,
            BigDecimal pricePerParticipant,
            Integer minParticipants,
            Integer maxParticipants,
            Instant deadline
    ) {
        log.info("Updating purchase: {} by user: {}", purchaseId, userId);

        GroupPurchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("GroupPurchase", purchaseId.toString()));

        // Only creator can update
        if (!purchase.getCreatorId().equals(userId)) {
            throw new BusinessException("Only the creator can update this purchase");
        }

        // Cannot update completed, cancelled, or expired purchases
        if (purchase.getStatus() == PurchaseStatus.COMPLETED ||
            purchase.getStatus() == PurchaseStatus.CANCELLED ||
            purchase.getStatus() == PurchaseStatus.EXPIRED) {
            throw new BusinessException("Cannot update purchase in status: " + purchase.getStatus());
        }

        validatePurchaseData(pricePerParticipant, minParticipants, maxParticipants, deadline);

        // Check current participant count doesn't exceed new max
        long currentParticipants = participantRepository.countByPurchaseId(purchaseId);
        if (currentParticipants > maxParticipants) {
            throw new BusinessException("Cannot set max participants below current participant count");
        }

        purchase.setTitle(title);
        purchase.setDescription(description);
        purchase.setProductImageUrl(productImageUrl);
        purchase.setProductUrl(productUrl);
        purchase.setPricePerParticipant(pricePerParticipant);
        purchase.setMinParticipants(minParticipants);
        purchase.setMaxParticipants(maxParticipants);
        purchase.setDeadline(deadline);

        GroupPurchase updatedPurchase = purchaseRepository.save(purchase);
        recalculateStatus(updatedPurchase);

        log.info("Successfully updated purchase: {}", purchaseId);
        return updatedPurchase;
    }

    @Transactional
    public void joinPurchase(UUID purchaseId, UUID userId) {
        log.info("User {} joining purchase {}", userId, purchaseId);

        // Lock the purchase row to prevent concurrent modifications
        GroupPurchase purchase = purchaseRepository.findByIdForUpdate(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("GroupPurchase", purchaseId.toString()));

        // Check if deadline passed
        if (Instant.now().isAfter(purchase.getDeadline())) {
            throw new BusinessException("Cannot join purchase after deadline");
        }

        // Check purchase status
        if (purchase.getStatus() == PurchaseStatus.COMPLETED) {
            throw new BusinessException("Purchase is already completed");
        }
        if (purchase.getStatus() == PurchaseStatus.CANCELLED) {
            throw new BusinessException("Purchase is cancelled");
        }
        if (purchase.getStatus() == PurchaseStatus.EXPIRED) {
            throw new BusinessException("Purchase has expired");
        }
        if (purchase.getStatus() == PurchaseStatus.FULL) {
            throw new BusinessException("Purchase is full");
        }

        // Check if user already joined
        if (participantRepository.existsByPurchaseIdAndUserId(purchaseId, userId)) {
            throw new BusinessException("You have already joined this purchase");
        }

        // Check max participants
        long currentParticipants = participantRepository.countByPurchaseId(purchaseId);
        if (currentParticipants >= purchase.getMaxParticipants()) {
            throw new BusinessException("Purchase has reached maximum participants");
        }

        // Add participant
        PurchaseParticipant participant = PurchaseParticipant.builder()
                .purchaseId(purchaseId)
                .userId(userId)
                .build();
        participantRepository.save(participant);

        // Recalculate status and notify
        long newParticipantCount = currentParticipants + 1;
        recalculateStatus(purchase);

        // Create notifications
        notificationService.notifyParticipantJoined(purchase, userId);

        if (newParticipantCount == purchase.getMinParticipants()) {
            notificationService.notifyMinParticipantsReached(purchase);
        }

        if (newParticipantCount == purchase.getMaxParticipants()) {
            notificationService.notifyMaxParticipantsReached(purchase);
        }

        log.info("User {} successfully joined purchase {}", userId, purchaseId);
    }

    @Transactional
    public void leavePurchase(UUID purchaseId, UUID userId) {
        log.info("User {} leaving purchase {}", userId, purchaseId);

        GroupPurchase purchase = purchaseRepository.findByIdForUpdate(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("GroupPurchase", purchaseId.toString()));

        // Check if user is a participant
        if (!participantRepository.existsByPurchaseIdAndUserId(purchaseId, userId)) {
            throw new BusinessException("You are not a participant of this purchase");
        }

        // Creator cannot leave if it would orphan the purchase
        if (purchase.getCreatorId().equals(userId)) {
            throw new BusinessException("Creator cannot leave their own purchase");
        }

        // Cannot leave completed, cancelled, or expired purchases
        if (purchase.getStatus() == PurchaseStatus.COMPLETED ||
            purchase.getStatus() == PurchaseStatus.CANCELLED ||
            purchase.getStatus() == PurchaseStatus.EXPIRED) {
            throw new BusinessException("Cannot leave purchase in status: " + purchase.getStatus());
        }

        participantRepository.deleteByPurchaseIdAndUserId(purchaseId, userId);
        recalculateStatus(purchase);

        log.info("User {} successfully left purchase {}", userId, purchaseId);
    }

    @Transactional
    public void cancelPurchase(UUID purchaseId, UUID userId, boolean isAdmin) {
        log.info("Cancelling purchase {} by user {} (admin: {})", purchaseId, userId, isAdmin);

        GroupPurchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("GroupPurchase", purchaseId.toString()));

        // Check permissions
        if (!isAdmin && !purchase.getCreatorId().equals(userId)) {
            throw new BusinessException("Only the creator or admin can cancel this purchase");
        }

        // Cannot cancel already completed or expired purchases
        if (purchase.getStatus() == PurchaseStatus.COMPLETED) {
            throw new BusinessException("Cannot cancel completed purchase");
        }
        if (purchase.getStatus() == PurchaseStatus.EXPIRED) {
            throw new BusinessException("Cannot cancel expired purchase");
        }

        purchase.setStatus(PurchaseStatus.CANCELLED);
        purchaseRepository.save(purchase);

        notificationService.notifyPurchaseCancelled(purchase);

        log.info("Successfully cancelled purchase {}", purchaseId);
    }

    @Transactional
    public void completePurchase(UUID purchaseId, UUID userId) {
        log.info("Completing purchase {} by user {}", purchaseId, userId);

        GroupPurchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("GroupPurchase", purchaseId.toString()));

        // Only creator can complete
        if (!purchase.getCreatorId().equals(userId)) {
            throw new BusinessException("Only the creator can complete this purchase");
        }

        // Can only complete READY or FULL purchases
        if (purchase.getStatus() != PurchaseStatus.READY && purchase.getStatus() != PurchaseStatus.FULL) {
            throw new BusinessException("Purchase must be READY or FULL to complete");
        }

        purchase.setStatus(PurchaseStatus.COMPLETED);
        purchaseRepository.save(purchase);

        notificationService.notifyPurchaseCompleted(purchase);

        log.info("Successfully completed purchase {}", purchaseId);
    }

    @Transactional(readOnly = true)
    public List<PurchaseParticipant> getParticipants(UUID purchaseId) {
        return participantRepository.findByPurchaseIdOrderByJoinedAtAsc(purchaseId);
    }

    @Transactional(readOnly = true)
    public long getParticipantCount(UUID purchaseId) {
        return participantRepository.countByPurchaseId(purchaseId);
    }

    private void recalculateStatus(GroupPurchase purchase) {
        if (purchase.getStatus() == PurchaseStatus.COMPLETED ||
            purchase.getStatus() == PurchaseStatus.CANCELLED ||
            purchase.getStatus() == PurchaseStatus.EXPIRED) {
            return; // Terminal states
        }

        long participantCount = participantRepository.countByPurchaseId(purchase.getId());

        if (participantCount >= purchase.getMaxParticipants()) {
            purchase.setStatus(PurchaseStatus.FULL);
        } else if (participantCount >= purchase.getMinParticipants()) {
            purchase.setStatus(PurchaseStatus.READY);
        } else {
            purchase.setStatus(PurchaseStatus.OPEN);
        }

        purchaseRepository.save(purchase);
    }

    private void validatePurchaseData(
            BigDecimal pricePerParticipant,
            Integer minParticipants,
            Integer maxParticipants,
            Instant deadline
    ) {
        if (pricePerParticipant == null || pricePerParticipant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Price must be greater than zero");
        }

        if (minParticipants == null || minParticipants <= 0) {
            throw new BusinessException("Minimum participants must be greater than zero");
        }

        if (maxParticipants == null || maxParticipants < minParticipants) {
            throw new BusinessException("Maximum participants must be greater than or equal to minimum participants");
        }

        if (deadline == null || deadline.isBefore(Instant.now())) {
            throw new BusinessException("Deadline must be in the future");
        }
    }
}
