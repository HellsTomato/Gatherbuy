package main

import (
	"context"
	"encoding/json"
	"errors"
	"net"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"
	"time"

	"connectrpc.com/connect/v2"
	"connectrpc.com/connect/v2/connecthttp"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/config"
	authv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/auth/v1"
	notificationsv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/notifications/v1"
	purchasesv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/purchases/v1"
	usersv1 "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/users/v1"
	usersconnect "github.com/HellsTomato/Gatherbuy/gateway/internal/gen/proto/users/v1/usersv1connect"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/lifecycle"
	"go.uber.org/zap"
	"google.golang.org/genproto/googleapis/rpc/errdetails"
	"google.golang.org/grpc"
	"google.golang.org/grpc/codes"
	"google.golang.org/grpc/health"
	healthv1 "google.golang.org/grpc/health/grpc_health_v1"
	"google.golang.org/grpc/metadata"
	"google.golang.org/grpc/status"
	"google.golang.org/grpc/test/bufconn"
	"google.golang.org/protobuf/proto"
	"google.golang.org/protobuf/reflect/protoreflect"
	"google.golang.org/protobuf/reflect/protoregistry"
	"google.golang.org/protobuf/types/dynamicpb"
)

type stub struct {
	authv1.UnimplementedAuthServiceServer
	usersv1.UnimplementedUserServiceServer
	purchasesv1.UnimplementedPurchaseServiceServer
	notificationsv1.UnimplementedNotificationServiceServer
}
type lifecycleStub struct{ hooks []lifecycle.Hook }

func (l *lifecycleStub) Append(h lifecycle.Hook) { l.hooks = append(l.hooks, h) }

type call struct {
	method string
	md     metadata.MD
	req    proto.Message
}

func fixture(t *testing.T) (http.Handler, *config.Config, chan call, *health.Server) {
	t.Helper()
	readiness := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("Content-Type", "application/json")
		_, _ = w.Write([]byte(`{"status":"UP"}`))
	}))
	t.Cleanup(readiness.Close)
	cfg, err := config.New()
	if err != nil {
		t.Fatal(err)
	}
	cfg.BackendHealthURL = readiness.URL
	cfg.Gateway.ExposeDocs = true
	cfg.UpstreamSet.Upstreams[0].Timeout = 100 * time.Millisecond
	cfg.Application.BurstRateLimit = 1000
	cfg.Application.RequestRateLimit = 1000
	calls := make(chan call, 100)
	listener := bufconn.Listen(1 << 20)
	srv := grpc.NewServer(grpc.UnaryInterceptor(func(ctx context.Context, req any, info *grpc.UnaryServerInfo, _ grpc.UnaryHandler) (any, error) {
		if info.FullMethod == "/grpc.health.v1.Health/Check" {
			return &healthv1.HealthCheckResponse{Status: healthv1.HealthCheckResponse_SERVING}, nil
		}
		md, _ := metadata.FromIncomingContext(ctx)
		calls <- call{info.FullMethod, md.Copy(), proto.Clone(req.(proto.Message))}
		if !strings.HasPrefix(info.FullMethod, "/gatherbuy.auth.v1.") && (len(md.Get("authorization")) != 1 || md.Get("authorization")[0] != "Bearer backend-issued-token") {
			return nil, status.Error(codes.Unauthenticated, "backend rejected token")
		}
		if p, ok := req.(*purchasesv1.GetPurchaseRequest); ok {
			switch p.PurchaseId {
			case "missing":
				s, _ := status.New(codes.NotFound, "not found").WithDetails(&errdetails.ResourceInfo{ResourceName: "purchase"})
				return nil, s.Err()
			case "forbidden":
				return nil, status.Error(codes.PermissionDenied, "denied")
			case "internal":
				return nil, status.Error(codes.Internal, "JWT=secret")
			case "slow":
				<-ctx.Done()
				return nil, status.FromContextError(ctx.Err()).Err()
			}
		}
		service, method, _ := strings.Cut(strings.TrimPrefix(info.FullMethod, "/"), "/")
		d, _ := protoregistry.GlobalFiles.FindDescriptorByName(protoreflect.FullName(service))
		return dynamicpb.NewMessage(d.(protoreflect.ServiceDescriptor).Methods().ByName(protoreflect.Name(method)).Output()), nil
	}))
	backend := &stub{}
	authv1.RegisterAuthServiceServer(srv, backend)
	usersv1.RegisterUserServiceServer(srv, backend)
	purchasesv1.RegisterPurchaseServiceServer(srv, backend)
	notificationsv1.RegisterNotificationServiceServer(srv, backend)
	hs := health.NewServer()
	healthv1.RegisterHealthServer(srv, hs)
	go func() { _ = srv.Serve(listener) }()
	lc := &lifecycleStub{}
	handler, err := buildHandler(cfg, lc, zap.NewNop(), grpc.WithContextDialer(func(ctx context.Context, _ string) (net.Conn, error) { return listener.DialContext(ctx) }))
	if err != nil {
		t.Fatal(err)
	}
	for _, h := range lc.hooks {
		if h.OnStart != nil {
			if err := h.OnStart(context.Background()); err != nil {
				t.Fatal(err)
			}
		}
	}
	t.Cleanup(func() {
		for i := len(lc.hooks) - 1; i >= 0; i-- {
			if lc.hooks[i].OnStop != nil {
				_ = lc.hooks[i].OnStop(context.Background())
			}
		}
		srv.Stop()
		_ = listener.Close()
	})
	return handler, cfg, calls, hs
}
func send(handler http.Handler, path, body, auth string) *httptest.ResponseRecorder {
	req := httptest.NewRequest("POST", path, strings.NewReader(body))
	req.Header.Set("Content-Type", "application/json")
	req.Header.Set("Connect-Protocol-Version", "1")
	if auth != "" {
		req.Header.Set("Authorization", auth)
	}
	req.Header.Set("X-User-ID", "forged")
	req.Header.Set("X-User-Role", "admin")
	req.Header.Set("Grpc-Metadata-Authorization", "forged")
	req.Header.Set("X-Request-ID", "test-id")
	result := httptest.NewRecorder()
	handler.ServeHTTP(result, req)
	return result
}
func TestAllConnectProceduresForwardToGRPC(t *testing.T) {
	h, cfg, calls, _ := fixture(t)
	count := 0
	protoregistry.GlobalFiles.RangeFiles(func(file protoreflect.FileDescriptor) bool {
		if !strings.HasPrefix(string(file.Package()), "gatherbuy.") {
			return true
		}
		for i := 0; i < file.Services().Len(); i++ {
			service := file.Services().Get(i)
			for j := 0; j < service.Methods().Len(); j++ {
				method := service.Methods().Get(j)
				procedure := "/" + string(service.FullName()) + "/" + string(method.Name())
				t.Run(procedure, func(t *testing.T) {
					w := send(h, cfg.Application.APIPrefix+procedure, `{}`, "Bearer backend-issued-token")
					if w.Code != 200 {
						t.Fatalf("HTTP %d: %s", w.Code, w.Body.String())
					}
					received := <-calls
					if received.method != procedure {
						t.Fatal(received.method)
					}
					if got := received.md.Get("authorization"); len(got) != 1 || got[0] != "Bearer backend-issued-token" {
						t.Fatalf("metadata: %v", got)
					}
					if len(received.md.Get("x-user-id")) != 0 || len(received.md.Get("x-user-role")) != 0 {
						t.Fatal("untrusted identity forwarded")
					}
					if received.md.Get("x-request-id")[0] != "test-id" {
						t.Fatal("request ID lost")
					}
				})
				count++
			}
		}
		return true
	})
	if count != 18 {
		t.Fatalf("tested %d procedures", count)
	}
}
func TestAuthorizationIsDecidedByBackend(t *testing.T) {
	h, cfg, calls, _ := fixture(t)
	for _, auth := range []string{"Basic abc", "Bearer a b", "Bearer @bad"} {
		w := send(h, cfg.Application.APIPrefix+usersv1.UserService_GetCurrentUser_FullMethodName, `{}`, auth)
		if w.Code != 401 || len(calls) != 0 {
			t.Fatalf("invalid header accepted: %q %d", auth, w.Code)
		}
	}
	// The gateway forwards opaque Bearer values: only the backend decides validity.
	w := send(h, cfg.Application.APIPrefix+usersv1.UserService_GetCurrentUser_FullMethodName, `{}`, "Bearer wrong-signature")
	if w.Code != 401 || len(calls) != 1 {
		t.Fatalf("backend did not receive token: %d %s", w.Code, w.Body.String())
	}
}
func TestConnectErrors(t *testing.T) {
	h, cfg, _, _ := fixture(t)
	for _, tc := range []struct {
		id   string
		code int
		name string
	}{{"missing", 404, "not_found"}, {"forbidden", 403, "permission_denied"}, {"internal", 500, "internal"}, {"slow", 504, "deadline_exceeded"}} {
		w := send(h, cfg.Application.APIPrefix+purchasesv1.PurchaseService_GetPurchase_FullMethodName, `{"purchaseId":"`+tc.id+`"}`, "Bearer backend-issued-token")
		var body struct {
			Code    string `json:"code"`
			Details []any  `json:"details"`
		}
		_ = json.Unmarshal(w.Body.Bytes(), &body)
		if w.Code != tc.code || body.Code != tc.name {
			t.Fatalf("%s: %d %s", tc.id, w.Code, w.Body.String())
		}
		if strings.Contains(w.Body.String(), "secret") {
			t.Fatal("internal message leaked")
		}
		if tc.id == "missing" && len(body.Details) != 1 {
			t.Fatal("error details lost")
		}
	}
}

type localTransport struct{ handler http.Handler }

func (l localTransport) RoundTrip(r *http.Request) (*http.Response, error) {
	w := httptest.NewRecorder()
	l.handler.ServeHTTP(w, r)
	return w.Result(), nil
}
func TestOfficialConnectClientBinaryProtocol(t *testing.T) {
	h, cfg, _, _ := fixture(t)
	client := usersconnect.NewUserServiceClient(connect.NewClient(connecthttp.NewTransport(&http.Client{Transport: localTransport{h}}, "http://gateway"+cfg.Application.APIPrefix)))
	ctx, info := connect.NewClientContext(context.Background())
	info.RequestHeader().Set("Authorization", "Bearer backend-issued-token")
	if _, err := client.GetCurrentUser(ctx, &usersv1.GetCurrentUserRequest{}); err != nil {
		t.Fatal(err)
	}
}
func TestCORSHealthAndDocs(t *testing.T) {
	h, cfg, _, _ := fixture(t)
	req := httptest.NewRequest("OPTIONS", cfg.Application.APIPrefix+usersv1.UserService_GetCurrentUser_FullMethodName, nil)
	req.Header.Set("Origin", "http://localhost:3000")
	req.Header.Set("Access-Control-Request-Method", "POST")
	req.Header.Set("Access-Control-Request-Headers", "Authorization,Connect-Protocol-Version,Connect-Timeout-Ms")
	w := httptest.NewRecorder()
	h.ServeHTTP(w, req)
	if w.Code != 204 || !strings.Contains(w.Header().Get("Access-Control-Allow-Headers"), "Connect-Protocol-Version") {
		t.Fatalf("preflight: %d %v", w.Code, w.Header())
	}
	req.Header.Set("Origin", "https://evil.example")
	w = httptest.NewRecorder()
	h.ServeHTTP(w, req)
	if w.Code != 403 {
		t.Fatal("untrusted CORS allowed")
	}
	for _, path := range []string{"/healthz", "/readyz", "/docs/openapi.json"} {
		w = httptest.NewRecorder()
		h.ServeHTTP(w, httptest.NewRequest("GET", path, nil))
		if w.Code != 200 {
			t.Fatalf("%s: %d %s", path, w.Code, w.Body.String())
		}
	}
}
func TestUnavailableBackendReadiness(t *testing.T) {
	cfg, _ := config.New()
	cfg.BackendHealthURL = "http://127.0.0.1:1/unavailable"
	lc := &lifecycleStub{}
	h, err := buildHandler(cfg, lc, zap.NewNop(), grpc.WithContextDialer(func(context.Context, string) (net.Conn, error) { return nil, errors.New("down") }))
	if err != nil {
		t.Fatal(err)
	}
	defer func() {
		for _, hook := range lc.hooks {
			if hook.OnStop != nil {
				_ = hook.OnStop(context.Background())
			}
		}
	}()
	for _, tc := range []struct {
		path string
		code int
	}{{"/healthz", 200}, {"/readyz", 503}} {
		w := httptest.NewRecorder()
		h.ServeHTTP(w, httptest.NewRequest("GET", tc.path, nil))
		if w.Code != tc.code {
			t.Fatalf("%s: %d", tc.path, w.Code)
		}
	}
}

func TestRESTAuthorizationIsForwardedExactlyOnce(t *testing.T) {
	h, cfg, calls, _ := fixture(t)
	req := httptest.NewRequest(http.MethodGet, cfg.Application.APIPrefix+"/v1/purchases", nil)
	req.Header.Set("Authorization", "Bearer backend-issued-token")
	req.Header.Set("Grpc-Metadata-Authorization", "forged")
	response := httptest.NewRecorder()
	h.ServeHTTP(response, req)
	if response.Code != http.StatusOK {
		t.Fatalf("HTTP %d: %s", response.Code, response.Body.String())
	}
	received := <-calls
	if got := received.md.Get("authorization"); len(got) != 1 || got[0] != "Bearer backend-issued-token" {
		t.Fatalf("authorization: %v", got)
	}
}
