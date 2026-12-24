(function () {
  'use strict';

  const STORAGE_KEY = 'local-link-index-v1';
  const MAX_ENTRIES = 200;

  function createLinkIndex(storage, baseUrl, report, schedule, cancel) {
    let entries;
    let timer = null;
    let dirty = false;
    let available = true;

    function status(message) {
      report(message);
    }

    try {
      const saved = storage.getItem(STORAGE_KEY);
      entries = saved === null ? [] : JSON.parse(saved);
      if (!Array.isArray(entries) || entries.length > MAX_ENTRIES ||
          entries.some((entry) => !entry || typeof entry !== 'object' ||
            (entry.kind === 'download'
              ? typeof entry.filename !== 'string'
              : entry.kind !== 'link' || typeof entry.url !== 'string' || typeof entry.text !== 'string'))) {
        throw new Error('Invalid link index');
      }
    } catch (error) {
      available = false;
      entries = [];
      status('Local link index unavailable; existing data was not changed.');
    }

    function flush() {
      timer = null;
      if (!available || !dirty) return;
      try {
        storage.setItem(STORAGE_KEY, JSON.stringify(entries));
        dirty = false;
        status(`Local link index: ${entries.length} entries.`);
      } catch (error) {
        status('Could not save local link metadata.');
      }
    }

    function add(href, filename, text) {
      if (!available || typeof href !== 'string' || href.length > 4096) return;
      let url;
      try {
        url = new URL(href, baseUrl);
      } catch (error) {
        return;
      }

      let entry;
      if (url.protocol === 'blob:') {
        if (!filename) return;
        entry = { kind: 'download', filename: filename.slice(0, 256) };
      } else {
        if (!['http:', 'https:', 'file:'].includes(url.protocol) || url.username || url.password) return;
        if (url.protocol === 'file:' && !url.pathname.startsWith('/android_asset/')) return;
        entry = { kind: 'link', url: url.href, text: (text || '').trim().slice(0, 256) };
      }

      const key = entry.kind === 'download' ? entry.filename : entry.url;
      const existing = entries.findIndex((item) =>
        item.kind === entry.kind && (item.kind === 'download' ? item.filename : item.url) === key);
      if (existing >= 0) {
        if (JSON.stringify(entries[existing]) === JSON.stringify(entry)) return;
        entries[existing] = entry;
      } else {
        if (entries.length >= MAX_ENTRIES) {
          status('Local link index is full; clear it to record more links.');
          return;
        }
        entries.push(entry);
      }
      dirty = true;
      if (timer === null) timer = schedule(flush, 100);
    }

    function clear() {
      if (timer !== null) cancel(timer);
      timer = null;
      try {
        storage.removeItem(STORAGE_KEY);
        entries = [];
        dirty = false;
        available = true;
        status('Local link index cleared.');
      } catch (error) {
        status('Could not clear local link metadata.');
      }
    }

    if (available) status(`Local link index: ${entries.length} entries.`);
    return { add, clear, flush };
  }

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = { createLinkIndex, STORAGE_KEY };
  }

  if (typeof document === 'undefined') return;

  const statusElement = document.getElementById('local-link-index-status');
  const clearButton = document.getElementById('local-link-index-clear');
  let storage;
  try {
    storage = window.localStorage;
  } catch (error) {
    statusElement.textContent = 'Local link index unavailable; storage access was denied.';
    clearButton.disabled = true;
    return;
  }
  const index = createLinkIndex(
    storage, document.baseURI, (message) => { statusElement.textContent = message; },
    window.setTimeout.bind(window), window.clearTimeout.bind(window)
  );
  const record = (anchor) => {
    const href = anchor.getAttribute('href');
    if (href !== null) index.add(href, anchor.getAttribute('download'), anchor.textContent);
  };
  const scan = (node) => {
    if (node.nodeType !== 1) return;
    if (node.matches('a[href]')) record(node);
    node.querySelectorAll('a[href]').forEach(record);
  };
  document.querySelectorAll('a[href]').forEach(record);
  document.addEventListener('click', (event) => {
    const anchor = event.target.closest && event.target.closest('a[href]');
    if (anchor) record(anchor);
  }, true);
  new MutationObserver((mutations) => {
    mutations.forEach((mutation) => {
      if (mutation.type === 'attributes') scan(mutation.target);
      else mutation.addedNodes.forEach(scan);
    });
  }).observe(document.documentElement, {
    subtree: true, childList: true, attributes: true, attributeFilter: ['href', 'download']
  });
  clearButton.addEventListener('click', () => index.clear());
  window.addEventListener('pagehide', () => index.flush());
})();
