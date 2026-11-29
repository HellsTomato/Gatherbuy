package abstractions

import (
	"context"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/model/dto"
)

type HealthService interface {
	Readiness(ctx context.Context) dto.Readiness
}

// Upstream — проксируемый сервис, как его видят хендлеры и сервисы gateway.
type Upstream interface {
	Name() string
	Ping(ctx context.Context) error
}
