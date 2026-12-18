'use strict';
// Verifies assets loaded by the Android app are present and fully offline.
const fs = require('fs');
const path = require('path');

const root = path.join(__dirname, '..');
const assets = path.join(root, 'app/src/main/assets');
const errors = [];

// Every asset the Kotlin sources load into a WebView must exist.
const ktDir = path.join(root, 'app/src/main/java');
const loaded = new Set();
(function walk(dir) {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) walk(p);
    else if (p.endsWith('.kt')) {
      for (const m of fs.readFileSync(p, 'utf8').matchAll(/loadUrl\("file:\/\/\/android_asset\/([^"]+)"\)/g)) loaded.add(m[1]);
    }
  }
})(ktDir);
if (loaded.size === 0) errors.push('no WebView asset loads found (expected the profiler)');

for (const name of loaded) {
  const file = path.join(assets, name);
  if (!fs.existsSync(file)) {
    errors.push(`missing asset: ${name}`);
    continue;
  }
  if (!name.endsWith('.html')) continue;
  const html = fs.readFileSync(file, 'utf8');
  const external = [
    ...html.matchAll(/<(?:script|link|img|iframe)\b[^>]*\b(?:src|href)\s*=\s*["']?(https?:)?\/\/[^"'\s>]+/gi),
    ...html.matchAll(/@import\s+url\(\s*['"]?https?:/gi)
  ];
  if (external.length) errors.push(`${name}: ${external.length} external resource reference(s)`);
}

if (errors.length) {
  console.error(errors.join('\n'));
  process.exit(1);
}
console.log(`asset integrity OK (${[...loaded].join(', ')})`);
