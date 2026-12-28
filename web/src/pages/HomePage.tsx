import { useMemo, useState, useSyncExternalStore } from 'react';
import { BookOpen, Check, Copy, Download, ExternalLink, Search, Smartphone } from 'lucide-react';
import { GlassActionButton, GlassButton, GlassCard, GlassTabs } from '@/components/liquid-glass';
import { GlassInput } from '@/components/liquid-glass/glass-input';
import { toast } from '@/components/liquid-glass/glass-toast';
import { SiteShell } from '@/components/SiteChrome';
import { CalculatorDialog } from '@/components/home/CalculatorDialog';
import { FocusTimerDialog } from '@/components/home/FocusTimerDialog';
import { InstallGuideDialog } from '@/components/home/InstallGuideDialog';
import { OpticsAndBackLabSection } from '@/components/home/OpticsAndBackLabSection';
import { PhonePreview } from '@/components/home/PhonePreview';
import { QuickCreateTaskDialog } from '@/components/home/QuickCreateTaskDialog';
import { CALCULATORS, type CalcCategory } from '@/lib/calculators';
import { FEATURES, INITIAL_HABITS, INITIAL_TASKS, type DemoHabit, type DemoTask, type FeatureKey } from '@/lib/features';
import { LATEST_APK_ALIAS_URL, useReleaseInfo } from '@/lib/release';

type FilterKey = 'all' | CalcCategory;
type PhoneTab = 'today' | 'plan' | 'tools' | 'insights';

const NARROW_MEDIA = '(max-width: 560px)';
const watchNarrow = (cb: () => void) => {
  const mql = window.matchMedia(NARROW_MEDIA);
  mql.addEventListener('change', cb);
  return () => mql.removeEventListener('change', cb);
};

export function HomePage() {
  const release = useReleaseInfo();
  const isNarrow = useSyncExternalStore(
    watchNarrow,
    () => (typeof window !== 'undefined' ? window.matchMedia(NARROW_MEDIA).matches : false),
    () => false,
  );

  // Interactive phone preview state
  const [phoneTab, setPhoneTab] = useState<PhoneTab>('today');
  const [tasks, setTasks] = useState<DemoTask[]>(INITIAL_TASKS);
  const [habits, setHabits] = useState<DemoHabit[]>(INITIAL_HABITS);

  // Dialog states
  const [timerOpen, setTimerOpen] = useState(false);
  const [installOpen, setInstallOpen] = useState(false);
  const [quickAddOpen, setQuickAddOpen] = useState(false);
  const [activeToolId, setActiveToolId] = useState<string | null>(null);

  // Feature showcase state
  const [activeFeature, setActiveFeature] = useState<FeatureKey>('tasks');

  // Calculator grid filter & search
  const [calcFilter, setCalcFilter] = useState<FilterKey>('all');
  const [searchQuery, setSearchQuery] = useState('');

  const filteredCalculators = useMemo(() => {
    const q = searchQuery.toLowerCase().trim();
    return CALCULATORS.filter((c) => {
      const matchCat = calcFilter === 'all' || c.category === calcFilter;
      const matchSearch =
        !q || c.name.toLowerCase().includes(q) || c.desc.toLowerCase().includes(q) || c.category.toLowerCase().includes(q);
      return matchCat && matchSearch;
    });
  }, [calcFilter, searchQuery]);

  const activeTool = useMemo(
    () => (activeToolId ? CALCULATORS.find((c) => c.id === activeToolId) ?? null : null),
    [activeToolId],
  );

  const toggleTask = (id: string) => {
    setTasks((prev) => prev.map((t) => (t.id === id ? { ...t, done: !t.done } : t)));
  };

  const incrementHabit = (id: string) => {
    setHabits((prev) =>
      prev.map((h) => {
        if (h.id !== id) return h;
        if (h.current < h.target) {
          const next = h.current + 1;
          const streak = next === h.target ? h.streak + 1 : h.streak;
          toast(`Logged +1 ${h.name}`, { description: `${next}/${h.target} ${h.unit} · ${streak}d streak` });
          return { ...h, current: next, streak };
        }
        toast(`Reset ${h.name} session counter`);
        return { ...h, current: 1 };
      }),
    );
  };

  const addTask = (task: DemoTask) => {
    setTasks((prev) => [task, ...prev]);
    setPhoneTab('today');
  };

  const addCalculatorTask = (title: string, sourceTool: string) => {
    addTask({
      id: `t-${Date.now()}`,
      title,
      sub: `${sourceTool} Output · Offline Task`,
      priority: 'HIGH',
      done: false,
    });
  };

  const feature = FEATURES[activeFeature];

  return (
    <SiteShell currentPage="home">
      {/* Hero + Interactive Phone Preview */}
      <section className="px-4 pt-12 pb-16 sm:pt-14 sm:pb-20">
        <div className="mx-auto grid w-full max-w-[1160px] grid-cols-1 items-center gap-12 lg:grid-cols-[1.06fr_0.94fr]">
          <div>
            <div className="relative inline-flex flex-wrap items-center gap-2 rounded-full border border-black/15 bg-black/[0.04] px-3.5 py-1.5 dark:border-white/15 dark:bg-white/[0.06]">
              <span className="font-mono-num text-xs text-[var(--ink-secondary)]">
                RELEASE v{release.version} · Build {release.versionCode} · Android 8.0+ (API 26–36)
              </span>
              <span className="inline-flex shrink-0 items-center gap-1.5 rounded-full bg-[#b84a27] px-2.5 py-0.5 text-[11px] font-semibold tracking-tight text-white dark:bg-[#d9724e] dark:text-[#141210]">
                <span aria-hidden="true" className="size-1.5 rounded-full bg-current" />
                Live
              </span>
            </div>

            <h1 className="font-serif-display mt-5 mb-4 text-4xl leading-[1.06] font-medium tracking-tight sm:text-5xl lg:text-[3.6rem]">
              Tasks, habits, calendar &amp; 15 calculators, <em className="text-[var(--accent)] italic">entirely offline</em>.
            </h1>

            <p className="mb-7 max-w-[54ch] text-base leading-relaxed text-[var(--ink-secondary)] sm:text-[1.05rem]">
              <strong>TDlxHT</strong> is a native Kotlin &amp; Jetpack Compose productivity application backed by local
              Room SQLite persistence, exact Android reminders, predictive back navigation, and WebGL2 + AGSL Liquid
              Glass optics.
            </p>

            <div className="flex flex-wrap items-center gap-3">
              <GlassButton
                asChild
                material="tinted"
                size="lg"
                className="bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                icon={<Download />}
                iconPosition="start"
              >
                <a href={release.apkUrl} download={release.filename}>
                  Download APK · v{release.version}
                </a>
              </GlassButton>

              <GlassButton size="lg" icon={<BookOpen />} iconPosition="start" onClick={() => setInstallOpen(true)}>
                Install Guide
              </GlassButton>

              <GlassButton asChild size="lg" icon={<Smartphone />} iconPosition="start">
                <a href={LATEST_APK_ALIAS_URL} download="TDLxHT.apk">
                  TDLxHT.apk
                </a>
              </GlassButton>
            </div>

            <div className="mt-7 grid grid-cols-1 gap-3 sm:grid-cols-3">
              <GlassCard className="rounded-2xl p-4">
                <strong className="font-mono-num block text-base font-bold">100% Offline</strong>
                <span className="text-xs text-[var(--ink-muted)]">Room 2.7.0 SQLite</span>
              </GlassCard>
              <GlassCard className="rounded-2xl p-4">
                <strong className="font-mono-num block text-base font-bold">15 Tools</strong>
                <span className="text-xs text-[var(--ink-muted)]">1-Tap Task Creation</span>
              </GlassCard>
              <GlassCard className="rounded-2xl p-4">
                <strong className="font-mono-num block text-base font-bold">WebGL2 + AGSL</strong>
                <span className="text-xs text-[var(--ink-muted)]">Liquid Glass Optics</span>
              </GlassCard>
            </div>
          </div>

          <PhonePreview
            tasks={tasks}
            habits={habits}
            activeTab={phoneTab}
            onTabChange={setPhoneTab}
            onToggleTask={toggleTask}
            onIncrementHabit={incrementHabit}
            onOpenTimer={() => setTimerOpen(true)}
            onOpenQuickAdd={() => setQuickAddOpen(true)}
            onOpenCalculator={(id) => setActiveToolId(id)}
            onResetDemo={() => {
              setTasks(INITIAL_TASKS);
              setHabits(INITIAL_HABITS);
            }}
          />
        </div>
      </section>

      {/* Section 01: Core Architecture */}
      <section id="architecture" className="border-t border-[var(--hairline)] px-4 py-16">
        <div className="mx-auto w-full max-w-[1160px]">
          <div className="mb-8 flex flex-wrap items-end justify-between gap-5">
            <div>
              <span className="font-mono-num mb-1.5 block text-xs tracking-wide text-[var(--accent)]">01 · ARCHITECTURE</span>
              <h2 className="font-serif-display m-0 text-3xl font-medium tracking-tight sm:text-4xl">
                Built on local sovereignty.
              </h2>
            </div>
            <p className="m-0 max-w-md text-sm text-[var(--ink-secondary)]">
              Room SQLite serves as the single source of truth via reactive Kotlin Flows. Network sync, alarms, and
              sensors operate asynchronously without blocking user input.
            </p>
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
            <GlassCard className="rounded-3xl p-5">
              <span className="font-mono-num text-xs text-[var(--accent)]">I.</span>
              <h3 className="font-serif-display mt-2 mb-2 text-xl font-medium">100% Offline-First Room DB</h3>
              <p className="mb-3 text-sm text-[var(--ink-secondary)]">
                Tasks, habit logs, calendars, search, focus timers, and all 15 calculators function with zero internet
                connectivity via Room SQLite.
              </p>
              <span className="font-mono-num text-xs text-[var(--ink-muted)]">AppDatabase · StateFlow UDF</span>
            </GlassCard>

            <GlassCard className="rounded-3xl p-5">
              <span className="font-mono-num text-xs text-[var(--accent)]">II.</span>
              <h3 className="font-serif-display mt-2 mb-2 text-xl font-medium">Zero Trackers, Optional Sync</h3>
              <p className="mb-3 text-sm text-[var(--ink-secondary)]">
                No third-party analytics or ads. Optional Supabase Auth &amp; PostgREST sync resolves conflicts by
                ISO-8601 <code className="rounded bg-black/8 px-1 py-0.5 font-mono-num text-xs dark:bg-white/10">updatedAt</code> timestamps.
              </p>
              <span className="font-mono-num text-xs text-[var(--ink-muted)]">SyncService · JSON Backup</span>
            </GlassCard>

            <GlassCard className="rounded-3xl p-5">
              <span className="font-mono-num text-xs text-[var(--accent)]">III.</span>
              <h3 className="font-serif-display mt-2 mb-2 text-xl font-medium">Real Liquid Glass Optics</h3>
              <p className="mb-3 text-sm text-[var(--ink-secondary)]">
                Unified WebGL2 lens refraction on the web paired with Android Haze &amp; AGSL Signed Distance Field
                dispersion and specular rims.
              </p>
              <span className="font-mono-num text-xs text-[var(--ink-muted)]">WebGL2 + AGSL API 33+</span>
            </GlassCard>

            <GlassCard className="rounded-3xl p-5">
              <span className="font-mono-num text-xs text-[var(--accent)]">IV.</span>
              <h3 className="font-serif-display mt-2 mb-2 text-xl font-medium">Exact Alarms &amp; Sensors</h3>
              <p className="mb-3 text-sm text-[var(--ink-secondary)]">
                Uses <code className="rounded bg-black/8 px-1 py-0.5 font-mono-num text-xs dark:bg-white/10">setExactAndAllowWhileIdle()</code>{' '}
                to fire reminders accurately in Doze mode, plus low-pass accelerometer shake gestures.
              </p>
              <span className="font-mono-num text-xs text-[var(--ink-muted)]">AlarmManager · SensorManager</span>
            </GlassCard>
          </div>
        </div>
      </section>

      {/* Section 02: Feature Manual */}
      <section id="features" className="border-t border-[var(--hairline)] px-4 py-16">
        <div className="mx-auto w-full max-w-[1160px]">
          <div className="mb-8 flex flex-wrap items-end justify-between gap-5">
            <div>
              <span className="font-mono-num mb-1.5 block text-xs tracking-wide text-[var(--accent)]">02 · CAPABILITIES</span>
              <h2 className="font-serif-display m-0 text-3xl font-medium tracking-tight sm:text-4xl">
                Every workflow in one calm system.
              </h2>
            </div>
            <p className="m-0 max-w-md text-sm text-[var(--ink-secondary)]">
              Explore each core module of TDlxHT—from hierarchical subtasks and flexible habit streaks to sound profiles
              and automated OTA updates.
            </p>
          </div>

          <div className="mb-5 overflow-x-auto pb-1">
            <GlassTabs<FeatureKey>
              aria-label="TDlxHT Feature Modules"
              size={isNarrow ? 'sm' : 'md'}
              value={activeFeature}
              onValueChange={setActiveFeature}
              options={[
                { value: 'tasks', label: isNarrow ? 'Tasks' : 'Tasks & Subtasks' },
                { value: 'habits', label: isNarrow ? 'Habits' : 'Habit Engine' },
                { value: 'calendar', label: isNarrow ? 'Calendar' : 'Unified Calendar' },
                { value: 'system', label: isNarrow ? 'System' : 'Audio, Backup & OTA' },
              ]}
            />
          </div>

          <GlassCard className="rounded-3xl p-6 sm:p-8">
            <div className="grid grid-cols-1 items-start gap-6 lg:grid-cols-2">
              <div>
                <span className="font-mono-num text-xs font-medium text-[var(--accent)]">{feature.badge}</span>
                <h3 className="font-serif-display mt-2 mb-2.5 text-2xl font-medium sm:text-[1.75rem]">{feature.title}</h3>
                <p className="mb-4 text-sm text-[var(--ink-secondary)] sm:text-base">{feature.desc}</p>
                <ul className="space-y-2.5 text-sm">
                  {feature.bullets.map((b) => (
                    <li key={b} className="flex items-start gap-2.5">
                      <Check className="mt-0.5 size-4 shrink-0 text-[var(--accent)]" />
                      <span>{b}</span>
                    </li>
                  ))}
                </ul>
              </div>

              <div className="grid gap-3 rounded-2xl border border-black/10 bg-black/[0.04] p-5 dark:border-white/10 dark:bg-white/[0.04]">
                {feature.specs.map(([k, v]) => (
                  <div key={k} className="border-b border-[var(--hairline)] pb-2.5 last:border-b-0 last:pb-0">
                    <span className="block text-xs text-[var(--ink-muted)]">{k}</span>
                    <strong className="text-sm font-semibold">{v}</strong>
                  </div>
                ))}
              </div>
            </div>
          </GlassCard>
        </div>
      </section>

      {/* Section 03: 15 Utility Calculators */}
      <section id="tools" className="border-t border-[var(--hairline)] px-4 py-16">
        <div className="mx-auto w-full max-w-[1160px]">
          <div className="mb-8 flex flex-wrap items-end justify-between gap-5">
            <div>
              <span className="font-mono-num mb-1.5 block text-xs tracking-wide text-[var(--accent)]">03 · UTILITY SUITE</span>
              <h2 className="font-serif-display m-0 text-3xl font-medium tracking-tight sm:text-4xl">
                15 Built-in Calculators.
              </h2>
            </div>
            <p className="m-0 max-w-md text-sm text-[var(--ink-secondary)]">
              Select any calculator below to open a live <code className="rounded bg-black/8 px-1.5 py-0.5 font-mono-num text-xs dark:bg-white/10">GlassDialog</code>{' '}
              and convert the result into a task with one click.
            </p>
          </div>

          <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
            <div className="max-w-full overflow-x-auto pb-1">
              <GlassTabs<FilterKey>
                aria-label="Calculator categories"
                size={isNarrow ? 'sm' : 'md'}
                value={calcFilter}
                onValueChange={setCalcFilter}
                options={[
                  { value: 'all', label: isNarrow ? 'All' : 'All 15' },
                  { value: 'finance', label: 'Finance' },
                  { value: 'academic', label: isNarrow ? 'Study' : 'Academic' },
                  { value: 'productivity', label: isNarrow ? 'Focus' : 'Productivity' },
                  { value: 'utility', label: isNarrow ? 'Utility' : 'Utilities' },
                ]}
              />
            </div>

            <div className="w-full sm:w-80">
              <GlassInput
                id="calculator-search"
                name="calculatorSearch"
                size="md"
                type="search"
                value={searchQuery}
                onValueChange={setSearchQuery}
                placeholder="Search 15 calculators..."
                aria-label="Search calculators"
                clearLabel="Clear calculator search"
                start={<Search />}
                className="w-full"
              />
            </div>
          </div>

          {filteredCalculators.length === 0 ? (
            <GlassCard className="flex flex-col items-center gap-3 rounded-3xl p-10 text-center">
              <p className="m-0 text-sm text-[var(--ink-secondary)]">No calculators matched &ldquo;{searchQuery}&rdquo;.</p>
              <GlassButton
                size="sm"
                onClick={() => {
                  setCalcFilter('all');
                  setSearchQuery('');
                }}
              >
                Reset Filter
              </GlassButton>
            </GlassCard>
          ) : (
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
              {filteredCalculators.map((c) => (
                <GlassCard key={c.id} className="flex flex-col justify-between rounded-3xl p-5">
                  <div>
                    <div className="mb-2 flex items-center justify-between gap-2">
                      <span className="font-mono-num text-xs font-medium text-[var(--accent)]">
                        #{c.num} · {c.category.toUpperCase()}
                      </span>
                      <span className="text-xs text-[var(--ink-muted)]">1-Tap Dialog</span>
                    </div>
                    <h3 className="font-serif-display mb-1.5 text-xl font-medium">{c.name}</h3>
                    <p className="mb-4 text-sm text-[var(--ink-secondary)]">{c.desc}</p>
                  </div>
                  <GlassButton size="md" className="w-full" onClick={() => setActiveToolId(c.id)}>
                    Open Calculator
                  </GlassButton>
                </GlassCard>
              ))}
            </div>
          )}
        </div>
      </section>

      {/* Section 04: WebGL2 Liquid Glass Optics & Predictive Back */}
      <OpticsAndBackLabSection />

      {/* Section 05: Official Release */}
      <section id="release" className="border-t border-[var(--hairline)] px-4 py-16">
        <div className="mx-auto w-full max-w-[1160px]">
          <GlassCard className="rounded-3xl p-6 sm:p-9">
            <div className="grid grid-cols-1 items-start gap-8 lg:grid-cols-[1.2fr_0.8fr]">
              <div>
                <span className="font-mono-num mb-1.5 block text-xs tracking-wide text-[var(--accent)]">05 · OFFICIAL RELEASE</span>
                <h2 className="font-serif-display mt-1 mb-3 text-3xl font-medium tracking-tight sm:text-4xl">
                  Install TDlxHT <span className="font-mono-num">v{release.version}</span>
                </h2>
                <p className="mb-6 text-sm text-[var(--ink-secondary)] sm:text-base">
                  Signed Android release APK compiled from Kotlin 2.2.10 and Jetpack Compose with zero trackers or ads.
                  Supports Android 8.0 Oreo through Android 16 (API 26–36).
                </p>

                <div className="mb-6 flex flex-wrap items-center gap-3">
                  <GlassButton
                    asChild
                    material="tinted"
                    size="lg"
                    className="bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
                    icon={<Download />}
                    iconPosition="start"
                  >
                    <a href={release.apkUrl} download={release.filename}>
                      Download {release.filename}
                    </a>
                  </GlassButton>

                  <GlassButton asChild size="lg">
                    <a href={LATEST_APK_ALIAS_URL} download="TDLxHT.apk">
                      Download Latest (TDLxHT.apk)
                    </a>
                  </GlassButton>

                  <GlassButton asChild size="md" icon={<ExternalLink />} iconPosition="end">
                    <a href="/version.json" target="_blank" rel="noopener noreferrer">
                      Inspect version.json
                    </a>
                  </GlassButton>
                </div>

                {release.sha256 && (
                  <div className="mb-6 flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-black/10 bg-black/[0.04] px-4 py-3 dark:border-white/10 dark:bg-white/[0.04]">
                    <div className="min-w-0 flex-1">
                      <span className="block text-[11px] font-semibold tracking-wider text-[var(--ink-muted)] uppercase">
                        APK SHA-256 Checksum
                      </span>
                      <code className="font-mono-num block truncate text-xs text-[var(--ink)]">{release.sha256}</code>
                    </div>
                    <GlassActionButton
                      size="sm"
                      icon={<Copy />}
                      pendingLabel="Copying"
                      successLabel="Copied"
                      resetAfter={1800}
                      onAction={async () => {
                        await navigator.clipboard.writeText(release.sha256);
                        toast('SHA-256 copied to clipboard');
                      }}
                    >
                      Copy Hash
                    </GlassActionButton>
                  </div>
                )}

                <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
                  <div className="rounded-2xl border border-black/10 bg-black/[0.04] p-4 dark:border-white/10 dark:bg-white/[0.04]">
                    <span className="font-mono-num block text-xs text-[var(--accent)]">STEP 01</span>
                    <strong className="mt-0.5 block text-sm">Download APK</strong>
                    <p className="mt-1 mb-0 text-xs text-[var(--ink-secondary)]">
                      Save <code className="font-mono-num">{release.filename}</code> to your Android device.
                    </p>
                  </div>
                  <div className="rounded-2xl border border-black/10 bg-black/[0.04] p-4 dark:border-white/10 dark:bg-white/[0.04]">
                    <span className="font-mono-num block text-xs text-[var(--accent)]">STEP 02</span>
                    <strong className="mt-0.5 block text-sm">Allow Install Once</strong>
                    <p className="mt-1 mb-0 text-xs text-[var(--ink-secondary)]">
                      Grant <em>Install unknown apps</em> permission if prompted.
                    </p>
                  </div>
                  <div className="rounded-2xl border border-black/10 bg-black/[0.04] p-4 dark:border-white/10 dark:bg-white/[0.04]">
                    <span className="font-mono-num block text-xs text-[var(--accent)]">STEP 03</span>
                    <strong className="mt-0.5 block text-sm">Launch Offline</strong>
                    <p className="mt-1 mb-0 text-xs text-[var(--ink-secondary)]">
                      Start using tasks, habits &amp; tools with no login required.
                    </p>
                  </div>
                </div>
              </div>

              <aside
                aria-label="Technical Release Specifications"
                className="rounded-2xl border border-black/10 bg-black/[0.04] p-5 dark:border-white/10 dark:bg-white/[0.04]"
              >
                <h3 className="font-serif-display mt-0 mb-4 text-xl font-medium">Release Specification</h3>
                <dl className="m-0 grid gap-2.5 text-sm">
                  {[
                    ['Application', 'TDlxHT'],
                    ['Version', release.version],
                    ['Build Code', String(release.versionCode)],
                    ['Platform SDK', 'API 26 – 36'],
                    ['Toolchain', 'Kotlin 2.2 · Java 21'],
                    ['Persistence', 'Room 2.7.0 SQLite'],
                    ['Glass Engine', 'Backdrop + Haze + AGSL'],
                    ['Cloud Sync', 'Optional Supabase'],
                  ].map(([label, val]) => (
                    <div key={label} className="flex items-center justify-between gap-3 border-b border-[var(--hairline)] pb-2 last:border-b-0 last:pb-0">
                      <dt className="text-[var(--ink-muted)]">{label}</dt>
                      <dd className="font-mono-num m-0 font-semibold">{val}</dd>
                    </div>
                  ))}
                </dl>
              </aside>
            </div>
          </GlassCard>
        </div>
      </section>

      {/* Modals */}
      <CalculatorDialog
        tool={activeTool}
        open={activeTool !== null}
        onOpenChange={(open) => {
          if (!open) setActiveToolId(null);
        }}
        onCreateTask={addCalculatorTask}
      />

      <FocusTimerDialog open={timerOpen} onOpenChange={setTimerOpen} />
      <InstallGuideDialog open={installOpen} onOpenChange={setInstallOpen} />
      <QuickCreateTaskDialog open={quickAddOpen} onOpenChange={setQuickAddOpen} onCreateTask={addTask} />
    </SiteShell>
  );
}
