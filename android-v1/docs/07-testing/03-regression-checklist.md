# V1 Full Regression Testing Checklist

## 1. Authentication & Profiles
- [ ] User can register a new account with email and password.
- [ ] User can log in with existing credentials.
- [ ] Token persists across app restarts.
- [ ] Profile bio, avatar, and rider tags update correctly in remote API and local cache.
- [ ] User logout purges local session without corrupting SQLite database structure.

## 2. Solo Telemetry & Tracking
- [ ] `RideTrackingService` starts ongoing foreground notification with correct distance/speed metrics.
- [ ] App continues tracking locations when screen is turned off for $> 30$ minutes.
- [ ] GPS noise and stationary jitter ($< 2.5$ km/h) are filtered out cleanly.
- [ ] Pause and Resume controls pause distance calculation accurately.
- [ ] Completed ride generates correct speed-over-time and elevation charts.

## 3. Offline Outbox & Sync
- [ ] Recording rides without internet saves data locally with `sync_status = PENDING`.
- [ ] Reconnecting internet triggers `RideUploadWorker` automatically.
- [ ] Outbox retries up to 5 times with exponential backoff on server error.
- [ ] Account isolation prevents user B from viewing user A's pending outbox records.

## 4. Club Operations & Live WebSocket Ride
- [ ] Club Leader can create public/private clubs and schedule Club Rides.
- [ ] Deep-link invitation URLs open RYDA app and trigger join dialog.
- [ ] Club Admin can verify attendee roster and mark attendance (`PRESENT`/`ABSENT`).
- [ ] Admin transitioning session to `ACTIVE` starts `LiveLocationService` and connects WS.
- [ ] WS broadcasts rider positions every 3 seconds; map markers move smoothly.
- [ ] Emergency SOS button broadcasts immediate alert banner and sound to all riders.
- [ ] Admin completing ride closes WS connection cleanly (`code 1000`).

## 5. Garage & Motorcycle Management
- [ ] User can add, edit, and select primary motorcycles.
- [ ] Total ride distance increments selected motorcycle's cumulative odometer.
