package com.gatherbuy.grpc.service;

import com.gatherbuy.domain.Notification;
import com.gatherbuy.exception.BusinessException;
import com.gatherbuy.exception.ResourceNotFoundException;
import com.gatherbuy.grpc.interceptor.AuthenticationInterceptor;
import com.gatherbuy.mapper.ProtoMapper;
import com.gatherbuy.proto.notifications.v1.*;
import com.gatherbuy.security.AuthenticatedUser;
import com.gatherbuy.service.NotificationService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;
import java.util.UUID;

/**
 * gRPC implementation of NotificationService
 */
@GrpcService
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl extends NotificationServiceGrpc.NotificationServiceImplBase {

    private final NotificationService notificationService;
    private final ProtoMapper protoMapper;

    @Override
    public void listNotifications(ListNotificationsRequest request,
                                 StreamObserver<ListNotificationsResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC ListNotifications request for user: {}", authenticatedUser.getUserId());

            List<Notification> notifications;
            if (request.getUnreadOnly()) {
                notifications = notificationService.getUnreadNotifications(authenticatedUser.getUserId());
            } else {
                notifications = notificationService.getAllNotifications(authenticatedUser.getUserId());
            }

            long totalCount = notificationService.getTotalCount(authenticatedUser.getUserId());
            long unreadCount = notificationService.getUnreadCount(authenticatedUser.getUserId());

            ListNotificationsResponse.Builder responseBuilder = ListNotificationsResponse.newBuilder()
                    .setTotalCount((int) totalCount)
                    .setUnreadCount((int) unreadCount);

            for (Notification notification : notifications) {
                responseBuilder.addNotifications(protoMapper.toProtoNotification(notification));
            }

            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("Unexpected error in ListNotifications", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to list notifications")
                    .asRuntimeException());
        }
    }

    @Override
    public void markNotificationRead(MarkNotificationReadRequest request,
                                    StreamObserver<MarkNotificationReadResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC MarkNotificationRead request for notification: {}", request.getNotificationId());

            if (request.getNotificationId() == null || request.getNotificationId().isBlank()) {
                throw new BusinessException("Notification ID is required");
            }

            UUID notificationId = UUID.fromString(request.getNotificationId());
            notificationService.markAsRead(notificationId, authenticatedUser.getUserId());

            MarkNotificationReadResponse response = MarkNotificationReadResponse.newBuilder()
                    .setSuccess(true)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Successfully marked notification {} as read", notificationId);

        } catch (BusinessException e) {
            log.warn("MarkNotificationRead failed: {}", e.getMessage());
            responseObserver.onError(Status.PERMISSION_DENIED
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (ResourceNotFoundException e) {
            log.warn("Notification not found: {}", e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid notification ID: {}", request.getNotificationId());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Invalid notification ID")
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error in MarkNotificationRead", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to mark notification as read")
                    .asRuntimeException());
        }
    }

    @Override
    public void markAllNotificationsRead(MarkAllNotificationsReadRequest request,
                                        StreamObserver<MarkAllNotificationsReadResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC MarkAllNotificationsRead request for user: {}", authenticatedUser.getUserId());

            int markedCount = notificationService.markAllAsRead(authenticatedUser.getUserId());

            MarkAllNotificationsReadResponse response = MarkAllNotificationsReadResponse.newBuilder()
                    .setMarkedCount(markedCount)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Successfully marked {} notifications as read for user {}", markedCount, authenticatedUser.getUserId());

        } catch (Exception e) {
            log.error("Unexpected error in MarkAllNotificationsRead", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to mark all notifications as read")
                    .asRuntimeException());
        }
    }
}
