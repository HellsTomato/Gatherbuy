# Linux и production

## Подготовка

Нужны Linux-сервер, DNS-имя и доступ к портам 80/443. Для Ubuntu установите Docker Engine
и Compose plugin по официальной инструкции: https://docs.docker.com/engine/install/ubuntu/.
Проверьте `docker version` и `docker compose version`. Право работы с Docker эквивалентно
административным правам; выдавайте его только ответственным за сервер.

```sh
git clone https://github.com/HellsTomato/Gatherbuy.git
cd Gatherbuy
cp .env.example .env
chmod 600 .env
openssl rand -hex 32
# Укажите результат как DB_PASSWORD, отдельное случайное значение — как JWT_SECRET.
```

В `.env` задайте `DOMAIN=api.example.org`,
`CORS_ALLOWED_ORIGINS=https://app.example.org` (origin отдельно развёрнутого frontend),
`BIND_ADDRESS=127.0.0.1`, `GATEWAY_ENVIRONMENT=prod`.
Не коммитьте `.env`. Основной Compose требует DB_PASSWORD и JWT_SECRET без fallback.
Gateway и backend собираются из одного commit; frontend должен использовать совместимую версию общих protobuf-контрактов.

## HTTPS и запуск

Настройте A/AAAA записи на сервер, разрешите входящие TCP 80/443 и UDP 443 при необходимости HTTP/3.
Caddy получает и обновляет сертификаты автоматически; каталог сертификатов хранится в volume.

```sh
docker compose --profile https up --build -d --wait
```

Caddy направляет HTTPS-запросы на gateway. Адрес для frontend:
`https://api.example.org/gatherbuy/api`. Сам frontend разворачивается отдельно.
Backend, Actuator и PostgreSQL остаются во внутренней сети. Не используйте dev override
на production. Основные HTTP-порты связаны с loopback для диагностики.

```sh
docker compose ps
docker compose logs --tail=100 -f gateway backend
curl --fail http://127.0.0.1:8080/readyz
```

Структурированные gateway-логи содержат метод, путь, статус, длительность и request ID.
Не включайте логирование Authorization, JWT, паролей и тел запросов на reverse proxy.

## Обновление и откат

Перед обновлением сохраните текущий commit и сделайте backup БД.

```sh
git rev-parse HEAD
git pull --ff-only
docker compose --profile https up --build -d --wait
```

Проверьте `ps`, readiness и запрос через отдельно развёрнутый frontend. Не изменяйте production секреты при
обычном обновлении. Для отката выберите прежний проверенный commit и пересоберите образы.
Откат приложения требует совместимости схемы БД: миграции не откатываются автоматически.

## Резервные копии

```sh
mkdir -p backups
chmod 700 backups
umask 077
./scripts/backup-postgres.sh > "backups/gatherbuy-$(date +%F-%H%M%S).dump"
```

Храните копии вне сервера с приложением, установите расписание и срок хранения.
Периодически проверяйте восстановление на отдельном окружении. Volume сам по себе не backup.

Восстановление заменяет объекты в целевой БД. Остановите пишущие компоненты и укажите
нужный файл явно:

```sh
docker compose stop gateway backend
./scripts/restore-postgres.sh /absolute/path/backup.dump
docker compose --profile https up -d --wait
```

`docker compose down` сохраняет volumes. `down --volumes` удаляет данные и используется
только для одноразовых тестовых окружений. Production deployment из GitHub Actions
намеренно не выполняется: workflow подготавливается отдельно от конфигурации развёртывания.
