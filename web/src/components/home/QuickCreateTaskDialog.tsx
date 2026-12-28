import { useState, type FormEvent } from 'react';
import { Field, FieldLabel } from '@ui-sdk/react/field';
import { Plus, X } from 'lucide-react';
import { GlassButton, GlassTabs } from '@/components/liquid-glass';
import {
  GlassDialog,
  GlassDialogClose,
  GlassDialogContent,
  GlassDialogDescription,
  GlassDialogFooter,
  GlassDialogTitle,
} from '@/components/liquid-glass/glass-dialog';
import { GlassInput, GlassInputError } from '@/components/liquid-glass/glass-input';
import { toast } from '@/components/liquid-glass/glass-toast';
import type { DemoTask } from '@/lib/features';

export function QuickCreateTaskDialog({
  open,
  onOpenChange,
  onCreateTask,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onCreateTask: (task: DemoTask) => void;
}) {
  const [title, setTitle] = useState('');
  const [category, setCategory] = useState('Work');
  const [priority, setPriority] = useState<DemoTask['priority']>('MEDIUM');

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    const trimmed = title.trim();
    if (!trimmed) return;
    onCreateTask({
      id: `t-${Date.now()}`,
      title: trimmed,
      sub: `${category.trim() || 'Inbox'} · Offline Task`,
      priority,
      done: false,
    });
    setTitle('');
    setPriority('MEDIUM');
    onOpenChange(false);
    toast('Task created', { description: `${trimmed} (${priority})` });
  };

  return (
    <GlassDialog open={open} onOpenChange={onOpenChange}>
      <GlassDialogContent className="max-w-md">
        <div className="flex items-start justify-between gap-3">
          <div>
            <span className="font-mono-num text-xs tracking-wider text-[var(--accent)] uppercase">Quick Create Sheet</span>
            <GlassDialogTitle className="mt-1 font-serif-display text-2xl font-medium">New Task</GlassDialogTitle>
          </div>
          <GlassDialogClose className="!size-10 !min-w-0 !px-0 rounded-full" aria-label="Close new task dialog">
            <X className="size-4" />
          </GlassDialogClose>
        </div>

        <GlassDialogDescription className="mt-1 text-sm text-neutral-600 dark:text-neutral-400">
          Add an offline task directly to the interactive Today dashboard preview.
        </GlassDialogDescription>

        <form onSubmit={handleSubmit} className="mt-4 flex flex-col gap-4">
          <Field name="taskTitle" className="relative flex flex-col gap-1.5">
            <FieldLabel className="px-1 text-xs font-semibold text-neutral-700 dark:text-neutral-300">Task Title</FieldLabel>
            <GlassInput
              id="quick-task-title"
              name="taskTitle"
              size="lg"
              required
              value={title}
              onValueChange={setTitle}
              placeholder="Prepare weekly sprint agenda"
              clearLabel="Clear task title"
              className="w-full"
            />
            <GlassInputError match="valueMissing">Enter a task title.</GlassInputError>
          </Field>

          <Field name="taskCategory" className="flex flex-col gap-1.5">
            <FieldLabel className="px-1 text-xs font-semibold text-neutral-700 dark:text-neutral-300">Category</FieldLabel>
            <GlassInput
              id="quick-task-category"
              name="taskCategory"
              size="md"
              value={category}
              onValueChange={setCategory}
              placeholder="Work, Study, Personal..."
              clearLabel="Clear category"
              className="w-full"
            />
          </Field>

          <div className="flex flex-col gap-1.5">
            <span className="px-1 text-xs font-semibold text-neutral-700 dark:text-neutral-300">Priority Tier</span>
            <GlassTabs<DemoTask['priority']>
              aria-label="Priority Tier"
              size="sm"
              className="self-start"
              value={priority}
              onValueChange={setPriority}
              options={[
                { value: 'LOW', label: 'Low' },
                { value: 'MEDIUM', label: 'Medium' },
                { value: 'HIGH', label: 'High' },
                { value: 'URGENT', label: 'Urgent' },
              ]}
            />
          </div>

          <GlassDialogFooter>
            <GlassDialogClose>Cancel</GlassDialogClose>
            <GlassButton
              type="submit"
              material="tinted"
              size="md"
              className="bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
              icon={<Plus />}
              iconPosition="start"
            >
              Add Task
            </GlassButton>
          </GlassDialogFooter>
        </form>
      </GlassDialogContent>
    </GlassDialog>
  );
}
