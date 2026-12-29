import { Checkbox as CheckboxControl } from '@ui-sdk/react/checkbox'
import { useId } from 'react'

import { focusRing, useSyncedState, type Theme } from './shared'

export type CheckboxProps = {
  checked?: boolean
  onChange?: (checked: boolean) => void
  label?: string
  description?: string
  theme?: Theme
  color?: string
  shape?: 'rounded' | 'circle'
  size?: 'sm' | 'md' | 'lg'
  disabled?: boolean
  name?: string
}

const boxSizes = { sm: 18, md: 22, lg: 26 }

export function Checkbox({
  checked = true,
  onChange,
  label = 'Remember this device',
  description,
  theme,
  color,
  shape = 'rounded',
  size = 'md',
  disabled = false,
  name,
}: CheckboxProps) {
  const id = useId()
  const [on, setOn] = useSyncedState(checked, onChange)
  const box = boxSizes[size]
  const radius = shape === 'circle' ? 'rounded-full' : 'rounded-[6px]'

  return (
    <div data-theme={theme} className="flex min-w-0 items-start gap-2.5">
      <CheckboxControl
        id={id}
        checked={on}
        onCheckedChange={(next) => setOn(next === true)}
        disabled={disabled}
        name={name}
        style={{
          width: box,
          height: box,
          backgroundColor: on ? (color ?? 'var(--accent)') : 'var(--surface-low)',
          borderColor: on ? 'transparent' : 'var(--ink-muted)',
        }}
        className={`relative mt-0.5 inline-flex shrink-0 cursor-pointer items-center justify-center border transition-[transform,background-color,border-color] duration-150 ease-out active:not-disabled:scale-[0.94] disabled:cursor-not-allowed disabled:opacity-45 motion-reduce:transition-none ${radius} ${focusRing}`}
      >
        <svg
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="3"
          strokeLinecap="round"
          strokeLinejoin="round"
          aria-hidden="true"
          className="size-[72%] text-white dark:text-[#15110E]"
          style={{
            strokeDasharray: 28,
            strokeDashoffset: on ? 0 : 28,
            opacity: on ? 1 : 0,
            transition: 'stroke-dashoffset 200ms cubic-bezier(0.2, 0, 0, 1), opacity 150ms ease-out',
          }}
        >
          <path d="M5 12.5 10 17.5 19 6.5" />
        </svg>
      </CheckboxControl>
      {label && (
        <label htmlFor={id} className="flex min-w-0 flex-1 cursor-pointer flex-col justify-center select-none" style={{ minHeight: box }}>
          <span className={`truncate text-[13px] leading-snug font-medium ${on ? 'text-[var(--ink-secondary)] line-through decoration-[var(--ink-muted)]' : 'text-[var(--ink)]'}`}>
            {label}
          </span>
          {description && <span className="truncate text-xs text-[var(--ink-secondary)]">{description}</span>}
        </label>
      )}
    </div>
  )
}

export default Checkbox
