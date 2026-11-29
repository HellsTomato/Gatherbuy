package com.gatherbuy.service;

import com.gatherbuy.domain.GroupPurchase;
import com.gatherbuy.domain.PurchaseParticipant;
import com.gatherbuy.domain.PurchaseStatus;
import com.gatherbuy.exception.BusinessException;
import com.gatherbuy.exception.ResourceNotFoundException;
import com.gatherbuy.repository.GroupPurchaseRepository;
import com.gatherbuy.repository.PurchaseParticipantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceTest {

    @Mock
    private GroupPurchaseRepository purchaseRepository;

    @Mock
    private PurchaseParticipantRepository participantRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private PurchaseService purchaseService;

    private UUID creatorId;
    private GroupPurchase testPurchase;
    private Instant futureDeadline;

    @BeforeEach
    void setUp() {
        creatorId = UUID.randomUUID();
        futureDeadline = Instant.now().plus(7, ChronoUnit.DAYS);

        testPurchase = GroupPurchase.builder()
                .id(UUID.randomUUID())
                .title("Test Purchase")
                .description("Test Description")
                .productName("Test Product")
                .pricePerParticipant(new BigDecimal("100.00"))
                .currencyCode("USD")
                .minParticipants(2)
                .maxParticipants(5)
                .status(PurchaseStatus.OPEN)
                .creatorId(creatorId)
                .deadline(futureDeadline)
                .build();
    }

    @Test
    void createPurchase_Success() {
        // Given
        when(purchaseRepository.save(any(GroupPurchase.class))).thenAnswer(invocation -> {
            GroupPurchase purchase = invocation.getArgument(0);
            purchase.setId(UUID.randomUUID());
            return purchase;
        });
        when(participantRepository.save(any(PurchaseParticipant.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(participantRepository.countByPurchaseId(any(UUID.class))).thenReturn(1L);

        // When
        GroupPurchase result = purchaseService.createPurchase(
                creatorId,
                "New Purchase",
                "Description",
                "Product",
                "http://image.com",
                "http://product.com",
                new BigDecimal("50.00"),
                "USD",
                2,
                5,
                futureDeadline
        );

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("New Purchase");
        assertThat(result.getCreatorId()).isEqualTo(creatorId);
        assertThat(result.getStatus()).isEqualTo(PurchaseStatus.OPEN);

        verify(purchaseRepository, times(2)).save(any(GroupPurchase.class)); // Create + recalculate status
        verify(participantRepository).save(any(PurchaseParticipant.class)); // Creator joins
    }

    @Test
    void createPurchase_InvalidPrice_ThrowsException() {
        // When / Then
        assertThatThrownBy(() -> purchaseService.createPurchase(
                creatorId,
                "Purchase",
                "Description",
                "Product",
                null,
                null,
                BigDecimal.ZERO, // Invalid price
                "USD",
                2,
                5,
                futureDeadline
        ))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Price must be greater than zero");

        verify(purchaseRepository, never()).save(any(GroupPurchase.class));
    }

    @Test
    void createPurchase_MinGreaterThanMax_ThrowsException() {
        // When / Then
        assertThatThrownBy(() -> purchaseService.createPurchase(
                creatorId,
                "Purchase",
                "Description",
                "Product",
                null,
                null,
                new BigDecimal("50.00"),
                "USD",
                5, // min
                2, // max (less than min)
                futureDeadline
        ))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Maximum participants must be greater than or equal to minimum");

        verify(purchaseRepository, never()).save(any(GroupPurchase.class));
    }

    @Test
    void createPurchase_PastDeadline_ThrowsException() {
        // Given
        Instant pastDeadline = Instant.now().minus(1, ChronoUnit.DAYS);

        // When / Then
        assertThatThrownBy(() -> purchaseService.createPurchase(
                creatorId,
                "Purchase",
                "Description",
                "Product",
                null,
                null,
                new BigDecimal("50.00"),
                "USD",
                2,
                5,
                pastDeadline
        ))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Deadline must be in the future");

        verify(purchaseRepository, never()).save(any(GroupPurchase.class));
    }

    @Test
    void joinPurchase_Success() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findByIdForUpdate(purchaseId)).thenReturn(Optional.of(testPurchase));
        when(participantRepository.existsByPurchaseIdAndUserId(purchaseId, userId)).thenReturn(false);
        when(participantRepository.countByPurchaseId(purchaseId)).thenReturn(1L); // Only creator
        when(participantRepository.save(any(PurchaseParticipant.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        purchaseService.joinPurchase(purchaseId, userId);

        // Then
        verify(purchaseRepository).findByIdForUpdate(purchaseId); // Lock acquired
        verify(participantRepository).existsByPurchaseIdAndUserId(purchaseId, userId);
        verify(participantRepository).save(any(PurchaseParticipant.class));
        verify(notificationService).notifyParticipantJoined(eq(testPurchase), eq(userId));
    }

    @Test
    void joinPurchase_AlreadyJoined_ThrowsException() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findByIdForUpdate(purchaseId)).thenReturn(Optional.of(testPurchase));
        when(participantRepository.existsByPurchaseIdAndUserId(purchaseId, userId)).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> purchaseService.joinPurchase(purchaseId, userId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already joined");

        verify(participantRepository, never()).save(any(PurchaseParticipant.class));
    }

    @Test
    void joinPurchase_AfterDeadline_ThrowsException() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();
        testPurchase.setDeadline(Instant.now().minus(1, ChronoUnit.DAYS)); // Past deadline

        when(purchaseRepository.findByIdForUpdate(purchaseId)).thenReturn(Optional.of(testPurchase));

        // When / Then
        assertThatThrownBy(() -> purchaseService.joinPurchase(purchaseId, userId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("after deadline");

        verify(participantRepository, never()).save(any(PurchaseParticipant.class));
    }

    @Test
    void joinPurchase_PurchaseFull_ThrowsException() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();
        testPurchase.setStatus(PurchaseStatus.FULL);

        when(purchaseRepository.findByIdForUpdate(purchaseId)).thenReturn(Optional.of(testPurchase));

        // When / Then
        assertThatThrownBy(() -> purchaseService.joinPurchase(purchaseId, userId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("full");

        verify(participantRepository, never()).save(any(PurchaseParticipant.class));
    }

    @Test
    void joinPurchase_MaxParticipantsReached_ThrowsException() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findByIdForUpdate(purchaseId)).thenReturn(Optional.of(testPurchase));
        when(participantRepository.existsByPurchaseIdAndUserId(purchaseId, userId)).thenReturn(false);
        when(participantRepository.countByPurchaseId(purchaseId)).thenReturn(5L); // Already at max

        // When / Then
        assertThatThrownBy(() -> purchaseService.joinPurchase(purchaseId, userId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("maximum participants");

        verify(participantRepository, never()).save(any(PurchaseParticipant.class));
    }

    @Test
    void joinPurchase_CancelledPurchase_ThrowsException() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();
        testPurchase.setStatus(PurchaseStatus.CANCELLED);

        when(purchaseRepository.findByIdForUpdate(purchaseId)).thenReturn(Optional.of(testPurchase));

        // When / Then
        assertThatThrownBy(() -> purchaseService.joinPurchase(purchaseId, userId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("cancelled");

        verify(participantRepository, never()).save(any(PurchaseParticipant.class));
    }

    @Test
    void leavePurchase_Success() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findByIdForUpdate(purchaseId)).thenReturn(Optional.of(testPurchase));
        when(participantRepository.existsByPurchaseIdAndUserId(purchaseId, userId)).thenReturn(true);
        when(participantRepository.countByPurchaseId(purchaseId)).thenReturn(2L);

        // When
        purchaseService.leavePurchase(purchaseId, userId);

        // Then
        verify(participantRepository).deleteByPurchaseIdAndUserId(purchaseId, userId);
        verify(purchaseRepository).save(any(GroupPurchase.class)); // Status recalculation
    }

    @Test
    void leavePurchase_CreatorCannotLeave_ThrowsException() {
        // Given
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findByIdForUpdate(purchaseId)).thenReturn(Optional.of(testPurchase));
        when(participantRepository.existsByPurchaseIdAndUserId(purchaseId, creatorId)).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> purchaseService.leavePurchase(purchaseId, creatorId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Creator cannot leave");

        verify(participantRepository, never()).deleteByPurchaseIdAndUserId(any(), any());
    }

    @Test
    void leavePurchase_NotParticipant_ThrowsException() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findByIdForUpdate(purchaseId)).thenReturn(Optional.of(testPurchase));
        when(participantRepository.existsByPurchaseIdAndUserId(purchaseId, userId)).thenReturn(false);

        // When / Then
        assertThatThrownBy(() -> purchaseService.leavePurchase(purchaseId, userId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not a participant");

        verify(participantRepository, never()).deleteByPurchaseIdAndUserId(any(), any());
    }

    @Test
    void cancelPurchase_ByCreator_Success() {
        // Given
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(testPurchase));
        when(purchaseRepository.save(any(GroupPurchase.class))).thenReturn(testPurchase);

        // When
        purchaseService.cancelPurchase(purchaseId, creatorId, false);

        // Then
        verify(purchaseRepository).save(argThat(purchase ->
                purchase.getStatus() == PurchaseStatus.CANCELLED
        ));
        verify(notificationService).notifyPurchaseCancelled(testPurchase);
    }

    @Test
    void cancelPurchase_ByAdmin_Success() {
        // Given
        UUID adminId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(testPurchase));
        when(purchaseRepository.save(any(GroupPurchase.class))).thenReturn(testPurchase);

        // When
        purchaseService.cancelPurchase(purchaseId, adminId, true);

        // Then
        verify(purchaseRepository).save(argThat(purchase ->
                purchase.getStatus() == PurchaseStatus.CANCELLED
        ));
        verify(notificationService).notifyPurchaseCancelled(testPurchase);
    }

    @Test
    void cancelPurchase_NotCreatorNotAdmin_ThrowsException() {
        // Given
        UUID otherUserId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(testPurchase));

        // When / Then
        assertThatThrownBy(() -> purchaseService.cancelPurchase(purchaseId, otherUserId, false))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Only the creator or admin");

        verify(purchaseRepository, never()).save(any(GroupPurchase.class));
    }

    @Test
    void completePurchase_Success() {
        // Given
        UUID purchaseId = testPurchase.getId();
        testPurchase.setStatus(PurchaseStatus.READY);

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(testPurchase));
        when(purchaseRepository.save(any(GroupPurchase.class))).thenReturn(testPurchase);

        // When
        purchaseService.completePurchase(purchaseId, creatorId);

        // Then
        verify(purchaseRepository).save(argThat(purchase ->
                purchase.getStatus() == PurchaseStatus.COMPLETED
        ));
        verify(notificationService).notifyPurchaseCompleted(testPurchase);
    }

    @Test
    void completePurchase_NotCreator_ThrowsException() {
        // Given
        UUID otherUserId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();
        testPurchase.setStatus(PurchaseStatus.READY);

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(testPurchase));

        // When / Then
        assertThatThrownBy(() -> purchaseService.completePurchase(purchaseId, otherUserId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Only the creator can complete");

        verify(purchaseRepository, never()).save(any(GroupPurchase.class));
    }

    @Test
    void completePurchase_InvalidStatus_ThrowsException() {
        // Given
        UUID purchaseId = testPurchase.getId();
        testPurchase.setStatus(PurchaseStatus.OPEN); // Not READY or FULL

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(testPurchase));

        // When / Then
        assertThatThrownBy(() -> purchaseService.completePurchase(purchaseId, creatorId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("must be READY or FULL");

        verify(purchaseRepository, never()).save(any(GroupPurchase.class));
    }

    @Test
    void updatePurchase_Success() {
        // Given
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(testPurchase));
        when(participantRepository.countByPurchaseId(purchaseId)).thenReturn(2L);
        when(purchaseRepository.save(any(GroupPurchase.class))).thenReturn(testPurchase);

        // When
        GroupPurchase result = purchaseService.updatePurchase(
                purchaseId,
                creatorId,
                "Updated Title",
                "Updated Description",
                "http://newimage.com",
                "http://newproduct.com",
                new BigDecimal("75.00"),
                2,
                10,
                futureDeadline
        );

        // Then
        assertThat(result).isNotNull();
        verify(purchaseRepository, atLeastOnce()).save(testPurchase);
        assertThat(result.getStatus()).isEqualTo(PurchaseStatus.READY);
        assertThat(result.getTitle()).isEqualTo("Updated Title");
        assertThat(result.getPricePerParticipant()).isEqualByComparingTo("75.00");
    }

    @Test
    void updatePurchase_NotCreator_ThrowsException() {
        // Given
        UUID otherUserId = UUID.randomUUID();
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(testPurchase));

        // When / Then
        assertThatThrownBy(() -> purchaseService.updatePurchase(
                purchaseId,
                otherUserId,
                "Title",
                "Description",
                null,
                null,
                new BigDecimal("50.00"),
                2,
                5,
                futureDeadline
        ))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Only the creator can update");

        verify(purchaseRepository, never()).save(any(GroupPurchase.class));
    }

    @Test
    void updatePurchase_MaxLessThanCurrentParticipants_ThrowsException() {
        // Given
        UUID purchaseId = testPurchase.getId();

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(testPurchase));
        when(participantRepository.countByPurchaseId(purchaseId)).thenReturn(5L); // Current participants

        // When / Then
        assertThatThrownBy(() -> purchaseService.updatePurchase(
                purchaseId,
                creatorId,
                "Title",
                "Description",
                null,
                null,
                new BigDecimal("50.00"),
                2,
                3, // Less than current 5 participants
                futureDeadline
        ))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Cannot set max participants below current participant count");

        verify(purchaseRepository, never()).save(any(GroupPurchase.class));
    }

    @Test
    void getPurchase_NotFound_ThrowsException() {
        // Given
        UUID purchaseId = UUID.randomUUID();
        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> purchaseService.getPurchase(purchaseId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(purchaseRepository).findById(purchaseId);
    }

    @Test
    void listActivePurchases_ReturnsOnlyActive() {
        // Given
        List<PurchaseStatus> activeStatuses = List.of(
                PurchaseStatus.OPEN,
                PurchaseStatus.READY,
                PurchaseStatus.FULL
        );
        List<GroupPurchase> activePurchases = List.of(testPurchase);

        when(purchaseRepository.findByStatusInOrderByCreatedAtDesc(activeStatuses))
                .thenReturn(activePurchases);

        // When
        List<GroupPurchase> result = purchaseService.listActivePurchases();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(testPurchase);
        verify(purchaseRepository).findByStatusInOrderByCreatedAtDesc(activeStatuses);
    }
}
