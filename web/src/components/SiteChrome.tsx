import { useState, type ReactNode } from 'react';
import { Download, Menu, User, X } from 'lucide-react';
import { GlassButton, GlassCard } from '@/components/liquid-glass';
import { GlassToaster } from '@/components/liquid-glass/glass-toast';
import { Switch } from '@/components/liquid-glass/controls/Switch';
import { useTheme } from '@/lib/theme';
import { useReleaseInfo } from '@/lib/release';

type SitePageId = 'home' | 'auth' | 'callback' | 'privacy' | 'delete';

const NAV_LINKS = [
  { label: 'Architecture', href: '/#architecture' },
  { label: 'Features', href: '/#features' },
  { label: '15 Calculators', href: '/#tools' },
  { label: 'Motion Lab', href: '/#physics' },
  { label: 'Download', href: '/#release' },
];

export function SiteHeader({ currentPage }: { currentPage: SitePageId }) {
  const { isDark, setTheme } = useTheme();
  const release = useReleaseInfo();
  const [mobileOpen, setMobileOpen] = useState(false);

  const linkHref = (hashHref: string) => (currentPage === 'home' ? hashHref.replace(/^\//, '') : hashHref);

  return (
    <header className="sticky top-3 z-40 px-2.5 pt-3 sm:px-4">
      <div className="mx-auto w-full max-w-[1160px]">
        <GlassCard className="rounded-full px-2.5 py-1.5 shadow-[0_6px_20px_rgba(33,24,19,0.08)] sm:px-4 sm:py-2 dark:shadow-[0_8px_24px_rgba(0,0,0,0.45)]">
          <div className="flex min-w-0 items-center justify-between gap-1.5 sm:gap-2">
            <a
              href="/"
              className="inline-flex min-h-10 min-w-0 shrink-0 items-center gap-2 whitespace-nowrap rounded-full px-1 sm:gap-2.5 sm:px-1.5 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)]"
            >
              <img
                src="/app-icon.png"
                alt=""
                width={32}
                height={32}
                className="size-7 shrink-0 rounded-[8px] object-cover outline-1 -outline-offset-1 outline-black/10 sm:size-8 sm:rounded-[9px] dark:outline-white/10"
              />
              <span className="flex items-baseline gap-2 whitespace-nowrap">
                <strong className="font-serif-display text-lg font-semibold tracking-tight text-[var(--ink)] sm:text-xl">TDlxHT</strong>
                <span className="font-mono-num hidden text-xs text-[var(--ink-muted)] min-[400px]:inline">v{release.version}</span>
              </span>
            </a>

            <nav aria-label="Primary navigation" className="hidden items-center gap-0.5 lg:flex">
              {NAV_LINKS.map((item) => (
                <a
                  key={item.href}
                  href={linkHref(item.href)}
                  className="inline-flex min-h-9 shrink-0 items-center whitespace-nowrap rounded-full px-3 text-sm font-medium text-[var(--ink-secondary)] transition-colors duration-150 hover:bg-[var(--surface-container)] hover:text-[var(--ink)] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)]"
                >
                  {item.label}
                </a>
              ))}
              <a
                href="/auth"
                className={`inline-flex min-h-9 shrink-0 items-center gap-1.5 whitespace-nowrap rounded-full px-3 text-sm font-medium transition-colors duration-150 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)] ${
                  currentPage === 'auth'
                    ? 'bg-[var(--surface-container)] text-[var(--ink)]'
                    : 'text-[var(--ink-secondary)] hover:bg-[var(--surface-container)] hover:text-[var(--ink)]'
                }`}
              >
                <User className="size-3.5 shrink-0" strokeWidth={1.75} />
                Account
              </a>
            </nav>

            <div className="flex shrink-0 items-center gap-2">
              <div className="flex items-center px-1 py-0.5">
                <Switch
                  checked={isDark}
                  onChange={(checked) => setTheme(checked ? 'dark' : 'light')}
                  label="Dark"
                  labelSide="left"
                  size="sm"
                />
              </div>

              <div className="hidden sm:block">
                <GlassButton asChild material="tinted" size="md" icon={<Download />} iconPosition="start">
                  <a href={release.apkUrl} download={release.filename}>
                    Download APK
                  </a>
                </GlassButton>
              </div>

              <GlassButton
                size="md"
                className="w-10 !px-0 lg:hidden"
                aria-label={mobileOpen ? 'Close navigation menu' : 'Open navigation menu'}
                aria-expanded={mobileOpen}
                onClick={() => setMobileOpen((v) => !v)}
              >
                {mobileOpen ? <X className="size-4" strokeWidth={1.75} /> : <Menu className="size-4" strokeWidth={1.75} />}
              </GlassButton>
            </div>
          </div>
        </GlassCard>

        {mobileOpen && (
          <GlassCard className="mt-2 rounded-3xl p-2 shadow-[0_14px_34px_rgba(33,24,19,0.14)] lg:hidden dark:shadow-[0_14px_34px_rgba(0,0,0,0.5)]">
            <nav aria-label="Mobile navigation" className="flex flex-col gap-1">
              {NAV_LINKS.map((item) => (
                <a
                  key={item.href}
                  href={linkHref(item.href)}
                  onClick={() => setMobileOpen(false)}
                  className="flex min-h-11 items-center rounded-2xl px-4 text-sm font-medium text-[var(--ink-secondary)] transition-colors hover:bg-[var(--surface-container)] hover:text-[var(--ink)]"
                >
                  {item.label}
                </a>
              ))}
              <a
                href="/auth"
                onClick={() => setMobileOpen(false)}
                className="flex min-h-11 items-center gap-2 rounded-2xl px-4 text-sm font-medium text-[var(--ink-secondary)] transition-colors hover:bg-[var(--surface-container)] hover:text-[var(--ink)]"
              >
                <User className="size-4 shrink-0" strokeWidth={1.75} />
                Account portal
              </a>
              <div className="p-1 pt-2">
                <GlassButton asChild material="tinted" size="lg" className="w-full" icon={<Download />} iconPosition="start">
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
    <footer className="relative z-10 mt-12 border-t border-[var(--hairline)] px-4 py-8 text-sm text-[var(--ink-secondary)]">
      <div className="mx-auto flex w-full max-w-[1160px] flex-wrap items-center justify-between gap-4">
        <div className="min-w-0">
          <strong className="font-serif-display text-base font-medium text-[var(--ink)]">TDlxHT</strong>{' '}
          <span className="font-mono-num text-xs text-[var(--ink-muted)]">
            · v{release.version} (Build {release.versionCode})
          </span>{' '}
          — Offline-first personal productivity for Android
        </div>
        <nav aria-label="Footer navigation" className="flex flex-wrap items-center gap-1">
          <a href={linkHref('/#architecture')} className="inline-flex min-h-9 items-center rounded-full px-3 transition-colors hover:bg-[var(--surface-container)] hover:text-[var(--ink)]">
            Architecture
          </a>
          <a href={linkHref('/#tools')} className="inline-flex min-h-9 items-center rounded-full px-3 transition-colors hover:bg-[var(--surface-container)] hover:text-[var(--ink)]">
            15 Calculators
          </a>
          <a href="/auth" className="inline-flex min-h-9 items-center rounded-full px-3 transition-colors hover:bg-[var(--surface-container)] hover:text-[var(--ink)]">
            Account
          </a>
          <a href="/privacy.html" className="inline-flex min-h-9 items-center rounded-full px-3 transition-colors hover:bg-[var(--surface-container)] hover:text-[var(--ink)]">
            Privacy
          </a>
          <a href="/delete-account.html" className="inline-flex min-h-9 items-center rounded-full px-3 transition-colors hover:bg-[var(--surface-container)] hover:text-[var(--ink)]">
            Delete account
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
    <div className="relative flex min-h-dvh flex-col overflow-x-clip bg-[var(--canvas)] text-[var(--ink)]">
      <SiteHeader currentPage={currentPage} />
      <main id="top" className="relative z-10 flex-1">
        {children}
      </main>
      <SiteFooter currentPage={currentPage} />
      <GlassToaster side="bottom" align="center" />
    </div>
  );
}
