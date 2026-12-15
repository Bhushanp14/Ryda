# Android Club Ride Implementation Deep Dive

## 1. Overview & Architecture
The **Club Ride** implementation is the most complex subsystem in RYDA V1. It integrates multi-phase state synchronization, REST API roster management, real-time WebSocket location streaming, FCM notifications, and Android background lifecycle management.

---

## 2. Phase-by-Phase Execution Flow

```
[ PHASE 1: CREATION & JOINING ]
Admin creates Club Ride ---> Members receive RSVP notification ---> Members RSVP via REST

[ PHASE 2: ATTENDANCE & READY ]
Admin opens Roster ---> Marks attendance (Present/Absent) ---> REST POST /ready/ ---> Phase = READY

[ PHASE 3: START & LIVE STREAMING ]
Admin clicks 'START RIDE' ---> REST POST /start/ ---> Phase = ACTIVE
---> Starts LiveLocationService & ClubRideWebSocketClient
---> WebSocket connects to wss://api.ryda.bhushanparab.com/ws/club-rides/{id}/location/
---> Continuous location updates broadcast every 3s

[ PHASE 4: SOS EMERGENCY ALERT ]
Member presses SOS button ---> Client transmits {"type": "sos_alert", ...} via WS
---> Server broadcasts to all participants ---> Audio chime & map focus on all devices

[ PHASE 5: COMPLETION & NOTIFICATION ]
Admin clicks 'END SESSION' ---> REST POST /complete/ ---> Phase = COMPLETED
---> Server broadcasts session_completed WS event ---> WS disconnects with code 1000
---> Push notification sent to all participants ---> Summaries generated
```

---

## 3. Specific Subsystem Implementation Details

### 1. Ride Creation & Joining
- Created via [`CreateClubRideScreen.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/ui/screens/CreateClubRideScreen.kt).
- Admin specifies title, route waypoints (via Google Places search), meeting point, and start date/time.
- Joining occurs via REST API (`/api/v1/club-rides/{id}/join/`) or deep-link invite parser (`ClubInviteParser`).

### 2. Attendance Marking & Roster Verification
- Executed on [`ClubRideAdminScreen.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/ui/screens/ClubRideAdminScreen.kt).
- Roster items display rider avatar, bike model, and attendance toggle.
- Admin verifies present participants before clicking **Mark Ready**. Unverified riders receive `ABSENT` status.

### 3. Live Rider Locations & WebSocket Events
- Orchestrated by [`LiveLocationService.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/core/service/LiveLocationService.kt) and [`ClubRideWebSocketClient.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/core/network/ClubRideWebSocketClient.kt).
- `LiveLocationService` holds an ongoing notification (`CHANNEL_ID = "ryda_live_location_channel"`) keeping the process alive when the screen is turned off or minimized.
- Incoming location updates refresh `StateFlow<Map<Int, LiveParticipantLocation>>` which renders smooth marker movement on [`ClubRideActiveScreen.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/ui/screens/ClubRideActiveScreen.kt).

### 4. Background Behaviour & App Navigation Away
- When user presses Home or switches apps, `LiveLocationService` continues requesting fine location every 3 seconds in the background.
- Partial wake lock (`PowerManager.PARTIAL_WAKE_LOCK`) prevents CPU deep sleep.
- If the user re-opens RYDA or taps the ongoing notification, `AppNavigation` detects the active live session state from `LiveLocationService.liveState` and immediately re-attaches to `ClubRideActiveScreen` without re-authenticating or dropping socket state.

### 5. Shutdown Coordinator ([`ClubRideShutdownCoordinator.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/core/service/ClubRideShutdownCoordinator.kt))
- When session completes or user leaves:
  1. Stops `LiveLocationService` foreground notification.
  2. Releases partial wake lock.
  3. Sends `code 1000` close frame on `ClubRideWebSocketClient`.
  4. Flushes unsynced local telemetry points to SQLite DB.
