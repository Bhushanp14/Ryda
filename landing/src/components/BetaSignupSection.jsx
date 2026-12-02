import { useCallback, useEffect, useRef, useState } from 'react'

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

  const [stats, setStats] = useState(null)
  const [statsLoading, setStatsLoading] = useState(true)
  const [statsError, setStatsError] = useState('')

  const [submitting, setSubmitting] = useState(false)
  const [submitted, setSubmitted] = useState(false)
  const [consentMsg, setConsentMsg] = useState('')
  const [submitError, setSubmitError] = useState('')
  const [sparks, setSparks] = useState([])

  const applyServerStats = useCallback((payload) => {
    if (!payload || typeof payload.registeredCount !== 'number') return false
    const capacity =
      typeof payload.capacity === 'number' && payload.capacity > 0
        ? payload.capacity
        : 100
    const registeredCount = Math.max(0, Math.floor(payload.registeredCount))
    const isFull = Boolean(payload.isFull) || registeredCount >= capacity
    const remainingSpots = isFull ? 0 : Math.max(0, capacity - registeredCount)

    setStats({
      registeredCount,
      capacity,
      remainingSpots,
      isFull,
    })
    return true
  }, [])

  const fetchBetaStats = useCallback(async () => {
    setStatsLoading(true)
    setStatsError('')
    try {
      const response = await fetch('/api/beta-stats', {
        method: 'GET',
        cache: 'no-store',
      })
      const result = await response.json().catch(() => ({}))
      if (!response.ok || !result.success || !applyServerStats(result)) {
        throw new Error(result.error || 'Unable to load live spot count.')
      }
    } catch (err) {
      setStatsError(err.message || 'Unable to load live spot count.')
    } finally {
      setStatsLoading(false)
    }
  }, [applyServerStats])

  useEffect(() => {
    fetchBetaStats()
  }, [fetchBetaStats])

  const isFull = Boolean(stats?.isFull)

  const handleSubmit = async (e) => {
    e.preventDefault()

    if (isFull) return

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

    try {
      const response = await fetch('/api/beta-signup', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
      })

      const result = await response.json().catch(() => ({}))

      if (result.code === 'FULL' || result.status === 'full') {
        if (!applyServerStats(result)) {
          setStats({
            registeredCount: 100,
            capacity: 100,
            remainingSpots: 0,
            isFull: true,
          })
        }
        return
      }

      if (result.code === 'DUPLICATE_EMAIL' || result.status === 'duplicate') {
        applyServerStats(result)
        setSubmitError(
          result.error || 'This email is already registered on the RYDA beta list.'
        )
        return
      }

      const isSuccess =
        response.ok &&
        (result.success === true ||
          result.result === 'success' ||
          result.status === 'success')

      if (!isSuccess) {
        throw new Error(
          result.error ||
            result.message ||
            'Unable to submit your signup. Please try again.'
        )
      }

      if (!applyServerStats(result)) {
        fetchBetaStats()
      }

      setSubmitted(true)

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

  const badgeStatusText = statsLoading && !stats
    ? 'CHECKING SPOTS…'
    : stats
      ? isFull
        ? 'REGISTRATION CLOSED'
        : `${stats.remainingSpots} SPOTS LEFT`
      : '100 SPOTS CAP'

  return (
    <section className="ryda-section beta" id="beta">
      <div className="w">
        <div style={{ textAlign: 'center' }} className="rv">
          <div
            style={{ marginBottom: '1rem' }}
            className="inline-flex flex-wrap items-center justify-center gap-2 rounded-full border border-[#FF6B35]/40 bg-[#FF6B35]/15 px-3.5 py-1.5 font-mono text-xs font-bold text-[#FF6B35]"
          >
            <span>⚡ LIMITED LAUNCH: ACCEPTING ONLY 100 BETA TESTERS</span>
            <span
              data-testid="beta-badge-status"
              className="rounded-md bg-[#FF6B35] px-2 py-0.5 text-[10px] text-[#0B0E14]"
            >
              {badgeStatusText}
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
          {submitted ? (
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
          ) : isFull ? (
            <div className="ok" id="beta-closed" data-testid="beta-closed">
              <h3 style={{ fontSize: 40, marginBottom: 14 }}>
                We’re currently full!
              </h3>
              <p style={{ color: 'var(--t)', marginBottom: 10 }}>
                We’ve reached our initial 100 beta tester limit.
              </p>
              <p style={{ color: 'var(--m)', marginBottom: 10 }}>
                Thank you for your interest in RYDA!
              </p>
              <p style={{ color: 'var(--m)', marginBottom: 14 }}>
                We’ll contact you by email as soon as more beta testing slots
                become available.
              </p>
              <p style={{ color: 'var(--o)', fontWeight: 600 }}>
                Keep riding. We’ll see you on the road!
              </p>
            </div>
          ) : (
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
                  if (submitError) setSubmitError('')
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
                  data-testid="beta-submit-error"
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
                  disabled={submitting || (statsLoading && !stats)}
                >
                  {submitting
                    ? 'Revving…'
                    : statsLoading && !stats
                      ? 'Checking spots…'
                      : 'Join the Beta'}
                </button>
              </div>
            </form>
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

          <div className="left font-mono text-xs" data-testid="beta-live-counter">
            {statsLoading && !stats ? (
              <span>● Checking live registration spots…</span>
            ) : stats ? (
              isFull ? (
                <span style={{ color: 'var(--o)' }}>
                  ● {stats.registeredCount} / {stats.capacity} REGISTERED ·
                  REGISTRATION CLOSED
                </span>
              ) : (
                <span>
                  ● {stats.registeredCount} / {stats.capacity} REGISTERED ·{' '}
                  <strong style={{ color: 'var(--o)' }}>
                    {stats.remainingSpots} SPOTS LEFT
                  </strong>
                </span>
              )
            ) : (
              <span>
                ● {statsError || 'Live spot count unavailable'}{' '}
                <button
                  type="button"
                  onClick={fetchBetaStats}
                  style={{
                    color: 'var(--o)',
                    textDecoration: 'underline',
                    background: 'none',
                    border: 0,
                    cursor: 'pointer',
                    font: 'inherit',
                  }}
                >
                  Retry
                </button>
              </span>
            )}
          </div>
        </div>
      </div>
    </section>
  )
}
