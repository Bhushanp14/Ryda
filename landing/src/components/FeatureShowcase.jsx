import { useState } from 'react'
import {
  Activity,
  AlertTriangle,
  Award,
  Bike,
  Check,
  Copy,
  Download,
  Layers,
  MapPin,
  Navigation,
  Radio,
  Share2,
  Users,
  Volume2,
  VolumeX,
  X,
} from 'lucide-react'

const STUDIO_SWATCHES = [
  { id: 'orange', hex: '#FF6B35', sec: '#00E5FF', label: 'RYDA Orange' },
  { id: 'cyan', hex: '#00E5FF', sec: '#FF6B35', label: 'RYDA Cyan' },
  { id: 'green', hex: '#10B981', sec: '#00E5FF', label: 'Forest Green' },
  { id: 'lime', hex: '#CCFF00', sec: '#00E5FF', label: 'High-Vis Lime' },
  { id: 'white', hex: '#FFFFFF', sec: '#FF6B35', label: 'Plain White' },
]

const STUDIO_TEMPLATES = ['Hero', 'Banner', 'Split']

const STUDIO_HIGHLIGHTS = [
  { label: 'Ride maps', desc: 'Crisp GPS route traces & elevation', icon: MapPin, color: '#00E5FF' },
  { label: 'Custom templates', desc: '5 layouts & 6 rider colour themes', icon: Layers, color: '#FF6B35' },
  { label: 'Ride statistics', desc: 'Distance, speed, duration & bike', icon: Activity, color: '#CCFF00' },
  { label: 'Social-ready exports', desc: 'Transparent PNG & pure vector SVG', icon: Download, color: '#10B981' },
]

const COMPARISON_ROWS = [
  {
    struggle: 'Planning routes across multiple apps',
    ryda: 'Discover and navigate motorcycle routes',
  },
  {
    struggle: 'Losing friends in group rides',
    ryda: 'Live group locations and pitstops',
  },
  {
    struggle: 'No signal in remote areas',
    ryda: 'Offline ride recording and later sync',
  },
  {
    struggle: 'No dedicated place for riders',
    ryda: 'Motorcycle-focused community',
  },
  {
    struggle: 'Ride memories scattered everywhere',
    ryda: 'Posts, photos and ride sharing',
  },
  {
    struggle: 'No easy way to find riding groups',
    ryda: 'Discover and join clubs',
  },
]

const MARQUEE_ITEMS = [
  'Weekend Rider',
  'Touring Soul',
  'Adventure Seeker',
  'Group Rider',
  'Ghat Slayer',
  'Night Rider',
]

const AUDIO_MODES = [
  { id: 'SOUND_ON', label: 'Sound On', icon: Volume2 },
  { id: 'ALERTS_ONLY', label: 'Alerts Only', icon: Volume2 },
  { id: 'MUTED', label: 'Muted', icon: VolumeX },
]

export default function FeatureShowcase() {
  const repeatedItems = [...MARQUEE_ITEMS, ...MARQUEE_ITEMS, ...MARQUEE_ITEMS, ...MARQUEE_ITEMS]
  const [audioMode, setAudioMode] = useState('ALERTS_ONLY')
  const [inviteCopied, setInviteCopied] = useState(false)
  const [sosActive, setSosActive] = useState(false)
  const [studioSwatch, setStudioSwatch] = useState(STUDIO_SWATCHES[0])
  const [studioTemplate, setStudioTemplate] = useState('Hero')
  const [studioTransparent, setStudioTransparent] = useState(true)
  const [studioFormat, setStudioFormat] = useState('PNG')

  const handleCopyInvite = () => {
    navigator.clipboard?.writeText('https://ryda.app/club/sahyadri-dawn-run')
    setInviteCopied(true)
    setTimeout(() => setInviteCopied(false), 2000)
  }

  return (
    <>
      {/* Continuous Marquee */}
      <div className="mq">
        <div className="mq-track" id="mq1">
          {repeatedItems.map((label, idx) => (
            <span key={idx} style={{ color: 'inherit', margin: 0 }}>
              {label}
              <span>✦</span>
            </span>
          ))}
        </div>
      </div>

      {/* Club Ride Sharing + Google Maps Live Locations Section */}
      <section className="ryda-section border-b border-[#2a2e39] bg-[#0D0F14]" id="club-live-map">
        <div className="w grid items-center gap-12 lg:grid-cols-12">
          {/* Left: Interactive Google Maps Club Ride Simulator */}
          <div className="rv lg:col-span-6">
            <div className="overflow-hidden rounded-[28px] border border-[#2a2e39] bg-[#14171E] p-4 shadow-2xl">
              {/* Top Turn-by-Turn Google Navigation Banner */}
              <div className="flex items-center justify-between gap-3 rounded-2xl bg-[#10B981] px-4 py-3 text-[#031]">
                <div className="flex items-center gap-3">
                  <Navigation className="h-5 w-5 shrink-0" />
                  <div>
                    <p className="font-mono text-xs font-extrabold uppercase tracking-wide">
                      400 m • Turn right toward Khopoli Pitstop
                    </p>
                    <p className="text-[11px] font-semibold opacity-90">
                      Google Maps Navigation • TWO_WHEELER route active
                    </p>
                  </div>
                </div>
                <span className="rounded-md bg-[#031]/15 px-2 py-1 font-mono text-[10px] font-bold">
                  LIVE
                </span>
              </div>

              {/* Dark Google Map Styled Canvas with Two-Wheeler Route + Live Rider Pins */}
              <div className="relative mt-3 h-[280px] overflow-hidden rounded-2xl border border-[#2a2e39] bg-[#121620]">
                {/* Stylized dark road grid mimicking Google Maps dark style */}
                <svg
                  viewBox="0 0 500 280"
                  className="h-full w-full"
                  fill="none"
                  aria-label="Live Google Maps club ride view showing two-wheeler route and live rider locations"
                >
                  {/* Secondary dark roads */}
                  <path d="M0 70 L500 45" stroke="#232938" strokeWidth="4" />
                  <path d="M0 190 L500 225" stroke="#232938" strokeWidth="5" />
                  <path d="M120 0 L95 280" stroke="#232938" strokeWidth="4" />
                  <path d="M340 0 L390 280" stroke="#232938" strokeWidth="4" />

                  {/* Google Routes TWO_WHEELER Active Polyline */}
                  <path
                    d="M55 230 C 115 215, 130 155, 195 160 C 260 165, 285 95, 345 100 C 395 104, 415 58, 448 48"
                    stroke="#FF6B35"
                    strokeWidth="7"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  />
                  <path
                    d="M55 230 C 115 215, 130 155, 195 160 C 260 165, 285 95, 345 100 C 395 104, 415 58, 448 48"
                    stroke="#FFD2BF"
                    strokeWidth="2"
                    strokeDasharray="6 8"
                    strokeLinecap="round"
                  />

                  {/* Origin Marker */}
                  <circle cx="55" cy="230" r="8" fill="#00E5FF" stroke="#0D0F14" strokeWidth="3" />
                  {/* Pitstop Marker */}
                  <circle cx="268" cy="128" r="8" fill="#C6FF00" stroke="#0D0F14" strokeWidth="3" />
                  {/* Finish Marker */}
                  <circle cx="448" cy="48" r="8" fill="#FF6B35" stroke="#0D0F14" strokeWidth="3" />

                  {/* Live Rider Pins on Map */}
                  <g>
                    <circle cx="348" cy="100" r="14" fill="#FF6B35" fillOpacity="0.22" />
                    <circle cx="348" cy="100" r="6" fill="#FF6B35" stroke="#fff" strokeWidth="2" />
                  </g>
                  <g>
                    <circle cx="215" cy="158" r="13" fill="#00E5FF" fillOpacity="0.22" />
                    <circle cx="215" cy="158" r="5.5" fill="#00E5FF" stroke="#fff" strokeWidth="2" />
                  </g>
                  <g>
                    <circle cx="142" cy="176" r="12" fill="#10B981" fillOpacity="0.22" />
                    <circle cx="142" cy="176" r="5" fill="#10B981" stroke="#fff" strokeWidth="2" />
                  </g>
                </svg>

                {/* Map Floating Labels */}
                <div className="pointer-events-none absolute left-4 top-3 flex flex-wrap gap-2">
                  <span className="rounded-lg border border-[#2a2e39] bg-[#0D0F14]/90 px-2.5 py-1 font-mono text-[10px] font-bold text-[#00E5FF]">
                    14 Riders Live
                  </span>
                  <span className="rounded-lg border border-[#2a2e39] bg-[#0D0F14]/90 px-2.5 py-1 font-mono text-[10px] font-bold text-[#C6FF00]">
                    Pitstop: Khopoli
                  </span>
                </div>

                {/* Live Rider Callout Chips */}
                <div className="pointer-events-none absolute right-4 top-14 rounded-lg border border-[#FF6B35]/60 bg-[#0D0F14]/90 px-2.5 py-1 text-[10px] font-bold text-[#f2f4f8]">
                  Aarav_RX <span className="text-[#FF6B35]">• Leader</span>
                </div>
                <div className="pointer-events-none absolute bottom-12 left-28 rounded-lg border border-[#00E5FF]/50 bg-[#0D0F14]/90 px-2.5 py-1 text-[10px] font-bold text-[#f2f4f8]">
                  GhatQueen <span className="text-[#00E5FF]">• 64 km/h</span>
                </div>
                <div className="pointer-events-none absolute bottom-3 left-3 rounded-lg border border-[#2a2e39] bg-[#0D0F14]/90 px-2.5 py-1 font-mono text-[9px] text-[#9aa1b0]">
                  Google Maps SDK • 84.5 km two-wheeler route
                </div>

                {sosActive && (
                  <div className="absolute inset-x-4 bottom-3 flex items-center justify-between rounded-xl border border-[#EF4444] bg-[#EF4444]/20 px-3 py-2 backdrop-blur-md">
                    <span className="flex items-center gap-2 text-xs font-bold text-[#FECACA]">
                      <AlertTriangle className="h-4 w-4 text-[#EF4444]" />
                      SOS Pin Broadcasted • 18.7824° N, 73.3412° E
                    </span>
                    <button
                      type="button"
                      onClick={() => setSosActive(false)}
                      className="text-[11px] font-bold text-white underline"
                    >
                      Clear
                    </button>
                  </div>
                )}
              </div>

              {/* Glove-Friendly Active Controls Bar */}
              <div className="mt-3 flex flex-wrap items-center justify-between gap-2">
                <div className="flex flex-wrap gap-1.5">
                  {AUDIO_MODES.map((m) => {
                    const Icon = m.icon
                    const active = audioMode === m.id
                    return (
                      <button
                        key={m.id}
                        type="button"
                        onClick={() => setAudioMode(m.id)}
                        className={`inline-flex items-center gap-1.5 rounded-xl border px-2.5 py-1.5 text-[11px] font-bold transition-colors ${
                          active
                            ? 'border-[#00E5FF] bg-[#00E5FF]/15 text-[#00E5FF]'
                            : 'border-[#2a2e39] bg-[#1A1D25] text-[#9aa1b0]'
                        }`}
                      >
                        <Icon className="h-3.5 w-3.5" />
                        <span>{m.label}</span>
                      </button>
                    )
                  })}
                </div>

                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => setSosActive((s) => !s)}
                    className="rounded-xl border border-[#EF4444]/50 bg-[#EF4444]/15 px-3 py-1.5 text-[11px] font-bold text-[#EF4444]"
                  >
                    SOS Alert
                  </button>
                  <button
                    type="button"
                    onClick={handleCopyInvite}
                    className="inline-flex items-center gap-1.5 rounded-xl bg-[#FF6B35] px-3 py-1.5 text-[11px] font-bold text-[#111]"
                  >
                    {inviteCopied ? (
                      <>
                        <Check className="h-3.5 w-3.5" />
                        <span>Link Copied</span>
                      </>
                    ) : (
                      <>
                        <Share2 className="h-3.5 w-3.5" />
                        <span>Share Ride</span>
                      </>
                    )}
                  </button>
                </div>
              </div>
            </div>
          </div>

          {/* Right: Club Ride Sharing + Google Maps Storytelling */}
          <div className="rv lg:col-span-6">
            <span className="lab">Club Ride Sharing &amp; Google Maps</span>
            <h2>
              Share the ride. See the whole <b>pack live.</b>
            </h2>
            <p className="sub">
              Organize Sunday dawn rides or multi-day rides without losing riders at highway forks or bouncing out to separate map apps.
            </p>

            <div className="mt-7 space-y-5 border-t border-[#2a2e39] pt-6">
              <div className="flex items-start gap-3.5">
                <div className="mt-0.5 flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#FF6B35]/15 text-[#FF6B35]">
                  <Share2 className="h-4 w-4" />
                </div>
                <div>
                  <h3 className="text-xl text-[#f2f4f8]">One-tap Club Ride session sharing</h3>
                  <p className="mt-1 text-sm text-[#9aa1b0]">
                    Schedule origin, destination, and pitstops, share the ride with your club, and automatically record every verified participant’s synced ride with parent session history.
                  </p>
                </div>
              </div>

              <div className="flex items-start gap-3.5">
                <div className="mt-0.5 flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#00E5FF]/15 text-[#00E5FF]">
                  <MapPin className="h-4 w-4" />
                </div>
                <div>
                  <h3 className="text-xl text-[#f2f4f8]">Google Maps TWO_WHEELER connectivity</h3>
                  <p className="mt-1 text-sm text-[#9aa1b0]">
                    Powered by Google Routes <code className="font-mono text-xs text-[#00E5FF]">TWO_WHEELER</code> motorcycle calculation and embedded Google Maps Navigation SDK turn-by-turn guidance with live pitstop rerouting.
                  </p>
                </div>
              </div>

              <div className="flex items-start gap-3.5">
                <div className="mt-0.5 flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#10B981]/15 text-[#10B981]">
                  <Copy className="h-4 w-4" />
                </div>
                <div>
                  <h3 className="text-xl text-[#f2f4f8]">Live pack pins, SOS &amp; safe finish</h3>
                  <p className="mt-1 text-sm text-[#9aa1b0]">
                    Track live rider positions and SOS coordinates on one map, switch glove-friendly voice modes (Sound On, Alerts Only, Muted), and preserve disconnected riders’ local GPS files safely.
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Problem / Comparison Section */}
      <section className="ryda-section" id="why">
        <div className="w rv">
          <span className="lab">The problem</span>
          <h2>
            Riding is freedom. Managing everything around it{' '}
            <b>shouldn&apos;t be a headache.</b>
          </h2>

          <div className="mt-8 overflow-hidden rounded-[20px] border border-[#2a2e39] bg-[#14171E] shadow-[0_0_50px_rgba(255,107,53,0.08)]">
            {/* Desktop Column Headers */}
            <div className="hidden grid-cols-2 border-b border-[#2a2e39] bg-[#0D0F14]/70 md:grid">
              <div className="border-r border-[#2a2e39] px-6 py-4 font-mono text-xs font-bold uppercase tracking-[0.14em] text-[#9aa1b0]">
                The struggle
              </div>
              <div className="bg-[#FF6B35]/[0.08] px-6 py-4 font-mono text-xs font-bold uppercase tracking-[0.14em] text-[#FF6B35]">
                The RYDA experience
              </div>
            </div>

            {/* Paired Comparison Rows */}
            <div className="divide-y divide-[#2a2e39]">
              {COMPARISON_ROWS.map((row) => (
                <div key={row.struggle} className="grid grid-cols-1 md:grid-cols-2">
                  <div className="flex items-center gap-3.5 border-b border-[#2a2e39]/60 px-5 py-4 text-base text-[#9aa1b0] md:border-b-0 md:border-r md:border-[#2a2e39] md:px-6 md:py-5 md:text-lg">
                    <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-[#EF4444]/10 text-[#EF4444]">
                      <X className="h-3.5 w-3.5" strokeWidth={2.5} />
                    </span>
                    <div>
                      <span className="mb-0.5 block font-mono text-[10px] font-bold uppercase tracking-wider text-[#9aa1b0]/70 md:hidden">
                        The struggle
                      </span>
                      <span>{row.struggle}</span>
                    </div>
                  </div>

                  <div className="flex items-center gap-3.5 bg-[#FF6B35]/[0.04] px-5 py-4 text-base font-medium text-[#f2f4f8] md:px-6 md:py-5 md:text-lg">
                    <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-[#10B981]/15 text-[#10B981]">
                      <Check className="h-3.5 w-3.5" strokeWidth={2.75} />
                    </span>
                    <div>
                      <span className="mb-0.5 block font-mono text-[10px] font-bold uppercase tracking-wider text-[#FF6B35] md:hidden">
                        The RYDA experience
                      </span>
                      <span>{row.ryda}</span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* RYDA Ride Share Studio Showcase Section */}
      <section className="ryda-section border-t border-[#2a2e39] bg-[#0D0F14]" id="studio">
        <div className="w grid items-center gap-12 lg:grid-cols-12">
          {/* Left: Story & 4 Pillars */}
          <div className="rv lg:col-span-6">
            <span className="lab">RYDA Ride Share Studio</span>
            <h2>
              Ride it. Capture it. <b>Share it.</b>
            </h2>
            <p className="mt-4 text-lg font-semibold text-[#f2f4f8]">
              Your adventures deserve more than a screenshot.
            </p>
            <p className="mt-2.5 text-[15px] leading-relaxed text-[#9aa1b0]">
              Turn your rides into stunning visual stories with custom route maps, ride statistics and personalised designs. Create something worth sharing, and let the world see where the road takes you.
            </p>

            <div className="mt-7 grid grid-cols-1 gap-3.5 sm:grid-cols-2">
              {STUDIO_HIGHLIGHTS.map((item) => {
                const Icon = item.icon
                return (
                  <div
                    key={item.label}
                    className="flex items-start gap-3 rounded-2xl border border-[#2a2e39] bg-[#14171E] p-3.5"
                  >
                    <div
                      className="mt-0.5 flex h-9 w-9 shrink-0 items-center justify-center rounded-xl"
                      style={{ backgroundColor: `${item.color}1F`, color: item.color }}
                    >
                      <Icon className="h-4 w-4" />
                    </div>
                    <div>
                      <p className="text-sm font-bold text-[#f2f4f8]">{item.label}</p>
                      <p className="mt-0.5 text-xs text-[#9aa1b0]">{item.desc}</p>
                    </div>
                  </div>
                )
              })}
            </div>
          </div>

          {/* Right: Interactive Ride Share Studio Sticker Preview */}
          <div className="rv lg:col-span-6">
            <div className="overflow-hidden rounded-[28px] border border-[#2a2e39] bg-[#14171E] p-4 shadow-2xl">
              {/* Top Studio Header Bar */}
              <div className="flex flex-wrap items-center justify-between gap-2 pb-3">
                <div className="flex items-center gap-2">
                  <span className="rounded-md bg-[#FF6B35]/15 px-2 py-1 font-mono text-[10px] font-bold text-[#FF6B35]">
                    {studioTemplate.toUpperCase()} TEMPLATE
                  </span>
                  <span className="font-mono text-[11px] font-semibold text-[#9aa1b0]">
                    KTM 390 Adventure
                  </span>
                </div>
                <div className="flex items-center gap-1 rounded-xl border border-[#2a2e39] bg-[#0D0F14] p-1">
                  <button
                    type="button"
                    onClick={() => setStudioTransparent(true)}
                    className={`rounded-lg px-2.5 py-1 font-mono text-[10px] font-bold transition-colors ${
                      studioTransparent ? 'bg-[#FF6B35] text-[#0B0E14]' : 'text-[#9aa1b0]'
                    }`}
                  >
                    Transparent
                  </button>
                  <button
                    type="button"
                    onClick={() => setStudioTransparent(false)}
                    className={`rounded-lg px-2.5 py-1 font-mono text-[10px] font-bold transition-colors ${
                      !studioTransparent ? 'bg-[#FF6B35] text-[#0B0E14]' : 'text-[#9aa1b0]'
                    }`}
                  >
                    Dark Map
                  </button>
                </div>
              </div>

              {/* Sticker / Graphic Canvas */}
              <div
                className={`relative flex min-h-[256px] flex-col justify-between overflow-hidden rounded-2xl border border-[#2a2e39] p-5 ${
                  studioTransparent ? 'bg-checkered-alpha' : 'bg-[#0E121B]'
                }`}
              >
                <div className="flex items-center justify-between">
                  <div>
                    <p
                      className="font-mono text-xs font-extrabold uppercase tracking-wider"
                      style={{ color: studioSwatch.sec }}
                    >
                      Panvel → Lonavala • Ghat Run
                    </p>
                    <p className="font-mono text-[10px] text-[#9aa1b0]">Sunday Dawn Ride</p>
                  </div>
                  <span className="rounded-md border border-white/15 bg-[#0B0E14]/80 px-2 py-0.5 font-mono text-[10px] font-extrabold text-[#f2f4f8]">
                    RYDA
                  </span>
                </div>

                {/* Custom GPS Route Artwork */}
                <svg
                  viewBox="0 0 420 110"
                  className="my-1 h-[104px] w-full"
                  fill="none"
                  aria-label="Custom GPS route trace preview"
                >
                  <path
                    d="M24 88 C 68 82, 86 38, 140 44 C 194 50, 214 16, 266 28 C 314 39, 344 74, 396 22"
                    stroke={studioSwatch.hex}
                    strokeOpacity="0.22"
                    strokeWidth="12"
                    strokeLinecap="round"
                  />
                  <path
                    d="M24 88 C 68 82, 86 38, 140 44 C 194 50, 214 16, 266 28 C 314 39, 344 74, 396 22"
                    stroke={studioSwatch.hex}
                    strokeWidth="4.5"
                    strokeLinecap="round"
                  />
                  <circle cx="24" cy="88" r="5" fill={studioSwatch.sec} />
                  <circle cx="396" cy="22" r="5.5" fill={studioSwatch.hex} stroke="#0B0E14" strokeWidth="2" />
                </svg>

                {/* Live Sticker Telemetry Overlay */}
                <div
                  className={`grid gap-2.5 rounded-xl border border-white/10 bg-[#0B0E14]/75 px-3.5 py-2.5 backdrop-blur-sm ${
                    studioTemplate === 'Split' ? 'grid-cols-2' : 'grid-cols-2 sm:grid-cols-4'
                  }`}
                >
                  <div>
                    <p className="font-mono text-[9px] uppercase text-[#9aa1b0]">Distance</p>
                    <p className="font-mono text-sm font-extrabold" style={{ color: studioSwatch.hex }}>
                      142.8 km
                    </p>
                  </div>
                  <div>
                    <p className="font-mono text-[9px] uppercase text-[#9aa1b0]">Moving Time</p>
                    <p className="font-mono text-sm font-extrabold text-[#f2f4f8]">2h 18m</p>
                  </div>
                  {studioTemplate !== 'Split' && (
                    <>
                      <div>
                        <p className="font-mono text-[9px] uppercase text-[#9aa1b0]">Avg Speed</p>
                        <p className="font-mono text-sm font-extrabold text-[#f2f4f8]">62.1 km/h</p>
                      </div>
                      <div>
                        <p className="font-mono text-[9px] uppercase text-[#9aa1b0]">Elevation</p>
                        <p className="font-mono text-sm font-extrabold" style={{ color: studioSwatch.sec }}>
                          840 m
                        </p>
                      </div>
                    </>
                  )}
                </div>
              </div>

              {/* Studio Template, Swatch & Export Controls */}
              <div className="mt-3 flex flex-wrap items-center justify-between gap-2.5">
                <div className="flex flex-wrap items-center gap-1.5">
                  {STUDIO_TEMPLATES.map((tpl) => (
                    <button
                      key={tpl}
                      type="button"
                      onClick={() => setStudioTemplate(tpl)}
                      className={`rounded-xl border px-2.5 py-1.5 text-[11px] font-bold transition-colors ${
                        studioTemplate === tpl
                          ? 'border-[#FF6B35] bg-[#FF6B35]/15 text-[#FF6B35]'
                          : 'border-[#2a2e39] bg-[#1A1D25] text-[#9aa1b0]'
                      }`}
                    >
                      {tpl}
                    </button>
                  ))}
                  <div className="ml-1 flex items-center gap-1.5">
                    {STUDIO_SWATCHES.map((sw) => (
                      <button
                        key={sw.id}
                        type="button"
                        aria-label={`Select ${sw.label} theme`}
                        onClick={() => setStudioSwatch(sw)}
                        className="h-5 w-5 rounded-full border-2 transition-transform"
                        style={{
                          backgroundColor: sw.hex,
                          borderColor: studioSwatch.id === sw.id ? '#FFFFFF' : 'transparent',
                          transform: studioSwatch.id === sw.id ? 'scale(1.15)' : 'scale(1)',
                        }}
                      />
                    ))}
                  </div>
                </div>

                <div className="flex items-center gap-1.5">
                  {['PNG', 'SVG'].map((fmt) => (
                    <button
                      key={fmt}
                      type="button"
                      onClick={() => setStudioFormat(fmt)}
                      className={`inline-flex items-center gap-1 rounded-xl border px-2.5 py-1.5 font-mono text-[10px] font-bold ${
                        studioFormat === fmt
                          ? 'border-[#00E5FF] bg-[#00E5FF]/15 text-[#00E5FF]'
                          : 'border-[#2a2e39] bg-[#1A1D25] text-[#9aa1b0]'
                      }`}
                    >
                      <Download className="h-3 w-3" />
                      <span>{fmt}</span>
                    </button>
                  ))}
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* 6-Card Features Grid */}
      <section
        className="ryda-section"
        id="features"
        style={{ background: 'var(--card)', paddingTop: 64, paddingBottom: 80 }}
      >
        <div className="w">
          <span className="lab rv">Features</span>
          <h2 className="rv">
            Everything for the <b>open road</b>
          </h2>
          <div className="grid-cards">
            <div className="card rv">
              <div className="ic">
                <Radio className="h-7 w-7" />
              </div>
              <h3>Offline-first recording</h3>
              <p>
                Foreground tracking keeps going with the screen locked or while using Maps or Mappls. Batched uploads sync automatically when signal returns.
              </p>
            </div>

            <div className="card rv">
              <div className="ic">
                <Activity className="h-7 w-7" />
              </div>
              <h3>Ride telemetry</h3>
              <p>
                GPS route map, moving vs elapsed time, avg and top speed, speed-over-time charts, 1 km splits and elevation gain.
              </p>
            </div>

            <div className="card rv" id="clubs">
              <div className="ic">
                <Users className="h-7 w-7" />
              </div>
              <h3>Club rides &amp; live map</h3>
              <p>
                Share club ride sessions with pitstops, navigate via Google Maps TWO_WHEELER routes, see live pack pins, and send SOS alerts.
              </p>
            </div>

            <div className="card rv">
              <div className="ic">
                <Layers className="h-7 w-7" />
              </div>
              <h3>Ride Share Studio</h3>
              <p>
                5 layout templates and 6 colour themes. Tap Save to Phone for alpha-transparent PNG stickers or pure vector SVG files.
              </p>
            </div>

            <div className="card rv">
              <div className="ic">
                <Bike className="h-7 w-7" />
              </div>
              <h3>Digital Garage</h3>
              <p>
                Manage multiple motorcycles with make, model, engine cc, nicknames, photos, default selection and per-bike odometer stats.
              </p>
            </div>

            <div className="card rv">
              <div className="ic">
                <Award className="h-7 w-7" />
              </div>
              <h3>Badges and community</h3>
              <p>
                43+ motorcycle badges, personal records, rider tags like Touring Soul and Adventure Seeker, plus club leaderboards.
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* Privacy Section */}
      <section className="ryda-section">
        <div className="w rv" style={{ textAlign: 'center' }}>
          <span className="lab">Privacy</span>
          <h2>
            Your road. <b>Your data.</b>
          </h2>
          <p className="sub" style={{ margin: 'auto' }}>
            Rides are private by default. Trim the start and end of any route before sharing, so your home stays yours.
          </p>
          <div className="cta" style={{ justifyContent: 'center' }}>
            <a className="btn" href="#beta">
              Join the Beta
            </a>
          </div>
        </div>
      </section>
    </>
  )
}
