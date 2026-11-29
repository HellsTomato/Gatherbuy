package health

import (
	"context"
	"encoding/json"
	"fmt"
	"net/http"
	"time"
)

type Backend struct {
	url    string
	client *http.Client
}

func NewBackend(url string) *Backend { return &Backend{url, &http.Client{Timeout: 2 * time.Second}} }
func (b *Backend) Name() string      { return "backend-database" }
func (b *Backend) Ping(ctx context.Context) error {
	req, err := http.NewRequestWithContext(ctx, http.MethodGet, b.url, nil)
	if err != nil {
		return fmt.Errorf("invalid backend health URL")
	}
	resp, err := b.client.Do(req)
	if err != nil {
		return fmt.Errorf("backend readiness unavailable")
	}
	defer resp.Body.Close()
	var result struct {
		Status string `json:"status"`
	}
	if err := json.NewDecoder(http.MaxBytesReader(nil, resp.Body, 65536)).Decode(&result); err != nil {
		return fmt.Errorf("invalid backend readiness response")
	}
	if resp.StatusCode != http.StatusOK || result.Status != "UP" {
		return fmt.Errorf("backend or database not ready")
	}
	return nil
}
