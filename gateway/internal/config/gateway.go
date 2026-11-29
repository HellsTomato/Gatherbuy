package config

import (
	"slices"

	"github.com/spf13/viper"
)

// Gateway — поведение трансляции REST → gRPC.
type Gateway struct {
	// ForwardRequestHeaders — HTTP-заголовки клиента, которые уходят в gRPC metadata.
	// Всё остальное отбрасывается. Identity-заголовки выставляет только gateway.
	ForwardRequestHeaders []string
	// ForwardResponseHeaders — ключи gRPC header metadata, которые отдаются клиенту
	// как HTTP-заголовки. Set-Cookie обрабатывается отдельно и всегда.
	ForwardResponseHeaders []string
	// ExposeDocs — отдавать OpenAPI по /docs (по умолчанию только не в prod).
	ExposeDocs bool
}

func (c *Gateway) Validate() error { return nil }

func (c *Gateway) loadConfig(v *viper.Viper) error {
	const p = "GATEWAY"
	setStringSlice(v, envKey(p, "FORWARD_REQUEST_HEADERS"), &c.ForwardRequestHeaders)
	setStringSlice(v, envKey(p, "FORWARD_RESPONSE_HEADERS"), &c.ForwardResponseHeaders)
	setBool(v, envKey(p, "EXPOSE_DOCS"), &c.ExposeDocs)
	return nil
}

func (c *Gateway) copy() *Gateway {
	cp := *c
	cp.ForwardRequestHeaders = slices.Clone(c.ForwardRequestHeaders)
	cp.ForwardResponseHeaders = slices.Clone(c.ForwardResponseHeaders)
	return &cp
}
