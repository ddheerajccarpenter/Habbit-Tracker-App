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
            <span className="font-mono-num text-xs font-medium text-[var(--accent)]">
              {tool.category.charAt(0).toUpperCase() + tool.category.slice(1)} · #{tool.num}
            </span>
            <GlassDialogTitle className="mt-1 font-serif-display text-2xl font-medium">{tool.name}</GlassDialogTitle>
          </div>
          <GlassDialogClose className="!size-10 !min-w-0 !px-0 rounded-full" aria-label="Close calculator">
            <X className="size-4" />
          </GlassDialogClose>
        </div>

        <GlassDialogDescription className="mt-1 text-sm text-[var(--ink-secondary)]">
          {tool.desc}
        </GlassDialogDescription>

        <div className="mt-4 grid grid-cols-1 gap-3 sm:grid-cols-2">
          {tool.fields.map((field) => (
            <div key={field.key} className={`flex flex-col gap-1.5 ${field.type === 'segmented' ? 'sm:col-span-2' : ''}`}>
              <label htmlFor={`calc-field-${tool.id}-${field.key}`} className="px-1 text-xs font-semibold text-[var(--ink-secondary)]">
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

        <div className="my-4 grid grid-cols-2 gap-3 rounded-2xl border border-[var(--hairline)] bg-[var(--surface-low)] p-4">
          {computed.results.map((r) => (
            <div key={r.label}>
              <span className="block text-xs font-medium text-[var(--ink-muted)]">{r.label}</span>
              <strong className="font-mono-num text-base font-semibold text-[var(--ink)]">{r.value}</strong>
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
            disabled={computed.canCreateTask === false}
            pendingLabel="Saving task"
            successLabel="Task added"
            resetAfter={1200}
            onAction={async () => {
              onCreateTask(computed.taskTitle, tool.name);
              window.setTimeout(() => {
                onOpenChange(false);
                toast('Task created from calculator', { description: computed.taskTitle });
              }, 380);
            }}
          >
            Create task from result
          </GlassActionButton>
        </GlassDialogFooter>
      </GlassDialogContent>
    </GlassDialog>
  );
}
