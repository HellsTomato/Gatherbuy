// Package mistake — ошибка с кодом. Словарь кодов — коды gRPC: так ошибки
// самого gateway и ошибки upstream-сервисов выглядят для клиента одинаково.
package mistake

import (
	"errors"
	"net/http"

	"github.com/grpc-ecosystem/grpc-gateway/v2/runtime"
	"google.golang.org/grpc/codes"
	"google.golang.org/grpc/status"
)

type Code = codes.Code

const (
	CodeInternal           = codes.Internal
	CodeBadRequest         = codes.InvalidArgument
	CodeUnauthorized       = codes.Unauthenticated
	CodeForbidden          = codes.PermissionDenied
	CodeNotFound           = codes.NotFound
	CodeTooManyRequests    = codes.ResourceExhausted
	CodeServiceUnavailable = codes.Unavailable
	CodeGatewayTimeout     = codes.DeadlineExceeded
)

var names = map[codes.Code]string{
	codes.OK:                 "ok",
	codes.Canceled:           "canceled",
	codes.Unknown:            "unknown",
	codes.InvalidArgument:    "invalid_argument",
	codes.DeadlineExceeded:   "deadline_exceeded",
	codes.NotFound:           "not_found",
	codes.AlreadyExists:      "already_exists",
	codes.PermissionDenied:   "permission_denied",
	codes.ResourceExhausted:  "resource_exhausted",
	codes.FailedPrecondition: "failed_precondition",
	codes.Aborted:            "aborted",
	codes.OutOfRange:         "out_of_range",
	codes.Unimplemented:      "unimplemented",
	codes.Internal:           "internal",
	codes.Unavailable:        "unavailable",
	codes.DataLoss:           "data_loss",
	codes.Unauthenticated:    "unauthenticated",
}

// Name — код в snake_case для поля "code" в JSON-ответе.
func Name(c Code) string {
	if n, ok := names[c]; ok {
		return n
	}
	return names[codes.Unknown]
}

// HTTPStatus — та же таблица соответствий, что использует grpc-gateway.
func HTTPStatus(c Code) int {
	if c == codes.Canceled {
		// 499 — нестандартный код; клиенту, если он ещё здесь, отдаём 408.
		return http.StatusRequestTimeout
	}
	return runtime.HTTPStatusFromCode(c)
}

// IsServerSide — ошибки, текст которых нельзя отдавать клиенту.
func IsServerSide(c Code) bool {
	switch c {
	case codes.Internal, codes.Unknown, codes.DataLoss:
		return true
	default:
		return false
	}
}

type Error struct {
	code Code
	msg  string
	err  error
}

func New(code Code, msg string) *Error {
	return &Error{code: code, msg: msg}
}

func Wrap(err error, code Code, msg string) *Error {
	return &Error{code: code, msg: msg, err: err}
}

func (e *Error) Code() Code { return e.code }

func (e *Error) Error() string {
	if e.err == nil {
		return e.msg
	}
	return e.msg + ": " + e.err.Error()
}

func (e *Error) Unwrap() error { return e.err }

// GRPCStatus позволяет вернуть *Error из interceptor'а как gRPC-статус.
func (e *Error) GRPCStatus() *status.Status {
	return status.New(e.code, e.msg)
}

func As(err error) *Error {
	var e *Error
	if errors.As(err, &e) {
		return e
	}
	return nil
}

func CodeOf(err error) Code {
	if e := As(err); e != nil {
		return e.code
	}
	if st, ok := status.FromError(err); ok {
		return st.Code()
	}
	return CodeInternal
}
