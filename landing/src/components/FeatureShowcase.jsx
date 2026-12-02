import { useState } from 'react'
import {
  Activity,
  AlertTriangle,
  Award,
  Bike,
  Check,
  Copy,
  Layers,
  MapPin,
  Navigation,
  Radio,
  Share2,
  Users,
  Volume2,
  VolumeX,
} from 'lucide-react'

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
              Share the run. See the whole <b>pack live.</b>
            </h2>
            <p className="sub">
              Organize Sunday dawn runs or multi-day rallies without losing riders at highway forks or bouncing out to separate map apps.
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

      {/* Why / Comparison & Tight 4-Column Telemetry Strip */}
      <section className="ryda-section" id="why">
        <div className="w rv">
          <span className="lab">The problem</span>
          <h2>
            Fitness apps lose you in the <b>ghats</b>
          </h2>
          <div className="vs">
            <div>
              ✕ Cuts out with no signal.
              <br />
              ✕ Car &amp; bicycle routing only.
              <br />✕ No live pack locations or pitstops.
            </div>
            <div>
              ✓ Records offline, syncs later.
              <br />
              ✓ Google Maps TWO_WHEELER nav only.
              <br />✓ Live pack pins, pitstops &amp; SOS.
            </div>
          </div>

          <div className="stats">
            <div className="stat-cell">
              <b data-n="2">0</b>
              <span className="lab">PNG &amp; SVG exports</span>
            </div>
            <div className="stat-cell">
              <b data-n="43" data-s="+">
                0
              </b>
              <span className="lab">motorcycle badges</span>
            </div>
            <div className="stat-cell">
              <b data-n="5">0</b>
              <span className="lab">sticker templates</span>
            </div>
            <div className="stat-cell">
              <b data-n="0">0</b>
              <span className="lab">signal bars needed</span>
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

            <div className="card rv" id="studio">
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
