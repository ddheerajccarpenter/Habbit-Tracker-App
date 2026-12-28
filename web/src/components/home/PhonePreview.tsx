import { useState } from 'react';
import {
  BarChart3,
  Calculator,
  CalendarDays,
  CheckSquare,
  Clock,
  Home,
  LayoutGrid,
  MoreHorizontal,
  Pin,
  Plus,
  RotateCcw,
  Share2,
} from 'lucide-react';
import { GlassButton, GlassCard, GlassCounter, GlassTabs } from '@/components/liquid-glass';
import {
  GlassMenu,
  GlassMenuCheckboxItem,
  GlassMenuContent,
  GlassMenuItem,
  GlassMenuLabel,
  GlassMenuRadioGroup,
  GlassMenuRadioItem,
  GlassMenuSeparator,
  GlassMenuTrigger,
} from '@/components/liquid-glass/glass-menu';
import { GlassTabBar, GlassTabBarPanel } from '@/components/liquid-glass/glass-tab-bar';
import { toast } from '@/components/liquid-glass/glass-toast';
import { Checkbox } from '@/components/liquid-glass/controls/Checkbox';
import { CALCULATORS } from '@/lib/calculators';
import { AGENDA_BY_DAY, type DemoHabit, type DemoTask } from '@/lib/features';

type PhoneTab = 'today' | 'plan' | 'tools' | 'insights';
type PlanSubtab = 'calendar' | 'priorities';
type LayoutMode = 'list' | 'grid';

const SCREEN_TITLES: Record<PhoneTab, { eyebrow: string; title: string }> = {
  today: { eyebrow: "Today's Overview", title: 'Momentum' },
  plan: { eyebrow: 'Daily Execution', title: 'Tasks & Calendar' },
  tools: { eyebrow: 'Offline Tools', title: '15 Calculators' },
  insights: { eyebrow: 'Performance Metrics', title: 'Insights' },
};

const TREND_DAYS = [
  { day: 'M', h: 64 },
  { day: 'T', h: 82 },
  { day: 'W', h: 74 },
  { day: 'T', h: 92 },
  { day: 'F', h: 88 },
  { day: 'S', h: 70 },
  { day: 'S', h: 95 },
];

export function PhonePreview({
  tasks,
  habits,
  activeTab,
  onTabChange,
  onToggleTask,
  onIncrementHabit,
  onOpenTimer,
  onOpenQuickAdd,
  onOpenCalculator,
  onResetDemo,
}: {
  tasks: DemoTask[];
  habits: DemoHabit[];
  activeTab: PhoneTab;
  onTabChange: (tab: PhoneTab) => void;
  onToggleTask: (id: string) => void;
  onIncrementHabit: (id: string) => void;
  onOpenTimer: () => void;
  onOpenQuickAdd: () => void;
  onOpenCalculator: (toolId: string) => void;
  onResetDemo: () => void;
}) {
  const [planSubtab, setPlanSubtab] = useState<PlanSubtab>('calendar');
  const [selectedDay, setSelectedDay] = useState(13);
  const [layoutMode, setLayoutMode] = useState<LayoutMode>('list');
  const [pinMomentum, setPinMomentum] = useState(true);

  const totalTasks = tasks.length;
  const doneTasks = tasks.filter((t) => t.done).length;
  const pct = totalTasks > 0 ? Math.round((doneTasks / totalTasks) * 100) : 0;
  const dashOffset = 226.2 - (226.2 * pct) / 100;

  const heading = SCREEN_TITLES[activeTab];
  const agendaItems = AGENDA_BY_DAY[selectedDay] ?? [];

  const sharePreview = async () => {
    const shareText = `TDlxHT Interactive Preview — ${doneTasks}/${totalTasks} tasks complete (${pct}% daily momentum)`;
    try {
      if (navigator.share) {
        await navigator.share({ title: 'TDlxHT', text: shareText, url: window.location.href });
      } else if (navigator.clipboard) {
        await navigator.clipboard.writeText(window.location.href);
        toast('Preview link copied', { description: 'Share URL copied to clipboard.' });
      }
    } catch {
      // User dismissed native share sheet
    }
  };

  return (
    <div className="mx-auto w-full max-w-[374px] rounded-[42px] border border-white/15 bg-gradient-to-br from-[#322f2b] to-[#171614] p-[11px] shadow-[0_28px_64px_rgba(0,0,0,0.36),inset_0_1px_0_rgba(255,255,255,0.24)]">
      {/* Always dark Android app canvas inside the hardware bezel */}
      <div
        data-theme="dark"
        className="dark relative isolate flex h-[656px] flex-col overflow-hidden rounded-[31px] border border-white/10 bg-[#0d0f14] text-[#f3f4f6]"
      >
        {/* Real DOM colorful ambient backdrop inside the phone so WebGL2 glass refracts inside the device */}
        <div
          aria-hidden="true"
          className="pointer-events-none absolute -top-10 -right-10 -z-10 size-52 rounded-full opacity-50 blur-2xl"
          style={{ background: 'radial-gradient(circle, rgba(88, 180, 232, 0.45), transparent 70%)' }}
        />
        <div
          aria-hidden="true"
          className="pointer-events-none absolute -bottom-10 -left-10 -z-10 size-52 rounded-full opacity-45 blur-2xl"
          style={{ background: 'radial-gradient(circle, rgba(217, 114, 78, 0.42), transparent 70%)' }}
        />

        {/* Status Bar */}
        <div className="font-mono-num flex items-center justify-between px-5 pt-3 pb-1 text-[11px] text-neutral-400">
          <span>09:41</span>
          <span>Offline · 96%</span>
        </div>

        {/* App Topbar */}
        <div className="flex items-center justify-between px-3.5 pt-1 pb-2.5">
          <div>
            <p className="m-0 text-xs font-medium tracking-tight text-[#58b4e8]">{heading.eyebrow}</p>
            <h2 className="m-0 text-lg font-semibold tracking-tight text-white">{heading.title}</h2>
          </div>

          <div className="flex items-center gap-1.5">
            <GlassButton
              size="sm"
              className="!size-10 !px-0 rounded-full"
              aria-label="Open Focus Timer"
              onClick={onOpenTimer}
            >
              <Clock className="size-4" />
            </GlassButton>

            <GlassButton
              size="sm"
              className="!size-10 !px-0 rounded-full"
              aria-label="Quick add task"
              onClick={onOpenQuickAdd}
            >
              <Plus className="size-4" />
            </GlassButton>

            <GlassMenu>
              <GlassMenuTrigger aria-label="Dashboard options" className="!h-10 w-10 !px-0">
                <MoreHorizontal className="size-4" />
              </GlassMenuTrigger>
              <GlassMenuContent align="end">
                <GlassMenuRadioGroup
                  value={layoutMode}
                  onValueChange={(next: string) => {
                    setLayoutMode(next as LayoutMode);
                    toast('Layout updated', { description: next === 'grid' ? 'Grid cards enabled' : 'List rows enabled' });
                  }}
                >
                  <GlassMenuLabel>Layout</GlassMenuLabel>
                  <GlassMenuRadioItem value="list">
                    <CheckSquare className="size-4" />
                    View as List
                  </GlassMenuRadioItem>
                  <GlassMenuRadioItem value="grid">
                    <LayoutGrid className="size-4" />
                    View as Grid
                  </GlassMenuRadioItem>
                </GlassMenuRadioGroup>
                <GlassMenuSeparator />
                <GlassMenuCheckboxItem value="pin-momentum" checked={pinMomentum} onCheckedChange={setPinMomentum}>
                  <Pin className="size-4" />
                  Pin Momentum Card
                </GlassMenuCheckboxItem>
                <GlassMenuSeparator />
                <GlassMenuItem onSelect={sharePreview}>
                  <Share2 className="size-4" />
                  Share Preview
                </GlassMenuItem>
                <GlassMenuItem
                  onSelect={() => {
                    onResetDemo();
                    toast('Demo data reset');
                  }}
                >
                  <RotateCcw className="size-4" />
                  Reset Demo Tasks
                </GlassMenuItem>
              </GlassMenuContent>
            </GlassMenu>
          </div>
        </div>

        {/* Main Pager + Floating GlassTabBar */}
        <div className="relative flex min-h-0 flex-1 flex-col">
          <GlassTabBar<PhoneTab>
            aria-label="TDlxHT App Navigation"
            value={activeTab}
            onValueChange={onTabChange}
            surface="hybrid"
            style={{ width: '100%' }}
            className="absolute inset-x-3 bottom-3 z-20 !w-auto"
            items={[
              {
                value: 'today',
                label: 'Today',
                icon: (
                  <span className="grid size-7 place-items-center">
                    <Home className="size-[18px]" />
                  </span>
                ),
              },
              {
                value: 'plan',
                label: 'Plan',
                icon: (
                  <span className="grid size-7 place-items-center">
                    <CalendarDays className="size-[18px]" />
                  </span>
                ),
              },
              {
                value: 'tools',
                label: 'Tools',
                icon: (
                  <span className="grid size-7 place-items-center">
                    <Calculator className="size-[18px]" />
                  </span>
                ),
              },
              {
                value: 'insights',
                label: 'Insights',
                icon: (
                  <span className="grid size-7 place-items-center">
                    <BarChart3 className="size-[18px]" />
                  </span>
                ),
              },
            ]}
          >
            {/* Tab 0: Today */}
            <GlassTabBarPanel value="today" className="min-h-0 flex-1 overflow-y-auto px-3.5 pt-1 pb-24">
              {pinMomentum && (
                <GlassCard className="mb-3 rounded-2xl p-3.5">
                  <div className="flex items-center gap-3.5">
                    <div className="relative size-[66px] shrink-0">
                      <svg viewBox="0 0 84 84" className="size-full -rotate-90" aria-hidden="true">
                        <circle cx="42" cy="42" r="36" fill="none" stroke="rgba(255,255,255,0.12)" strokeWidth="7" />
                        <circle
                          cx="42"
                          cy="42"
                          r="36"
                          fill="none"
                          stroke="#58b4e8"
                          strokeWidth="7"
                          strokeLinecap="round"
                          strokeDasharray="226.2"
                          strokeDashoffset={dashOffset}
                          style={{ transition: 'stroke-dashoffset 420ms cubic-bezier(0.22, 1, 0.36, 1)' }}
                        />
                      </svg>
                      <span className="font-mono-num absolute inset-0 inline-flex items-center justify-center text-[13px] leading-none font-bold text-white">
                        <GlassCounter value={pct} />
                        <span>%</span>
                      </span>
                    </div>
                    <div className="min-w-0">
                      <strong className="block text-sm font-semibold text-white">Daily Momentum</strong>
                      <span className="text-xs text-neutral-300">
                        {doneTasks} of {totalTasks} tasks · {habits.length} habit streaks active
                      </span>
                    </div>
                  </div>
                </GlassCard>
              )}

              <div className="mt-2 mb-1.5 flex items-center justify-between px-0.5 text-xs font-semibold text-neutral-400">
                <span>Today&apos;s Tasks</span>
                <span className="font-mono-num">{totalTasks}</span>
              </div>

              <div className={layoutMode === 'grid' ? 'grid grid-cols-2 gap-2' : 'flex flex-col gap-2'}>
                {tasks.map((task) => {
                  const prioColor =
                    task.priority === 'URGENT'
                      ? 'text-red-400'
                      : task.priority === 'HIGH'
                        ? 'text-amber-400'
                        : 'text-neutral-400';

                  return (
                    <div
                      key={task.id}
                      className="flex min-h-[50px] items-center justify-between gap-2 rounded-2xl border border-white/12 bg-white/[0.06] px-2.5 py-2 transition-colors hover:bg-white/[0.09]"
                    >
                      <div className="min-w-0 flex-1">
                        <Checkbox
                          checked={task.done}
                          onChange={() => onToggleTask(task.id)}
                          label={task.title}
                          description={layoutMode === 'list' ? task.sub : undefined}
                          shape="circle"
                          size="sm"
                          color="#58b4e8"
                          theme="dark"
                        />
                      </div>
                      {layoutMode === 'list' && (
                        <span className={`font-mono-num shrink-0 text-[10px] font-semibold ${prioColor}`}>{task.priority}</span>
                      )}
                    </div>
                  );
                })}
              </div>

              <div className="mt-3.5 mb-1.5 flex items-center justify-between px-0.5 text-xs font-semibold text-neutral-400">
                <span>Habit Streaks Strip</span>
                <span>Tap to check in</span>
              </div>

              <div className="grid grid-cols-2 gap-2">
                {habits.map((h) => (
                  <button
                    key={h.id}
                    type="button"
                    onClick={() => onIncrementHabit(h.id)}
                    className="min-h-[52px] cursor-pointer rounded-2xl border border-white/12 bg-white/[0.06] p-2.5 text-left transition-colors hover:bg-white/[0.1] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#3291FF]"
                  >
                    <strong className="block text-xs font-semibold text-white">{h.name}</strong>
                    <span className="text-[11px] text-[#58b4e8]">
                      {h.current}/{h.target} {h.unit} · {h.streak}d
                    </span>
                  </button>
                ))}
              </div>
            </GlassTabBarPanel>

            {/* Tab 1: Plan */}
            <GlassTabBarPanel value="plan" className="min-h-0 flex-1 overflow-y-auto px-3.5 pt-1 pb-24">
              <div className="mb-3 flex justify-center">
                <GlassTabs<PlanSubtab>
                  aria-label="Plan View"
                  size="sm"
                  value={planSubtab}
                  onValueChange={setPlanSubtab}
                  options={[
                    { value: 'calendar', label: 'Calendar' },
                    { value: 'priorities', label: 'Priorities' },
                  ]}
                />
              </div>

              {planSubtab === 'calendar' ? (
                <div className="space-y-2.5">
                  <GlassCard className="rounded-2xl p-3">
                    <div className="mb-2 flex items-center justify-between text-xs font-semibold text-neutral-400">
                      <span>November 2026</span>
                      <span className="font-mono-num">Mon Start</span>
                    </div>
                    <div className="grid grid-cols-7 gap-1">
                      {['M', 'T', 'W', 'T', 'F', 'S', 'S'].map((wd, idx) => {
                        const dayNum = 11 + idx;
                        const selected = dayNum === selectedDay;
                        return (
                          <button
                            key={dayNum}
                            type="button"
                            onClick={() => setSelectedDay(dayNum)}
                            aria-pressed={selected}
                            className={`flex min-h-12 cursor-pointer flex-col items-center justify-center rounded-xl text-[11px] transition-colors ${
                              selected ? 'bg-[#58b4e8]/20 text-[#58b4e8]' : 'text-neutral-400 hover:bg-white/[0.06]'
                            }`}
                          >
                            <span>{wd}</span>
                            <strong className={`text-xs ${selected ? 'text-[#58b4e8]' : 'text-white'}`}>{dayNum}</strong>
                          </button>
                        );
                      })}
                    </div>
                  </GlassCard>

                  {agendaItems.length === 0 ? (
                    <GlassCard className="rounded-2xl p-4 text-center text-xs text-neutral-400">
                      No obligations scheduled for Nov {selectedDay}.
                    </GlassCard>
                  ) : (
                    agendaItems.map((item) => (
                      <GlassCard key={item.title} className="rounded-2xl p-3">
                        <div className="flex items-center justify-between gap-2">
                          <strong className="text-xs font-semibold text-white">{item.title}</strong>
                          <span className="font-mono-num text-[11px] text-[#58b4e8]">{item.time}</span>
                        </div>
                        <div className="mt-0.5 text-[11px] text-neutral-400">{item.tag} · Synchronized to Calendar</div>
                      </GlassCard>
                    ))
                  )}
                </div>
              ) : (
                <div className="space-y-2.5">
                  <GlassCard className="rounded-2xl p-3">
                    <strong className="block text-xs font-semibold text-white">Submit Capstone Milestone</strong>
                    <span className="text-[11px] text-neutral-400">Study · Due 18:00 · Alarm 15m · URGENT</span>
                  </GlassCard>
                  <GlassCard className="rounded-2xl p-3">
                    <strong className="block text-xs font-semibold text-white">Review Room Migration Schema</strong>
                    <span className="text-[11px] text-neutral-400">Work · 3/4 subtasks auto-complete · HIGH</span>
                  </GlassCard>
                  <GlassCard className="rounded-2xl p-3">
                    <strong className="block text-xs font-semibold text-white">Lab Equipment Checklist</strong>
                    <span className="text-[11px] text-neutral-400">College · Repeats Weekly · MEDIUM</span>
                  </GlassCard>
                </div>
              )}
            </GlassTabBarPanel>

            {/* Tab 2: Tools */}
            <GlassTabBarPanel value="tools" className="min-h-0 flex-1 overflow-y-auto px-3.5 pt-1 pb-24">
              <GlassCard className="mb-2.5 rounded-2xl p-3">
                <strong className="block text-xs font-semibold text-white">15 Utility Calculators</strong>
                <span className="text-[11px] text-neutral-400">Tap any tool to open the GlassDialog &amp; convert to a task.</span>
              </GlassCard>
              <div className="grid grid-cols-2 gap-2">
                {CALCULATORS.slice(0, 6).map((c) => (
                  <button
                    key={c.id}
                    type="button"
                    onClick={() => onOpenCalculator(c.id)}
                    className="min-h-[52px] cursor-pointer rounded-2xl border border-white/12 bg-white/[0.06] p-2.5 text-left text-xs font-semibold text-white transition-colors hover:bg-white/[0.11] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#3291FF]"
                  >
                    <span className="font-mono-num mr-1 text-[#58b4e8]">{c.num}</span>
                    {c.name}
                  </button>
                ))}
              </div>
            </GlassTabBarPanel>

            {/* Tab 3: Insights */}
            <GlassTabBarPanel value="insights" className="min-h-0 flex-1 overflow-y-auto px-3.5 pt-1 pb-24">
              <GlassCard className="mb-2.5 rounded-2xl p-3.5">
                <span className="block text-[11px] text-neutral-400">Productivity Score</span>
                <div className="font-mono-num mt-0.5 text-2xl font-bold text-white">
                  <GlassCounter value={Math.min(100, 75 + Math.round(pct * 0.25))} />
                  <span className="text-sm font-medium text-neutral-400">/100</span>
                </div>
              </GlassCard>
              <GlassCard className="rounded-2xl p-3.5">
                <strong className="block text-xs font-semibold text-white">7-Day Completion Trend</strong>
                <div className="mt-3 grid h-24 grid-cols-7 items-end gap-2" aria-hidden="true">
                  {TREND_DAYS.map((item, i) => (
                    <div key={`${item.day}-${i}`} className="flex h-full flex-col items-center justify-end gap-1">
                      <span
                        className="w-full rounded-md bg-[#58b4e8] transition-transform duration-500"
                        style={{
                          height: `${item.h}%`,
                          transform: activeTab === 'insights' ? 'scaleY(1)' : 'scaleY(0.2)',
                          transformOrigin: 'bottom',
                        }}
                      />
                      <span className="text-[10px] text-neutral-400">{item.day}</span>
                    </div>
                  ))}
                </div>
              </GlassCard>
            </GlassTabBarPanel>
          </GlassTabBar>
        </div>
      </div>
    </div>
  );
}
