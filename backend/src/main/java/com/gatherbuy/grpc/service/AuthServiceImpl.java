package com.gatherbuy.grpc.service;

import com.gatherbuy.domain.User;
import com.gatherbuy.exception.BusinessException;
import com.gatherbuy.mapper.ProtoMapper;
import com.gatherbuy.proto.auth.v1.AuthServiceGrpc;
import com.gatherbuy.proto.auth.v1.LoginRequest;
import com.gatherbuy.proto.auth.v1.LoginResponse;
import com.gatherbuy.proto.auth.v1.RegisterRequest;
import com.gatherbuy.proto.auth.v1.RegisterResponse;
import com.gatherbuy.service.AuthService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

/**
 * gRPC implementation of AuthService
 */
@GrpcService
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl extends AuthServiceGrpc.AuthServiceImplBase {

    private final AuthService authService;
    private final ProtoMapper protoMapper;

    @Override
    public void register(RegisterRequest request, StreamObserver<RegisterResponse> responseObserver) {
        try {
            log.info("gRPC Register request for email: {}", request.getEmail());

            // Validate input
            validateRegisterRequest(request);

            // Register user
            User user = authService.register(
                    request.getUsername(),
                    request.getEmail(),
                    request.getPassword()
            );

            // Build response
            RegisterResponse response = protoMapper.toRegisterResponse(user);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Successfully registered user: {}", user.getEmail());

        } catch (BusinessException e) {
            log.warn("Registration failed: {}", e.getMessage());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error during registration", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Registration failed")
                    .asRuntimeException());
        }
    }

    @Override
    public void login(LoginRequest request, StreamObserver<LoginResponse> responseObserver) {
        try {
            log.info("gRPC Login request for email: {}", request.getEmail());

            // Validate input
            validateLoginRequest(request);

            // Login and get token
            String token = authService.login(request.getEmail(), request.getPassword());

            // Get user info
            User user = authService.getUserByEmail(request.getEmail());

            // Build response
            LoginResponse response = protoMapper.toLoginResponse(token, user);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Successfully logged in user: {}", user.getEmail());

        } catch (BusinessException e) {
            log.warn("Login failed: {}", e.getMessage());
            responseObserver.onError(Status.UNAUTHENTICATED
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Unexpected error during login", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Login failed")
                    .asRuntimeException());
        }
    }

    private void validateRegisterRequest(RegisterRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new BusinessException("Username is required");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BusinessException("Email is required");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BusinessException("Password is required");
        }
        if (request.getPassword().length() < 6) {
            throw new BusinessException("Password must be at least 6 characters");
        }
    }

    private void validateLoginRequest(LoginRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BusinessException("Email is required");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BusinessException("Password is required");
        }
    }
}
