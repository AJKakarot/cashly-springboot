'use client';

import { useState, useCallback } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { setToken } from '@/lib/apiClient';
import { GoogleSignInButton } from '@/components/GoogleSignInButton';

export default function LoginPage() {
  const router = useRouter();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [name, setName] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const apiBase = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

  const finishLogin = (token: string) => {
    setToken(token);
    router.push('/');
    router.refresh();
  };

  const handleGoogleCredential = useCallback(async (idToken: string) => {
    setError('');
    setLoading(true);
    try {
      const res = await fetch(`${apiBase}/api/auth/google`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ idToken }),
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.error || 'Google sign-in failed');
      finishLogin(data.token);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Google sign-in failed');
    } finally {
      setLoading(false);
    }
  }, [apiBase, router]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const path = mode === 'login' ? '/api/auth/login' : '/api/auth/register';
      const body = mode === 'login'
        ? { email, password }
        : { email, password, name: name || undefined };

      const res = await fetch(`${apiBase}${path}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      });

      const data = await res.json();
      if (!res.ok) throw new Error(data.error || 'Authentication failed');

      finishLogin(data.token);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Authentication failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex flex-col items-center justify-center h-full min-h-screen px-6 text-center text-white">
      <div className="flex-1 flex flex-col items-center justify-center w-full max-w-sm">
        <h1 className="text-4xl font-extrabold tracking-tight mb-1">Cashly</h1>
        <p className="text-[13px] text-white/65 mb-8">Track income, expenses, and goals with confidence.</p>

        <h2 className="text-xl font-bold tracking-tight mb-4">
          {mode === 'login' ? 'Sign In' : 'Create Account'}
        </h2>

        <GoogleSignInButton onCredential={handleGoogleCredential} disabled={loading} />

        <div className="flex items-center gap-4 w-full my-5">
          <div className="flex-1 h-px bg-white/15" />
          <span className="text-[11px] font-semibold uppercase tracking-wider text-white/35">or</span>
          <div className="flex-1 h-px bg-white/15" />
        </div>

        <form onSubmit={handleSubmit} className="w-full space-y-3 text-left">
          {mode === 'register' && (
            <input
              type="text"
              value={name}
              onChange={e => setName(e.target.value)}
              placeholder="Name (optional)"
              className="w-full bg-white/10 rounded-xl px-4 py-3 text-[13px] font-medium focus:outline-none focus:ring-2 focus:ring-lime-300/40 placeholder:text-white/35"
            />
          )}
          <input
            type="email"
            value={email}
            onChange={e => setEmail(e.target.value)}
            placeholder="Email"
            required
            className="w-full bg-white/10 rounded-xl px-4 py-3 text-[13px] font-medium focus:outline-none focus:ring-2 focus:ring-lime-300/40 placeholder:text-white/35"
          />
          <input
            type="password"
            value={password}
            onChange={e => setPassword(e.target.value)}
            placeholder="Password (min 6 chars)"
            required
            minLength={6}
            className="w-full bg-white/10 rounded-xl px-4 py-3 text-[13px] font-medium focus:outline-none focus:ring-2 focus:ring-lime-300/40 placeholder:text-white/35"
          />
          {error && <p className="text-red-400 text-[12px] font-medium">{error}</p>}
          <button
            type="submit"
            disabled={loading}
            className="w-full bg-gradient-to-r from-lime-400 to-lime-300 text-black py-3.5 rounded-xl font-semibold text-[15px] disabled:opacity-50"
          >
            {loading ? 'Please wait...' : mode === 'login' ? 'Sign In with Email' : 'Register with Email'}
          </button>
        </form>

        <button
          onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError(''); }}
          className="mt-4 text-[12px] text-white/60 hover:text-white"
        >
          {mode === 'login' ? 'New here? Create an account' : 'Already have an account? Sign in'}
        </button>
      </div>
      <Footer />
    </div>
  );
}

function Footer() {
  return (
    <div className="mt-auto pt-8 pb-4 text-center space-y-2">
      <div className="flex items-center justify-center gap-3 text-[11px] text-white/45">
        <Link href="/privacy" className="hover:text-white transition-colors">Privacy Policy</Link>
        <span>·</span>
        <Link href="/terms" className="hover:text-white transition-colors">Terms of Service</Link>
      </div>
      <p className="text-[10px] text-white/35">© {new Date().getFullYear()} Cashly</p>
    </div>
  );
}
