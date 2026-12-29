import {
  Menu,
  MenuCheckboxItem,
  MenuContent,
  MenuGroup,
  MenuGroupLabel,
  MenuItem,
  MenuItemIndicator,
  MenuRadioGroup,
  MenuRadioItem,
  MenuSeparator,
  MenuShortcut,
  MenuSub,
  MenuSubContent,
  MenuSubTrigger,
  MenuTrigger,
  type MenuProps,
  type MenuSubProps,
} from '@ui-sdk/react/menu'
import { Children, createContext, useContext, type ComponentProps, type ReactElement, type ReactNode } from 'react'

import { tempoOf, useGlassTempo, type GlassTempo } from './motion'

export type GlassMenuProps = MenuProps & {
  tempo?: GlassTempo
}

export type GlassMenuTriggerProps = {
  children?: ReactNode
  asChild?: boolean
  className?: string
} & Omit<ComponentProps<typeof MenuTrigger>, 'children' | 'className' | 'render'>

export type GlassMenuContentProps = {
  children?: ReactNode
  className?: string
} & Omit<ComponentProps<typeof MenuContent>, 'children' | 'className' | 'render'>

export type GlassMenuItemProps = { className?: string } & Omit<ComponentProps<typeof MenuItem>, 'className' | 'render'>
export type GlassMenuCheckboxItemProps = { children?: ReactNode; className?: string } & Omit<ComponentProps<typeof MenuCheckboxItem>, 'children' | 'className' | 'render'>
export type GlassMenuRadioItemProps = { children?: ReactNode; className?: string } & Omit<ComponentProps<typeof MenuRadioItem>, 'children' | 'className' | 'render'>
export type GlassMenuSubTriggerProps = { children?: ReactNode; className?: string } & Omit<ComponentProps<typeof MenuSubTrigger>, 'children' | 'className' | 'render'>

const TempoContext = createContext<GlassTempo | undefined>(undefined)

const ROW =
  'relative flex h-9 cursor-pointer items-center gap-2.5 rounded-xl px-3 text-sm font-medium whitespace-nowrap text-[var(--ink)] outline-none select-none transition-colors duration-100 data-[disabled]:cursor-not-allowed data-[disabled]:opacity-45 data-[highlighted]:bg-[var(--surface-container)] [&_svg]:size-4 [&_svg]:shrink-0 [&_svg]:text-[var(--ink-secondary)]'

const SURFACE =
  'min-w-44 max-h-[min(24rem,calc(100dvh-2rem))] overflow-y-auto overscroll-contain rounded-2xl border border-[var(--hairline)] bg-[var(--surface)] p-1.5 text-sm text-[var(--ink)] shadow-[0_12px_32px_rgba(33,24,19,0.16)] outline-none dark:shadow-[0_12px_32px_rgba(0,0,0,0.52)]'

const icon = {
  'aria-hidden': true,
  viewBox: '0 0 24 24',
  fill: 'none',
  stroke: 'currentColor',
  strokeWidth: 2,
  strokeLinecap: 'round',
  strokeLinejoin: 'round',
} as const

export function GlassMenu({ children, tempo, ...options }: GlassMenuProps) {
  return (
    <Menu {...options}>
      <TempoContext.Provider value={tempo}>{children}</TempoContext.Provider>
    </Menu>
  )
}

export function GlassMenuTrigger({ children, asChild = false, className = '', ...rest }: GlassMenuTriggerProps) {
  if (asChild) return <MenuTrigger render={Children.only(children) as ReactElement} {...rest} />
  const corners = /(^|\s)!?rounded-/.test(className) ? '' : 'rounded-full'
  return (
    <MenuTrigger
      className={`inline-flex h-10 shrink-0 cursor-pointer items-center justify-center gap-2 ${corners} border border-[var(--hairline)] bg-[var(--surface-low)] px-4 text-sm font-medium whitespace-nowrap text-[var(--ink)] outline-none select-none transition-[transform,background-color,border-color] duration-150 ease-out hover:bg-[var(--surface-container)] active:not-disabled:scale-[0.96] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)] disabled:cursor-not-allowed disabled:opacity-45 motion-reduce:transition-none motion-reduce:active:scale-100 [&_svg]:size-4 [&_svg]:shrink-0 ${className}`}
      {...rest}
    >
      {children}
    </MenuTrigger>
  )
}

export function GlassMenuContent({
  children,
  className = '',
  side = 'bottom',
  align = 'start',
  sideOffset = 8,
  ...rest
}: GlassMenuContentProps) {
  const ownTempo = useContext(TempoContext)
  useGlassTempo()
  const quick = tempoOf(ownTempo) === 'quick'
  const timing = quick
    ? 'duration-[180ms] data-[ending-style]:duration-[120ms]'
    : 'duration-[220ms] data-[ending-style]:duration-[150ms]'

  return (
    <MenuContent
      side={side}
      align={align}
      sideOffset={sideOffset}
      className={`${SURFACE} origin-(--transform-origin) transition-[opacity,scale] ${timing} ease-[cubic-bezier(0.2,0,0,1)] data-[starting-style]:scale-[0.96] data-[starting-style]:opacity-0 data-[ending-style]:scale-[0.97] data-[ending-style]:opacity-0 data-[ending-style]:ease-out motion-reduce:transition-[opacity] motion-reduce:data-[starting-style]:scale-100 motion-reduce:data-[ending-style]:scale-100 ${className}`}
      {...rest}
    >
      <div className="flex flex-col">{children}</div>
    </MenuContent>
  )
}

export function GlassMenuItem({ className = '', ...rest }: GlassMenuItemProps) {
  return (
    <MenuItem
      className={`${ROW} data-[destructive]:text-[#8C1D18] data-[destructive]:[&_svg]:text-current dark:data-[destructive]:text-[#F2B8B5] ${className}`}
      {...rest}
    />
  )
}

export function GlassMenuCheckboxItem({ children, className = '', ...rest }: GlassMenuCheckboxItemProps) {
  return (
    <MenuCheckboxItem className={`${ROW} ${className}`} {...rest}>
      {children}
      <MenuItemIndicator className="ml-auto pl-4 text-[var(--accent)]">
        <svg {...icon} strokeWidth={2.2} className="size-4">
          <path d="M5 12.5l4.5 4.5L19 7.5" />
        </svg>
      </MenuItemIndicator>
    </MenuCheckboxItem>
  )
}

export function GlassMenuRadioGroup({
  className = '',
  ...rest
}: { className?: string } & Omit<ComponentProps<typeof MenuRadioGroup>, 'className' | 'render'>) {
  return <MenuRadioGroup className={`flex flex-col ${className}`} {...rest} />
}

export function GlassMenuRadioItem({ children, className = '', ...rest }: GlassMenuRadioItemProps) {
  return (
    <MenuRadioItem className={`${ROW} ${className}`} {...rest}>
      {children}
      <MenuItemIndicator className="ml-auto pl-4 text-[var(--accent)]">
        <span aria-hidden="true" className="block size-2 rounded-full bg-current" />
      </MenuItemIndicator>
    </MenuRadioItem>
  )
}

export function GlassMenuGroup({
  className = '',
  ...rest
}: { className?: string } & Omit<ComponentProps<typeof MenuGroup>, 'className' | 'render'>) {
  return <MenuGroup className={`flex flex-col ${className}`} {...rest} />
}

export function GlassMenuLabel({
  className = '',
  ...rest
}: { className?: string } & Omit<ComponentProps<typeof MenuGroupLabel>, 'className' | 'render'>) {
  return (
    <MenuGroupLabel
      className={`px-3 pt-2 pb-1 text-xs font-medium text-[var(--ink-muted)] select-none ${className}`}
      {...rest}
    />
  )
}

export function GlassMenuShortcut({
  className = '',
  ...rest
}: { className?: string } & Omit<ComponentProps<typeof MenuShortcut>, 'className' | 'render'>) {
  return <MenuShortcut className={`font-mono-num ml-auto pl-6 text-xs text-[var(--ink-muted)] ${className}`} {...rest} />
}

export function GlassMenuSeparator({ className = '' }: { className?: string }) {
  return <MenuSeparator className={`mx-3 my-1 h-px shrink-0 bg-[var(--hairline)] ${className}`} />
}

export function GlassMenuSub(props: MenuSubProps) {
  return <MenuSub {...props} />
}

export function GlassMenuSubTrigger({ children, className = '', ...rest }: GlassMenuSubTriggerProps) {
  return (
    <MenuSubTrigger className={`${ROW} data-[open]:bg-[var(--surface-container)] ${className}`} {...rest}>
      {children}
      <svg {...icon} className="ml-auto size-4 opacity-60 rtl:-scale-x-100">
        <path d="M9 6l6 6-6 6" />
      </svg>
    </MenuSubTrigger>
  )
}

export function GlassMenuSubContent({
  children,
  className = '',
  sideOffset = 10,
  alignOffset = -6,
  ...rest
}: GlassMenuContentProps) {
  return (
    <MenuSubContent
      sideOffset={sideOffset}
      alignOffset={alignOffset}
      className={`${SURFACE} origin-(--transform-origin) transition-[opacity,scale] duration-150 ease-[cubic-bezier(0.2,0,0,1)] data-[starting-style]:scale-[0.96] data-[starting-style]:opacity-0 data-[ending-style]:scale-[0.97] data-[ending-style]:opacity-0 data-[ending-style]:duration-100 motion-reduce:transition-[opacity] motion-reduce:data-[starting-style]:scale-100 motion-reduce:data-[ending-style]:scale-100 ${className}`}
      {...rest}
    >
      <div className="flex flex-col">{children}</div>
    </MenuSubContent>
  )
}

export default GlassMenu
