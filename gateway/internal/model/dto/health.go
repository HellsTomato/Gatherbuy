package dto

type UpstreamStatus struct {
	Name    string `json:"name"`
	Healthy bool   `json:"healthy"`
	Error   string `json:"error,omitempty"`
}

type Readiness struct {
	Ready     bool             `json:"ready"`
	Upstreams []UpstreamStatus `json:"upstreams"`
}
