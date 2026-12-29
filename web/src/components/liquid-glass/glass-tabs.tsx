import { SegmentedControl, SegmentedControlItem } from '@ui-sdk/react/segmented-control'
import { useCallback, useEffect, useLayoutEffect, useRef, useState, type ReactNode } from 'react'

export type GlassTabOption<T extends string> = {
  value: T
  label: ReactNode
  icon?: ReactNode
  'aria-label'?: string
}

export type GlassTabsProps<T extends string> = {
  options: readonly GlassTabOption<T>[]
  value: T | null
  onValueChange: (value: T) => void
  'aria-label': string
  orientation?: 'horizontal' | 'vertical'
  name?: string
  size?: 'sm' | 'md' | 'lg'
  highlightClassName?: string
  className?: string
}

const sizes = {
  sm: 'h-7 px-3 text-xs gap-1.5 [&_svg]:size-3.5',
  md: 'h-8 px-3.5 text-[13px] gap-1.5 [&_svg]:size-4',
  lg: 'h-10 px-4 text-sm gap-2 [&_svg]:size-4',
}

// Outer radius = inner item radius + 4px padding (concentric).
const verticalRadii = {
  sm: 'rounded-[18px]',
  md: 'rounded-[20px]',
  lg: 'rounded-[24px]',
}

export function GlassTabs<T extends string>({
  options,
  value,
  onValueChange,
  orientation = 'horizontal',
  name,
  size = 'md',
  highlightClassName,
  className = '',
  ...aria
}: GlassTabsProps<T>) {
  const vertical = orientation === 'vertical'
  const rootRef = useRef<HTMLDivElement>(null)
  const itemRefs = useRef(new Map<string, HTMLElement>())
  const [indicator, setIndicator] = useState<{ x: number; y: number; w: number; h: number; ready: boolean }>({
    x: 0,
    y: 0,
    w: 0,
    h: 0,
    ready: false,
  })
  const [animate, setAnimate] = useState(false)

  const measure = useCallback(() => {
    const el = value !== null ? itemRefs.current.get(value) : undefined
    if (!el) {
      setIndicator((prev) => ({ ...prev, ready: false }))
      return
    }
    setIndicator({
      x: el.offsetLeft,
      y: el.offsetTop,
      w: el.offsetWidth,
      h: el.offsetHeight,
      ready: true,
    })
  }, [value])

  useLayoutEffect(() => {
    measure()
  }, [measure, options.length, size, orientation])

  useEffect(() => {
    const id = requestAnimationFrame(() => setAnimate(true))
    return () => cancelAnimationFrame(id)
  }, [])

  useEffect(() => {
    const root = rootRef.current
    if (!root || typeof ResizeObserver === 'undefined') return
    const ro = new ResizeObserver(measure)
    ro.observe(root)
    return () => ro.disconnect()
  }, [measure])

  const corners = /(^|\s)!?rounded-/.test(className) ? '' : vertical ? verticalRadii[size] : 'rounded-full'
  const pillClass =
    highlightClassName ??
    'bg-[var(--surface)] border border-[var(--hairline)] shadow-[0_1px_2px_rgba(33,24,19,0.08)] dark:bg-[var(--surface-high)] dark:shadow-none'

  return (
    <SegmentedControl<T>
      ref={rootRef}
      aria-label={aria['aria-label']}
      value={value}
      onValueChange={(next) => {
        if (next !== null) onValueChange(next)
      }}
      orientation={orientation}
      name={name}
      className={`relative isolate inline-flex ${vertical ? 'flex-col items-stretch' : 'max-w-full items-center overflow-x-auto [scrollbar-width:none] [&::-webkit-scrollbar]:hidden'} gap-1 ${corners} border border-[var(--hairline)] bg-[var(--surface-container)] p-1 ${className}`}
    >
      {indicator.ready && (
        <span
          aria-hidden="true"
          className={`pointer-events-none absolute top-0 left-0 z-0 rounded-full ${pillClass} ${
            animate ? 'transition-[transform,width,height] duration-200 ease-[cubic-bezier(0.2,0,0,1)] motion-reduce:transition-none' : ''
          }`}
          style={{
            width: indicator.w,
            height: indicator.h,
            transform: `translate3d(${indicator.x}px, ${indicator.y}px, 0)`,
          }}
        />
      )}

      {options.map((o) => {
        const selected = o.value === value
        return (
          <SegmentedControlItem
            key={o.value}
            value={o.value}
            aria-label={o['aria-label']}
            ref={(node: HTMLElement | null) => {
              if (node) itemRefs.current.set(o.value, node)
              else itemRefs.current.delete(o.value)
            }}
            className={`relative z-10 inline-flex cursor-pointer items-center justify-center rounded-full font-medium whitespace-nowrap transition-colors duration-150 ease-out outline-none focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)] active:not-disabled:scale-[0.96] motion-reduce:transition-none motion-reduce:active:scale-100 [&_svg]:shrink-0 ${sizes[size]} ${
              selected ? 'text-[var(--ink)]' : 'text-[var(--ink-secondary)] hover:text-[var(--ink)]'
            }`}
          >
            {o.icon && <span className="flex shrink-0">{o.icon}</span>}
            {o.label !== undefined && o.label !== null && o.label !== '' && <span>{o.label}</span>}
          </SegmentedControlItem>
        )
      })}
    </SegmentedControl>
  )
}

export default GlassTabs
