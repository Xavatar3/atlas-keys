#!/usr/bin/env bash
set -euo pipefail

: "${KEYSTORE_B64:=}"
: "${BOOTSTRAP_KEYSTORE:=false}"

KS_DIR="$HOME/.android"
KS="$KS_DIR/debug.keystore"
mkdir -p "$KS_DIR"

# --- bootstrap: generate a fresh keystore AND continue ----------
if [[ "$BOOTSTRAP_KEYSTORE" == "true" ]]; then
    echo "::warning::BOOTSTRAP MODE — generating a NEW debug keystore."
    echo "::warning::This build will be signed with a key that does not exist in your secrets."
    echo "::warning::The next run will sign with a DIFFERENT key unless you save the base64 key"
    echo "::warning::into DEBUG_KEYSTORE_BASE64 before this run's artifact is deleted."
    rm -f "$KS"
    keytool -genkeypair -v \
        -keystore "$KS" \
        -storepass android \
        -alias androiddebugkey \
        -keypass android \
        -keyalg RSA \
        -keysize 2048 \
        -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US"
    
    if [[ ! -s "$KS" ]]; then
        echo "::error::Bootstrap generation failed — $KS is missing or empty."
        exit 1
    fi
    
    chmod 600 "$KS"
    echo "Bootstrap keystore ready: $KS"
    echo "Continuing: this run will build and sign with the generated keystore."
    exit 0
fi

# --- normal: restore from secret, or fall back to a temp key ---------------
if [[ -z "${KEYSTORE_B64//[[:space:]]/}" ]]; then
    echo "::warning::DEBUG_KEYSTORE_BASE64 is empty; using gradle's temporary debug keystore."
    echo "::warning::This build is signed with a throwaway key. The APK is installable,"
    echo "::warning::but not updatable by any other build — Android rejects updates signed"
    echo "::warning::with a different key. Run this workflow manually with 'bootstrap_keystore=true'"
    echo "::warning::to obtain a persistent one if you want reproducible debug signing across runs."
    exit 0
fi

if ! printf '%s' "$KEYSTORE_B64" | base64 --decode > "$KS" 2>/dev/null; then
    echo "::error::Invalid Base64 in DEBUG_KEYSTORE_BASE64 secret."
    rm -f "$KS"
    exit 1
fi

chmod 600 "$KS"
if ! keytool -list -v \
    -keystore "$KS" \
    -alias androiddebugkey \
    -storepass android \
    >/dev/null 2>&1
then
    echo "::error::Decoded keystore is not a valid Android debug keystore."
    rm -f "$KS"
    exit 1
fi

echo "Debug keystore restored and validated: $KS"
