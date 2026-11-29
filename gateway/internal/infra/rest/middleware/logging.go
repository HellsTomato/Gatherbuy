package middleware

import (
	"net/http"
	"time"

	"go.uber.org/zap"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/ctxkeys"
)

type loggingMiddleware struct {
	log *zap.Logger
}

func CreateLoggingMiddleware(log *zap.Logger) Middleware {
	return (&loggingMiddleware{log: log.Named("middleware.logging")}).Log
}

func (m *loggingMiddleware) Log(next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		recorder := &statusRecorder{ResponseWriter: w, status: http.StatusOK}
		start := time.Now()

		next.ServeHTTP(recorder, r)

		ctx := r.Context()
		fs := []zap.Field{
			zap.String("method", r.Method),
			zap.String("path", r.URL.Path),
			zap.Int("status", recorder.status),
			zap.Duration("duration", time.Since(start)),
			zap.String("request_id", ctxkeys.Get(ctx, ctxkeys.RequestIDKey)),
			zap.String("client_ip", ClientIP(r)),
		}
		if userID := ctxkeys.Get(ctx, ctxkeys.UserIDKey); userID != "" {
			fs = append(fs, zap.String("user_id", userID))
		}

		switch {
		case recorder.status >= http.StatusInternalServerError:
			m.log.Error("request", fs...)
		case recorder.status >= http.StatusBadRequest:
			m.log.Warn("request", fs...)
		default:
			m.log.Info("request", fs...)
		}
	})
}

type statusRecorder struct {
	http.ResponseWriter

	status      int
	wroteHeader bool
}

func (r *statusRecorder) WriteHeader(code int) {
	if r.wroteHeader {
		return
	}
	r.status = code
	r.wroteHeader = true
	r.ResponseWriter.WriteHeader(code)
}

func (r *statusRecorder) Write(body []byte) (int, error) {
	if !r.wroteHeader {
		r.WriteHeader(http.StatusOK)
	}
	return r.ResponseWriter.Write(body)
}

// Unwrap нужен http.ResponseController (Flush/Hijack для стриминга и websocket).
func (r *statusRecorder) Unwrap() http.ResponseWriter {
	return r.ResponseWriter
}
