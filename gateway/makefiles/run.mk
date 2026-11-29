.PHONY: build
build:
	go build -o app.o ./cmd/app/

.PHONY: lint
lint:
	go vet ./...

.PHONY: run
run:
	docker compose --file=./infra/docker-compose.local.yml up --build -d

.PHONY: stop
stop:
	docker compose --file=./infra/docker-compose.local.yml down
