// Package grpcgw настраивает runtime.ServeMux из grpc-gateway: формат JSON,
// фильтрацию заголовков, обработку ошибок и Set-Cookie от upstream.
package grpcgw

import (
	"context"
	"net/http"
	"net/textproto"
	"strconv"
	"strings"

	"github.com/grpc-ecosystem/grpc-gateway/v2/runtime"
	"go.uber.org/zap"
	"google.golang.org/protobuf/encoding/protojson"
	"google.golang.org/protobuf/proto"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/config"
)

const (
	// Upstream может выставить HTTP-статус успешного ответа (например, 201)
	// через header metadata "x-http-code".
	mdHTTPCode  = "x-http-code"
	mdSetCookie = "set-cookie"
)

func NewServeMux(cfg *config.Gateway, log *zap.Logger) *runtime.ServeMux {
	log = log.Named("grpcgw")

	return runtime.NewServeMux(
		runtime.WithMarshalerOption(runtime.MIMEWildcard, &runtime.HTTPBodyMarshaler{
			Marshaler: &runtime.JSONPb{
				MarshalOptions: protojson.MarshalOptions{
					UseProtoNames:   true,
					EmitUnpopulated: true,
				},
				UnmarshalOptions: protojson.UnmarshalOptions{
					DiscardUnknown: true,
				},
			},
		}),
		runtime.WithIncomingHeaderMatcher(allowlistMatcher(cfg.ForwardRequestHeaders)),
		runtime.WithOutgoingHeaderMatcher(allowlistMatcher(cfg.ForwardResponseHeaders)),
		runtime.WithForwardResponseOption(forwardResponse),
		runtime.WithErrorHandler(errorHandler(log)),
		runtime.WithRoutingErrorHandler(routingErrorHandler),
		runtime.WithDisablePathLengthFallback(),
	)
}

// allowlistMatcher пропускает только заголовки из списка, имя сохраняется как есть.
func allowlistMatcher(allowed []string) runtime.HeaderMatcherFunc {
	set := make(map[string]struct{}, len(allowed))
	for _, h := range allowed {
		// grpc-gateway always forwards Authorization itself. Adding it through
		// the matcher would produce duplicate metadata values.
		if strings.EqualFold(h, "Authorization") {
			continue
		}
		set[textproto.CanonicalMIMEHeaderKey(h)] = struct{}{}
	}
	return func(key string) (string, bool) {
		if _, ok := set[textproto.CanonicalMIMEHeaderKey(key)]; ok {
			return strings.ToLower(key), true
		}
		return "", false
	}
}

func forwardResponse(ctx context.Context, w http.ResponseWriter, _ proto.Message) error {
	md, ok := runtime.ServerMetadataFromContext(ctx)
	if !ok {
		return nil
	}

	for _, c := range md.HeaderMD.Get(mdSetCookie) {
		w.Header().Add("Set-Cookie", c)
	}
	md.HeaderMD.Delete(mdSetCookie)

	if vals := md.HeaderMD.Get(mdHTTPCode); len(vals) > 0 {
		md.HeaderMD.Delete(mdHTTPCode)
		if code, err := strconv.Atoi(vals[0]); err == nil && code >= 200 && code < 300 {
			w.WriteHeader(code)
		}
	}
	return nil
}
