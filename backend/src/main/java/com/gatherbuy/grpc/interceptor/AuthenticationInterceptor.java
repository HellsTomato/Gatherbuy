package com.gatherbuy.grpc.interceptor;

import com.gatherbuy.security.AuthenticatedUser;
import com.gatherbuy.security.JwtAuthenticationException;
import com.gatherbuy.security.JwtTokenProvider;
import io.grpc.*;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
public class AuthenticationInterceptor implements ServerInterceptor {

    private static final String AUTHORIZATION_METADATA_KEY = "authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final Context.Key<AuthenticatedUser> AUTH_USER_CONTEXT_KEY =
        Context.key("authenticatedUser");

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {

        String methodName = call.getMethodDescriptor().getFullMethodName();

        // Skip authentication for public methods
        if (isPublicMethod(methodName)) {
            return next.startCall(call, headers);
        }

        try {
            String token = extractToken(headers);
            if (token == null) {
                call.close(Status.UNAUTHENTICATED.withDescription("Missing authorization token"), headers);
                return new ServerCall.Listener<>() {};
            }

            Claims claims = jwtTokenProvider.validateAndParseClaims(token);
            UUID userId = jwtTokenProvider.getUserIdFromClaims(claims);
            String email = jwtTokenProvider.getEmailFromClaims(claims);
            String role = jwtTokenProvider.getRoleFromClaims(claims);

            AuthenticatedUser authenticatedUser = new AuthenticatedUser(userId, email, role);
            Context context = Context.current().withValue(AUTH_USER_CONTEXT_KEY, authenticatedUser);

            log.debug("Authenticated user: {} with role: {}", email, role);

            return Contexts.interceptCall(context, call, headers, next);

        } catch (JwtAuthenticationException e) {
            log.warn("JWT authentication failed: {}", e.getMessage());
            call.close(Status.UNAUTHENTICATED.withDescription("Invalid or expired token"), headers);
            return new ServerCall.Listener<>() {};
        } catch (Exception e) {
            log.error("Unexpected error during authentication", e);
            call.close(Status.INTERNAL.withDescription("Authentication error"), headers);
            return new ServerCall.Listener<>() {};
        }
    }

    private String extractToken(Metadata headers) {
        String authorization = headers.get(Metadata.Key.of(AUTHORIZATION_METADATA_KEY, Metadata.ASCII_STRING_MARSHALLER));

        if (authorization != null && authorization.startsWith(BEARER_PREFIX)) {
            return authorization.substring(BEARER_PREFIX.length());
        }

        return null;
    }

    private boolean isPublicMethod(String methodName) {
        return methodName.equals("gatherbuy.auth.v1.AuthService/Register") ||
               methodName.equals("gatherbuy.auth.v1.AuthService/Login") ||
               methodName.equals("grpc.health.v1.Health/Check");
    }

    public static AuthenticatedUser getAuthenticatedUser() {
        AuthenticatedUser user = AUTH_USER_CONTEXT_KEY.get();
        if (user == null) {
            throw Status.UNAUTHENTICATED
                    .withDescription("No authenticated user in context")
                    .asRuntimeException();
        }
        return user;
    }
}
