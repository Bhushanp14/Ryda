# RYDA V1 Product Scope

## 1. Overview & Scope Freeze Notice
**Status:** FROZEN  
**Target Release:** RYDA V1.0.0  
**Effective Date:** Finalized Pre-Launch  

> [!IMPORTANT]
> The V1 feature scope is strictly frozen. No new feature requests, architectural changes, or scope creep are permitted prior to the V1 public release. Any additional feature proposals must be deferred to the V1.1+ Post-Launch Roadmap.

---

## 2. Features Included in V1

### Core Telemetry & Ride Tracking
- **Solo Ride Recording:** Background location tracking with `RideTrackingService` (Foreground Service with Partial WakeLock).
- **GPS Filtering & Metrics:** Real-time distance, elapsed time, moving time, current/average/max speed, altitude, and elevation gain calculation.
- **Offline Outbox & Auto-Sync:** Outbox pattern (`sync_outbox` table) storing un-synced rides and telemetry, auto-synced via `RideUploadWorker` (WorkManager) upon network restoration.
- **Ride History & Telemetry Charts:** Speed-over-time, elevation profile, and distance split charts with map polyline rendering.

### Club Operations & Group Rides
- **Club Management:** Club creation, public/private club discovery, join requests, member management, and role-based permissions (Leader, Admin, Member).
- **Club Invitation System:** Deep-link invite parser (`https://api.ryda.bhushanparab.com/api/v1/clubs/invite/<code >`).
- **Club Ride Sessions:** 
  - Scheduled and instant club ride creation with routes and waypoints.
  - Member RSVP, attendance marking, roster verification, and readiness toggling.
  - Live rider location streaming via WebSockets (`LiveLocationService` & `ClubRideWebSocketClient`).
  - Active ride broadcast map with participant position markers, speed, and heading vectors.
  - Emergency SOS alert broadcasting to all connected session participants.

### Garage & Motorcycle Management
- **Motorcycle Registry:** Primary/secondary bike management, odometer tracking, vehicle photo uploading, and model details.
- **Bike-Specific Stats:** Total distance, ride count, and average speed aggregated per motorcycle.

### Community & Social Experience
- **Community Feed:** Public ride post creation, photo uploads, telemetry snippet embedding, post liking, and comments.
- **Rider Profiles & Achievements:** Public profiles, bio, avatar, riding tags (e.g., *Speed Demon*, *Night Rider*), and gamified achievement unlocks.

### Ride Share Studio
- **Custom Graphic Generator:** Customizable ride summary graphics with elevation profiles, route polylines, and metrics.
- **Multi-Format Export:** High-resolution PNG and vector SVG export (`RideShareRenderer`, `SvgExporter`) for external social sharing.

---

## 3. Explicitly Excluded Features (Out of V1 Scope)

The following features were evaluated and deliberately excluded from V1:
- ❌ **Turn-by-Turn Voice Navigation:** Out of scope for V1; map view provides route guidance lines without spoken turn directions.
- ❌ **Crash / Fall Detection:** Automatic accelerometer-based crash detection is deferred to V1.2.
- ❌ **In-App Direct Messaging (1-on-1):** Communication is limited to Club Ride WS broadcasts and Community Post comments.
- ❌ **iOS App Support:** V1 is an Android-exclusive release.
- ❌ **Bluetooth Intercom Hardware Integration:** Integration with Cardo/Sena headsets via custom BLE protocol is deferred.
- ❌ **Live Video Streaming:** Video broadcasting during club rides is excluded.
- ❌ **Monetization & In-App Purchases:** No paid tiers or subscriptions in V1; full feature access is free.

---

## 4. Feature Freeze Summary Matrix

| Feature Module | V1 In-Scope | Deferred / V1.1+ |
| :--- | :---: | :---: |
| Solo Ride Recording & Local DB | ✅ | |
| Auto-Sync Outbox Worker | ✅ | |
| Club Creation & Deep Link Invites | ✅ | |
| Club Ride WebSocket Live Location | ✅ | |
| Emergency SOS Alert Broadcast | ✅ | |
| Ride Share Studio (PNG/SVG Export) | ✅ | |
| Garage Odometer Tracking | ✅ | |
| Voice Navigation Guidance | | ❌ Deferred |
| Automatic Crash Detection | | ❌ Deferred |
| Direct 1-on-1 Chat | | ❌ Deferred |
