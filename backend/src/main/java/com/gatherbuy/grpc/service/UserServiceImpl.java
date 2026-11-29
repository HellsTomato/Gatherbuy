package com.gatherbuy.grpc.service;

import com.gatherbuy.domain.GroupPurchase;
import com.gatherbuy.domain.User;
import com.gatherbuy.exception.BusinessException;
import com.gatherbuy.grpc.interceptor.AuthenticationInterceptor;
import com.gatherbuy.mapper.ProtoMapper;
import com.gatherbuy.proto.users.v1.*;
import com.gatherbuy.security.AuthenticatedUser;
import com.gatherbuy.service.AuthService;
import com.gatherbuy.service.PurchaseService;
import com.gatherbuy.service.UserService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;
import java.util.UUID;

/**
 * gRPC implementation of UserService
 */
@GrpcService
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl extends UserServiceGrpc.UserServiceImplBase {

    private final AuthService authService;
    private final UserService userService;
    private final PurchaseService purchaseService;
    private final ProtoMapper protoMapper;

    @Override
    public void getCurrentUser(GetCurrentUserRequest request, StreamObserver<GetCurrentUserResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC GetCurrentUser request for user: {}", authenticatedUser.getUserId());

            User user = authService.getUserById(authenticatedUser.getUserId());

            GetCurrentUserResponse response = GetCurrentUserResponse.newBuilder()
                    .setUser(protoMapper.toProtoUser(user))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (BusinessException e) {
            log.warn("GetCurrentUser failed: {}", e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error in GetCurrentUser", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to get current user")
                    .asRuntimeException());
        }
    }

    @Override
    public void updateProfile(UpdateProfileRequest request, StreamObserver<UpdateProfileResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC UpdateProfile request for user: {}", authenticatedUser.getUserId());

            if (request.getUsername() == null || request.getUsername().isBlank()) {
                throw new BusinessException("Username is required");
            }

            User user = userService.updateProfile(authenticatedUser.getUserId(), request.getUsername());

            UpdateProfileResponse response = UpdateProfileResponse.newBuilder()
                    .setUser(protoMapper.toProtoUser(user))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Successfully updated profile for user: {}", authenticatedUser.getUserId());

        } catch (BusinessException e) {
            log.warn("UpdateProfile failed: {}", e.getMessage());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error in UpdateProfile", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to update profile")
                    .asRuntimeException());
        }
    }

    @Override
    public void getCreatedPurchases(GetCreatedPurchasesRequest request,
                                   StreamObserver<GetCreatedPurchasesResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC GetCreatedPurchases request for user: {}", authenticatedUser.getUserId());

            List<GroupPurchase> purchases = purchaseService.getCreatedPurchases(authenticatedUser.getUserId());

            GetCreatedPurchasesResponse.Builder responseBuilder = GetCreatedPurchasesResponse.newBuilder();
            for (GroupPurchase purchase : purchases) {
                long participantCount = purchaseService.getParticipantCount(purchase.getId());
                responseBuilder.addPurchases(protoMapper.toPurchaseSummary(purchase, participantCount));
            }

            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("Unexpected error in GetCreatedPurchases", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to get created purchases")
                    .asRuntimeException());
        }
    }

    @Override
    public void getJoinedPurchases(GetJoinedPurchasesRequest request,
                                  StreamObserver<GetJoinedPurchasesResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC GetJoinedPurchases request for user: {}", authenticatedUser.getUserId());

            List<GroupPurchase> purchases = purchaseService.getJoinedPurchases(authenticatedUser.getUserId());

            GetJoinedPurchasesResponse.Builder responseBuilder = GetJoinedPurchasesResponse.newBuilder();
            for (GroupPurchase purchase : purchases) {
                long participantCount = purchaseService.getParticipantCount(purchase.getId());
                responseBuilder.addPurchases(protoMapper.toPurchaseSummary(purchase, participantCount));
            }

            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("Unexpected error in GetJoinedPurchases", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to get joined purchases")
                    .asRuntimeException());
        }
    }
}
