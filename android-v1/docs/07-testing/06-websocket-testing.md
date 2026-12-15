# WebSocket Integration & Resilience Test Suite

## 1. Test Scenarios Matrix

| Test ID | Scenario | Procedure | Expected Behavior |
| :--- | :--- | :--- | :--- |
| `WS-TEST-01` | Connection Handshake | Client connects to `wss://api.ryda.bhushanparab.com/ws/club-rides/{id}/location/` with valid token. | Handshake completes in $< 300\text{ms}$. Connection state changes to `CONNECTED`. |
| `WS-TEST-02` | Location Streaming | Client emits `location_update` payload every 3s. | Backend receives payload and broadcasts `participant_location` to all connected group members. |
| `WS-TEST-03` | Emergency SOS Alert | Client emits `sos_alert` payload. | Server immediately broadcasts `sos_alert` event. Connected clients trigger heads-up alert. |
| `WS-TEST-04` | Network Droppage & Recovery | Toggle Airplane mode on active device for 10 seconds, then disable. | Client transitions state to `RECONNECTING`. Exponential backoff reconnects socket automatically. |
| `WS-TEST-05` | Unauthorized Session Join | Client attempts to join WS channel for a session they did not RSVP for. | Handshake rejected with `HTTP 403 / WS 4001 Unauthorized`. |
| `WS-TEST-06` | Clean Disconnection | Admin triggers 'End Session'. | Server broadcasts `session_completed` and closes socket with code `1000`. |
