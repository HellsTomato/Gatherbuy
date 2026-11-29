package gateway

import (
	"context"

	"connectrpc.com/connect/v2"
	"connectrpc.com/connect/v2/connectproto"
	"google.golang.org/grpc"
	"google.golang.org/grpc/codes"
	"google.golang.org/grpc/metadata"
	"google.golang.org/grpc/status"

	authv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/auth/v1"
	authconnect "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/auth/v1/authv1connect"
	notificationsv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/notifications/v1"
	notificationsconnect "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/notifications/v1/notificationsv1connect"
	purchasesv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/purchases/v1"
	purchasesconnect "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/purchases/v1/purchasesv1connect"
	usersv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/users/v1"
	usersconnect "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/users/v1/usersv1connect"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/ctxkeys"
)

func RegisterConnect(server *connect.Server, conn *grpc.ClientConn) {
	authconnect.RegisterAuthServiceHandler(server, &authAdapter{client: authv1.NewAuthServiceClient(conn)})
	usersconnect.RegisterUserServiceHandler(server, &usersAdapter{client: usersv1.NewUserServiceClient(conn)})
	purchasesconnect.RegisterPurchaseServiceHandler(server, &purchasesAdapter{client: purchasesv1.NewPurchaseServiceClient(conn)})
	notificationsconnect.RegisterNotificationServiceHandler(server, &notificationsAdapter{client: notificationsv1.NewNotificationServiceClient(conn)})
}

type authAdapter struct{ client authv1.AuthServiceClient }

func (a *authAdapter) Register(ctx context.Context, req *authv1.RegisterRequest) (*authv1.RegisterResponse, error) {
	return forward(ctx, req, a.client.Register)
}
func (a *authAdapter) Login(ctx context.Context, req *authv1.LoginRequest) (*authv1.LoginResponse, error) {
	return forward(ctx, req, a.client.Login)
}

type usersAdapter struct{ client usersv1.UserServiceClient }

func (a *usersAdapter) GetCurrentUser(ctx context.Context, req *usersv1.GetCurrentUserRequest) (*usersv1.GetCurrentUserResponse, error) {
	return forward(ctx, req, a.client.GetCurrentUser)
}
func (a *usersAdapter) UpdateProfile(ctx context.Context, req *usersv1.UpdateProfileRequest) (*usersv1.UpdateProfileResponse, error) {
	return forward(ctx, req, a.client.UpdateProfile)
}
func (a *usersAdapter) GetCreatedPurchases(ctx context.Context, req *usersv1.GetCreatedPurchasesRequest) (*usersv1.GetCreatedPurchasesResponse, error) {
	return forward(ctx, req, a.client.GetCreatedPurchases)
}
func (a *usersAdapter) GetJoinedPurchases(ctx context.Context, req *usersv1.GetJoinedPurchasesRequest) (*usersv1.GetJoinedPurchasesResponse, error) {
	return forward(ctx, req, a.client.GetJoinedPurchases)
}

type purchasesAdapter struct {
	client purchasesv1.PurchaseServiceClient
}

func (a *purchasesAdapter) CreatePurchase(ctx context.Context, req *purchasesv1.CreatePurchaseRequest) (*purchasesv1.CreatePurchaseResponse, error) {
	return forward(ctx, req, a.client.CreatePurchase)
}
func (a *purchasesAdapter) GetPurchase(ctx context.Context, req *purchasesv1.GetPurchaseRequest) (*purchasesv1.GetPurchaseResponse, error) {
	return forward(ctx, req, a.client.GetPurchase)
}
func (a *purchasesAdapter) ListPurchases(ctx context.Context, req *purchasesv1.ListPurchasesRequest) (*purchasesv1.ListPurchasesResponse, error) {
	return forward(ctx, req, a.client.ListPurchases)
}
func (a *purchasesAdapter) UpdatePurchase(ctx context.Context, req *purchasesv1.UpdatePurchaseRequest) (*purchasesv1.UpdatePurchaseResponse, error) {
	return forward(ctx, req, a.client.UpdatePurchase)
}
func (a *purchasesAdapter) JoinPurchase(ctx context.Context, req *purchasesv1.JoinPurchaseRequest) (*purchasesv1.JoinPurchaseResponse, error) {
	return forward(ctx, req, a.client.JoinPurchase)
}
func (a *purchasesAdapter) LeavePurchase(ctx context.Context, req *purchasesv1.LeavePurchaseRequest) (*purchasesv1.LeavePurchaseResponse, error) {
	return forward(ctx, req, a.client.LeavePurchase)
}
func (a *purchasesAdapter) CancelPurchase(ctx context.Context, req *purchasesv1.CancelPurchaseRequest) (*purchasesv1.CancelPurchaseResponse, error) {
	return forward(ctx, req, a.client.CancelPurchase)
}
func (a *purchasesAdapter) CompletePurchase(ctx context.Context, req *purchasesv1.CompletePurchaseRequest) (*purchasesv1.CompletePurchaseResponse, error) {
	return forward(ctx, req, a.client.CompletePurchase)
}
func (a *purchasesAdapter) GetParticipants(ctx context.Context, req *purchasesv1.GetParticipantsRequest) (*purchasesv1.GetParticipantsResponse, error) {
	return forward(ctx, req, a.client.GetParticipants)
}

type notificationsAdapter struct {
	client notificationsv1.NotificationServiceClient
}

func (a *notificationsAdapter) ListNotifications(ctx context.Context, req *notificationsv1.ListNotificationsRequest) (*notificationsv1.ListNotificationsResponse, error) {
	return forward(ctx, req, a.client.ListNotifications)
}
func (a *notificationsAdapter) MarkNotificationRead(ctx context.Context, req *notificationsv1.MarkNotificationReadRequest) (*notificationsv1.MarkNotificationReadResponse, error) {
	return forward(ctx, req, a.client.MarkNotificationRead)
}
func (a *notificationsAdapter) MarkAllNotificationsRead(ctx context.Context, req *notificationsv1.MarkAllNotificationsReadRequest) (*notificationsv1.MarkAllNotificationsReadResponse, error) {
	return forward(ctx, req, a.client.MarkAllNotificationsRead)
}

func forward[Req, Res any](ctx context.Context, req *Req, call func(context.Context, *Req, ...grpc.CallOption) (*Res, error)) (*Res, error) {
	md := metadata.MD{}
	if info, ok := connect.CallInfoForServerContext(ctx); ok {
		if values := info.RequestHeader().Values("Authorization"); len(values) > 0 {
			md.Set("authorization", values...)
		}
		if value := info.RequestHeader().Get("Accept-Language"); value != "" {
			md.Set("accept-language", value)
		}
	}
	// Request IDs come from HTTP middleware, never from identity headers.
	md.Set("x-request-id", ctxkeys.Get(ctx, ctxkeys.RequestIDKey))
	md.Set("x-correlation-id", ctxkeys.Get(ctx, ctxkeys.CorrelationIDKey))
	res, err := call(metadata.NewOutgoingContext(ctx, md), req)
	if err != nil {
		return nil, connectError(err)
	}
	return res, nil
}

func connectError(err error) error {
	st := status.Convert(err)
	message := st.Message()
	switch st.Code() {
	case codes.Internal, codes.Unknown, codes.DataLoss:
		message = "internal server error"
	}
	converted := connect.NewError(connect.Code(st.Code()), message)
	if st.Code() != codes.Internal && st.Code() != codes.Unknown && st.Code() != codes.DataLoss {
		for _, detail := range st.Proto().Details {
			if convertedDetail, e := connectproto.NewErrorDetail(detail); e == nil {
				converted = converted.WithDetail(convertedDetail)
			}
		}
	}
	return converted
}
