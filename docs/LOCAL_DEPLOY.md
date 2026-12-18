# Local Deploy — Definition

"Local deploy" means running the project **only on devices you control, with no cloud dependency and no exposure beyond loopback** unless you explicitly opt in. It has three independent parts.

| Part | What is deployed | Where | Network |
| :--- | :--- | :--- | :--- |
| 1. ODM server | `server.cjs` (static `index.html` + `public/`, `/api/health`, `/api/state`) | Termux, proot or Linux | `127.0.0.1:8420`, no outbound |
| 2. Android app | Debug/release APK (`com.aistudio.sy4eeg.vqkxmr`) | Android 7.0+ (API 24+), targets API 36 | None (no `INTERNET` permission) |
| 3. Optional bridges | Telegram bot (`tg_bridge.cjs`, if merged) | Same host as part 1 | Outbound HTTPS only, opt-in |

## Prerequisites

- Part 1: Node.js 18+ (`pkg install nodejs` in Termux, `apt install nodejs` in proot). Optional: `curl`.
- Part 2: JDK 17+, Gradle 9.3.1 (wrapper), Android SDK API 36 and build-tools, Google Maven access for the first build.
- Secrets (signing keys, bot token) come from environment variables only and are never committed.

## Deploy steps

### 1. ODM server

```bash
bash scripts/deploy_termux_proot.sh start     # detects Termux vs proot; ready only after /api/health answers
bash scripts/deploy_termux_proot.sh status
bash scripts/deploy_termux_proot.sh stop
./odm_stack_ctl.sh PREFLIGHT                  # creates .odm_runtime so /api/state has real data
```

Defaults: host `127.0.0.1`, port `8420` (`ODM_PORT`). A non-loopback `ODM_HOST` is refused unless `ODM_ALLOW_LAN=1`; do not set it for a normal deploy.

### 2. Android app

```bash
bash scripts/verify_and_package.sh --android   # checks + unit tests
bash scripts/build_install.sh --tests          # builds debug APK, verifies signer/SHA-256
bash scripts/build_install.sh --install adb    # or: --install termux
```

Release: provide `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD` in the environment, then `--variant release`.

### 3. Serving `www/` (optional)

Link the checkout instead of copying it, and expose only what is needed:

```bash
ln -s ~/projects/L-EEG-Personal ~/steels-server/www/L-EEG-Personal
```

If another web server fronts this path, serve only `index.html` and `public/`; deny dotfiles and everything else (scripts, `.git`, `.odm_runtime`). Use a TLS reverse proxy for any non-local access.

## Acceptance checks (a deploy is "done" only when all pass)

1. `curl -fsS http://127.0.0.1:8420/api/health` returns `"status": "ok"`.
2. `ss -ltn | grep 8420` shows `127.0.0.1:8420`, not `0.0.0.0`.
3. `curl -s -o /dev/null -w '%{http_code}' http://127.0.0.1:8420/server.cjs` returns `404`.
4. `./odm_stack_ctl.sh TEST` prints `TEST_CONTRACT=PASS`; `./odm_stack_ctl.sh RUN uname` is blocked while the gate is `OFF`.
5. `bash scripts/verify_and_package.sh` passes.
6. APK: `build_install.sh` reports a verified signature and SHA-256; install succeeds on the target device.

## Out of scope / not guaranteed

- The ODM command wrapper only simulates outside Termux (`executed:false`).
- Rust components named in `README.MD` (`needle-discord-metacog`, Cilium policy) are not in this repository and are not deployed by these steps.
- Android installability on a real device is not verified until step 6 is run on that device.
