import { useEffect, useRef, useState } from 'react';
import { X } from 'lucide-react';
import { GlassButton, GlassTabs } from '@/components/liquid-glass';
import {
  GlassDialog,
  GlassDialogClose,
  GlassDialogContent,
  GlassDialogDescription,
  GlassDialogFooter,
  GlassDialogTitle,
} from '@/components/liquid-glass/glass-dialog';
import { toast } from '@/components/liquid-glass/glass-toast';

type PresetKey = '15' | '25' | '45';

function playCompletionChime() {
  try {
    const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return;
    const ctx = new AudioCtx();
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(587.33, ctx.currentTime);
    osc.frequency.exponentialRampToValueAtTime(880, ctx.currentTime + 0.16);
    gain.gain.setValueAtTime(0.16, ctx.currentTime);
    gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.6);
    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start();
    osc.stop(ctx.currentTime + 0.6);
  } catch {
    // Ignore blocked audio context
  }
}

export function FocusTimerDialog({
  open,
  onOpenChange,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
}) {
  const [preset, setPreset] = useState<PresetKey>('25');
  const [remaining, setRemaining] = useState(25 * 60);
  const [running, setRunning] = useState(false);
  const [completed, setCompleted] = useState(false);
  const intervalRef = useRef<number | null>(null);

  const duration = Number(preset) * 60;

  useEffect(() => {
    if (!running) {
      if (intervalRef.current !== null) {
        window.clearInterval(intervalRef.current);
        intervalRef.current = null;
      }
      return;
    }

    intervalRef.current = window.setInterval(() => {
      setRemaining((prev) => {
        if (prev <= 1) {
          setRunning(false);
          setCompleted(true);
          playCompletionChime();
          toast('Focus session complete', {
            description: `${preset}-minute Pomodoro finished. Take a short mindful break.`,
          });
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => {
      if (intervalRef.current !== null) {
        window.clearInterval(intervalRef.current);
        intervalRef.current = null;
      }
    };
  }, [running, preset]);

  const handlePresetChange = (next: PresetKey) => {
    setRunning(false);
    setCompleted(false);
    setPreset(next);
    setRemaining(Number(next) * 60);
  };

  const handleReset = () => {
    setRunning(false);
    setCompleted(false);
    setRemaining(duration);
  };

  const mins = Math.floor(remaining / 60);
  const secs = remaining % 60;
  const formattedTime = `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
  const circumference = 188.5;
  const progress = duration > 0 ? 1 - remaining / duration : 0;
  const dashOffset = circumference - circumference * progress;

  const statusText = completed
    ? 'Session completed! Take a 5m break.'
    : running
      ? 'Session active · Zero distractions'
      : remaining < duration
        ? 'Focus paused'
        : 'Ready for distraction-free focus';

  return (
    <GlassDialog open={open} onOpenChange={onOpenChange}>
      <GlassDialogContent className="max-w-md">
        <div className="flex items-start justify-between gap-3">
          <div>
            <span className="font-mono-num text-xs tracking-wider text-[var(--accent)] uppercase">Focus Timer Dialog</span>
            <GlassDialogTitle className="mt-1 font-serif-display text-2xl font-medium">Deep Focus Session</GlassDialogTitle>
          </div>
          <GlassDialogClose className="!size-10 !min-w-0 !px-0 rounded-full" aria-label="Close focus timer">
            <X className="size-4" />
          </GlassDialogClose>
        </div>

        <GlassDialogDescription className="mt-1 text-sm text-neutral-600 dark:text-neutral-400">
          Offline Pomodoro cadence synchronized with TDlxHT focus sessions.
        </GlassDialogDescription>

        <div className="my-4 flex items-center justify-center gap-5 rounded-2xl border border-black/10 bg-black/[0.04] p-5 dark:border-white/10 dark:bg-white/[0.04]">
          <svg className="size-[72px] -rotate-90" viewBox="0 0 72 72" aria-hidden="true">
            <circle cx="36" cy="36" r="30" fill="none" stroke="currentColor" strokeOpacity={0.14} strokeWidth="6" />
            <circle
              cx="36"
              cy="36"
              r="30"
              fill="none"
              stroke="var(--accent)"
              strokeWidth="6"
              strokeLinecap="round"
              strokeDasharray={circumference}
              strokeDashoffset={dashOffset}
              style={{ transition: 'stroke-dashoffset 400ms linear' }}
            />
          </svg>
          <div>
            <strong className="font-mono-num block text-4xl leading-none font-semibold tracking-tight">{formattedTime}</strong>
            <span className="mt-1.5 block text-xs text-neutral-600 dark:text-neutral-400">{statusText}</span>
          </div>
        </div>

        <div className="mb-4 flex justify-center">
          <GlassTabs<PresetKey>
            aria-label="Timer duration presets"
            size="sm"
            value={preset}
            onValueChange={handlePresetChange}
            options={[
              { value: '15', label: '15m Sprint' },
              { value: '25', label: '25m Pomodoro' },
              { value: '45', label: '45m Deep' },
            ]}
          />
        </div>

        <GlassDialogFooter>
          <GlassButton size="md" onClick={handleReset}>
            Reset
          </GlassButton>
          <GlassButton
            size="md"
            material="tinted"
            className="bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
            onClick={() => {
              if (remaining === 0) {
                setRemaining(duration);
                setCompleted(false);
              }
              setRunning((r) => !r);
            }}
          >
            {running ? 'Pause Focus' : remaining < duration && remaining > 0 ? 'Resume Focus' : 'Start Focus'}
          </GlassButton>
        </GlassDialogFooter>
      </GlassDialogContent>
    </GlassDialog>
  );
}
