#!/usr/bin/env bash
set -euo pipefail

: "${OUT_DIR:?OUT_DIR must be set}"

shopt -s nullglob
apks=( "$OUT_DIR"/Atlas-keys-*.apk )
if (( ${#apks[@]} == 0 )); then
  echo "::error::No renamed APK found in $OUT_DIR"
  ls -la "$OUT_DIR" || true
  exit 1
fi

mkdir -p artifact/apks
cp -v -- "${apks[@]}" artifact/apks/
echo "Copied ${#apks[@]} APK(s) to artifact/apks/"
