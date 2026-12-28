import { useEffect, useState } from 'react';
import { RotateCcw, X } from 'lucide-react';
import { GlassActionButton, GlassButton, GlassTabs } from '@/components/liquid-glass';
import {
  GlassDialog,
  GlassDialogClose,
  GlassDialogContent,
  GlassDialogDescription,
  GlassDialogFooter,
  GlassDialogTitle,
} from '@/components/liquid-glass/glass-dialog';
import { GlassInput } from '@/components/liquid-glass/glass-input';
import { toast } from '@/components/liquid-glass/glass-toast';
import { getFieldDefault, type CalculatorDef } from '@/lib/calculators';

function initialValuesFor(tool: CalculatorDef | null): Record<string, string | number> {
  if (!tool) return {};
  const init: Record<string, string | number> = {};
  for (const field of tool.fields) {
    init[field.key] = getFieldDefault(field);
  }
  return init;
}

export function CalculatorDialog({
  tool,
  open,
  onOpenChange,
  onCreateTask,
}: {
  tool: CalculatorDef | null;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onCreateTask: (title: string, sourceTool: string) => void;
}) {
  const [values, setValues] = useState<Record<string, string | number>>(() => initialValuesFor(tool));

  useEffect(() => {
    if (open && tool) {
      setValues(initialValuesFor(tool));
    }
  }, [open, tool]);

  if (!tool) return null;

  const computed = tool.compute(values);

  return (
    <GlassDialog open={open} onOpenChange={onOpenChange}>
      <GlassDialogContent className="max-w-xl">
        <div className="flex items-start justify-between gap-3">
          <div>
            <span className="font-mono-num text-xs tracking-wider text-[var(--accent)] uppercase">
              {tool.category.toUpperCase()} · #{tool.num}
            </span>
            <GlassDialogTitle className="mt-1 font-serif-display text-2xl font-medium">{tool.name}</GlassDialogTitle>
          </div>
          <GlassDialogClose className="!size-10 !min-w-0 !px-0 rounded-full" aria-label="Close calculator">
            <X className="size-4" />
          </GlassDialogClose>
        </div>

        <GlassDialogDescription className="mt-1 text-sm text-neutral-600 dark:text-neutral-400">
          {tool.desc}
        </GlassDialogDescription>

        <div className="mt-4 grid grid-cols-1 gap-3 sm:grid-cols-2">
          {tool.fields.map((field) => (
            <div key={field.key} className={`flex flex-col gap-1.5 ${field.type === 'segmented' ? 'sm:col-span-2' : ''}`}>
              <label htmlFor={`calc-field-${tool.id}-${field.key}`} className="px-1 text-xs font-semibold text-neutral-700 dark:text-neutral-300">
                {field.label}
              </label>
              {field.type === 'segmented' ? (
                <GlassTabs<string>
                  aria-label={field.label}
                  size="sm"
                  className="self-start"
                  value={String(values[field.key] ?? field.default)}
                  onValueChange={(val) => setValues((prev) => ({ ...prev, [field.key]: Number(val) }))}
                  options={field.options.map((opt, idx) => ({ value: String(idx), label: opt }))}
                />
              ) : (
                <GlassInput
                  id={`calc-field-${tool.id}-${field.key}`}
                  size="md"
                  type={field.type}
                  value={String(values[field.key] ?? '')}
                  min={field.type === 'number' ? field.min : undefined}
                  max={field.type === 'number' ? field.max : undefined}
                  step={field.type === 'number' ? field.step : undefined}
                  clearable={field.type === 'text'}
                  onValueChange={(nextVal: string) => setValues((prev) => ({ ...prev, [field.key]: nextVal }))}
                  className="w-full"
                />
              )}
            </div>
          ))}
        </div>

        <div className="my-4 grid grid-cols-2 gap-3 rounded-2xl border border-black/10 bg-black/[0.04] p-4 dark:border-white/10 dark:bg-white/[0.04]">
          {computed.results.map((r) => (
            <div key={r.label}>
              <span className="block text-[11px] font-medium text-neutral-500 dark:text-neutral-400">{r.label}</span>
              <strong className="font-mono-num text-base font-semibold text-neutral-950 dark:text-white">{r.value}</strong>
            </div>
          ))}
        </div>

        <GlassDialogFooter>
          <GlassButton
            size="md"
            icon={<RotateCcw />}
            iconPosition="start"
            onClick={() => setValues(initialValuesFor(tool))}
          >
            Reset
          </GlassButton>
          <GlassActionButton
            size="md"
            material="tinted"
            className="bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
            disabled={computed.canCreateTask === false}
            pendingLabel="Saving Task"
            successLabel="Task Added"
            resetAfter={1200}
            onAction={async () => {
              onCreateTask(computed.taskTitle, tool.name);
              window.setTimeout(() => {
                onOpenChange(false);
                toast('Task created from calculator', { description: computed.taskTitle });
              }, 380);
            }}
          >
            + Create Task from Result
          </GlassActionButton>
        </GlassDialogFooter>
      </GlassDialogContent>
    </GlassDialog>
  );
}
