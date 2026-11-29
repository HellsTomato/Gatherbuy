package config

import "testing"

func TestComposeEnvironmentAliases(t *testing.T) {
	t.Setenv("BACKEND_GRPC_HOST", "backend")
	t.Setenv("BACKEND_GRPC_PORT", "9091")
	t.Setenv("GATEWAY_PORT", "8082")
	t.Setenv("CORS_ALLOWED_ORIGINS", "https://a.example, https://b.example")
	cfg, err := New()
	if err != nil {
		t.Fatal(err)
	}
	u := cfg.UpstreamSet.Upstreams[0]
	if u.Name != "backend" || u.BuildAddress() != "backend:9091" || cfg.Server.Port != 8082 {
		t.Fatalf("aliases not loaded: upstream=%+v server=%+v", u, cfg.Server)
	}
	if len(cfg.CORS.AllowedOrigins) != 2 || cfg.CORS.AllowedOrigins[1] != "https://b.example" {
		t.Fatalf("CORS origins: %v", cfg.CORS.AllowedOrigins)
	}
}

func TestRejectInvalidConfiguration(t *testing.T) {
	for _, tc := range []struct{ key, value string }{
		{"BACKEND_GRPC_PORT", "0"}, {"BACKEND_UPSTREAM_TIMEOUT", "-1s"},
		{"APPLICATION_REQUEST_RATE_LIMIT", "-1"}, {"APPLICATION_BURST_RATE_LIMIT", "-1"},
		{"APPLICATION_RATE_LIMIT_TTL", "-1m"}, {"SERVER_READ_HEADER_TIMEOUT", "-1s"},
	} {
		t.Run(tc.key+"="+tc.value, func(t *testing.T) {
			t.Setenv(tc.key, tc.value)
			if _, err := New(); err == nil {
				t.Fatal("invalid configuration was accepted")
			}
		})
	}
}
