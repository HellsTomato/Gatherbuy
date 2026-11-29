package main

import (
	"connectrpc.com/connect/v2"
	"connectrpc.com/connect/v2/connecthttp"
	"context"
	"fmt"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/health"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/rest/response"
	"net/http"
	"os"
	"time"

	"go.uber.org/zap"
	"google.golang.org/grpc"

	gatewayHandler "github.com/HellsTomato/Gatherbuy/gateway/internal/adapter/gateway"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/config"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/gen/openapi"
	grpcclient "github.com/HellsTomato/Gatherbuy/gateway/internal/infra/client/grpc"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/grpcgw"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/lifecycle"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/logger"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/rest/middleware"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/rest/server"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/service"
)

const readinessTimeout = 2 * time.Second

func main() {
	time.Local = time.UTC
	if len(os.Args) == 2 && os.Args[1] == "healthcheck" {
		if err := healthcheck(); err != nil {
			fmt.Fprintln(os.Stderr, err)
			os.Exit(1)
		}
		return
	}
	cfg, err := config.New()
	if err != nil {
		panic(fmt.Errorf("failed to initialize config: %w", err))
	}
	log, err := logger.New(cfg)
	if err != nil {
		panic(fmt.Errorf("failed to initialize logger: %w", err))
	}
	defer func() { _ = log.Sync() }()
	app := lifecycle.New(cfg.Application.ShutdownTimeout, log)
	if err = buildApp(cfg, app, log); err != nil {
		log.Fatal("failed to build application", zap.Error(err))
	}
	if err = app.Run(); err != nil {
		log.Fatal("failed to run application", zap.Error(err))
	}
}

// Used by container health checks; distroless has no shell, curl or wget.
func healthcheck() error {
	cfg, err := config.New()
	if err != nil {
		return err
	}
	client := &http.Client{Timeout: 3 * time.Second}
	resp, err := client.Get(fmt.Sprintf("http://127.0.0.1:%d/readyz", cfg.Server.Port))
	if err != nil {
		return err
	}
	defer resp.Body.Close()
	if resp.StatusCode != http.StatusOK {
		return fmt.Errorf("gateway is not ready: %s", resp.Status)
	}
	return nil
}

func buildApp(cfg *config.Config, app *lifecycle.App, log *zap.Logger) error {
	handler, err := buildHandler(cfg, app.Lifecycle(), log)
	if err != nil {
		return err
	}
	server.ManageLifecycle(app.Lifecycle(), server.New(cfg.Server, handler, log))
	return nil
}

func buildHandler(cfg *config.Config, lc lifecycle.Lifecycle, log *zap.Logger, dialOptions ...grpc.DialOption) (http.Handler, error) {
	if len(cfg.UpstreamSet.Upstreams) != 1 || cfg.UpstreamSet.Upstreams[0].Name != "backend" {
		return nil, fmt.Errorf("UPSTREAMS must contain exactly backend")
	}
	u := cfg.UpstreamSet.Upstreams[0]
	interceptor := grpcgw.NewInterceptor(log, u.Timeout)
	dialOptions = append(dialOptions, grpc.WithChainUnaryInterceptor(interceptor.Unary()))
	client, err := grpcclient.New(u, dialOptions...)
	if err != nil {
		return nil, err
	}
	restMux := grpcgw.NewServeMux(cfg.Gateway, log)
	if err := gatewayHandler.Register(context.Background(), restMux, client.ClientConn); err != nil {
		_ = client.Close(context.Background())
		return nil, err
	}
	apiMux := http.NewServeMux()
	rpcServer := connect.NewServer()
	gatewayHandler.RegisterConnect(rpcServer, client.ClientConn)
	connecthttp.Mount(apiMux, rpcServer, connecthttp.WithReadMaxBytes(1<<20), connecthttp.WithSendMaxBytes(10<<20))
	apiMux.Handle("/", restMux)
	mux := http.NewServeMux()
	healthService := service.NewHealth(log, readinessTimeout, client, health.NewBackend(cfg.BackendHealthURL))
	mux.HandleFunc("GET /healthz", func(w http.ResponseWriter, r *http.Request) {
		_ = response.JSON(w, 200, map[string]string{"status": "ok"})
	})
	mux.HandleFunc("GET /readyz", func(w http.ResponseWriter, r *http.Request) {
		result := healthService.Readiness(r.Context())
		code := 200
		if !result.Ready {
			code = 503
		}
		_ = response.JSON(w, code, result)
	})
	if cfg.Gateway.ExposeDocs {
		docs, e := openapi.Handler(cfg.Application.APIPrefix)
		if e != nil {
			_ = client.Close(context.Background())
			return nil, e
		}
		mux.HandleFunc("GET /docs", docs)
		mux.HandleFunc("GET /docs/openapi.json", docs)
	}
	grpcclient.ManageLifecycle(lc, client)
	limiter := middleware.NewRateLimiterMiddleware(cfg)
	middleware.ManageRateLimiterLifecycle(lc, limiter)
	prefix := cfg.Application.APIPrefix
	mux.Handle(prefix+"/", http.StripPrefix(prefix, limiter.Middleware(apiMux)))
	var handler http.Handler = mux
	for _, mw := range []middleware.Middleware{middleware.CreateCORSMiddleware(cfg), middleware.CreateRecoverMiddleware(log), middleware.CreateLoggingMiddleware(log), middleware.CreateRequestIDMiddleware()} {
		handler = mw(handler)
	}
	return handler, nil
}
