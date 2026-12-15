# RYDA V1 Known Limitations & Accepted Constraints

## 1. Technical & Architectural Limitations

| Component | Known Limitation | Technical Cause | Accepted Workaround / Mitigation |
| :--- | :--- | :--- | :--- |
| **Android Battery Optimization** | On aggressive OEM ROMs (Xiaomi, Huawei, Samsung), background location updates may drop frequency if battery saver is engaged. | Deep sleep Doze mode restricting `FusedLocationProviderClient`. | `BatteryGuidanceDialog` prompts users to disable battery optimization and grant "Allow all the time" location permissions. |
| **WebSocket Reconnection Delay** | Rapid cellular tower switching (e.g., in mountain tunnels) causes momentary WS disconnections (5-15s). | Socket TCP timeout during IP address handover. | Exponential backoff reconnect loop automatically recovers state. Cached REST polling fallback fills location gaps. |
| **Google Maps Polyline Render Limits** | Extremely long rides (> 500 km, > 25,000 GPS points) can introduce minor UI stutter during smooth map zooming. | High vertex count in Compose `GoogleRideMapView`. | `RouteSimplifier` applies Douglas-Peucker reduction algorithm to decimate polyline points for rendering while retaining raw data for analysis. |
| **Photo Upload Size** | High-resolution camera photos (> 12MB) fail on slow 3G network uploads. | Request timeout on backend multipart parser. | Client compresses photos to JPEG 85% quality / max 1920x1080 resolution prior to multipart upload. |

---

## 2. Incomplete / Deferred Edge Case Features

1. **Multi-Motorcycle Switching During Active Ride:**
   - Changing the selected motorcycle mid-ride is not supported. The motorcycle selected at the start of the ride is permanently bound to that ride record.
2. **Offline Map Tile Caching:**
   - Map tiles are supplied dynamically by Google Maps SDK. If a rider enters a dead zone without pre-cached tiles, the map background shows gridlines while GPS polyline tracing continues accurately.
3. **Simultaneous Multi-Club Ride Participation:**
   - A rider can only participate in one active Club Ride session at a time. Attempting to join a second active session forces an exit prompt for the current session.
