import { createContext, useContext, type ReactNode } from 'react'

export type GlassSurface = 'tonal' | 'elevated' | 'solid'

const SurfaceContext = createContext<GlassSurface | null>(null)

export function GlassSurfaceProvider({ surface, children }: { surface: GlassSurface; children?: ReactNode }) {
  return <SurfaceContext.Provider value={surface}>{children}</SurfaceContext.Provider>
}

export function useGlassSurface(own?: GlassSurface, otherwise: GlassSurface = 'solid'): GlassSurface {
  const around = useContext(SurfaceContext)
  return own ?? around ?? otherwise
}
