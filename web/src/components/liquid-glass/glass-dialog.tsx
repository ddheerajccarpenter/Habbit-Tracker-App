import {
  AlertDialog,
  AlertDialogBackdrop,
  AlertDialogClose,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogTitle,
  AlertDialogTrigger,
  type AlertDialogProps,
} from '@ui-sdk/react/alert-dialog'
import {
  Dialog,
  DialogBackdrop,
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogTitle,
  DialogTrigger,
  type DialogProps,
} from '@ui-sdk/react/dialog'
import {
  Children,
  createContext,
  useContext,
  type ButtonHTMLAttributes,
  type ComponentProps,
  type CSSProperties,
  type HTMLAttributes,
  type ReactElement,
  type ReactNode,
} from 'react'

import { GlassButton, type GlassButtonProps } from './glass-button'

export { createAlertDialogController, createConfirm } from '@ui-sdk/react/alert-dialog'
export { createDialogController } from '@ui-sdk/react/dialog'

export type GlassDialogProps =
  | (Omit<DialogProps, 'presentation'> & { alert?: false })
  | (AlertDialogProps & { alert: true })

export type GlassDialogTriggerProps = {
  children?: ReactNode
  asChild?: boolean
  className?: string
} & Pick<GlassButtonProps, 'material' | 'size' | 'icon' | 'iconPosition'> &
  Omit<ComponentProps<typeof DialogTrigger>, 'children' | 'className' | 'render'>

export type GlassDialogContentProps = {
  children?: ReactNode
  className?: string
  dim?: number
} & Omit<ComponentProps<typeof DialogContent>, 'children' | 'className' | 'render'>

export type GlassDialogCloseProps = {
  variant?: 'quiet' | 'solid' | 'destructive'
  className?: string
} & Omit<ComponentProps<typeof DialogClose>, 'className' | 'render'>

const DIM = 0.45

// <= 220ms open / <= 150ms close, subtle 0.98->1->0.99 scale, opacity-only under reduced motion.
const MOTION =
  'transition-[opacity,scale] duration-200 ease-[cubic-bezier(0.2,0,0,1)] data-[starting-style]:scale-[0.98] data-[starting-style]:opacity-0 data-[ending-style]:scale-[0.99] data-[ending-style]:opacity-0 data-[ending-style]:duration-150 data-[ending-style]:ease-out motion-reduce:transition-[opacity] motion-reduce:data-[starting-style]:scale-100 motion-reduce:data-[ending-style]:scale-100'

const WIDTH = {
  dialog: 'w-[min(28rem,calc(100%-2rem))]',
  alert: 'w-[min(21rem,calc(100%-2rem))]',
}

const ACTION =
  'inline-flex h-11 cursor-pointer items-center justify-center gap-2 rounded-full px-5 text-sm font-medium whitespace-nowrap outline-none transition-[background-color,transform,color,opacity,filter] duration-150 ease-out select-none focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)] active:not-disabled:scale-[0.96] motion-reduce:transition-none motion-reduce:active:scale-100 disabled:cursor-not-allowed disabled:opacity-45 data-[pending]:opacity-60 [&_svg]:size-4 [&_svg]:shrink-0'

const LOOK = {
  quiet: 'border border-[var(--hairline)] bg-[var(--surface-low)] text-[var(--ink)] hover:bg-[var(--surface-container)]',
  solid: 'border border-transparent bg-[var(--accent)] text-[var(--accent-contrast)] hover:brightness-95 dark:hover:brightness-110',
  destructive: 'border border-transparent bg-[#B3261E]/12 text-[#8C1D18] hover:bg-[#B3261E]/18 dark:bg-[#F2B8B5]/16 dark:text-[#F2B8B5] dark:hover:bg-[#F2B8B5]/24',
}

const DIALOG = {
  Trigger: DialogTrigger,
  Backdrop: DialogBackdrop,
  Content: DialogContent,
  Title: DialogTitle,
  Description: DialogDescription,
  Close: DialogClose,
}
const ALERT: typeof DIALOG = {
  Trigger: AlertDialogTrigger as typeof DialogTrigger,
  Backdrop: AlertDialogBackdrop,
  Content: AlertDialogContent,
  Title: AlertDialogTitle,
  Description: AlertDialogDescription,
  Close: AlertDialogClose,
}
const Parts = createContext(DIALOG)
const Modal = createContext<DialogProps['modal']>(true)

export function GlassDialog(props: GlassDialogProps) {
  if (props.alert) {
    const { alert: _, children, ...options } = props
    return (
      <AlertDialog {...options}>
        <Parts.Provider value={ALERT}>{children}</Parts.Provider>
      </AlertDialog>
    )
  }
  const { alert: _, children, modal = true, ...options } = props
  return (
    <Dialog modal={modal} {...options}>
      <Modal.Provider value={modal}>{children}</Modal.Provider>
    </Dialog>
  )
}

export function GlassDialogTrigger({
  children,
  asChild = false,
  className,
  material,
  size,
  icon,
  iconPosition,
  ...rest
}: GlassDialogTriggerProps) {
  const { Trigger } = useContext(Parts)
  if (asChild) return <Trigger render={Children.only(children) as ReactElement} {...rest} />
  return (
    <Trigger
      render={<GlassButton material={material} size={size} icon={icon} iconPosition={iconPosition} className={className} />}
      {...rest}
    >
      {children}
    </Trigger>
  )
}

export function GlassDialogContent({
  children,
  className = '',
  dim = DIM,
  inline = false,
  onKeyDown,
  ...rest
}: GlassDialogContentProps) {
  const modal = useContext(Modal)
  const parts = useContext(Parts)
  const { Backdrop, Content } = parts
  const place = inline ? 'absolute z-50' : 'fixed'
  const within = inline ? 'max-h-[calc(100%-2rem)]' : 'max-h-[calc(100dvh-2rem)]'
  const hasWidth = /(^|\s)!?(max-w-|w-)/.test(className)

  return (
    <>
      {modal !== false && dim > 0 && (
        <Backdrop
          className={`${place} inset-0 m-0 size-auto border-0 bg-black/(--dialog-dim) p-0 transition-opacity duration-200 ease-out data-[starting-style]:opacity-0 data-[ending-style]:opacity-0 data-[ending-style]:duration-150`}
          style={{ '--dialog-dim': `${Math.min(1, dim) * 100}%` } as CSSProperties}
        />
      )}
      <Content
        inline={inline}
        onKeyDown={(event) => {
          if (event.metaKey && event.key === '.') {
            event.preventDefault()
            event.currentTarget.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', code: 'Escape', bubbles: true, cancelable: true }))
          }
          onKeyDown?.(event)
        }}
        className={`${place} inset-0 m-auto flex h-fit ${within} ${hasWidth ? 'w-[calc(100%-2rem)]' : WIDTH[parts === ALERT ? 'alert' : 'dialog']} flex-col overflow-y-auto overscroll-contain rounded-[28px] border border-[var(--hairline)] bg-[var(--surface)] p-6 text-[15px] text-[var(--ink)] shadow-[0_24px_56px_rgba(33,24,19,0.22)] outline-none dark:shadow-[0_24px_56px_rgba(0,0,0,0.58)] ${MOTION} ${className}`}
        {...rest}
      >
        {children}
      </Content>
    </>
  )
}

export function GlassDialogIcon({
  className = '',
  ...rest
}: { className?: string } & Omit<HTMLAttributes<HTMLDivElement>, 'className'>) {
  return (
    <div
      aria-hidden="true"
      className={`mb-2 flex size-11 shrink-0 items-center justify-center rounded-full bg-[var(--surface-container)] text-[var(--ink)] [&_svg]:size-5 [&_svg]:shrink-0 ${className}`}
      {...rest}
    />
  )
}

export function GlassDialogTitle({
  className = '',
  ...rest
}: { className?: string } & Omit<ComponentProps<typeof DialogTitle>, 'className' | 'render'>) {
  const { Title } = useContext(Parts)
  return <Title className={`text-lg leading-snug font-semibold text-pretty text-[var(--ink)] ${className}`} {...rest} />
}

export function GlassDialogDescription({
  className = '',
  ...rest
}: { className?: string } & Omit<ComponentProps<typeof DialogDescription>, 'className' | 'render'>) {
  const { Description } = useContext(Parts)
  return <Description className={`mt-1.5 text-sm leading-relaxed text-pretty text-[var(--ink-secondary)] ${className}`} {...rest} />
}

export function GlassDialogFooter({
  className = '',
  stack,
  children,
  ...rest
}: { className?: string; stack?: boolean } & Omit<HTMLAttributes<HTMLDivElement>, 'className'>) {
  const stacked = stack ?? Children.toArray(children).length > 2
  const layout = stacked ? 'flex-col-reverse' : 'flex-wrap-reverse *:grow *:basis-[calc(50%-6px)]'
  return (
    <div className={`mt-5 flex gap-2.5 ${layout} ${className}`} {...rest}>
      {children}
    </div>
  )
}

export function GlassDialogClose({ variant = 'quiet', className = '', type, action, ...rest }: GlassDialogCloseProps) {
  const { Close } = useContext(Parts)
  const look = `${ACTION} ${LOOK[variant]} ${className}`
  if (type === 'submit') return <button type="submit" className={look} {...(rest as ButtonHTMLAttributes<HTMLButtonElement>)} />
  return <Close action={action} className={look} {...rest} />
}

export default GlassDialog
