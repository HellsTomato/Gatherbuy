# GatherBuy

Приложение для совместных закупок: React → Connect-Web → Go Gateway → gRPC → Java Backend → PostgreSQL.
Gateway принимает REST/JSON и Connect-запросы. Бизнес-правила, проверку JWT и прав
выполняет Java backend. Браузерное приложение находится в `frontend/` и разворачивается отдельно.

## Быстрый запуск

Нужны Docker Engine/Desktop и Docker Compose v2 с поддержкой `up --wait`.

```sh
cp .env.example .env
# Замените DB_PASSWORD и JWT_SECRET в .env.
# Для каждого значения используйте отдельный результат: openssl rand -hex 32
docker compose up --build -d --wait
```

- REST API: http://localhost:8080/gatherbuy/api/v1
- Connect base URL: http://localhost:8080/gatherbuy/api
- Liveness: http://localhost:8080/healthz
- Readiness: http://localhost:8080/readyz

Основной Compose публикует gateway на loopback. Backend и PostgreSQL доступны
по именам `backend` и `postgres` во внутренней Docker-сети. Для отладки с хоста:

```sh
docker compose -f docker-compose.yml -f docker-compose.dev.yml up --build -d --wait
```

Dev-порты: PostgreSQL `127.0.0.1:5432`, gRPC `127.0.0.1:9090`,
Actuator `127.0.0.1:8081`. `docker compose down` сохраняет данные в volume.

## Подключение frontend

Запуск, сборка, Docker и браузерные тесты описаны в [документации frontend](frontend/README.md).

Для обычного HTTP-клиента доступны REST-маршруты из `gateway/api/gateway.yaml`.
Пример: `POST /gatherbuy/api/v1/auth/login`, затем
`GET /gatherbuy/api/v1/purchases` с `Authorization: Bearer <token>`.

Для Connect-Web используйте дескрипторы из `gen/ts`. Пример URL RPC:
`/gatherbuy/api/gatherbuy.auth.v1.AuthService/Login`.
Разрешённый адрес браузерного приложения задаётся в `CORS_ALLOWED_ORIGINS`.
Docker service DNS нельзя использовать как адрес gateway в браузере.

OpenAPI REST API доступен по `/docs/openapi.json` и `/docs`, если включить
`GATEWAY_EXPOSE_DOCS=true`. В prod документация по умолчанию скрыта.

## Разработка и проверки

Нужны Go 1.26+, Java 21, Maven 3.9, Node 24 и Buf 1.59.0.
Версии генераторов закреплены в `gateway/tools/go.mod`, `tools/proto/package-lock.json`
и `buf.gen.yaml`. Результаты генерации включены в Git; Docker-сборке Buf не нужен.

```sh
./scripts/generate-proto.sh
./scripts/check-generated.sh
go -C gateway test -race ./...
go -C gateway vet ./...
mvn -B -f backend/pom.xml verify
```

Java integration-тестам нужен Docker (Testcontainers). При необходимости задайте
`DOCKER_HOST` согласно `docker context inspect`. Используйте Java 21, как в CI.

После запуска одноразового тестового стека:

```sh
node scripts/smoke.mjs
# Для другого адреса:
GATEWAY_URL=http://localhost:8080/gatherbuy/api node scripts/smoke.mjs
```

Smoke создаёт тестового пользователя и закупку в реальной БД, проверяет Connect-вызовы,
REST-вход и защищённое чтение закупок. Используйте отдельный Compose project,
например `COMPOSE_PROJECT_NAME=gatherbuy-test`; не запускайте smoke на production.

GitHub Actions проверяет структуру, Buf build/lint/breaking, актуальность генерации,
Go race/vet/build, Java unit/integration-тесты, Docker-сборки и smoke со всем API-стеком.
Сборка и компонентные тесты frontend выполняются отдельной задачей CI.
Production deployment автоматически не выполняется.

## Документация

- [Контракты и генерация](docs/contracts.md)
- [Интеграция frontend, gateway и backend](docs/integration.md)
- [Linux, HTTPS, обновление и резервные копии](docs/deployment.md)
- [Gateway](gateway/README.md)
