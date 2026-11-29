// Package response — единый формат ответов gateway: для middleware,
// трансляции ошибок gRPC и собственных хендлеров.
package response

import (
	"encoding/json"
	"net/http"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/ctxkeys"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/mistake"
)

type ErrorResponse struct {
	Code      string `json:"code"`
	Message   string `json:"message"`
	RequestID string `json:"request_id,omitempty"`
}

func JSON(w http.ResponseWriter, status int, body any) error {
	w.Header().Set("Content-Type", "application/json; charset=utf-8")
	w.WriteHeader(status)
	if status == http.StatusNoContent || body == nil {
		return nil
	}
	return json.NewEncoder(w).Encode(body)
}

// Error — ошибка с текстом по умолчанию (имя кода).
func Error(w http.ResponseWriter, r *http.Request, code mistake.Code) {
	ErrorWithMessage(w, r, mistake.HTTPStatus(code), mistake.Name(code), mistake.Name(code))
}

func ErrorWithMessage(w http.ResponseWriter, r *http.Request, httpStatus int, code, message string) {
	_ = JSON(w, httpStatus, ErrorResponse{
		Code:      code,
		Message:   message,
		RequestID: ctxkeys.Get(r.Context(), ctxkeys.RequestIDKey),
	})
}
