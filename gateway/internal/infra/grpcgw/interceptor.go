package grpcgw

import (
	"context"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/ctxkeys"
	"go.uber.org/zap"
	"google.golang.org/grpc"
	"google.golang.org/grpc/codes"
	"google.golang.org/grpc/metadata"
	"google.golang.org/grpc/status"
	"strings"
	"time"
)

// Interceptor forwards an explicit metadata allowlist and limits downstream time.
// Signature validation, authentication and authorization belong to Java Backend.
type Interceptor struct {
	timeout time.Duration
	log     *zap.Logger
}

func NewInterceptor(log *zap.Logger, timeout time.Duration) *Interceptor {
	return &Interceptor{timeout, log}
}
func (i *Interceptor) Unary() grpc.UnaryClientInterceptor {
	return func(ctx context.Context, method string, req, reply any, cc *grpc.ClientConn, invoke grpc.UnaryInvoker, opts ...grpc.CallOption) error {
		incoming, _ := metadata.FromOutgoingContext(ctx)
		outgoing := metadata.MD{}
		if values := incoming.Get("authorization"); len(values) > 0 {
			if len(values) != 1 {
				return status.Error(codes.Unauthenticated, "invalid authorization header")
			}
			parts := strings.Fields(values[0])
			if len(parts) != 2 || !strings.EqualFold(parts[0], "Bearer") || !validTokenFormat(parts[1]) {
				return status.Error(codes.Unauthenticated, "invalid authorization header")
			}
			outgoing.Set("authorization", "Bearer "+parts[1])
		}
		for _, key := range []string{"accept-language", "x-request-id", "x-correlation-id"} {
			if values := incoming.Get(key); len(values) > 0 {
				outgoing.Set(key, values...)
			}
		}
		for header, key := range map[string]ctxkeys.Key{"x-request-id": ctxkeys.RequestIDKey, "x-correlation-id": ctxkeys.CorrelationIDKey} {
			if value := ctxkeys.Get(ctx, key); value != "" {
				outgoing.Set(header, value)
			}
		}
		ctx, cancel := context.WithTimeout(metadata.NewOutgoingContext(ctx, outgoing), i.timeout)
		defer cancel()
		err := invoke(ctx, method, req, reply, cc, opts...)
		if code := status.Code(err); code == codes.Internal || code == codes.Unknown || code == codes.DataLoss {
			// Keep logs technical; downstream error descriptions can contain secrets.
			i.log.Error("backend RPC failed", zap.String("rpc", method), zap.String("code", code.String()))
		}
		return err
	}
}
func validTokenFormat(token string) bool {
	for _, c := range token {
		if !(c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || strings.ContainsRune("-._~+/=", c)) {
			return false
		}
	}
	return token != ""
}
