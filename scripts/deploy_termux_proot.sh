#!/usr/bin/env bash
# Start/stop/status for the local ODM server (server.cjs) on Termux (native) or a proot distro.
# Binds 127.0.0.1:${ODM_PORT:-8420} only. Reports ready only after /api/health answers.
# Usage: scripts/deploy_termux_proot.sh [start|stop|status|env]   (default: start)
set -Eeuo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd -P)"
PORT="${ODM_PORT:-8420}"
HOST="127.0.0.1"
RUN_DIR="${ODM_STATE_DIR:-$ROOT_DIR/.odm_runtime}"
PID_FILE="$RUN_DIR/server.pid"
LOG_FILE="$RUN_DIR/server.log"

detect_env() {
  if [[ -n "${TERMUX_VERSION:-}" && -d /system/bin ]]; then
    echo "termux-native"
  elif grep -qi 'proot' "/proc/self/status" 2>/dev/null || [[ -n "${PROOT_TMP_DIR:-}" ]] || \
       grep -q 'TracerPid:[[:space:]]*[1-9]' /proc/self/status 2>/dev/null; then
    echo "proot"
  elif [[ -d /data/data/com.termux ]]; then
    echo "termux-native"
  else
    echo "other"
  fi
}

ENV_KIND="$(detect_env)"

sanitize_env() {
  export NEEDLE_TELEMETRY=0 DO_NOT_TRACK=1
  case "$ENV_KIND" in
    termux-native)
      export PREFIX="${PREFIX:-/data/data/com.termux/files/usr}"
      export PATH="$PREFIX/bin:$PATH"
      ;;
    proot)
      # Android's bionic paths confuse glibc userland inside proot.
      unset ANDROID_ROOT ANDROID_DATA
      ;;
  esac
}

is_running() {
  [[ -f "$PID_FILE" ]] || return 1
  local pid
  pid="$(cat "$PID_FILE")"
  [[ "$pid" =~ ^[0-9]+$ ]] && kill -0 "$pid" 2>/dev/null
}

health() {
  if command -v curl >/dev/null 2>&1; then
    curl -fsS --max-time 2 "http://$HOST:$PORT/api/health"
  else
    node -e 'require("http").get({host:process.argv[1],port:process.argv[2],path:"/api/health",timeout:2000},r=>{let b="";r.on("data",d=>b+=d);r.on("end",()=>{process.stdout.write(b);process.exit(r.statusCode===200?0:1)})}).on("error",()=>process.exit(1))' "$HOST" "$PORT"
  fi
}

cmd_start() {
  command -v node >/dev/null 2>&1 || { echo "[deploy] ERROR: node is required (pkg/apt install nodejs)" >&2; exit 1; }
  [[ "$PORT" =~ ^[0-9]+$ ]] || { echo "[deploy] ERROR: invalid ODM_PORT" >&2; exit 1; }
  mkdir -p "$RUN_DIR"
  if is_running; then
    echo "[deploy] already running (pid $(cat "$PID_FILE"))"
  else
    sanitize_env
    ODM_HOST="$HOST" ODM_PORT="$PORT" ODM_STATE_DIR="$RUN_DIR" \
      nohup node "$ROOT_DIR/server.cjs" >"$LOG_FILE" 2>&1 </dev/null &
    echo $! >"$PID_FILE"
  fi
  local i
  for i in 1 2 3 4 5 6 7 8 9 10; do
    if health >/dev/null 2>&1; then
      echo "[deploy] env=$ENV_KIND ready: http://$HOST:$PORT (pid $(cat "$PID_FILE")); health verified"
      return 0
    fi
    is_running || break
    sleep 0.5
  done
  echo "[deploy] ERROR: server did not become healthy; see $LOG_FILE" >&2
  tail -n 20 "$LOG_FILE" >&2 || true
  rm -f "$PID_FILE"
  exit 1
}

cmd_stop() {
  if is_running; then
    kill "$(cat "$PID_FILE")"
    rm -f "$PID_FILE"
    echo "[deploy] stopped"
  else
    rm -f "$PID_FILE"
    echo "[deploy] not running"
  fi
}

cmd_status() {
  if is_running && health; then
    echo
    echo "[deploy] RUNNING env=$ENV_KIND http://$HOST:$PORT"
  else
    echo "[deploy] NOT RUNNING env=$ENV_KIND"
    exit 1
  fi
}

case "${1:-start}" in
  start) cmd_start ;;
  stop) cmd_stop ;;
  status) cmd_status ;;
  env) echo "$ENV_KIND" ;;
  *) echo "usage: $0 [start|stop|status|env]" >&2; exit 2 ;;
esac
