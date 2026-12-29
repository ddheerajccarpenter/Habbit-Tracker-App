import { FieldError } from '@ui-sdk/react/field'
import { Input, InputGroup, createInputController } from '@ui-sdk/react/input'
import { useEffect, useLayoutEffect, useRef, useState, type ComponentProps, type MouseEvent, type ReactNode } from 'react'

import { prefersReducedMotion } from './motion'

export type GlassInputSize = 'sm' | 'md' | 'lg'

export type GlassInputProps = {
  size?: GlassInputSize
  start?: ReactNode
  end?: ReactNode
  clearable?: boolean
  clearLabel?: string
  shake?: boolean
  className?: string
  inputClassName?: string
} & Omit<ComponentProps<typeof Input>, 'className' | 'size' | 'render'>

// Always >= 16px on mobile so iOS Safari never zooms the viewport on focus.
const sizes: Record<GlassInputSize, { h: number; pad: number; text: string; icon: string }> = {
  sm: { h: 36, pad: 12, text: 'text-[16px] sm:text-[13px]', icon: '[&_svg]:size-3.5' },
  md: { h: 40, pad: 14, text: 'text-[16px] sm:text-sm', icon: '[&_svg]:size-4' },
  lg: { h: 48, pad: 16, text: 'text-[16px]', icon: '[&_svg]:size-[18px]' },
}

export const INPUT_SHAKE = { x: [0, -3, 3, -2, 2, 0], ms: 200, ease: 'cubic-bezier(.42,0,1,1)' }

export const INPUT_ERROR = {
  hideAfter: 2500,
}

const Cross = () => (
  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth={2} strokeLinecap="round" aria-hidden="true" className="size-3.5">
    <path d="M7 7l10 10M17 7 7 17" />
  </svg>
)

export function GlassInput({
  size = 'md',
  start,
  end,
  clearable = true,
  clearLabel = 'Clear',
  shake = true,
  className = '',
  inputClassName = '',
  controller,
  value,
  defaultValue,
  onValueChange,
  disabled,
  readOnly,
  ...rest
}: GlassInputProps) {
  const s = sizes[size]
  const [own] = useState(createInputController)
  const field = controller ?? own
  const [typed, setTyped] = useState(() => (defaultValue ?? '') !== '')
  const filled = value !== undefined ? value !== '' : typed
  const showClear = clearable && filled && !disabled && !readOnly

  const clear = (event: MouseEvent<HTMLButtonElement>) => {
    field.clear({ reason: 'clear-press', event: event.nativeEvent })
    field.focus()
  }

  const host = useRef<HTMLDivElement>(null)
  useEffect(() => {
    const group = host.current
    const input = group?.querySelector('input')
    const el = group?.closest<HTMLElement>('[data-slot="field"]') ?? group
    if (!el || !input || !shake) return
    let running: Animation | undefined
    const play = () => {
      if (prefersReducedMotion()) return
      if (running?.playState === 'running' && Number(running.currentTime ?? 0) < 60) return
      running?.cancel()
      running = el.animate(
        INPUT_SHAKE.x.map((x) => ({ transform: `translateX(${x}px)`, easing: INPUT_SHAKE.ease })),
        { duration: INPUT_SHAKE.ms },
      )
    }
    let was = input.getAttribute('aria-invalid') === 'true'
    const watch = new MutationObserver(() => {
      const now = input.getAttribute('aria-invalid') === 'true'
      if (now && !was) play()
      was = now
    })
    watch.observe(input, { attributes: true, attributeFilter: ['aria-invalid'] })
    input.addEventListener('invalid', play)
    return () => {
      watch.disconnect()
      input.removeEventListener('invalid', play)
      running?.cancel()
    }
  }, [shake])

  const width = /(^|\s)!?(w-|max-w-full)/.test(className) ? '' : 'w-72 max-w-full'

  return (
    <InputGroup
      ref={host}
      style={{ height: s.h, paddingInline: s.pad }}
      className={`relative inline-flex shrink-0 cursor-text items-center gap-2 rounded-full border border-[var(--hairline)] bg-[var(--surface-low)] text-[var(--ink)] transition-[border-color,background-color,box-shadow] duration-150 ease-out focus-within:border-[var(--accent)] focus-within:ring-2 focus-within:ring-[var(--accent-soft)] has-[input:disabled]:cursor-not-allowed has-[input:disabled]:opacity-45 ${s.text} ${s.icon} ${width} ${className}`}
    >
      {start && <span className="flex shrink-0 items-center text-[var(--ink-muted)] select-none">{start}</span>}
      <Input
        controller={field}
        value={value}
        defaultValue={defaultValue}
        disabled={disabled}
        readOnly={readOnly}
        onValueChange={(next, details) => {
          onValueChange?.(next, details)
          queueMicrotask(() => setTyped(field.getValue() !== ''))
        }}
        className={`h-full min-w-0 flex-1 bg-transparent font-normal text-[var(--ink)] outline-none placeholder:text-[var(--ink-muted)] disabled:cursor-not-allowed ${inputClassName}`}
        {...rest}
      />
      {end && <span className="flex shrink-0 items-center text-[var(--ink-muted)] select-none">{end}</span>}
      {showClear && (
        <button
          type="button"
          aria-label={clearLabel}
          onClick={clear}
          className="-mr-1.5 inline-flex size-7 shrink-0 cursor-pointer items-center justify-center rounded-full text-[var(--ink-muted)] transition-[background-color,color,transform] duration-150 ease-out hover:bg-[var(--surface-container)] hover:text-[var(--ink)] focus-visible:outline-2 focus-visible:outline-offset-1 focus-visible:outline-[var(--accent)] active:scale-[0.94] motion-reduce:transition-none"
        >
          <Cross />
        </button>
      )}
    </InputGroup>
  )
}

export type GlassInputErrorProps = {
  children: ReactNode
  match?: ComponentProps<typeof FieldError>['match']
  hideAfter?: number
  onShownChange?: (shown: boolean) => void
  className?: string
}

export function GlassInputError({
  children,
  match,
  hideAfter = INPUT_ERROR.hideAfter,
  onShownChange,
  className = '',
}: GlassInputErrorProps) {
  const [carrier, setCarrier] = useState<HTMLElement | null>(null)
  const [visible, setVisible] = useState(false)
  const timerRef = useRef<number | null>(null)
  const anchor = useRef<HTMLDivElement>(null)
  const matchRef = useRef(match)
  matchRef.current = match

  const showTemporarily = () => {
    setVisible(true)
    if (timerRef.current !== null) window.clearTimeout(timerRef.current)
    if (hideAfter > 0) {
      timerRef.current = window.setTimeout(() => setVisible(false), hideAfter)
    }
  }

  useEffect(() => {
    const control = anchor.current?.closest('[data-slot="field"]')?.querySelector<HTMLInputElement>('input, textarea, select')
    if (!control) return
    const failed = () => {
      const m = matchRef.current
      const mine = m === undefined ? !control.validity.valid : typeof m === 'string' ? control.validity[m] : false
      if (mine) showTemporarily()
    }
    control.addEventListener('invalid', failed)
    return () => {
      control.removeEventListener('invalid', failed)
      if (timerRef.current !== null) window.clearTimeout(timerRef.current)
    }
  }, [hideAfter])

  useLayoutEffect(() => {
    if (carrier) showTemporarily()
    else setVisible(false)
  }, [carrier])

  useLayoutEffect(() => {
    onShownChange?.(visible)
  }, [visible, onShownChange])

  return (
    <div ref={anchor} className="relative h-0">
      <FieldError match={match} render={<div ref={setCarrier} className="sr-only" />}>
        {children}
      </FieldError>
      {visible && (
        <div aria-hidden="true" className="pointer-events-none absolute inset-x-0 top-1 z-10 flex justify-center">
          <span
            className={`rounded-full border border-[#B3261E]/25 bg-[#FDECEB] px-3 py-1 text-xs font-medium whitespace-nowrap text-[#8C1D18] shadow-sm dark:border-[#F2B8B5]/25 dark:bg-[#3A1C1A] dark:text-[#F2B8B5] ${className}`}
          >
            {children}
          </span>
        </div>
      )}
    </div>
  )
}

export default GlassInput
