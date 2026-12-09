import { useState } from 'react'
import LegalModal from './LegalModal'

export default function FaqAndFooter({ onReplayIgnition }) {
  const [activeLegalTab, setActiveLegalTab] = useState(null)

  return (
    <>
      <section className="ryda-section" id="faq">
        <div className="w" style={{ maxWidth: 760 }}>
          <h2 className="rv">FAQ</h2>
          <details>
            <summary>Android only for now?</summary>
            <p>Yes. RYDA is Android-first. iOS updates will follow.</p>
          </details>
          <details>
            <summary>Is it free?</summary>
            <p>The beta is free for accepted testers.</p>
          </details>
          <details>
            <summary>Does it drain the battery?</summary>
            <p>
              Tracking runs as an efficient foreground service, so it keeps recording while the screen is locked.
            </p>
          </details>
          <details>
            <summary>Do I need a Google account?</summary>
            <p>
              Yes, the Google account you use on the Play Store, so we can grant beta access.
            </p>
          </details>
          <details>
            <summary>When does the beta start?</summary>
            <p>Invites roll out in waves. Sign up and we’ll email you.</p>
          </details>
          <details>
            <summary>Is iOS planned?</summary>
            <p>It’s on our radar. Join the beta and we’ll keep you posted.</p>
          </details>
        </div>
      </section>

      <footer className="ryda-footer">
        <div className="w">
          <div className="logo" style={{ justifyContent: 'center' }}>
            RYDA
          </div>
          <p>Ride off-grid. Stay on record.</p>
          <a className="btn" href="#beta">
            Join the Beta
          </a>
          <p style={{ marginTop: 24, display: 'flex', flexWrap: 'wrap', justifyContent: 'center', gap: '8px' }}>
            <button type="button" onClick={() => setActiveLegalTab('privacy')} className="legal-link">Privacy Policy</button>
            ·
            <button type="button" onClick={() => setActiveLegalTab('terms')} className="legal-link">Terms</button>
            ·
            <button type="button" onClick={() => setActiveLegalTab('cookies')} className="legal-link">Cookies</button>
            ·
            <button type="button" onClick={() => setActiveLegalTab('deletion')} className="legal-link">Account Deletion</button>
            ·
            <button type="button" onClick={() => setActiveLegalTab('refund')} className="legal-link">Refund Policy</button>
            ·
            <button
              type="button"
              onClick={onReplayIgnition}
              style={{
                background: 'none',
                border: 0,
                color: 'var(--o)',
                font: 'inherit',
                cursor: 'pointer',
                padding: 0,
              }}
            >
              Replay Ignition
            </button>
          </p>
        </div>
      </footer>

      {activeLegalTab && (
        <LegalModal initialTab={activeLegalTab} onClose={() => setActiveLegalTab(null)} />
      )}
    </>
  )
}
