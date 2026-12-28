import { useEffect, useState, type FormEvent } from 'react';
import { Field, FieldLabel } from '@ui-sdk/react/field';
import { AlertCircle, Check, Download, ExternalLink, Loader2, Lock } from 'lucide-react';
import { GlassButton, GlassCard } from '@/components/liquid-glass';
import { GlassInput } from '@/components/liquid-glass/glass-input';
import { toast } from '@/components/liquid-glass/glass-toast';
import { SiteShell } from '@/components/SiteChrome';
import { useReleaseInfo } from '@/lib/release';
import { APP_SCHEME, supabase } from '@/lib/supabase';

type CallbackView = 'loading' | 'success' | 'recovery' | 'error';

export function CallbackPage() {
  const release = useReleaseInfo();
  const [view, setView] = useState<CallbackView>('loading');
  const [verifiedEmail, setVerifiedEmail] = useState('Your Account');
  const [errorMsg, setErrorMsg] = useState('This link may have expired, or your email has already been verified.');
  const [deepLinkUrl, setDeepLinkUrl] = useState(`${APP_SCHEME}://auth/callback`);
  const [countdownText, setCountdownText] = useState('On Android? Tap "Open in TDlxHT App" to complete synchronization.');

  // Password recovery state
  const [p1, setP1] = useState('');
  const [p2, setP2] = useState('');
  const [recoveryMsg, setRecoveryMsg] = useState<{ text: string; isError: boolean } | null>(null);
  const [savingPassword, setSavingPassword] = useState(false);

  useEffect(() => {
    let timerId: number | null = null;

    async function run() {
      const hash = window.location.hash.substring(1);
      const search = window.location.search.substring(1);
      const hashParams = new URLSearchParams(hash);
      const searchParams = new URLSearchParams(search);

      const error = hashParams.get('error') || searchParams.get('error');
      const errorDescription = hashParams.get('error_description') || searchParams.get('error_description');
      if (error || errorDescription) {
        setErrorMsg(errorDescription || error || 'Failed to process authentication link.');
        setView('error');
        return;
      }

      const accessToken = hashParams.get('access_token');
      const refreshToken = hashParams.get('refresh_token');
      const type = hashParams.get('type') || searchParams.get('type') || '';
      const code = searchParams.get('code');
      const tokenHash = searchParams.get('token_hash');

      try {
        let email = 'Your Account';
        if (supabase) {
          if (tokenHash && type) {
            const { data, error: otpErr } = await supabase.auth.verifyOtp({
              token_hash: tokenHash,
              type: type as 'signup' | 'recovery' | 'invite' | 'magiclink' | 'email_change' | 'email',
            });
            if (otpErr) throw otpErr;
            if (data.user?.email) email = data.user.email;
          } else if (code) {
            const { data, error: exErr } = await supabase.auth.exchangeCodeForSession(code);
            if (exErr) throw exErr;
            if (data.user?.email) email = data.user.email;
          } else if (accessToken && refreshToken) {
            const { data, error: sessErr } = await supabase.auth.setSession({
              access_token: accessToken,
              refresh_token: refreshToken,
            });
            if (sessErr) throw sessErr;
            if (data.user?.email) email = data.user.email;
          } else {
            const { data } = await supabase.auth.getSession();
            if (data.session?.user?.email) email = data.session.user.email;
          }
        }

        if (type === 'recovery') {
          setView('recovery');
          return;
        }

        setVerifiedEmail(email);
        const suffix = window.location.hash ? window.location.hash : window.location.search || '';
        const targetDeepLink = `${APP_SCHEME}://auth/callback${suffix}`;
        setDeepLinkUrl(targetDeepLink);
        setView('success');

        const isMobile = /Android|iPhone|iPad|iPod/i.test(navigator.userAgent);
        if (isMobile) {
          let secondsLeft = 3;
          setCountdownText(`Launching TDlxHT App in ${secondsLeft}s...`);
          timerId = window.setInterval(() => {
            secondsLeft -= 1;
            if (secondsLeft <= 0) {
              if (timerId !== null) window.clearInterval(timerId);
              setCountdownText('Opening TDlxHT App...');
              window.location.href = targetDeepLink;
            } else {
              setCountdownText(`Launching TDlxHT App in ${secondsLeft}s...`);
            }
          }, 1000);
        }
      } catch (err) {
        setErrorMsg(err instanceof Error ? err.message : 'An unexpected error occurred while verifying authentication.');
        setView('error');
      }
    }

    run();
    return () => {
      if (timerId !== null) window.clearInterval(timerId);
    };
  }, []);

  const handleRecoverySubmit = async (e: FormEvent) => {
    e.preventDefault();
    setRecoveryMsg(null);
    if (p1 !== p2) {
      setRecoveryMsg({ text: 'Passwords do not match.', isError: true });
      return;
    }
    if (p1.length < 6) {
      setRecoveryMsg({ text: 'Password must be at least 6 characters.', isError: true });
      return;
    }
    if (!supabase) {
      setRecoveryMsg({ text: 'Supabase client is unavailable.', isError: true });
      return;
    }

    setSavingPassword(true);
    try {
      const { error } = await supabase.auth.updateUser({ password: p1 });
      if (error) throw error;
      setRecoveryMsg({ text: 'Password updated successfully! Launching TDlxHT app...', isError: false });
      toast('Password updated');
      window.setTimeout(() => {
        window.location.href = `${APP_SCHEME}://login`;
      }, 1000);
    } catch (err) {
      setRecoveryMsg({ text: err instanceof Error ? err.message : 'Failed to update password.', isError: true });
      setSavingPassword(false);
    }
  };

  return (
    <SiteShell currentPage="callback">
      <div className="mx-auto flex w-full max-w-lg flex-col items-center px-4 py-12 sm:py-16">
        <div className="mb-4 text-center">
          <span className="font-mono-num text-xs tracking-wider text-[var(--accent)] uppercase">
            Auth Gateway · v{release.version}
          </span>
        </div>

        <GlassCard className="w-full rounded-3xl p-6 sm:p-8">
          {view === 'loading' && (
            <div className="py-6 text-center">
              <Loader2 className="mx-auto mb-4 size-10 animate-spin text-[var(--accent)]" />
              <h1 className="font-serif-display m-0 text-2xl font-medium">Verifying Email Link...</h1>
              <p className="mt-2 mb-0 text-sm text-[var(--ink-secondary)]">
                Connecting to Supabase Cloud and securing your authentication session.
              </p>
            </div>
          )}

          {view === 'success' && (
            <div className="text-center">
              <div className="mx-auto mb-4 grid size-14 place-items-center rounded-full bg-emerald-500/15 text-emerald-600 dark:text-emerald-400">
                <Check className="size-7" />
              </div>
              <h1 className="font-serif-display m-0 text-3xl font-medium">Email Confirmed</h1>
              <p className="mt-2 mb-1 text-sm text-[var(--ink-secondary)]">
                Your account is verified and ready for mobile synchronization.
              </p>
              <p className="font-mono-num mb-6 text-sm font-medium text-[var(--accent)]">{verifiedEmail}</p>

              <div className="flex flex-col gap-3">
                <GlassButton
                  asChild
                  material="tinted"
                  size="lg"
                  className="w-full bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                  icon={<ExternalLink />}
                  iconPosition="end"
                >
                  <a href={deepLinkUrl}>Open in TDlxHT App</a>
                </GlassButton>

                <GlassButton asChild size="lg" className="w-full">
                  <a href="/auth">Account Portal</a>
                </GlassButton>

                <GlassButton asChild size="md" className="w-full" icon={<Download />} iconPosition="start">
                  <a href={release.apkUrl} download={release.filename}>
                    Download Latest Android APK
                  </a>
                </GlassButton>
              </div>

              <p className="font-mono-num mt-5 mb-0 text-xs text-[var(--ink-muted)]">{countdownText}</p>
            </div>
          )}

          {view === 'recovery' && (
            <div>
              <div className="mb-5 text-center">
                <h1 className="font-serif-display m-0 text-3xl font-medium">Set New Password</h1>
                <p className="mt-1.5 mb-0 text-sm text-[var(--ink-secondary)]">
                  Enter a new, secure password for your TDlxHT account.
                </p>
              </div>

              {recoveryMsg && (
                <div
                  role="alert"
                  className={`mb-4 rounded-2xl border px-4 py-3 text-sm ${
                    recoveryMsg.isError
                      ? 'border-red-500/35 bg-red-500/12 text-red-700 dark:text-red-300'
                      : 'border-emerald-500/35 bg-emerald-500/12 text-emerald-800 dark:text-emerald-300'
                  }`}
                >
                  {recoveryMsg.text}
                </div>
              )}

              <form onSubmit={handleRecoverySubmit} className="flex flex-col gap-4">
                <Field name="newPassword" className="flex flex-col gap-1.5">
                  <FieldLabel className="px-1 text-xs font-semibold text-[var(--ink-secondary)]">New Password</FieldLabel>
                  <GlassInput
                    size="lg"
                    type="password"
                    required
                    minLength={6}
                    autoComplete="new-password"
                    value={p1}
                    onValueChange={setP1}
                    placeholder="At least 6 characters"
                    start={<Lock />}
                    className="w-full"
                  />
                </Field>

                <Field name="confirmPassword" className="flex flex-col gap-1.5">
                  <FieldLabel className="px-1 text-xs font-semibold text-[var(--ink-secondary)]">Confirm Password</FieldLabel>
                  <GlassInput
                    size="lg"
                    type="password"
                    required
                    minLength={6}
                    autoComplete="new-password"
                    value={p2}
                    onValueChange={setP2}
                    placeholder="Repeat new password"
                    start={<Lock />}
                    className="w-full"
                  />
                </Field>

                <GlassButton
                  type="submit"
                  material="tinted"
                  size="lg"
                  disabled={savingPassword}
                  className="mt-2 w-full bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                >
                  {savingPassword ? 'Updating Password...' : 'Save Password & Launch App'}
                </GlassButton>
              </form>
            </div>
          )}

          {view === 'error' && (
            <div className="text-center">
              <div className="mx-auto mb-4 grid size-14 place-items-center rounded-full bg-red-500/15 text-red-600 dark:text-red-400">
                <AlertCircle className="size-7" />
              </div>
              <h1 className="font-serif-display m-0 text-2xl font-medium">Verification Notice</h1>
              <p className="mt-2 mb-6 text-sm text-[var(--ink-secondary)]">{errorMsg}</p>

              <div className="flex flex-col gap-3">
                <GlassButton
                  asChild
                  material="tinted"
                  size="lg"
                  className="w-full bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                >
                  <a href="/auth">Go to Sign In</a>
                </GlassButton>
                <GlassButton asChild size="lg" className="w-full">
                  <a href={`${APP_SCHEME}://home`}>Open TDlxHT App</a>
                </GlassButton>
                <GlassButton asChild size="md" className="w-full">
                  <a href="/">Back to Homepage</a>
                </GlassButton>
              </div>
            </div>
          )}
        </GlassCard>
      </div>
    </SiteShell>
  );
}
