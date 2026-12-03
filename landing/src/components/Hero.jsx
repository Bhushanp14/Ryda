import { useEffect, useRef, useState } from 'react'
import {
  AlertTriangle,
  ArrowLeft,
  Bell,
  Bike,
  Compass,
  Gauge,
  Home,
  Navigation,
  Pause,
  Play,
  PlusCircle,
  Save,
  Share2,
  ShieldAlert,
  Square,
  Users,
  Volume2,
  VolumeX,
  WifiOff,
  X,
} from 'lucide-react'

const BIKES = [
  'KTM 390 Adventure',
  'RE Himalayan 450',
  'Triumph Speed 400',
]

const SHARE_STYLES = [
  { id: 'TRANSPARENT', label: '1 - Transparent' },
  { id: 'MAP', label: '2 - Map (Plain Roads)' },
]

const SHARE_TEMPLATES = [
  { id: 'HERO', label: 'Hero Distance' },
  { id: 'BANNER', label: 'Horizontal Banner' },
  { id: 'STORY', label: 'Minimalist Story' },
  { id: 'SPLIT', label: 'Split Panel' },
  { id: 'CLASSIC', label: 'Classic Card' },
]

const SHARE_SWATCHES = [
  { hex: '#FF6B35', sec: '#00E5FF', name: 'RYDA Orange' },
  { hex: '#00E5FF', sec: '#FF6B35', name: 'RYDA Cyan' },
  { hex: '#10B981', sec: '#00E5FF', name: 'Forest Green' },
  { hex: '#CCFF00', sec: '#00E5FF', name: 'High-Vis Lime' },
  { hex: '#FFFFFF', sec: '#FF6B35', name: 'Plain White' },
  { hex: '#101114', sec: '#FF6B35', name: 'Plain Black' },
]

const CLUBS_LIST = [
  { id: 1, name: 'Sahyadri Riders', city: 'Mumbai', members: 48, isMember: true, nextRide: 'Sun 05:30 • Lonavala' },
  { id: 2, name: 'Deccan Moto Club', city: 'Pune', members: 112, isMember: true, nextRide: 'Sat 06:00 • Tamhini' },
  { id: 3, name: 'Konkan Coast Touring', city: 'Goa', members: 76, isMember: false, nextRide: 'Open Chapter' },
  { id: 4, name: 'Western Ghats ADV', city: 'Pune', members: 64, isMember: false, nextRide: 'Open Chapter' },
]

export default function Hero() {
  const phoneRef = useRef(null)
  const toastTimerRef = useRef(null)

  const [tab, setTab] = useState('home') // 'home' | 'explore' | 'club' | 'share'
  const [hudOpen, setHudOpen] = useState(false)
  const [clock, setClock] = useState(() =>
    new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  )

  // Bike selector state
  const [bikeIdx, setBikeIdx] = useState(0)

  // ActiveRideScreen HUD live state
  const [isTracking, setIsTracking] = useState(false)
  const [isPaused, setIsPaused] = useState(false)
  const [speed, setSpeed] = useState(0)
  const [distance, setDistance] = useState(0)
  const [elapsedSecs, setElapsedSecs] = useState(0)
  const [maxSpeed, setMaxSpeed] = useState(0)
  const targetSpeedRef = useRef(44)

  // RideShareStudioScreen interactive state
  const [shareStyle, setShareStyle] = useState('TRANSPARENT')
  const [shareTpl, setShareTpl] = useState('HERO')
  const [shareSwatch, setShareSwatch] = useState(SHARE_SWATCHES[0])
  const [showFormatDialog, setShowFormatDialog] = useState(false)
  const [exportFormat, setExportFormat] = useState('PNG')

  // ClubsScreen & CommunityScreen state
  const [clubSubTab, setClubSubTab] = useState(0) // 0 = My Clubs, 1 = Explore Clubs
  const [clubCity, setClubCity] = useState('All')
  const [clubs, setClubs] = useState(CLUBS_LIST)
  const [activeClubSession, setActiveClubSession] = useState(null)
  const [clubAudioMode, setClubAudioMode] = useState('ALERTS_ONLY')
  const [exploreSubTab, setExploreSubTab] = useState('discover')

  // Toast overlay
  const [toastMsg, setToastMsg] = useState('')
  const [toastVisible, setToastVisible] = useState(false)

  const showToast = (msg) => {
    setToastMsg(msg)
    setToastVisible(true)
    if (toastTimerRef.current) clearTimeout(toastTimerRef.current)
    toastTimerRef.current = setTimeout(() => {
      setToastVisible(false)
    }, 1800)
  }

  useEffect(() => {
    const iv = setInterval(() => {
      setClock(new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }))
    }, 30000)
    return () => clearInterval(iv)
  }, [])

  // 3D Phone Tilt Effect on mousemove
  useEffect(() => {
    const onMouseMove = (e) => {
      if (window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) return
      const ph = phoneRef.current
      if (!ph) return
      const r = ph.getBoundingClientRect()
      const x = (e.clientX - r.left - r.width / 2) / window.innerWidth
      const y = (e.clientY - r.top - r.height / 2) / window.innerHeight
      ph.style.transform = `perspective(900px) rotateY(${x * 14}deg) rotateX(${-y * 10}deg)`
    }
    document.addEventListener('mousemove', onMouseMove)
    return () => document.removeEventListener('mousemove', onMouseMove)
  }, [])

  // Live ride recording simulation (500ms tick)
  useEffect(() => {
    if (!isTracking || isPaused) return
    const iv = setInterval(() => {
      if (Math.random() < 0.25) {
        targetSpeedRef.current = 32 + Math.random() * 68
      }
      setSpeed((prevSp) => {
        const nextSp = prevSp + (targetSpeedRef.current - prevSp) * 0.32
        setDistance((prevDst) => prevDst + (nextSp / 3600) * 0.5)
        setElapsedSecs((prevSec) => prevSec + 0.5)
        setMaxSpeed((prevMx) => Math.max(prevMx, nextSp))
        return nextSp
      })
    }, 500)
    return () => clearInterval(iv)
  }, [isTracking, isPaused])

  useEffect(() => {
    return () => {
      if (toastTimerRef.current) clearTimeout(toastTimerRef.current)
    }
  }, [])

  const startTracking = () => {
    setDistance(0)
    setElapsedSecs(0)
    setMaxSpeed(0)
    setSpeed(18)
    targetSpeedRef.current = 52
    setIsPaused(false)
    setIsTracking(true)
  }

  const finishTracking = () => {
    setIsTracking(false)
    setIsPaused(false)
    setSpeed(0)
    setHudOpen(false)
    setTab('share')
    showToast('Ride saved locally • Queued for sync ✓')
  }

  const pad2 = (n) => String(n).padStart(2, '0')
  const movingTimeStr = `${pad2(Math.floor(elapsedSecs / 60))}:${pad2(Math.floor(elapsedSecs % 60))}`
  const avgSpeed = elapsedSecs > 0 ? Math.round(distance / (elapsedSecs / 3600)) : 0

  return (
    <header className="hero">
      <div className="road" />
      <div className="streak" style={{ top: '30%' }} />
      <div className="streak" style={{ top: '58%', animationDelay: '1.2s' }} />
      <div className="streak" style={{ top: '80%', animationDelay: '2.1s' }} />

      <div className="w">
        <div>
          <span className="chip">
            <i className="dot" />
            Offline Ready · Android Beta
          </span>

          <h1>
            <span>
              <em>Every ride has a story.</em>
            </span>
            <span>
              <em>Never lose it.</em>
            </span>
          </h1>

          <p className="sub">
            Hello, rider.  RYDA brings your entire motorcycle world together. Discover routes, navigate with Google Maps, ride live with your crew, share your adventures and connect with a community that lives for the road. From city rides to the remotest mountain passes, your next adventure starts here.
          </p>

          <div className="cta">
            <a className="btn" href="#beta">
              Join the Beta
            </a>
            <a className="btn o" href="#demo">
              Try the live demo ↓
            </a>
          </div>

          <div className="trust">
            <span>
              <b>●</b> Works with zero signal
            </span>
            <span>
              <b>●</b> Private by default
            </span>
          </div>
        </div>

        {/* Exact Android UI Replica Phone Stage */}
        <div className="stage" id="demo">
          <div className="phone" id="ph" ref={phoneRef}>
            {/* Android Status Bar */}
            <div className="sb">
              <span id="clk">{clock}</span>
              <span id="sig" style={{ color: '#f2f4f8' }}>
                ▂▄▆█ 5G ▮
              </span>
            </div>

            {/* Active Android Screen Content (when HUD is not covering it) */}
            {!hudOpen && (
              <div className="phone-body px-3 pb-4 pt-2 text-[#F5F5F5]">
                {/* ================= HOME SCREEN (HomeScreen.kt) ================= */}
                {tab === 'home' && (
                  <div className="space-y-2.5">
                    {/* Brand Header + Notification Bell + Garage Pill */}
                    <div className="flex items-center justify-between gap-2">
                      <div className="flex items-center gap-2">
                        <div className="flex h-7 w-7 shrink-0 items-center justify-center rounded-[8px] bg-[#FF6B35] font-display text-base font-extrabold text-[#0B0E14]">
                          R
                        </div>
                        <div className="leading-tight">
                          <div className="flex items-center gap-1">
                            <span className="font-display text-sm font-extrabold tracking-wide text-[#F5F5F5]">
                              RYDA
                            </span>
                            <span className="rounded bg-[#1F2229] px-1 py-[1px] text-[7px] font-bold text-[#FF6B35]">
                              PRO
                            </span>
                          </div>
                          <p className="text-[9px] text-[#9A9DA5]">
                            Namaste, Aarav • Mumbai
                          </p>
                        </div>
                      </div>

                      <div className="flex items-center gap-1.5">
                        <button
                          type="button"
                          onClick={() => showToast('Club Run invite: Lonavala Dawn Run')}
                          aria-label="Notifications"
                          className="relative flex h-7 w-7 items-center justify-center rounded-[8px] border border-[#252830] bg-[#1F2229] text-[#FF6B35]"
                        >
                          <Bell className="h-3.5 w-3.5" />
                          <span className="absolute right-1 top-1 h-1.5 w-1.5 rounded-full bg-[#FF6B35]" />
                        </button>
                        <button
                          type="button"
                          onClick={() => setBikeIdx((i) => (i + 1) % BIKES.length)}
                          className="flex items-center gap-1 rounded-full border border-[#252830] bg-[#1F2229] px-2 py-1 text-[9px] font-semibold text-[#F5F5F5]"
                        >
                          <Bike className="h-3 w-3 text-[#FF6B35]" />
                          <span>Garage</span>
                        </button>
                      </div>
                    </div>

                    {/* Active Tracking Banner if recording minimized */}
                    {isTracking && (
                      <button
                        type="button"
                        onClick={() => setHudOpen(true)}
                        className="flex w-full items-center justify-between rounded-[12px] bg-[#242832] px-3 py-2 text-left"
                      >
                        <div className="flex items-center gap-2">
                          <span
                            className="h-2.5 w-2.5 rounded-full"
                            style={{ backgroundColor: isPaused ? '#FF6B35' : '#CCFF00' }}
                          />
                          <div>
                            <p
                              className="text-[8px] font-bold uppercase"
                              style={{ color: isPaused ? '#FF6B35' : '#CCFF00' }}
                            >
                              {isPaused ? 'RIDE PAUSED' : 'RIDE RECORDING ACTIVE'}
                            </p>
                            <p className="text-[11px] font-semibold text-[#F5F5F5]">
                              {distance.toFixed(1)} km • {movingTimeStr}
                            </p>
                          </div>
                        </div>
                        <span className="text-[9px] font-bold text-[#00E5FF]">OPEN HUD →</span>
                      </button>
                    )}

                    {/* Main START RIDE Hero Card (CarbonDark) */}
                    <div className="rounded-[16px] border border-[#252830] bg-[#16181D] p-3">
                      <div className="flex items-center justify-between">
                        <span className="text-[9px] font-bold uppercase tracking-wider text-[#9A9DA5]">
                          GPS TRACKING
                        </span>
                        <span className="flex items-center gap-1 text-[9px] font-medium text-[#CCFF00]">
                          <span className="h-1.5 w-1.5 rounded-full bg-[#CCFF00]" />
                          Offline Ready
                        </span>
                      </div>
                      <p className="mt-1.5 text-[10.5px] leading-snug text-[#9A9DA5]">
                        Hit the road. RYDA records in background while you navigate.
                      </p>

                      <button
                        type="button"
                        onClick={() => setBikeIdx((i) => (i + 1) % BIKES.length)}
                        className="mt-2 flex w-full items-center justify-between rounded-[10px] border border-[#252830] bg-[#0B0E14] px-2.5 py-1.5 text-[10px]"
                      >
                        <span className="flex items-center gap-1.5 text-[#F5F5F5]">
                          <Bike className="h-3.5 w-3.5 text-[#FF6B35]" />
                          {BIKES[bikeIdx]}
                        </span>
                        <span className="font-semibold text-[#FF6B35]">Switch ›</span>
                      </button>

                      <button
                        type="button"
                        onClick={() => setHudOpen(true)}
                        className="hot mt-2.5 flex w-full items-center justify-center gap-1.5 rounded-[11px] bg-[#FF6B35] py-2.5 text-[12px] font-extrabold tracking-wider text-[#0B0E14]"
                      >
                        <Play className="h-3.5 w-3.5 fill-current" />
                        <span>{isTracking ? 'CONTINUE RECORDING' : 'START RIDE'}</span>
                      </button>
                    </div>

                    {/* TELEMETRY ODOMETER Header */}
                    <div className="flex items-center justify-between pt-0.5">
                      <span className="flex items-center gap-1 text-[9px] font-bold uppercase tracking-wider text-[#9A9DA5]">
                        <Gauge className="h-3 w-3 text-[#FF6B35]" />
                        TELEMETRY ODOMETER
                      </span>
                      <span className="rounded border border-[#252830] bg-[#16181D] px-1.5 py-0.5 text-[8px] text-[#9A9DA5]">
                        Season 2026
                      </span>
                    </div>

                    {/* 2x2 Grid */}
                    <div className="grid grid-cols-2 gap-2">
                      <div className="rounded-[12px] border border-[#252830] bg-[#16181D] p-2.5">
                        <p className="text-[9px] text-[#9A9DA5]">Total Distance</p>
                        <p className="mt-0.5 font-mono text-base font-bold text-[#F5F5F5]">
                          1,284 <span className="text-[9px] font-bold text-[#FF6B35]">KM</span>
                        </p>
                        <p className="text-[8px] text-[#6B7280]">Lifetime recorded</p>
                      </div>
                      <div className="rounded-[12px] border border-[#252830] bg-[#16181D] p-2.5">
                        <p className="text-[9px] text-[#9A9DA5]">Rides Logged</p>
                        <p className="mt-0.5 font-mono text-base font-bold text-[#F5F5F5]">
                          42 <span className="text-[9px] font-semibold text-[#9A9DA5]">Rides</span>
                        </p>
                        <p className="text-[8px] text-[#10B981]">Verified sessions</p>
                      </div>
                      <div className="rounded-[12px] border border-[#252830] bg-[#16181D] p-2.5">
                        <p className="text-[9px] text-[#9A9DA5]">Saddle Time</p>
                        <p className="mt-0.5 font-mono text-base font-bold text-[#F5F5F5]">
                          38.5 <span className="text-[9px] font-semibold text-[#9A9DA5]">HRS</span>
                        </p>
                        <p className="text-[8px] text-[#6B7280]">Moving duration</p>
                      </div>
                      <div className="rounded-[12px] border border-[#252830] bg-[#16181D] p-2.5">
                        <p className="text-[9px] text-[#9A9DA5]">Avg Speed</p>
                        <p className="mt-0.5 font-mono text-base font-bold text-[#00E5FF]">
                          52.4 <span className="text-[9px] font-semibold text-[#9A9DA5]">KM/H</span>
                        </p>
                        <p className="text-[8px] text-[#10B981]">Touring rhythm</p>
                      </div>
                    </div>

                    {/* Recent Rides */}
                    <div className="pt-0.5">
                      <div className="flex items-center justify-between text-[9px] font-bold uppercase tracking-wider text-[#9A9DA5]">
                        <span>RECENT RIDES</span>
                        <button
                          type="button"
                          onClick={() => setTab('share')}
                          className="text-[#FF6B35]"
                        >
                          Share Studio ›
                        </button>
                      </div>
                      <button
                        type="button"
                        onClick={() => setTab('share')}
                        className="mt-1.5 flex w-full items-center justify-between rounded-[11px] border border-[#252830] bg-[#16181D] px-2.5 py-2 text-left text-[10.5px]"
                      >
                        <span className="font-semibold text-[#F5F5F5]">Sahyadri Sunday Run</span>
                        <span className="font-mono font-bold text-[#FF6B35]">142.0 km</span>
                      </button>
                    </div>
                  </div>
                )}

                {/* ================= EXPLORE / COMMUNITY SCREEN (CommunityScreen.kt) ================= */}
                {tab === 'explore' && (
                  <div className="space-y-2.5">
                    <div className="flex items-center justify-between">
                      <h4 className="font-sans text-base font-bold normal-case text-[#F5F5F5]">
                        Explore &amp; Community
                      </h4>
                      <button
                        type="button"
                        onClick={() => showToast('Open a ride to share!')}
                        className="rounded-[9px] bg-[#FF6B35] px-2.5 py-1 text-[10px] font-bold text-white"
                      >
                        + Post
                      </button>
                    </div>

                    <div className="grid grid-cols-3 gap-1 rounded-[10px] border border-[#252830] bg-[#1F2229] p-1 text-center text-[10px] font-semibold">
                      {['discover', 'following', 'rallies'].map((key) => (
                        <button
                          key={key}
                          type="button"
                          onClick={() => setExploreSubTab(key)}
                          className={`rounded-[7px] py-1 capitalize ${
                            exploreSubTab === key ? 'bg-[#FF6B35] text-white' : 'text-[#9A9DA5]'
                          }`}
                        >
                          {key}
                        </button>
                      ))}
                    </div>

                      <div className="space-y-2">
                        <div className="rounded-[14px] border border-[#252830] bg-[#16181D] p-3">
                          <div className="flex items-center justify-between text-[10px]">
                            <span className="font-bold text-[#F5F5F5]">Aarav_RX • Pune</span>
                            <span className="text-[#9A9DA5]">2h ago</span>
                          </div>
                          <p className="mt-1 text-[10.5px] text-[#9A9DA5]">
                            Dawn run up Lavasa ghats on the 390 Adventure. Zero fog, clean tarmac.
                          </p>
                          <div className="mt-2 flex items-center justify-between rounded-[10px] bg-[#0B0E14] px-2.5 py-2 text-[10px]">
                            <span className="font-mono font-bold text-[#FF6B35]">142.0 km</span>
                            <span className="font-mono text-[#00E5FF]">03:41 moving</span>
                            <span className="font-mono text-[#CCFF00]">94 km/h top</span>
                          </div>
                        </div>

                        <div className="rounded-[14px] border border-[#252830] bg-[#16181D] p-3">
                          <div className="flex items-center justify-between text-[10px]">
                            <span className="font-bold text-[#F5F5F5]">GhatQueen • Mumbai</span>
                            <span className="text-[#9A9DA5]">5h ago</span>
                          </div>
                          <p className="mt-1 text-[10.5px] text-[#9A9DA5]">
                            Tamhini breakfast sprint with Sahyadri Riders.
                          </p>
                          <div className="mt-2 flex items-center justify-between rounded-[10px] bg-[#0B0E14] px-2.5 py-2 text-[10px]">
                            <span className="font-mono font-bold text-[#FF6B35]">188.4 km</span>
                            <span className="font-mono text-[#00E5FF]">14 Riders</span>
                            <span className="font-mono text-[#10B981]">TWO_WHEELER</span>
                          </div>
                        </div>
                      </div>
                    </div>
                )}

                {/* ================= CLUBS SCREEN (ClubsScreen.kt + ClubRideActiveScreen.kt) ================= */}
                {tab === 'club' && activeClubSession ? (
                  <div className="space-y-2.5">
                    {/* Live Club Header */}
                    <div className="flex items-center justify-between gap-2">
                      <button
                        type="button"
                        onClick={() => setActiveClubSession(null)}
                        className="flex items-center gap-1.5 text-left"
                      >
                        <ArrowLeft className="h-4 w-4 text-[#9A9DA5]" />
                        <div>
                          <p className="text-xs font-bold leading-tight text-[#F5F5F5]">
                            {activeClubSession.name}
                          </p>
                          <p className="font-mono text-[8.5px] text-[#00E5FF]">
                            {activeClubSession.nextRide}
                          </p>
                        </div>
                      </button>
                      <span className="inline-flex items-center gap-1 rounded-full bg-[#10B981]/15 px-2 py-0.5 font-mono text-[8.5px] font-bold text-[#10B981]">
                        <span className="h-1.5 w-1.5 animate-pulse rounded-full bg-[#10B981]" />
                        4 LIVE
                      </span>
                    </div>

                    {/* Google Maps TWO_WHEELER Live Simulator Canvas */}
                    <div className="relative h-[186px] overflow-hidden rounded-[14px] border border-[#252830] bg-[#10131A]">
                      {/* Road Grid */}
                      <svg
                        viewBox="0 0 260 186"
                        className="h-full w-full"
                        aria-label="Live club ride map"
                      >
                        <defs>
                          <linearGradient id="heroClubRoute" x1="0" y1="1" x2="1" y2="0">
                            <stop offset="0%" stopColor="#FF6B35" />
                            <stop offset="100%" stopColor="#00E5FF" />
                          </linearGradient>
                        </defs>
                        <path
                          d="M0 42 H260 M0 98 H260 M0 150 H260 M54 0 V186 M136 0 V186 M212 0 V186"
                          stroke="#1D222D"
                          strokeWidth="1.2"
                        />
                        <path
                          d="M12 164 C65 152, 95 110, 134 94 C172 78, 200 50, 238 28"
                          fill="none"
                          stroke="#252B37"
                          strokeWidth="8"
                          strokeLinecap="round"
                        />
                        <path
                          d="M32 152 C74 140, 102 108, 136 92 C168 77, 194 56, 226 36"
                          fill="none"
                          stroke="url(#heroClubRoute)"
                          strokeWidth="3.5"
                          strokeLinecap="round"
                        />
                        {/* Pitstop Marker */}
                        <circle cx="136" cy="92" r="5" fill="#16181D" stroke="#CCFF00" strokeWidth="2" />
                        {/* Rider Pin: You */}
                        <circle cx="98" cy="115" r="7" fill="#FF6B35" fillOpacity="0.25" />
                        <circle cx="98" cy="115" r="4" fill="#FF6B35" stroke="#FFFFFF" strokeWidth="1.2" />
                        {/* Rider Pin: Aarav_RX */}
                        <circle cx="176" cy="70" r="4" fill="#00E5FF" stroke="#FFFFFF" strokeWidth="1.2" />
                        {/* Rider Pin: GhatQueen */}
                        <circle cx="204" cy="52" r="3.8" fill="#10B981" stroke="#FFFFFF" strokeWidth="1.2" />
                      </svg>

                      {/* Floating Turn Guidance Pill */}
                      <div className="absolute left-2 right-2 top-2 flex items-center justify-between rounded-[10px] border border-[#252830] bg-[#16181D]/92 px-2.5 py-1.5 backdrop-blur-sm">
                        <div className="flex items-center gap-2">
                          <Navigation className="h-3.5 w-3.5 text-[#00E5FF]" />
                          <span className="text-[10px] font-bold text-[#F5F5F5]">
                            Khandala Ghat • 2.4 km
                          </span>
                        </div>
                        <span className="font-mono text-[8.5px] font-bold text-[#CCFF00]">
                          TWO_WHEELER
                        </span>
                      </div>

                      {/* Live Rider Callouts */}
                      <div className="absolute bottom-2 left-2 rounded-md border border-[#252830] bg-[#16181D]/92 px-2 py-1 font-mono text-[8.5px] text-[#E6E6EA]">
                        <span className="text-[#00E5FF]">Aarav_RX</span> 68 km/h •{' '}
                        <span className="text-[#10B981]">GhatQueen</span> 64 km/h
                      </div>
                    </div>

                    {/* Controls: Audio Mode + SOS */}
                    <div className="grid grid-cols-2 gap-2">
                      <button
                        type="button"
                        onClick={() => {
                          const next =
                            clubAudioMode === 'SOUND_ON'
                              ? 'ALERTS_ONLY'
                              : clubAudioMode === 'ALERTS_ONLY'
                                ? 'MUTED'
                                : 'SOUND_ON'
                          setClubAudioMode(next)
                          showToast(
                            `Nav audio: ${
                              next === 'SOUND_ON'
                                ? 'Sound On'
                                : next === 'ALERTS_ONLY'
                                  ? 'Alerts Only'
                                  : 'Muted'
                            }`
                          )
                        }}
                        className="flex items-center justify-center gap-1.5 rounded-[10px] border border-[#252830] bg-[#1F2229] py-2 text-[10px] font-bold text-[#F5F5F5]"
                      >
                        {clubAudioMode === 'MUTED' ? (
                          <VolumeX className="h-3.5 w-3.5 text-[#9A9DA5]" />
                        ) : (
                          <Volume2 className="h-3.5 w-3.5 text-[#00E5FF]" />
                        )}
                        <span>
                          {clubAudioMode === 'SOUND_ON'
                            ? 'Sound On'
                            : clubAudioMode === 'ALERTS_ONLY'
                              ? 'Alerts Only'
                              : 'Muted'}
                        </span>
                      </button>

                      <button
                        type="button"
                        onClick={() =>
                          showToast('SOS ping sent to 4 live pack riders!')
                        }
                        className="flex items-center justify-center gap-1.5 rounded-[10px] border border-[#F59E0B]/40 bg-[#F59E0B]/15 py-2 text-[10px] font-bold text-[#F59E0B]"
                      >
                        <ShieldAlert className="h-3.5 w-3.5" />
                        <span>SOS Alert</span>
                      </button>
                    </div>

                    {/* Individual Ride Sync Finish Action */}
                    <button
                      type="button"
                      onClick={() => {
                        showToast('Club ride saved to Garage ✓')
                        setActiveClubSession(null)
                      }}
                      className="w-full rounded-[11px] bg-[#FF6B35] py-2 text-[10.5px] font-bold text-white"
                    >
                      FINISH MY RIDE • SAVE TELEMETRY
                    </button>
                  </div>
                ) : tab === 'club' ? (
                  <div className="space-y-2.5">
                    <div className="flex items-center justify-between">
                      <div>
                        <h4 className="font-sans text-base font-bold normal-case text-[#F5F5F5]">
                          Motorcycle Clubs
                        </h4>
                        <p className="text-[9px] text-[#9A9DA5]">
                          Connect with riders, chapters &amp; communities
                        </p>
                      </div>
                      <button
                        type="button"
                        onClick={() => showToast('Create Club Ride with TWO_WHEELER nav')}
                        aria-label="Create Club"
                        className="text-[#FF6B35]"
                      >
                        <PlusCircle className="h-6 w-6" />
                      </button>
                    </div>

                    {/* Segmented My Clubs / Explore Clubs */}
                    <div className="grid grid-cols-2 gap-1 rounded-[10px] bg-[#1F2229] p-1 text-[10.5px] font-bold">
                      {['My Clubs', 'Explore Clubs'].map((lbl, idx) => (
                        <button
                          key={lbl}
                          type="button"
                          onClick={() => setClubSubTab(idx)}
                          className={`rounded-[8px] py-1.5 ${
                            clubSubTab === idx ? 'bg-[#FF6B35] text-white' : 'text-[#9A9DA5]'
                          }`}
                        >
                          {lbl}
                        </button>
                      ))}
                    </div>

                    {clubSubTab === 1 && (
                      <div className="flex gap-1.5 overflow-x-auto pb-0.5">
                        {['All', 'Mumbai', 'Pune', 'Goa'].map((c) => (
                          <button
                            key={c}
                            type="button"
                            onClick={() => setClubCity(c)}
                            className={`rounded-full border px-2.5 py-0.5 text-[9.5px] font-semibold ${
                              clubCity === c
                                ? 'border-[#FF6B35] bg-[#FF6B35] text-white'
                                : 'border-[#252830] bg-[#1F2229] text-[#9A9DA5]'
                            }`}
                          >
                            {c}
                          </button>
                        ))}
                      </div>
                    )}

                    <div className="space-y-2">
                        {clubs
                          .filter((c) =>
                            clubSubTab === 0
                              ? c.isMember
                              : !c.isMember && (clubCity === 'All' || c.city === clubCity)
                          )
                          .map((c) => (
                            <div
                              key={c.id}
                              onClick={() => {
                                if (c.isMember) setActiveClubSession(c)
                              }}
                              className={`rounded-[14px] border border-[#252830] bg-[#16181D] p-3 ${
                                c.isMember ? 'cursor-pointer transition hover:border-[#00E5FF]/50' : ''
                              }`}
                            >
                              <div className="flex items-start justify-between gap-2">
                                <div>
                                  <p className="text-xs font-bold text-[#F5F5F5]">{c.name}</p>
                                  <p className="text-[9.5px] text-[#9A9DA5]">
                                    {c.city} • {c.members} riders
                                  </p>
                                </div>
                                <button
                                  type="button"
                                  onClick={(e) => {
                                    e.stopPropagation()
                                    setClubs((prev) =>
                                      prev.map((item) =>
                                        item.id === c.id
                                          ? { ...item, isMember: !item.isMember }
                                          : item
                                      )
                                    )
                                    showToast(c.isMember ? `Left ${c.name}` : `Joined ${c.name} ✓`)
                                  }}
                                  className={`rounded-lg px-2 py-1 text-[9px] font-bold ${
                                    c.isMember
                                      ? 'border border-[#252830] bg-[#1F2229] text-[#10B981]'
                                      : 'bg-[#FF6B35] text-[#0B0E14]'
                                  }`}
                                >
                                  {c.isMember ? 'JOINED' : 'JOIN'}
                                </button>
                              </div>
                              <div className="mt-2 flex items-center justify-between">
                                <p className="font-mono text-[9.5px] text-[#00E5FF]">
                                  {c.nextRide} • TWO_WHEELER
                                </p>
                                {c.isMember && (
                                  <span className="font-mono text-[9px] font-bold text-[#CCFF00]">
                                    OPEN MAP →
                                  </span>
                                )}
                              </div>
                            </div>
                          ))}
                      </div>
                    </div>
                ) : null}

                {/* ================= SHARE STUDIO SCREEN (RideShareStudioScreen.kt) ================= */}
                {tab === 'share' && (
                  <div className="space-y-2">
                    <div className="flex items-center justify-between">
                      <button
                        type="button"
                        onClick={() => setTab('home')}
                        className="flex items-center gap-1 text-xs font-bold text-[#F5F5F5]"
                      >
                        <ArrowLeft className="h-3.5 w-3.5 text-[#9A9DA5]" />
                        <span>Share Studio</span>
                      </button>
                      <span className="font-mono text-[9px] text-[#00E5FF]">
                        {exportFormat} READY
                      </span>
                    </div>

                    {/* Preview Canvas */}
                    <div
                      className={`relative flex h-[178px] flex-col justify-between overflow-hidden rounded-[12px] border border-[#252830] p-3 ${
                        shareStyle === 'TRANSPARENT' ? 'bg-checkered-alpha' : 'bg-[#181b20]'
                      }`}
                    >
                      <div className="flex items-baseline justify-between">
                        <span
                          className="text-[10px] font-extrabold"
                          style={{ color: shareSwatch.sec }}
                        >
                          Panvel → Lonavala
                        </span>
                        <span className="text-[8px] font-bold text-[#9A9DA5]">
                          {shareTpl}
                        </span>
                      </div>

                      {shareTpl !== 'BANNER' && (
                        <div>
                          <p
                            className="text-[8px] font-bold"
                            style={{ color: shareSwatch.hex === '#101114' ? '#F5F5F5' : shareSwatch.hex }}
                          >
                            KM
                          </p>
                          <p
                            className="font-display text-3xl font-extrabold leading-none"
                            style={{ color: shareSwatch.hex === '#101114' ? '#F5F5F5' : shareSwatch.hex }}
                          >
                            84.5
                          </p>
                        </div>
                      )}

                      <svg
                        viewBox="0 0 180 60"
                        className="h-14 w-full"
                        fill="none"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                      >
                        <path
                          d="M14 50 C 42 48, 56 24, 88 28 C 120 32, 138 10, 166 10"
                          stroke={shareSwatch.hex === '#101114' ? '#F5F5F5' : shareSwatch.hex}
                          strokeWidth="4"
                        />
                        <circle cx="14" cy="50" r="4" fill={shareSwatch.sec} />
                        <circle
                          cx="166"
                          cy="10"
                          r="4"
                          fill={shareSwatch.hex === '#101114' ? '#F5F5F5' : shareSwatch.hex}
                        />
                      </svg>

                      <div
                        className="flex justify-between font-mono text-[9px] font-bold"
                        style={{ color: shareSwatch.hex === '#101114' ? '#F5F5F5' : shareSwatch.hex }}
                      >
                        <span>TIME 01:30</span>
                        <span>AVG 56.3</span>
                        <span>TOP 112.5</span>
                      </div>
                    </div>

                    {/* Graphic Style */}
                    <div>
                      <p className="mb-1 text-[8px] font-bold uppercase tracking-wider text-[#9A9DA5]">
                        GRAPHIC STYLE
                      </p>
                      <div className="grid grid-cols-2 gap-1.5">
                        {SHARE_STYLES.map((st) => (
                          <button
                            key={st.id}
                            type="button"
                            onClick={() => setShareStyle(st.id)}
                            className={`rounded-lg border py-1.5 text-[9px] font-semibold ${
                              shareStyle === st.id
                                ? 'border-[#FF6B35] bg-[#FF6B35]/15 text-[#FF6B35]'
                                : 'border-[#252830] bg-[#16181D] text-[#9A9DA5]'
                            }`}
                          >
                            {st.label}
                          </button>
                        ))}
                      </div>
                    </div>

                    {/* Layout Template */}
                    <div>
                      <p className="mb-1 text-[8px] font-bold uppercase tracking-wider text-[#9A9DA5]">
                        LAYOUT TEMPLATE
                      </p>
                      <div className="flex gap-1 overflow-x-auto pb-0.5">
                        {SHARE_TEMPLATES.map((t) => (
                          <button
                            key={t.id}
                            type="button"
                            onClick={() => setShareTpl(t.id)}
                            className={`shrink-0 rounded-lg border px-2 py-1 text-[8.5px] font-semibold ${
                              shareTpl === t.id
                                ? 'border-[#FF6B35] bg-[#FF6B35]/15 text-[#FF6B35]'
                                : 'border-[#252830] bg-[#16181D] text-[#9A9DA5]'
                            }`}
                          >
                            {t.label}
                          </button>
                        ))}
                      </div>
                    </div>

                    {/* 6 Brand Color Swatches */}
                    <div className="flex items-center justify-between pt-0.5">
                      {SHARE_SWATCHES.map((sw) => (
                        <button
                          key={sw.name}
                          type="button"
                          aria-label={sw.name}
                          onClick={() => setShareSwatch(sw)}
                          className={`h-6 w-6 rounded-full border-2 ${
                            shareSwatch.hex === sw.hex ? 'scale-110 border-white' : 'border-[#252830]'
                          }`}
                          style={{ backgroundColor: sw.hex }}
                        />
                      ))}
                    </div>

                    {/* Save to Phone & Share Buttons */}
                    <div className="grid grid-cols-2 gap-1.5 pt-1">
                      <button
                        type="button"
                        onClick={() => setShowFormatDialog(true)}
                        className="hot flex items-center justify-center gap-1 rounded-[10px] border border-[#FF6B35] py-2 text-[10px] font-bold text-[#FF6B35]"
                      >
                        <Save className="h-3 w-3" />
                        <span>Save to Phone</span>
                      </button>
                      <button
                        type="button"
                        onClick={() => showToast(`Shared ${exportFormat} sticker ✓`)}
                        className="flex items-center justify-center gap-1 rounded-[10px] bg-[#FF6B35] py-2 text-[10px] font-bold text-[#0B0E14]"
                      >
                        <Share2 className="h-3 w-3" />
                        <span>Share</span>
                      </button>
                    </div>

                    {/* Save to Phone Format Selector Dialog (PNG default / SVG) */}
                    {showFormatDialog && (
                      <div className="absolute inset-0 z-30 flex items-center justify-center bg-black/75 p-4">
                        <div className="w-full rounded-2xl border border-[#252830] bg-[#161920] p-3.5">
                          <p className="text-xs font-bold text-white">Save to Phone</p>
                          <p className="mt-0.5 text-[9.5px] text-[#9A9DA5]">
                            Select export file format:
                          </p>
                          <div className="mt-2.5 space-y-1.5">
                            {[
                              { fmt: 'PNG', desc: 'Transparent image -> Photos' },
                              { fmt: 'SVG', desc: 'Vector graphic -> Downloads' },
                            ].map((opt) => (
                              <button
                                key={opt.fmt}
                                type="button"
                                onClick={() => setExportFormat(opt.fmt)}
                                className={`flex w-full items-center justify-between rounded-lg border px-2.5 py-2 text-left ${
                                  exportFormat === opt.fmt
                                    ? 'border-[#FF6B35] bg-[#FF6B35]/15'
                                    : 'border-[#252830] bg-[#1C202B]'
                                }`}
                              >
                                <div>
                                  <p className="text-[10.5px] font-bold text-white">{opt.fmt}</p>
                                  <p className="text-[8.5px] text-[#9A9DA5]">{opt.desc}</p>
                                </div>
                                <span
                                  className={`h-3 w-3 rounded-full border ${
                                    exportFormat === opt.fmt
                                      ? 'border-[#FF6B35] bg-[#FF6B35]'
                                      : 'border-[#9A9DA5]'
                                  }`}
                                />
                              </button>
                            ))}
                          </div>
                          <div className="mt-3 flex justify-end gap-2">
                            <button
                              type="button"
                              onClick={() => setShowFormatDialog(false)}
                              className="px-2 py-1 text-[10px] text-[#9A9DA5]"
                            >
                              Cancel
                            </button>
                            <button
                              type="button"
                              onClick={() => {
                                setShowFormatDialog(false)
                                showToast(
                                  exportFormat === 'PNG'
                                    ? 'Saved Transparent PNG to Photos ✓'
                                    : 'Saved SVG to Downloads ✓'
                                )
                              }}
                              className="rounded-lg bg-[#FF6B35] px-3 py-1 text-[10px] font-bold text-[#0B0E14]"
                            >
                              Save
                            </button>
                          </div>
                        </div>
                      </div>
                    )}
                  </div>
                )}
              </div>
            )}

            {/* ================= ACTIVE RIDE HUD SCREEN (ActiveRideScreen.kt) ================= */}
            {hudOpen && (
              <div className="phone-hud px-3 pb-4 pt-2 text-[#F5F5F5]">
                {/* Top Status & Minimize HUD */}
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-1.5">
                    <span
                      className="h-2 w-2 rounded-full"
                      style={{
                        backgroundColor: !isTracking
                          ? '#9A9DA5'
                          : isPaused
                          ? '#FF6B35'
                          : '#CCFF00',
                      }}
                    />
                    <span
                      className="text-[9.5px] font-bold tracking-wider"
                      style={{
                        color: !isTracking
                          ? '#9A9DA5'
                          : isPaused
                          ? '#FF6B35'
                          : '#CCFF00',
                      }}
                    >
                      {!isTracking
                        ? 'READY TO RECORD'
                        : isPaused
                        ? 'RECORDING PAUSED'
                        : 'LIVE GPS TRACKING'}
                    </span>
                  </div>
                  <button
                    type="button"
                    onClick={() => setHudOpen(false)}
                    aria-label="Minimize HUD"
                    className="p-1 text-[#9A9DA5] hover:text-white"
                  >
                    <X className="h-4 w-4" />
                  </button>
                </div>

                {/* Prominent Speedometer Card (CarbonDark) */}
                <div className="mt-2.5 flex flex-col items-center rounded-[18px] border border-[#252830] bg-[#16181D] px-3 py-4">
                  <p className="text-[9px] font-bold uppercase tracking-[0.15em] text-[#9A9DA5]">
                    CURRENT SPEED
                  </p>
                  <div className="mt-1 flex items-baseline">
                    <span className="font-mono text-[46px] font-extrabold leading-none text-[#FF6B35]">
                      {Math.round(speed)}
                    </span>
                    <span className="ml-1 text-xs font-semibold text-[#9A9DA5]">km/h</span>
                  </div>

                  {/* GPS Health State */}
                  <div className="mt-2.5 flex items-center gap-1.5 rounded-full bg-[#1F2229] px-2.5 py-1">
                    <span className="h-1.5 w-1.5 rounded-full bg-[#10B981]" />
                    <span className="text-[9px] font-medium text-[#9A9DA5]">
                      GPS TRACKING ACTIVE (±4.2 m)
                    </span>
                  </div>
                </div>

                {/* 2x2 Metrics (RydaMetricCard) */}
                <div className="mt-2.5 grid grid-cols-2 gap-2">
                  <div className="rounded-[12px] border border-[#252830] bg-[#16181D] p-2.5">
                    <p className="text-[9px] text-[#9A9DA5]">Distance</p>
                    <p className="mt-0.5 font-mono text-base font-bold text-[#00E5FF]">
                      {distance.toFixed(2)} <span className="text-[9px] text-[#9A9DA5]">km</span>
                    </p>
                  </div>
                  <div className="rounded-[12px] border border-[#252830] bg-[#16181D] p-2.5">
                    <p className="text-[9px] text-[#9A9DA5]">Moving Time</p>
                    <p className="mt-0.5 font-mono text-base font-bold text-[#CCFF00]">
                      {movingTimeStr}
                    </p>
                  </div>
                  <div className="rounded-[12px] border border-[#252830] bg-[#16181D] p-2.5">
                    <p className="text-[9px] text-[#9A9DA5]">Avg Speed</p>
                    <p className="mt-0.5 font-mono text-base font-bold text-[#F5F5F5]">
                      {avgSpeed} <span className="text-[9px] text-[#9A9DA5]">km/h</span>
                    </p>
                  </div>
                  <div className="rounded-[12px] border border-[#252830] bg-[#16181D] p-2.5">
                    <p className="text-[9px] text-[#9A9DA5]">Max Speed</p>
                    <p className="mt-0.5 font-mono text-base font-bold text-[#F5F5F5]">
                      {Math.round(maxSpeed)} <span className="text-[9px] text-[#9A9DA5]">km/h</span>
                    </p>
                  </div>
                </div>

                {/* BACKGROUND RECORDING Card */}
                <div className="mt-2.5 rounded-[12px] bg-[#1F2229] p-2.5">
                  <p className="text-[9px] font-bold uppercase tracking-wider text-[#FF6B35]">
                    BACKGROUND RECORDING
                  </p>
                  <p className="mt-0.5 text-[9.5px] leading-snug text-[#9A9DA5]">
                    You can switch to Google Maps, Mappls, or lock your phone. RYDA records continuously in the background.
                  </p>
                </div>

                {/* Selected Bike */}
                {!isTracking && (
                  <button
                    type="button"
                    onClick={() => setBikeIdx((i) => (i + 1) % BIKES.length)}
                    className="mt-2 flex w-full items-center justify-between rounded-[12px] border border-[#252830] bg-[#16181D] px-2.5 py-2 text-left"
                  >
                    <div className="flex items-center gap-2">
                      <Bike className="h-4 w-4 text-[#FF6B35]" />
                      <div>
                        <p className="text-[8px] font-bold text-[#9A9DA5]">SELECTED MOTORCYCLE</p>
                        <p className="text-[10.5px] font-bold text-[#F5F5F5]">{BIKES[bikeIdx]}</p>
                      </div>
                    </div>
                    <span className="text-[9.5px] font-bold text-[#FF6B35]">Change ▾</span>
                  </button>
                )}

                {/* Primary Controls: START RECORDING / PAUSE + FINISH */}
                {!isTracking ? (
                  <button
                    type="button"
                    onClick={startTracking}
                    className="mt-2.5 flex w-full items-center justify-center gap-1.5 rounded-[14px] bg-[#FF6B35] py-3 text-xs font-extrabold tracking-wider text-[#0B0E14]"
                  >
                    <Play className="h-4 w-4 fill-current" />
                    <span>START RECORDING</span>
                  </button>
                ) : (
                  <div className="mt-2.5 grid grid-cols-2 gap-2">
                    <button
                      type="button"
                      onClick={() => setIsPaused((p) => !p)}
                      className="flex items-center justify-center gap-1.5 rounded-[12px] py-3 text-xs font-bold text-[#0B0E14]"
                      style={{ backgroundColor: isPaused ? '#CCFF00' : '#FF6B35' }}
                    >
                      {isPaused ? <Play className="h-3.5 w-3.5" /> : <Pause className="h-3.5 w-3.5" />}
                      <span>{isPaused ? 'RESUME' : 'PAUSE'}</span>
                    </button>
                    <button
                      type="button"
                      onClick={finishTracking}
                      className="flex items-center justify-center gap-1.5 rounded-[12px] bg-[#242832] py-3 text-xs font-bold text-[#F5F5F5]"
                    >
                      <Square className="h-3.5 w-3.5 fill-[#EF4444] text-[#EF4444]" />
                      <span>FINISH</span>
                    </button>
                  </div>
                )}
              </div>
            )}

            {/* Toast Notification */}
            <div className={`toast ${toastVisible ? 'on' : ''}`} id="toast">
              {toastMsg}
            </div>

            {/* Exact Android RydaBottomBar (AppNavigation.kt) */}
            {!hudOpen && (
              <div className="absolute bottom-0 left-0 right-0 z-10 flex h-[58px] items-center justify-around rounded-t-[16px] bg-[#16181D] px-1">
                <button
                  type="button"
                  onClick={() => setTab('home')}
                  className={`flex flex-col items-center gap-0.5 px-2 py-1 text-[9px] font-semibold ${
                    tab === 'home' ? 'text-[#FF6B35]' : 'text-[#9A9DA5]'
                  }`}
                >
                  <Home className="h-4 w-4" />
                  <span>Home</span>
                </button>

                <button
                  type="button"
                  onClick={() => setTab('explore')}
                  className={`flex flex-col items-center gap-0.5 px-2 py-1 text-[9px] font-semibold ${
                    tab === 'explore' ? 'text-[#FF6B35]' : 'text-[#9A9DA5]'
                  }`}
                >
                  <Compass className="h-4 w-4" />
                  <span>Explore</span>
                </button>

                {/* Central Spacer */}
                <div className="w-12" />

                <button
                  type="button"
                  onClick={() => setTab('club')}
                  className={`flex flex-col items-center gap-0.5 px-2 py-1 text-[9px] font-semibold ${
                    tab === 'club' ? 'text-[#FF6B35]' : 'text-[#9A9DA5]'
                  }`}
                >
                  <Users className="h-4 w-4" />
                  <span>Club</span>
                </button>

                <button
                  type="button"
                  onClick={() => setTab('share')}
                  className={`flex flex-col items-center gap-0.5 px-2 py-1 text-[9px] font-semibold ${
                    tab === 'share' ? 'text-[#FF6B35]' : 'text-[#9A9DA5]'
                  }`}
                >
                  <Share2 className="h-4 w-4" />
                  <span>Share</span>
                </button>

                {/* Floating Central Record FAB matching AppNavigation.kt:857 */}
                <button
                  type="button"
                  onClick={() => setHudOpen(true)}
                  aria-label="Open Ride HUD"
                  className="absolute -top-3.5 left-1/2 flex h-12 w-12 -translate-x-1/2 items-center justify-center rounded-full border-[3.5px] border-[#0B0E14] text-white shadow-lg"
                  style={{ backgroundColor: isTracking ? '#CCFF00' : '#FF6B35' }}
                >
                  <Bike
                    className="h-5 w-5"
                    style={{ color: isTracking ? '#0B0E14' : '#FFFFFF' }}
                  />
                </button>
              </div>
            )}
          </div>

          <div className="lab">↑ Exact RYDA Android UI. Start a ride.</div>
        </div>
      </div>
    </header>
  )
}
