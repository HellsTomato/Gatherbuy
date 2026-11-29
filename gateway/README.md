# GatherBuy Gateway

Основной транспорт: ConnectRPC v2 → gRPC-Go → Java Backend.
18 RPC четырёх сервисов доступны по `${APPLICATION_API_PREFIX}/<package.Service>/<Method>`.
По умолчанию base URL — `http://localhost:8080/gatherbuy/api`.

Gateway проверяет формат Bearer-заголовка и передаёт токен в gRPC metadata.
JWT_SECRET, локальной проверки claims и бизнес-авторизации в gateway нет.
Frontend использует официальный Connect-Web и общие protobuf descriptors.

Для совместимости сохранён REST API `/gatherbuy/api/v1/...` и OpenAPI 2.0:
`/docs/openapi.json`, `/docs` (JSON). В prod документация выключена;
включение — `GATEWAY_EXPOSE_DOCS=true`.
Файл спецификации генерируется в `api/gateway.swagger.json`.

```sh
# Из корня репозитория: весь стек
docker compose up --build -d --wait

# Gateway локально, если backend опубликован через dev override
cd gateway
cp infra/.env.example infra/.env
set -a
. ./infra/.env
set +a
go run ./cmd/app
```

`GET /healthz` — liveness. `GET /readyz` проверяет gRPC health и readiness backend,
включающий PostgreSQL. В контейнере `/app/app healthcheck` используется оркестратором.

Структура: `cmd/app` собирает зависимости; `internal/adapter/gateway` содержит
Connect-адаптеры и регистрацию REST; `internal/infra/client/grpc` управляет соединением;
`internal/infra/grpcgw` фильтрует metadata и обслуживает REST; `internal/health`
проверяет backend; `internal/infra/rest` содержит HTTP middleware и graceful server.
`internal/gen` содержит результаты общей генерации.

Из корня: `./scripts/generate-proto.sh`, `go -C gateway test -race ./...`,
`go -C gateway vet ./...`. Из gateway доступны `make generate`, `make test`, `make build`.

Подробности: [интеграция](../docs/integration.md), [контракты](../docs/contracts.md),
[развёртывание](../docs/deployment.md).
