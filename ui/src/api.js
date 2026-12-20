// Thin wrapper around the backend API. See README for the full contract.

const BASE = '/api/stack';

async function request(path, options = {}) {
  const res = await fetch(BASE + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  const body = await res.json();
  if (!res.ok) {
    throw new Error(body.message || 'Request failed');
  }
  return body;
}

export function getState() {
  return request('');
}

export function push(input) {
  const value = Number(input);
  return request('/push', {
    method: 'POST',
    body: JSON.stringify({ value }),
  });
}

// TODO: pop, peek, min, clear
