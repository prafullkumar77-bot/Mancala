#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}"
BT="$SDK/build-tools/36.0.0"
export ANDROID_HOME="$SDK"
OUT=$(mktemp -d "${TMPDIR:-/tmp}/mancala-build.XXXXXX")
trap 'rm -rf "$OUT"' EXIT
mkdir -p build
if [[ "${1:-}" == --bundle ]]; then
  JAR="${BUNDLETOOL_JAR:-build/release-tools/bundletool.jar}"
  : "${UPLOAD_KEYSTORE:?Set the private upload keystore path}"
  : "${UPLOAD_PASSWORD_FILE:?Set the path to the keystore password file}"
  ./gradlew :app:bundleRelease
  cp app/build/outputs/bundle/release/app-release.aab "$OUT/game.aab"
  mkdir -p release
  jarsigner -keystore "$UPLOAD_KEYSTORE" -storepass:file "$UPLOAD_PASSWORD_FILE" -signedjar "$OUT/signed.aab" "$OUT/game.aab" "${UPLOAD_ALIAS:-upload}"
  jarsigner -verify "$OUT/signed.aab"
  java -jar "$JAR" validate --bundle="$OUT/signed.aab"
  cp app/build/outputs/mapping/release/mapping.txt release/mapping.txt
  cp "$OUT/signed.aab" release/Mancala-Offline.aab
elif [[ $# == 0 ]]; then
  ./gradlew :app:assembleDebug
  mkdir -p build/classes
  cp -R app/build/intermediates/javac/debug/compileDebugJavaWithJavac/classes/. build/classes/
  cp app/build/outputs/apk/debug/app-debug.apk "$OUT/aligned.apk"
  mkdir -p .local-signing
  if [[ -f .local-signing/local.keystore && ! -f build/local.keystore ]]; then
    cp .local-signing/local.keystore build/local.keystore
  fi
  if [[ ! -f build/local.keystore ]]; then
    keytool -genkeypair -keystore build/local.keystore -storepass android -keypass android -alias local -dname 'CN=Mancala Local' -keyalg RSA -validity 10000
  fi
  if [[ ! -f .local-signing/local.keystore ]]; then
    install -m 600 build/local.keystore .local-signing/local.keystore
  fi
  destination="${LOCAL_APK_OUTPUT:-Mancala-Offline.apk}"
  "$BT/apksigner" sign --ks build/local.keystore --ks-pass pass:android --out "$destination" "$OUT/aligned.apk"
  "$BT/apksigner" verify "$destination"
else
  echo 'Usage: ./build.sh [--bundle]' >&2
  exit 2
fi
