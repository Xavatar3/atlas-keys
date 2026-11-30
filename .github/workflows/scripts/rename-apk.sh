#!/usr/bin/env bash
set -euo pipefail

: "${BUILD_TYPE:?BUILD_TYPE must be set}"

OUT_DIR="app/build/outputs/apk/${BUILD_TYPE}"
APK=$(find "$OUT_DIR" -maxdepth 1 -type f -name '*.apk' -print -quit)
[[ -n "$APK" ]] || { echo "::error::No APK found in $OUT_DIR"; exit 1; }

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
[[ -n "$SDK" ]] || { echo "::error::ANDROID_HOME / ANDROID_SDK_ROOT not set"; exit 1; }

AAPT2=$(find "$SDK/build-tools" -name aapt2 -type f | sort -V | tail -n 1)
[[ -n "$AAPT2" ]] || { echo "::error::aapt2 not found under $SDK/build-tools"; exit 1; }

VERSION=$("$AAPT2" dump badging "$APK" 2>/dev/null \
  | sed -n "s/.*versionName='\([^']*\)'.*/\1/p" | head -n 1)
[[ -n "$VERSION" ]] || { echo "::error::Could not extract versionName from $APK"; exit 1; }
echo "VERSION=$VERSION" >> "$GITHUB_ENV"

DEST="$OUT_DIR/Atlas-keys-${VERSION}-${BUILD_TYPE}.apk"
echo "Using APK: $APK (version $VERSION, build type $BUILD_TYPE)"
ls -la "$OUT_DIR"
echo "Renaming $APK -> $DEST"
mv -- "$APK" "$DEST"

echo "--- Result ---"
ls -la "$OUT_DIR"
