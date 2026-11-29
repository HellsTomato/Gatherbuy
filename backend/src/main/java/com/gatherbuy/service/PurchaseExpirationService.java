package com.gatherbuy.service;

import com.gatherbuy.domain.GroupPurchase;
import com.gatherbuy.domain.PurchaseStatus;
import com.gatherbuy.repository.GroupPurchaseRepository;
import com.gatherbuy.repository.PurchaseParticipantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PurchaseExpirationService {

    private final GroupPurchaseRepository purchaseRepository;
    private final PurchaseParticipantRepository participantRepository;
    private final NotificationService notificationService;

    /**
     * Runs every 5 minutes to check and expire purchases that have passed their deadline.
     * Purchases with enough participants transition to READY, others to EXPIRED.
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    @Transactional
    public void processExpiredPurchases() {
        Instant now = Instant.now();

        List<PurchaseStatus> expirableStatuses = List.of(
            PurchaseStatus.OPEN,
            PurchaseStatus.READY,
            PurchaseStatus.FULL
        );

        List<GroupPurchase> expiredPurchases = purchaseRepository.findExpiredPurchases(now, expirableStatuses);

        if (expiredPurchases.isEmpty()) {
            log.debug("No expired purchases found at {}", now);
            return;
        }

        log.info("Processing {} expired purchases", expiredPurchases.size());

        for (GroupPurchase purchase : expiredPurchases) {
            long participantCount = participantRepository.countByPurchaseId(purchase.getId());

            if (participantCount >= purchase.getMinParticipants()) {
                // Enough participants - set to READY
                if (purchase.getStatus() != PurchaseStatus.READY) {
                    purchase.setStatus(PurchaseStatus.READY);
                    purchaseRepository.save(purchase);
                    log.info("Purchase {} deadline passed with {} participants - status set to READY",
                            purchase.getId(), participantCount);
                }
            } else {
                // Not enough participants - set to EXPIRED
                purchase.setStatus(PurchaseStatus.EXPIRED);
                purchaseRepository.save(purchase);
                notificationService.notifyPurchaseExpired(purchase);
                log.info("Purchase {} expired with only {} of {} minimum participants",
                        purchase.getId(), participantCount, purchase.getMinParticipants());
            }
        }
    }
}
