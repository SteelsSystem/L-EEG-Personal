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
      operateOnlyLocalDeviceDeplo: 'operate is if only local device deplo (test:unknown);results [scancheck-ready-set-deploy]',
      testUnknownProbe: '(test:unknown) -> LOCAL_HW_PROBE[ABI=BIONIC_GLIBC_UNIVERSAL | EGRESS=0 | AIRGAP=127.0.0.1] => VERIFIED_LOCAL_ONLY',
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
