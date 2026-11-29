#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
[[ $# -eq 1 && -f "$1" ]] || { echo "Usage: $0 /absolute/path/backup.dump" >&2; exit 1; }
# Explicitly invoked restore replaces matching objects. Stop application writers first.
docker compose exec -T postgres sh -c 'exec pg_restore -U "$POSTGRES_USER" -d "$POSTGRES_DB" --clean --if-exists --no-owner --exit-on-error' < "$1"
