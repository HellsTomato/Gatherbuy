package grpc

import (
	"context"
	"fmt"

	"google.golang.org/grpc"
	"google.golang.org/grpc/credentials"
	"google.golang.org/grpc/credentials/insecure"
	health "google.golang.org/grpc/health/grpc_health_v1"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/config"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/lifecycle"
)

type Client struct {
	*grpc.ClientConn

	name    string
	address string
}

func New(cfg *config.Upstream, opts ...grpc.DialOption) (*Client, error) {
	address := cfg.BuildAddress()

	creds := insecure.NewCredentials()
	if cfg.TLS != nil {
		creds = credentials.NewTLS(cfg.TLS)
	}
	opts = append([]grpc.DialOption{grpc.WithTransportCredentials(creds)}, opts...)

	// grpc.NewClient не открывает соединение сразу — оно поднимается лениво
	// при первом вызове, поэтому старт gateway не зависит от upstream.
	conn, err := grpc.NewClient(address, opts...)
	if err != nil {
		return nil, fmt.Errorf("create gRPC client %s: %w", cfg.Name, err)
	}

	return &Client{
		ClientConn: conn,
		name:       cfg.Name,
		address:    address,
	}, nil
}

func (c *Client) Name() string { return c.name }

// Ping checks the backend's standard internal gRPC health service.
func (c *Client) Ping(ctx context.Context) error {
	result, err := health.NewHealthClient(c.ClientConn).Check(ctx, &health.HealthCheckRequest{})
	if err != nil {
		return fmt.Errorf("backend gRPC health failed: %w", err)
	}
	if result.Status != health.HealthCheckResponse_SERVING {
		return fmt.Errorf("backend gRPC status: %s", result.Status)
	}
	return nil
}

func (c *Client) Close(ctx context.Context) error {
	errCh := make(chan error, 1)
	go func() { errCh <- c.ClientConn.Close() }()

	select {
	case <-ctx.Done():
		return fmt.Errorf("close cancelled: %w", ctx.Err())
	case err := <-errCh:
		return err
	}
}

func ManageLifecycle(lc lifecycle.Lifecycle, clients ...*Client) {
	for _, c := range clients {
		lc.Append(lifecycle.Hook{
			OnStop:   c.Close,
			HookName: "grpc-client." + c.name,
		})
	}
}
