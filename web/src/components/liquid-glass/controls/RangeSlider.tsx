import { scrubTo } from '@ui-sdk/core/number'
import { Field, FieldLabel } from '@ui-sdk/react/field'
import { Slider, SliderThumb, SliderTrack } from '@ui-sdk/react/slider'
import { useEffect, useRef, useState, type PointerEvent } from 'react'

import { GlassCounter } from '../glass-counter'
import { clamp, prefersReducedMotion, stepSpring, type Spring } from '../motion'
import { Icon, type IconName } from './Icon'
import { useElementSize, useSyncedState, type Theme } from './shared'

export type RangeSliderProps = {
  value?: number
  onChange?: (value: number) => void
  min?: number
  max?: number
  step?: number
  label?: string
  name?: string
  theme?: Theme
  color?: string
  size?: 'sm' | 'md' | 'lg' | 'xl'
  startIcon?: IconName | 'none'
  endIcon?: IconName | 'none'
  showValue?: boolean
}

const trackHeights = { sm: 6, md: 8, lg: 10, xl: 12 }
const thumbDims = {
  sm: { w: 18, h: 18 },
  md: { w: 22, h: 22 },
  lg: { w: 26, h: 26 },
  xl: { w: 30, h: 30 },
}

export function RangeSlider({
  value = 50,
  onChange,
  min = 0,
  max = 100,
  step = 1,
  label = 'Volume',
  name,
  theme,
  color,
  size = 'md',
  startIcon = 'none',
  endIcon = 'none',
  showValue = true,
}: RangeSliderProps) {
  const [current, setCurrent] = useSyncedState(value, onChange)
  const [areaRef, { width: areaW }] = useElementSize<HTMLDivElement>()
  const fraction = max > min ? clamp((current - min) / (max - min)) : 0
  const [visual, setVisual] = useState(fraction)
  const [held, setHeld] = useState(false)

  const springRef = useRef<Spring>({ x: fraction, v: 0 })
  const rafRef = useRef(0)
  const lastRef = useRef(0)
  const targetRef = useRef(fraction)
  const dragRef = useRef<{ id: number; startX: number; startFraction: number; before: number; moved: boolean } | null>(null)

  const animateTo = (goal: number, zeta: number) => {
    targetRef.current = goal
    if (prefersReducedMotion()) {
      springRef.current = { x: goal, v: 0 }
      setVisual(goal)
      return
    }
    if (rafRef.current) return
    lastRef.current = 0
    const tick = (now: number) => {
      const dt = lastRef.current ? Math.min((now - lastRef.current) / 1000, 1 / 30) : 1 / 60
      lastRef.current = now
      const moving = stepSpring(springRef.current, targetRef.current, 28, zeta, dt)
      setVisual(clamp(springRef.current.x))
      if (moving) {
        rafRef.current = requestAnimationFrame(tick)
      } else {
        rafRef.current = 0
        lastRef.current = 0
      }
    }
    rafRef.current = requestAnimationFrame(tick)
  }

  useEffect(() => {
    if (!dragRef.current) animateTo(fraction, 1)
  }, [fraction])

  useEffect(() => () => cancelAnimationFrame(rafRef.current), [])

  const setFraction = (f: number) => {
    const raw = min + clamp(f) * (max - min)
    setCurrent(scrubTo(raw, { min, max, step }).value)
  }

  const localX = (e: PointerEvent<HTMLDivElement>) => e.clientX - e.currentTarget.getBoundingClientRect().left

  const onPointerDown = (e: PointerEvent<HTMLDivElement>) => {
    if (e.button !== 0 || dragRef.current || areaW <= 0) return
    e.currentTarget.setPointerCapture(e.pointerId)
    setHeld(true)
    const x = localX(e)
    const nextF = clamp(x / areaW)
    setFraction(nextF)
    animateTo(nextF, 1)
    dragRef.current = { id: e.pointerId, startX: x, startFraction: nextF, before: current, moved: false }
    e.preventDefault()
  }

  const onPointerMove = (e: PointerEvent<HTMLDivElement>) => {
    const d = dragRef.current
    if (!d || e.pointerId !== d.id || areaW <= 0) return
    const dx = localX(e) - d.startX
    if (Math.abs(dx) > 2) d.moved = true
    const nextF = clamp(d.startFraction + dx / areaW)
    setFraction(nextF)
    springRef.current = { x: nextF, v: 0 }
    setVisual(nextF)
  }

  const onPointerUp = (e: PointerEvent<HTMLDivElement>) => {
    const d = dragRef.current
    if (!d || e.pointerId !== d.id) return
    if (e.type === 'pointercancel' && !d.moved) {
      setCurrent(d.before)
      animateTo(max > min ? clamp((d.before - min) / (max - min)) : 0, 1)
    } else {
      animateTo(springRef.current.x, d.moved ? 0.85 : 1)
    }
    dragRef.current = null
    setHeld(false)
  }

  const th = trackHeights[size]
  const td = thumbDims[size]
  const areaH = Math.max(36, td.h + 12)
  const accent = color ?? 'var(--accent)'

  return (
    <Field data-theme={theme} className="flex w-full max-w-md flex-col gap-1.5">
      {(label || showValue) && (
        <div className="flex items-center justify-between px-0.5 text-[13px] font-medium">
          <FieldLabel className="text-[var(--ink)]">{label}</FieldLabel>
          {showValue && <GlassCounter value={current} format={{ maximumFractionDigits: 20 }} follow className="font-mono-num text-[var(--ink-secondary)]" />}
        </div>
      )}
      <Slider
        value={current}
        onValueChange={(next) => setCurrent(next as number)}
        min={min}
        max={max}
        step={step}
        largeStep={(max - min) / 10}
        name={name}
        className="flex items-center gap-3 text-[var(--ink-muted)]"
      >
        {startIcon !== 'none' && <Icon name={startIcon} size={16} strokeWidth={1.75} className="shrink-0" />}
        <SliderTrack
          ref={areaRef}
          onPointerDown={onPointerDown}
          onPointerMove={onPointerMove}
          onPointerUp={onPointerUp}
          onPointerCancel={onPointerUp}
          className="relative flex-1 cursor-grab touch-pan-y rounded-full select-none active:cursor-grabbing has-[:focus-visible]:outline-2 has-[:focus-visible]:outline-offset-4 has-[:focus-visible]:outline-[var(--accent)]"
          style={{ height: areaH }}
        >
          <span
            aria-hidden="true"
            className="pointer-events-none absolute inset-x-0 top-1/2 -translate-y-1/2 overflow-hidden rounded-full bg-[var(--surface-high)]"
            style={{ height: th }}
          >
            <span
              className="absolute inset-y-0 left-0 rounded-full"
              style={{ width: `${visual * 100}%`, backgroundColor: accent }}
            />
          </span>
          <span
            aria-hidden="true"
            className="pointer-events-none absolute top-1/2 rounded-full border border-[var(--hairline)] bg-[var(--surface)] shadow-[0_2px_6px_rgba(33,24,19,0.2)] transition-[scale] duration-150 ease-out motion-reduce:scale-100! dark:bg-[#F5EDE7]"
            style={{
              width: td.w,
              height: td.h,
              left: `clamp(${td.w / 2}px, ${visual * 100}%, calc(100% - ${td.w / 2}px))`,
              transform: 'translate(-50%, -50%)',
              scale: held ? '1.08' : '1',
            }}
          />
          <SliderThumb className="pointer-events-none size-px" />
        </SliderTrack>
        {endIcon !== 'none' && <Icon name={endIcon} size={16} strokeWidth={1.75} className="shrink-0" />}
      </Slider>
    </Field>
  )
}

export default RangeSlider
