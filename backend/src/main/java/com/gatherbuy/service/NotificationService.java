package com.gatherbuy.service;

import com.gatherbuy.domain.GroupPurchase;
import com.gatherbuy.domain.Notification;
import com.gatherbuy.domain.NotificationType;
import com.gatherbuy.domain.PurchaseParticipant;
import com.gatherbuy.repository.NotificationRepository;
import com.gatherbuy.repository.PurchaseParticipantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final PurchaseParticipantRepository participantRepository;

    @Transactional(readOnly = true)
    public List<Notification> getAllNotifications(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(UUID userId) {
        return notificationRepository.findByUserIdAndIsReadOrderByCreatedAtDesc(userId, false);
    }

    @Transactional(readOnly = true)
    public long getTotalCount(UUID userId) {
        return notificationRepository.countByUserId(userId);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countByUserIdAndIsRead(userId, false);
    }

    @Transactional
    public boolean markAsRead(UUID notificationId, UUID userId) {
        int updated = notificationRepository.markAsReadByIdAndUserId(notificationId, userId);
        return updated > 0;
    }

    @Transactional
    public int markAllAsRead(UUID userId) {
        return notificationRepository.markAllAsReadByUserId(userId);
    }

    @Transactional
    public void notifyParticipantJoined(GroupPurchase purchase, UUID joinedUserId) {
        List<PurchaseParticipant> participants = participantRepository
                .findByPurchaseIdOrderByJoinedAtAsc(purchase.getId());

        for (PurchaseParticipant participant : participants) {
            // Don't notify the user who just joined
            if (participant.getUserId().equals(joinedUserId)) {
                continue;
            }

            Notification notification = Notification.builder()
                    .userId(participant.getUserId())
                    .type(NotificationType.PARTICIPANT_JOINED)
                    .title("New participant joined")
                    .message(String.format("A new participant joined the purchase: %s", purchase.getTitle()))
                    .relatedPurchaseId(purchase.getId())
                    .isRead(false)
                    .build();

            notificationRepository.save(notification);
        }

        log.debug("Sent participant joined notifications for purchase: {}", purchase.getId());
    }

    @Transactional
    public void notifyMinParticipantsReached(GroupPurchase purchase) {
        List<PurchaseParticipant> participants = participantRepository
                .findByPurchaseIdOrderByJoinedAtAsc(purchase.getId());

        for (PurchaseParticipant participant : participants) {
            Notification notification = Notification.builder()
                    .userId(participant.getUserId())
                    .type(NotificationType.MIN_PARTICIPANTS_REACHED)
                    .title("Minimum participants reached!")
                    .message(String.format("The purchase '%s' has reached the minimum number of participants and is ready!",
                            purchase.getTitle()))
                    .relatedPurchaseId(purchase.getId())
                    .isRead(false)
                    .build();

            notificationRepository.save(notification);
        }

        log.info("Sent min participants reached notifications for purchase: {}", purchase.getId());
    }

    @Transactional
    public void notifyMaxParticipantsReached(GroupPurchase purchase) {
        List<PurchaseParticipant> participants = participantRepository
                .findByPurchaseIdOrderByJoinedAtAsc(purchase.getId());

        for (PurchaseParticipant participant : participants) {
            Notification notification = Notification.builder()
                    .userId(participant.getUserId())
                    .type(NotificationType.MAX_PARTICIPANTS_REACHED)
                    .title("Maximum participants reached!")
                    .message(String.format("The purchase '%s' is now full!", purchase.getTitle()))
                    .relatedPurchaseId(purchase.getId())
                    .isRead(false)
                    .build();

            notificationRepository.save(notification);
        }

        log.info("Sent max participants reached notifications for purchase: {}", purchase.getId());
    }

    @Transactional
    public void notifyPurchaseCancelled(GroupPurchase purchase) {
        List<PurchaseParticipant> participants = participantRepository
                .findByPurchaseIdOrderByJoinedAtAsc(purchase.getId());

        for (PurchaseParticipant participant : participants) {
            Notification notification = Notification.builder()
                    .userId(participant.getUserId())
                    .type(NotificationType.PURCHASE_CANCELLED)
                    .title("Purchase cancelled")
                    .message(String.format("The purchase '%s' has been cancelled", purchase.getTitle()))
                    .relatedPurchaseId(purchase.getId())
                    .isRead(false)
                    .build();

            notificationRepository.save(notification);
        }

        log.info("Sent purchase cancelled notifications for purchase: {}", purchase.getId());
    }

    @Transactional
    public void notifyPurchaseCompleted(GroupPurchase purchase) {
        List<PurchaseParticipant> participants = participantRepository
                .findByPurchaseIdOrderByJoinedAtAsc(purchase.getId());

        for (PurchaseParticipant participant : participants) {
            Notification notification = Notification.builder()
                    .userId(participant.getUserId())
                    .type(NotificationType.PURCHASE_COMPLETED)
                    .title("Purchase completed!")
                    .message(String.format("The purchase '%s' has been completed successfully", purchase.getTitle()))
                    .relatedPurchaseId(purchase.getId())
                    .isRead(false)
                    .build();

            notificationRepository.save(notification);
        }

        log.info("Sent purchase completed notifications for purchase: {}", purchase.getId());
    }

    @Transactional
    public void notifyPurchaseExpired(GroupPurchase purchase) {
        List<PurchaseParticipant> participants = participantRepository
                .findByPurchaseIdOrderByJoinedAtAsc(purchase.getId());

        for (PurchaseParticipant participant : participants) {
            Notification notification = Notification.builder()
                    .userId(participant.getUserId())
                    .type(NotificationType.PURCHASE_EXPIRED)
                    .title("Purchase expired")
                    .message(String.format("The purchase '%s' has expired without reaching minimum participants",
                            purchase.getTitle()))
                    .relatedPurchaseId(purchase.getId())
                    .isRead(false)
                    .build();

            notificationRepository.save(notification);
        }

        log.info("Sent purchase expired notifications for purchase: {}", purchase.getId());
    }
}
