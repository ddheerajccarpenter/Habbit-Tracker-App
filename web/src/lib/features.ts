export type DemoTask = {
  id: string;
  title: string;
  sub: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';
  done: boolean;
};

export type DemoHabit = {
  id: string;
  name: string;
  current: number;
  target: number;
  unit: string;
  streak: number;
};

export const INITIAL_TASKS: DemoTask[] = [
  { id: 't1', title: 'Review Q4 Budget & Loan EMI', sub: 'Work · Due 14:30 · Alarm 15m', priority: 'HIGH', done: true },
  { id: 't2', title: 'Finish Mobile Architecture Notes', sub: 'Study · 3/3 subtasks done', priority: 'URGENT', done: true },
  { id: 't3', title: 'Evening Grocery Checklist', sub: 'Shopping · Offline Ready', priority: 'MEDIUM', done: false },
];

export const INITIAL_HABITS: DemoHabit[] = [
  { id: 'h1', name: 'Hydration', current: 2, target: 4, unit: 'sessions', streak: 14 },
  { id: 'h2', name: 'Deep Reading', current: 20, target: 30, unit: 'pages', streak: 9 },
];

export const AGENDA_BY_DAY: Record<number, { title: string; time: string; tag: string }[]> = {
  11: [{ title: 'Weekly Habit Audit', time: '09:00', tag: 'Personal' }],
  12: [{ title: 'Database Migration Check', time: '15:00', tag: 'Work' }],
  13: [
    { title: 'Review Q4 Budget & Loan EMI', time: '14:30', tag: 'Work' },
    { title: 'Evening Grocery Checklist', time: '19:00', tag: 'Shopping' },
  ],
  14: [{ title: 'Algorithm Problem Set', time: '10:00', tag: 'Study' }],
  15: [{ title: 'Sunday Weekly Reset', time: '18:30', tag: 'Personal' }],
};

export type FeatureKey = 'tasks' | 'habits' | 'calendar' | 'system';

export const FEATURES: Record<
  FeatureKey,
  {
    badge: string;
    title: string;
    desc: string;
    bullets: string[];
    specs: [string, string][];
  }
> = {
  tasks: {
    badge: 'TaskListScreen & TaskDetailEditScreen',
    title: 'Priority Triage, Subtask Auto-Completion & Back-Guards',
    desc: 'Organize obligations across 4 discrete priority levels with default and custom categories, repeating rules, swipe gestures, and List/Grid layout modes.',
    bullets: [
      '4 Priority tiers (LOW, MEDIUM, HIGH, URGENT) with dedicated color accents & sort weights.',
      'Hierarchical subtask checklist with optional auto-complete parent (autoMarkTaskOnSubtasksDone).',
      'Configurable reminder lead times (0m, 5m, 15m, 30m, 1h) and 12h/24h time pickers.',
      'Reactive isDirty telemetry intercepts Back navigation with a discard confirmation modal.',
    ],
    specs: [
      ['View Modes', 'High-Density List & Grid'],
      ['Repeat Rules', 'NONE, DAILY, WEEKLY, MONTHLY, YEARLY'],
      ['Swipe Actions', 'Swipe-to-Complete & Swipe-to-Delete'],
      ['Preset Tags', 'Work, Personal, Urgent!, Study, Shopping, College'],
    ],
  },
  habits: {
    badge: 'HabitListScreen & HabitDetailEditScreen',
    title: 'Streak Math Respecting Custom Rest Schedules',
    desc: 'Build lasting habits with quantifiable multi-session targets, automatically distributed daily alerts, and streak tracking that never breaks on rest days.',
    bullets: [
      'Supports EVERY_DAY, WEEKDAYS, WEEKLY, and CUSTOM interval frequencies.',
      'Quantifiable metrics with custom units (e.g., 4 sessions, 2.5 liters, 30 pages).',
      'Automatically distributes multiple alert times throughout the day based on session target counts.',
      'Real-time streak analysis plus matching isDirty unsaved changes guard.',
    ],
    specs: [
      ['Frequencies', 'Every Day, Weekdays, Weekly, Custom'],
      ['Multi-Session', 'Distributed intraday alert scheduling'],
      ['Home Strip', 'Horizontal check-in matrix with counters'],
      ['Edit Guard', 'Discard confirmation on back press'],
    ],
  },
  calendar: {
    badge: 'CalendarScreen',
    title: 'Unified Agenda Matrix Across Tasks, Habits & Overdue Items',
    desc: 'Fluidly transition between Month grid, Week carousel strip, and chronological Day agenda with independent visibility preferences.',
    bullets: [
      'Month grid, Week carousel strip, and Day agenda views.',
      'Customizable start of week (MONDAY vs. SUNDAY) preference.',
      'Independent toggles to show or hide completed tasks, completed habits, and overdue obligations.',
      'Chronological day-by-day listing driven directly by Room Kotlin Flows.',
    ],
    specs: [
      ['Calendar Views', 'Month · Week · Day'],
      ['Week Start', 'Monday or Sunday'],
      ['Visibility', 'Completed & Overdue toggles'],
      ['Data Layer', 'Reactive SQLite Flows'],
    ],
  },
  system: {
    badge: 'SettingsScreen, Diagnostics & Background Services',
    title: 'Exact Alarms, Shake Gestures, Dual Audio & OTA Updates',
    desc: 'Built for real Android dependability: exact Doze-safe reminders, accelerometer shake shortcuts, JSON backups, system diagnostics, and automated updates.',
    bullets: [
      'Theme selection (SYSTEM, LIGHT, DARK) and clock format (12h vs. 24h).',
      'Dual notification chime selector (Sound One vs. Sound Two) + in-app micro UI acoustics & haptics.',
      'ShakeDetectionService triggers Create Task, Focus Timer, or Quick Chooser via Accelerometer.',
      'Full schema-validated JSON export/restore + AppUpdateManager remote APK updater via version.json.',
    ],
    specs: [
      ['Exact Alarms', 'AlarmManager.setExactAndAllowWhileIdle()'],
      ['Sensors', 'Accelerometer Low-Pass Peak Detection'],
      ['Backup', 'Atomic JSON Export & Restore'],
      ['Diagnostics', 'Cloud Sync, DB Counts & Sensor Status'],
    ],
  },
};
