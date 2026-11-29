#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
for task_file in buf.yaml buf.gen.yaml docker-compose.yml .env.example gateway/go.mod gateway/Dockerfile backend/pom.xml backend/Dockerfile; do
  [[ -f "$task_file" ]] || { echo "Missing $task_file" >&2; exit 1; }
done
for task_dir in auth common users purchases notifications; do
  [[ -f "proto/$task_dir/v1/$task_dir.proto" ]] || exit 1
done
