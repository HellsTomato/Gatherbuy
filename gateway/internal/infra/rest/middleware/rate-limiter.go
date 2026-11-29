package middleware

import (
	"connectrpc.com/connect/v2"
	"connectrpc.com/connect/v2/connecthttp"
	"context"
	"net"
	"net/http"
	"strings"
	"sync"
	"time"

	"golang.org/x/time/rate"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/config"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/lifecycle"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/rest/response"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/mistake"
)

// RateLimiterMiddleware — in-memory token bucket на IP клиента.
// TODO: при нескольких репликах gateway вынести в Redis.
type RateLimiterMiddleware struct {
	clients *clients
}

func NewRateLimiterMiddleware(cfg *config.Config) *RateLimiterMiddleware {
	return &RateLimiterMiddleware{
		clients: &clients{
			clients: make(map[string]*clientLimiter),
			limit:   rate.Limit(cfg.Application.RequestRateLimit),
			burst:   cfg.Application.BurstRateLimit,
			ttl:     cfg.Application.RateLimitTTL,
		},
	}
}

func (l *RateLimiterMiddleware) Middleware(next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		if !l.clients.getLimiter(ClientIP(r)).Allow() {
			w.Header().Set("Retry-After", "1")
			if strings.Contains(r.URL.Path, ".v1.") {
				_ = connecthttp.NewErrorWriter().Write(w, r, connect.NewError(connect.CodeResourceExhausted, "rate limit exceeded"))
			} else {
				response.Error(w, r, mistake.CodeTooManyRequests)
			}
			return
		}
		next.ServeHTTP(w, r)
	})
}

// ClientIP uses the peer address. Client-supplied forwarding headers cannot
// create new rate-limit buckets.
func ClientIP(r *http.Request) string {
	host, _, err := net.SplitHostPort(r.RemoteAddr)
	if err != nil {
		return r.RemoteAddr
	}
	return host
}

type clientLimiter struct {
	limiter  *rate.Limiter
	lastSeen time.Time
}

type clients struct {
	mu      sync.Mutex
	clients map[string]*clientLimiter
	limit   rate.Limit
	burst   int
	ttl     time.Duration
	cancel  context.CancelFunc
	done    chan struct{}
}

func (c *clients) getLimiter(ip string) *rate.Limiter {
	c.mu.Lock()
	defer c.mu.Unlock()

	now := time.Now()
	if client, ok := c.clients[ip]; ok {
		client.lastSeen = now
		return client.limiter
	}

	limiter := rate.NewLimiter(c.limit, c.burst)
	c.clients[ip] = &clientLimiter{limiter: limiter, lastSeen: now}
	return limiter
}

func (c *clients) cleanup() {
	c.mu.Lock()
	defer c.mu.Unlock()

	deadline := time.Now().Add(-c.ttl)
	for ip, client := range c.clients {
		if client.lastSeen.Before(deadline) {
			delete(c.clients, ip)
		}
	}
}

func (c *clients) Start(_ context.Context) error {
	ctx, cancel := context.WithCancel(context.Background())
	c.cancel = cancel
	c.done = make(chan struct{})

	go func() {
		defer close(c.done)
		ticker := time.NewTicker(time.Minute)
		defer ticker.Stop()
		for {
			select {
			case <-ticker.C:
				c.cleanup()
			case <-ctx.Done():
				return
			}
		}
	}()
	return nil
}

func (c *clients) Stop(ctx context.Context) error {
	if c.cancel == nil {
		return nil
	}
	c.cancel()
	select {
	case <-c.done:
		return nil
	case <-ctx.Done():
		return ctx.Err()
	}
}

func ManageRateLimiterLifecycle(lc lifecycle.Lifecycle, rl *RateLimiterMiddleware) {
	lc.Append(lifecycle.Hook{
		OnStart:  rl.clients.Start,
		OnStop:   rl.clients.Stop,
		HookName: "rate-limiter",
	})
}
