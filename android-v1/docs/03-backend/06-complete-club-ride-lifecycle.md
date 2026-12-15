# Complete Club Ride Lifecycle & Protocol Matrix

## 1. Complete End-to-End Lifecycle Matrix

| Phase | Action | Protocol | Endpoint / WS Event | Actor | Server-Side State Change |
| :--- | :--- | :---: | :--- | :--- | :--- |
| **1. Creation** | Create Club Ride Event | `REST (POST)` | `/api/v1/clubs/{id}/rides/` | Admin / Leader | Creates `ClubRideSession` (`phase = SCHEDULED`). Waypoints & route generated. |
| **2. RSVP** | Member Joins Event | `REST (POST)` | `/api/v1/club-rides/{id}/join/` | Member | Inserts `ClubRideParticipant` (`status = JOINED`). |
| **3. Attendance** | Admin Verifies Roster | `REST (POST)` | `/api/v1/club-rides/{id}/roster/` | Admin | Updates participant `attendance` (`PRESENT` or `ABSENT`). |
| **4. Mark Ready** | Lock Roster & Prepare | `REST (POST)` | `/api/v1/club-rides/{id}/ready/` | Admin | Updates `phase = READY`. Opens WS channel authorization. |
| **5. Connect WS** | Open Socket Stream | `WebSocket` | `wss://api.ryda.bhushanparab.com/ws/club-rides/{id}/location/` | All Participants | Daphne accepts WS handshake, joins Redis channel group `club_ride_{id}`. |
| **6. Start Ride** | Start Live Ride | `REST (POST)` | `/api/v1/club-rides/{id}/start/` | Admin | Updates `phase = ACTIVE`. Triggers FCM push notification to all members. |
| **7. Live Stream**| Stream Locations | `WebSocket` | Send `location_update` / Recv `participant_location` | Active Riders | Redis broadcasts position vectors to all group sockets every 3s. |
| **8. Emergency** | Broadcast SOS Alert | `WebSocket` | Send `sos_alert` / Recv `sos_alert` | Any Rider | Immediate high-priority WS broadcast + Push notification triggered. |
| **9. Complete** | End Ride Session | `REST (POST)` | `/api/v1/club-rides/{id}/complete/` | Admin | Updates `phase = COMPLETED`. Broadcasts `session_completed` WS frame. |
| **10. Shutdown**| Disconnect Sockets | `WebSocket` | Close frame (`code 1000`) | Server / Clients | Daphne closes all open WS connections for `session_id`. Telemetry finalized. |

---

## 2. Operations Separation Rule
- **REST APIs (`https://`):** Used strictly for deterministic, state-changing transactional operations (creation, RSVP, roster validation, phase transitions, and final ride log storage).
- **WebSockets (`wss://`):** Used strictly for ephemeral, high-frequency, low-latency live location streaming, active participant positioning, and real-time emergency SOS alerts.
