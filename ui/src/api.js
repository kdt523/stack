// Thin wrapper around the backend API. See README for the full contract.
// Stack values are always strings: JavaScript numbers cannot hold every 64-bit integer.

const BASE = '/api/stack';

async function request(path, options = {}) {
  let res;
  try {
    res = await fetch(BASE + path, options);
  } catch {
    throw new Error('Cannot reach the server. Is the API running?');
  }
  let body = null;
  try {
    body = await res.json();
  } catch {
    // Non-JSON response (e.g. proxy error page); handled below.
  }
  if (!res.ok || body === null) {
    throw new Error(body?.message || `Request failed (HTTP ${res.status})`);
  }
  return body;
}

export function getState() {
  return request('');
}

export function push(value) {
  return request('/push', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ value }),
  });
}

/** Resolves to { popped, state }. */
export function pop() {
  return request('/pop', { method: 'POST' });
}

export function clear() {
  return request('', { method: 'DELETE' });
}
