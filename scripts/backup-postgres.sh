#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
# Stream the backup to stdout so callers choose storage, permissions and retention.
docker compose exec -T postgres sh -c 'exec pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" --format=custom'
