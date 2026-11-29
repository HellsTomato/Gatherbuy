package service

import (
	"context"
	"sync"
	"time"

	"go.uber.org/zap"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/model/dto"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/service/abstractions"
)

var _ abstractions.HealthService = (*Health)(nil)

type Health struct {
	log       *zap.Logger
	upstreams []abstractions.Upstream
	timeout   time.Duration
}

func NewHealth(log *zap.Logger, timeout time.Duration, upstreams ...abstractions.Upstream) *Health {
	return &Health{
		log:       log.Named("service.health"),
		upstreams: upstreams,
		timeout:   timeout,
	}
}

// Readiness параллельно пингует все upstream. Gateway готов, только если доступны все.
// TODO: разделить upstream на критичные/некритичные.
func (s *Health) Readiness(ctx context.Context) dto.Readiness {
	ctx, cancel := context.WithTimeout(ctx, s.timeout)
	defer cancel()

	statuses := make([]dto.UpstreamStatus, len(s.upstreams))
	var wg sync.WaitGroup
	for i, u := range s.upstreams {
		wg.Go(func() {
			st := dto.UpstreamStatus{Name: u.Name(), Healthy: true}
			if err := u.Ping(ctx); err != nil {
				st.Healthy = false
				st.Error = err.Error()
				s.log.Warn("upstream is not ready", zap.String("upstream", u.Name()), zap.Error(err))
			}
			statuses[i] = st
		})
	}
	wg.Wait()

	ready := true
	for _, st := range statuses {
		ready = ready && st.Healthy
	}
	return dto.Readiness{Ready: ready, Upstreams: statuses}
}
