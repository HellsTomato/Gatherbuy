package com.gatherbuy.mapper;

import com.gatherbuy.domain.*;
import com.gatherbuy.proto.auth.v1.LoginResponse;
import com.gatherbuy.proto.auth.v1.RegisterResponse;
import com.gatherbuy.proto.common.v1.Money;
import com.gatherbuy.proto.common.v1.NotificationType;
import com.gatherbuy.proto.common.v1.PurchaseStatus;
import com.gatherbuy.proto.common.v1.UserRole;
import com.gatherbuy.proto.notifications.v1.Notification;
import com.gatherbuy.proto.purchases.v1.GroupPurchase;
import com.gatherbuy.proto.purchases.v1.Participant;
import com.gatherbuy.proto.users.v1.UserProfile;
import com.google.protobuf.Timestamp;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Mapper for converting domain models to protobuf messages
 */
@Component
public class ProtoMapper {

    // User mappings
    public RegisterResponse toRegisterResponse(User user) {
        return RegisterResponse.newBuilder()
                .setUserId(user.getId().toString())
                .setUsername(user.getUsername())
                .setEmail(user.getEmail())
                .setRole(toProtoUserRole(user.getRole()))
                .build();
    }

    public LoginResponse toLoginResponse(String token, User user) {
        return LoginResponse.newBuilder()
                .setToken(token)
                .setUserId(user.getId().toString())
                .setUsername(user.getUsername())
                .setEmail(user.getEmail())
                .setRole(toProtoUserRole(user.getRole()))
                .build();
    }

    public com.gatherbuy.proto.users.v1.User toProtoUser(User user) {
        return com.gatherbuy.proto.users.v1.User.newBuilder()
                .setId(user.getId().toString())
                .setUsername(user.getUsername())
                .setEmail(user.getEmail())
                .setRole(toProtoUserRole(user.getRole()))
                .setEnabled(user.getEnabled())
                .setCreatedAt(toTimestamp(user.getCreatedAt()))
                .build();
    }

    public UserProfile toUserProfile(User user) {
        UserProfile.Builder builder = UserProfile.newBuilder()
                .setUserId(user.getId().toString())
                .setUsername(user.getUsername())
                .setEmail(user.getEmail())
                .setRole(toProtoUserRole(user.getRole()))
                .setEnabled(user.getEnabled())
                .setCreatedAt(toTimestamp(user.getCreatedAt()));

        return builder.build();
    }

    public com.gatherbuy.proto.users.v1.PurchaseSummary toPurchaseSummary(
            com.gatherbuy.domain.GroupPurchase domain, long participantCount) {
        return com.gatherbuy.proto.users.v1.PurchaseSummary.newBuilder()
                .setId(domain.getId().toString())
                .setTitle(domain.getTitle())
                .setProductName(domain.getProductName())
                .setPricePerParticipant(toProtoMoney(domain.getPricePerParticipant(), domain.getCurrencyCode()))
                .setMinParticipants(domain.getMinParticipants())
                .setMaxParticipants(domain.getMaxParticipants())
                .setCurrentParticipants((int) participantCount)
                .setStatus(toProtoPurchaseStatus(domain.getStatus()))
                .setDeadline(toTimestamp(domain.getDeadline()))
                .setCreatedAt(toTimestamp(domain.getCreatedAt()))
                .build();
    }

    // Purchase mappings
    public GroupPurchase toProtoPurchase(com.gatherbuy.domain.GroupPurchase domain, long participantCount) {
        return GroupPurchase.newBuilder()
                .setId(domain.getId().toString())
                .setTitle(domain.getTitle())
                .setDescription(domain.getDescription())
                .setProductName(domain.getProductName())
                .setProductImageUrl(domain.getProductImageUrl() != null ? domain.getProductImageUrl() : "")
                .setProductUrl(domain.getProductUrl() != null ? domain.getProductUrl() : "")
                .setPricePerParticipant(toProtoMoney(domain.getPricePerParticipant(), domain.getCurrencyCode()))
                .setMinParticipants(domain.getMinParticipants())
                .setMaxParticipants(domain.getMaxParticipants())
                .setCurrentParticipants((int) participantCount)
                .setStatus(toProtoPurchaseStatus(domain.getStatus()))
                .setCreatorId(domain.getCreatorId().toString())
                .setDeadline(toTimestamp(domain.getDeadline()))
                .setCreatedAt(toTimestamp(domain.getCreatedAt()))
                .setUpdatedAt(toTimestamp(domain.getUpdatedAt()))
                .build();
    }

    public Participant toProtoParticipant(PurchaseParticipant domain, String username) {
        return Participant.newBuilder()
                .setUserId(domain.getUserId().toString())
                .setUsername(username)
                .setJoinedAt(toTimestamp(domain.getJoinedAt()))
                .build();
    }

    // Notification mappings
    public Notification toProtoNotification(com.gatherbuy.domain.Notification domain) {
        Notification.Builder builder = Notification.newBuilder()
                .setId(domain.getId().toString())
                .setUserId(domain.getUserId().toString())
                .setType(toProtoNotificationType(domain.getType()))
                .setTitle(domain.getTitle())
                .setMessage(domain.getMessage())
                .setIsRead(domain.getIsRead())
                .setCreatedAt(toTimestamp(domain.getCreatedAt()));

        if (domain.getRelatedPurchaseId() != null) {
            builder.setRelatedPurchaseId(domain.getRelatedPurchaseId().toString());
        }

        return builder.build();
    }

    // Enum conversions
    public UserRole toProtoUserRole(com.gatherbuy.domain.UserRole role) {
        return switch (role) {
            case USER -> UserRole.USER_ROLE_USER;
            case ADMIN -> UserRole.USER_ROLE_ADMIN;
        };
    }

    public PurchaseStatus toProtoPurchaseStatus(com.gatherbuy.domain.PurchaseStatus status) {
        return switch (status) {
            case OPEN -> PurchaseStatus.PURCHASE_STATUS_OPEN;
            case READY -> PurchaseStatus.PURCHASE_STATUS_READY;
            case FULL -> PurchaseStatus.PURCHASE_STATUS_FULL;
            case COMPLETED -> PurchaseStatus.PURCHASE_STATUS_COMPLETED;
            case CANCELLED -> PurchaseStatus.PURCHASE_STATUS_CANCELLED;
            case EXPIRED -> PurchaseStatus.PURCHASE_STATUS_EXPIRED;
        };
    }

    public NotificationType toProtoNotificationType(com.gatherbuy.domain.NotificationType type) {
        return switch (type) {
            case PARTICIPANT_JOINED -> NotificationType.NOTIFICATION_TYPE_PARTICIPANT_JOINED;
            case MIN_PARTICIPANTS_REACHED -> NotificationType.NOTIFICATION_TYPE_MIN_PARTICIPANTS_REACHED;
            case MAX_PARTICIPANTS_REACHED -> NotificationType.NOTIFICATION_TYPE_MAX_PARTICIPANTS_REACHED;
            case PURCHASE_CANCELLED -> NotificationType.NOTIFICATION_TYPE_PURCHASE_CANCELLED;
            case PURCHASE_COMPLETED -> NotificationType.NOTIFICATION_TYPE_PURCHASE_COMPLETED;
            case PURCHASE_EXPIRED -> NotificationType.NOTIFICATION_TYPE_PURCHASE_EXPIRED;
        };
    }

    // Utility conversions
    public Money toProtoMoney(BigDecimal amount, String currencyCode) {
        return Money.newBuilder()
                .setCurrencyCode(currencyCode)
                .setAmount(amount.toPlainString())
                .build();
    }

    public BigDecimal fromProtoMoney(Money money) {
        return new BigDecimal(money.getAmount());
    }

    public Timestamp toTimestamp(Instant instant) {
        if (instant == null) {
            return Timestamp.getDefaultInstance();
        }
        return Timestamp.newBuilder()
                .setSeconds(instant.getEpochSecond())
                .setNanos(instant.getNano())
                .build();
    }

    public Instant fromTimestamp(Timestamp timestamp) {
        return Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanos());
    }
}
