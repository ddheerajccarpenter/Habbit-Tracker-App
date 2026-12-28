import { ShieldCheck } from 'lucide-react';
import { GlassCard } from '@/components/liquid-glass';
import { SiteShell } from '@/components/SiteChrome';
import { useReleaseInfo } from '@/lib/release';

export function PrivacyPage() {
  const release = useReleaseInfo();

  return (
    <SiteShell currentPage="privacy">
      <div className="mx-auto w-full max-w-3xl px-4 py-12 sm:py-16">
        <GlassCard className="rounded-3xl p-6 sm:p-10">
          <span className="inline-flex items-center gap-1.5 rounded-full bg-[var(--accent-soft)] px-3 py-1 text-xs font-semibold text-[var(--accent)]">
            <ShieldCheck className="size-3.5" />
            Privacy &amp; Data Governance
          </span>

          <h1 className="font-serif-display mt-3 mb-2 text-3xl font-medium sm:text-4xl">Privacy Policy</h1>
          <p className="font-mono-num mb-8 text-xs text-[var(--ink-muted)]">
            Effective Date: {release.releaseDate} · Application: TDlxHT (v{release.version}) · Author: Dheeraj
          </p>

          <div className="space-y-6 text-sm leading-relaxed text-[var(--ink-secondary)] sm:text-base">
            <section>
              <h2 className="font-serif-display mt-0 mb-2 text-xl font-medium text-[var(--ink)]">
                1. Overview &amp; Core Privacy Guarantee
              </h2>
              <p>
                TDLxHT is created and maintained by <strong>Dheeraj</strong>. Your daily tasks, lifelong habits, focus
                sessions, and personal notes belong solely to you.
              </p>
              <ul className="mt-2 list-disc space-y-1.5 pl-5">
                <li>You do not need to create an account or provide an email to use the application.</li>
                <li>Your tasks, habits, categories, reminders, and calculator outputs are stored locally on your device in Room SQLite.</li>
                <li>
                  We bundle <strong>zero third-party advertising SDKs</strong>, zero analytics trackers, and zero
                  behavioral telemetry tools.
                </li>
              </ul>
            </section>

            <section>
              <h2 className="font-serif-display mt-0 mb-2 text-xl font-medium text-[var(--ink)]">
                2. Information We Process
              </h2>
              <ul className="list-disc space-y-1.5 pl-5">
                <li>
                  <strong>Local Application Data (Offline):</strong> Tasks, subtasks, habit streak history, focus timer
                  logs, and custom tags remain strictly on-device unless you sign in.
                </li>
                <li>
                  <strong>Optional Cloud Continuity Account:</strong> If you enable sync, authentication and storage run
                  on Supabase with salted password hashing and Row-Level Security (RLS).
                </li>
                <li>
                  <strong>Diagnostics &amp; Hardware Gestures:</strong> Accelerometer readings for &ldquo;Shake to Quick
                  Add&rdquo; run strictly in local real-time memory and are never logged or transmitted.
                </li>
              </ul>
            </section>

            <section>
              <h2 className="font-serif-display mt-0 mb-2 text-xl font-medium text-[var(--ink)]">
                3. Device Permissions
              </h2>
              <ul className="list-disc space-y-1.5 pl-5">
                <li><code className="font-mono-num text-xs">POST_NOTIFICATIONS</code>: Scheduled task alarms and habit reminders on Android 13+.</li>
                <li><code className="font-mono-num text-xs">SCHEDULE_EXACT_ALARM</code>: Exact due-date reminders even during Doze mode.</li>
                <li><code className="font-mono-num text-xs">RECEIVE_BOOT_COMPLETED</code>: Re-registers scheduled alarms after reboot.</li>
                <li><code className="font-mono-num text-xs">VIBRATE</code>: Tactile haptic feedback on interactions and completion milestones.</li>
                <li><code className="font-mono-num text-xs">FOREGROUND_SERVICE</code>: Optional background Shake-to-Add gesture service.</li>
              </ul>
            </section>

            <section>
              <h2 className="font-serif-display mt-0 mb-2 text-xl font-medium text-[var(--ink)]">
                4. Data Sharing &amp; Third Parties
              </h2>
              <p>
                We do not sell, rent, monetize, or trade personal data. Optional cloud sync transmits strictly over
                TLS/HTTPS with strict Row-Level Security.
              </p>
            </section>

            <section>
              <h2 className="font-serif-display mt-0 mb-2 text-xl font-medium text-[var(--ink)]">
                5. Data Retention &amp; Your Rights (GDPR &amp; CCPA)
              </h2>
              <ul className="list-disc space-y-1.5 pl-5">
                <li>
                  <strong>Immediate In-App Wipe:</strong> Go to <em>Settings &gt; Danger Zone &gt; Delete Account &amp; Cloud Data</em>.
                </li>
                <li>
                  <strong>Web Account Deletion Portal:</strong> Request instant self-service deletion via our{' '}
                  <a href="/delete-account.html" className="text-[var(--accent)] underline underline-offset-2">
                    Account Deletion Portal
                  </a>
                  .
                </li>
                <li>
                  <strong>Export &amp; Backup:</strong> Export your complete local dataset as JSON anytime from Settings.
                </li>
              </ul>
            </section>

            <section>
              <h2 className="font-serif-display mt-0 mb-2 text-xl font-medium text-[var(--ink)]">
                6. Security &amp; Developer Contact
              </h2>
              <p>
                Network requests require HTTPS (<code className="font-mono-num text-xs">cleartextTrafficPermitted=&quot;false&quot;</code>)
                and release APKs are hardened with R8 minification.
              </p>
              <p className="mt-2">
                <strong>Developer:</strong> Dheeraj ·{' '}
                <a href="https://tdlxht.vercel.app" className="text-[var(--accent)] underline underline-offset-2">
                  https://tdlxht.vercel.app
                </a>{' '}
                ·{' '}
                <a
                  href="https://github.com/ddheerajccarpenter/TDLxHT"
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-[var(--accent)] underline underline-offset-2"
                >
                  GitHub Repository
                </a>
              </p>
            </section>
          </div>
        </GlassCard>
      </div>
    </SiteShell>
  );
}
