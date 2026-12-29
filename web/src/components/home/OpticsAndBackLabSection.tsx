import { useState } from 'react';
import { CalendarDays, CheckSquare, Home, Minus, Play, Plus, Timer } from 'lucide-react';
import {
  GlassButton,
  GlassCard,
  GlassCounter,
  GlassTabs,
  setGlassTempo,
  useGlassTempo,
  type GlassTempo,
} from '@/components/liquid-glass';
import { RangeSlider } from '@/components/liquid-glass/controls/RangeSlider';
import { GlassTabBar } from '@/components/liquid-glass/glass-tab-bar';

type DockDemoTab = 'home' | 'tasks' | 'calendar' | 'focus';

export function OpticsAndBackLabSection() {
  const tempo = useGlassTempo();
  const [dockTab, setDockTab] = useState<DockDemoTab>('home');
  const [count, setCount] = useState(42);
  const [backProgress, setBackProgress] = useState(0);

  const frac = backProgress / 100;

  const handleTempoChange = (next: GlassTempo) => {
    setGlassTempo(next);
  };

  return (
    <section id="physics" className="border-t border-[var(--hairline)] px-4 py-16">
      <div className="mx-auto w-full max-w-[1160px]">
        <div className="mb-8 flex flex-wrap items-end justify-between gap-5">
          <div>
            <span className="font-mono-num mb-1.5 block text-xs font-medium text-[var(--accent)]">04 · Motion lab</span>
            <h2 className="font-serif-display m-0 text-3xl font-medium tracking-tight sm:text-4xl">
              Spring physics and predictive back
            </h2>
          </div>
          <p className="m-0 max-w-md text-sm text-[var(--ink-secondary)]">
            Every surface is opaque Material Design 3 with tactile iOS-style press response, drag-release spring settle,
            and live predictive back translation.
          </p>
        </div>

        <div className="grid grid-cols-1 gap-5 lg:grid-cols-2">
          {/* Left: Opaque Motion & Tactile Dock Lab */}
          <GlassCard className="flex flex-col justify-between gap-6 p-6 sm:p-7">
            <div>
              <span className="font-mono-num text-xs font-medium text-[var(--accent)]">Tactile dock &amp; tempo</span>
              <h3 className="font-serif-display mt-1.5 mb-2 text-2xl font-medium">Rubber-dock pill and spring press</h3>
              <p className="mb-5 text-sm text-[var(--ink-secondary)]">
                Drag across the capsule below to feel the 0.85 drag-release settle, or switch tempo to tighten menu and
                transition timing to 180 ms open / 120 ms close.
              </p>

              <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
                <div>
                  <span className="block text-xs font-medium text-[var(--ink-muted)]">Interface tempo</span>
                  <span className="font-mono-num text-xs text-[var(--ink-secondary)]">
                    {tempo === 'quick' ? '180 ms open · 120 ms close' : '220 ms open · 150 ms close'}
                  </span>
                </div>
                <GlassTabs<GlassTempo>
                  aria-label="Interface motion tempo"
                  size="sm"
                  value={tempo}
                  onValueChange={handleTempoChange}
                  options={[
                    { value: 'default', label: 'Default' },
                    { value: 'quick', label: 'Quick' },
                  ]}
                />
              </div>

              <div className="mb-5 flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-[var(--hairline)] bg-[var(--surface-low)] px-4 py-3">
                <div className="flex items-center gap-3">
                  <span className="text-xs font-medium text-[var(--ink-secondary)]">Streak counter</span>
                  <strong className="font-mono-num text-2xl font-semibold text-[var(--ink)]">
                    <GlassCounter value={count} follow />
                  </strong>
                </div>
                <div className="flex items-center gap-2">
                  <GlassButton
                    size="sm"
                    className="!size-8 !px-0"
                    aria-label="Decrement counter"
                    onClick={() => setCount((c) => Math.max(0, c - 1))}
                  >
                    <Minus className="size-3.5" strokeWidth={2} />
                  </GlassButton>
                  <GlassButton
                    size="sm"
                    className="!size-8 !px-0"
                    aria-label="Increment counter"
                    onClick={() => setCount((c) => c + 1)}
                  >
                    <Plus className="size-3.5" strokeWidth={2} />
                  </GlassButton>
                  <GlassButton size="sm" material="tinted" onClick={() => setCount((c) => c + 7)}>
                    Press (+7)
                  </GlassButton>
                </div>
              </div>
            </div>

            <div className="flex flex-col items-center justify-center gap-2 rounded-2xl border border-[var(--hairline)] bg-[var(--surface-container)] p-5">
              <GlassTabBar<DockDemoTab>
                aria-label="Dock physics demo"
                value={dockTab}
                onValueChange={setDockTab}
                style={{ width: '100%' }}
                items={[
                  { value: 'home', label: 'Home', icon: <Home strokeWidth={1.75} /> },
                  { value: 'tasks', label: 'Tasks', icon: <CheckSquare strokeWidth={1.75} /> },
                  { value: 'calendar', label: 'Plan', icon: <CalendarDays strokeWidth={1.75} /> },
                  { value: 'focus', label: 'Focus', icon: <Timer strokeWidth={1.75} /> },
                ]}
              />
              <span className="text-xs text-[var(--ink-muted)]">Hold and slide between items, or tap for damped switching</span>
            </div>
          </GlassCard>

          {/* Right: Android Predictive Back Simulator */}
          <GlassCard className="flex flex-col justify-between gap-6 p-6 sm:p-7">
            <div>
              <span className="font-mono-num text-xs font-medium text-[var(--accent)]">Android predictive back (API 33+)</span>
              <h3 className="font-serif-display mt-1.5 mb-2 text-2xl font-medium">Zero-flash stack translation</h3>
              <p className="mb-5 text-sm text-[var(--ink-secondary)]">
                <code className="rounded bg-[var(--surface-container)] px-1.5 py-0.5 font-mono-num text-xs">
                  PredictiveNavigationHost
                </code>{' '}
                drives horizontal translation from live{' '}
                <code className="rounded bg-[var(--surface-container)] px-1.5 py-0.5 font-mono-num text-xs">
                  BackEventCompat
                </code>{' '}
                progress while preserving underlying Compose state.
              </p>

              <div className="mb-4">
                <RangeSlider
                  label="Swipe-back progress (%)"
                  value={backProgress}
                  onChange={setBackProgress}
                  min={0}
                  max={100}
                  step={1}
                  size="md"
                />
              </div>

              <div className="flex flex-wrap gap-2">
                <GlassButton
                  size="sm"
                  icon={<Play />}
                  iconPosition="start"
                  onClick={() => setBackProgress((prev) => (prev >= 50 ? 0 : 78))}
                >
                  {backProgress >= 50 ? 'Reset stack' : 'Preview 78% swipe'}
                </GlassButton>
              </div>
            </div>

            <div className="relative h-44 overflow-hidden rounded-2xl border border-[var(--hairline)] bg-[var(--surface-container)] p-3">
              <div className="flex h-full flex-col justify-center rounded-xl border border-dashed border-[var(--hairline)] bg-[var(--surface-low)] px-4">
                <span className="font-mono-num text-xs font-medium text-[var(--accent)]">Underlying stack</span>
                <strong className="mt-0.5 text-sm font-semibold">Today dashboard</strong>
                <small className="text-xs text-[var(--ink-secondary)]">Live Compose state preserved underneath</small>
              </div>

              <div
                className="absolute inset-3 transition-[transform,opacity] duration-150 ease-out motion-reduce:transition-[opacity]"
                style={{
                  transform: `translate3d(${frac * 64}%, 0, 0) scale(${1 - frac * 0.08})`,
                  opacity: Math.max(0.32, 1 - frac * 0.52),
                }}
              >
                <GlassCard
                  className="flex h-full flex-col justify-center bg-[var(--surface)] px-4 shadow-[0_8px_20px_rgba(33,24,19,0.1)] dark:shadow-[0_8px_20px_rgba(0,0,0,0.4)]"
                  style={{ borderRadius: `${14 + frac * 14}px` }}
                >
                  <span className="font-mono-num text-xs font-medium text-[var(--accent)]">Active screen</span>
                  <strong className="mt-0.5 text-sm font-semibold">Settings &amp; diagnostics</strong>
                  <small className="font-mono-num text-xs text-[var(--ink-secondary)]">
                    Translates 1:1 with swipe gesture ({backProgress}%)
                  </small>
                </GlassCard>
              </div>
            </div>
          </GlassCard>
        </div>
      </div>
    </section>
  );
}
