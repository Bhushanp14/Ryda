# RYDA V1 Feature Specifications

## 1. Feature Specifications Table

| Feature Name | Primary Composable / Service | Functional Behavior | Key Dependencies |
| :--- | :--- | :--- | :--- |
| **Authentication & Profile** | `LoginScreen`, `RegisterScreen`, `TokenDataStore` | Manages user registration, login, token persistence via Preferences DataStore, credential refresh, and profile fetching. | Retrofit (`RydaApiService`), DataStore, Credential Manager |
| **Solo Ride Tracking** | `RideTrackingService`, `ActiveRideScreen`, `GpsFilter` | Uses `FusedLocationProviderClient` with `PRIORITY_HIGH_ACCURACY` (2s interval). Applies Kalman/speed filtering, calculates Haversine distance, moving time, and elevation changes. | FusedLocation, WakeLock, SQLite DB |
| **Offline Sync Outbox** | `RydaDatabaseHelper`, `SyncCoordinator`, `RideUploadWorker` | Records all unsynced rides in SQLite with `sync_status = PENDING`. `RideUploadWorker` periodically sends batch payloads to `/rides/` API. | WorkManager, Retrofit, SQLite |
| **Club Management** | `ClubsScreen`, `ClubDetailScreen`, `ClubsViewModel` | Lists public clubs, member lists, events, and leaderboards. Handles membership role checks (Leader vs Admin vs Member). | `RydaApiService`, Coil |
| **Club Ride Session** | `ClubRideAdminScreen`, `ClubRideActiveScreen`, `LiveLocationService` | Controls multi-phase group rides (SCHEDULED $\rightarrow$ READY $\rightarrow$ ACTIVE $\rightarrow$ COMPLETED). Streams coordinates via WebSockets every 3 seconds. | WebSockets (OkHttp), FusedLocation, Foreground Service |
| **Emergency SOS Broadcast** | `ClubRideWebSocketClient`, `LiveLocationService` | Sends immediate payload `{"type": "sos_alert", ...}` to WS channel. Triggers high-priority banner, haptic alert, and sound on all active participants' devices. | WebSocket, NotificationManager |
| **Garage & Bikes** | `GarageScreen`, `MotorcycleDetailScreen` | Enables adding motorcycles (make, model, year, displacement, image). Aggregates ride stats per bike and updates primary bike selection. | SQLite, `RydaApiService` |
| **Ride Share Studio** | `RideShareStudioScreen`, `RideShareRenderer`, `SvgExporter` | Renders custom graphic cards overlaying route polylines, stats, and color themes. Exports high-res PNG and raw SVG files. | Android Canvas, SVG Engine, FileProvider |
| **Community Feed** | `CommunityScreen` | Social feed displaying posts, ride telemetry snippets, post likes, comments, and member profile inspection. | `RydaApiService`, Coil |

---

## 2. Feature Interactions & Data Flow
- **Solo Ride $\rightarrow$ Garage:** When saving a ride, the selected motorcycle ID is attached. Total distance and moving time automatically increment the bike's cumulative statistics in both local SQLite and backend.
- **Club Ride $\rightarrow$ Solo Telemetry:** A Club Ride session generates both a individual ride record on the device (for personal telemetry) and a group telemetry record on the backend server.
- **Ride Share Studio $\rightarrow$ External Apps:** Generated PNG/SVG images are saved to local cache via `MediaStorageHelper` and shared via Android `Intent.ACTION_SEND` using `FileProvider`.
