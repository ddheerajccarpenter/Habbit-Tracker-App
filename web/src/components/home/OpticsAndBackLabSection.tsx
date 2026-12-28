import { useState, type CSSProperties } from 'react';
import { Play } from 'lucide-react';
import { GlassButton, GlassCard, GlassTabs } from '@/components/liquid-glass';
import { RangeSlider } from '@/components/liquid-glass/controls/RangeSlider';
import { Switch } from '@/components/liquid-glass/controls/Switch';
import { useTheme } from '@/lib/theme';

type SurfaceDemo = 'liquid' | 'frosted' | 'hybrid' | 'clear';

const MARQUEE_COLOURS = ['#0a84ff', '#b84a27', '#30d158', '#ff375f', '#ffd60a', '#58b4e8'];

const FADE_MASK: CSSProperties = {
  maskImage: `url("data:image/svg+xml,${encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 1" preserveAspectRatio="none"><linearGradient id="f"><stop offset="0" stop-opacity="0"/><stop offset=".12"/><stop offset=".88"/><stop offset="1" stop-opacity="0"/></linearGradient><rect width="100" height="1" fill="url(#f)"/></svg>',
  )}")`,
  WebkitMaskImage: `url("data:image/svg+xml,${encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 1" preserveAspectRatio="none"><linearGradient id="f"><stop offset="0" stop-opacity="0"/><stop offset=".12"/><stop offset=".88"/><stop offset="1" stop-opacity="0"/></linearGradient><rect width="100" height="1" fill="url(#f)"/></svg>',
  )}")`,
  maskSize: '100% 100%',
  WebkitMaskSize: '100% 100%',
  maskRepeat: 'no-repeat',
  WebkitMaskRepeat: 'no-repeat',
};

function MarqueeRow({ shift, seconds, reverse = false }: { shift: number; seconds: number; reverse?: boolean }) {
  const pills = [...MARQUEE_COLOURS, ...MARQUEE_COLOURS].map((_, i) => MARQUEE_COLOURS[(i + shift) % MARQUEE_COLOURS.length]);
  return (
    <div
      data-glass-marquee
      className="flex w-max"
      style={{ '--glass-marquee-duration': `${seconds}s`, animationDirection: reverse ? 'reverse' : undefined } as CSSProperties}
    >
      {[0, 1].map((half) => (
        <div key={half} className="flex gap-2.5 pr-2.5">
          {pills.map((colour, i) => (
            <span key={i} className="h-9 w-20 shrink-0 rounded-full" style={{ background: colour }} />
          ))}
        </div>
      ))}
    </div>
  );
}

export function OpticsAndBackLabSection() {
  const { isDark } = useTheme();
  const [surface, setSurface] = useState<SurfaceDemo>('liquid');
  const [intensity, setIntensity] = useState(6);
  const [enableFrost, setEnableFrost] = useState(true);
  const [enableRim, setEnableRim] = useState(true);
  const [enableLens, setEnableLens] = useState(true);
  const [backProgress, setBackProgress] = useState(0);

  const frac = backProgress / 100;
  const accentColor = isDark ? '#d9724e' : '#b84a27';

  const cardSurfaceProp = surface === 'liquid' ? 'liquid' : surface;
  const blurAmount = enableFrost ? (surface === 'clear' ? 0 : Number((intensity * 0.9).toFixed(1))) : 0;
  const tintAmount = surface === 'clear' ? 0 : enableFrost ? Number((0.18 + intensity * 0.055).toFixed(2)) : 0.08;

  const opticsOverride =
    surface === 'liquid'
      ? {
          refraction: enableLens ? Number((0.6 + intensity * 0.14).toFixed(2)) : 0,
          dispersion: enableLens ? Number((0.08 + intensity * 0.035).toFixed(2)) : 0,
          magnify: enableLens ? 0.12 : 0,
          light: enableRim ? 1 : 0,
          rim: enableRim ? 1.2 : 0,
          fresnel: enableRim ? 1.15 : 0,
          borderAlpha: enableRim ? 0.42 : 0,
          frostMix: enableFrost ? 1 : 0,
        }
      : undefined;

  return (
    <section id="physics" className="border-t border-[var(--hairline)] px-4 py-16">
      <div className="mx-auto w-full max-w-[1160px]">
        <div className="mb-8 flex flex-wrap items-end justify-between gap-5">
          <div>
            <span className="font-mono-num mb-1.5 block text-xs tracking-wide text-[var(--accent)]">04 · ENGINEERING OPTICS</span>
            <h2 className="font-serif-display m-0 text-3xl font-medium tracking-tight sm:text-4xl">
              WebGL2 Liquid Glass &amp; Predictive Back.
            </h2>
          </div>
          <p className="m-0 max-w-md text-sm text-[var(--ink-secondary)]">
            Tune live WebGL2 refraction, frost, and specular rim parameters, or scrub Android Predictive Back stack
            translation with rolling spring counters.
          </p>
        </div>

        <div className="grid grid-cols-1 gap-5 lg:grid-cols-2">
          {/* Left: Real WebGL2 Liquid Glass Lab */}
          <GlassCard className="flex flex-col justify-between p-6 sm:p-7">
            <div>
              <span className="font-mono-num text-xs tracking-wide text-[var(--accent)] uppercase">WebGL2 Optical Engine</span>
              <h3 className="font-serif-display mt-1.5 mb-3 text-2xl font-medium">Surface, Refraction &amp; Specular Rim</h3>

              <div className="mb-4">
                <GlassTabs<SurfaceDemo>
                  aria-label="Glass Surface Mode"
                  size="sm"
                  value={surface}
                  onValueChange={setSurface}
                  options={[
                    { value: 'liquid', label: 'Liquid' },
                    { value: 'hybrid', label: 'Hybrid' },
                    { value: 'frosted', label: 'Frosted' },
                    { value: 'clear', label: 'Clear' },
                  ]}
                />
              </div>

              <div className="mb-4">
                <RangeSlider
                  label="Glass Intensity"
                  value={intensity}
                  onChange={setIntensity}
                  min={1}
                  max={10}
                  step={1}
                  size="md"
                  color={accentColor}
                  startIcon="moon"
                  endIcon="sun"
                />
              </div>

              <div className="mb-5 grid grid-cols-1 gap-3 sm:grid-cols-3">
                <Switch
                  label="Frost Blur"
                  checked={enableFrost}
                  onChange={setEnableFrost}
                  size="sm"
                  color={accentColor}
                />
                <Switch
                  label="Specular Rim"
                  checked={enableRim}
                  onChange={setEnableRim}
                  size="sm"
                  color={accentColor}
                />
                <Switch
                  label="Lens Bend"
                  checked={enableLens}
                  onChange={setEnableLens}
                  size="sm"
                  color={accentColor}
                />
              </div>
            </div>

            <div className="relative isolate flex h-44 items-center justify-center overflow-hidden rounded-2xl border border-black/15 bg-[#1a222d] dark:border-white/15">
              <div aria-hidden="true" className="pointer-events-none absolute inset-0 flex flex-col justify-center gap-3 overflow-hidden" style={FADE_MASK}>
                <MarqueeRow shift={0} seconds={28} />
                <MarqueeRow shift={3} seconds={34} reverse />
              </div>

              <GlassCard
                key={surface}
                live
                surface={cardSurfaceProp}
                blur={surface === 'liquid' ? blurAmount : undefined}
                tint={surface === 'liquid' ? tintAmount : undefined}
                tintAmount={surface === 'frosted' ? (enableFrost ? intensity / 10 : 'clear') : undefined}
                optics={opticsOverride}
                className="flex flex-col items-center justify-center px-6 py-4 text-center"
              >
                <strong className="block text-sm font-semibold">LiquidGlassSurface</strong>
                <span className="font-mono-num mt-0.5 text-[11px] opacity-80">
                  {surface} · intensity {intensity}/10
                </span>
              </GlassCard>
            </div>
          </GlassCard>

          {/* Right: Android Predictive Back Simulator */}
          <GlassCard className="flex flex-col justify-between p-6 sm:p-7">
            <div>
              <span className="font-mono-num text-xs tracking-wide text-[var(--accent)] uppercase">Android Predictive Back (API 33+)</span>
              <h3 className="font-serif-display mt-1.5 mb-2 text-2xl font-medium">Zero-Flash Stack Translation</h3>
              <p className="mb-5 text-sm text-[var(--ink-secondary)]">
                <code className="rounded bg-black/8 px-1.5 py-0.5 font-mono-num text-xs dark:bg-white/10">PredictiveNavigationHost</code>{' '}
                drives horizontal translation from live{' '}
                <code className="rounded bg-black/8 px-1.5 py-0.5 font-mono-num text-xs dark:bg-white/10">BackEventCompat</code>{' '}
                progress while preserving underlying Compose state.
              </p>

              <div className="mb-4">
                <RangeSlider
                  label="Swipe-Back Progress (%)"
                  value={backProgress}
                  onChange={setBackProgress}
                  min={0}
                  max={100}
                  step={1}
                  size="md"
                  color={accentColor}
                />
              </div>

              <div className="mb-4 flex flex-wrap gap-2">
                <GlassButton
                  size="sm"
                  icon={<Play />}
                  iconPosition="start"
                  onClick={() => setBackProgress((prev) => (prev >= 50 ? 0 : 78))}
                >
                  {backProgress >= 50 ? 'Reset Stack' : 'Preview 78% Swipe'}
                </GlassButton>
              </div>
            </div>

            <div className="relative h-44 overflow-hidden rounded-2xl border border-black/15 bg-black/[0.04] p-3 dark:border-white/15 dark:bg-white/[0.04]">
              <div className="flex h-full flex-col justify-center rounded-xl border border-dashed border-[var(--hairline)] px-4">
                <span className="font-mono-num text-[11px] text-[var(--accent)]">UNDERLYING STACK</span>
                <strong className="mt-0.5 text-sm">Today Dashboard</strong>
                <small className="text-xs text-[var(--ink-secondary)]">Live Compose state preserved underneath</small>
              </div>

              <div
                className="absolute inset-3 transition-transform duration-150 ease-out"
                style={{
                  transform: `translate3d(${frac * 64}%, 0, 0) scale(${1 - frac * 0.08})`,
                  opacity: Math.max(0.28, 1 - frac * 0.55),
                }}
              >
                <GlassCard className="flex h-full flex-col justify-center px-4" style={{ borderRadius: `${14 + frac * 18}px` }}>
                  <span className="font-mono-num text-[11px] text-[var(--accent)]">ACTIVE SCREEN</span>
                  <strong className="mt-0.5 text-sm">Settings &amp; Diagnostics</strong>
                  <small className="text-xs text-[var(--ink-secondary)]">Translates 1:1 with swipe gesture ({backProgress}%)</small>
                </GlassCard>
              </div>
            </div>
          </GlassCard>
        </div>
      </div>
    </section>
  );
}
