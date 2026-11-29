// Package lifecycle — минимальный аналог deye: регистрирует хуки старта/остановки
// компонентов, запускает их по порядку и останавливает в обратном порядке
// при получении SIGINT/SIGTERM.
package lifecycle

import (
	"context"
	"errors"
	"fmt"
	"os/signal"
	"sync"
	"syscall"
	"time"

	"go.uber.org/zap"
)

type Hook struct {
	OnStart  func(ctx context.Context) error
	OnStop   func(ctx context.Context) error
	HookName string
}

type Lifecycle interface {
	Append(h Hook)
}

type App struct {
	mu              sync.Mutex
	hooks           []Hook
	shutdownTimeout time.Duration
	log             *zap.Logger
}

func New(shutdownTimeout time.Duration, log *zap.Logger) *App {
	return &App{
		shutdownTimeout: shutdownTimeout,
		log:             log.Named("lifecycle"),
	}
}

func (a *App) Lifecycle() Lifecycle { return a }

func (a *App) Append(h Hook) {
	a.mu.Lock()
	defer a.mu.Unlock()
	a.hooks = append(a.hooks, h)
}

// Run запускает все хуки и блокируется до сигнала остановки.
func (a *App) Run() error {
	ctx, stop := signal.NotifyContext(context.Background(), syscall.SIGINT, syscall.SIGTERM)
	defer stop()

	started, err := a.start(ctx)
	if err != nil {
		a.log.Error("failed to start application, rolling back", zap.Error(err))
		return errors.Join(err, a.stop(started))
	}

	a.log.Info("application started")
	<-ctx.Done()
	a.log.Info("shutdown signal received")

	return a.stop(started)
}

func (a *App) start(ctx context.Context) ([]Hook, error) {
	a.mu.Lock()
	hooks := append([]Hook(nil), a.hooks...)
	a.mu.Unlock()

	started := make([]Hook, 0, len(hooks))
	for _, h := range hooks {
		if h.OnStart != nil {
			a.log.Debug("starting hook", zap.String("hook", h.HookName))
			if err := h.OnStart(ctx); err != nil {
				return started, fmt.Errorf("start hook %q: %w", h.HookName, err)
			}
		}
		started = append(started, h)
	}
	return started, nil
}

func (a *App) stop(started []Hook) error {
	ctx, cancel := context.WithTimeout(context.Background(), a.shutdownTimeout)
	defer cancel()

	var errs []error
	for i := len(started) - 1; i >= 0; i-- {
		h := started[i]
		if h.OnStop == nil {
			continue
		}
		a.log.Debug("stopping hook", zap.String("hook", h.HookName))
		if err := h.OnStop(ctx); err != nil {
			errs = append(errs, fmt.Errorf("stop hook %q: %w", h.HookName, err))
		}
	}
	return errors.Join(errs...)
}
