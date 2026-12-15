# Android Architecture & System Design

## 1. Architectural Pattern: Clean Architecture + MVVM / MVI
The RYDA Android application is structured using **Modern Android Architecture (MAD)** guidelines, enforcing unidirectional data flow (UDF), immutable state models via Kotlin Coroutines and `StateFlow`, and separation of concerns across distinct package layers.

```
+-----------------------------------------------------------------------------------------+
|                                    UI LAYER (Compose)                                   |
|   Screens (HomeScreen, ActiveRideScreen, etc.) <---> ViewModels (ClubsViewModel, etc.)  |
+-----------------------------------------------------------------------------------------+
                                           |
                                  Unidirectional Flow
                                           v
+-----------------------------------------------------------------------------------------+
|                                   DOMAIN / DATA LAYER                                   |
|                          RydaRepository (Single Source of Truth)                        |
+-----------------------------------------------------------------------------------------+
       |                                   |                                   |
       v                                   v                                   v
+--------------+                   +---------------+                   +---------------+
|  Local DB    |                   | Network API   |                   |  WebSockets   |
| RydaDBHelper |                   | RydaApiService|                   | WS Client     |
| (SQLite v12) |                   |  (Retrofit)   |                   |   (OkHttp)    |
+--------------+                   +---------------+                   +---------------+
```

---

## 2. Package Structure Directory Layout

```
com.ryda.app/
├── MainActivity.kt                  # Single Activity Entry Point
├── RydaApplication.kt              # Custom Application Class (Coil ImageLoader setup)
├── core/
│   ├── auth/                       # AuthRepository, TokenDataStore (Preferences DataStore)
│   ├── database/                   # RydaDatabaseHelper (SQLite OpenHelper v12)
│   ├── location/                   # GpsFilter, Haversine, PolylineDecoder, Guidance
│   ├── models/                     # Shared Data Models & DTOs (Ride, Club, Telemetry)
│   ├── network/                    # RetrofitBuilder, RydaApiService, WebSocket Client
│   ├── service/                    # RideTrackingService, LiveLocationService, Shutdown
│   ├── sharing/                    # RideShareRenderer, SvgExporter, RouteSimplifier
│   ├── sync/                       # RideUploadWorker, SyncCoordinator, SyncManager
│   └── utils/                      # GpxExporter, DataExporter, RideAnalysisCalculator
├── data/
│   └── repository/                 # RydaRepository (Central data orchestrator)
└── ui/
    ├── components/                 # Reusable UI Components (Charts, MapCanvas, Toasts)
    ├── navigation/                 # AppNavigation.kt (Navigation 3 Setup)
    ├── screens/                    # Feature Screens & ViewModels
    └── theme/                      # Color, Type, Theme definitions
```

---

## 3. Core Architectural Components

### Data Layer (`RydaRepository`)
- **Single Source of Truth:** `RydaRepository` manages cached data, local database operations, background synchronization, and network requests.
- **Offline Outbox Pattern:** Writes new rides to local SQLite with `SyncStatus.PENDING`. `SyncCoordinator` and `RideUploadWorker` observe network connectivity (`NetworkMonitor`) and push queued outbox items to the server.

### State Management (`StateFlow` & Coroutines)
- ViewModels expose immutable `StateFlow<UiState>` instances to Jetpack Compose components.
- Asynchronous tasks run within `viewModelScope` or `serviceScope` using Kotlin Coroutines (`Dispatchers.IO` for DB/Network, `Dispatchers.Default` for telemetry math, `Dispatchers.Main` for UI updates).

### Services Layer (`RideTrackingService` & `LiveLocationService`)
- Long-running tracking tasks operate inside Android **Foreground Services** bound to ongoing system notifications.
- System wake locks (`PowerManager.PARTIAL_WAKE_LOCK`) prevent sleep CPU throttling during active ride recording.
