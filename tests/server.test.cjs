'use strict';
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('fs');
const os = require('os');
const path = require('path');
const http = require('http');
const { createServer, resolveHost, resolvePort, DEFAULT_PORT } = require('../server.cjs');

function get(port, reqPath, method = 'GET') {
  return new Promise((resolve, reject) => {
    // path passed verbatim so traversal strings are not normalised by the client
    const req = http.request({ host: '127.0.0.1', port, path: reqPath, method }, (res) => {
      let body = '';
      res.on('data', (d) => (body += d));
      res.on('end', () => resolve({ status: res.statusCode, headers: res.headers, body }));
    });
    req.on('error', reject);
    req.end();
  });
}

async function withServer(stateDir, fn) {
  const server = createServer({ stateDir });
  await new Promise((r) => server.listen(0, '127.0.0.1', r));
  try {
    await fn(server.address().port, server);
  } finally {
    await new Promise((r) => server.close(r));
  }
}

function makeState(gate, report) {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'odm-'));
  if (gate !== undefined) fs.writeFileSync(path.join(dir, 'gate_status'), gate);
  if (report !== undefined) fs.writeFileSync(path.join(dir, 'odm_preflight_report.json'), report);
  return dir;
}

const GOOD_REPORT = JSON.stringify({ schema: 'STEELS-ODM-TOPOLOGY-v1', domains: [{ id: 'DOM-01' }] });

test('defaults: port 8420, loopback host, LAN needs explicit opt-in', () => {
  assert.equal(DEFAULT_PORT, 8420);
  assert.equal(resolvePort({}), 8420);
  assert.equal(resolveHost({}), '127.0.0.1');
  assert.throws(() => resolveHost({ ODM_HOST: '0.0.0.0' }));
  assert.equal(resolveHost({ ODM_HOST: '0.0.0.0', ODM_ALLOW_LAN: '1' }), '0.0.0.0');
  assert.throws(() => resolvePort({ ODM_PORT: '99999' }));
});

test('/api/state returns 503 and no fabricated data when runtime is missing', async () => {
  await withServer(makeState(), async (port) => {
    const r = await get(port, '/api/state');
    assert.equal(r.status, 503);
    const j = JSON.parse(r.body);
    assert.equal(j.available, false);
    assert.equal(j.report, undefined);
  });
});

test('/api/state reflects real gate and report; rejects invalid values', async () => {
  await withServer(makeState('ON\n', GOOD_REPORT), async (port) => {
    const r = await get(port, '/api/state?q=hello');
    assert.equal(r.status, 200);
    const j = JSON.parse(r.body);
    assert.equal(j.gateStatus, 'ON');
    assert.equal(j.query, 'hello');
    assert.equal(j.report.domains[0].id, 'DOM-01');
    assert.equal((await get(port, '/api/state?q=' + 'a'.repeat(201))).status, 400);
    assert.equal((await get(port, '/api/state?q=a%00b')).status, 400);
  });
  await withServer(makeState('MAYBE', GOOD_REPORT), async (port) => {
    assert.equal((await get(port, '/api/state')).status, 503);
  });
  await withServer(makeState('OFF', '{"schema":"other"}'), async (port) => {
    assert.equal((await get(port, '/api/state')).status, 503);
  });
});

test('/api/health reports real ODM runtime checks', async () => {
  await withServer(makeState(), async (port) => {
    const r = await get(port, '/api/health');
    const j = JSON.parse(r.body);
    assert.equal(r.status, 503);
    assert.equal(j.status, 'unhealthy');
    assert.equal(j.checks.odmGate, 'gate_status_missing');
    assert.equal(j.checks.odmPreflightReport, 'preflight_report_missing');
  });
  await withServer(makeState('OFF', GOOD_REPORT), async (port) => {
    const r = await get(port, '/api/health');
    const j = JSON.parse(r.body);
    assert.equal(r.status, 200);
    assert.equal(j.status, 'ok');
    assert.equal(j.checks.odmGate, 'OFF');
    assert.equal(j.checks.odmPreflightReport, 'ok');
  });
});

test('/api/health stays unready when runtime gate or report is invalid', async () => {
  for (const stateDir of [makeState('MAYBE', GOOD_REPORT), makeState('OFF', '{"schema":"other"}')]) {
    await withServer(stateDir, async (port) => {
      const r = await get(port, '/api/health');
      assert.equal(r.status, 503);
      assert.equal(JSON.parse(r.body).status, 'unhealthy');
    });
  }
});

test('static serving blocks traversal, dotfiles, sibling-prefix and non-GET', async () => {
  await withServer(makeState(), async (port) => {
    const index = await get(port, '/');
    assert.equal(index.status, 200);
    assert.match(index.headers['content-type'], /^text\/html/);
    assert.match(index.body, /<!doctype html>/i);
    for (const p of [
      '/../server.cjs',
      '/%2e%2e/server.cjs',
      '/..%2fserver.cjs',
      '/public/../../etc/passwd',
      '/.odm_runtime/gate_status',
      '/server.cjs',
      '/odm_stack_ctl.sh',
      '/%00',
      '/%E0%A4%A',
      '/a%5Cb'
    ]) {
      const r = await get(port, p);
      // The URL parser may collapse '..' into an extension-less route, which falls back to index.html.
      assert.ok(
        [400, 404].includes(r.status) || (r.status === 200 && r.body === index.body),
        `${p} -> ${r.status}`
      );
      assert.ok(!r.body.includes('require('), `${p} leaked source`);
    }
    assert.equal((await get(port, '/', 'POST')).status, 405);
  });
});
