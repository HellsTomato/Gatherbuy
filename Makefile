.PHONY: generate check test smoke up down
generate:
	./scripts/generate-proto.sh
check:
	./scripts/check-structure.sh
	./scripts/check-generated.sh
	go -C gateway vet ./...
test:
	go -C gateway test -race ./...
	mvn -B -f backend/pom.xml verify
smoke:
	node scripts/smoke.mjs
up:
	docker compose up --build -d --wait
down:
	docker compose down
