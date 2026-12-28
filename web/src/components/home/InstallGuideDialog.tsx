import { Download, X } from 'lucide-react';
import { GlassButton } from '@/components/liquid-glass';
import {
  GlassDialog,
  GlassDialogClose,
  GlassDialogContent,
  GlassDialogDescription,
  GlassDialogFooter,
  GlassDialogTitle,
} from '@/components/liquid-glass/glass-dialog';
import { useReleaseInfo } from '@/lib/release';

export function InstallGuideDialog({
  open,
  onOpenChange,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
}) {
  const release = useReleaseInfo();

  return (
    <GlassDialog open={open} onOpenChange={onOpenChange}>
      <GlassDialogContent className="max-w-lg">
        <div className="flex items-start justify-between gap-3">
          <div>
            <span className="font-mono-num text-xs tracking-wider text-[var(--accent)] uppercase">Android Installation</span>
            <GlassDialogTitle className="mt-1 font-serif-display text-2xl font-medium">
              Installing TDlxHT v{release.version}
            </GlassDialogTitle>
          </div>
          <GlassDialogClose className="!size-10 !min-w-0 !px-0 rounded-full" aria-label="Close installation guide">
            <X className="size-4" />
          </GlassDialogClose>
        </div>

        <GlassDialogDescription className="mt-1 text-sm text-neutral-600 dark:text-neutral-400">
          Supports Android 8.0 Oreo (API 26) through Android 16 (API 36), signed and tracker-free.
        </GlassDialogDescription>

        <ol className="my-4 list-decimal space-y-2.5 pl-5 text-sm text-neutral-700 dark:text-neutral-300">
          <li>
            Download <code className="rounded bg-black/8 px-1.5 py-0.5 font-mono-num text-xs dark:bg-white/10">{release.filename}</code> onto your Android device.
          </li>
          <li>Open the APK file from Downloads or your Android Files app.</li>
          <li>
            Allow <em>Install unknown apps</em> if prompted, then tap <strong>Install</strong>.
          </li>
          <li>
            Future releases sync cleanly via <code className="rounded bg-black/8 px-1.5 py-0.5 font-mono-num text-xs dark:bg-white/10">version.json</code> inside{' '}
            <code className="rounded bg-black/8 px-1.5 py-0.5 font-mono-num text-xs dark:bg-white/10">AppUpdateManager</code>.
          </li>
        </ol>

        <GlassDialogFooter>
          <GlassDialogClose>Close</GlassDialogClose>
          <GlassButton
            asChild
            material="tinted"
            size="md"
            className="bg-[#b84a27] text-white dark:bg-[#d9724e] dark:text-[#141210]"
            icon={<Download />}
            iconPosition="start"
          >
            <a href={release.apkUrl} download={release.filename}>
              Download APK
            </a>
          </GlassButton>
        </GlassDialogFooter>
      </GlassDialogContent>
    </GlassDialog>
  );
}
