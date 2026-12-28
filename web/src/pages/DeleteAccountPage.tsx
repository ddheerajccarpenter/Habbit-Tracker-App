import { useEffect, useState } from 'react';
import { Check, LogIn, ShieldAlert, Trash2 } from 'lucide-react';
import type { User } from '@supabase/supabase-js';
import { GlassButton, GlassCard, GlassSlideToConfirm } from '@/components/liquid-glass';
import {
  GlassDialog,
  GlassDialogClose,
  GlassDialogContent,
  GlassDialogDescription,
  GlassDialogFooter,
  GlassDialogTitle,
} from '@/components/liquid-glass/glass-dialog';
import { toast } from '@/components/liquid-glass/glass-toast';
import { SiteShell } from '@/components/SiteChrome';
import { supabase } from '@/lib/supabase';

export function DeleteAccountPage() {
  const [user, setUser] = useState<User | null>(null);
  const [checking, setChecking] = useState(true);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [deleted, setDeleted] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [slideKey, setSlideKey] = useState(0);

  useEffect(() => {
    if (!supabase) {
      setChecking(false);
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
      .finally(() => setChecking(false));
  }, []);

  const executeAccountDeletion = async () => {
    if (!supabase || !user) return;
    setDeleting(true);
    setErrorMsg(null);
    try {
      const { error } = await supabase.rpc('delete_current_user_data');
      if (error) throw error;
      await supabase.auth.signOut();
      setUser(null);
      setDeleted(true);
      setConfirmOpen(false);
      toast('Account & cloud data deleted');
    } catch (err) {
      setErrorMsg(
        err instanceof Error
          ? err.message
          : 'Could not delete account automatically. Please try deleting from Settings inside the TDlxHT Android app.',
      );
      setConfirmOpen(false);
      setSlideKey((k) => k + 1);
    } finally {
      setDeleting(false);
    }
  };

  return (
    <SiteShell currentPage="delete">
      <div className="mx-auto w-full max-w-2xl px-4 py-12 sm:py-16">
        <GlassCard className="rounded-3xl p-6 sm:p-10">
          <span className="inline-flex items-center gap-1.5 rounded-full bg-red-500/15 px-3 py-1 text-xs font-semibold text-red-600 dark:text-red-400">
            <ShieldAlert className="size-3.5" />
            Google Play Compliance · Account Deletion
          </span>

          <h1 className="font-serif-display mt-3 mb-2 text-3xl font-medium sm:text-4xl">Delete Account &amp; Cloud Data</h1>
          <p className="font-mono-num mb-6 text-xs text-[var(--ink-muted)]">Author: Dheeraj · Application: TDLxHT</p>

          <p className="text-sm leading-relaxed text-[var(--ink-secondary)] sm:text-base">
            In accordance with Google Play&apos;s Account Deletion Policy, you can permanently erase your TDLxHT
            authentication profile and all associated cloud records at any time.
          </p>

          <div className="mt-7 space-y-6">
            <section>
              <h2 className="font-serif-display m-0 mb-2 text-xl font-medium">Option 1: Instant In-App Deletion</h2>
              <div className="rounded-2xl border border-black/10 bg-black/[0.04] p-4 dark:border-white/10 dark:bg-white/[0.04]">
                <ol className="m-0 list-decimal space-y-1.5 pl-5 text-sm text-[var(--ink-secondary)]">
                  <li>Open <strong>TDLxHT</strong> on your Android device.</li>
                  <li>Tap <strong>Settings</strong> in the bottom navigation bar.</li>
                  <li>Scroll to the <strong>Danger Zone</strong> section.</li>
                  <li>Tap <strong>Delete Account &amp; Cloud Data</strong> and confirm.</li>
                </ol>
              </div>
            </section>

            <section>
              <h2 className="font-serif-display m-0 mb-2 text-xl font-medium">Option 2: Immediate Web Self-Service Purge</h2>

              {errorMsg && (
                <div role="alert" className="mb-4 rounded-2xl border border-red-500/35 bg-red-500/12 px-4 py-3 text-sm text-red-700 dark:text-red-300">
                  {errorMsg}
                </div>
              )}

              {deleted ? (
                <div className="flex items-start gap-3 rounded-2xl border border-emerald-500/35 bg-emerald-500/12 p-4 text-sm text-emerald-800 dark:text-emerald-300">
                  <Check className="mt-0.5 size-5 shrink-0" />
                  <div>
                    <strong>Your account and cloud data have been permanently deleted.</strong>
                    <p className="mt-1 mb-0 opacity-90">
                      All authentication credentials, tasks, subtasks, habits, and streak logs have been removed.
                    </p>
                  </div>
                </div>
              ) : checking ? (
                <p className="text-sm text-[var(--ink-secondary)]">Checking active session...</p>
              ) : user ? (
                <div className="space-y-4 rounded-2xl border border-red-500/25 bg-red-500/[0.06] p-5">
                  <p className="m-0 text-sm">
                    Signed in as <strong className="font-mono-num">{user.email}</strong>. Slide below to permanently
                    erase this account and all synced cloud records.
                  </p>
                  <GlassSlideToConfirm
                    key={slideKey}
                    pendingLabel="Preparing..."
                    successLabel="Confirming Deletion"
                    fillClassName="bg-red-600 text-white"
                    onConfirm={() => {
                      setConfirmOpen(true);
                    }}
                    className="w-full"
                  >
                    Slide to Delete Account
                  </GlassSlideToConfirm>
                </div>
              ) : (
                <div className="space-y-4 rounded-2xl border border-black/10 bg-black/[0.04] p-5 dark:border-white/10 dark:bg-white/[0.04]">
                  <p className="m-0 text-sm text-[var(--ink-secondary)]">
                    Sign in with your TDlxHT cloud account to verify ownership and purge your credentials and synced
                    data immediately from this page.
                  </p>
                  <GlassButton
                    asChild
                    material="tinted"
                    size="lg"
                    className="bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                    icon={<LogIn />}
                    iconPosition="start"
                  >
                    <a href="/auth">Sign In to Delete Account</a>
                  </GlassButton>
                </div>
              )}
            </section>

            <section>
              <h2 className="font-serif-display m-0 mb-2 text-xl font-medium">What Data is Purged?</h2>
              <ul className="m-0 list-disc space-y-1.5 pl-5 text-sm text-[var(--ink-secondary)]">
                <li><strong>Authentication Credentials:</strong> User ID, email, hashed credentials, and session tokens.</li>
                <li><strong>Cloud Synced Items:</strong> All tasks, subtasks, habits, categories, reports, and streak logs.</li>
                <li><strong>Zero Data Retained:</strong> We do not retain archives, backups, or shadow profiles.</li>
              </ul>
            </section>
          </div>
        </GlassCard>
      </div>

      {/* Alert Dialog Confirmation */}
      <GlassDialog
        alert
        open={confirmOpen}
        onOpenChange={(open: boolean) => {
          setConfirmOpen(open);
          if (!open && !deleting) {
            setSlideKey((k) => k + 1);
          }
        }}
      >
        <GlassDialogContent>
          <GlassDialogTitle>Delete your TDlxHT account?</GlassDialogTitle>
          <GlassDialogDescription>
            This permanently erases <strong>{user?.email}</strong> and all cloud-synced tasks, habits, and focus history.
            This action cannot be undone.
          </GlassDialogDescription>
          <GlassDialogFooter>
            <GlassDialogClose disabled={deleting}>Cancel</GlassDialogClose>
            <GlassButton
              material="tinted"
              size="md"
              disabled={deleting}
              className="bg-red-600 text-white dark:bg-red-500"
              icon={<Trash2 />}
              iconPosition="start"
              onClick={executeAccountDeletion}
            >
              {deleting ? 'Deleting...' : 'Delete Forever'}
            </GlassButton>
          </GlassDialogFooter>
        </GlassDialogContent>
      </GlassDialog>
    </SiteShell>
  );
}
