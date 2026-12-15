# Android Notifications & FCM Integration

## 1. Notification Channels
RYDA V1 registers three dedicated `NotificationChannel` categories in [`RydaApplication.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/RydaApplication.kt) on Android 8.0+ (API level 26+):

| Channel ID | Name | Importance | Description |
| :--- | :--- | :--- | :--- |
| `ryda_tracking_channel` | Active Ride Tracking | `IMPORTANCE_LOW` | Displays ongoing solo ride tracking notification (distance, speed, time). |
| `ryda_live_location_channel` | Live Club Sharing | `IMPORTANCE_LOW` | Displays ongoing WebSocket live location sharing notification. |
| `ryda_alerts_channel` | RYDA Emergency & Invites | `IMPORTANCE_HIGH` | Triggers sound, vibration, and heads-up banners for Emergency SOS and club events. |

---

## 2. Foreground Service Notifications

### `RideTrackingService` Notification
- **Channel:** `ryda_tracking_channel`
- **Ongoing:** Yes (`ONGOING_EVENT`)
- **Content:** Displays current distance (km), elapsed time, moving speed, and GPS accuracy status.
- **PendingIntent:** Tapping notification re-opens [`MainActivity`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/MainActivity.kt) navigated directly to `ActiveRideScreen`.

### `LiveLocationService` Notification
- **Channel:** `ryda_live_location_channel`
- **Ongoing:** Yes
- **Content:** Displays "Live Group Location Sharing Active - [Session Title]". Includes `STOP SHARING` action button.

---

## 3. Firebase Cloud Messaging (FCM) & Push Notifications
- **Payload Handling:** Serviced by FCM receiver for background notifications (Club Ride Invites, Session Started, Session Completed).
- **Deep Link Navigation:** Push payloads contain key `deep_link` (e.g. `ryda://club-ride/{session_id}`). When tapped, `MainActivity` parses the URI and opens the corresponding screen directly.
- **Permissions:** Android 13+ (API 33+) requests `POST_NOTIFICATIONS` runtime permission during onboarding.
