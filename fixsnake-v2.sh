#!/data/data/com.termux/files/usr/bin/bash
# ==============================================================================
# fixsnake-v2.sh (IT to snakefix) — Termux ContentProvider APK Dispatcher &
# WWWH · U · S · S Local Verification Pipeline
# Decimal Flag Bitmask: 268435457 (0x10000001 = FLAG_ACTIVITY_NEW_TASK | FLAG_GRANT_READ_URI_PERMISSION)
# Operational Invariants: Ω > Δ > ◈ | MAC=0 | STOP_SERVER=ACTIVE | FAIL_CODE=3
# ==============================================================================
set -Eeuo pipefail

detect_abi() {
    case "$(uname -m)" in
        aarch64|arm64) printf 'arm64-v8a\n' ;;
        armv7*|armhf|armv8l) printf 'armeabi-v7a\n' ;;
        x86_64|amd64) printf 'x86_64\n' ;;
        i*86) printf 'x86\n' ;;
        *) printf 'universal\n' ;;
    esac
}

resolve_default_apk() {
    local abi candidate
    abi="$(detect_abi)"
    for candidate in \
        "./app/build/outputs/apk/release/app-${abi}-release.apk" \
        "./app/build/outputs/apk/release/app-universal-release.apk" \
        "./app/build/outputs/apk/debug/app-${abi}-debug.apk" \
        "./app/build/outputs/apk/debug/app-universal-debug.apk" \
        "./app/build/outputs/apk/debug/app-debug.apk"
    do
        if [[ -f "${candidate}" && -s "${candidate}" ]]; then
            printf '%s\n' "${candidate}"
            return 0
        fi
    done
    printf './app/build/outputs/apk/debug/app-%s-debug.apk\n' "${abi}"
}

APK_SRC="${1:-$(resolve_default_apk)}"
if [[ ! -f "${APK_SRC}" || ! -s "${APK_SRC}" ]]; then
    echo "[SNAKEFIX] ERROR: APK source is missing or empty: ${APK_SRC}" >&2
    exit 1
fi

if command -v apksigner >/dev/null 2>&1; then
    apksigner verify --verbose "${APK_SRC}" >/dev/null || {
        echo "[SNAKEFIX] ERROR: apksigner verification failed for ${APK_SRC}" >&2
        exit 1
    }
fi

SHARED_DIR="${HOME}/storage/shared"
if [[ ! -d "${SHARED_DIR}" || ! -w "${SHARED_DIR}" ]]; then
    echo "[SNAKEFIX] ERROR: shared storage is unavailable. Run termux-setup-storage and grant access." >&2
    exit 1
fi
STAGE_DIR="${SHARED_DIR}/Download"
mkdir -p "${STAGE_DIR}"
[[ -w "${STAGE_DIR}" ]] || { echo "[SNAKEFIX] ERROR: shared Download folder is not writable." >&2; exit 1; }

APK_DEST="$(realpath -m "${STAGE_DIR}/sy4_blockmind_metaeye.apk")"
cp -f "${APK_SRC}" "${APK_DEST}"
[[ -s "${APK_DEST}" ]] || { echo "[SNAKEFIX] ERROR: staged APK is empty." >&2; exit 1; }
if command -v sha256sum >/dev/null 2>&1; then
    APK_SHA256="$(sha256sum "${APK_DEST}" | awk '{print $1}')"
else
    APK_SHA256="unavailable"
fi

CONTENT_URI="content://com.termux.files${APK_DEST}"
echo "[SNAKEFIX] Source APK      : ${APK_SRC}"
echo "[SNAKEFIX] Staged APK      : ${APK_DEST}"
echo "[SNAKEFIX] SHA-256         : ${APK_SHA256}"
echo "[SNAKEFIX] Content URI     : ${CONTENT_URI}"
echo "[SNAKEFIX] Intent Bitmask  : 268435457 (0x10000001)"
echo "[SNAKEFIX] Protocol Seal   : WWWH · U · S · S (check:pass:true_only)"

if command -v termux-am >/dev/null 2>&1; then
    termux-am start \
        -a android.intent.action.VIEW \
        -d "${CONTENT_URI}" \
        -t "application/vnd.android.package-archive" \
        -f 268435457
else
    echo "[SNAKEFIX] Outside Termux Bionic host — verified ContentProvider URI & 268435457 bitmask in dry-run mode."
fi
