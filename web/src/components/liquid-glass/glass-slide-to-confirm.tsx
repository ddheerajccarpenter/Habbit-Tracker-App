import { Slider, SliderThumb } from '@ui-sdk/react/slider'
import { useEffect, useRef, useState, type PointerEvent, type ReactNode } from 'react'

import { clamp, prefersReducedMotion, stepSpring, type Spring } from './motion'

export type GlassSlideState = 'idle' | 'pending' | 'success'
export type GlassSlideSize = 'sm' | 'md' | 'lg' | 'xl'

export type GlassSlideToConfirmProps = {
  children: string
  onConfirm: () => unknown
  onConfirmError?: (error: unknown) => void
  pendingLabel?: string
  successLabel?: string
  errorLabel?: string
  threshold?: number
  resetAfter?: number
  icon?: ReactNode
  size?: GlassSlideSize
  fillClassName?: string
  fill?: boolean
  disabled?: boolean
  className?: string
}

const sizes: Record<GlassSlideSize, { host: string; h: number; d: number; pad: number; icon: string }> = {
  sm: { host: 'h-10 text-[13px]', h: 40, d: 32, pad: 4, icon: '[&_svg]:size-4' },
  md: { host: 'h-12 text-sm', h: 48, d: 40, pad: 4, icon: '[&_svg]:size-[18px]' },
  lg: { host: 'h-14 text-[15px]', h: 56, d: 48, pad: 4, icon: '[&_svg]:size-5' },
  xl: { host: 'h-20 text-lg', h: 80, d: 72, pad: 4, icon: '[&_svg]:size-7' },
}

const FLICK_SPEED = 0.55
const FLICK_FROM = 0.5
const FLICK_WINDOW = 80

const Chevron = () => (
  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="m9.5 5.5 6.5 6.5-6.5 6.5" />
  </svg>
)

const Spinner = () => (
  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" aria-hidden="true" className="animate-spin">
    <path d="M21 12a9 9 0 1 1-6.22-8.56" />
  </svg>
)

const CheckIcon = () => (
  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M5 12.5 10 17.5 19 6.5" />
  </svg>
)

export function GlassSlideToConfirm({
  children,
  onConfirm,
  onConfirmError,
  pendingLabel,
  successLabel,
  errorLabel,
  threshold = 0.88,
  resetAfter = 0,
  icon,
  size = 'md',
  fillClassName = 'bg-[var(--accent)] text-[var(--accent-contrast)]',
  fill = true,
  disabled = false,
  className = '',
}: GlassSlideToConfirmProps) {
  const s = sizes[size]
  const [state, setState] = useState<GlassSlideState>('idle')
  const [failed, setFailed] = useState(false)
  const [progress, setProgress] = useState(0)
  const rootRef = useRef<HTMLDivElement>(null)
  const alive = useRef(true)
  const springRef = useRef<Spring>({ x: 0, v: 0 })
  const rafRef = useRef(0)
  const lastTimeRef = useRef(0)
  const dragRef = useRef<{
    id: number
    startX: number
    startPos: number
    travel: number
    trail: { x: number; t: number }[]
  } | null>(null)
  const targetRef = useRef(0)
  const lockedRef = useRef(false)

  useEffect(() => {
    alive.current = true
    return () => {
      alive.current = false
      cancelAnimationFrame(rafRef.current)
    }
  }, [])

  const animateTo = (goal: number, omega: number, zeta: number) => {
    targetRef.current = goal
    if (prefersReducedMotion()) {
      springRef.current = { x: goal, v: 0 }
      setProgress(goal)
      return
    }
    if (rafRef.current) return
    lastTimeRef.current = 0
    const tick = (now: number) => {
      const dt = lastTimeRef.current ? Math.min((now - lastTimeRef.current) / 1000, 1 / 30) : 1 / 60
      lastTimeRef.current = now
      const moving = stepSpring(springRef.current, targetRef.current, omega, zeta, dt)
      setProgress(clamp(springRef.current.x))
      if (moving) {
        rafRef.current = requestAnimationFrame(tick)
      } else {
        rafRef.current = 0
        lastTimeRef.current = 0
      }
    }
    rafRef.current = requestAnimationFrame(tick)
  }

  const triggerConfirm = async () => {
    if (lockedRef.current) return
    lockedRef.current = true
    animateTo(1, 20, 1)
    setFailed(false)
    setState('pending')
    try {
      await onConfirm()
      if (alive.current) setState('success')
    } catch (error) {
      if (alive.current) {
        lockedRef.current = false
        setState('idle')
        setFailed(true)
        animateTo(0, 18, 0.85)
      }
      onConfirmError?.(error)
    }
  }

  useEffect(() => {
    if (state !== 'success' || !resetAfter) return
    const id = window.setTimeout(() => {
      lockedRef.current = false
      setState('idle')
      setFailed(false)
      animateTo(0, 18, 1)
    }, resetAfter)
    return () => window.clearTimeout(id)
  }, [state, resetAfter])

  const measureTravel = () => {
    const w = rootRef.current?.offsetWidth ?? 0
    return Math.max(1, w - s.d - s.pad * 2)
  }

  const onPointerDown = (e: PointerEvent<HTMLDivElement>) => {
    if (disabled || lockedRef.current || e.button !== 0 || dragRef.current) return
    e.currentTarget.setPointerCapture(e.pointerId)
    cancelAnimationFrame(rafRef.current)
    rafRef.current = 0
    lastTimeRef.current = 0
    const travel = measureTravel()
    dragRef.current = {
      id: e.pointerId,
      startX: e.clientX,
      startPos: springRef.current.x,
      travel,
      trail: [{ x: e.clientX, t: e.timeStamp }],
    }
  }

  const onPointerMove = (e: PointerEvent<HTMLDivElement>) => {
    const d = dragRef.current
    if (!d || e.pointerId !== d.id) return
    d.trail.push({ x: e.clientX, t: e.timeStamp })
    while (d.trail.length > 2 && e.timeStamp - d.trail[0].t > FLICK_WINDOW) d.trail.shift()
    const next = clamp(d.startPos + (e.clientX - d.startX) / d.travel)
    springRef.current = { x: next, v: 0 }
    setProgress(next)
    if (next >= 0.995) {
      dragRef.current = null
      void triggerConfirm()
    }
  }

  const onPointerUp = (e: PointerEvent<HTMLDivElement>) => {
    const d = dragRef.current
    if (!d || e.pointerId !== d.id) return
    dragRef.current = null
    if (e.type === 'pointercancel') {
      animateTo(0, 18, 0.85)
      return
    }
    const first = d.trail[0]
    const span = e.timeStamp - first.t
    const speed = span > 0 && span <= FLICK_WINDOW * 2 ? (e.clientX - first.x) / span : 0
    const pos = springRef.current.x
    if (pos >= threshold || (pos >= FLICK_FROM && speed >= FLICK_SPEED)) {
      void triggerConfirm()
    } else {
      animateTo(0, 18, 0.85)
    }
  }

  const text =
    state === 'pending'
      ? (pendingLabel ?? children)
      : state === 'success'
        ? (successLabel ?? children)
        : failed
          ? (errorLabel ?? children)
          : children

  const trackWidth = rootRef.current?.offsetWidth ?? 0
  const maxOffset = Math.max(0, trackWidth - s.d - s.pad * 2)
  const thumbX = maxOffset * progress

  return (
    <Slider
      value={Math.round(progress * 100)}
      onValueChange={(next) => {
        if (disabled || lockedRef.current) return
        const p = clamp((next as number) / 100)
        springRef.current = { x: p, v: 0 }
        setProgress(p)
        if (p >= threshold) void triggerConfirm()
      }}
      min={0}
      max={100}
      step={10}
      disabled={disabled || state !== 'idle'}
      aria-label={children}
      className={`relative block w-full ${className}`}
    >
      <div
        ref={rootRef}
        onPointerDown={onPointerDown}
        onPointerMove={onPointerMove}
        onPointerUp={onPointerUp}
        onPointerCancel={onPointerUp}
        style={{ padding: s.pad }}
        className={`relative flex w-full touch-pan-y items-center overflow-hidden rounded-full border border-[var(--hairline)] bg-[var(--surface-container)] font-medium select-none ${s.host} ${disabled ? 'cursor-not-allowed opacity-45' : state === 'idle' ? 'cursor-grab active:cursor-grabbing' : 'cursor-default'}`}
      >
        {(fill || state !== 'idle') && (
          <span
            aria-hidden="true"
            className={`pointer-events-none absolute inset-y-0 left-0 rounded-full transition-opacity duration-150 ${fillClassName}`}
            style={{
              width: state !== 'idle' ? '100%' : `calc(${s.d + s.pad * 2}px + ${progress} * (100% - ${s.d + s.pad * 2}px))`,
              opacity: state !== 'idle' ? 1 : progress > 0.01 ? 1 : 0,
            }}
          />
        )}

        <span
          className={`pointer-events-none relative z-10 w-full px-12 text-center truncate transition-colors duration-150 ${
            state !== 'idle' ? 'text-white' : failed ? 'text-[#8C1D18] dark:text-[#F2B8B5]' : 'text-[var(--ink-secondary)]'
          }`}
        >
          {text}
        </span>

        <span
          aria-hidden="true"
          style={{
            width: s.d,
            height: s.d,
            transform: `translate3d(${thumbX}px, 0, 0)`,
          }}
          className={`pointer-events-none absolute top-1 left-1 z-20 inline-flex items-center justify-center rounded-full border border-[var(--hairline)] bg-[var(--surface)] text-[var(--ink)] shadow-[0_2px_6px_rgba(33,24,19,0.16)] ${s.icon}`}
        >
          {state === 'pending' ? <Spinner /> : state === 'success' ? <CheckIcon /> : (icon ?? <Chevron />)}
        </span>

        <SliderThumb className="sr-only" />
      </div>
      <span role="status" className="sr-only">
        {state === 'pending' ? (pendingLabel ?? '') : state === 'success' ? (successLabel ?? '') : failed ? (errorLabel ?? '') : ''}
      </span>
    </Slider>
  )
}

export default GlassSlideToConfirm
