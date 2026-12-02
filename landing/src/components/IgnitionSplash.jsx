import { useEffect, useRef, useState } from 'react'

/**
 * Exact web reproduction of Android RiderLoadingScreen.kt:
 * - 2.0s sequence:
 *   1) 0..800ms:   0 -> 12,000 RPM sweep, ODO 00000 -> 88888, "INITIALIZING TELEMETRY ENGINE..."
 *   2) 800..1300ms: Shift light redline flash, ODO 88888 -> 00000, "SYSTEM SELF-TEST OK..."
 *   3) 1300..2000ms: Sweep down 12,000 -> 1,200 RPM idle, "READY TO RIDE"
 */
function fastOutSlowIn(t) {
  return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2
}

function polarToCartesian(cx, cy, r, angleDeg) {
  const rad = (angleDeg * Math.PI) / 180
  return {
    x: cx + r * Math.cos(rad),
    y: cy + r * Math.sin(rad),
  }
}

function describeArc(cx, cy, r, startAngle, endAngle) {
  const start = polarToCartesian(cx, cy, r, startAngle)
  const end = polarToCartesian(cx, cy, r, endAngle)
  const sweep = endAngle - startAngle
  const largeArcFlag = sweep <= 180 ? '0' : '1'
  return `M ${start.x.toFixed(2)} ${start.y.toFixed(2)} A ${r} ${r} 0 ${largeArcFlag} 1 ${end.x.toFixed(2)} ${end.y.toFixed(2)}`
}

export default function IgnitionSplash({ open, onComplete }) {
  const [rpm, setRpm] = useState(0)
  const [odo, setOdo] = useState(0)
  const [shiftLightFlash, setShiftLightFlash] = useState(false)
  const [statusText, setStatusText] = useState('INITIALIZING TELEMETRY ENGINE...')
  const [exiting, setExiting] = useState(false)
  const rafRef = useRef(null)

  useEffect(() => {
    if (!open) return

    const prefersReducedMotion =
      typeof window !== 'undefined' &&
      window.matchMedia?.('(prefers-reduced-motion: reduce)').matches

    const handleKeyDown = (e) => {
      if (e.key === 'Escape') {
        onComplete?.()
      }
    }
    window.addEventListener('keydown', handleKeyDown)

    if (prefersReducedMotion) {
      setRpm(1200)
      setOdo(0)
      setShiftLightFlash(false)
      setStatusText('READY TO RIDE')
      const quickTimer = setTimeout(() => {
        onComplete?.()
      }, 650)
      return () => {
        clearTimeout(quickTimer)
        window.removeEventListener('keydown', handleKeyDown)
      }
    }

    setExiting(false)
    setRpm(0)
    setOdo(0)
    setShiftLightFlash(false)
    setStatusText('INITIALIZING TELEMETRY ENGINE...')

    const startTime = performance.now()

    const tick = (now) => {
      const elapsed = now - startTime

      if (elapsed <= 800) {
        const p = fastOutSlowIn(Math.min(1, elapsed / 800))
        setRpm(Math.round(12000 * p))
        const odoP = fastOutSlowIn(Math.min(1, elapsed / 600))
        setOdo(Math.round(88888 * odoP))
        setShiftLightFlash(false)
        setStatusText('INITIALIZING TELEMETRY ENGINE...')
      } else if (elapsed <= 1300) {
        setRpm(12000)
        const flashWindow = elapsed - 800
        setShiftLightFlash(flashWindow < 300)
        const resetP = fastOutSlowIn(Math.min(1, flashWindow / 450))
        setOdo(Math.round(88888 * (1 - resetP)))
        setStatusText('SYSTEM SELF-TEST OK...')
      } else if (elapsed <= 2000) {
        const downP = fastOutSlowIn(Math.min(1, (elapsed - 1300) / 700))
        setRpm(Math.round(12000 - (12000 - 1200) * downP))
        setOdo(0)
        setShiftLightFlash(false)
        setStatusText(elapsed > 1920 ? 'READY TO RIDE' : 'SYSTEM SELF-TEST OK...')
      } else if (elapsed <= 2350) {
        setRpm(1200)
        setOdo(0)
        setShiftLightFlash(false)
        setStatusText('READY TO RIDE')
        setExiting(true)
      } else {
        onComplete?.()
        return
      }

      rafRef.current = requestAnimationFrame(tick)
    }

    rafRef.current = requestAnimationFrame(tick)

    return () => {
      if (rafRef.current) cancelAnimationFrame(rafRef.current)
      window.removeEventListener('keydown', handleKeyDown)
    }
  }, [open, onComplete])

  if (!open) return null

  const cx = 120
  const cy = 120
  const radius = 100
  const rpmFraction = Math.max(0, Math.min(1, rpm / 12000))
  const currentSweepAngle = 135 + 270 * rpmFraction
  const needleEnd = polarToCartesian(cx, cy, radius - 18, currentSweepAngle)
  const formattedOdo = String(odo).padStart(5, '0')

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-label="RYDA Ignition Telemetry Loading"
      className={`fixed inset-0 z-[100] flex flex-col items-center justify-center bg-[#0B0E14] px-6 transition-opacity duration-300 ${
        exiting ? 'pointer-events-none opacity-0' : 'opacity-100'
      }`}
    >
      <button
        type="button"
        onClick={() => onComplete?.()}
        className="absolute right-5 top-5 rounded-full border border-[#2a2e39] bg-[#16181D] px-4 py-2 font-mono text-xs font-semibold uppercase tracking-wider text-[#9aa1b0] transition-colors hover:border-[#FF6B35] hover:text-[#f2f4f8]"
      >
        Skip Ignition
      </button>

      <div className="flex flex-col items-center">
        {/* 5 Shift Light LEDs matching RiderLoadingScreen.kt */}
        <div className="flex items-center gap-2" aria-hidden="true">
          {[0, 1, 2, 3, 4].map((index) => {
            const isRedline = index >= 3
            const active = shiftLightFlash || rpm > 4000 * index
            const activeBg = isRedline ? '#EF4444' : '#FF6B35'
            return (
              <span
                key={index}
                className="h-2.5 w-2.5 rounded-full transition-opacity duration-75"
                style={{
                  backgroundColor: activeBg,
                  opacity: active ? 1 : 0.2,
                }}
              />
            )
          })}
        </div>

        {/* 270-degree Analog-Digital Tachometer Dial Gauge */}
        <div className="relative mt-6 h-[240px] w-[240px]">
          <svg
            viewBox="0 0 240 240"
            className="h-full w-full overflow-visible"
            aria-hidden="true"
          >
            <defs>
              <linearGradient id="rydaArcGrad" x1="0%" y1="100%" x2="100%" y2="0%">
                <stop offset="0%" stopColor="#FF6B35" />
                <stop offset="80%" stopColor="#FF6B35" />
                <stop offset="100%" stopColor="#EF4444" />
              </linearGradient>
            </defs>

            {/* Background Ring Arc (135° to 405°) */}
            <path
              d={describeArc(cx, cy, radius, 135, 405)}
              fill="none"
              stroke="#16181D"
              strokeWidth="16"
              strokeLinecap="round"
            />

            {/* Active RPM Sweep Arc */}
            {rpmFraction > 0.005 && (
              <path
                d={describeArc(cx, cy, radius, 135, currentSweepAngle)}
                fill="none"
                stroke="url(#rydaArcGrad)"
                strokeWidth="16"
                strokeLinecap="round"
              />
            )}

            {/* 13 Tick Marks (0..12, redline at >= 10) */}
            {Array.from({ length: 13 }).map((_, i) => {
              const angleDeg = 135 + (i / 12) * 270
              const isRed = i >= 10
              const innerR = radius - (i % 2 === 0 ? 14 : 8)
              const outerR = radius - 2
              const p1 = polarToCartesian(cx, cy, innerR, angleDeg)
              const p2 = polarToCartesian(cx, cy, outerR, angleDeg)
              return (
                <line
                  key={i}
                  x1={p1.x}
                  y1={p1.y}
                  x2={p2.x}
                  y2={p2.y}
                  stroke={isRed ? '#EF4444' : 'rgba(154, 161, 176, 0.6)'}
                  strokeWidth={i % 2 === 0 ? 3 : 1.5}
                  strokeLinecap="round"
                />
              )
            })}

            {/* Tachometer Needle */}
            <line
              x1={cx}
              y1={cy}
              x2={needleEnd.x}
              y2={needleEnd.y}
              stroke="#EF4444"
              strokeWidth="4"
              strokeLinecap="round"
            />
          </svg>

          {/* Center Hub with Ryda "R" Brand Logo */}
          <div className="absolute inset-0 flex items-center justify-center">
            <div className="flex h-[68px] w-[68px] items-center justify-center rounded-full border-2 border-[#FF6B35] bg-[#0B0E14]">
              <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-[#FF6B35] font-display text-2xl font-extrabold text-[#0B0E14]">
                R
              </div>
            </div>
          </div>
        </div>

        {/* Digital RPM Counter Readout */}
        <p className="mt-5 font-mono text-[32px] font-bold leading-none text-[#FF6B35] tabular-nums">
          {rpm}
        </p>
        <p className="mt-1.5 text-[11px] font-semibold uppercase tracking-[0.14em] text-[#9aa1b0]">
          ENGINE RPM
        </p>

        {/* Odometer Self-Test Boot Display */}
        <div className="mt-4 rounded-lg border border-[#FF6B35]/30 bg-[#16181D] px-3.5 py-1.5 font-mono tabular-nums">
          <span className="text-xs font-bold text-[#9aa1b0]">ODO: </span>
          <span className="text-sm font-bold text-[#00E5FF]">{formattedOdo}</span>
          <span className="text-[10px] font-bold text-[#9aa1b0]"> KM</span>
        </div>

        {/* Ignition Status Microcopy */}
        <p
          aria-live="polite"
          className="mt-6 font-mono text-xs font-bold uppercase tracking-[0.12em] text-[#CCFF00]"
        >
          {statusText}
        </p>
      </div>
    </div>
  )
}
