# Общие protobuf-контракты

Единый источник — `proto/{common,auth,users,purchases,notifications}/v1`.
Все компоненты одного релиза собираются из одного Git commit. Не публикуйте
несогласованные изменения `proto`; сначала согласуйте их с frontend/backend.

Корневой `buf.yaml` задаёт модуль `proto`, STANDARD lint и FILE breaking.
В существующих контрактах пакеты `gatherbuy.*` не совпадают с путями каталогов,
а `common.proto` содержит неиспользуемый import. Для этих конкретных файлов
зафиксированы исключения `PACKAGE_DIRECTORY_MATCH` и `IMPORT_USED`.
Исключения сохраняют общий контракт; при согласованном исправлении структуры их нужно удалить.

`./scripts/generate-proto.sh` устанавливает закреплённый ES-генератор через `npm ci`,
выполняет `buf build`, `buf lint`, затем очищает только файлы генераторов и запускает Buf.
При заданном `BUF_BREAKING_AGAINST` также выполняет проверку совместимости:

```sh
BUF_BREAKING_AGAINST='.git#branch=main,subdir=proto' ./scripts/generate-proto.sh
```

В CI baseline — base commit pull request или предыдущий commit main при push.
Проверка требует доступной Git-истории. Для первого push без предыдущей ревизии baseline отсутствует.

Генерация:

| Результат | Инструменты | Каталог |
| --- | --- | --- |
| Go messages | protoc-gen-go | gateway/internal/gen/proto |
| gRPC-Go clients | protoc-gen-go-grpc | gateway/internal/gen/proto |
| Connect Go handlers/clients | protoc-gen-connect-go v2 | gateway/internal/gen/proto |
| TypeScript messages/service descriptors | protoc-gen-es | gen/ts |
| Java messages | protocolbuffers/java v25.1 | backend/src/generated/java |
| Java gRPC | grpc/java v1.60.0 | backend/src/generated/java |
| REST compatibility | grpc-gateway | gateway/internal/gen/proto |
| OpenAPI 2.0 JSON | openapiv2 | gateway/api/gateway.swagger.json |

Buf managed mode меняет Go import paths только в результатах генерации.
Java package options сохраняются. Java runtime protobuf 3.25.1 соответствует генератору v25.1.
Maven подключает `src/generated/java` как source root и повторно protobuf не генерирует.
Java-плагины выполняются через публичный Buf Schema Registry; генерации нужен доступ к BSR.

`./scripts/check-generated.sh` сравнивает содержимое всех выходных каталогов до и после
генерации. Проверяются новые, удалённые и изменённые файлы, включая ещё не добавленные в Git.
Сгенерированные файлы вручную не редактируются. Для воспроизводимой установки используйте
`npm ci`, зафиксированные Go modules и версии Buf plugins.

REST-маршруты совместимости находятся в `gateway/api/gateway.yaml`. Они сохраняют
существующий HTTP API и OpenAPI; frontend может использовать сгенерированные Connect-дескрипторы из `gen/ts`.

TypeScript-контракты генерируются независимо от приложения frontend. Каталог `gen/ts`
содержит сообщения и дескрипторы сервисов; frontend-разработчик подключает их к своему
проекту и устанавливает совместимые `@bufbuild/protobuf`, `@connectrpc/connect`
и `@connectrpc/connect-web`. Для текущего генератора нужен `@bufbuild/protobuf` 2.17.0.
