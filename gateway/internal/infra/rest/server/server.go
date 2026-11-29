package server

import (
	"context"
	"errors"
	"net"
	"net/http"

	"go.uber.org/zap"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/config"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/lifecycle"
)

type Server interface {
	ShouldBeRunning() bool
	Start(ctx context.Context) error
	Stop(ctx context.Context) error
}

type server struct {
	server *http.Server
	log    *zap.Logger
	config *config.Server
}

func New(cfg *config.Server, handler http.Handler, log *zap.Logger) Server {
	return &server{
		server: &http.Server{
			Addr:              cfg.BindAddress(),
			Handler:           handler,
			ReadTimeout:       cfg.ReadTimeout,
			ReadHeaderTimeout: cfg.ReadHeaderTimeout,
			WriteTimeout:      cfg.WriteTimeout,
			IdleTimeout:       cfg.IdleTimeout,
		},
		log:    log.Named("server"),
		config: cfg,
	}
}

func (s *server) Start(_ context.Context) error {
	if !s.ShouldBeRunning() {
		s.log.Info("server should not be running: skip starting")
		return nil
	}

	// Слушаем синхронно, чтобы ошибка занятого порта всплыла на старте приложения.
	ln, err := net.Listen("tcp", s.server.Addr)
	if err != nil {
		return err
	}

	go func() {
		s.log.Info("rest server starting...", zap.String("address", s.server.Addr))
		if err := s.server.Serve(ln); err != nil && !errors.Is(err, http.ErrServerClosed) {
			s.log.Error("rest server failed", zap.Error(err))
		}
	}()
	return nil
}

func (s *server) Stop(ctx context.Context) error {
	if !s.ShouldBeRunning() {
		return nil
	}

	s.log.Info("shutting down rest server...", zap.String("address", s.server.Addr))
	if err := s.server.Shutdown(ctx); err != nil {
		s.log.Error("rest server shutdown failed", zap.Error(err))
		return err
	}
	s.log.Info("rest server shutdown successfully")
	return nil
}

func (s *server) ShouldBeRunning() bool {
	return s.config.Enabled
}

func ManageLifecycle(lc lifecycle.Lifecycle, s Server) {
	lc.Append(lifecycle.Hook{
		OnStart:  s.Start,
		OnStop:   s.Stop,
		HookName: "server",
	})
}
