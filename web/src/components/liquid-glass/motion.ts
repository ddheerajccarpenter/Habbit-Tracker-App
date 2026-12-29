import { useSyncExternalStore } from 'react'

export type Spring = { x: number; v: number }
export type Period = { response: number; damping: number }

export const clamp = (x: number, low = 0, high = 1) => Math.max(low, Math.min(high, x))
export const lerp = (a: number, b: number, t: number) => a + (b - a) * t

export const prefersReducedMotion = () =>
  typeof window !== 'undefined' &&
  typeof window.matchMedia === 'function' &&
  window.matchMedia('(prefers-reduced-motion: reduce)').matches

/** Damped spring toward `target` (omega = angular speed, zeta = damping ratio; 1 = critical, no bounce). */
export function stepSpring(s: Spring, target: number, omega: number, zeta: number, dt: number) {
  const d = s.x - target
  if (zeta > 0.9995) {
    const b = s.v + omega * d
    const e = Math.exp(-omega * dt)
    s.x = target + (d + b * dt) * e
    s.v = (s.v - omega * b * dt) * e
  } else {
    const wd = omega * Math.sqrt(1 - zeta * zeta)
    const b = (s.v + zeta * omega * d) / wd
    const e = Math.exp(-zeta * omega * dt)
    const cos = Math.cos(wd * dt)
    const sin = Math.sin(wd * dt)
    const x = (d * cos + b * sin) * e
    s.x = target + x
    s.v = e * wd * (b * cos - d * sin) - zeta * omega * x
  }
  const settled = Math.abs(s.x - target) < 5e-4 * Math.max(1, Math.abs(target)) && Math.abs(s.v) < 0.005
  if (settled) {
    s.x = target
    s.v = 0
  }
  return !settled
}

/** Tactile press spring for controls that have weight. */
export const PRESS = { omega: 16, zeta: 0.6 }

/** Calm critically damped defaults (damping 1.0) for taps, menus, and toggles. */
export const CALM_TAP: Period = { response: 0.25, damping: 1 }

/** Tab bar motion constants: 0.85 settle is reserved for drag/gesture release; taps use damping 1.0. */
export const TAB_BAR = {
  settle: { response: 0.4, damping: 0.85 },
  follow: { response: 0.2, damping: 0.85 },
  size: { response: 0.25, damping: 1 },
  lift: 16,
  rise: { response: 0.25, damping: 1 },
  fade: { response: 0.4, damping: 1 },
  hang: 0.22,
  near: 8,
  pull: 32,
}

/** Quick tempo multipliers and timings (<= 250ms open / <= 200ms close). */
export const QUICK = {
  stretch: { open: 2.12, close: 1.12 },
  morph: { open: 3.4, close: 2.08 },
  menu: { open: 0.4, close: 0.27 },
}

export type GlassTempo = 'default' | 'quick'

let tempoNow: GlassTempo = 'default'
const tempoListeners = new Set<() => void>()

export const glassTempo = () => tempoNow

export function setGlassTempo(tempo: GlassTempo) {
  tempoNow = tempo
  if (typeof document !== 'undefined') {
    if (tempo === 'quick') document.documentElement.dataset.glassTempo = 'quick'
    else delete document.documentElement.dataset.glassTempo
  }
  tempoListeners.forEach((l) => l())
}

export function onGlassTempo(listener: () => void) {
  tempoListeners.add(listener)
  return () => {
    tempoListeners.delete(listener)
  }
}

export const tempoOf = (own?: GlassTempo) => own ?? tempoNow

export function useGlassTempo(): GlassTempo {
  return useSyncExternalStore(onGlassTempo, glassTempo, () => 'default')
}

/** Bar swell and pull weight based on capsule dimensions. */
export function weigh(w: number, h: number) {
  const long = Math.max(w, h)
  const small = long < 120
  const t = small ? 0 : clamp((Math.min(w, h) - 44) / 116)
  const s = small ? 0 : clamp((long - 44) / 116)
  return {
    scale: long > 0 ? 1 + (16 - 12 * t) / long : 1,
    threshold: small ? 2000 : 6000 + 18000 * t,
    hold: { response: 0.262 + 0.052 * s, damping: 1 },
    release: { response: 0.4 - 0.04 * s, damping: 0.85 },
  }
}

/** Asymptotic soft clamp past [low, high] for rubber-band resistance. */
export function soft(x: number, low: number, high: number) {
  const edge = clamp(x, low, high)
  const tail = (high - low) / 3
  return tail > 0 ? edge + tail * Math.tanh((0.55 * (x - edge)) / tail) : edge
}

const makeSpring = (x = 0): Spring => ({ x, v: 0 })

const stepPeriod = (s: Spring, target: number, { response, damping }: Period, dt: number, unit = 1) => {
  const moving = stepSpring(s, target, (2 * Math.PI) / response, damping, dt)
  if (!moving || Math.abs(s.x - target) * unit >= 0.01 || Math.abs(s.v) * unit >= 0.2) return moving
  s.x = target
  s.v = 0
  return false
}

/** Subtle velocity-driven stretch for the sliding dock pill during drag. */
export function createFlex() {
  const width = makeSpring(1)
  const height = makeSpring(1)
  const drift = makeSpring()
  let at: number | null = null
  let speed = 0
  let change = 0
  let sampled = false
  let since = 0
  let to = { w: 1, h: 1, x: 0, by: { response: 0.444, damping: 0.85 } }

  const reset = () => {
    at = null
    sampled = false
    speed = change = since = 0
    width.x = height.x = 1
    drift.x = width.v = height.v = drift.v = 0
    to = { ...to, w: 1, h: 1, x: 0 }
  }

  return {
    width,
    height,
    drift,
    reset,
    step(dt: number, x: number, w: number, h: number) {
      since += dt
      const drawn = x + drift.x * width.x
      if (at === null || since > 0.05 + 1e-9) {
        sampled = false
        at = drawn
        speed = change = since = 0
      } else if (since >= 0.4 / 120) {
        const next = at + 0.3 * (drawn - at)
        const weight = sampled ? 0.3 : 1
        const now = speed + weight * ((next - at) / since - speed)
        change += weight * ((Math.abs(now) - Math.abs(speed)) / since - change)
        speed = now
        at = next
        sampled = true
        since = 0
      }
      const a = stepPeriod(width, to.w, to.by, dt, w)
      const b = stepPeriod(height, to.h, to.by, dt, h)
      const c = stepPeriod(drift, to.x, to.by, dt)
      const t = clamp((Math.min(w, h) - 37) / 33)
      const room = 10 + 90 * t
      const low = 0.9 - 0.15 * t
      const high = 1.1 + 0.05 * t
      const push = Math.abs(change) < 0.001 ? 0 : change / (2000 + 500 * t)
      const widest = Math.min(high, 1 + room / w)
      const thinnest = Math.max(low, 1 - room / h)
      const sx = soft(1 + push * (widest - 1), Math.max(low, 1 - room / w), widest)
      const sy = soft(1 + push * (thinnest - 1), thinnest, Math.min(high, 1 + room / h))
      to = {
        w: sx,
        h: sy,
        x: (((1 - sx) * w) / 2) * (speed < -0.001 ? -1 : 1),
        by: { response: 0.444 + 0.056 * t, damping: 0.85 },
      }
      return a || b || c || Math.abs(sx - width.x) > 1e-4 || Math.abs(sy - height.x) > 1e-4
    },
  }
}

export type TabSlot = { x: number; w: number; off?: boolean }
export type TabBarSize = { w: number; h: number; slots: readonly TabSlot[] }

export type TabBarFrame = {
  bar: { x: number; y: number; sx: number; sy: number }
  lens: { x: number; w: number; grow: number; sy: number }
  up: number
  size: number
  moving: boolean
}

export function createTabBarMotion(size: TabBarSize, selected: number) {
  let at = size
  let index = selected
  const centre = (i: number) => at.slots[i]?.x ?? at.w / 2
  const x = makeSpring(centre(index))
  const w = makeSpring(at.slots[index]?.w ?? at.h)
  let goal = x.x
  let wide = w.x
  let how: Period = CALM_TAP

  const lift = makeSpring()
  let raised = false
  let raisedFor = 0
  let lowering = false
  let arriving = false
  const flex = createFlex()
  let bending = false

  let weight = weigh(at.w, at.h)
  const grow = makeSpring(1)
  const pullX = makeSpring()
  const pullY = makeSpring()
  const strain = makeSpring()
  let to = { grow: 1, x: 0, y: 0, strain: 0 }

  let hold: { index: number; from: { x: number; y: number }; over: number; dragged: boolean } | null = null

  const tabAt = (px: number) => {
    const inside = (s?: TabSlot) => !!s && px >= s.x - s.w / 2 && px < s.x + s.w / 2
    return inside(at.slots[index]) ? index : at.slots.findIndex(inside)
  }
  const nearest = (px: number) =>
    at.slots.reduce((best, s, i) => (Math.abs(s.x - px) < Math.abs(centre(best) - px) ? i : best), 0)
  const travel = (i: number, target: number, by: Period) => {
    goal = target
    wide = at.slots[i]?.w ?? wide
    how = by
  }
  const pullTo = (p: { x: number; y: number }) => {
    if (!hold) return
    const { from } = hold
    const along = (now: number, start: number, length: number) => {
      const way = now - start
      const inside = clamp(now, 0, length) - clamp(start, 0, length)
      return Math.sign(way) * Math.min(TAB_BAR.pull / Math.max(1, length), (Math.abs(way) - 0.75 * Math.abs(inside)) / weight.threshold)
    }
    const dx = along(p.x, from.x, at.w)
    const dy = along(p.y, from.y, at.h)
    to = { grow: weight.scale, x: dx * at.w, y: dy * at.h, strain: Math.abs(dx) - Math.abs(dy) }
  }

  return {
    get selected() {
      return index
    },
    get held() {
      return !!hold
    },
    get over() {
      return hold ? hold.over : index
    },
    layout(next: TabBarSize) {
      at = next
      weight = weigh(at.w, at.h)
      if (!hold) travel(index, centre(index), CALM_TAP)
    },
    rest(i: number) {
      index = i
      travel(i, centre(i), CALM_TAP)
      x.x = goal
      w.x = wide
      x.v = w.v = 0
      lift.x = lift.v = 0
      grow.x = 1
      grow.v = 0
      pullX.x = pullX.v = pullY.x = pullY.v = strain.x = strain.v = 0
      flex.reset()
    },
    press(p: { x: number; y: number }) {
      const i = tabAt(p.x)
      if (i < 0 || at.slots[i].off) return false
      arriving = lowering = false
      hold = { index: i, from: p, over: i, dragged: false }
      pullTo(p)
      travel(i, centre(i), CALM_TAP)
      raised = true
      raisedFor = 0
      return true
    },
    move(p: { x: number; y: number }) {
      if (!hold) return
      const way = p.x - hold.from.x
      const next = tabAt(p.x)
      hold.over = next >= 0 ? next : nearest(p.x)
      pullTo(p)
      if (way === 0 && !hold.dragged) return
      hold.dragged = true
      const half = (at.slots[hold.over]?.w ?? wide) / 2
      travel(hold.over, clamp(centre(hold.index) + way, half, Math.max(half, at.w - half)), TAB_BAR.follow)
    },
    release(choose: boolean) {
      if (!hold) return index
      const { over, dragged } = hold
      hold = null
      to = { grow: 1, x: 0, y: 0, strain: 0 }
      if (choose && at.slots[over] && !at.slots[over].off) index = over
      // Drag release uses 0.85 settle; plain taps settle calmly with damping 1.0.
      travel(index, centre(index), dragged ? TAB_BAR.settle : CALM_TAP)
      arriving = Math.abs(x.x - goal) >= TAB_BAR.near
      lowering = !arriving
      return index
    },
    select(i: number) {
      if (hold || i === index) return
      index = i
      travel(i, centre(i), CALM_TAP)
    },
    step(dt: number): TabBarFrame {
      const a = stepPeriod(x, goal, how, dt)
      const b = stepPeriod(w, wide, TAB_BAR.size, dt)
      if (arriving && Math.abs(x.x - goal) < TAB_BAR.near) {
        arriving = false
        lowering = true
      }
      raisedFor += dt
      if (lowering && raisedFor >= TAB_BAR.hang) raised = lowering = false
      const c = stepPeriod(lift, raised ? 1 : 0, TAB_BAR.rise, dt, TAB_BAR.lift)
      const by = hold ? weight.hold : weight.release
      const e = stepPeriod(grow, to.grow, by, dt, at.w)
      const f = stepPeriod(pullX, to.x, by, dt)
      const g = stepPeriod(pullY, to.y, by, dt)
      const h = stepPeriod(strain, to.strain, by, dt, at.w)
      const sx = Math.max(0.01, grow.x + strain.x)
      const sy = Math.max(0.01, grow.x - strain.x)
      if (raised || c || bending) {
        bending = flex.step(
          dt,
          at.w / 2 + pullX.x * sx + (x.x - at.w / 2) * sx,
          wide + (raised ? TAB_BAR.lift : 0),
          at.h - 8 + (raised ? TAB_BAR.lift : 0),
        )
      } else {
        flex.reset()
      }
      return {
        bar: { x: pullX.x * sx, y: pullY.x * sy, sx, sy },
        lens: {
          x: x.x + flex.drift.x * flex.width.x,
          w: (w.x + TAB_BAR.lift * 0.25 * lift.x) * flex.width.x,
          grow: TAB_BAR.lift * 0.15 * lift.x,
          sy: flex.height.x,
        },
        up: clamp(lift.x),
        size: lift.x,
        moving: a || b || c || e || f || g || h || bending || arriving || lowering || !!hold,
      }
    },
  }
}
