.DEFAULT_GOAL := build
.PHONY: build generate test lint run stop
build:
	go build -o app.o ./cmd/app
generate:
	../scripts/generate-proto.sh
test:
	go test -race ./...
lint:
	go vet ./...
run:
	docker compose --file=./infra/docker-compose.local.yml up --build -d
stop:
	docker compose --file=./infra/docker-compose.local.yml down
