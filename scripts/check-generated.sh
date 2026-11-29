#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
# Compare content rather than git diff, so this also works before the first commit
# and catches new and deleted outputs. Handwritten OpenAPI embedding is excluded.
task_snapshot=$(mktemp -d)
trap 'rm -rf "$task_snapshot"' EXIT
for task_dir in gateway/internal/gen/proto gateway/internal/gen/openapi backend/src/generated/java gen/ts; do
  mkdir -p "$task_snapshot/$(dirname "$task_dir")"
  cp -R "$task_dir" "$task_snapshot/$task_dir"
done
./scripts/generate-proto.sh
for task_dir in gateway/internal/gen/proto gateway/internal/gen/openapi backend/src/generated/java gen/ts; do
  diff -ru "$task_snapshot/$task_dir" "$task_dir"
done
