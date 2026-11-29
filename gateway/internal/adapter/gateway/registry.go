package gateway

import (
	"context"

	"github.com/grpc-ecosystem/grpc-gateway/v2/runtime"
	"google.golang.org/grpc"

	authv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/auth/v1"
	notificationsv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/notifications/v1"
	purchasesv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/purchases/v1"
	usersv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/users/v1"
)

// Register connects all services from ../proto to the same Java backend.
func Register(ctx context.Context, mux *runtime.ServeMux, conn *grpc.ClientConn) error {
	for _, register := range []func(context.Context, *runtime.ServeMux, *grpc.ClientConn) error{
		authv1.RegisterAuthServiceHandler,
		usersv1.RegisterUserServiceHandler,
		purchasesv1.RegisterPurchaseServiceHandler,
		notificationsv1.RegisterNotificationServiceHandler,
	} {
		if err := register(ctx, mux, conn); err != nil {
			return err
		}
	}
	return nil
}
