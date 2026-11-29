package ctxkeys

import "context"

// Ключи контекста, которые gateway заполняет по ходу обработки запроса.
// Значения из UserIDKey/RoleKey пробрасываются в upstream заголовками (см. Header*).

type Key string

const (
	RequestIDKey     Key = "request_id"
	CorrelationIDKey Key = "correlation_id"
	UserIDKey        Key = "user_id"
	RoleKey          Key = "role"
	TokenIDKey       Key = "token_id"
	AccessTokenKey   Key = "access_token"
)

const (
	HeaderRequestID     = "X-Request-ID"
	HeaderCorrelationID = "X-Correlation-ID"
	HeaderRealIP        = "X-Real-IP"
	HeaderForwardedFor  = "X-Forwarded-For"

	// Заголовки, которые gateway выставляет для upstream после проверки токена.
	// Входящие значения этих заголовков от клиента всегда удаляются.
	HeaderUserID  = "X-User-ID"
	HeaderRole    = "X-User-Role"
	HeaderTokenID = "X-Token-ID"
)

func With(ctx context.Context, k Key, v string) context.Context {
	return context.WithValue(ctx, k, v)
}

func Get(ctx context.Context, k Key) string {
	v, _ := ctx.Value(k).(string)
	return v
}
