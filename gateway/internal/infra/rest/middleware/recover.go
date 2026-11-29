package middleware

import (
	"errors"
	"net/http"
	"runtime/debug"

	"go.uber.org/zap"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/rest/response"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/mistake"
)

func CreateRecoverMiddleware(log *zap.Logger) Middleware {
	log = log.Named("middleware.recover")
	return func(next http.Handler) http.Handler {
		return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
			defer func() {
				rec := recover()
				if rec == nil {
					return
				}
				// ErrAbortHandler — штатный способ прервать ответ (используется ReverseProxy).
				if err, ok := rec.(error); ok && errors.Is(err, http.ErrAbortHandler) {
					panic(rec)
				}
				log.Error("panic recovered",
					zap.Any("panic", rec),
					zap.ByteString("stack", debug.Stack()),
				)
				response.Error(w, r, mistake.CodeInternal)
			}()
			next.ServeHTTP(w, r)
		})
	}
}
