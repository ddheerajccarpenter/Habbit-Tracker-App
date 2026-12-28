import { useState, type ReactNode } from 'react';
import { Download, Menu, User, X } from 'lucide-react';
import { GlassButton, GlassCard, GlassSurfaceProvider } from '@/components/liquid-glass';
import { GlassToaster } from '@/components/liquid-glass/glass-toast';
import { Switch } from '@/components/liquid-glass/controls/Switch';
import { useTheme } from '@/lib/theme';
import { useReleaseInfo } from '@/lib/release';

type SitePageId = 'home' | 'auth' | 'callback' | 'privacy' | 'delete';

export function AmbientBackdrop() {
  return (
    <div aria-hidden="true" className="pointer-events-none absolute inset-0 overflow-hidden">
      {/* Real DOM gradient orbs & architectural grid so WebGL2 Liquid Glass refracts genuine colour & structure */}
      <div
        className="absolute -top-44 -left-36 h-[560px] w-[720px] rounded-full opacity-75 blur-3xl dark:opacity-55"
        style={{ background: 'radial-gradient(circle, rgba(184, 74, 39, 0.26) 0%, transparent 68%)' }}
      />
      <div
        className="absolute top-12 -right-32 h-[540px] w-[620px] rounded-full opacity-70 blur-3xl dark:opacity-50"
        style={{ background: 'radial-gradient(circle, rgba(45, 90, 67, 0.24) 0%, transparent 68%)' }}
      />
      <div
        className="absolute -bottom-44 left-1/3 h-[560px] w-[680px] rounded-full opacity-65 blur-3xl dark:opacity-45"
        style={{ background: 'radial-gradient(circle, rgba(50, 145, 255, 0.2) 0%, transparent 68%)' }}
      />
      <div
        className="absolute inset-0 opacity-[0.42] dark:opacity-[0.22]"
        style={{
          backgroundImage:
            'linear-gradient(to right, rgba(120,113,102,0.12) 1px, transparent 1px), linear-gradient(to bottom, rgba(120,113,102,0.12) 1px, transparent 1px)',
          backgroundSize: '64px 64px',
        }}
      />
    </div>
  );
}

const NAV_LINKS = [
  { label: 'Architecture', href: '/#architecture' },
  { label: 'Features', href: '/#features' },
  { label: '15 Calculators', href: '/#tools' },
  { label: 'Liquid Glass', href: '/#physics' },
  { label: 'Download', href: '/#release' },
];

export function SiteHeader({ currentPage }: { currentPage: SitePageId }) {
  const { isDark, setTheme } = useTheme();
  const release = useReleaseInfo();
  const [mobileOpen, setMobileOpen] = useState(false);

  const linkHref = (hashHref: string) => (currentPage === 'home' ? hashHref.replace(/^\//, '') : hashHref);

  return (
    <header className="sticky top-3 z-40 px-4 pt-3">
      <div className="mx-auto w-full max-w-[1160px]">
        <GlassCard className="rounded-full px-3 py-2 sm:px-4" live={false}>
          <div className="flex items-center justify-between gap-2">
            <a href="/" className="inline-flex min-h-11 shrink-0 items-center gap-2.5 whitespace-nowrap rounded-full px-1.5 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#3291FF]">
              <img src="/app-icon.png" alt="" width={34} height={34} className="size-[34px] shrink-0 rounded-[10px] border border-black/15 object-cover dark:border-white/20" />
              <span className="flex items-baseline gap-2 whitespace-nowrap">
                <strong className="font-serif-display text-xl font-semibold tracking-tight text-neutral-950 dark:text-white">TDlxHT</strong>
                <span className="font-mono-num text-xs text-neutral-600 dark:text-neutral-300">v{release.version}</span>
              </span>
            </a>

            <nav aria-label="Primary Navigation" className="hidden items-center gap-0.5 lg:flex">
              {NAV_LINKS.map((item) => (
                <a
                  key={item.href}
                  href={linkHref(item.href)}
                  className="inline-flex min-h-10 shrink-0 items-center whitespace-nowrap rounded-full px-3 text-sm font-medium text-neutral-700 transition-colors hover:bg-black/5 hover:text-neutral-950 dark:text-neutral-200 dark:hover:bg-white/10 dark:hover:text-white"
                >
                  {item.label}
                </a>
              ))}
              <a
                href="/auth"
                className={`inline-flex min-h-10 shrink-0 items-center gap-1.5 whitespace-nowrap rounded-full px-3 text-sm font-medium transition-colors ${
                  currentPage === 'auth'
                    ? 'bg-black/10 text-neutral-950 dark:bg-white/15 dark:text-white'
                    : 'text-neutral-700 hover:bg-black/5 hover:text-neutral-950 dark:text-neutral-200 dark:hover:bg-white/10 dark:hover:text-white'
                }`}
              >
                <User className="size-3.5 shrink-0" />
                Account
              </a>
            </nav>

            <div className="flex shrink-0 items-center gap-2">
              <div className="flex items-center rounded-full px-1.5 py-1">
                <Switch
                  checked={isDark}
                  onChange={(checked) => setTheme(checked ? 'dark' : 'light')}
                  label="Dark"
                  labelSide="left"
                  size="sm"
                  color="#b84a27"
                />
              </div>

              <div className="hidden sm:block">
                <GlassButton
                  asChild
                  material="tinted"
                  size="md"
                  className="bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                  icon={<Download />}
                  iconPosition="start"
                >
                  <a href={release.apkUrl} download={release.filename}>
                    Download APK
                  </a>
                </GlassButton>
              </div>

              <GlassButton
                size="md"
                pull={false}
                className="w-10 !px-0 lg:hidden"
                aria-label={mobileOpen ? 'Close navigation menu' : 'Open navigation menu'}
                aria-expanded={mobileOpen}
                onClick={() => setMobileOpen((v) => !v)}
              >
                {mobileOpen ? <X className="size-4" /> : <Menu className="size-4" />}
              </GlassButton>
            </div>
          </div>
        </GlassCard>

        {mobileOpen && (
          <GlassCard className="mt-2 rounded-3xl p-3 lg:hidden">
            <nav aria-label="Mobile Navigation" className="flex flex-col gap-1">
              {NAV_LINKS.map((item) => (
                <a
                  key={item.href}
                  href={linkHref(item.href)}
                  onClick={() => setMobileOpen(false)}
                  className="flex min-h-11 items-center rounded-2xl px-4 text-sm font-medium text-neutral-800 hover:bg-black/5 dark:text-neutral-200 dark:hover:bg-white/10"
                >
                  {item.label}
                </a>
              ))}
              <a
                href="/auth"
                onClick={() => setMobileOpen(false)}
                className="flex min-h-11 items-center gap-2 rounded-2xl px-4 text-sm font-medium text-neutral-800 hover:bg-black/5 dark:text-neutral-200 dark:hover:bg-white/10"
              >
                <User className="size-4" />
                Account Portal
              </a>
              <div className="pt-2">
                <GlassButton
                  asChild
                  material="tinted"
                  size="lg"
                  className="w-full bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                  icon={<Download />}
                  iconPosition="start"
                >
                  <a href={release.apkUrl} download={release.filename} onClick={() => setMobileOpen(false)}>
                    Download APK · v{release.version}
                  </a>
                </GlassButton>
              </div>
            </nav>
          </GlassCard>
        )}
      </div>
    </header>
  );
}

export function SiteFooter({ currentPage }: { currentPage: SitePageId }) {
  const release = useReleaseInfo();
  const linkHref = (hashHref: string) => (currentPage === 'home' ? hashHref.replace(/^\//, '') : hashHref);

  return (
    <footer className="relative z-10 mt-8 border-t border-[var(--hairline)] px-4 py-8 text-sm text-[var(--ink-secondary)]">
      <div className="mx-auto flex w-full max-w-[1160px] flex-wrap items-center justify-between gap-4">
        <div>
          <strong className="font-serif-display text-base text-[var(--ink)]">TDlxHT</strong>{' '}
          <span className="font-mono-num text-xs">
            · v{release.version} (Build {release.versionCode})
          </span>{' '}
          — 100% Offline-First Personal Productivity for Android.
        </div>
        <nav aria-label="Footer navigation" className="flex flex-wrap items-center gap-2">
          <a href={linkHref('/#architecture')} className="inline-flex min-h-10 items-center rounded-full px-3 hover:bg-black/5 dark:hover:bg-white/10">
            Architecture
          </a>
          <a href={linkHref('/#tools')} className="inline-flex min-h-10 items-center rounded-full px-3 hover:bg-black/5 dark:hover:bg-white/10">
            15 Calculators
          </a>
          <a href="/auth" className="inline-flex min-h-10 items-center rounded-full px-3 hover:bg-black/5 dark:hover:bg-white/10">
            Account
          </a>
          <a href="/privacy.html" className="inline-flex min-h-10 items-center rounded-full px-3 hover:bg-black/5 dark:hover:bg-white/10">
            Privacy
          </a>
          <a href="/delete-account.html" className="inline-flex min-h-10 items-center rounded-full px-3 hover:bg-black/5 dark:hover:bg-white/10">
            Delete Account
          </a>
          <GlassButton asChild size="sm" className="ml-1">
            <a href={release.apkUrl} download={release.filename}>
              Download APK
            </a>
          </GlassButton>
        </nav>
      </div>
    </footer>
  );
}

export function SiteShell({ currentPage, children }: { currentPage: SitePageId; children: ReactNode }) {
  return (
    <GlassSurfaceProvider surface="liquid">
      <div className="relative flex min-h-screen flex-col overflow-x-clip bg-[var(--canvas)] text-[var(--ink)]">
        <AmbientBackdrop />
        <SiteHeader currentPage={currentPage} />
        <main id="top" className="relative z-10 flex-1">
          {children}
        </main>
        <SiteFooter currentPage={currentPage} />
        <GlassToaster side="bottom" align="center" />
      </div>
    </GlassSurfaceProvider>
  );
}
