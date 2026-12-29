import {
  Toast,
  ToastAction,
  ToastClose,
  ToastDescription,
  ToastRegion,
  ToastTitle,
  toast as pageToaster,
  type ToastData,
  type ToastItem,
  type ToastRegionProps,
} from '@ui-sdk/react/toast'
import {
  createContext,
  useContext,
  useEffect,
  useRef,
  useState,
  type ComponentProps,
  type CSSProperties,
  type FocusEvent,
  type MouseEvent,
  type PointerEvent as ReactPointerEvent,
  type ReactNode,
} from 'react'

export { createToaster, toast } from '@ui-sdk/react/toast'
export type { ToastData as GlassToastData } from '@ui-sdk/react/toast'

export type GlassToasterProps = {
  children?: (toast: ToastData<ReactNode>, item: ToastItem<ReactNode>) => ReactNode
  offset?: number
  className?: string
} & Pick<
  ToastRegionProps,
  'toaster' | 'side' | 'align' | 'maxVisible' | 'expanded' | 'shortcut' | 'pendingAnnouncement' | 'container' | 'aria-label'
>

export type GlassToastProps = {
  children?: ReactNode
  icon?: ReactNode
  className?: string
} & Omit<ComponentProps<typeof Toast>, 'children' | 'className' | 'render' | 'style'>

const GAP = 10

const PLACE =
  'absolute inset-x-0 origin-bottom z-[calc(100-var(--toast-index))] h-[calc(var(--toast-open)*var(--toast-height)+(1-var(--toast-open))*var(--toast-front-height))] data-[front]:h-(--toast-height) [translate:var(--toast-swipe-x,0px)_calc(var(--y)+var(--toast-swipe-y,0px))] [scale:calc(1-(1-var(--toast-open))*var(--toast-index)*0.04)]'

const FROM_TOP =
  'top-0 [--y:calc(var(--toast-open)*(var(--toast-offset)+var(--toast-index)*var(--toast-gap))+(1-var(--toast-open))*var(--toast-index)*8px)]'

const FROM_BOTTOM =
  'bottom-0 [--toast-after:max(0,var(--toast-count)-1-var(--toast-index))] [--y:calc(-1*(var(--toast-open)*(var(--toast-stack-height)-var(--toast-offset)-var(--toast-height,0px)+var(--toast-after)*var(--toast-gap))+(1-var(--toast-open))*var(--toast-after)*8px))]'

const MOTION =
  'transition-[translate,scale,opacity] duration-200 ease-[cubic-bezier(0.2,0,0,1)] data-[starting-style]:opacity-0 data-[starting-style]:[translate:0_calc(var(--y)+8px)] data-[ending-style]:opacity-0 data-[ending-style]:duration-150 data-[ending-style]:data-[swipe-direction=left]:[translate:-110%_var(--y)] data-[ending-style]:data-[swipe-direction=right]:[translate:110%_var(--y)] data-[ending-style]:data-[swipe-direction=up]:[translate:0_calc(var(--y)-100%)] data-[ending-style]:data-[swipe-direction=down]:[translate:0_calc(var(--y)+100%)] data-[swiping]:transition-none motion-reduce:transition-[opacity]'

const BUTTON =
  'inline-flex h-8 shrink-0 cursor-pointer items-center justify-center rounded-full px-3 text-xs font-medium whitespace-nowrap outline-none transition-[background-color,transform,opacity] duration-150 ease-out select-none focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)] active:not-disabled:scale-[0.96] motion-reduce:transition-none motion-reduce:active:scale-100 data-[pending]:opacity-60'

const SideContext = createContext<'top' | 'bottom'>('bottom')

export function GlassToaster({
  children,
  offset = 16,
  className = '',
  side = 'bottom',
  align = 'center',
  expanded = false,
  toaster,
  ...rest
}: GlassToasterProps) {
  const [listed, setListed] = useState(false)
  const [count, setCount] = useState(0)
  const down = useRef({ x: 0, y: 0 })
  const activeToaster = toaster ?? pageToaster

  useEffect(() => {
    const sync = () => {
      const next = activeToaster.toasts().length
      setCount(next)
      if (next < 2) setListed(false)
    }
    sync()
    return activeToaster.subscribe(sync)
  }, [activeToaster])

  const open = expanded || (listed && count > 1)
  const edge = `${Math.max(0, offset)}px`
  const place: Record<string, string | number> = {
    inset: 'auto',
    [side]:
      side === 'top'
        ? `calc(env(safe-area-inset-top, 0px) + ${edge})`
        : `calc(env(safe-area-inset-bottom, 0px) + ${edge})`,
    ...(align === 'center'
      ? { left: '50%', translate: '-50% 0' }
      : align === 'start'
        ? { insetInlineStart: `calc(env(safe-area-inset-left, 0px) + ${edge})` }
        : { insetInlineEnd: `calc(env(safe-area-inset-right, 0px) + ${edge})` }),
    '--toast-gap': `${GAP}px`,
    '--toast-open': open ? 1 : 0,
  }

  const press = (event: MouseEvent<HTMLElement>) => {
    if (open || count < 2) return
    if ((event.target as Element).closest('button, a, input, textarea, select')) return
    if (Math.hypot(event.clientX - down.current.x, event.clientY - down.current.y) > 6) return
    setListed(true)
  }

  const focus = (event: FocusEvent<HTMLElement>) => {
    if (!open && count > 1 && event.target.matches(':focus-visible')) setListed(true)
  }

  return (
    <SideContext.Provider value={side}>
      <ToastRegion
        data-listed={open ? '' : undefined}
        toaster={toaster}
        side={side}
        align={align}
        expanded={open}
        style={place as CSSProperties}
        onPointerDown={(event: ReactPointerEvent<HTMLElement>) => (down.current = { x: event.clientX, y: event.clientY })}
        onClick={press}
        onFocus={focus}
        className={`m-0 h-(--toast-front-height) w-[min(22.5rem,calc(100%-2rem))] [contain:layout] overflow-visible border-0 bg-transparent p-0 text-inherit data-[listed]:h-[calc(var(--toast-stack-height)+(var(--toast-count)-1)*var(--toast-gap))] ${className}`}
        {...rest}
      >
        {children ??
          ((item) => (
            <GlassToast>
              <div className="flex min-w-0 flex-1 flex-col gap-0.5 py-0.5">
                <GlassToastTitle />
                <GlassToastDescription />
              </div>
              {item.cancel && <GlassToastClose action={item.cancel.onCancel}>{item.cancel.label}</GlassToastClose>}
              <GlassToastAction />
            </GlassToast>
          ))}
      </ToastRegion>
    </SideContext.Provider>
  )
}

export function GlassToast({ children, icon, className = '', ...rest }: GlassToastProps) {
  const side = useContext(SideContext)
  const corners = /(^|\s)!?rounded-/.test(className) ? '' : 'rounded-2xl'

  return (
    <Toast
      className={`group/toast ${side === 'top' ? FROM_TOP : FROM_BOTTOM} ${PLACE} ${MOTION} ${corners} border border-[var(--hairline)] bg-[var(--surface)] text-sm text-[var(--ink)] shadow-[0_10px_28px_rgba(33,24,19,0.16)] outline-none select-none focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)] dark:shadow-[0_12px_32px_rgba(0,0,0,0.52)] ${className}`}
      {...rest}
    >
      <div className="flex h-full items-center gap-3 overflow-hidden rounded-[inherit] py-3 pr-3 pl-4">
        {icon === undefined ? <TypeIcon /> : icon}
        {children ?? (
          <>
            <div className="flex min-w-0 flex-1 flex-col gap-0.5 py-0.5">
              <GlassToastTitle />
              <GlassToastDescription />
            </div>
            <GlassToastAction />
          </>
        )}
      </div>
      <ToastClose
        aria-label="Close"
        className="absolute -top-1.5 -right-1.5 z-10 grid size-6 cursor-pointer place-items-center rounded-full border border-[var(--hairline)] bg-[var(--surface-low)] text-[var(--ink-secondary)] opacity-0 shadow-sm outline-none transition-[opacity,transform,color] duration-150 group-hover/toast:opacity-100 group-focus-visible/toast:opacity-100 group-has-[:focus-visible]/toast:opacity-100 hover:text-[var(--ink)] focus-visible:outline-2 focus-visible:outline-offset-1 focus-visible:outline-[var(--accent)] active:scale-[0.92] [@media(hover:none)]:opacity-100"
      >
        <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth={2.2} strokeLinecap="round" className="size-3">
          <path d="M6 6l12 12M18 6L6 18" />
        </svg>
      </ToastClose>
    </Toast>
  )
}

export function GlassToastTitle({
  className = '',
  ...rest
}: { className?: string } & Omit<ComponentProps<typeof ToastTitle>, 'className' | 'render'>) {
  return <ToastTitle className={`leading-snug font-medium text-[var(--ink)] ${className}`} {...rest} />
}

export function GlassToastDescription({
  className = '',
  ...rest
}: { className?: string } & Omit<ComponentProps<typeof ToastDescription>, 'className' | 'render'>) {
  return <ToastDescription className={`leading-snug text-[var(--ink-secondary)] ${className}`} {...rest} />
}

export function GlassToastAction({
  className = '',
  ...rest
}: { className?: string } & Omit<ComponentProps<typeof ToastAction>, 'className' | 'render'>) {
  return (
    <ToastAction
      className={`${BUTTON} border border-[var(--hairline)] bg-[var(--surface-container)] text-[var(--ink)] hover:bg-[var(--surface-high)] ${className}`}
      {...rest}
    />
  )
}

export function GlassToastClose({
  className = '',
  ...rest
}: { className?: string } & Omit<ComponentProps<typeof ToastClose>, 'className' | 'render'>) {
  return (
    <ToastClose
      className={`${BUTTON} -mx-1 px-2.5 text-[var(--ink-secondary)] hover:text-[var(--ink)] ${className}`}
      {...rest}
    />
  )
}

function TypeIcon() {
  const show = 'hidden size-4 shrink-0 text-[var(--accent)]'
  const stroke = {
    viewBox: '0 0 24 24',
    fill: 'none',
    stroke: 'currentColor',
    strokeWidth: 2,
    strokeLinecap: 'round',
    strokeLinejoin: 'round',
    'aria-hidden': true,
  } as const
  return (
    <>
      <svg {...stroke} className={`${show} group-data-[type=success]/toast:block`}>
        <circle cx="12" cy="12" r="9" opacity="0.3" />
        <path d="M8 12.5l2.75 2.75L16 9.5" />
      </svg>
      <svg {...stroke} className={`${show} group-data-[type=info]/toast:block`}>
        <circle cx="12" cy="12" r="9" opacity="0.3" />
        <path d="M12 11v5.5M12 7.75v.01" />
      </svg>
      <svg {...stroke} className={`${show} group-data-[type=warning]/toast:block`}>
        <path d="M12 4.5l8.5 14.5h-17z" opacity="0.3" />
        <path d="M12 10.5v3.75M12 16.9v.01" />
      </svg>
      <svg {...stroke} className={`${show} group-data-[type=error]/toast:block`}>
        <circle cx="12" cy="12" r="9" opacity="0.3" />
        <path d="M9 9l6 6M15 9l-6 6" />
      </svg>
      <svg {...stroke} className={`${show} animate-spin group-data-[type=loading]/toast:block`}>
        <circle cx="12" cy="12" r="9" opacity="0.2" />
        <path d="M21 12a9 9 0 0 0-9-9" />
      </svg>
    </>
  )
}

export default GlassToaster
