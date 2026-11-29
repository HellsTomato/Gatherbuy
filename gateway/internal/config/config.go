package config

import (
	"fmt"
	"strings"
	"time"

	"github.com/spf13/viper"
	"go.uber.org/multierr"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/types/environment"
)

var defaultConfig = &Config{
	Server: &Server{
		Host:              "0.0.0.0",
		Port:              8080,
		ReadTimeout:       10 * time.Second,
		ReadHeaderTimeout: 5 * time.Second,
		WriteTimeout:      30 * time.Second,
		IdleTimeout:       60 * time.Second,
		ShutdownTimeout:   10 * time.Second,
		Enabled:           true,
	},
	Application: &Application{
		LogLevel:         "info",
		ShutdownTimeout:  15 * time.Second,
		Environment:      environment.ApplicationEnvironmentDev,
		RequestRateLimit: 50,
		BurstRateLimit:   100,
		RateLimitTTL:     10 * time.Minute,
		APIPrefix:        "/gatherbuy/api",
	},
	CORS: &CORS{AllowedOrigins: []string{"http://localhost:3000"}},
	Gateway: &Gateway{
		ForwardRequestHeaders:  []string{"Accept-Language"},
		ForwardResponseHeaders: nil,
		ExposeDocs:             true,
	},
	UpstreamSet:      &UpstreamSet{},
	BackendHealthURL: "http://127.0.0.1:8081/actuator/health/readiness",
}

type Config struct {
	BackendHealthURL string
	Server           *Server
	Application      *Application
	CORS             *CORS
	Gateway          *Gateway
	UpstreamSet      *UpstreamSet
}

func New() (*Config, error) {
	v := viper.New()
	v.SetEnvKeyReplacer(strings.NewReplacer(".", "_"))
	v.AutomaticEnv()

	cfg := defaultConfig.copy()

	if err := cfg.loadConfig(v); err != nil {
		return nil, err
	}

	// В prod документацию отдаём только при явном GATEWAY_EXPOSE_DOCS=true.
	if cfg.Application.Environment.IsProd() && !v.IsSet("GATEWAY_EXPOSE_DOCS") {
		cfg.Gateway.ExposeDocs = false
	}

	if err := cfg.Validate(); err != nil {
		return nil, err
	}

	return cfg, nil
}

func (c *Config) Validate() error {
	if c.Application.Environment.IsProd() {
		for _, origin := range c.CORS.AllowedOrigins {
			if origin == "*" {
				return fmt.Errorf("wildcard CORS origin is not allowed in prod")
			}
		}
	}
	return multierr.Combine(
		c.Server.Validate(),
		c.Application.Validate(),
		c.CORS.Validate(),
		c.Gateway.Validate(),
		c.UpstreamSet.Validate(),
	)
}

func (c *Config) loadConfig(v *viper.Viper) error {
	setString(v, "BACKEND_HEALTH_URL", &c.BackendHealthURL)
	return multierr.Combine(
		c.Server.loadConfig(v),
		c.Application.loadConfig(v),
		c.CORS.loadConfig(v),
		c.Gateway.loadConfig(v),
		c.UpstreamSet.loadConfig(v),
	)
}

func (c *Config) copy() *Config {
	return &Config{
		BackendHealthURL: c.BackendHealthURL,
		Server:           c.Server.copy(),
		Application:      c.Application.copy(),
		CORS:             c.CORS.copy(),
		Gateway:          c.Gateway.copy(),
		UpstreamSet:      c.UpstreamSet.copy(),
	}
}
