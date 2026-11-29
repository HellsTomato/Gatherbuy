package openapi

import (
	_ "embed"
	"encoding/json"
	"net/http"
)

//go:embed gateway.swagger.json
var specification []byte

func Handler(prefix string) (http.HandlerFunc, error) {
	var doc map[string]any
	if err := json.Unmarshal(specification, &doc); err != nil {
		return nil, err
	}
	doc["basePath"] = prefix
	doc["info"] = map[string]any{"title": "GatherBuy API", "version": "v1"}
	doc["securityDefinitions"] = map[string]any{
		"BearerAuth": map[string]any{"type": "apiKey", "name": "Authorization", "in": "header", "description": "Bearer <JWT from POST /v1/auth/login>"},
	}
	doc["security"] = []any{map[string]any{"BearerAuth": []string{}}}
	paths, _ := doc["paths"].(map[string]any)
	for _, path := range []string{"/v1/auth/register", "/v1/auth/login"} {
		if methods, ok := paths[path].(map[string]any); ok {
			if post, ok := methods["post"].(map[string]any); ok {
				post["security"] = []any{}
			}
		}
	}
	body, err := json.Marshal(doc)
	if err != nil {
		return nil, err
	}
	return func(w http.ResponseWriter, _ *http.Request) {
		w.Header().Set("Content-Type", "application/json; charset=utf-8")
		_, _ = w.Write(body)
	}, nil
}
