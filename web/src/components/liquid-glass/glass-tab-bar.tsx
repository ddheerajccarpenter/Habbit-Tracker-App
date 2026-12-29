import { Tabs, TabsList, TabsPanel, TabsTab } from '@ui-sdk/react/tabs'
import { useEffect, useRef, type ComponentProps, type CSSProperties, type ReactNode, type RefObject } from 'react'

import { createTabBarMotion, prefersReducedMotion, type TabBarFrame, type TabBarSize } from './motion'

export type GlassTabBarItem<T extends string> = {
  value: T
  label: string
  icon: ReactNode
  disabled?: boolean
}

export type GlassTabBarProps<T extends string> = {
  items: readonly GlassTabBarItem<T>[]
  value?: NoInfer<T>
  defaultValue?: NoInfer<T>
  onValueChange?: (value: NoInfer<T>) => void
  'aria-label': string
  className?: string
  style?: CSSProperties
  children?: ReactNode
}

const PILL_OVER = 4
const ROW_IN = 6

function useDockTabBar(
  hostRef: RefObject<HTMLDivElement | null>,
  pillRef: RefObject<HTMLSpanElement | null>,
  index: number,
  count: number,
) {
  const selectRef = useRef<((i: number) => void) | null>(null)

  useEffect(() => {
    const host = hostRef.current
    const pill = pillRef.current
    if (!host || !pill) return

    const tabs = () => [...host.querySelectorAll<HTMLElement>('[role="tab"]')]
    const chosen = () => tabs().findIndex((el) => el.getAttribute('aria-selected') === 'true')
    const measure = (): TabBarSize => ({
      w: host.offsetWidth,
      h: host.offsetHeight,
      slots: tabs().map((el) => ({
        x: el.offsetLeft + el.offsetWidth / 2,
        w: el.offsetWidth + 2 * PILL_OVER,
        off: el.matches(':disabled, [aria-disabled="true"]'),
      })),
    })

    let size = measure()
    const motion = createTabBarMotion(size, Math.max(0, chosen()))
    let raf = 0
    let last = 0
    let active = false

    const applyFrame = (f: TabBarFrame) => {
      const h = (size.h - 2 * PILL_OVER + f.lens.grow) * f.lens.sy
      host.style.transform = `translate3d(${f.bar.x.toFixed(2)}px, ${f.bar.y.toFixed(2)}px, 0) scale(${f.bar.sx.toFixed(4)}, ${f.bar.sy.toFixed(4)})`
      pill.style.left = `${(f.lens.x - f.lens.w / 2).toFixed(2)}px`
      pill.style.right = 'auto'
      pill.style.top = `${((size.h - h) / 2).toFixed(2)}px`
      pill.style.bottom = 'auto'
      pill.style.width = `${f.lens.w.toFixed(2)}px`
      pill.style.height = `${h.toFixed(2)}px`
    }

    const resetStyles = () => {
      host.style.transform = ''
      for (const prop of ['left', 'right', 'top', 'bottom', 'width', 'height']) {
        pill.style.removeProperty(prop)
      }
    }

    const loop = (now: number) => {
      raf = 0
      const dt = last ? Math.min((now - last) / 1000, 1 / 30) : 1 / 60
      last = now
      if (prefersReducedMotion()) {
        motion.rest(Math.max(0, chosen()))
        resetStyles()
        active = false
        last = 0
        return
      }
      const f = motion.step(dt)
      if (!f.moving) {
        resetStyles()
        active = false
        last = 0
        return
      }
      active = true
      applyFrame(f)
      raf = requestAnimationFrame(loop)
    }

    const run = () => {
      if (!raf) raf = requestAnimationFrame(loop)
    }

    selectRef.current = (i) => {
      if (i < 0 || motion.held || i === motion.selected) return
      if (prefersReducedMotion()) {
        motion.rest(i)
        resetStyles()
        return
      }
      if (!active) {
        size = measure()
        motion.layout(size)
        motion.rest(motion.selected)
      }
      motion.select(i)
      run()
    }

    let finger = -1
    let rest = { left: 0, top: 0 }
    let letGoAt = -Infinity

    const local = (e: PointerEvent) => ({ x: e.clientX - rest.left, y: e.clientY - rest.top })
    const onMove = (e: PointerEvent) => {
      if (e.pointerId !== finger) return
      motion.move(local(e))
      run()
    }
    const letGo = () => {
      finger = -1
      removeEventListener('pointermove', onMove)
      removeEventListener('pointerup', onUp)
      removeEventListener('pointercancel', onUp)
    }
    const onUp = (e: PointerEvent) => {
      if (e.pointerId !== finger) return
      letGo()
      const chose = e.type === 'pointerup'
      const i = motion.release(chose)
      run()
      if (!chose) return
      letGoAt = performance.now()
      const tab = tabs()[i]
      if (tab && i !== chosen()) {
        tab.click()
        requestAnimationFrame(() => selectRef.current?.(chosen()))
      }
    }
    const onDown = (e: PointerEvent) => {
      host.dataset.dockPointed = ''
      if (e.button !== 0 || finger !== -1 || prefersReducedMotion()) return
      if (!active) {
        size = measure()
        motion.layout(size)
        motion.rest(Math.max(0, chosen()))
      }
      const r = host.getBoundingClientRect()
      rest = { left: r.left, top: r.top }
      if (!motion.press(local(e))) return
      finger = e.pointerId
      addEventListener('pointermove', onMove)
      addEventListener('pointerup', onUp)
      addEventListener('pointercancel', onUp)
      run()
    }
    const onClick = (e: MouseEvent) => {
      if (!e.isTrusted || e.detail === 0 || performance.now() - letGoAt > 500) return
      e.preventDefault()
      e.stopPropagation()
    }
    const onKeyDown = () => {
      delete host.dataset.dockPointed
    }
    const onDragStart = (e: DragEvent) => {
      if (finger !== -1) e.preventDefault()
    }

    host.addEventListener('pointerdown', onDown)
    addEventListener('keydown', onKeyDown, { capture: true })
    host.addEventListener('click', onClick, { capture: true })
    host.addEventListener('dragstart', onDragStart)

    const ro = new ResizeObserver(() => {
      if (host.offsetWidth === size.w && host.offsetHeight === size.h) return
      size = measure()
      motion.layout(size)
      if (!active) motion.rest(motion.selected)
    })
    ro.observe(host)

    return () => {
      letGo()
      if (raf) cancelAnimationFrame(raf)
      resetStyles()
      ro.disconnect()
      host.removeEventListener('pointerdown', onDown)
      removeEventListener('keydown', onKeyDown, { capture: true })
      host.removeEventListener('click', onClick, { capture: true })
      host.removeEventListener('dragstart', onDragStart)
      selectRef.current = null
    }
  }, [hostRef, pillRef, count])

  useEffect(() => {
    selectRef.current?.(index)
  }, [index])
}

function Bar<T extends string>({
  items,
  value,
  'aria-label': label,
}: Pick<GlassTabBarProps<T>, 'items' | 'aria-label'> & { value: T | null }) {
  const host = useRef<HTMLDivElement>(null)
  const pill = useRef<HTMLSpanElement>(null)
  const index = items.findIndex((item) => item.value === value)
  useDockTabBar(host, pill, index, items.length)
  const column = `(100% - ${2 * ROW_IN}px) / ${items.length}`

  return (
    <TabsList
      ref={host}
      aria-label={label}
      className="relative isolate flex h-[60px] w-full touch-pan-y rounded-full border border-[var(--nav-border)] bg-[var(--nav-container)] shadow-[0_8px_24px_rgba(33,24,19,0.22)] dark:shadow-[0_10px_28px_rgba(0,0,0,0.48)]"
      style={{ padding: `4px ${ROW_IN}px`, userSelect: 'none' }}
    >
      <span
        ref={pill}
        aria-hidden="true"
        className={`pointer-events-none absolute inset-y-1 z-0 w-[var(--tab-bar-pill)] rounded-full bg-[var(--nav-pill)] ${index < 0 ? 'hidden' : ''}`}
        style={
          {
            insetInlineStart: `calc(${ROW_IN - PILL_OVER}px + ${Math.max(0, index)} * ${column})`,
            '--tab-bar-pill': `calc(${column} + ${2 * PILL_OVER}px)`,
          } as CSSProperties
        }
      />
      {items.map((item) => {
        const active = item.value === value
        return (
          <TabsTab
            key={item.value}
            value={item.value}
            disabled={item.disabled}
            className={`relative z-10 flex min-w-0 flex-1 cursor-pointer flex-col items-center justify-center gap-0.5 rounded-full px-1 text-[11px] leading-tight font-medium transition-colors duration-150 ease-out outline-none focus-visible:outline-2 focus-visible:outline-offset-[-2px] focus-visible:outline-[var(--nav-pill)] [[data-dock-pointed]_&]:outline-none data-disabled:cursor-default data-disabled:opacity-40 ${
              active ? 'text-[var(--nav-active-ink)]' : 'text-[var(--nav-inactive-ink)] hover:text-white'
            }`}
          >
            <span aria-hidden="true" className="grid size-6 shrink-0 place-items-center [&>*]:size-[18px]">
              {item.icon}
            </span>
            <span className="max-w-full truncate">{item.label}</span>
          </TabsTab>
        )
      })}
    </TabsList>
  )
}

export function GlassTabBar<T extends string>({
  items,
  value,
  defaultValue,
  onValueChange,
  className = '',
  style,
  children,
  ...bar
}: GlassTabBarProps<T>) {
  return (
    <Tabs<T>
      value={value}
      defaultValue={defaultValue ?? items[0]?.value}
      onValueChange={(next) => {
        if (next !== null) onValueChange?.(next)
      }}
      className="contents"
    >
      {({ value: chosen }) => (
        <>
          {children}
          <div className={`max-w-full ${className}`} style={{ width: items.length * 86 + 2 * ROW_IN, ...style }}>
            <Bar items={items} value={chosen} {...bar} />
          </div>
        </>
      )}
    </Tabs>
  )
}

export function GlassTabBarPanel({ keepMounted = true, ...rest }: ComponentProps<typeof TabsPanel>) {
  return <TabsPanel keepMounted={keepMounted} {...rest} />
}

export default GlassTabBar
