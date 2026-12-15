import { Shield, MapPin, Trash2, Lock, Mail } from 'lucide-react'
import { Link } from 'react-router-dom'
import PageShell from '../components/PageShell'

export default function PrivacyPage() {
  return (
    <PageShell
      title="Privacy Policy & Location Disclosure"
      subtitle="How RYDA handles your ride telemetry, background GPS location, and personal data."
      updatedAt="December 2026"
    >
      <section className="rounded-2xl border border-[#FF6B35]/40 bg-[#1A1D25] p-6">
        <div className="flex items-start gap-3">
          <MapPin className="h-5 w-5 text-[#FF6B35] shrink-0 mt-0.5" />
          <div>
            <h2 className="font-display text-xl font-bold text-[#f2f4f8] mb-2">
              Prominent Background Location Disclosure
            </h2>
            <p className="text-sm text-[#d4d8e1] leading-relaxed">
              RYDA collects location data to record your motorcycle ride routes, calculate speed and distance, and share your live position with verified members of your active Club Ride—even when the app is closed or your phone screen is locked in your pocket.
            </p>
            <ul className="mt-3 space-y-1.5 text-sm text-[#9aa1b0] list-disc pl-5">
              <li>Background location runs <strong>only</strong> while you have an active Ride or Club Ride recording running (shown by a persistent notification).</li>
              <li>Tapping <strong>Finish Ride</strong> or <strong>End Club Ride</strong> immediately stops background GPS collection.</li>
              <li>Your location data is never sold, rented, or used for advertising.</li>
            </ul>
          </div>
        </div>
      </section>

      <section className="space-y-3">
        <h2 className="font-display text-2xl font-bold text-[#f2f4f8] flex items-center gap-2">
          <Shield className="h-5 w-5 text-[#00E5FF]" />
          <span>1. Information We Collect</span>
        </h2>
        <ul className="space-y-2 text-[#9aa1b0] list-disc pl-5">
          <li><strong className="text-[#f2f4f8]">Account Info:</strong> Name, username, email address, and motorcycle garage details you add to your profile.</li>
          <li><strong className="text-[#f2f4f8]">Ride Telemetry:</strong> GPS coordinates, speed, elevation, distance, and duration recorded during your rides.</li>
          <li><strong className="text-[#f2f4f8]">Club &amp; Live Location:</strong> When you join an active Club Ride, your live coordinates are shared with verified riders in that same session. You can hide your live dot anytime using the <em>Share Me</em> toggle.</li>
          <li><strong className="text-[#f2f4f8]">Diagnostics &amp; Crash Logs:</strong> Basic device model, Android version, and crash reports to help us fix beta bugs.</li>
        </ul>
      </section>

      <section className="space-y-3">
        <h2 className="font-display text-2xl font-bold text-[#f2f4f8] flex items-center gap-2">
          <Lock className="h-5 w-5 text-[#10B981]" />
          <span>2. Local-First Storage &amp; Security</span>
        </h2>
        <p className="text-[#9aa1b0]">
          RYDA records your rides locally on your phone first so you never lose a route in no-signal mountain or highway zones. When you are back online, rides sync over encrypted HTTPS/WSS connections to our servers.
        </p>
      </section>

      <section className="space-y-3">
        <h2 className="font-display text-2xl font-bold text-[#f2f4f8] flex items-center gap-2">
          <Trash2 className="h-5 w-5 text-[#FF6B35]" />
          <span>3. Data Retention &amp; Account Deletion</span>
        </h2>
        <p className="text-[#9aa1b0]">
          You own your ride history. You can delete individual rides directly inside the app, or request full account and data deletion at any time. Once requested, your profile, rides, and club records are permanently removed within 7 business days.
        </p>
        <p className="text-sm text-[#9aa1b0]">
          To request deletion, use the in-app Account Deletion option or message us via the{' '}
          <Link to="/feedback" className="text-[#FF6B35] underline underline-offset-4 hover:text-[#f2f4f8]">
            Feedback &amp; Support page
          </Link>.
        </p>
      </section>

      <section className="space-y-3">
        <h2 className="font-display text-2xl font-bold text-[#f2f4f8] flex items-center gap-2">
          <Mail className="h-5 w-5 text-[#00E5FF]" />
          <span>4. Contact Us</span>
        </h2>
        <p className="text-[#9aa1b0]">
          If you have any questions about this Privacy Policy or your location data, reach out through{' '}
          <Link to="/feedback" className="text-[#FF6B35] underline underline-offset-4 hover:text-[#f2f4f8]">
            ryda.bhushanparab.com/feedback
          </Link>.
        </p>
      </section>
    </PageShell>
  )
}
