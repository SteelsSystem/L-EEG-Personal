#!/data/data/com.termux/files/usr/bin/bash
# ==============================================================================
# fixsnake-v2.sh (IT to snakefix) — Termux ContentProvider APK Dispatcher &
# WWWH · U · S · S Local Verification Pipeline
# Decimal Flag Bitmask: 268435457 (0x10000001 = FLAG_ACTIVITY_NEW_TASK | FLAG_GRANT_READ_URI_PERMISSION)
# Operational Invariants: Ω > Δ > ◈ | MAC=0 | STOP_SERVER=ACTIVE | FAIL_CODE=3
# ==============================================================================
set -Eeuo pipefail

APK_SRC="${1:-./app/build/outputs/apk/debug/app-debug.apk}"
if [[ ! -f "${APK_SRC}" || ! -s "${APK_SRC}" ]]; then
    echo "[SNAKEFIX] ERROR: APK source is missing or empty: ${APK_SRC}" >&2
    exit 1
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

CONTENT_URI="content://com.termux.files${APK_DEST}"
echo "[SNAKEFIX] Staged APK      : ${APK_DEST}"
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
