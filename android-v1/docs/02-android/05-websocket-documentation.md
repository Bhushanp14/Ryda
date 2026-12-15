# Android WebSocket Integration & Protocol

## 1. WebSocket Client Overview
Real-time group location sharing during active Club Rides is powered by [`ClubRideWebSocketClient.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/core/network/ClubRideWebSocketClient.kt) utilizing OkHttp's `WebSocket` engine.

---

## 2. Connection Lifecycle & URL Resolution

```
[ CONNECTING ] ---> [ CONNECTED ] ---> [ DISCONNECTED ]
      ^                                       |
      |--------- (Auto-Reconnect) ------------+
```

### URL Resolution
- **Production (`BuildConfig.IS_PRODUCTION == true`):**  
  Resolves strictly to `wss://api.ryda.bhushanparab.com/ws/club-rides/{sessionId}/location/`.
- **Development:**  
  Resolves to `ws://10.0.2.2:8000/...` (emulator) or `ws://127.0.0.1:8000/...` (device ADB reverse).

### Authorization
Token authentication is supplied via HTTP header during WS handshake:  
`Authorization: Token <token_string>`

---

## 3. Outgoing Payload Specifications

### 1. Location Update (`location_update`)
Client streams rider coordinates every 3 seconds while active:
```json
{
  "type": "location_update",
  "lat": 18.52043,
  "lng": 73.85674,
  "speed_kmh": 64.5,
  "heading": 142.0,
  "timestamp": "2025-03-30T10:15:30.123Z"
}
```

### 2. Emergency SOS Alert (`sos_alert`)
Broadcast immediately when rider taps the SOS button:
```json
{
  "type": "sos_alert",
  "display_name": "Bhushan Parab",
  "lat": 18.52043,
  "lng": 73.85674,
  "accuracy": 4.2,
  "timestamp": "2025-03-30T10:18:00.000Z"
}
```

---

## 4. Incoming Broadcast Event Handling

| Event Type | JSON Fields | Handler Logic |
| :--- | :--- | :--- |
| `participant_location` | `user_id`, `username`, `lat`, `lng`, `speed_kmh`, `heading` | Updates `participants` state map. Markers transition smoothly on Google Map. |
| `sos_alert` | `event_id`, `user_id`, `display_name`, `lat`, `lng` | Invokes `onSosAlert` callback $\rightarrow$ Triggers alert sound, screen shake, and map focus. |
| `session_paused` | `message` | Pauses location stream and displays banner on screen. |
| `session_completed` | `message` | Automatically closes socket (`code 1000`) and navigates riders to ride summary. |

---

## 5. Reconnection & Error Resilience
- **Ping Interval:** 20-second ping interval keeps connection alive across cellular networks.
- **Exponential Backoff:** When connection drops unexpectedly (and code $\notin 4000..4099$), `scheduleReconnect()` retries after delays: $2\text{s}, 4\text{s}, 8\text{s}, 16\text{s}, \text{max } 30\text{s}$.
- **Graceful Shutdown:** `disconnect()` sets `intentionallyClosed = true` and closes socket with code `1000`, preventing retry loops.
