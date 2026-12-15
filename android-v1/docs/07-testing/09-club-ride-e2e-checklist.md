# Physical Multi-Device Club Ride E2E Regression Checklist

## 1. Physical Test Setup Requirements
> [!IMPORTANT]
> This test protocol requires at least **TWO (2) Physical Android Devices** operating on mobile cellular data networks (4G/5G) in real-world outdoor movement conditions.

- **Device A (Leader / Admin):** Primary physical device (e.g. Pixel 8 Pro).
- **Device B (Participant):** Secondary physical device (e.g. Samsung Galaxy S21).

---

## 2. Step-by-Step E2E Field Test Protocol

### Phase 1: Creation & Invitation Verification
- [ ] **Step 1.1:** On Device A, log in as Leader and create a new Club Ride Session titled *"Sunday Ghats Test Ride"*. Set route waypoints.
- [ ] **Step 1.2:** On Device A, share the generated invitation link to Device B via messaging app.
- [ ] **Step 1.3:** On Device B, tap the invite link. Verify that RYDA intercepts the link (`api.ryda.bhushanparab.com/api/v1/clubs/invite/`), opens the app, and displays the Join Confirmation dialog.
- [ ] **Step 1.4:** On Device B, tap **Join Ride**. Verify Device B appears in the participant list on both devices.

### Phase 2: Roster Verification & Attendance Marking
- [ ] **Step 2.1:** On Device A (Admin), open `ClubRideAdminScreen`. Verify Device B is listed under Roster.
- [ ] **Step 2.2:** On Device A, toggle Device B's attendance status to `PRESENT`.
- [ ] **Step 2.3:** On Device A, tap **MARK READY**. Verify session phase transitions to `READY` on both devices.

### Phase 3: Session Start & Live Location Stream Verification
- [ ] **Step 3.1:** On Device A, tap **START RIDE SESSION**. Verify phase changes to `ACTIVE`.
- [ ] **Step 3.2:** Verify ongoing foreground notification (`Live Group Location Sharing Active`) appears in the status bar on both Device A and Device B.
- [ ] **Step 3.3:** Move physical devices $> 100$ meters apart outdoors at speeds $\ge 20$ km/h.
- [ ] **Step 3.4:** Observe `ClubRideActiveScreen` map on Device A. Verify Device B's marker position, speed badge, and heading arrow update smoothly every 3 seconds.
- [ ] **Step 3.5:** Turn off the screen on Device B for 10 minutes while continuing movement. Verify Device A continues receiving Device B's location updates without interruption.

### Phase 4: App Backgrounding & Re-Opening Active Session
- [ ] **Step 4.1:** On Device B, press Home button and open another app (e.g., Chrome).
- [ ] **Step 4.2:** Tap the ongoing RYDA notification on Device B. Verify `AppNavigation` immediately re-opens `ClubRideActiveScreen` without dropping WebSocket connection or resetting ride metrics.

### Phase 5: Emergency SOS Broadcast Verification
- [ ] **Step 5.1:** On Device B, press and hold the red **SOS** button for 3 seconds.
- [ ] **Step 5.2:** Verify Device A immediately receives a high-priority heads-up banner: *"EMERGENCY SOS: Device B Needs Assistance!"*, accompanied by an audio alert chime.
- [ ] **Step 5.3:** On Device A, tap the SOS notification. Verify map view centers directly on Device B's exact coordinates.

### Phase 6: Session Completion & Cleanup
- [ ] **Step 6.1:** On Device A (Admin), tap **END SESSION**. Confirm completion dialog.
- [ ] **Step 6.2:** Verify `session_completed` WebSocket event is received on Device B, and socket connection closes cleanly (`code 1000`).
- [ ] **Step 6.3:** Verify ongoing foreground service notifications dismiss on both devices.
- [ ] **Step 6.4:** Verify completed ride summary screen opens on both devices, with individual ride logs saved to local database and scheduled for cloud upload.
