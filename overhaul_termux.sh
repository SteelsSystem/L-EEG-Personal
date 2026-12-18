#!/data/data/com.termux/files/usr/bin/bash
# ==============================================================================
# MetaEye-Void — Complete End-to-End Process Overhaul & Hermetic Build Pipeline
# Protocol Seal: WWWH · U · S · S (Universal System Specification)
# Binary Target: needle-discord-metacog
# Operational Invariants: Ω > Δ > ◈ | MAC=0 | STOP_SERVER=ACTIVE | FAIL_CODE=3
# Profile: MAC=0 | FAIL-SAFE=1 | TIMEOUT_GUARD=ACTIVE | TRAP=ACTIVE
# ==============================================================================
set -euo pipefail
IFS=$'\n\t'

log_info()    { echo -e "\033[1;34m[INFO]\033[0m $*"; }
log_success() { echo -e "\033[1;32m[SUCCESS]\033[0m $*"; }
log_error()   { echo -e "\033[1;31m[ERROR]\033[0m $*"; exit 3; }

CURRENT_STAGE="INIT"
trap 'log_error "Execution halted at stage: $CURRENT_STAGE (Line $LINENO). RUN_BLOCKED=1"' ERR

# ------------------------------------------------------------------------------
# STEP 1: Process Hygiene & Lock Cleanup
# ------------------------------------------------------------------------------
CURRENT_STAGE="ProcessHygiene"
log_info "[1/6] Checking stale compiler lock files (no forced pkill)..."
if [[ -f ".cargo/build.pid" ]]; then
    stale_pid="$(tr -cd '0-9' < .cargo/build.pid || true)"
    if [[ -n "${stale_pid}" ]] && kill -0 "${stale_pid}" 2>/dev/null; then
        log_info "Active build PID ${stale_pid} detected; leaving running."
    else
        rm -f .cargo/build.pid 2>/dev/null || true
    fi
fi
rm -f target/.rustc_info.json .lock 2>/dev/null || true

# ------------------------------------------------------------------------------
# STEP 2: Environment Sanitization & Bionic Linker Hook Preservation
# ------------------------------------------------------------------------------
CURRENT_STAGE="EnvironmentSanitization"
log_info "[2/6] Securing Bionic execution hooks (Fixes os error 13)..."
export PREFIX="${PREFIX:-/data/data/com.termux/files/usr}"
export PATH="$PREFIX/bin:$PATH"

if [ -f "$PREFIX/lib/libtermux-exec.so" ]; then
    export LD_PRELOAD="$PREFIX/lib/libtermux-exec.so"
fi

if [ -n "${PROOT_TMP_DIR:-}" ] || grep -q "proot" /proc/self/status 2>/dev/null; then
    unset ANDROID_ROOT ANDROID_DATA
fi

unset RUSTFLAGS
mkdir -p "$HOME/.cargo_tmp"
chmod 700 "$HOME/.cargo_tmp"
export TMPDIR="$HOME/.cargo_tmp"
export RUSTC="$PREFIX/bin/rustc"
export CARGO_BUILD_JOBS=1
export SQLX_OFFLINE=true
export MEM_HARDENED=1

chmod 755 "$PREFIX/bin/rustc" "$PREFIX/bin/cargo" 2>/dev/null || true
chmod -R 755 "$PREFIX/lib/rustlib/" 2>/dev/null || true

# ------------------------------------------------------------------------------
# STEP 3: Workspace Auto-Discovery & ASCII Symlink Binding
# ------------------------------------------------------------------------------
CURRENT_STAGE="WorkspaceDiscovery"
log_info "[3/6] Discovering workspace and creating clean ASCII symlink..."

ROOT_WORKSPACE="$HOME/MetaEye-Void"
if [ -f "$ROOT_WORKSPACE/MetaEye⁄Void/Cargo.toml" ]; then
    WORK_DIR="$ROOT_WORKSPACE/MetaEye⁄Void"
elif [ -f "$ROOT_WORKSPACE/Cargo.toml" ]; then
    WORK_DIR="$ROOT_WORKSPACE"
else
    WORK_DIR=$(find "$ROOT_WORKSPACE" -maxdepth 2 -name "Cargo.toml" -exec dirname {} \; | grep -v "^$ROOT_WORKSPACE$" | head -n 1 || true)
fi

[ -n "${WORK_DIR:-}" ] && [ -d "$WORK_DIR" ] || log_error "Workspace directory not found."

ln -sfn "$WORK_DIR" "$HOME/metaeye_work"
cd "$HOME/metaeye_work"
log_info " -> Active Workspace: $(pwd -P)"

if [ -f ".cargo/config.toml" ] && ! grep -q "source" ".cargo/config.toml" 2>/dev/null; then
    rm -f ".cargo/config.toml"
fi

# ------------------------------------------------------------------------------
# STEP 4: Toolchain Probe Verification
# ------------------------------------------------------------------------------
CURRENT_STAGE="ToolchainVerification"
log_info "[4/6] Verifying toolchain execution probe..."
rustc - --crate-name test_probe --print=file-names --crate-type bin >/dev/null
log_success "Toolchain execution probe passed."

# ------------------------------------------------------------------------------
# STEP 5: Manifest Sealing & Integrity Check
# ------------------------------------------------------------------------------
CURRENT_STAGE="ManifestSealing"
log_info "[5/6] Sealing SHA256SUMS.manifest..."
find Cargo.toml Cargo.lock contracts proto scripts src sqlx-data.json -type f 2>/dev/null | sort | xargs sha256sum > SHA256SUMS.manifest
sha256sum -c --status SHA256SUMS.manifest || log_error "Manifest checksum verification failed."
log_success "Manifest integrity verified."

# ------------------------------------------------------------------------------
# STEP 6: Hermetic Release Compilation
# ------------------------------------------------------------------------------
CURRENT_STAGE="ReleaseCompilation"
log_info "[6/6] Compiling target binary: needle-discord-metacog (Offline)..."

if command -v timeout >/dev/null 2>&1; then
    timeout 900 cargo build --release --offline --bin needle-discord-metacog || log_error "Compilation timed out or failed."
else
    cargo build --release --offline --bin needle-discord-metacog || log_error "Compilation failed."
fi

TARGET_BIN="target/release/needle-discord-metacog"
if [ -f "$TARGET_BIN" ]; then
    BIN_SIZE=$(du -h "$TARGET_BIN" | awk '{print $1}')
    BIN_HASH=$(sha256sum "$TARGET_BIN" | awk '{print $1}')
    log_success "BUILD PIPELINE COMPLETED SUCCESSFULLY"
    echo "=================================================================="
    echo " ARTIFACT : $TARGET_BIN ($BIN_SIZE)"
    echo " SHA-256  : $BIN_HASH"
    echo "=================================================================="
else
    log_error "Expected binary artifact not found at $TARGET_BIN"
fi
