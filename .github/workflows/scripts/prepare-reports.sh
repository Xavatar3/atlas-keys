#!/usr/bin/env bash
set -euo pipefail

mkdir -p artifact/reports
cp -r app/build/reports/. artifact/reports/ 2>/dev/null || true
cp -r build/reports/.     artifact/reports/ 2>/dev/null || true

echo "Reports copied (best-effort)."
ls -la artifact/reports 2>/dev/null || true
