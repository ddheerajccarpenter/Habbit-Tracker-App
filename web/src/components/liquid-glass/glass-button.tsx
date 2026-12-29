import { Button } from '@ui-sdk/react/button'
import { Children, cloneElement, type ComponentProps, type ReactElement, type ReactNode } from 'react'

export type GlassButtonSize = 'sm' | 'md' | 'lg' | 'xl'
export type GlassButtonMaterial = 'clear' | 'tinted'

export type GlassButtonProps = {
  children?: ReactNode
  material?: GlassButtonMaterial
  size?: GlassButtonSize
  icon?: ReactNode
  iconPosition?: 'start' | 'end'
  asChild?: boolean
  static?: boolean
  className?: string
} & Omit<ComponentProps<typeof Button>, 'children' | 'className' | 'render'>

const sizes: Record<GlassButtonSize, string> = {
  sm: 'h-8 gap-1.5 px-3.5 text-[13px] [&_svg]:size-3.5',
  md: 'h-10 gap-2 px-4 text-sm [&_svg]:size-4',
  lg: 'h-12 gap-2 px-5 text-[15px] [&_svg]:size-[18px]',
  xl: 'h-14 gap-2.5 px-7 text-base [&_svg]:size-5',
}

export function GlassButton({
  children,
  material = 'clear',
  size = 'md',
  icon,
  iconPosition = 'end',
  asChild = false,
  static: isStatic = false,
  className = '',
  type = 'button',
  ...rest
}: GlassButtonProps) {
  const own = asChild
    ? `${(Children.only(children) as ReactElement<{ className?: string }>).props.className ?? ''} ${className}`
    : className
  const corners = /(^|\s)!?rounded-/.test(own) ? '' : 'rounded-full'
  const hasBg = /(^|\s)!?bg-/.test(own)
  const hasText = /(^|\s)!?text-(?:\[|white|black|neutral|red|emerald|amber|stone|zinc|slate)/.test(own)
  const hasBorder = /(^|\s)!?border($|-)/.test(own)

  const tone =
    material === 'tinted'
      ? `${hasBg ? '' : 'bg-[var(--accent)] hover:brightness-95 dark:hover:brightness-110'} ${hasText ? '' : 'text-[var(--accent-contrast)]'} ${hasBorder ? '' : 'border border-transparent'}`
      : `${hasBg ? '' : 'bg-[var(--surface-low)] hover:bg-[var(--surface-container)]'} ${hasText ? '' : 'text-[var(--ink)]'} ${hasBorder ? '' : 'border border-[var(--hairline)]'}`

  const press = isStatic ? '' : 'active:not-disabled:scale-[0.96] motion-reduce:active:scale-100'
  const classes = `inline-flex shrink-0 cursor-pointer items-center justify-center ${corners} font-medium whitespace-nowrap outline-none transition-[transform,background-color,border-color,color,opacity,filter] duration-150 ease-out focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)] disabled:cursor-not-allowed disabled:opacity-45 aria-disabled:opacity-45 motion-reduce:transition-none [&_svg]:shrink-0 ${press} ${sizes[size]} ${tone}`

  const content = (label: ReactNode) => (
    <>
      {icon && iconPosition === 'start' && icon}
      {label}
      {icon && iconPosition === 'end' && icon}
    </>
  )

  if (asChild) {
    const child = Children.only(children) as ReactElement<{ className?: string; children?: ReactNode }>
    return cloneElement(
      child,
      { ...rest, className: `${classes} ${child.props.className ?? ''} ${className}` } as Record<string, unknown>,
      content(child.props.children),
    )
  }

  return (
    <Button type={type} className={`${classes} ${className}`} {...rest}>
      {content(children)}
    </Button>
  )
}

export default GlassButton
