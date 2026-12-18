# L-EEG-Personal — Shield-Lowstack & Tripartite Authority Wiki

## 1. Structural Framework & Hierarchical Authority (`Ω > Δ > ◈`)

`app/src/main/java/com/example/service/TripartiteAuthorityGate.kt` implements deterministic precedence and fail-closed gating across three authority tiers:

| Authority Tier | Symbol | Domain | Core Operational Principles | Precedence |
| :--- | :---: | :--- | :--- | :--- |
| **TIER 1** | `[Ω]` | **Moral Standard** | Human dignity, informed consent, truth-preservation, identity sovereignty | Highest (`resolvePrecedence` & `evaluate`) |
| **TIER 2** | `[Δ]` | **Press / Media** | Semantic integrity, anti-stigma, patient voice protection | Secondary (overrides `◈`, bounded by `Ω`) |
| **TIER 3** | `[◈]` | **Government / Institutional** | Chronological audit, chain-of-custody, forensic accountability | Tertiary (bounded by `Ω` and `Δ`) |

### Deterministic Pipeline & 4-Phase Deep Intercycle Checks

`TripartiteAuthorityGate.runFourPhaseIntercycle()` executes four structured phases:

1. **THESIS (`IntercyclePhase.THESIS`)**: Establishes `Ω > Δ > ◈` as the invariant precedence order.
2. **ELENCHUS (`IntercyclePhase.ELENCHUS`)**: Evaluates three ordered probing questions:
   - `Q1 (Ω)`: Informed consent, dignity, `RULE_001` (`INPUT_B` present), and absence of `emotions-blockstate-invalid`.
   - `Q2 (Δ)`: Media/semantic framing preserves patient voice without stigma.
   - `Q3 (◈)`: Institutional record chain-of-custody and chronological consistency.
3. **ANTITHESIS (`IntercyclePhase.ANTITHESIS`)**: On any contradiction or counter-claim:
   - If `Ω` is involved, `Ω` prevails (`preserve dignity, consent and identity`).
   - If `Δ` vs `◈` (without `Ω`), `Δ` prevails on meaning while `◈` is retained as an annotated record.
   - If only `◈` fails, `◈` is isolated for audit verification without fabricating a `Δ` override.
4. **SYNTHESIS (`IntercyclePhase.SYNTHESIS`)**:
   - **Static Veto (`staticVetoActive = true`)**: Immediately returns `TripartiteGateAction.FORCE_DENY` at `PipelineStage.DEFENSE`; cannot be bypassed by `LOOP_CYCLE`.
   - **4th-Phase Human Check (`humanCheckApproved = false`)**: Fails closed with `FORCE_DENY` at `PipelineStage.DEFENSE`.
   - **Contradiction Recovery**: Reroutes to `PipelineStage.FLUID` (`REROUTE_TO_FLUID`) up to `MAX_LOOP_CYCLES = 2`, then fails closed with `FORCE_DENY`.
   - **Clean Pass**: Authorizes `PipelineStage.ANALYTICAL_SIGN` (`ALLOW_SIGN`).

---

## 2. Dual-Secured Shield-Lowstack Policy (Local + Optional Online + Intent)

`app/src/main/java/com/example/service/ShieldLowstackPolicy.kt` coordinates three security planes together with `TripartiteAuthorityGate`:

1. **Local Path Plane (`isLocalPathSecured`)**:
   - Rejects empty strings and `..` path traversal.
   - Delegates to `LocalOnlyPathsInterconnectService.isPathStrictlyLocal()` (blocks `http://`, `https://`, `ws://`, `wss://`, `ftp://`, `s3://`, `gs://`; permits local paths such as `$HOME/.core-relay`, `/sdcard/`, `/data/`, `sqlite:///`, `file:///`, `127.0.0.1`).
2. **Optional Online Egress Plane (`isOnlineUrlSecured`)**:
   - Air-gapped by default (`allowOnlineEgress = false`).
   - When explicitly enabled, requires `https://`, no URI userinfo credentials (`user:pass@`), and an allowlisted host (`discoveryprovider.audius.co`).
   - `ProtocolOIntegrityCoreService.executeAudiusKeyless()` falls back to deterministic offline synthesis on error or when egress is disabled.
3. **Inbound Intent Plane (`MainActivity.configureOfflineZeroSecretIntentGuard` & `onNewIntent`)**:
   - Strips known secret keys and dynamically matched keys containing `api_key`, `apikey`, `secret`, `token`, `password`, `auth_header`, or `bearer` on both initial launch and `onNewIntent`.
   - Clears `app_check_debug` shared preferences and `firebase.appcheck.debug.secret`.

---

## 3. Unicircle Lookup & Local Link Index

- **Symbolic Lookup (`UnicirclePressureHintLookup`)**: Maps `1++` locally without altering `magPressure` or issuing network/Bluetooth calls. `UnicirclePressureHintLookupTest` verifies parity with `new Map([['1++', ...]])` in `app/src/main/assets/webgl_stress_tester_glsl_profiler_time_c9677a6f.html`.
- **Runtime Link Index (`app/src/main/assets/local-link-index.js`)**:
  - Records observed `<a href>` links and `MutationObserver` updates into `localStorage` (`local-link-index-v1`, capped at 200 entries).
  - Temporary `blob:` downloads retain only `{ kind: "download", filename }`.
  - Durable links allow only `http:`, `https:`, or `file:///android_asset/` without URI credentials.
  - Provides a UI clear button and status readout without fetching any recorded URL.

---

## 4. Non-Rooted Android & Build/Test Notes

- `app/src/main/`, `scripts/`, and `fixsnake-v2.sh` contain no `su`, Magisk, or root-escalation calls; Termux installation uses standard `content://com.termux.files/...` URI handoff via `termux-am`.
- Kotlin/Gradle unit tests (`TripartiteAuthorityGateTest`, `ShieldLowstackPolicyTest`, `UnicirclePressureHintLookupTest`, `PressureBandChecksTest`) require an installed Android SDK (`ANDROID_SDK_ROOT` with API 36) and Gradle 9.3.1+ to compile and execute.

---

## 5. Bit & SHA-256 Parity Manifest (Verified at `22084c4`)

| File | SHA-256 |
| :--- | :--- |
| `app/src/main/java/com/example/service/TripartiteAuthorityGate.kt` | `8c28659f6cc8fd26da0967a3ee5c0ffc743c4baee13d633bd3bc6e9546b501e8` |
| `app/src/main/java/com/example/service/ShieldLowstackPolicy.kt` | `7687e09263d9d9a05e002b5592e32e3f7baa0267b9e16ebb19b2efe98673b052` |
| `app/src/main/assets/local-link-index.js` | `dbdd068e3b879b0fb40c658a2fb2811067dc9a5d5026ebc57aba1da6fe69b81d` |
| `app/src/main/assets/webgl_stress_tester_glsl_profiler_time_c9677a6f.html` | `e0c2eb855ecd2d91b6ce553ac9fa3a64a72251987a325a71ae9b097c3a3ab56c` |
| `app/src/test/java/com/example/TripartiteAuthorityGateTest.kt` | `75d4b412dd5abf9f00e0a3d5d2dfee87408601c6c7c0b9f68ce59269e5fb550c` |
| `app/src/test/java/com/example/ShieldLowstackPolicyTest.kt` | `a9426f5fa9fbdbdf349863328f72650aaef94da6aa86357f94a9bd98c73c17a1` |
| `app/src/test/java/com/example/UnicirclePressureHintLookupTest.kt` | `0c157da084a25a90d58f18d8b2860e791e7cc5681722c684fc827954d9b0cd8a` |

- **Bit-Parity Assertions**:
  - `UnicirclePressureHintLookup.DEFAULT_SYMBOL` (`1++`) and `DEFAULT_HINT` match `pressureHintCatalog` in `webgl_stress_tester_glsl_profiler_time_c9677a6f.html:998`.
  - `TripartiteAuthorityGate.runFourPhaseIntercycle` enforces `[4/4]` phase completion (`THESIS`, `ELENCHUS`, `ANTITHESIS`, `SYNTHESIS`), `MAX_LOOP_CYCLES = 2`, `humanCheckApproved`, and `staticVetoActive`.
  - `ShieldLowstackPolicy.evaluateDualSecured` enforces `localPathAllowed && onlineOk && forbiddenKeys.isEmpty() && gateAllowed` and computes fail-closed `LogicGrant` capabilities (`PRESSURE_HINT_READ`, `LOCAL_PATH_ACCESS`, `ALLOWLISTED_ONLINE_EGRESS`, `ANALYTICAL_SIGN`), including PR #10's `Retro 7 Hunt` (`A7:;retro axiom`) hint.
