import { useState } from 'react'
import { Search, ArrowRight } from 'lucide-react'
import { Link } from 'react-router-dom'
import PageShell from '../components/PageShell'

const HELP_ITEMS = [
  {
    q: "Why can't I see my friends on the Club Ride map?",
    a: 'Make sure mobile data is ON, Location is set to "Allow all the time", and the Club Leader has tapped "Start Session". If you just joined or lost signal briefly, wait 5–10 seconds for the map to refresh automatically.',
  },
  {
    q: 'Why did my ride stop recording when I locked my screen?',
    a: 'Your phone’s battery saver likely put RYDA to sleep. Go to our 2-minute Beta Setup Guide (/beta), pick your phone brand (Samsung, Xiaomi, OnePlus, etc.), and set Battery to Unrestricted.',
  },
  {
    q: 'Why is the "Active Ride" notification still showing after the ride ended?',
    a: 'If you lost internet signal right when the leader ended the Club Ride, your phone may take up to 1 minute to sync and clear the notification. You can also tap "Finish My Ride" inside the ride screen anytime.',
  },
  {
    q: 'What is the difference between "Finish My Ride" and "End Club Ride"?',
    a: '"Finish My Ride" ends only your personal recording and saves it to your log. "End Club Ride" (Leader only) ends the entire group session for everyone.',
  },
  {
    q: 'How do we pause during a tea or fuel stop?',
    a: 'The Club Leader can tap "PAUSE" on the active map screen. Everyone sees a "RIDE PAUSED — PIT STOP" banner and live sharing pauses until the Leader taps "RESUME".',
  },
  {
    q: 'Does RYDA work in mountains or no-network areas?',
    a: 'Yes! Solo GPS recording saves straight to your phone with zero internet required. Once you are back in network range, your ride automatically syncs to your account.',
  },
]

export default function HelpPage() {
  const [query, setQuery] = useState('')
  const filtered = HELP_ITEMS.filter(
    (item) =>
      item.q.toLowerCase().includes(query.trim().toLowerCase()) ||
      item.a.toLowerCase().includes(query.trim().toLowerCase())
  )

  return (
    <PageShell
      title="Help Center & Rider FAQ"
      subtitle="Quick, plain-English answers to common questions during your rides."
    >
      <div className="relative">
        <Search className="h-4 w-4 text-[#9aa1b0] absolute left-4 top-1/2 -translate-y-1/2" />
        <input
          type="search"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search questions (e.g. battery, map, pause)..."
          className="w-full rounded-xl border border-[#2a2e39] bg-[#1A1D25] pl-11 pr-4 py-3 text-sm text-[#f2f4f8] placeholder-[#9aa1b0]/70 focus:border-[#FF6B35] focus:outline-none"
        />
      </div>

      <div className="space-y-3">
        {filtered.length === 0 ? (
          <p className="text-sm text-[#9aa1b0] py-6">
            No matching questions found. Try another keyword or{' '}
            <Link to="/feedback" className="text-[#FF6B35] underline underline-offset-4">
              send us a message
            </Link>.
          </p>
        ) : (
          filtered.map((item) => (
            <details
              key={item.q}
              className="rounded-2xl border border-[#2a2e39] bg-[#1A1D25] px-5 py-4"
            >
              <summary className="cursor-pointer font-semibold text-[#f2f4f8] text-[15px]">
                {item.q}
              </summary>
              <p className="mt-3 text-sm text-[#9aa1b0] leading-relaxed">
                {item.a}
              </p>
            </details>
          ))
        )}
      </div>

      <section className="rounded-2xl border border-[#2a2e39] bg-[#14171E] p-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h2 className="font-display text-xl font-bold text-[#f2f4f8]">
            Still stuck or need setup steps?
          </h2>
          <p className="text-sm text-[#9aa1b0] mt-1">
            Check the phone battery guide or report a bug in 30 seconds.
          </p>
        </div>
        <div className="flex flex-wrap gap-3">
          <Link
            to="/beta"
            className="inline-flex items-center gap-1.5 rounded-full border border-[#2a2e39] px-4 py-2.5 text-xs font-semibold uppercase tracking-wider text-[#f2f4f8] hover:border-[#FF6B35] transition-colors"
          >
            <span>Setup Guide</span>
            <ArrowRight className="h-3.5 w-3.5" />
          </Link>
          <Link to="/feedback" className="btn" style={{ padding: '10px 20px', fontSize: 12 }}>
            Report a Bug
          </Link>
        </div>
      </section>
    </PageShell>
  )
}
