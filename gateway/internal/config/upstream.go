package config

import (
	"errors"
	"fmt"
	"strings"
	"time"

	"github.com/spf13/viper"
	"go.uber.org/multierr"
)

// UpstreamSet — gRPC-сервисы, в которые gateway транслирует REST-запросы.
//
// По умолчанию используется backend; параметры —
// через переменные <NAME>_UPSTREAM_*, например:
//
//	BACKEND_GRPC_HOST=localhost
//	BACKEND_GRPC_PORT=9090
//	BACKEND_UPSTREAM_TIMEOUT=10s
//
// Какие сгенерированные хендлеры вешаются на upstream, задаётся в
// internal/adapter/gateway/registry.go по имени upstream.
type UpstreamSet struct {
	Upstreams []*Upstream
}

func (c *UpstreamSet) Validate() error {
	if len(c.Upstreams) == 0 {
		return wrapValidationError("upstream_set", errors.New("at least one upstream must be configured"))
	}

	var err error
	seen := make(map[string]struct{}, len(c.Upstreams))
	for _, u := range c.Upstreams {
		err = multierr.Append(err, u.Validate())
		if _, ok := seen[u.Name]; ok {
			err = multierr.Append(err, wrapValidationError("upstream_set", fmt.Errorf("duplicate upstream %q", u.Name)))
		}
		seen[u.Name] = struct{}{}
	}
	return err
}

func (c *UpstreamSet) loadConfig(v *viper.Viper) error {
	var names []string
	setStringSlice(v, "UPSTREAMS", &names)
	if len(names) == 0 {
		names = []string{"backend"}
	}

	var err error
	for _, name := range names {
		u := newDefaultUpstream(name)
		err = multierr.Append(err, u.loadConfig(v))
		c.Upstreams = append(c.Upstreams, u)
	}
	return err
}

func (c *UpstreamSet) copy() *UpstreamSet {
	cp := &UpstreamSet{Upstreams: make([]*Upstream, 0, len(c.Upstreams))}
	for _, u := range c.Upstreams {
		cp.Upstreams = append(cp.Upstreams, u.copy())
	}
	return cp
}

type Upstream struct {
	*Client

	// Name — ключ в реестре хендлеров и имя в логах/readyz.
	Name string
}

func newDefaultUpstream(name string) *Upstream {
	return &Upstream{
		Client: &Client{
			Host:    "127.0.0.1",
			Port:    9090,
			Timeout: 15 * time.Second,
		},
		Name: strings.ToLower(strings.TrimSpace(name)),
	}
}

func (c *Upstream) Validate() error {
	name := "upstream." + c.Name
	switch {
	case c.Name == "":
		return wrapValidationError(name, errors.New("name cannot be empty"))
	case c.Client == nil:
		return wrapValidationError(name, errors.New("client cannot be empty"))
	default:
		return wrapValidationError(name, c.Client.Validate())
	}
}

func (c *Upstream) loadConfig(v *viper.Viper) error {
	if c.Name == "backend" {
		setString(v, "BACKEND_GRPC_HOST", &c.Host)
		setInt(v, "BACKEND_GRPC_PORT", &c.Port)
	}
	return c.Client.loadConfig(v, strings.ToUpper(c.Name)+"_UPSTREAM")
}

func (c *Upstream) copy() *Upstream {
	cp := *c
	cp.Client = c.Client.copy()
	return &cp
}
