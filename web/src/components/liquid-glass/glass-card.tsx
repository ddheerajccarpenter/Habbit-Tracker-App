import type { HTMLAttributes, ReactNode } from 'react'

export type GlassCardProps = {
  children?: ReactNode
  className?: string
} & Omit<HTMLAttributes<HTMLDivElement>, 'children' | 'className'>

export function GlassCard({ children, className = '', ...rest }: GlassCardProps) {
  const corners = /(^|\s)!?rounded-/.test(className) ? '' : 'rounded-[24px]'
  const surfaceBg = /(^|\s)!?bg-/.test(className) ? '' : 'bg-[var(--surface)]'
  const borderCls = /(^|\s)!?border($|-)/.test(className) ? '' : 'border border-[var(--hairline)]'

  return (
    <div className={`relative ${corners} ${surfaceBg} ${borderCls} text-[var(--ink)] ${className}`} {...rest}>
      {children}
    </div>
  )
}

export default GlassCard
