#!/usr/bin/env bash
set -euo pipefail

: "${BOOTSTRAP_KEYSTORE:=false}"

KS="$HOME/.android/debug.keystore"
if [[ ! -f "$KS" ]]; then
  echo "::error::Bootstrap mode on, but keystore not found at $KS"
  exit 1
fi

mkdir -p artifact/keystore
cp -v -- "$KS" artifact/keystore/
echo "Keystore copied to artifact/keystore/debug.keystore"
