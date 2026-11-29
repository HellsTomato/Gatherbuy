# Интеграция компонентов

## Для frontend

Используйте `@connectrpc/connect`, `@connectrpc/connect-web`, `@bufbuild/protobuf`
и общие дескрипторы из `gen/ts`. Подключите их к frontend-проекту через workspace
или скопируйте результаты генерации в его каталог исходников. Приложение frontend
в этот репозиторий не включено.

```ts
import { createClient } from "@connectrpc/connect";
import { createConnectTransport } from "@connectrpc/connect-web";
// Путь в frontend после подключения содержимого gen/ts:
import { AuthService } from "./gen/auth/v1/auth_pb";

const transport = createConnectTransport({ baseUrl: "http://localhost:8080/gatherbuy/api" });
const auth = createClient(AuthService, transport);
const result = await auth.login({ email, password });
```

Все сервисы: `AuthService`, `UserService`, `PurchaseService`, `NotificationService`.
Пример URL: `/gatherbuy/api/gatherbuy.auth.v1.AuthService/Login`.
Connect-запросы браузера обрабатываются сгенерированным Connect Go сервером.
Gateway вызывает соответствующий gRPC-Go client; Java не требуется реализация Connect.

JWT передаётся через `Authorization: Bearer <token>` в interceptor клиента.
Gateway проверяет только формат заголовка, нормализует схему Bearer и передаёт
`authorization` в gRPC metadata. Отсутствующий токен также доходит до backend:
публичность метода и допустимость JWT определяет Java interceptor.
Gateway не читает claims, не формирует user identity и не получает JWT_SECRET.
Произвольные `X-User-ID`, `X-User-Role`, `Grpc-Metadata-*` не передаются.

CORS разрешает настроенные origins, Authorization и заголовки Connect.
OPTIONS обрабатывается до RPC. В production wildcard origin запрещён.
Base URL настраивается в самом frontend-проекте: локально
`http://localhost:8080/gatherbuy/api`, в production — публичный HTTPS-адрес gateway.
Docker service DNS нельзя использовать как base URL браузера.


## REST/JSON

REST-адаптер вызывает те же Java gRPC-сервисы. HTTP-маршруты описаны в
`gateway/api/gateway.yaml`; обработчики генерируются в `*.pb.gw.go`.
Примеры: `POST /gatherbuy/api/v1/auth/login`, `GET /gatherbuy/api/v1/purchases`,
`POST /gatherbuy/api/v1/purchases/{purchase_id}/join`.
После входа передавайте `Authorization: Bearer <token>`.
REST не требует установки Connect-Web в браузерный клиент.

## Для backend

В Docker: gRPC `backend:9090`, HTTP Actuator `backend:8080`.
Локально через dev override: `localhost:9090` и `localhost:8081`.
Metadata allowlist: `authorization`, `accept-language`, `x-request-id`, `x-correlation-id`.
Заголовки не заменяют проверку токена в backend.

Таймаут backend RPC: `BACKEND_UPSTREAM_TIMEOUT`, по умолчанию 15s;
более короткий deadline frontend сохраняется. Отмена запроса передаётся в gRPC.
Лимит входящего Connect-сообщения — 1 MiB, исходящего — 10 MiB.
Rate limit — 50 запросов/с, burst 100 на IP соединения, хранение в памяти одной реплики.

gRPC errors преобразуются в Connect errors с соответствующими кодами.
Дополнительные details передаются для прикладных ошибок; internal/unknown/data_loss
получают безопасное сообщение. Секреты и тела запросов не логируются.
Connect JSON использует protobuf JSON mapping; frontend работает с generated types.
REST-адаптер возвращает snake_case и имеет отдельную OpenAPI 2.0 спецификацию.

## Health и завершение

- Gateway `/healthz`: процесс способен отвечать, доступность зависимостей не влияет.
- Gateway `/readyz`: стандартный gRPC health `Check` плюс внутренний Actuator readiness.
- Backend `/actuator/health/readiness`: `readinessState` и `db`.
- Backend `/actuator/health/liveness`: `livenessState`.
- PostgreSQL: `pg_isready`.

Backend разрешает внутренний `grpc.health.v1.Health/Check` без пользовательского JWT;
сам backend не публикуется основным Compose. Health не вызывает бизнес-методы.
Падение БД должно делать readiness неуспешным, сохраняя liveness gateway.

Go получает SIGTERM/SIGINT, останавливает приём HTTP, завершает активные запросы,
закрывает gRPC-соединение и rate limiter. Java запускается через `exec`, получает SIGTERM
и использует Spring graceful shutdown. Compose предоставляет время для завершения.

OpenAPI REST API: `/docs` и `/docs/openapi.json`; включается `GATEWAY_EXPOSE_DOCS=true`.
Сгенерированный файл: `gateway/api/gateway.swagger.json`. Обновление — `./scripts/generate-proto.sh` из корня.
Документация относится к REST-адаптеру. Connect-клиенты генерируются из protobuf.
