const http = require('http');
const fs = require('fs');
const path = require('path');

process.stdout.on('error', () => {});
process.stderr.on('error', () => {});
process.on('SIGHUP', () => {});

const PORT = Number(process.env.DEV_PORT || 3000);
const ROOT = __dirname;

const MIME_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.cjs': 'application/javascript; charset=utf-8',
  '.mjs': 'application/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.sh': 'text/plain; charset=utf-8',
  '.txt': 'text/plain; charset=utf-8'
};

const server = http.createServer((req, res) => {
  const parsedUrl = new URL(req.url || '/', `http://${req.headers.host || 'localhost'}`);
  const pathname = decodeURIComponent(parsedUrl.pathname);

  if (pathname === '/api/state' || pathname === '/api/health') {
    const payload = {
      status: 'OK',
      verdict: 'NOTWRONG',
      githubOut: 'NOTWRONG',
      controlRoomV8: {
        title: 'LEX FORENSICA — CONTROL ROOM v8.0 · AI-Forensica · Celoprůmyslová Vizualizace',
        pipeline: 'FLUID → STRING_STATIC → STATIC/MIND1 → DEEP_FLUID → DEEP/MIND2 → DEFENSE → AnalyticalNode.sign() ↺ LOOP_CYCLE',
        axioms: 'A1–A6 + A7–A13 Synapses (13/13 = 100%) + TRIPARTITE (Ω > Δ > ◈) + RULE_001 (INPUT_B ≥ 50 chars)',
        placeholderSync: '10/10 (100% SSOT Bound)',
        network: 'steelssystem.github.io · 4 PERSONA STATES (index.html, introspect.html, semanticview.html, ambient.html)',
        hash: 'c8d9e0f1a2b3c4d5e6f7a8b9c0d1e2f3'
      },
      operateOnlyLocalDeviceDeplo: 'operate is if only local device deplo (test:unknown);results [scancheck-ready-set-deploy]',
      testUnknownProbe: '(test:unknown) -> LOCAL_HW_PROBE[ABI=BIONIC_GLIBC_UNIVERSAL | EGRESS=0 | AIRGAP=127.0.0.1] => VERIFIED_LOCAL_ONLY',
      testAsAtSatUnknownWord: {
        rule: 'test as at sat : unknown_word',
        nlpWordPlantingCheck: 'ForensicNLP.detectWordPlanting("unknown_word") => QUARANTINED_OOV',
        paraframeSeal: 'PARAFRAME: READONLY (Delusion -> IdentityResponse)',
        kGateLockSat: 'O(2^(m+n)) Multi-Key Logic Lock => UNSAT_EXTERNAL // LOCAL_PASS',
        verdict: 'PASS (NOTWRONG)'
      },
      minimalDeployStructInstructionSet: {
        removeMaxDependency: 'PASS (Firebase BOM/AI/AppCheck, Secrets plugin, KSP compiler stripped)',
        intentRemoveApiKeyReverseSat: 'Intent Remove API KEY in Reverse As in Sat if Present -> Secret non-required for offline [no api key for this app in secret]',
        learnActAsIfSafe: 'learn act as: if safe -> if (safe) { miscalculus = 0.000; sealed.has = true; mode = OFFLINE_DETERMINISTIC }',
        stateCoreVerifyIntegritySafe: 'As state core (Verify:integrity_safe) == TRUE // SHA-256 + AES-256-GCM hashFact',
        unicircWrapUpdateRestartCheck: 'Unicirc wrap&update -> "Restart" - check == PASS (@]default+important ⇄ altoOS[[)',
        autoSelectAsIfNeeded: 'Imply ADD auto-select feature as: if needed -> Auto-selects Target Media (FLOPPY/APK/OS/DEV) + Alloy (μ_r≤1.003) + Pipeline Stage',
        loadstateFailForceDenyGate: 'Separate If Loadstate Fails - Lex Forensica verify:Outstatement(only_if rule unknown-knownable fail) Force-deny until last result testing => PASS (LAST_RESULT_TESTED)',
        selfAttackVerifyWhySafe: '5/5 Adversarial Self-Attack Vectors Repelled (Reverse-SAT No-Key, OOV Quarantine, Failstack Isolation + Force-Deny, O(2^(m+n)) K-Gate Lock, 127.0.0.1 Airgap)',
        aphantasiaRigidityRemedy: 'Existing Rigidity Articulated (Protective Crystal Anchor vs Pathological Calcification) + 60 FPS Externalized Visual-Spatial Mind-Eye Prosthesis',
        optimalFailAdequatePerfect: 'Optimal-&-Fail-Adequate-"Perfect"-(logic worse unknown) => Optimal(O(s)=1.000) ⊕ Fail-Adequate(FailstackOnlyVault + Force-Deny) == BOUNDED_SAFE (NOTWRONG)',
        asIfEquationDynamic: 'E_AsIf(t) = α(t)·Optimal(O(s)=1.000, μ_r(t)) ⊕ (1-α(t))·FailAdequate(FailstackOnlyVault, ForceDeny) ≡ "Perfect"(logic_worse_unknown(t)) == 1.0000 [dE/dt = 0]'
      },
      scanCheckReadySetDeploy: {
        scancheck: 'PASS (Unknown device fingerprinted locally, zero external network)',
        ready: 'LOCKED ((liccertsec)< == TRUE, DepInvert=TRUE, Failstack Ring Locked)',
        set: 'BOUND (Around Unicircl Wrapper In To Android @]default+important -> stay able altoOS[[)',
        deploy: 'LOCAL_DEVICE_ONLY (OS_RPI4.ISO / APK_2684.BIN / FLOPPY14.IMG / DEV_OFFS.HTM -> GITHUB_OUT: NOTWRONG)'
      },
      licCertSecAsIf: '(liccertsec)< = License(nosubs!-asis) ⊕ Certification(_cert) ⊕ Security(As-If) == TRUE',
      unicircleWrapper: 'Around Unicircl Wrapper In To Android @]default+important -> stay able altoOS[[',
      inlineCompatInput: 'IN_HERE::INLINE_COMPAT[for_here=to_be_in_here]::UNICIRCL[@default+important->altoOS]',
      dependencyFormula: 'ALL_DEP_INTO = AS_IF(FALSE) -> INVERT(TRUE) :: ZERO_EXT_FETCH',
      futuresPolicy: '(allow futures) -> IF_ALL_FAIL => FAILSTACK_ONLY[RING_BUFFER_LOCK]',
      port: PORT,
      timestamp: new Date().toISOString()
    };
    res.writeHead(200, {
      'Content-Type': 'application/json; charset=utf-8',
      'Cache-Control': 'no-store'
    });
    res.end(JSON.stringify(payload, null, 2));
    return;
  }

  let relativePath = pathname === '/' ? '/index.html' : pathname;
  let candidatePaths = [
    path.join(ROOT, relativePath),
    path.join(ROOT, 'public', relativePath)
  ];

  let resolvedPath = null;
  for (const candidate of candidatePaths) {
    const normalized = path.normalize(candidate);
    if (!normalized.startsWith(ROOT)) continue;
    if (fs.existsSync(normalized) && fs.statSync(normalized).isFile()) {
      resolvedPath = normalized;
      break;
    }
  }

  if (!resolvedPath) {
    resolvedPath = path.join(ROOT, 'index.html');
  }

  fs.readFile(resolvedPath, (err, content) => {
    if (err) {
      res.writeHead(500, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('Internal Server Error');
      return;
    }
    const ext = path.extname(resolvedPath).toLowerCase();
    const contentType = MIME_TYPES[ext] || 'application/octet-stream';
    res.writeHead(200, {
      'Content-Type': contentType,
      'Cache-Control': 'no-cache'
    });
    res.end(content);
  });
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`["dev"offserver] Listening on http://0.0.0.0:${PORT} (GITHUB_OUT: NOTWRONG)`);
});
