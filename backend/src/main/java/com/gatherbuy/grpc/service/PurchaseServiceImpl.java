package com.gatherbuy.grpc.service;

import com.gatherbuy.domain.GroupPurchase;
import com.gatherbuy.domain.PurchaseParticipant;
import com.gatherbuy.domain.User;
import com.gatherbuy.domain.UserRole;
import com.gatherbuy.exception.BusinessException;
import com.gatherbuy.exception.ResourceNotFoundException;
import com.gatherbuy.grpc.interceptor.AuthenticationInterceptor;
import com.gatherbuy.mapper.ProtoMapper;
import com.gatherbuy.proto.purchases.v1.*;
import com.gatherbuy.security.AuthenticatedUser;
import com.gatherbuy.service.AuthService;
import com.gatherbuy.service.PurchaseService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * gRPC implementation of PurchaseService
 */
@GrpcService
@RequiredArgsConstructor
@Slf4j
public class PurchaseServiceImpl extends PurchaseServiceGrpc.PurchaseServiceImplBase {

    private final PurchaseService purchaseService;
    private final AuthService authService;
    private final ProtoMapper protoMapper;

    @Override
    public void createPurchase(CreatePurchaseRequest request,
                              StreamObserver<CreatePurchaseResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC CreatePurchase request from user: {}", authenticatedUser.getUserId());

            validateCreatePurchaseRequest(request);

            BigDecimal price = protoMapper.fromProtoMoney(request.getPricePerParticipant());
            Instant deadline = protoMapper.fromTimestamp(request.getDeadline());

            GroupPurchase purchase = purchaseService.createPurchase(
                    authenticatedUser.getUserId(),
                    request.getTitle(),
                    request.getDescription(),
                    request.getProductName(),
                    request.getProductImageUrl(),
                    request.getProductUrl(),
                    price,
                    request.getPricePerParticipant().getCurrencyCode(),
                    request.getMinParticipants(),
                    request.getMaxParticipants(),
                    deadline
            );

            long participantCount = purchaseService.getParticipantCount(purchase.getId());

            CreatePurchaseResponse response = CreatePurchaseResponse.newBuilder()
                    .setPurchase(protoMapper.toProtoPurchase(purchase, participantCount))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Successfully created purchase: {}", purchase.getId());

        } catch (BusinessException e) {
            log.warn("CreatePurchase failed: {}", e.getMessage());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error in CreatePurchase", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to create purchase")
                    .asRuntimeException());
        }
    }

    @Override
    public void getPurchase(GetPurchaseRequest request,
                           StreamObserver<GetPurchaseResponse> responseObserver) {
        try {
            log.info("gRPC GetPurchase request for purchase: {}", request.getPurchaseId());

            UUID purchaseId = UUID.fromString(request.getPurchaseId());
            GroupPurchase purchase = purchaseService.getPurchase(purchaseId);
            long participantCount = purchaseService.getParticipantCount(purchaseId);

            GetPurchaseResponse response = GetPurchaseResponse.newBuilder()
                    .setPurchase(protoMapper.toProtoPurchase(purchase, participantCount))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (ResourceNotFoundException e) {
            log.warn("Purchase not found: {}", e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid purchase ID: {}", request.getPurchaseId());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Invalid purchase ID")
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error in GetPurchase", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to get purchase")
                    .asRuntimeException());
        }
    }

    @Override
    public void listPurchases(ListPurchasesRequest request,
                             StreamObserver<ListPurchasesResponse> responseObserver) {
        try {
            log.info("gRPC ListPurchases request");

            List<GroupPurchase> purchases = purchaseService.listActivePurchases();

            ListPurchasesResponse.Builder responseBuilder = ListPurchasesResponse.newBuilder();
            for (GroupPurchase purchase : purchases) {
                long participantCount = purchaseService.getParticipantCount(purchase.getId());
                responseBuilder.addPurchases(protoMapper.toProtoPurchase(purchase, participantCount));
            }

            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("Unexpected error in ListPurchases", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to list purchases")
                    .asRuntimeException());
        }
    }

    @Override
    public void updatePurchase(UpdatePurchaseRequest request,
                              StreamObserver<UpdatePurchaseResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC UpdatePurchase request from user: {}", authenticatedUser.getUserId());

            validateUpdatePurchaseRequest(request);

            UUID purchaseId = UUID.fromString(request.getPurchaseId());
            BigDecimal price = protoMapper.fromProtoMoney(request.getPricePerParticipant());
            Instant deadline = protoMapper.fromTimestamp(request.getDeadline());

            GroupPurchase purchase = purchaseService.updatePurchase(
                    purchaseId,
                    authenticatedUser.getUserId(),
                    request.getTitle(),
                    request.getDescription(),
                    request.getProductImageUrl(),
                    request.getProductUrl(),
                    price,
                    request.getMinParticipants(),
                    request.getMaxParticipants(),
                    deadline
            );

            long participantCount = purchaseService.getParticipantCount(purchaseId);

            UpdatePurchaseResponse response = UpdatePurchaseResponse.newBuilder()
                    .setPurchase(protoMapper.toProtoPurchase(purchase, participantCount))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Successfully updated purchase: {}", purchaseId);

        } catch (BusinessException e) {
            log.warn("UpdatePurchase failed: {}", e.getMessage());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (ResourceNotFoundException e) {
            log.warn("Purchase not found: {}", e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error in UpdatePurchase", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to update purchase")
                    .asRuntimeException());
        }
    }

    @Override
    public void joinPurchase(JoinPurchaseRequest request,
                            StreamObserver<JoinPurchaseResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC JoinPurchase request from user: {}", authenticatedUser.getUserId());

            UUID purchaseId = UUID.fromString(request.getPurchaseId());
            purchaseService.joinPurchase(purchaseId, authenticatedUser.getUserId());

            JoinPurchaseResponse response = JoinPurchaseResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Successfully joined purchase")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("User {} successfully joined purchase {}", authenticatedUser.getUserId(), purchaseId);

        } catch (BusinessException e) {
            log.warn("JoinPurchase failed: {}", e.getMessage());
            responseObserver.onError(Status.FAILED_PRECONDITION
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (ResourceNotFoundException e) {
            log.warn("Purchase not found: {}", e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error in JoinPurchase", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to join purchase")
                    .asRuntimeException());
        }
    }

    @Override
    public void leavePurchase(LeavePurchaseRequest request,
                             StreamObserver<LeavePurchaseResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC LeavePurchase request from user: {}", authenticatedUser.getUserId());

            UUID purchaseId = UUID.fromString(request.getPurchaseId());
            purchaseService.leavePurchase(purchaseId, authenticatedUser.getUserId());

            LeavePurchaseResponse response = LeavePurchaseResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Successfully left purchase")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("User {} successfully left purchase {}", authenticatedUser.getUserId(), purchaseId);

        } catch (BusinessException e) {
            log.warn("LeavePurchase failed: {}", e.getMessage());
            responseObserver.onError(Status.FAILED_PRECONDITION
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (ResourceNotFoundException e) {
            log.warn("Purchase not found: {}", e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error in LeavePurchase", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to leave purchase")
                    .asRuntimeException());
        }
    }

    @Override
    public void cancelPurchase(CancelPurchaseRequest request,
                              StreamObserver<CancelPurchaseResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC CancelPurchase request from user: {}", authenticatedUser.getUserId());

            UUID purchaseId = UUID.fromString(request.getPurchaseId());
            boolean isAdmin = UserRole.ADMIN.name().equals(authenticatedUser.getRole());

            purchaseService.cancelPurchase(purchaseId, authenticatedUser.getUserId(), isAdmin);

            CancelPurchaseResponse response = CancelPurchaseResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Successfully cancelled purchase")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Successfully cancelled purchase: {}", purchaseId);

        } catch (BusinessException e) {
            log.warn("CancelPurchase failed: {}", e.getMessage());
            responseObserver.onError(Status.PERMISSION_DENIED
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (ResourceNotFoundException e) {
            log.warn("Purchase not found: {}", e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error in CancelPurchase", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to cancel purchase")
                    .asRuntimeException());
        }
    }

    @Override
    public void completePurchase(CompletePurchaseRequest request,
                                StreamObserver<CompletePurchaseResponse> responseObserver) {
        try {
            AuthenticatedUser authenticatedUser = AuthenticationInterceptor.getAuthenticatedUser();
            log.info("gRPC CompletePurchase request from user: {}", authenticatedUser.getUserId());

            UUID purchaseId = UUID.fromString(request.getPurchaseId());
            purchaseService.completePurchase(purchaseId, authenticatedUser.getUserId());

            CompletePurchaseResponse response = CompletePurchaseResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Successfully completed purchase")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Successfully completed purchase: {}", purchaseId);

        } catch (BusinessException e) {
            log.warn("CompletePurchase failed: {}", e.getMessage());
            responseObserver.onError(Status.FAILED_PRECONDITION
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (ResourceNotFoundException e) {
            log.warn("Purchase not found: {}", e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error in CompletePurchase", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to complete purchase")
                    .asRuntimeException());
        }
    }

    @Override
    public void getParticipants(GetParticipantsRequest request,
                               StreamObserver<GetParticipantsResponse> responseObserver) {
        try {
            log.info("gRPC GetParticipants request for purchase: {}", request.getPurchaseId());

            UUID purchaseId = UUID.fromString(request.getPurchaseId());
            List<PurchaseParticipant> participants = purchaseService.getParticipants(purchaseId);

            GetParticipantsResponse.Builder responseBuilder = GetParticipantsResponse.newBuilder()
                    .setTotalCount(participants.size());

            for (PurchaseParticipant participant : participants) {
                User user = authService.getUserById(participant.getUserId());
                responseBuilder.addParticipants(
                        protoMapper.toProtoParticipant(participant, user.getUsername())
                );
            }

            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();

        } catch (ResourceNotFoundException e) {
            log.warn("Purchase not found: {}", e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error in GetParticipants", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to get participants")
                    .asRuntimeException());
        }
    }

    private void validateCreatePurchaseRequest(CreatePurchaseRequest request) {
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new BusinessException("Title is required");
        }
        if (request.getDescription() == null || request.getDescription().isBlank()) {
            throw new BusinessException("Description is required");
        }
        if (request.getProductName() == null || request.getProductName().isBlank()) {
            throw new BusinessException("Product name is required");
        }
        if (request.getPricePerParticipant() == null) {
            throw new BusinessException("Price is required");
        }
        if (request.getMinParticipants() <= 0) {
            throw new BusinessException("Minimum participants must be greater than zero");
        }
        if (request.getMaxParticipants() <= 0) {
            throw new BusinessException("Maximum participants must be greater than zero");
        }
        if (request.getDeadline() == null) {
            throw new BusinessException("Deadline is required");
        }
    }

    private void validateUpdatePurchaseRequest(UpdatePurchaseRequest request) {
        if (request.getPurchaseId() == null || request.getPurchaseId().isBlank()) {
            throw new BusinessException("Purchase ID is required");
        }
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new BusinessException("Title is required");
        }
        if (request.getDescription() == null || request.getDescription().isBlank()) {
            throw new BusinessException("Description is required");
        }
        if (request.getPricePerParticipant() == null) {
            throw new BusinessException("Price is required");
        }
        if (request.getMinParticipants() <= 0) {
            throw new BusinessException("Minimum participants must be greater than zero");
        }
        if (request.getMaxParticipants() <= 0) {
            throw new BusinessException("Maximum participants must be greater than zero");
        }
        if (request.getDeadline() == null) {
            throw new BusinessException("Deadline is required");
        }
    }
}
