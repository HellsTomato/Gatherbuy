#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
for task_tool in buf go npm; do
  command -v "$task_tool" >/dev/null || { echo "Missing tool: $task_tool" >&2; exit 1; }
done
# npm ci uses the committed generator lock file.
npm ci --prefix tools/proto --no-audit --no-fund
buf build
buf lint
if [[ -n "${BUF_BREAKING_AGAINST:-}" ]]; then
  buf breaking --against "$BUF_BREAKING_AGAINST"
fi
# Clear only generator-owned files so removed contracts cannot leave stale code.
mkdir -p gateway/internal/gen/proto gateway/internal/gen/openapi backend/src/generated/java gen/ts
find gateway/internal/gen/proto -type f \( -name '*.pb.go' -o -name '*.pb.gw.go' -o -name '*.connect.go' \) -delete
find backend/src/generated/java -type f -name '*.java' -delete
find gen/ts -type f -name '*.ts' -delete
rm -f gateway/internal/gen/openapi/gateway.swagger.json
buf generate
