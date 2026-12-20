import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from './AuthContext';

export default function AuthPage() {
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const { login, register } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    setBusy(true);
    try {
      if (mode === 'login') await login({ email: form.email, password: form.password });
      else await register(form);
      navigate(location.state?.from || '/home', { replace: true });
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <main className="min-h-screen grid place-items-center px-4 py-16">
      <form onSubmit={submit} className="glass w-full max-w-md rounded-3xl p-8 shadow-glass border border-white/30">
        <h1 className="text-3xl font-extrabold grad-text text-center">{mode === 'login' ? 'Welcome back' : 'Create your VIVDB account'}</h1>
        <p className="text-center mt-2 text-slate-600 dark:text-slate-300">Secure access to your database workspace.</p>
        {mode === 'register' && <input required maxLength={120} placeholder="Name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} className="mt-6 w-full rounded-2xl p-3 border bg-white/70 dark:bg-slate-900/50" />}
        <input required type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} className="mt-3 w-full rounded-2xl p-3 border bg-white/70 dark:bg-slate-900/50" />
        <input required minLength={8} type="password" placeholder="Password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} className="mt-3 w-full rounded-2xl p-3 border bg-white/70 dark:bg-slate-900/50" />
        {error && <p className="mt-3 text-sm text-red-500">{error}</p>}
        <button disabled={busy} className="mt-6 w-full rounded-2xl py-3 text-white font-semibold bg-gradient-to-r from-indigo-500 to-purple-500 disabled:opacity-60">{busy ? 'Please wait...' : mode === 'login' ? 'Sign in' : 'Create account'}</button>
        <button type="button" onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError(''); }} className="mt-4 w-full text-sm text-indigo-600">{mode === 'login' ? 'Need an account? Register' : 'Already have an account? Sign in'}</button>
      </form>
    </main>
  );
}
