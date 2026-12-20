const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
let accessToken = localStorage.getItem('vivdb_access_token');

export function setAccessToken(token) {
  accessToken = token || null;
  if (accessToken) localStorage.setItem('vivdb_access_token', accessToken);
  else localStorage.removeItem('vivdb_access_token');
}

export function getAccessToken() { return accessToken; }

async function refreshAccessToken() {
  const response = await fetch(`${API_BASE_URL}/api/auth/refresh`, {
    method: 'POST',
    credentials: 'include',
  });
  if (!response.ok) return false;
  const data = await response.json();
  setAccessToken(data.accessToken);
  return true;
}

export async function apiFetch(path, options = {}, canRefresh = true) {
  const headers = new Headers(options.headers || {});
  if (options.body && !headers.has('Content-Type')) headers.set('Content-Type', 'application/json');
  if (accessToken) headers.set('Authorization', `Bearer ${accessToken}`);

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers,
    credentials: 'include',
  });

  if (response.status === 401 && canRefresh && !path.startsWith('/api/auth/')) {
    if (await refreshAccessToken()) return apiFetch(path, options, false);
    setAccessToken(null);
  }
  return response;
}
