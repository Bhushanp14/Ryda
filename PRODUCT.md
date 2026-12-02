# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Stack

React 19, Vite 6, Tailwind CSS v4 (`@tailwindcss/vite`), and `lucide-react` in `landing/`, backed by Django REST Framework (`POST /api/v1/beta-signup/`, `GET /api/v1/beta-signup/`) in `backend/`.

## Users

Motorcycle riders in India (solo tourers, weekend canyon/ghat riders, daily commuters, and riding club organizers/participants) running Android 10+ phones who want reliable ride telemetry, group ride coordination, and clean ride graphics to share.

## Product Purpose

Showcase the RYDA Android platform and convert visiting riders into Wave 1 Android Closed Beta testers by letting them inspect RYDA's core workflows (offline GPS recording, `TWO_WHEELER` Club Rides, Digital Garage, and Ride Share Studio) and submit their Google Play email to receive a `RYDA-B1-XXXX` Beta Pass.

## Positioning

A motorcycle-first, offline-first ride-tracking and rider-community platform built for real Indian highways, ghats, and club runs—never repurposed from a running or cycling app, and keeping every ride private by default until the rider chooses to share.

## Operating Context

- Riders frequently ride through zero-signal ghats, hills, and highways with the phone locked in a pocket or tank bag, or mounted alongside external navigation apps.
- Club Rides coordinate multi-rider dawn runs and rallies with pitstops, live group tracking, glove-friendly navigation audio controls (`Sound On`, `Alerts Only`, `Muted`), SOS alerts, and safe individual/session finish handling.
- Post-ride sharing targets Instagram Stories, WhatsApp groups, and ride photos, requiring alpha-transparent PNG stickers and clean vector SVG route graphics rather than opaque map cards.
- Closed Beta onboarding sends Google Play tester opt-in invites via the rider's Google Play email stored in Django (`BetaSignup`).

## Capabilities and Constraints

- **Offline-First Recording Engine:** Android foreground GPS tracking service (`RideTrackingService`) captures coordinates, speed, altitude, and moving time locally in Room/SQLite without mobile data, syncing in idempotent batches (`WorkManager`) once online.
- **Motorcycle-Only Club Navigation:** Uses Google Routes API `travelMode: TWO_WHEELER` with zero silent fallback to car or bicycle routing, supporting waypoints/pitstops and safe disconnected-rider finalization.
- **Ride Share Studio:** 5 layout templates (`Hero Distance`, `Horizontal Banner`, `Minimalist Story`, `Split Panel`, `Classic Card`), color themes, genuine `ARGB_8888` transparent PNG gallery save, pure vector SVG export, and `Map (Plain Roads)` card mode.
- **Digital Garage & Achievements:** Multi-motorcycle garage (make, model, variant, engine cc, nickname, default bike), 43+ collectible SVG badges, personal records, and riding identity tags.
- **Backend Beta API:** Live registration via `POST /api/v1/beta-signup/` (idempotent by lowercased email, returning a unique `RYDA-B1-XXXX` pass ID) and `GET /api/v1/beta-signup/` cohort count; iOS is explicitly post-V1.
- **Web Startup Experience:** Landing page reproduces RYDA's Android `RiderLoadingScreen` 2.0s Tachometer Rev-Sweep startup animation (0 → 12,000 RPM → redline shift lights → odometer `00000 → 88888 → 00000 KM` → 1,200 RPM idle `"READY TO RIDE"`), played once per browser session with a Replay Ignition control, Skip button, and `prefers-reduced-motion` support.

## Brand Commitments

- Brand name: **RYDA**
- App icon asset: `BrandInfo/RYDA_App_Icon.png` (`landing/public/ryda-icon.png`)
- Authentic badge assets: `Badges and achievements/*.svg` (`landing/public/badges/*.svg`)
- Startup animation parity: `RiderLoadingScreen.kt` (Tachometer Rev-Sweep 0→12,000→1,200 RPM, 5 shift lights, odometer self-test, `"READY TO RIDE"` telemetry status)
- Privacy commitment: rides are private by default; beta signups expose only total count publicly, never emails or personal details.

## Evidence on Hand

- App icon (`landing/public/ryda-icon.png`) and 5 vector achievement badges (`landing/public/badges/*.svg`).
- Live Django beta signup endpoint (`backend/apps/accounts/views.py`, `models.py`, `tests.py` — 5/5 tests passing).
- Android V1 & V1.1 source implementation (`android-v1/`) including `RiderLoadingScreen.kt`, `RideShareRenderer.kt`, `SvgExporter.kt`, `ClubRideActiveScreen.kt`.
- No external user testimonials, download counts, or press quotes exist yet; all demonstrated ride figures on the page are illustrative sample rides and must remain clearly framed as example telemetry rather than real user records.

## Product Principles

1. Reliability over bloat: GPS integrity, offline safety, and low-distraction controls lead every message.
2. Motorcycle specificity: speak to two wheels, ghats, pitstops, bikes, and helmet audio—never generic fitness copy.
3. Privacy by default: never claim public tracking by default or fabricate social metrics.
4. Honest beta framing: clearly present Android 10+ Wave 1 Closed Beta scope and Play Store email opt-in flow.

## Accessibility & Inclusion

- Target WCAG AA contrast (`>= 4.5:1` for body/placeholder text, `>= 3:1` for large text) and keyboard accessibility across navigation, interactive demos, accordion controls, and the beta signup form.
- Respect `prefers-reduced-motion` by replacing the 2.0s rev-sweep splash motion with an immediate settled ready state (or instant dismissal) without blocking interaction.
