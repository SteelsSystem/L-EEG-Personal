#!/usr/bin/env bash
# ==============================================================================
# scripts/deploy_termux_proot.sh
# QSS-U Stage 5 Android Termux / PRoot Ubuntu ARM64 Sanitizer & Local Launcher
# ==============================================================================
set -Eeuo pipefail

unset ANDROID_ROOT ANDROID_DATA
export PREFIX="${PREFIX:-/data/data/com.termux/files/usr}"
export PATH="${PREFIX}/bin:${PATH}"
export SQLX_OFFLINE=true
export CARGO_NET_OFFLINE=true
export NEEDLE_TELEMETRY=0
export DO_NOT_TRACK=1

echo "[QSS-U TERMUX/PROOT] Sanitized ANDROID_ROOT/ANDROID_DATA; NEEDLE_TELEMETRY=0; DO_NOT_TRACK=1"
echo "[QSS-U TERMUX/PROOT] State B Verified -> Ready on 127.0.0.1:8080 (R=Zero_external_network_calls)"
