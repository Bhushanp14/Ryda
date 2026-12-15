import { useState } from 'react'
import { Download, MapPin, BatteryCharging, CheckCircle2, ArrowRight } from 'lucide-react'
import { Link } from 'react-router-dom'
import PageShell from '../components/PageShell'

const BRAND_GUIDES = [
  {
    id: 'samsung',
    label: 'Samsung',
    steps: [
      'Open your phone Settings → Apps.',
      'Tap RYDA → Battery.',
      'Select Unrestricted (this stops Samsung from putting RYDA to sleep when your screen locks).',
    ],
  },
  {
    id: 'xiaomi',
    label: 'Xiaomi / Redmi / POCO',
    steps: [
      'Open Settings → Apps → Manage apps → RYDA.',
      'Tap Battery saver → select No restrictions.',
      'Turn ON Autostart so GPS recording stays alive in your pocket.',
    ],
  },
  {
    id: 'oneplus',
    label: 'OnePlus / Oppo / Realme',
    steps: [
      'Open Settings → Apps → App management → RYDA.',
      'Tap Battery usage.',
      'Turn ON Allow background activity and Allow foreground activity.',
    ],
  },
  {
    id: 'vivo',
    label: 'Vivo / iQOO',
    steps: [
      'Open Settings → Apps → RYDA → Battery.',
      'Select High background power consumption (or Unrestricted).',
    ],
  },
  {
    id: 'pixel',
    label: 'Pixel / Motorola',
    steps: [
      'Open Settings → Apps → RYDA → App battery usage.',
      'Tap Allow background usage and choose Unrestricted.',
    ],
  },
]

export default function BetaGuidePage() {
  const [selectedBrand, setSelectedBrand] = useState('samsung')
  const activeGuide = BRAND_GUIDES.find((b) => b.id === selectedBrand) || BRAND_GUIDES[0]

  return (
    <PageShell
      title="Beta Download & 2-Minute Setup"
      subtitle="Follow these 3 quick steps before your ride so GPS recording and live club maps never stop when your screen locks."
    >
      {/* Step 1: Install */}
      <section className="rounded-2xl border border-[#2a2e39] bg-[#1A1D25] p-6 space-y-4">
        <div className="flex items-center gap-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-[#FF6B35]/15 text-[#FF6B35]">
            <Download className="h-5 w-5" />
          </div>
          <h2 className="font-display text-2xl font-bold text-[#f2f4f8]">
            Step 1: Install the RYDA Beta App
          </h2>
        </div>
        <p className="text-sm text-[#9aa1b0]">
          Make sure you joined the beta with your Google Play email. Once accepted, install RYDA from the Play Store beta link sent to your email or WhatsApp group.
        </p>
        <div className="flex flex-wrap gap-3 pt-1">
          <Link to="/#beta" className="btn" style={{ padding: '12px 22px', fontSize: 13 }}>
            Request Beta Access
          </Link>
          <Link
            to="/help"
            className="inline-flex items-center gap-2 rounded-full border border-[#2a2e39] px-5 py-3 text-xs font-semibold uppercase tracking-wider text-[#f2f4f8] hover:border-[#FF6B35] transition-colors"
          >
            <span>Need Help?</span>
            <ArrowRight className="h-3.5 w-3.5" />
          </Link>
        </div>
      </section>

      {/* Step 2: Permissions */}
      <section className="rounded-2xl border border-[#2a2e39] bg-[#1A1D25] p-6 space-y-4">
        <div className="flex items-center gap-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-[#00E5FF]/15 text-[#00E5FF]">
            <MapPin className="h-5 w-5" />
          </div>
          <h2 className="font-display text-2xl font-bold text-[#f2f4f8]">
            Step 2: Allow Location &ldquo;All the Time&rdquo;
          </h2>
        </div>
        <p className="text-sm text-[#9aa1b0]">
          When RYDA asks for permissions on first launch, choose these two options:
        </p>
        <ul className="space-y-2.5 text-sm text-[#d4d8e1]">
          <li className="flex items-start gap-2.5">
            <CheckCircle2 className="h-4 w-4 text-[#10B981] shrink-0 mt-0.5" />
            <span>
              <strong>Location:</strong> Tap <em>While using the app</em>, then tap <strong>Allow all the time</strong> when prompted. (This lets RYDA track your ride with your phone in your pocket.)
            </span>
          </li>
          <li className="flex items-start gap-2.5">
            <CheckCircle2 className="h-4 w-4 text-[#10B981] shrink-0 mt-0.5" />
            <span>
              <strong>Notifications:</strong> Tap <strong>Allow</strong> so you see the active ride bar and club ride alerts.
            </span>
          </li>
        </ul>
      </section>

      {/* Step 3: Battery Saver Override */}
      <section className="rounded-2xl border border-[#2a2e39] bg-[#1A1D25] p-6 space-y-4">
        <div className="flex items-center gap-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-[#10B981]/15 text-[#10B981]">
            <BatteryCharging className="h-5 w-5" />
          </div>
          <h2 className="font-display text-2xl font-bold text-[#f2f4f8]">
            Step 3: Turn Off Battery Saver for RYDA
          </h2>
        </div>
        <p className="text-sm text-[#9aa1b0]">
          Android phones automatically kill apps in the background to save battery. Pick your phone brand below and follow the 3 taps:
        </p>

        <div className="flex flex-wrap gap-2 pt-1" role="tablist" aria-label="Phone brand battery setup">
          {BRAND_GUIDES.map((brand) => {
            const active = brand.id === selectedBrand
            return (
              <button
                key={brand.id}
                type="button"
                role="tab"
                aria-selected={active}
                onClick={() => setSelectedBrand(brand.id)}
                className={`rounded-full px-4 py-2 text-xs font-semibold transition-colors cursor-pointer ${
                  active
                    ? 'bg-[#FF6B35] text-[#0D0F14]'
                    : 'bg-[#0D0F14] text-[#9aa1b0] border border-[#2a2e39] hover:text-[#f2f4f8]'
                }`}
              >
                {brand.label}
              </button>
            )
          })}
        </div>

        <ol className="space-y-2.5 pt-2 text-sm text-[#f2f4f8] list-decimal pl-5">
          {activeGuide.steps.map((step, idx) => (
            <li key={idx} className="leading-relaxed">
              {step}
            </li>
          ))}
        </ol>
      </section>

      {/* Quick Pre-Ride Checklist */}
      <section className="rounded-2xl border border-[#2a2e39] bg-[#14171E] p-6 space-y-3">
        <h2 className="font-display text-xl font-bold text-[#f2f4f8]">
          Quick Pre-Ride Checklist
        </h2>
        <ul className="space-y-2 text-sm text-[#9aa1b0] list-disc pl-5">
          <li>Sign in at home on Wi-Fi before heading to the meetup point.</li>
          <li>Keep mobile data ON during Club Rides so live rider dots update smoothly.</li>
          <li>Hit a snag? <Link to="/feedback" className="text-[#FF6B35] underline underline-offset-4">Report it in 30 seconds</Link>.</li>
        </ul>
      </section>
    </PageShell>
  )
}
