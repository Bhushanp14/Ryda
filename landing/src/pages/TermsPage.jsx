import { AlertTriangle, FileText, ShieldAlert, Users } from 'lucide-react'
import { Link } from 'react-router-dom'
import PageShell from '../components/PageShell'

export default function TermsPage() {
  return (
    <PageShell
      title="Terms of Service & Safe Riding Disclaimer"
      subtitle="Please read these terms and safety rules before using the RYDA beta app."
      updatedAt="December 2026"
    >
      <section className="rounded-2xl border border-[#FF6B35]/40 bg-[#1A1D25] p-6">
        <div className="flex items-start gap-3">
          <AlertTriangle className="h-5 w-5 text-[#FF6B35] shrink-0 mt-0.5" />
          <div>
            <h2 className="font-display text-xl font-bold text-[#f2f4f8] mb-2">
              Road Safety &amp; Zero-Distraction Rule
            </h2>
            <p className="text-sm text-[#d4d8e1] leading-relaxed">
              <strong>Never interact with your phone while your motorcycle is moving.</strong> Start your ride, verify your route, and mount or pocket your phone before pulling away. Always prioritize real-world road conditions, traffic signs, and local laws over any app prompt or navigation instruction.
            </p>
          </div>
        </div>
      </section>

      <section className="space-y-3">
        <h2 className="font-display text-2xl font-bold text-[#f2f4f8] flex items-center gap-2">
          <FileText className="h-5 w-5 text-[#00E5FF]" />
          <span>1. Beta Software Notice</span>
        </h2>
        <p className="text-[#9aa1b0]">
          RYDA is currently in closed beta testing. Features such as live group location, turn-by-turn navigation, and offline sync are actively being improved. By joining the beta, you understand that occasional bugs, UI changes, or service interruptions may occur.
        </p>
      </section>

      <section className="space-y-3">
        <h2 className="font-display text-2xl font-bold text-[#f2f4f8] flex items-center gap-2">
          <ShieldAlert className="h-5 w-5 text-[#FF6B35]" />
          <span>2. SOS &amp; Live Location Limitations</span>
        </h2>
        <p className="text-[#9aa1b0]">
          Club Ride live location and SOS alerts depend on your phone&apos;s GPS accuracy, battery state, and mobile cellular network coverage. <strong>RYDA is not a substitute for official emergency services (112 / 911).</strong> In an emergency, always contact local emergency responders directly.
        </p>
      </section>

      <section className="space-y-3">
        <h2 className="font-display text-2xl font-bold text-[#f2f4f8] flex items-center gap-2">
          <Users className="h-5 w-5 text-[#10B981]" />
          <span>3. Club Rides &amp; Community Conduct</span>
        </h2>
        <p className="text-[#9aa1b0]">
          You are solely responsible for your own riding behavior, speed, and safety during solo and group rides. Club leaders and organizers are not liable for the actions of individual riders. Misuse of SOS alerts, harassment, or attempting to disrupt the service may result in account suspension.
        </p>
      </section>

      <section className="space-y-3">
        <h2 className="font-display text-2xl font-bold text-[#f2f4f8]">
          4. Limitation of Liability
        </h2>
        <p className="text-[#9aa1b0]">
          To the fullest extent permitted by law, RYDA and its creators are not liable for any accidents, injuries, property damage, traffic violations, or data loss arising from the use or inability to use the app.
        </p>
        <p className="text-sm text-[#9aa1b0]">
          See also our{' '}
          <Link to="/privacy" className="text-[#FF6B35] underline underline-offset-4 hover:text-[#f2f4f8]">
            Privacy Policy &amp; Location Disclosure
          </Link>.
        </p>
      </section>
    </PageShell>
  )
}
