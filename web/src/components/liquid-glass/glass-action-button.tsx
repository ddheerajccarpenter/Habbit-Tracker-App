import { Button } from '@ui-sdk/react/button'
import { useEffect, useRef, useState, type ComponentProps, type MouseEvent, type ReactNode } from 'react'

export type GlassActionState = 'idle' | 'pending' | 'success'

export type GlassActionButtonProps = {
  children: ReactNode
  onAction: () => unknown
  onActionError?: (error: unknown) => void
  pendingLabel?: ReactNode
  successLabel?: ReactNode
  errorLabel?: ReactNode
  resetAfter?: number
  resetKey?: unknown
  icon?: ReactNode
  material?: 'clear' | 'tinted'
  size?: 'sm' | 'md' | 'lg'
  className?: string
} & Omit<ComponentProps<typeof Button>, 'children' | 'className' | 'onClick' | 'render' | 'pendingAnnouncement'>

const sizes = {
  sm: { host: 'h-8 pl-3.5 pr-1.5 gap-2 text-[13px]', badge: 'size-5 [&_svg]:size-3' },
  md: { host: 'h-10 pl-4 pr-2 gap-2.5 text-sm', badge: 'size-6 [&_svg]:size-3.5' },
  lg: { host: 'h-12 pl-5 pr-2.5 gap-3 text-[15px]', badge: 'size-7 [&_svg]:size-4' },
}

const svg = {
  viewBox: '0 0 24 24',
  fill: 'none',
  stroke: 'currentColor',
  strokeLinecap: 'round',
  strokeLinejoin: 'round',
  'aria-hidden': true,
} as const

const Arrow = () => (
  <svg {...svg} strokeWidth="2">
    <path d="M5 12h14" />
    <path d="m12 5 7 7-7 7" />
  </svg>
)

const Spinner = () => (
  <svg {...svg} strokeWidth="2.5" className="animate-spin">
    <path d="M21 12a9 9 0 1 1-6.22-8.56" />
  </svg>
)

const CheckIcon = () => (
  <svg {...svg} strokeWidth="2.5">
    <path d="M5 12.5 10 17.5 19 6.5" />
  </svg>
)

export function GlassActionButton({
  children,
  onAction,
  onActionError,
  pendingLabel,
  successLabel,
  errorLabel,
  resetAfter = 0,
  resetKey,
  icon,
  material = 'clear',
  size = 'md',
  className = '',
  type = 'button',
  ...rest
}: GlassActionButtonProps) {
  const s = sizes[size]
  const [state, setState] = useState<GlassActionState>('idle')
  const [failed, setFailed] = useState(false)
  const alive = useRef(true)
  const runId = useRef(0)
  const release = useRef<(() => void) | undefined>(undefined)
  const lastKey = useRef(resetKey)

  useEffect(() => {
    alive.current = true
    return () => {
      alive.current = false
    }
  }, [])

  useEffect(() => {
    if (state !== 'success' || !resetAfter) return
    const id = window.setTimeout(() => setState('idle'), resetAfter)
    return () => window.clearTimeout(id)
  }, [state, resetAfter])

  useEffect(() => {
    if (Object.is(lastKey.current, resetKey)) return
    lastKey.current = resetKey
    runId.current++
    release.current?.()
    setState('idle')
    setFailed(false)
  }, [resetKey])

  const press = (event: MouseEvent<HTMLElement>) => {
    if (state !== 'idle') return event.preventDefault()
    return new Promise<void>((done) => {
      release.current = done
      const id = ++runId.current
      const current = () => alive.current && id === runId.current
      setFailed(false)
      setState('pending')
      Promise.resolve()
        .then(() => onAction())
        .then(
          () => {
            if (!current()) return
            setState('success')
            release.current?.()
          },
          (error) => {
            if (current()) {
              setState('idle')
              setFailed(true)
              release.current?.()
            }
            onActionError?.(error)
          },
        )
    })
  }

  const label =
    state === 'pending'
      ? (pendingLabel ?? children)
      : state === 'success'
        ? (successLabel ?? children)
        : failed
          ? (errorLabel ?? children)
          : children

  const hasBg = /(^|\s)!?bg-/.test(className)
  const hasText = /(^|\s)!?text-(?:\[|white|black|neutral|red|emerald|amber|stone|zinc|slate)/.test(className)
  const tone =
    material === 'tinted'
      ? `${hasBg ? '' : 'bg-[var(--accent)] hover:brightness-95 dark:hover:brightness-110'} ${hasText ? '' : 'text-[var(--accent-contrast)]'} border border-transparent`
      : `${hasBg ? '' : 'bg-[var(--surface-low)] hover:bg-[var(--surface-container)]'} ${hasText ? '' : 'text-[var(--ink)]'} border border-[var(--hairline)]`

  return (
    <Button
      type={type}
      data-state={state}
      aria-disabled={state !== 'idle' || undefined}
      pendingAnnouncement=""
      onClick={press}
      className={`inline-flex shrink-0 cursor-pointer items-center justify-center rounded-full font-medium whitespace-nowrap outline-none transition-[transform,background-color,border-color,color,opacity,filter] duration-150 ease-out active:not-disabled:scale-[0.96] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)] disabled:cursor-not-allowed disabled:opacity-45 aria-disabled:cursor-default motion-reduce:transition-none motion-reduce:active:scale-100 ${s.host} ${tone} ${className}`}
      {...rest}
    >
      <span>{label}</span>
      <span
        aria-hidden="true"
        className={`inline-flex shrink-0 items-center justify-center rounded-full bg-current/12 transition-colors duration-150 [&_svg]:shrink-0 ${s.badge}`}
      >
        {state === 'pending' ? <Spinner /> : state === 'success' ? <CheckIcon /> : (icon ?? <Arrow />)}
      </span>
      <span role="status" className="sr-only">
        {state === 'pending'
          ? (pendingLabel ?? '')
          : state === 'success'
            ? (successLabel ?? '')
            : failed
              ? (errorLabel ?? '')
              : ''}
      </span>
    </Button>
  )
}

export default GlassActionButton
