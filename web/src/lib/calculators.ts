export type CalcCategory = 'finance' | 'academic' | 'productivity' | 'utility';

export type CalcField =
  | {
      key: string;
      label: string;
      type: 'number';
      default: number;
      min?: number;
      max?: number;
      step?: number;
    }
  | {
      key: string;
      label: string;
      type: 'text';
      default: string;
    }
  | {
      key: string;
      label: string;
      type: 'date';
      default: string | (() => string);
    }
  | {
      key: string;
      label: string;
      type: 'segmented';
      default: number;
      options: string[];
    };

export type CalcResultItem = {
  label: string;
  value: string;
};

export type CalcOutput = {
  results: CalcResultItem[];
  taskTitle: string;
  canCreateTask?: boolean;
};

export type CalculatorDef = {
  id: string;
  num: string;
  name: string;
  category: CalcCategory;
  desc: string;
  fields: CalcField[];
  compute: (values: Record<string, string | number>) => CalcOutput;
};

const fmt = (n: number) => {
  if (!Number.isFinite(n)) return '0';
  return n.toLocaleString(undefined, { maximumFractionDigits: 2 });
};

const fmtDur = (mins: number) => {
  if (!Number.isFinite(mins) || mins <= 0) return '0m';
  const m = Math.round(mins);
  const h = Math.floor(m / 60);
  return h > 0 ? `${h}h ${m % 60}m` : `${m % 60}m`;
};

function toLocalIsoDate(date: Date): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

function offsetDaysIso(offsetDays: number): string {
  const now = new Date();
  const d = new Date(now.getFullYear(), now.getMonth(), now.getDate() + offsetDays);
  return toLocalIsoDate(d);
}

/** Parses YYYY-MM-DD strictly in local time to prevent UTC timezone day-shift bugs. */
function parseLocalDate(iso: string | number | undefined): Date | null {
  if (typeof iso !== 'string') return null;
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(iso.trim());
  if (!match) return null;
  const year = Number(match[1]);
  const month = Number(match[2]) - 1;
  const day = Number(match[3]);
  const date = new Date(year, month, day);
  if (date.getFullYear() !== year || date.getMonth() !== month || date.getDate() !== day) {
    return null;
  }
  return date;
}

/** O(1) weekday count in [start, end) without looping over thousands of days. */
function countWeekdaysBetween(start: Date, end: Date): number {
  const msPerDay = 86_400_000;
  const totalDays = Math.round((end.getTime() - start.getTime()) / msPerDay);
  if (totalDays <= 0) return 0;

  const fullWeeks = Math.floor(totalDays / 7);
  let weekdays = fullWeeks * 5;
  const rem = totalDays % 7;
  const startDay = start.getDay();
  for (let i = 0; i < rem; i++) {
    const dow = (startDay + i) % 7;
    if (dow !== 0 && dow !== 6) weekdays += 1;
  }
  return weekdays;
}

export function getFieldDefault(field: CalcField): string | number {
  if (field.type === 'date' && typeof field.default === 'function') {
    return field.default();
  }
  return field.default as string | number;
}

export const CALCULATORS: CalculatorDef[] = [
  {
    id: 'emi',
    num: '01',
    name: 'Loan EMI',
    category: 'finance',
    desc: 'Principal, annual interest rate, and tenure calculation yielding monthly EMI and total interest.',
    fields: [
      { key: 'principal', label: 'Loan Principal', type: 'number', default: 500000, min: 0 },
      { key: 'rate', label: 'Annual Interest (%)', type: 'number', default: 8.5, step: 0.1, min: 0 },
      { key: 'months', label: 'Tenure (Months)', type: 'number', default: 36, min: 1 },
    ],
    compute(v) {
      const p = Math.max(0, Number(v.principal) || 0);
      const r = Math.max(0, Number(v.rate) || 0) / 12 / 100;
      const n = Math.max(1, Math.min(600, Math.round(Number(v.months) || 1)));
      const emi = r === 0 ? p / n : (p * r * Math.pow(1 + r, n)) / (Math.pow(1 + r, n) - 1);
      const total = emi * n;
      return {
        results: [
          { label: 'Monthly EMI', value: fmt(emi) },
          { label: 'Total Interest', value: fmt(Math.max(0, total - p)) },
          { label: 'Total Payment', value: fmt(total) },
          { label: 'Tenure', value: `${n} months` },
        ],
        taskTitle: `Pay monthly EMI (${fmt(emi)})`,
        canCreateTask: p > 0,
      };
    },
  },
  {
    id: 'split-bill',
    num: '02',
    name: 'Split Bill & Tip',
    category: 'finance',
    desc: 'Total bill, tip percentage, and headcount split with per-person breakdown.',
    fields: [
      { key: 'bill', label: 'Total Bill', type: 'number', default: 2400, min: 0 },
      { key: 'tip', label: 'Tip (%)', type: 'number', default: 10, min: 0 },
      { key: 'people', label: 'People', type: 'number', default: 4, min: 1 },
    ],
    compute(v) {
      const bill = Math.max(0, Number(v.bill) || 0);
      const tip = bill * (Math.max(0, Number(v.tip) || 0) / 100);
      const people = Math.max(1, Math.round(Number(v.people) || 1));
      const grand = bill + tip;
      return {
        results: [
          { label: 'Per Person', value: fmt(grand / people) },
          { label: 'Grand Total', value: fmt(grand) },
          { label: 'Tip Amount', value: fmt(tip) },
          { label: 'Group Size', value: `${people} people` },
        ],
        taskTitle: `Collect split bill (${fmt(grand / people)}/person)`,
        canCreateTask: grand > 0,
      };
    },
  },
  {
    id: 'gst',
    num: '03',
    name: 'GST Tax',
    category: 'finance',
    desc: 'Price inclusive/exclusive GST calculations with CGST/SGST breakdown.',
    fields: [
      { key: 'amount', label: 'Amount', type: 'number', default: 10000, min: 0 },
      { key: 'rate', label: 'GST Rate (%)', type: 'number', default: 18, min: 0 },
      { key: 'mode', label: 'Calculation Mode', type: 'segmented', default: 0, options: ['Add GST', 'Extract GST'] },
    ],
    compute(v) {
      const amt = Math.max(0, Number(v.amount) || 0);
      const rate = Math.max(0, Number(v.rate) || 0);
      const inc = Number(v.mode) === 1;
      const net = inc ? amt / (1 + rate / 100) : amt;
      const gst = inc ? amt - net : amt * (rate / 100);
      const total = inc ? amt : amt + gst;
      return {
        results: [
          { label: 'Total Price', value: fmt(total) },
          { label: 'Net Price', value: fmt(net) },
          { label: 'CGST + SGST', value: `${fmt(gst / 2)} + ${fmt(gst / 2)}` },
          { label: 'Total GST', value: fmt(gst) },
        ],
        taskTitle: `File GST invoice (${fmt(total)})`,
        canCreateTask: amt > 0,
      };
    },
  },
  {
    id: 'margin',
    num: '04',
    name: 'Margin & Markup',
    category: 'finance',
    desc: 'Cost and revenue analysis yielding profit margin and markup percentages.',
    fields: [
      { key: 'cost', label: 'Unit Cost', type: 'number', default: 650, min: 0 },
      { key: 'revenue', label: 'Selling Revenue', type: 'number', default: 1000, min: 0 },
    ],
    compute(v) {
      const c = Math.max(0, Number(v.cost) || 0);
      const r = Math.max(0, Number(v.revenue) || 0);
      const p = r - c;
      const margin = r > 0 ? (p / r) * 100 : 0;
      const markup = c > 0 ? (p / c) * 100 : 0;
      return {
        results: [
          { label: 'Profit Margin', value: `${margin.toFixed(2)}%` },
          { label: 'Markup %', value: `${markup.toFixed(2)}%` },
          { label: 'Gross Profit', value: fmt(p) },
          { label: 'Cost Ratio', value: `${r > 0 ? ((c / r) * 100).toFixed(1) : '0.0'}%` },
        ],
        taskTitle: `Review pricing margin (${margin.toFixed(1)}%)`,
        canCreateTask: r > 0,
      };
    },
  },
  {
    id: 'attendance',
    num: '05',
    name: 'Attendance Planner',
    category: 'academic',
    desc: 'Attended vs. total sessions calculator with target percentage attendance forecasts.',
    fields: [
      { key: 'attended', label: 'Classes Attended', type: 'number', default: 28, min: 0 },
      { key: 'total', label: 'Total Held', type: 'number', default: 40, min: 1 },
      { key: 'target', label: 'Target (%)', type: 'number', default: 75, min: 1, max: 99 },
    ],
    compute(v) {
      const att = Math.max(0, Math.round(Number(v.attended) || 0));
      const tot = Math.max(att, Math.max(1, Math.round(Number(v.total) || 1)));
      const targetPct = Math.min(99, Math.max(1, Number(v.target) || 75));
      const t = targetPct / 100;
      const cur = (att / tot) * 100;
      const forecast =
        cur >= targetPct
          ? `Can skip ${Math.max(0, Math.floor(att / t - tot))} class(es)`
          : `Attend next ${Math.max(1, Math.ceil((t * tot - att) / (1 - t)))}`;
      return {
        results: [
          { label: 'Current', value: `${cur.toFixed(1)}%` },
          { label: 'Target', value: `${targetPct}%` },
          { label: 'Forecast', value: forecast },
          { label: 'Sessions', value: `${att}/${tot}` },
        ],
        taskTitle: `Attendance: ${forecast}`,
        canCreateTask: true,
      };
    },
  },
  {
    id: 'cgpa',
    num: '06',
    name: 'CGPA Converter',
    category: 'academic',
    desc: 'Percentage conversion across 10-point and 4-point academic grading scales.',
    fields: [
      { key: 'cgpa', label: 'CGPA Score', type: 'number', default: 8.6, step: 0.05, min: 0, max: 10 },
      { key: 'scale', label: 'Grading Scale', type: 'segmented', default: 0, options: ['10-Point', '4-Point'] },
    ],
    compute(v) {
      const scale = Number(v.scale) === 1 ? 4 : 10;
      const cgpa = Math.min(scale, Math.max(0, Number(v.cgpa) || 0));
      const linear = (cgpa / scale) * 100;
      const pct = scale === 10 ? Math.min(100, cgpa * 9.5) : linear;
      const alt = scale === 10 ? (cgpa / 10) * 4 : (cgpa / 4) * 10;
      return {
        results: [
          { label: scale === 10 ? 'Percentage (×9.5)' : 'Percentage', value: `${pct.toFixed(2)}%` },
          { label: 'Linear %', value: `${linear.toFixed(2)}%` },
          { label: scale === 10 ? '4-Point Equiv.' : '10-Point Equiv.', value: alt.toFixed(2) },
          { label: 'Standing', value: linear >= 80 ? 'Distinction' : linear >= 60 ? 'First Class' : 'Pass' },
        ],
        taskTitle: `Record CGPA conversion (${pct.toFixed(1)}%)`,
        canCreateTask: true,
      };
    },
  },
  {
    id: 'discount',
    num: '07',
    name: 'Discount Savings',
    category: 'finance',
    desc: 'Original price and discount percentage analysis with final price and amount saved.',
    fields: [
      { key: 'price', label: 'Original Price', type: 'number', default: 3499, min: 0 },
      { key: 'discount', label: 'Discount (%)', type: 'number', default: 25, min: 0, max: 100 },
    ],
    compute(v) {
      const price = Math.max(0, Number(v.price) || 0);
      const disc = Math.min(100, Math.max(0, Number(v.discount) || 0));
      const saved = price * (disc / 100);
      return {
        results: [
          { label: 'Final Price', value: fmt(price - saved) },
          { label: 'Amount Saved', value: fmt(saved) },
          { label: 'Discount Rate', value: `${disc}%` },
          { label: 'Pay Ratio', value: `${(100 - disc).toFixed(1)}%` },
        ],
        taskTitle: `Purchase discounted item (${fmt(price - saved)})`,
        canCreateTask: price > 0,
      };
    },
  },
  {
    id: 'breakeven',
    num: '08',
    name: 'Break-Even',
    category: 'finance',
    desc: 'Fixed costs, price per unit, and variable cost calculations determining required volume.',
    fields: [
      { key: 'fixed', label: 'Fixed Costs', type: 'number', default: 50000, min: 0 },
      { key: 'price', label: 'Price / Unit', type: 'number', default: 400, min: 0 },
      { key: 'variable', label: 'Variable Cost / Unit', type: 'number', default: 150, min: 0 },
    ],
    compute(v) {
      const fixed = Math.max(0, Number(v.fixed) || 0);
      const price = Math.max(0, Number(v.price) || 0);
      const variable = Math.max(0, Number(v.variable) || 0);
      const contrib = price - variable;
      const profitable = contrib > 0;
      const units = profitable ? Math.ceil(fixed / contrib) : 0;
      return {
        results: [
          { label: 'Break-Even Units', value: profitable ? `${units} units` : 'Unprofitable' },
          { label: 'Break-Even Revenue', value: profitable ? fmt(units * price) : 'N/A' },
          { label: 'Unit Contribution', value: fmt(contrib) },
          { label: 'Contrib. Margin', value: price > 0 ? `${((contrib / price) * 100).toFixed(1)}%` : '0%' },
        ],
        taskTitle: profitable ? `Hit break-even milestone (${units} units)` : 'Review unit pricing (negative contribution)',
        canCreateTask: true,
      };
    },
  },
  {
    id: 'profit-loss',
    num: '09',
    name: 'Profit & Loss',
    category: 'finance',
    desc: 'Cost price, selling price, and quantity analysis with profit/loss margins.',
    fields: [
      { key: 'cp', label: 'Cost / Unit', type: 'number', default: 180, min: 0 },
      { key: 'sp', label: 'Selling / Unit', type: 'number', default: 250, min: 0 },
      { key: 'qty', label: 'Quantity', type: 'number', default: 40, min: 1 },
    ],
    compute(v) {
      const cp = Math.max(0, Number(v.cp) || 0);
      const sp = Math.max(0, Number(v.sp) || 0);
      const qty = Math.max(1, Math.round(Number(v.qty) || 1));
      const tc = cp * qty;
      const tr = sp * qty;
      const net = tr - tc;
      const pct = tc > 0 ? (net / tc) * 100 : 0;
      return {
        results: [
          { label: net >= 0 ? 'Net Profit' : 'Net Loss', value: fmt(Math.abs(net)) },
          { label: 'Return %', value: `${pct >= 0 ? '+' : ''}${pct.toFixed(2)}%` },
          { label: 'Total Revenue', value: fmt(tr) },
          { label: 'Total Cost', value: fmt(tc) },
        ],
        taskTitle: `Log P&L summary (${net >= 0 ? '+' : '-'}${fmt(Math.abs(net))})`,
        canCreateTask: qty > 0,
      };
    },
  },
  {
    id: 'pomodoro',
    num: '10',
    name: 'Pomodoro Planner',
    category: 'productivity',
    desc: 'Study sessions, focus duration, and break time calculator for scheduled study blocks.',
    fields: [
      { key: 'sessions', label: 'Study Sessions', type: 'number', default: 4, min: 1 },
      { key: 'focus', label: 'Focus (min)', type: 'number', default: 25, min: 5 },
      { key: 'rest', label: 'Break (min)', type: 'number', default: 5, min: 0 },
    ],
    compute(v) {
      const s = Math.max(1, Math.round(Number(v.sessions) || 1));
      const f = Math.max(1, Number(v.focus) || 25);
      const r = Math.max(0, Number(v.rest) || 0);
      const fm = s * f;
      const bm = Math.max(0, s - 1) * r;
      return {
        results: [
          { label: 'Total Block Time', value: fmtDur(fm + bm) },
          { label: 'Pure Focus Time', value: fmtDur(fm) },
          { label: 'Total Break Time', value: fmtDur(bm) },
          { label: 'Sessions', value: `${s} cycles` },
        ],
        taskTitle: `Complete ${s}×${f}m Pomodoro block`,
        canCreateTask: true,
      };
    },
  },
  {
    id: 'reading-time',
    num: '11',
    name: 'Reading Time Estimator',
    category: 'productivity',
    desc: 'Word count and reading speed (WPM) estimator for books and documents.',
    fields: [
      { key: 'words', label: 'Word Count', type: 'number', default: 4500, min: 1 },
      { key: 'wpm', label: 'Reading Speed (WPM)', type: 'number', default: 220, min: 20 },
    ],
    compute(v) {
      const w = Math.max(1, Math.round(Number(v.words) || 1));
      const wpm = Math.max(20, Math.round(Number(v.wpm) || 220));
      const mins = Math.ceil(w / wpm);
      const pages = Math.max(1, Math.round(w / 275));
      return {
        results: [
          { label: 'Estimated Time', value: fmtDur(mins) },
          { label: 'Approx. Pages', value: `${pages} pages` },
          { label: 'Pace', value: `${wpm} WPM` },
          { label: 'Words', value: w.toLocaleString() },
        ],
        taskTitle: `Read ${pages}-page document (~${fmtDur(mins)})`,
        canCreateTask: true,
      };
    },
  },
  {
    id: 'date-diff',
    num: '12',
    name: 'Date Difference',
    category: 'utility',
    desc: 'Working days, calendar days, weeks, and months between two dates.',
    fields: [
      { key: 'start', label: 'Start Date', type: 'date', default: () => offsetDaysIso(0) },
      { key: 'end', label: 'End Date', type: 'date', default: () => offsetDaysIso(35) },
    ],
    compute(v) {
      const d1 = parseLocalDate(v.start);
      const d2 = parseLocalDate(v.end);
      if (!d1 || !d2) {
        return {
          results: [
            { label: 'Calendar Days', value: 'Invalid date' },
            { label: 'Working Days', value: '—' },
            { label: 'Weeks', value: '—' },
            { label: 'Est. Months', value: '—' },
          ],
          taskTitle: 'Schedule milestone',
          canCreateTask: false,
        };
      }
      const minD = d1 <= d2 ? d1 : d2;
      const maxD = d1 <= d2 ? d2 : d1;
      const days = Math.round((maxD.getTime() - minD.getTime()) / 86_400_000);
      const work = countWeekdaysBetween(minD, maxD);
      return {
        results: [
          { label: 'Calendar Days', value: `${days} days` },
          { label: 'Working Days', value: `${work} days` },
          { label: 'Weeks', value: `${(days / 7).toFixed(1)} wks` },
          { label: 'Est. Months', value: `${(days / 30.44).toFixed(1)} mos` },
        ],
        taskTitle: `Schedule milestone (${work} working days)`,
        canCreateTask: true,
      };
    },
  },
  {
    id: 'exam-countdown',
    num: '13',
    name: 'Exam Countdown',
    category: 'academic',
    desc: 'Days, hours, and study target allocations remaining until scheduled exams.',
    fields: [
      { key: 'subject', label: 'Exam / Subject', type: 'text', default: 'Operating Systems Final' },
      { key: 'examDate', label: 'Exam Date', type: 'date', default: () => offsetDaysIso(28) },
      { key: 'hoursPerDay', label: 'Daily Study Hours', type: 'number', default: 3.5, step: 0.5, min: 0.5 },
    ],
    compute(v) {
      const now = new Date();
      const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
      const target = parseLocalDate(v.examDate);
      const rawDays = target ? Math.round((target.getTime() - today.getTime()) / 86_400_000) : 0;
      const days = Math.max(0, rawDays);
      const daily = Math.max(0, Number(v.hoursPerDay) || 0);
      const subj = String(v.subject || 'Exam').trim() || 'Exam';
      return {
        results: [
          { label: 'Days Remaining', value: rawDays < 0 ? 'Passed' : rawDays === 0 ? 'Today' : `${days} days` },
          { label: 'Hours Left', value: `${(days * 24).toLocaleString()} hrs` },
          { label: 'Study Budget', value: `${(days * daily).toFixed(1)} hrs` },
          { label: 'Daily Target', value: `${daily} hrs/day` },
        ],
        taskTitle: `Study for ${subj} (${daily}h/day)`,
        canCreateTask: Boolean(target) && rawDays >= 0,
      };
    },
  },
  {
    id: 'percent-change',
    num: '14',
    name: 'Percentage Change',
    category: 'utility',
    desc: 'Increase/decrease percentage analysis between initial and final values.',
    fields: [
      { key: 'initial', label: 'Initial Value', type: 'number', default: 120 },
      { key: 'final', label: 'Final Value', type: 'number', default: 156 },
    ],
    compute(v) {
      const a = Number(v.initial) || 0;
      const b = Number(v.final) || 0;
      const diff = b - a;
      const pct = a !== 0 ? (diff / Math.abs(a)) * 100 : 0;
      return {
        results: [
          { label: 'Percentage Change', value: a === 0 ? 'Undefined (0 base)' : `${pct > 0 ? '+' : ''}${pct.toFixed(2)}%` },
          { label: 'Direction', value: diff > 0 ? 'Increase' : diff < 0 ? 'Decrease' : 'No Change' },
          { label: 'Absolute Delta', value: `${diff > 0 ? '+' : ''}${fmt(diff)}` },
          { label: 'Multiplier', value: a !== 0 ? `${(b / a).toFixed(2)}×` : 'N/A' },
        ],
        taskTitle: `Verify ${pct.toFixed(1)}% metric change`,
        canCreateTask: a !== 0,
      };
    },
  },
  {
    id: 'unit-converter',
    num: '15',
    name: 'Unit Converter',
    category: 'utility',
    desc: 'Real-time unit conversions across Length, Weight, Temperature, and Data volume.',
    fields: [
      { key: 'group', label: 'Category', type: 'segmented', default: 0, options: ['Length', 'Weight', 'Temp', 'Data'] },
      { key: 'value', label: 'Input Value', type: 'number', default: 10, step: 0.1 },
    ],
    compute(v) {
      const val = Number(v.value) || 0;
      const idx = Number(v.group) || 0;
      let out1 = `${(val * 0.621371).toFixed(3)} miles`;
      let out2 = `${(val * 1000).toLocaleString()} meters`;
      let cat = 'LENGTH (km)';
      if (idx === 1) {
        cat = 'WEIGHT (kg)';
        out1 = `${(val * 2.20462).toFixed(3)} lbs`;
        out2 = `${(val * 1000).toLocaleString()} grams`;
      } else if (idx === 2) {
        cat = 'TEMP (°C)';
        out1 = `${((val * 9) / 5 + 32).toFixed(2)} °F`;
        out2 = `${(val + 273.15).toFixed(2)} K`;
      } else if (idx === 3) {
        cat = 'DATA (GB)';
        out1 = `${(val * 1024).toLocaleString()} MB`;
        out2 = `${(val / 1024).toFixed(4)} TB`;
      }
      return {
        results: [
          { label: 'Primary Conversion', value: out1 },
          { label: 'Secondary Scale', value: out2 },
          { label: 'Input Value', value: String(val) },
          { label: 'Category', value: cat },
        ],
        taskTitle: `Conversion note: ${out1}`,
        canCreateTask: true,
      };
    },
  },
];
