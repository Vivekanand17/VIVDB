import { useEffect, useState, useMemo } from 'react'

/* ─── Icon library (Lucide-style outline icons) ─── */
const ICONS = {
  database: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <ellipse cx="12" cy="5" rx="9" ry="3" />
      <path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5" />
      <path d="M3 12c0 1.66 4 3 9 3s9-1.34 9-3" />
    </svg>
  ),
  cloud: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M17.5 19H9a7 7 0 1 1 6.71-9h1.79a4.5 4.5 0 1 1 0 9Z" />
    </svg>
  ),
  server: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <rect x="2" y="2" width="20" height="8" rx="2" />
      <rect x="2" y="14" width="20" height="8" rx="2" />
      <circle cx="6" cy="6" r="1" />
      <circle cx="6" cy="18" r="1" />
    </svg>
  ),
  brain: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M12 4a4 4 0 0 1 3.5 2.1A4 4 0 0 1 18 8a4 4 0 0 1 1.1 2.5A4 4 0 0 1 18 14a4 4 0 0 1-2.5 3.9A4 4 0 0 1 12 20a4 4 0 0 1-3.5-2.1A4 4 0 0 1 6 14a4 4 0 0 1-1.1-2.5A4 4 0 0 1 6 8a4 4 0 0 1 2.5-3.9A4 4 0 0 1 12 4z" />
      <path d="M9 12h6" />
      <path d="M12 9v6" />
    </svg>
  ),
  code: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="m8 6-6 6 6 6" />
      <path d="m16 6 6 6-6 6" />
    </svg>
  ),
  json: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M14 3v4a1 1 0 0 0 1 1h4" />
      <path d="M17 21H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h7l5 5v11a2 2 0 0 1-2 2z" />
      <path d="M9 12h6" />
      <path d="M9 16h6" />
    </svg>
  ),
  chart: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M18 20V10" />
      <path d="M12 20V4" />
      <path d="M6 20v-6" />
    </svg>
  ),
  shield: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
    </svg>
  ),
  search: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="11" cy="11" r="8" />
      <path d="m21 21-4.35-4.35" />
    </svg>
  ),
  graph: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="5" r="2" />
      <circle cx="5" cy="19" r="2" />
      <circle cx="19" cy="19" r="2" />
      <path d="M12 7v3" />
      <path d="M7 17.5 10 14" />
      <path d="M17 17.5 14 14" />
      <circle cx="12" cy="12" r="1" />
    </svg>
  ),
  api: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M5 12h14" />
      <path d="m12 5 7 7-7 7" />
    </svg>
  ),
  dashboard: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="3" width="7" height="7" rx="1" />
      <rect x="14" y="3" width="7" height="7" rx="1" />
      <rect x="3" y="14" width="7" height="7" rx="1" />
      <rect x="14" y="14" width="7" height="7" rx="1" />
    </svg>
  ),
  flowchart: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <rect x="4" y="2" width="6" height="6" rx="1" />
      <rect x="14" y="2" width="6" height="6" rx="1" />
      <rect x="9" y="16" width="6" height="6" rx="1" />
      <path d="M10 5h4" />
      <path d="M12 8v8" />
    </svg>
  ),
  briefcase: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <rect x="2" y="7" width="20" height="14" rx="2" />
      <path d="M16 7V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v2" />
    </svg>
  ),
  growth: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M3 20h18" />
      <path d="M7 20V8l5 5 5-5 4 4V4" />
      <path d="M17 4h4v4" />
    </svg>
  ),
  settings: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="3" />
      <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z" />
    </svg>
  ),
  document: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
      <polyline points="14 2 14 8 20 8" />
      <line x1="16" y1="13" x2="8" y2="13" />
      <line x1="16" y1="17" x2="8" y2="17" />
    </svg>
  ),
  automation: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M21 12a9 9 0 1 1-6.219-8.56" />
      <path d="M21 3v5h-5" />
    </svg>
  ),
  pin: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z" />
      <circle cx="12" cy="10" r="3" />
    </svg>
  ),
  globe: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="10" />
      <path d="M2 12h20" />
      <path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z" />
    </svg>
  ),
  network: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="3" r="2" />
      <circle cx="5" cy="12" r="2" />
      <circle cx="19" cy="12" r="2" />
      <circle cx="12" cy="21" r="2" />
      <path d="M10.5 4.5 6.5 10.5" />
      <path d="M13.5 4.5 17.5 10.5" />
      <path d="M6.5 13.5 10.5 19.5" />
      <path d="M17.5 13.5 13.5 19.5" />
    </svg>
  ),
  workflow: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="10" width="5" height="5" rx="1" />
      <rect x="16" y="10" width="5" height="5" rx="1" />
      <path d="M8 12.5h8" />
    </svg>
  ),
  team: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
      <circle cx="9" cy="7" r="4" />
      <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
      <path d="M16 3.13a4 4 0 0 1 0 7.75" />
    </svg>
  ),
  sql: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="3" width="18" height="18" rx="2" />
      <path d="M8 12h8" />
      <path d="M12 8v8" />
    </svg>
  ),
  database_table: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="3" width="18" height="18" rx="2" />
      <path d="M3 9h18" />
      <path d="M9 3v18" />
    </svg>
  ),
  connection: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="5" cy="12" r="2" />
      <circle cx="19" cy="12" r="2" />
      <path d="M7 12h10" />
    </svg>
  ),
}

/* ─── Icon sets per page ─── */
const PAGE_ICONS = {
  home: [
    'database', 'database_table', 'cloud', 'brain', 'graph', 'server',
    'code', 'json', 'sql', 'api', 'chart', 'dashboard',
    'search', 'shield', 'flowchart', 'connection',
  ],
  business: [
    'briefcase', 'chart', 'growth', 'cloud', 'database', 'server',
    'shield', 'workflow', 'network', 'team', 'settings', 'document',
    'automation', 'brain', 'api', 'graph',
  ],
  local: [
    'pin', 'globe', 'network', 'cloud', 'database',
    'connection', 'search', 'server', 'api', 'shield',
    'chart', 'workflow', 'code',
  ],
}

const LAYERS = [
  { opacityMin: 0.12, opacityMax: 0.25, speedMin: 18, speedMax: 26, z: 0 },
  { opacityMin: 0.25, opacityMax: 0.4, speedMin: 14, speedMax: 20, z: 1 },
  { opacityMin: 0.4, opacityMax: 0.6, speedMin: 16, speedMax: 24, z: 2 },
]

const SIZE_OPTIONS = [72, 56, 40, 24]

/* ─── Seeded deterministic values for SSR/CSR consistency ─── */
function seededValue(seed, min, max) {
  return min + ((seed * 13.7 + 7.3) % (max - min))
}

export default function FloatingBackground({ variant = 'home' }) {
  const [count, setCount] = useState(22)

  useEffect(() => {
    const handleResize = () => {
      const w = window.innerWidth
      if (w < 640) setCount(9)
      else if (w < 1024) setCount(14)
      else setCount(22)
    }
    handleResize()
    window.addEventListener('resize', handleResize)
    return () => window.removeEventListener('resize', handleResize)
  }, [])

  const particles = useMemo(() => {
    const icons = PAGE_ICONS[variant] || PAGE_ICONS.home
    const items = []
    const total = 25

    for (let i = 0; i < total; i++) {
      const iconKey = icons[i % icons.length]
      const icon = ICONS[iconKey]
      if (!icon) continue

      const layerIdx = i % 3
      const layer = LAYERS[layerIdx]
      const size = SIZE_OPTIONS[i % SIZE_OPTIONS.length]
      const x = 2 + ((i * 13.7 + 7.3) % 82)
      const y = 2 + ((i * 19.3 + 3.7) % 84)
      const rot = ((i * 23 + 11) % 17) - 8
      const scale = 0.96 + ((i * 7) % 9) * 0.01
      const dur = layer.speedMin + ((i * 3.7) % (layer.speedMax - layer.speedMin + 1))
      const delay = (i * 2.3) % 12
      const opacity = layer.opacityMin + ((i * 11) % 100) / 100 * (layer.opacityMax - layer.opacityMin)

      items.push({ icon, size, x, y, rot, scale, dur, delay, opacity, layer: layerIdx, z: layer.z })
    }
    return items
  }, [variant])

  return (
<div className="fixed inset-0 w-full h-full pointer-events-none overflow-hidden" style={{ zIndex: 0, background: 'transparent' }}>
      {/* Floating icons */}
      {particles.slice(0, count).map((p, i) => (
        <div
          key={i}
          className="absolute pointer-events-none"
          style={{
            left: `${p.x}%`,
            top: `${p.y}%`,
            width: p.size,
            height: p.size,
            animation: `floatLayer${p.layer} ${p.dur}s ease-in-out ${p.delay}s infinite`,
            zIndex: p.z,
          }}
        >
          <div
            className="text-white"
            style={{
              opacity: p.opacity,
              transform: `rotate(${p.rot}deg) scale(${p.scale})`,
              width: p.size,
              height: p.size,
            }}
          >
            <div className="w-full h-full drop-shadow-[0_0_6px_rgba(255,255,255,0.12)]">
              {p.icon}
            </div>
          </div>
        </div>
      ))}
      {/* Tiny glowing particles */}
      {Array.from({ length: Math.min(count * 3, 40) }).map((_, i) => (
        <div
          key={`particle-${i}`}
          className="absolute pointer-events-none rounded-full bg-white"
          style={{
            left: `${2 + ((i * 7.3 + 13) % 88)}%`,
            top: `${3 + ((i * 11.7 + 5) % 85)}%`,
            width: `${1 + (i % 3)}px`,
            height: `${1 + (i % 3)}px`,
            opacity: 0.08 + ((i * 13) % 100) / 500,
            animation: `particleFloat ${12 + (i % 13)}s ease-in-out ${i * 1.7}s infinite`,
            zIndex: 0,
          }}
        />
      ))}
    </div>
  )
}

