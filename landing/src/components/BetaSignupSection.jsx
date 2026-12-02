
import { useRef, useState } from 'react'

const EMAIL_RE = /^[^@\s]+@[^@\s]+\.\w+$/

export default function BetaSignupSection() {
  const formContainerRef = useRef(null)

  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [city, setCity] = useState('')
  const [consent, setConsent] = useState(false)

  const [badFields, setBadFields] = useState({
    nm: false,
    em: false,
    ct: false,
  })

  const [submitting, setSubmitting] = useState(false)
  const [submitted, setSubmitted] = useState(false)
  const [spotsLeft, setSpotsLeft] = useState(37)
  const [consentMsg, setConsentMsg] = useState('')
  const [submitError, setSubmitError] = useState('')
  const [sparks, setSparks] = useState([])

  const handleSubmit = async (e) => {
    e.preventDefault()

    const nmOk = name.trim().length > 0
    const emOk = EMAIL_RE.test(email.trim())
    const ctOk = city.trim().length > 0

    setBadFields({
      nm: !nmOk,
      em: !emOk,
      ct: !ctOk,
    })

    if (!nmOk || !emOk || !ctOk) return

    if (!consent) {
      setConsentMsg('Please accept to continue')
      return
    }

    setConsentMsg('')
    setSubmitError('')
    setSubmitting(true)

    const payload = {
      name: name.trim(),
      email: email.trim(),
      city: city.trim(),
    }

    const API_BASE = (import.meta.env.VITE_API_URL || '').replace(/\/$/, '')
    const endpoint = API_BASE.includes('script.google.com') ? API_BASE : '/api/beta-signup'

    try {
      const response = await fetch(endpoint, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
      })

      const result = await response.json().catch(() => ({}))

      const isSuccess = response.ok && (result.success === true || result.result === 'success' || result.status === 'success')

      if (!isSuccess) {
        throw new Error(
          result.error || result.message || 'Unable to submit your signup. Please try again.'
        )
      }

      setSubmitted(true)
      setSpotsLeft((prev) => Math.max(1, prev - 1))

      const generatedSparks = Array.from({ length: 30 }).map((_, idx) => ({
        id: idx,
        x: `${(Math.random() - 0.5) * 400}px`,
        y: `${(Math.random() - 0.5) * 300}px`,
      }))

      setSparks(generatedSparks)
      setTimeout(() => setSparks([]), 1000)

    } catch (error) {
      setSubmitError(
        error.message || 'Something went wrong. Please try again.'
      )
    } finally {
      setSubmitting(false)
    }
  }

  const waHref =
    'https://wa.me/?text=' +
    encodeURIComponent(
      'I just joined the RYDA beta, the motorcycle ride tracker that works offline. Join me!'
    )

  return (
    <section className="ryda-section beta" id="beta">
      <div className="w">
        <div style={{ textAlign: 'center' }} className="rv">
          <div
            style={{ marginBottom: '1rem' }}
            className="inline-flex items-center gap-2 rounded-full border border-[#FF6B35]/40 bg-[#FF6B35]/15 px-3.5 py-1.5 font-mono text-xs font-bold text-[#FF6B35]"
          >
            <span>⚡ LIMITED LAUNCH: ACCEPTING ONLY 100 BETA TESTERS</span>
            <span className="rounded-md bg-[#FF6B35] px-2 py-0.5 text-[10px] text-[#0B0E14]">
              {spotsLeft} SPOTS LEFT
            </span>
          </div>

          <h2>
            You’re on the <b>grid</b>?
          </h2>

          <p className="sub" style={{ margin: 'auto' }}>
            Accepting only 100 Android riders for initial launch. First come,
            first served.
          </p>
        </div>

        <div className="form-box rv" id="form" ref={formContainerRef}>
          {!submitted ? (
            <form id="f" onSubmit={handleSubmit} noValidate>
              <label className="field-lbl" htmlFor="nm">
                Name
              </label>
              <input
                type="text"
                id="nm"
                autoComplete="name"
                className={badFields.nm ? 'bad' : ''}
                value={name}
                onChange={(e) => {
                  setName(e.target.value)
                  if (badFields.nm) {
                    setBadFields((p) => ({ ...p, nm: false }))
                  }
                }}
              />

              <label className="field-lbl" htmlFor="em">
                Email
              </label>
              <input
                type="email"
                id="em"
                autoComplete="email"
                className={badFields.em ? 'bad' : ''}
                value={email}
                onChange={(e) => {
                  setEmail(e.target.value)
                  if (badFields.em) {
                    setBadFields((p) => ({ ...p, em: false }))
                  }
                }}
              />

              <label className="field-lbl" htmlFor="ct">
                City
              </label>
              <input
                type="text"
                id="ct"
                autoComplete="address-level2"
                className={badFields.ct ? 'bad' : ''}
                value={city}
                onChange={(e) => {
                  setCity(e.target.value)
                  if (badFields.ct) {
                    setBadFields((p) => ({ ...p, ct: false }))
                  }
                }}
              />

              <label className="ck">
                <input
                  type="checkbox"
                  id="cs"
                  checked={consent}
                  onChange={(e) => {
                    setConsent(e.target.checked)
                    if (e.target.checked) setConsentMsg('')
                  }}
                />{' '}
                I agree to beta communications and the privacy policy.
              </label>

              {consentMsg && (
                <p style={{ color: '#ef4444', fontSize: 12, marginTop: 8 }}>
                  {consentMsg}
                </p>
              )}

              {submitError && (
                <p
                  role="alert"
                  style={{ color: '#ef4444', fontSize: 13, marginTop: 8 }}
                >
                  {submitError}
                </p>
              )}

              <div className="form-row">
                <button
                  type="submit"
                  className="btn"
                  id="sub"
                  disabled={submitting}
                >
                  {submitting ? 'Revving…' : 'Join the Beta'}
                </button>
              </div>
            </form>
          ) : (
            <div className="ok" id="ok">
              <h3>You’re on the grid</h3>
              <p style={{ color: 'var(--m)' }}>
                Watch your inbox for your beta invite. Bring a riding buddy.
              </p>
              <a
                className="btn"
                id="wa"
                href={waHref}
                target="_blank"
                rel="noopener noreferrer"
              >
                Share on WhatsApp
              </a>
            </div>
          )}

          {/* Spark particle burst */}
          {sparks.map((sp) => (
            <i
              key={sp.id}
              className="spark"
              style={{
                left: '50%',
                top: '30%',
                '--x': sp.x,
                '--y': sp.y,
              }}
            />
          ))}

          <div className="left">
            ● <span id="spots">{spotsLeft}</span> / 100 beta spots left
          </div>
        </div>
      </div>
    </section>
  )
}
