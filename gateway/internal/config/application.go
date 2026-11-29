package config

import (
	"errors"
	"strings"
	"time"

	"github.com/spf13/viper"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/types/environment"
)

type Application struct {
	LogLevel         string
	ShutdownTimeout  time.Duration
	Environment      environment.ApplicationEnvironment
	RequestRateLimit float64
	BurstRateLimit   int
	RateLimitTTL     time.Duration
	// APIPrefix — общий префикс для всех маршрутов gateway, например /gatherbuy/api.
	APIPrefix string
}

func (c *Application) Validate() error {
	environmentErr := c.Environment.Validate()

	switch {
	case c.LogLevel == "":
		return wrapValidationError("application", errors.New("log_level cannot be empty"))
	case c.ShutdownTimeout <= 0:
		return wrapValidationError("application", errors.New("shutdown_timeout cannot be zero"))
	case environmentErr != nil:
		return wrapValidationError("application", environmentErr)
	case c.RequestRateLimit <= 0:
		return wrapValidationError("application", errors.New("request_rate_limit cannot be zero"))
	case c.BurstRateLimit <= 0:
		return wrapValidationError("application", errors.New("burst_rate_limit cannot be zero"))
	case c.RateLimitTTL <= 0:
		return wrapValidationError("application", errors.New("rate_limit_ttl cannot be zero"))
	case !strings.HasPrefix(c.APIPrefix, "/"):
		return wrapValidationError("application", errors.New("api_prefix must start with '/'"))
	default:
		return nil
	}
}

func (c *Application) loadConfig(v *viper.Viper) error {
	const p = "APPLICATION"
	setString(v, envKey(p, "LOG_LEVEL"), &c.LogLevel)
	setDuration(v, envKey(p, "SHUTDOWN_TIMEOUT"), &c.ShutdownTimeout)
	if key := envKey(p, "ENVIRONMENT"); v.IsSet(key) {
		c.Environment = environment.ParseEnvironment(v.GetString(key))
	}
	setFloat64(v, envKey(p, "REQUEST_RATE_LIMIT"), &c.RequestRateLimit)
	setInt(v, envKey(p, "BURST_RATE_LIMIT"), &c.BurstRateLimit)
	setDuration(v, envKey(p, "RATE_LIMIT_TTL"), &c.RateLimitTTL)
	setString(v, envKey(p, "API_PREFIX"), &c.APIPrefix)
	c.APIPrefix = strings.TrimRight(c.APIPrefix, "/")
	return nil
}

func (c *Application) copy() *Application {
	cp := *c
	return &cp
}
