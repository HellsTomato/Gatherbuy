package middleware

import (
	"net/http"

	"github.com/google/uuid"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/ctxkeys"
)

// CreateRequestIDMiddleware гарантирует наличие X-Request-ID / X-Correlation-ID
// в контексте, в заголовках запроса (для upstream) и в ответе клиенту.
func CreateRequestIDMiddleware() Middleware {
	return func(next http.Handler) http.Handler {
		return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
			requestID := r.Header.Get(ctxkeys.HeaderRequestID)
			if requestID == "" {
				requestID = uuid.NewString()
				r.Header.Set(ctxkeys.HeaderRequestID, requestID)
			}
			correlationID := r.Header.Get(ctxkeys.HeaderCorrelationID)
			if correlationID == "" {
				correlationID = requestID
				r.Header.Set(ctxkeys.HeaderCorrelationID, correlationID)
			}

			ctx := ctxkeys.With(r.Context(), ctxkeys.RequestIDKey, requestID)
			ctx = ctxkeys.With(ctx, ctxkeys.CorrelationIDKey, correlationID)

			w.Header().Set(ctxkeys.HeaderRequestID, requestID)
			next.ServeHTTP(w, r.WithContext(ctx))
		})
	}
}
