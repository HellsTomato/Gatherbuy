package grpcgw

import (
	"context"
	"net/http"

	"github.com/grpc-ecosystem/grpc-gateway/v2/runtime"
	"go.uber.org/zap"
	"google.golang.org/grpc/codes"
	"google.golang.org/grpc/status"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/infra/rest/response"
	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/mistake"
)

// errorHandler переводит gRPC-статус в общий JSON-формат ошибок gateway.
// Текст серверных ошибок (internal/unknown/data_loss) клиенту не отдаётся.
func errorHandler(log *zap.Logger) runtime.ErrorHandlerFunc {
	return func(ctx context.Context, _ *runtime.ServeMux, _ runtime.Marshaler, w http.ResponseWriter, r *http.Request, err error) {
		code := mistake.CodeOf(err)
		msg := status.Convert(err).Message()
		if e := mistake.As(err); e != nil {
			msg = e.GRPCStatus().Message()
		}

		if mistake.IsServerSide(code) || code == codes.Unavailable {
			method, _ := runtime.RPCMethod(ctx)
			log.Error("upstream call failed",
				zap.String("rpc", method),
				zap.String("code", mistake.Name(code)),
			)
		}
		if mistake.IsServerSide(code) {
			msg = mistake.Name(code)
		}

		if md, ok := runtime.ServerMetadataFromContext(ctx); ok {
			for _, c := range md.HeaderMD.Get(mdSetCookie) {
				w.Header().Add("Set-Cookie", c)
			}
		}

		response.ErrorWithMessage(w, r, mistake.HTTPStatus(code), mistake.Name(code), msg)
	}
}

func routingErrorHandler(_ context.Context, _ *runtime.ServeMux, _ runtime.Marshaler, w http.ResponseWriter, r *http.Request, httpStatus int) {
	switch httpStatus {
	case http.StatusMethodNotAllowed:
		response.ErrorWithMessage(w, r, httpStatus, "method_not_allowed", "method not allowed")
	case http.StatusNotFound:
		response.Error(w, r, mistake.CodeNotFound)
	default:
		response.Error(w, r, mistake.CodeBadRequest)
	}
}
