#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd -P)"
VARIANT="debug"
INSTALL_TARGET="none"
DEVICE_SERIAL=""
TARGET_ABI="auto"
OFFLINE=0
CHECK_ONLY=0
RUN_TESTS=0
DOCTOR_ONLY=0

usage() {
  cat <<'EOF'
Usage: bash scripts/build_install.sh [options]

Build and optionally install the Android app after resolving its Gradle dependencies.

Options:
  --variant debug|release   APK build type (default: debug)
  --install adb|termux      Install with adb, or hand off to Android's installer in Termux
  --device SERIAL           Select an adb device (requires --install adb)
  --abi ABI                 Select split APK ABI (auto|arm64-v8a|armeabi-v7a|x86_64|x86|universal)
  --offline                 Forbid Gradle dependency downloads
  --check-only              Resolve the app runtime dependency graph, then exit
  --doctor                  Check local/Termux build & install prerequisites, then exit
  --tests                   Run app unit tests before packaging
  -h, --help                Show this help

Release builds require KEYSTORE_PATH, STORE_PASSWORD, and KEY_PASSWORD in the
environment. KEY_ALIAS defaults to "upload". No signing values are printed.
EOF
}

fail() {
  printf '[build-install] ERROR: %s\n' "$*" >&2
  if [[ -n "${LOG_FILE:-}" ]]; then
    log_event "runner" "failed" "$*"
  fi
  exit 1
}

log_event() {
  printf '[%s] [BUILD_AGENT] event=%s status=%s' \
    "$(date -u +%Y-%m-%dT%H:%M:%SZ)" "$1" "$2" >> "$LOG_FILE"
  [[ -z "${3:-}" ]] || printf ' detail=%s' "$3" >> "$LOG_FILE"
  printf '\n' >> "$LOG_FILE"
}

run_step() {
  local event="$1"
  shift
  log_event "$event" "started"
  if (cd "$ROOT_DIR" && "$@"); then
    log_event "$event" "passed"
  else
    local result=$?
    log_event "$event" "failed" "exit=$result"
    return "$result"
  fi
}

version_at_least() {
  local required="$1"
  local actual="$2"
  local req_major req_minor req_patch actual_major actual_minor actual_patch
  IFS=. read -r req_major req_minor req_patch <<< "$required"
  IFS=. read -r actual_major actual_minor actual_patch <<< "$actual"
  req_minor="${req_minor:-0}"
  req_patch="${req_patch:-0}"
  actual_minor="${actual_minor:-0}"
  actual_patch="${actual_patch:-0}"
  ((10#$actual_major > 10#$req_major)) && return 0
  ((10#$actual_major < 10#$req_major)) && return 1
  ((10#$actual_minor > 10#$req_minor)) && return 0
  ((10#$actual_minor < 10#$req_minor)) && return 1
  ((10#$actual_patch >= 10#$req_patch))
}

while (($#)); do
  case "$1" in
    --variant)
      (($# >= 2)) || fail "--variant requires debug or release"
      VARIANT="$2"
      shift 2
      ;;
    --install)
      (($# >= 2)) || fail "--install requires adb or termux"
      INSTALL_TARGET="$2"
      shift 2
      ;;
    --device)
      (($# >= 2)) || fail "--device requires an adb serial"
      DEVICE_SERIAL="$2"
      shift 2
      ;;
    --abi)
      (($# >= 2)) || fail "--abi requires a value (auto|arm64-v8a|armeabi-v7a|x86_64|x86|universal)"
      TARGET_ABI="$2"
      shift 2
      ;;
    --offline)
      OFFLINE=1
      shift
      ;;
    --check-only)
      CHECK_ONLY=1
      shift
      ;;
    --doctor)
      DOCTOR_ONLY=1
      shift
      ;;
    --tests)
      RUN_TESTS=1
      shift
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      fail "Unknown option: $1"
      ;;
  esac
done

LOG_DIR="$ROOT_DIR/build/logs"
umask 077
mkdir -p "$LOG_DIR"
LOG_FILE="${BUILD_INSTALL_LOG:-$LOG_DIR/build-install-$(date -u +%Y%m%dT%H%M%SZ)-$$.log}"
touch "$LOG_FILE" || {
  printf '[build-install] ERROR: cannot write log file: %s\n' "$LOG_FILE" >&2
  exit 1
}
log_event "runner" "started" "variant=$VARIANT install=$INSTALL_TARGET"

[[ "$VARIANT" == "debug" || "$VARIANT" == "release" ]] || fail "Unsupported variant: $VARIANT"
[[ "$INSTALL_TARGET" == "none" || "$INSTALL_TARGET" == "adb" || "$INSTALL_TARGET" == "termux" ]] ||
  fail "Unsupported install target: $INSTALL_TARGET"
[[ -z "$DEVICE_SERIAL" || "$INSTALL_TARGET" == "adb" ]] ||
  fail "--device can only be used with --install adb"
case "$TARGET_ABI" in
  auto|arm64-v8a|armeabi-v7a|x86_64|x86|universal) ;;
  *) fail "Unsupported --abi value: $TARGET_ABI" ;;
esac

resolve_sdk_root() {
  local sdk="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
  if [[ -z "$sdk" && -f "$ROOT_DIR/local.properties" ]]; then
    sdk="$(sed -n 's/^sdk\.dir=//p' "$ROOT_DIR/local.properties" | head -n 1 | tr -d '\r')"
  fi
  printf '%s\n' "$sdk"
}

detect_host_abi() {
  case "$(uname -m)" in
    aarch64|arm64) printf 'arm64-v8a\n' ;;
    armv7*|armhf|armv8l) printf 'armeabi-v7a\n' ;;
    x86_64|amd64) printf 'x86_64\n' ;;
    i*86) printf 'x86\n' ;;
    *) printf 'universal\n' ;;
  esac
}

if ((DOCTOR_ONLY)); then
  missing=0
  printf '[build-install] Doctor preflight (host_abi=%s):\n' "$(detect_host_abi)"
  if command -v java >/dev/null 2>&1; then
    jv="$(java -version 2>&1 | sed -n '1s/.*version "\([0-9]*\).*/\1/p')"
    printf '  OK    java: %s\n' "${jv:-unknown}"
    [[ "$jv" =~ ^[0-9]+$ ]] && ((jv >= 17)) || missing=1
  else
    printf '  MISS  java (JDK 17+ required)\n'; missing=1
  fi
  if [[ -f "$ROOT_DIR/gradlew" ]]; then
    printf '  OK    gradlew: %s\n' "$ROOT_DIR/gradlew"
  elif command -v gradle >/dev/null 2>&1; then
    printf '  OK    gradle: %s\n' "$(command -v gradle)"
  else
    printf '  MISS  gradlew or system gradle\n'; missing=1
  fi
  SDK_ROOT="$(resolve_sdk_root)"
  if [[ -n "$SDK_ROOT" && -f "$SDK_ROOT/platforms/android-36/android.jar" ]]; then
    printf '  OK    Android SDK API 36: %s\n' "$SDK_ROOT"
  else
    printf '  MISS  Android SDK API 36 (set ANDROID_SDK_ROOT or sdk.dir in local.properties)\n'; missing=1
  fi
  if command -v apksigner >/dev/null 2>&1 || [[ -n "$SDK_ROOT" && -n "$(find "$SDK_ROOT/build-tools" -type f -name apksigner -print 2>/dev/null | head -n 1)" ]]; then
    printf '  OK    apksigner available\n'
  else
    printf '  WARN  apksigner not found (needed for APK verification)\n'
  fi
  if [[ -n "${TERMUX_VERSION:-}" ]]; then
    command -v termux-am >/dev/null 2>&1 && printf '  OK    termux-am available\n' || printf '  WARN  termux-am missing\n'
    [[ -d "$HOME/storage/shared" && -w "$HOME/storage/shared" ]] && printf '  OK    ~/storage/shared writable\n' || printf '  WARN  ~/storage/shared not writable (run termux-setup-storage)\n'
  fi
  log_event "doctor" "$([[ $missing -eq 0 ]] && echo passed || echo failed)"
  exit "$missing"
fi

command -v java >/dev/null 2>&1 || fail "Java is required. Install a supported JDK (17 or newer) and set JAVA_HOME."
JAVA_VERSION="$(java -version 2>&1 | sed -n '1s/.*version "\([0-9]*\).*/\1/p')"
[[ "$JAVA_VERSION" =~ ^[0-9]+$ ]] || fail "Could not determine the Java version."
((JAVA_VERSION >= 17)) || fail "JDK 17 or newer is required; found Java $JAVA_VERSION."

SDK_ROOT="$(resolve_sdk_root)"
[[ -n "$SDK_ROOT" && -d "$SDK_ROOT" ]] ||
  fail "Android SDK not found. Set ANDROID_SDK_ROOT (or ANDROID_HOME) or sdk.dir in local.properties."
[[ -f "$SDK_ROOT/platforms/android-36/android.jar" ]] ||
  fail "Android API 36 is missing. Install platforms;android-36 with sdkmanager."
export ANDROID_SDK_ROOT="$SDK_ROOT"
export ANDROID_HOME="$SDK_ROOT"
if [[ "$INSTALL_TARGET" == "adb" ]]; then
  command -v adb >/dev/null 2>&1 || fail "adb is required for --install adb."
fi

if [[ -x "$ROOT_DIR/gradlew" ]]; then
  GRADLE=("$ROOT_DIR/gradlew")
elif [[ -f "$ROOT_DIR/gradlew" ]]; then
  GRADLE=(bash "$ROOT_DIR/gradlew")
elif command -v gradle >/dev/null 2>&1; then
  GRADLE=("$(command -v gradle)")
else
  fail "Gradle is unavailable. Add the Gradle wrapper or install Gradle; no packages are installed automatically."
fi

MIN_GRADLE_VERSION="$(sed -nE 's#.*gradle-([0-9]+(\.[0-9]+)+)-bin\.zip.*#\1#p' "$ROOT_DIR/gradle/wrapper/gradle-wrapper.properties" 2>/dev/null | head -n 1)"
if [[ -n "$MIN_GRADLE_VERSION" ]]; then
  GRADLE_VERSION="$("${GRADLE[@]}" --version | sed -nE 's/^Gradle ([0-9]+(\.[0-9]+)+).*/\1/p' | head -n 1)"
  [[ -n "$GRADLE_VERSION" ]] || fail "Could not determine Gradle version."
  version_at_least "$MIN_GRADLE_VERSION" "$GRADLE_VERSION" ||
    fail "Gradle $MIN_GRADLE_VERSION or newer is required; found $GRADLE_VERSION."
fi

GRADLE_ARGS=(--no-daemon)
((OFFLINE == 0)) || GRADLE_ARGS+=(--offline)
if [[ "$VARIANT" == "release" && "$CHECK_ONLY" == "0" ]]; then
  [[ -n "${KEYSTORE_PATH:-}" && -f "${KEYSTORE_PATH}" ]] ||
    fail "Release signing requires KEYSTORE_PATH to point to an existing keystore."
  [[ -n "${STORE_PASSWORD:-}" && -n "${KEY_PASSWORD:-}" ]] ||
    fail "Release signing requires STORE_PASSWORD and KEY_PASSWORD in the environment."
  GRADLE_ARGS+=("-PKEYSTORE_PATH=${KEYSTORE_PATH}" "-PKEY_ALIAS=${KEY_ALIAS:-upload}")
elif [[ "$VARIANT" == "release" ]]; then
  GRADLE_ARGS+=("-PKEY_ALIAS=${KEY_ALIAS:-upload}")
elif [[ "$CHECK_ONLY" == "0" && ! -f "$ROOT_DIR/debug.keystore" ]]; then
  command -v keytool >/dev/null 2>&1 || fail "Debug keystore is missing and keytool is unavailable."
  run_step "debug_keystore_generation" keytool -genkeypair -v \
    -keystore "$ROOT_DIR/debug.keystore" \
    -storepass android \
    -alias androiddebugkey \
    -keypass android \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US"
fi

CONFIGURATION="${VARIANT}RuntimeClasspath"
printf '[build-install] Resolving app dependencies (%s)...\n' "$CONFIGURATION"
run_step "dependency_resolution" "${GRADLE[@]}" "${GRADLE_ARGS[@]}" \
  :app:dependencies "--configuration=$CONFIGURATION"

if ((CHECK_ONLY)); then
  printf '[build-install] Dependency resolution completed.\n'
  log_event "runner" "completed" "mode=check-only"
  printf '[build-install] Event log: %s\n' "$LOG_FILE"
  exit 0
fi

if ((RUN_TESTS)); then
  printf '[build-install] Running app unit tests...\n'
  run_step "unit_tests" "${GRADLE[@]}" "${GRADLE_ARGS[@]}" :app:testDebugUnitTest
fi

case "$VARIANT" in
  debug) TASK_VARIANT="Debug" ;;
  release) TASK_VARIANT="Release" ;;
esac
TASK=":app:assemble$TASK_VARIANT"
printf '[build-install] Building %s APK...\n' "$VARIANT"
run_step "apk_build" "${GRADLE[@]}" "${GRADLE_ARGS[@]}" "$TASK"

APK_DIR="$ROOT_DIR/app/build/outputs/apk/$VARIANT"
[[ -d "$APK_DIR" ]] || fail "Gradle completed but APK output directory is missing: $APK_DIR"

APK_ARTIFACTS=()
while IFS= read -r apk; do APK_ARTIFACTS+=("$apk"); done < <(find "$APK_DIR" -maxdepth 1 -type f -name '*.apk' -print | sort)
((${#APK_ARTIFACTS[@]})) || fail "No APK was produced in $APK_DIR."

APKSIGNER=""
if command -v apksigner >/dev/null 2>&1; then
  APKSIGNER="$(command -v apksigner)"
elif [[ -d "$SDK_ROOT/build-tools" ]]; then
  APKSIGNER="$(find "$SDK_ROOT/build-tools" -type f -name apksigner -print 2>/dev/null | sort | tail -n 1)"
fi
[[ -n "$APKSIGNER" && -x "$APKSIGNER" ]] || fail "Android build-tools apksigner is required to verify generated APKs."

apk_sha256() {
  if command -v sha256sum >/dev/null 2>&1; then
    sha256sum "$1" | awk '{print $1}'
  elif command -v shasum >/dev/null 2>&1; then
    shasum -a 256 "$1" | awk '{print $1}'
  else
    fail "sha256sum or shasum is required to fingerprint APKs."
  fi
}

BUILD_SIGNER_SHA256=""
for apk in "${APK_ARTIFACTS[@]}"; do
  [[ -s "$apk" ]] || fail "APK is empty: $apk"
  run_step "apk_signature_verification" "$APKSIGNER" verify --verbose "$apk"
  cert_info="$("$APKSIGNER" verify --print-certs "$apk" 2>&1)" ||
    fail "Could not read the signer certificate for $(basename "$apk")."
  signer_sha256="$(printf '%s\n' "$cert_info" | grep -i 'certificate SHA-256 digest:' | sed 's/.*digest: //' | head -n 1 | tr '[:upper:]' '[:lower:]')"
  [[ "$signer_sha256" =~ ^[[:xdigit:]]{64}$ ]] ||
    fail "Could not extract the signer fingerprint for $(basename "$apk")."
  if [[ -z "$BUILD_SIGNER_SHA256" ]]; then
    BUILD_SIGNER_SHA256="$signer_sha256"
  elif [[ "$signer_sha256" != "$BUILD_SIGNER_SHA256" ]]; then
    fail "APK signer mismatch across outputs; refusing to install an inconsistent build."
  fi
  log_event "apk_fingerprint" "recorded" "apk=$(basename "$apk") sha256=$(apk_sha256 "$apk") signer_sha256=$signer_sha256"
done

select_apk() {
  local apk abi="$TARGET_ABI"

  if [[ "$abi" == "auto" ]]; then
    if [[ "$INSTALL_TARGET" == "adb" ]]; then
      local -a adb_cmd=(adb)
      [[ -z "$DEVICE_SERIAL" ]] || adb_cmd+=(-s "$DEVICE_SERIAL")
      abi="$("${adb_cmd[@]}" shell getprop ro.product.cpu.abi | tr -d '\r')"
      [[ -n "$abi" ]] || fail "Could not read the connected device ABI."
    else
      abi="$(detect_host_abi)"
    fi
  fi

  for apk in "${APK_ARTIFACTS[@]}"; do
    if [[ "$apk" == *"$abi"*.apk ]]; then
      printf '%s\n' "$apk"
      return
    fi
  done

  for apk in "${APK_ARTIFACTS[@]}"; do
    if [[ "$apk" == *universal*.apk ]]; then
      printf '%s\n' "$apk"
      return
    fi
  done

  if [[ "$TARGET_ABI" != "auto" ]]; then
    fail "No APK matches requested ABI '$TARGET_ABI'. Available APKs: ${APK_ARTIFACTS[*]}"
  fi

  printf '%s\n' "${APK_ARTIFACTS[0]}"
}

APK_PATH="$(select_apk)"
APK_SHA256="$(apk_sha256 "$APK_PATH")"
printf '[build-install] Verified APK: %s\n' "$APK_PATH"
printf '[build-install] SHA-256: %s\n' "$APK_SHA256"
printf '[build-install] Shared signer certificate SHA-256: %s\n' "$BUILD_SIGNER_SHA256"

case "$INSTALL_TARGET" in
  adb)
    ONLINE_DEVICES=()
    while IFS= read -r serial; do ONLINE_DEVICES+=("$serial"); done < <(adb devices | awk 'NR > 1 && $2 == "device" {print $1}')
    if [[ -n "$DEVICE_SERIAL" ]]; then
      printf '%s\n' "${ONLINE_DEVICES[@]}" | grep -Fxq "$DEVICE_SERIAL" ||
        fail "Selected adb device '$DEVICE_SERIAL' is not connected and authorized."
    elif ((${#ONLINE_DEVICES[@]} == 0)); then
      fail "No authorized adb device found. Connect one and accept its USB debugging prompt."
    elif ((${#ONLINE_DEVICES[@]} > 1)); then
      fail "Multiple adb devices found; choose one with --device SERIAL."
    else
      DEVICE_SERIAL="${ONLINE_DEVICES[0]}"
    fi
    printf '[build-install] Installing on adb device %s...\n' "$DEVICE_SERIAL"
    run_step "adb_install" adb -s "$DEVICE_SERIAL" install -r -t "$APK_PATH"
    ;;
  termux)
    [[ -n "${TERMUX_VERSION:-}" ]] || fail "--install termux must run from a Termux shell."
    command -v termux-am >/dev/null 2>&1 || fail "termux-am is unavailable; install/update Termux tools or use the Android installer manually."
    [[ -d "$HOME/storage/shared" && -w "$HOME/storage/shared" ]] ||
      fail "Termux shared storage is unavailable. Run termux-setup-storage, grant access, and retry."
    run_step "termux_installer_handoff" bash "$ROOT_DIR/fixsnake-v2.sh" "$APK_PATH"
    ;;
esac

log_event "runner" "completed" "apk_sha256=$APK_SHA256 signer_sha256=$BUILD_SIGNER_SHA256"
printf '[build-install] Event log: %s\n' "$LOG_FILE"
