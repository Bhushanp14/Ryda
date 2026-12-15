# Android Google Maps Integration & Location Services

## 1. SDK Integration Overview
RYDA V1 integrates the official **Google Maps SDK for Android** and **Maps Compose** (`com.google.maps.android:maps-compose`), alongside **Google Places SDK** and **Navigation SDK**.

API Key metadata is declared in [`AndroidManifest.xml`](file:///E:/Ryda/android-v1/app/src/main/AndroidManifest.xml):
```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="${MAPS_API_KEY}" />
```

---

## 2. Map Render Components

### 1. `GoogleRideMapView` ([`GoogleRideMapView.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/ui/components/GoogleRideMapView.kt))
- Main composable displaying route polylines, start/end markers, waypoint pins, and real-time rider markers.
- Features custom map styling (Dark / Night mode for night riding), smooth camera padding, and auto-centering on rider position.

### 2. `RouteMapCanvas` ([`RouteMapCanvas.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/ui/components/RouteMapCanvas.kt))
- Lightweight vector canvas for static ride summaries, rendering polyline paths without requiring a full Google Maps engine instance (reducing RAM consumption).

---

## 3. Location Filtering & Polyline Utilities

### Polyline Decoding (`PolylineDecoder`)
Decodes Google Maps Directions API polyline strings into list of `LatLng` points for route rendering.

### Route Guidance (`RouteGuidanceCalculator`)
Computes distance-to-next-waypoint, off-route drift detection, and progress percentage along the planned route.

---

## 4. Android Location Permissions Flow

```
[ App Launch ] ---> [ Check Location Permission ]
                          |
             +------------+------------+
             |                         |
     [ Granted ]              [ Not Granted ]
             |                         |
   (Enable GPS Features)     (Show PermissionExplainerScreen)
                                       |
                             (User Grants Permission)
                                       |
                             +---------+---------+
                             |                   |
                     [ COARSE / FINE ]   [ BACKGROUND (Q+) ]
```

- **Required Permissions:**
  - `android.permission.ACCESS_FINE_LOCATION`
  - `android.permission.ACCESS_COARSE_LOCATION`
  - `android.permission.FOREGROUND_SERVICE_LOCATION` (Android 14+ API 34+)
- **Resolution Dialogs:** If location is disabled at system level, `RideTrackingService` invokes Google Play Location Settings API to prompt one-tap GPS activation.
