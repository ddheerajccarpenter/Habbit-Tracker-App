import { useEffect, useState, type FormEvent } from 'react';
import { Field, FieldLabel } from '@ui-sdk/react/field';
import { Check, ExternalLink, Lock, LogOut, Mail, ShieldAlert, User as UserIcon } from 'lucide-react';
import type { User } from '@supabase/supabase-js';
import { GlassButton, GlassCard, GlassTabs } from '@/components/liquid-glass';
import { GlassInput, GlassInputError } from '@/components/liquid-glass/glass-input';
import { toast } from '@/components/liquid-glass/glass-toast';
import { SiteShell } from '@/components/SiteChrome';
import { useReleaseInfo } from '@/lib/release';
import { APP_SCHEME, supabase } from '@/lib/supabase';

type AuthTab = 'login' | 'register' | 'forgot';

function mapAuthError(err: unknown): string {
  const e = err as { error?: string; message?: string } | null;
  const raw = e?.error || e?.message || '';
  const lower = raw.toLowerCase();

  if (
    lower.includes('database error') ||
    lower.includes('saving new user') ||
    lower.includes('creating new user') ||
    lower.includes('db_trigger_error')
  ) {
    return 'Database setup required: Please run Section 1-3 of supabase_setup.sql in your Supabase SQL Editor.';
  }
  if (lower.includes('error sending recovery email')) {
    return 'Email service is rate-limited or unconfigured. Try again shortly or reset via the app.';
  }
  if (lower.includes('email not confirmed') || lower.includes('email_not_confirmed')) {
    return 'Your email address is not confirmed yet. Use the Forgot tab to get a recovery verification link.';
  }
  if (lower.includes('invalid login credentials')) {
    return 'Invalid email or password. Use Register if you are new, or Forgot to reset your password.';
  }
  if (lower.includes('user already registered') || lower.includes('already exists')) {
    return 'This email is already registered. Please sign in instead.';
  }
  return raw || 'An error occurred during authentication. Please verify your credentials.';
}

export function AuthPage() {
  const release = useReleaseInfo();
  const [tab, setTab] = useState<AuthTab>('login');
  const [user, setUser] = useState<User | null>(null);
  const [checkingSession, setCheckingSession] = useState(true);
  const [alert, setAlert] = useState<{ text: string; isError: boolean } | null>(null);
  const [submitting, setSubmitting] = useState(false);

  // Login fields
  const [loginEmail, setLoginEmail] = useState('');
  const [loginPassword, setLoginPassword] = useState('');

  // Register fields
  const [regName, setRegName] = useState('');
  const [regEmail, setRegEmail] = useState('');
  const [regPassword, setRegPassword] = useState('');
  const [regConfirm, setRegConfirm] = useState('');

  // Forgot fields
  const [forgotEmail, setForgotEmail] = useState('');

  useEffect(() => {
    if (!supabase) {
      setCheckingSession(false);
      return;
    }
    supabase.auth
      .getSession()
      .then(({ data }) => {
        if (data.session?.user) {
          setUser(data.session.user);
        }
      })
      .catch(() => {})
      .finally(() => setCheckingSession(false));
  }, []);

  const handleTabChange = (next: AuthTab) => {
    setTab(next);
    setAlert(null);
  };

  const handleLogin = async (e: FormEvent) => {
    e.preventDefault();
    setAlert(null);
    if (!supabase) {
      setAlert({ text: 'Supabase client is not configured. Check VITE_SUPABASE_ANON_KEY.', isError: true });
      return;
    }

    setSubmitting(true);
    try {
      const { data, error } = await supabase.auth.signInWithPassword({
        email: loginEmail.trim(),
        password: loginPassword,
      });
      if (error) throw error;
      setAlert({ text: 'Login successful! Launching TDlxHT app...', isError: false });
      toast('Signed in', { description: data.user?.email || loginEmail.trim() });
      window.setTimeout(() => {
        if (data.user) setUser(data.user);
        window.location.href = `${APP_SCHEME}://login`;
      }, 900);
    } catch (err) {
      setAlert({ text: mapAuthError(err), isError: true });
    } finally {
      setSubmitting(false);
    }
  };

  const handleRegister = async (e: FormEvent) => {
    e.preventDefault();
    setAlert(null);
    const email = regEmail.trim();
    const name = regName.trim();

    if (regPassword !== regConfirm) {
      setAlert({ text: 'Passwords do not match.', isError: true });
      return;
    }
    if (regPassword.length < 6) {
      setAlert({ text: 'Password must be at least 6 characters.', isError: true });
      return;
    }

    setSubmitting(true);
    try {
      let registeredViaApi = false;
      try {
        const apiRes = await fetch('/api/register', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ email, password: regPassword, display_name: name }),
        });
        const apiData = await apiRes.json();
        if (apiRes.ok && apiData.success) {
          registeredViaApi = true;
        } else if (apiData.code === 'DB_TRIGGER_ERROR') {
          throw new Error(apiData.error || 'Database trigger conflict on auth.users.');
        } else if (apiRes.status === 409) {
          throw new Error('An account with this email already exists. Please sign in.');
        }
      } catch (apiErr) {
        const msg = apiErr instanceof Error ? apiErr.message : '';
        if (msg.includes('Database trigger conflict') || msg.includes('already exists')) {
          throw apiErr;
        }
      }

      if (registeredViaApi && supabase) {
        const { data: signInData, error: signInErr } = await supabase.auth.signInWithPassword({
          email,
          password: regPassword,
        });
        if (!signInErr && signInData.user) {
          setAlert({ text: 'Account created and signed in! Welcome to TDlxHT.', isError: false });
          toast('Account created');
          window.setTimeout(() => {
            setUser(signInData.user);
            window.location.href = `${APP_SCHEME}://login`;
          }, 900);
          return;
        }
        setAlert({ text: 'Account created! Please sign in with your password.', isError: false });
        setLoginEmail(email);
        setTab('login');
        return;
      }

      if (!supabase) {
        throw new Error('Supabase client is not available.');
      }
      const redirectUrl = `${window.location.origin || 'https://tdlxht.vercel.app'}/auth/callback`;
      const { data, error } = await supabase.auth.signUp({
        email,
        password: regPassword,
        options: {
          data: { display_name: name },
          emailRedirectTo: redirectUrl,
        },
      });
      if (error) throw error;

      if (data.session && data.user) {
        setAlert({ text: 'Account created and signed in! Welcome to TDlxHT.', isError: false });
        window.setTimeout(() => setUser(data.user), 800);
      } else {
        setAlert({
          text: 'Account created! Confirmation link sent. Please verify your email to continue.',
          isError: false,
        });
      }
    } catch (err) {
      setAlert({ text: mapAuthError(err), isError: true });
    } finally {
      setSubmitting(false);
    }
  };

  const handleForgot = async (e: FormEvent) => {
    e.preventDefault();
    setAlert(null);
    const email = forgotEmail.trim();
    setSubmitting(true);
    try {
      let handled = false;
      try {
        const apiRes = await fetch('/api/recover', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ email }),
        });
        const apiData = await apiRes.json();
        if (apiRes.ok && apiData.success) {
          handled = true;
          setAlert({
            text:
              apiData.message ||
              'If an account with this email exists, a password recovery link has been sent to your inbox.',
            isError: false,
          });
          toast('Recovery email dispatched');
          return;
        }
      } catch {
        // Fallback to direct Supabase reset
      }

      if (!handled) {
        if (!supabase) throw new Error('Supabase client is not available.');
        const redirectUrl = `${window.location.origin || 'https://tdlxht.vercel.app'}/auth/callback`;
        const { error } = await supabase.auth.resetPasswordForEmail(email, { redirectTo: redirectUrl });
        if (error) throw error;
        setAlert({ text: 'Password recovery link sent! Check your inbox and spam folder.', isError: false });
      }
    } catch (err) {
      setAlert({ text: mapAuthError(err), isError: true });
    } finally {
      setSubmitting(false);
    }
  };

  const handleSignOut = async () => {
    if (supabase) {
      await supabase.auth.signOut();
    }
    setUser(null);
    setAlert({ text: 'Signed out successfully.', isError: false });
  };

  return (
    <SiteShell currentPage="auth">
      <div className="mx-auto flex w-full max-w-lg flex-col items-center px-4 py-12 sm:py-16">
        <div className="mb-4 text-center">
          <span className="font-mono-num text-xs tracking-wider text-[var(--accent)] uppercase">
            Account Portal · v{release.version}
          </span>
        </div>

        <GlassCard className="w-full rounded-3xl p-6 sm:p-8">
          {alert && (
            <div
              role="alert"
              className={`mb-5 rounded-2xl border px-4 py-3 text-sm ${
                alert.isError
                  ? 'border-red-500/35 bg-red-500/12 text-red-700 dark:text-red-300'
                  : 'border-emerald-500/35 bg-emerald-500/12 text-emerald-800 dark:text-emerald-300'
              }`}
            >
              {alert.text}
            </div>
          )}

          {checkingSession ? (
            <div className="py-12 text-center text-sm text-[var(--ink-secondary)]">Checking session...</div>
          ) : user ? (
            <div className="text-center">
              <div className="mx-auto mb-4 grid size-14 place-items-center rounded-full bg-emerald-500/15 text-emerald-600 dark:text-emerald-400">
                <Check className="size-7" />
              </div>
              <h1 className="font-serif-display m-0 text-3xl font-medium">Welcome Back</h1>
              <p className="font-mono-num mt-1.5 mb-3 text-sm text-[var(--accent)]">{user.email}</p>

              <div className="mb-5">
                <span
                  className={`inline-flex items-center rounded-full px-3 py-1 text-xs font-semibold ${
                    user.email_confirmed_at || user.confirmed_at
                      ? 'bg-emerald-500/15 text-emerald-700 dark:text-emerald-300'
                      : 'bg-amber-500/15 text-amber-700 dark:text-amber-300'
                  }`}
                >
                  {user.email_confirmed_at || user.confirmed_at ? '✓ Email Confirmed' : 'Email Unconfirmed'}
                </span>
              </div>

              <div className="mb-6 rounded-2xl border border-black/10 bg-black/[0.04] p-4 text-left dark:border-white/10 dark:bg-white/[0.04]">
                <span className="block text-[11px] font-semibold tracking-wider text-[var(--ink-muted)] uppercase">
                  User ID (Supabase UID)
                </span>
                <code className="font-mono-num mt-1 block break-all text-xs text-[var(--ink-secondary)]">{user.id}</code>
              </div>

              <div className="flex flex-col gap-3">
                <GlassButton
                  asChild
                  material="tinted"
                  size="lg"
                  className="w-full bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                  icon={<ExternalLink />}
                  iconPosition="end"
                >
                  <a href={`${APP_SCHEME}://home`}>Open in TDlxHT App</a>
                </GlassButton>

                <GlassButton size="lg" className="w-full" icon={<LogOut />} iconPosition="start" onClick={handleSignOut}>
                  Sign Out
                </GlassButton>

                <GlassButton asChild size="md" className="w-full" icon={<ShieldAlert />} iconPosition="start">
                  <a href="/delete-account.html">Manage or Delete Account</a>
                </GlassButton>
              </div>
            </div>
          ) : (
            <div>
              <div className="mb-5 text-center">
                <h1 className="font-serif-display m-0 text-3xl font-medium">TDlxHT Account</h1>
                <p className="mt-1.5 mb-0 text-sm text-[var(--ink-secondary)]">
                  Access your tasks, habits, and optional encrypted cloud synchronization.
                </p>
              </div>

              <div className="mb-6 flex justify-center">
                <GlassTabs<AuthTab>
                  aria-label="Authentication mode"
                  size="md"
                  value={tab}
                  onValueChange={handleTabChange}
                  options={[
                    { value: 'login', label: 'Sign In' },
                    { value: 'register', label: 'Register' },
                    { value: 'forgot', label: 'Forgot' },
                  ]}
                />
              </div>

              {tab === 'login' && (
                <form onSubmit={handleLogin} className="flex flex-col gap-4">
                  <Field name="loginEmail" className="flex flex-col gap-1.5">
                    <FieldLabel className="px-1 text-xs font-semibold text-[var(--ink-secondary)]">Email Address</FieldLabel>
                    <GlassInput
                      size="lg"
                      type="email"
                      required
                      autoComplete="email"
                      value={loginEmail}
                      onValueChange={setLoginEmail}
                      placeholder="you@example.com"
                      start={<Mail />}
                      className="w-full"
                    />
                    <GlassInputError match="valueMissing">Enter your email address.</GlassInputError>
                    <GlassInputError match="typeMismatch">Enter a valid email address.</GlassInputError>
                  </Field>

                  <Field name="loginPassword" className="flex flex-col gap-1.5">
                    <FieldLabel className="px-1 text-xs font-semibold text-[var(--ink-secondary)]">Password</FieldLabel>
                    <GlassInput
                      size="lg"
                      type="password"
                      required
                      autoComplete="current-password"
                      value={loginPassword}
                      onValueChange={setLoginPassword}
                      placeholder="••••••••"
                      start={<Lock />}
                      className="w-full"
                    />
                    <GlassInputError match="valueMissing">Enter your password.</GlassInputError>
                  </Field>

                  <GlassButton
                    type="submit"
                    material="tinted"
                    size="lg"
                    disabled={submitting}
                    className="mt-2 w-full bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                  >
                    {submitting ? 'Signing In...' : 'Sign In'}
                  </GlassButton>
                </form>
              )}

              {tab === 'register' && (
                <form onSubmit={handleRegister} className="flex flex-col gap-4">
                  <Field name="regName" className="flex flex-col gap-1.5">
                    <FieldLabel className="px-1 text-xs font-semibold text-[var(--ink-secondary)]">Full Name or Handle</FieldLabel>
                    <GlassInput
                      size="lg"
                      type="text"
                      autoComplete="name"
                      value={regName}
                      onValueChange={setRegName}
                      placeholder="Alex"
                      start={<UserIcon />}
                      className="w-full"
                    />
                  </Field>

                  <Field name="regEmail" className="flex flex-col gap-1.5">
                    <FieldLabel className="px-1 text-xs font-semibold text-[var(--ink-secondary)]">Email Address</FieldLabel>
                    <GlassInput
                      size="lg"
                      type="email"
                      required
                      autoComplete="email"
                      value={regEmail}
                      onValueChange={setRegEmail}
                      placeholder="you@example.com"
                      start={<Mail />}
                      className="w-full"
                    />
                    <GlassInputError match="valueMissing">Enter your email address.</GlassInputError>
                    <GlassInputError match="typeMismatch">Enter a valid email address.</GlassInputError>
                  </Field>

                  <Field name="regPassword" className="flex flex-col gap-1.5">
                    <FieldLabel className="px-1 text-xs font-semibold text-[var(--ink-secondary)]">Password</FieldLabel>
                    <GlassInput
                      size="lg"
                      type="password"
                      required
                      minLength={6}
                      autoComplete="new-password"
                      value={regPassword}
                      onValueChange={setRegPassword}
                      placeholder="At least 6 characters"
                      start={<Lock />}
                      className="w-full"
                    />
                  </Field>

                  <Field name="regConfirm" className="flex flex-col gap-1.5">
                    <FieldLabel className="px-1 text-xs font-semibold text-[var(--ink-secondary)]">Confirm Password</FieldLabel>
                    <GlassInput
                      size="lg"
                      type="password"
                      required
                      minLength={6}
                      autoComplete="new-password"
                      value={regConfirm}
                      onValueChange={setRegConfirm}
                      placeholder="Repeat password"
                      start={<Lock />}
                      className="w-full"
                    />
                  </Field>

                  <GlassButton
                    type="submit"
                    material="tinted"
                    size="lg"
                    disabled={submitting}
                    className="mt-2 w-full bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                  >
                    {submitting ? 'Creating Account...' : 'Create Account'}
                  </GlassButton>
                </form>
              )}

              {tab === 'forgot' && (
                <form onSubmit={handleForgot} className="flex flex-col gap-4">
                  <p className="m-0 text-sm text-[var(--ink-secondary)]">
                    Enter your email and we&apos;ll send a password reset link directly to your inbox.
                  </p>
                  <Field name="forgotEmail" className="flex flex-col gap-1.5">
                    <FieldLabel className="px-1 text-xs font-semibold text-[var(--ink-secondary)]">Account Email</FieldLabel>
                    <GlassInput
                      size="lg"
                      type="email"
                      required
                      autoComplete="email"
                      value={forgotEmail}
                      onValueChange={setForgotEmail}
                      placeholder="you@example.com"
                      start={<Mail />}
                      className="w-full"
                    />
                    <GlassInputError match="valueMissing">Enter your account email.</GlassInputError>
                    <GlassInputError match="typeMismatch">Enter a valid email address.</GlassInputError>
                  </Field>

                  <GlassButton
                    type="submit"
                    material="tinted"
                    size="lg"
                    disabled={submitting}
                    className="mt-2 w-full bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                  >
                    {submitting ? 'Sending Recovery Link...' : 'Send Reset Link'}
                  </GlassButton>
                </form>
              )}
            </div>
          )}
        </GlassCard>
      </div>
    </SiteShell>
  );
}
