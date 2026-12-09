import { useState } from 'react'
import { X, Shield, FileText, Cookie, Trash2, DollarSign } from 'lucide-react'

export default function LegalModal({ initialTab = 'privacy', onClose }) {
  const [tab, setTab] = useState(initialTab)

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-4 backdrop-blur-sm">
      <div className="relative w-full max-w-2xl max-h-[85vh] overflow-y-auto rounded-[20px] border border-[#252830] bg-[#12151B] p-6 text-[#F5F5F5] shadow-2xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b border-[#252830] pb-4">
          <div className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-[8px] bg-[#FF6B35] font-display font-extrabold text-[#0B0E14]">
              R
            </div>
            <div>
              <h3 className="font-display text-lg font-extrabold text-[#F5F5F5]">RYDA Legal Portal</h3>
              <p className="text-[10px] text-[#9A9DA5]">Compliance &amp; Policy Center (V1.2)</p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="rounded-full bg-[#1F2229] p-2 text-[#9A9DA5] hover:text-white"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {/* Tabs */}
        <div className="mt-4 flex gap-2 overflow-x-auto border-b border-[#252830] pb-2 text-xs font-semibold">
          {[
            { id: 'privacy', label: 'Privacy Policy', icon: Shield },
            { id: 'terms', label: 'Terms & Conditions', icon: FileText },
            { id: 'cookies', label: 'Cookie Policy', icon: Cookie },
            { id: 'deletion', label: 'Account Deletion', icon: Trash2 },
            { id: 'refund', label: 'Refund Policy', icon: DollarSign },
          ].map((t) => {
            const IconComponent = t.icon
            return (
              <button
                key={t.id}
                type="button"
                onClick={() => setTab(t.id)}
                className={`flex shrink-0 items-center gap-1.5 rounded-lg px-3 py-1.5 transition ${
                  tab === t.id
                    ? 'bg-[#FF6B35] text-[#0B0E14] font-bold'
                    : 'bg-[#181B20] text-[#9A9DA5] hover:text-white'
                }`}
              >
                <IconComponent className="h-3.5 w-3.5" />
                <span>{t.label}</span>
              </button>
            )
          })}
        </div>

        {/* Content Body */}
        <div className="mt-6 space-y-4 text-xs leading-relaxed text-[#A0A8B6]">
          {tab === 'privacy' && (
            <>
              <h4 className="text-sm font-bold text-[#F5F5F5]">1. Privacy Policy (Effective Date: V1.2)</h4>
              <p>
                RYDA (&ldquo;we&rdquo;, &ldquo;our&rdquo;, or &ldquo;us&rdquo;) is committed to protecting your privacy. This Privacy Policy explains how we collect, use, disclose, and safeguard your information when you use our Android mobile application and website.
              </p>
              <h5 className="font-bold text-[#F5F5F5]">Information We Collect</h5>
              <ul className="list-disc pl-4 space-y-1">
                <li><strong>Account Information:</strong> Email address and authentication subject identifiers (Google OAuth sub IDs) required for account login and recovery.</li>
                <li><strong>Rider Profile:</strong> User-created display name, optional profile picture, and optional bio/city.</li>
                <li><strong>Ride Telemetry:</strong> GPS coordinates, latitude/longitude, altitudes, timestamps, speeds, and route polylines recorded during offline motorcycle rides.</li>
                <li><strong>Digital Garage:</strong> Motorcycle details (brand, model, year, engine CC) optionally added by you.</li>
                <li><strong>Consent Records:</strong> Versioned acceptance of Terms &amp; Conditions, Privacy Notice, and marketing preferences.</li>
              </ul>
              <h5 className="font-bold text-[#F5F5F5]">Data Storage &amp; Offline Processing</h5>
              <p>
                RYDA is an offline-first application. All ride telemetry and GPS coordinates are stored locally on your device in a secure SQLite database. When online, telemetry is synchronized with our secure Django backend.
              </p>
              <h5 className="font-bold text-[#F5F5F5]">Third-Party Services</h5>
              <p>
                We use Google Maps / Navigation SDK for route rendering, Google OAuth for authentication, and Vercel/Google Sheets for closed beta registrations. We do not sell personal data or use third-party ad-tracking SDKs.
              </p>
            </>
          )}

          {tab === 'terms' && (
            <>
              <h4 className="text-sm font-bold text-[#F5F5F5]">2. Terms &amp; Conditions (Version 1.2)</h4>
              <p>
                By downloading, installing, or using the RYDA application, you agree to be bound by these Terms &amp; Conditions. If you do not agree, do not use RYDA.
              </p>
              <h5 className="font-bold text-[#F5F5F5]">18+ Eligibility</h5>
              <p>
                RYDA is strictly intended for riders aged 18 and older. By completing onboarding, you explicitly confirm that you are at least 18 years of age.
              </p>
              <h5 className="font-bold text-[#F5F5F5]">Ride Tracking &amp; Road Safety</h5>
              <p>
                RYDA is a ride-logging tool. Always prioritize road safety, obey local traffic laws, and never interact with your mobile device while operating a motorcycle. GPS accuracy may vary due to atmospheric conditions, device hardware, or battery optimization settings.
              </p>
              <h5 className="font-bold text-[#F5F5F5]">User-Generated Content</h5>
              <p>
                You retain full ownership of photos and community posts you upload. You grant RYDA a limited license to store and display your content strictly to operate the service.
              </p>
            </>
          )}

          {tab === 'cookies' && (
            <>
              <h4 className="text-sm font-bold text-[#F5F5F5]">3. Cookie &amp; Tracking Policy</h4>
              <p>
                RYDA’s website and application use strictly necessary local storage and tokens (such as browser LocalStorage and Android DataStore) solely for maintaining your authenticated session and offline sync queue state.
              </p>
              <p>
                We do not use advertising cookies, third-party analytics trackers, session replays, or keystroke loggers.
              </p>
            </>
          )}

          {tab === 'deletion' && (
            <>
              <h4 className="text-sm font-bold text-[#F5F5F5]">4. Account Deletion Instructions</h4>
              <p>
                You have the right to permanently delete your RYDA account and all associated telemetry records at any time.
              </p>
              <h5 className="font-bold text-[#F5F5F5]">In-App Deletion (Fastest)</h5>
              <p>
                Open the RYDA app ➔ Navigate to <strong>Profile &amp; Settings ➔ Preferences &amp; Security ➔ Delete Account &amp; Purge Data</strong>. Deletion is immediate and irreversible.
              </p>
              <h5 className="font-bold text-[#F5F5F5]">Web Deletion Request</h5>
              <p>
                You may also request account and data removal by submitting your registered username or email through our automated web portal. All personal telemetry, motorcycles, and profile records will be permanently purged in accordance with DPDP and GDPR guidelines.
              </p>
            </>
          )}

          {tab === 'refund' && (
            <>
              <h4 className="text-sm font-bold text-[#F5F5F5]">5. Refund &amp; Subscription Policy</h4>
              <p>
                RYDA V1.2 is currently operating as a **Free Closed Beta** for accepted testers. There are no paid features, in-app purchases, or subscription plans offered in this version.
              </p>
              <p>
                Consequently, no financial transactions or refund policies apply to V1.2 beta usage.
              </p>
            </>
          )}
        </div>

        {/* Footer */}
        <div className="mt-6 flex items-center justify-between border-t border-[#252830] pt-4 text-[10px] text-[#9A9DA5]">
          <span>RYDA Security &amp; Compliance V1.2</span>
          <button
            type="button"
            onClick={onClose}
            className="rounded-lg bg-[#FF6B35] px-4 py-1.5 font-bold text-[#0B0E14]"
          >
            Close Portal
          </button>
        </div>
      </div>
    </div>
  )
}
