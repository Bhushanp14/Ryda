import { useState } from 'react'
import { Send, CheckCircle2, AlertCircle } from 'lucide-react'
import PageShell from '../components/PageShell'

const CATEGORIES = [
  'Location / Map Issue',
  'Turn-by-Turn Navigation',
  'App Crash / Freeze',
  'Battery / Notification',
  'Idea / Suggestion',
]

function getInitialQueryParams() {
  if (typeof window === 'undefined') return { version: '', device: '' }
  const params = new URLSearchParams(window.location.search)
  return {
    version: params.get('version') || '',
    device: params.get('device') || '',
  }
}

export default function FeedbackPage() {
  const initial = getInitialQueryParams()
  const [category, setCategory] = useState(CATEGORIES[0])
  const [whatTried, setWhatTried] = useState('')
  const [whatHappened, setWhatHappened] = useState('')
  const [deviceModel, setDeviceModel] = useState(initial.device)
  const [contact, setContact] = useState('')
  const [status, setStatus] = useState('idle') // idle | submitting | success | error
  const [errorMsg, setErrorMsg] = useState('')

  async function handleSubmit(e) {
    e.preventDefault()
    if (!whatTried.trim() || !whatHappened.trim()) {
      setStatus('error')
      setErrorMsg('Please fill in what you were trying to do and what happened.')
      return
    }

    setStatus('submitting')
    setErrorMsg('')

    try {
      const res = await fetch('/api/feedback', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          category,
          whatTried: whatTried.trim(),
          whatHappened: whatHappened.trim(),
          deviceModel: deviceModel.trim(),
          contact: contact.trim(),
          appVersion: initial.version,
        }),
      })
      const data = await res.json().catch(() => ({}))
      if (!res.ok || data.success === false) {
        throw new Error(data.error || 'Could not send report. Please try again.')
      }
      setStatus('success')
      setWhatTried('')
      setWhatHappened('')
    } catch (err) {
      setStatus('error')
      setErrorMsg(err.message || 'Network error. Please try again.')
    }
  }

  return (
    <PageShell
      title="Beta Feedback & Bug Report"
      subtitle="Spotted something weird on a ride? Tell us in plain words—no technical details needed."
    >
      {status === 'success' ? (
        <div className="rounded-2xl border border-[#10B981]/40 bg-[#1A1D25] p-8 text-center space-y-4">
          <CheckCircle2 className="h-10 w-10 text-[#10B981] mx-auto" />
          <h2 className="font-display text-2xl font-bold text-[#f2f4f8]">
            Thanks! Report Received
          </h2>
          <p className="text-sm text-[#9aa1b0] max-w-md mx-auto">
            Our team will review this before the next beta update. Ride safe!
          </p>
          <button
            type="button"
            onClick={() => setStatus('idle')}
            className="btn"
            style={{ padding: '12px 24px', fontSize: 13 }}
          >
            Send Another Report
          </button>
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="space-y-6 rounded-2xl border border-[#2a2e39] bg-[#1A1D25] p-6 sm:p-8">
          <div>
            <label className="block text-sm font-semibold text-[#f2f4f8] mb-3">
              What is this about?
            </label>
            <div className="flex flex-wrap gap-2">
              {CATEGORIES.map((cat) => {
                const active = category === cat
                return (
                  <button
                    key={cat}
                    type="button"
                    onClick={() => setCategory(cat)}
                    className={`rounded-full px-3.5 py-2 text-xs font-semibold transition-colors cursor-pointer ${
                      active
                        ? 'bg-[#FF6B35] text-[#0D0F14]'
                        : 'bg-[#0D0F14] text-[#9aa1b0] border border-[#2a2e39] hover:text-[#f2f4f8]'
                    }`}
                  >
                    {cat}
                  </button>
                )
              })}
            </div>
          </div>

          <div>
            <label htmlFor="what-tried" className="block text-sm font-semibold text-[#f2f4f8] mb-2">
              What were you trying to do? *
            </label>
            <input
              id="what-tried"
              type="text"
              value={whatTried}
              onChange={(e) => setWhatTried(e.target.value)}
              placeholder="e.g. Joined a Club Ride and started navigation"
              className="w-full rounded-xl border border-[#2a2e39] bg-[#0D0F14] px-4 py-3 text-sm text-[#f2f4f8] placeholder-[#9aa1b0]/60 focus:border-[#FF6B35] focus:outline-none"
              required
            />
          </div>

          <div>
            <label htmlFor="what-happened" className="block text-sm font-semibold text-[#f2f4f8] mb-2">
              What happened instead? *
            </label>
            <textarea
              id="what-happened"
              rows={4}
              value={whatHappened}
              onChange={(e) => setWhatHappened(e.target.value)}
              placeholder="e.g. I couldn't see my friend's dot on the map after locking my screen"
              className="w-full rounded-xl border border-[#2a2e39] bg-[#0D0F14] px-4 py-3 text-sm text-[#f2f4f8] placeholder-[#9aa1b0]/60 focus:border-[#FF6B35] focus:outline-none"
              required
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label htmlFor="device-model" className="block text-sm font-semibold text-[#f2f4f8] mb-2">
                Phone Model (optional)
              </label>
              <input
                id="device-model"
                type="text"
                value={deviceModel}
                onChange={(e) => setDeviceModel(e.target.value)}
                placeholder="e.g. Samsung A54, OnePlus 11R"
                className="w-full rounded-xl border border-[#2a2e39] bg-[#0D0F14] px-4 py-3 text-sm text-[#f2f4f8] placeholder-[#9aa1b0]/60 focus:border-[#FF6B35] focus:outline-none"
              />
            </div>

            <div>
              <label htmlFor="contact" className="block text-sm font-semibold text-[#f2f4f8] mb-2">
                Email or WhatsApp (optional)
              </label>
              <input
                id="contact"
                type="text"
                value={contact}
                onChange={(e) => setContact(e.target.value)}
                placeholder="So we can follow up if needed"
                className="w-full rounded-xl border border-[#2a2e39] bg-[#0D0F14] px-4 py-3 text-sm text-[#f2f4f8] placeholder-[#9aa1b0]/60 focus:border-[#FF6B35] focus:outline-none"
              />
            </div>
          </div>

          {status === 'error' && (
            <div className="flex items-center gap-2 rounded-xl border border-[#ef4444]/40 bg-[#ef4444]/10 px-4 py-3 text-sm text-[#fca5a5]">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{errorMsg}</span>
            </div>
          )}

          <button
            type="submit"
            disabled={status === 'submitting'}
            className="btn inline-flex items-center gap-2 disabled:opacity-60"
          >
            <Send className="h-4 w-4" />
            <span>{status === 'submitting' ? 'Sending...' : 'Submit Feedback'}</span>
          </button>
        </form>
      )}
    </PageShell>
  )
}
