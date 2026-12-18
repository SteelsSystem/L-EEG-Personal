#!/usr/bin/env bash
# Android dev/debug/test runner. Touches only this Gradle project (:app);
# no Rust/Node/Termux or other-repo tooling is invoked.
# Usage: scripts/android_dev.sh [check|build|test|lint|all]   (default: all)
set -Eeuo pipefail
cd "$(dirname "$0")/.."

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$SDK" && -f local.properties ]]; then
  SDK="$(sed -n 's/^sdk.dir=//p' local.properties)"
fi
[[ -n "$SDK" && -d "$SDK" ]] || { echo "Set ANDROID_HOME or sdk.dir in local.properties" >&2; exit 1; }
export ANDROID_HOME="$SDK"

# build.gradle.kts requires ./debug.keystore (git-ignored); create it if missing.
if [[ ! -f debug.keystore ]]; then
  keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US" >/dev/null
fi

G=(./gradlew --console=plain -q)
case "${1:-all}" in
  check) java -version; "${G[@]}" :app:tasks --group=build >/dev/null && echo "gradle config OK" ;;
  build) "${G[@]}" :app:assembleOfflineDebug; ls -1 app/build/outputs/apk/offline/debug/*.apk ;;
  test)  "${G[@]}" :app:testOfflineDebugUnitTest ;;
  lint)  "${G[@]}" :app:lintOfflineDebug ;;
  all)   "${G[@]}" :app:testOfflineDebugUnitTest :app:assembleOfflineDebug; ls -1 app/build/outputs/apk/offline/debug/*.apk ;;
  *) echo "usage: $0 [check|build|test|lint|all]" >&2; exit 2 ;;
esac
