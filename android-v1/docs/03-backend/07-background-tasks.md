# Backend Background Tasks & Push Notifications

## 1. Asynchronous Task Worker Architecture
Background processing, notification dispatch, and scheduled telemetry cleanups are executed using **Celery** backed by **Redis** (or Django Systemd async background workers).

---

## 2. Background Tasks Inventory

### 1. `send_fcm_notification_task`
- **Trigger:** Event creation, Club Ride phase transitions (`START`, `COMPLETE`), or Emergency SOS broadcasts.
- **Action:** Formats Firebase Admin SDK payload and dispatches push notifications to target device FCM tokens.

### 2. `process_ride_telemetry_analytics`
- **Trigger:** When a ride status transitions to `COMPLETED`.
- **Action:** Computes aggregated statistics (moving vs elapsed time, elevation gains, top speed verification, split times) and updates motorcycle total odometers.

### 3. `cleanup_stale_ws_sessions`
- **Trigger:** Periodic cron job (runs every hour).
- **Action:** Identifies `ClubRideSession` instances stuck in `ACTIVE` phase for $> 12$ hours with no active WS connections and auto-completes them.
