import { Switch as SwitchControl } from '@ui-sdk/react/switch'
import { useEffect, useId, useRef, useState, type PointerEvent } from 'react'

import { clamp, prefersReducedMotion, stepSpring, type Spring } from '../motion'
import { focusRing, useSyncedState, type Theme } from './shared'

export type SwitchProps = {
  checked?: boolean
  onChange?: (checked: boolean) => void
  label?: string
  description?: string
  theme?: Theme
  color?: string
  size?: 'sm' | 'md' | 'lg'
  labelSide?: 'left' | 'right'
  disabled?: boolean
  name?: string
}

const dims = {
  sm: { w: 42, h: 24, thumb: 18, pad: 3 },
  md: { w: 48, h: 28, thumb: 22, pad: 3 },
  lg: { w: 56, h: 32, thumb: 26, pad: 3 },
}

const FLICK = { speed: 0.11, window: 80 }

export function Switch({
  checked = false,
  onChange,
  label = 'Notifications',
  description,
  theme,
  color,
  size = 'md',
  labelSide = 'right',
  disabled = false,
  name,
}: SwitchProps) {
  const id = useId()
  const [on, setOn] = useSyncedState(checked, onChange)
  const d = dims[size]
  const travel = d.w - d.thumb - d.pad * 2
  const [pos, setPos] = useState(on ? 1 : 0)
  const [held, setHeld] = useState(false)

  const springRef = useRef<Spring>({ x: on ? 1 : 0, v: 0 })
  const rafRef = useRef(0)
  const lastRef = useRef(0)
  const targetRef = useRef(on ? 1 : 0)
  const dragRef = useRef<{
    id: number
    startX: number
    startPos: number
    moved: boolean
    trail: { x: number; t: number }[]
  } | null>(null)
  const pointerToggled = useRef(false)

  const animateTo = (goal: number, zeta: number) => {
    targetRef.current = goal
    if (prefersReducedMotion()) {
      springRef.current = { x: goal, v: 0 }
      setPos(goal)
      return
    }
    if (rafRef.current) return
    lastRef.current = 0
    const tick = (now: number) => {
      const dt = lastRef.current ? Math.min((now - lastRef.current) / 1000, 1 / 30) : 1 / 60
      lastRef.current = now
      const moving = stepSpring(springRef.current, targetRef.current, 24, zeta, dt)
      setPos(clamp(springRef.current.x, -0.05, 1.05))
      if (moving) {
        rafRef.current = requestAnimationFrame(tick)
      } else {
        rafRef.current = 0
        lastRef.current = 0
        setPos(targetRef.current)
      }
    }
    rafRef.current = requestAnimationFrame(tick)
  }

  useEffect(() => {
    if (!dragRef.current) animateTo(on ? 1 : 0, 1)
  }, [on])

  useEffect(() => () => cancelAnimationFrame(rafRef.current), [])

  const onPointerDown = (e: PointerEvent<HTMLButtonElement>) => {
    if (disabled || e.button !== 0 || dragRef.current) return
    e.currentTarget.setPointerCapture(e.pointerId)
    setHeld(true)
    dragRef.current = {
      id: e.pointerId,
      startX: e.clientX,
      startPos: on ? 1 : 0,
      moved: false,
      trail: [{ x: e.clientX, t: e.timeStamp }],
    }
  }

  const onPointerMove = (e: PointerEvent<HTMLButtonElement>) => {
    const drag = dragRef.current
    if (!drag || e.pointerId !== drag.id) return
    drag.trail.push({ x: e.clientX, t: e.timeStamp })
    while (drag.trail.length > 2 && e.timeStamp - drag.trail[0].t > FLICK.window) drag.trail.shift()
    const dx = e.clientX - drag.startX
    if (!drag.moved && Math.abs(dx) < 3) return
    drag.moved = true
    const next = clamp(drag.startPos + dx / travel)
    springRef.current = { x: next, v: 0 }
    setPos(next)
  }

  const onPointerUp = (e: PointerEvent<HTMLButtonElement>) => {
    const drag = dragRef.current
    if (!drag || e.pointerId !== drag.id) return
    dragRef.current = null
    setHeld(false)
    if (disabled || e.type === 'pointercancel') {
      animateTo(on ? 1 : 0, 1)
      return
    }
    const first = drag.trail[0]
    const span = e.timeStamp - first.t
    const speed = span > 0 && span <= FLICK.window * 2 ? (e.clientX - first.x) / span : 0
    const next = !drag.moved ? !on : Math.abs(speed) >= FLICK.speed ? speed > 0 : springRef.current.x > 0.5
    pointerToggled.current = true
    setOn(next)
    animateTo(next ? 1 : 0, drag.moved ? 0.85 : 1)
  }

  const control = (
    <SwitchControl
      id={id}
      checked={on}
      onCheckedChange={(next, details) => {
        if (!pointerToggled.current) return setOn(next)
        pointerToggled.current = false
        details.cancel()
      }}
      disabled={disabled}
      name={name}
      onPointerDown={onPointerDown}
      onPointerMove={onPointerMove}
      onPointerUp={onPointerUp}
      onPointerCancel={onPointerUp}
      style={{
        width: d.w,
        height: d.h,
        backgroundColor: on ? (color ?? 'var(--accent)') : 'var(--surface-high)',
      }}
      className={`relative shrink-0 cursor-pointer touch-none rounded-full border transition-colors duration-150 ease-out disabled:cursor-not-allowed disabled:opacity-45 ${
        on ? 'border-transparent' : 'border-[var(--hairline)]'
      } ${focusRing}`}
    >
      <span
        aria-hidden="true"
        style={{
          width: d.thumb,
          height: d.thumb,
          top: d.pad - 1,
          left: d.pad - 1,
          transform: `translate3d(${pos * travel}px, 0, 0) scale(${held ? 0.94 : 1})`,
        }}
        className={`pointer-events-none absolute rounded-full shadow-[0_1px_3px_rgba(33,24,19,0.24)] transition-[background-color] duration-150 ${
          on ? 'bg-white dark:bg-[#15110E]' : 'bg-white dark:bg-[#F5EDE7]'
        }`}
      />
    </SwitchControl>
  )

  if (!label) return <span data-theme={theme} className="inline-flex">{control}</span>

  return (
    <div data-theme={theme} className={`inline-flex items-center gap-2.5 ${labelSide === 'left' ? 'flex-row-reverse' : ''}`}>
      {control}
      <label htmlFor={id} className="relative flex cursor-pointer flex-col select-none">
        <span className="text-[13px] font-medium text-[var(--ink)]">{label}</span>
        {description && <span className="text-xs text-[var(--ink-secondary)]">{description}</span>}
      </label>
    </div>
  )
}

export default Switch
