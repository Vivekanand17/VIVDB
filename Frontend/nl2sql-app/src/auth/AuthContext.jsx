import { createContext, useContext, useEffect, useState } from 'react';
import { apiFetch, setAccessToken } from '../api/client';
import { bindPageState, clearAllPageState } from '../state/pageState';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadUser = async () => {
    try {
      const response = await apiFetch('/api/auth/me');
      if (response.ok) {
        const current = await response.json();
        bindPageState(current.id);
        setUser(current);
      }
      else setUser(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadUser(); }, []);

  const authenticate = async (path, payload) => {
    const response = await apiFetch(path, {
      method: 'POST',
      body: JSON.stringify(payload),
    }, false);
    const contentType = response.headers.get('content-type') || '';
    const data = contentType.includes('application/json')
      ? await response.json().catch(() => ({}))
      : { message: response.status === 405
          ? 'The API URL is pointing to the frontend service. Set VITE_API_BASE_URL to the backend service URL and redeploy.'
          : `The API returned an unexpected ${response.status} response.` };
    if (!response.ok) throw new Error(data.message || 'Authentication failed');
    setAccessToken(data.accessToken);
    bindPageState(data.user.id);
    setUser(data.user);
  };

  const logout = async () => {
    await apiFetch('/api/auth/logout', { method: 'POST' }, false).catch(() => {});
    setAccessToken(null);
    clearAllPageState();
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, loading, login: (p) => authenticate('/api/auth/login', p), register: (p) => authenticate('/api/auth/register', p), logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() { return useContext(AuthContext); }
