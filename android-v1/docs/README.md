# RYDA V1 Master Documentation

Welcome to the official documentation hub for **RYDA V1** — a motorcycle telemetry, tracking, and club ecosystem built for Android, Django REST Framework, and Django Channels WebSockets.

---

## 1. Executive System Overview

```
+-----------------------------------------------------------------------------------+
|                                 RYDA SYSTEM ARCHITECTURE                          |
+-----------------------------------------------------------------------------------+

     [ ANDROID CLIENT ]  <=======>  [ NGINX REVERSE PROXY ]  <=======>  [ DJANGO BACKEND ]
      * Jetpack Compose               (api.ryda.bhushanparab.com)         * REST APIs (DRF)
      * Navigation 3                  * SSL / TLS Termination             * Gunicorn (WSGI)
      * SQLite (v12 DB)               * Static & Media Serving            * Daphne (ASGI)
      * FusedLocation                 * WSS Upgrade Proxy                 * Channels & Redis
      * Retrofit / OkHttp                                                 * PostgreSQL DB
```

- **Production API Base URL:** `https://api.ryda.bhushanparab.com/api/v1/`
- **Production WebSocket Endpoint:** `wss://api.ryda.bhushanparab.com/ws/club-rides/{sessionId}/location/`
- **Android Package Namespace:** `com.ryda.app` (`compileSdk 36`, `minSdk 26`, `targetSdk 34`)

---

## 2. Documentation Index & Folder Structure

All pre-launch documentation is organized into 10 structured modules:

```
docs/
├── README.md                                 # Master Index & Overview (You are here)
├── 01-product/                               # Product Scope & Specifications
│   ├── 01-v1-product-scope.md                # V1 Frozen Scope & Exclusions
│   ├── 02-product-overview.md                # RYDA Value Proposition & Target Users
│   ├── 03-user-flows.md                      # Auth, Tracking, Club & Session Flows
│   ├── 04-feature-specifications.md          # Detailed Feature Specifications
│   ├── 05-business-rules.md                  # RBAC, GPS Filtering & Session Rules
│   └── 06-known-limitations.md               # Accepted Constraints & Workarounds
├── 02-android/                               # Android Application Architecture
│   ├── 01-android-architecture.md            # Clean Architecture, MVVM & Packages
│   ├── 02-navigation-flow.md                 # Navigation 3 Setup & Screen Hierarchy
│   ├── 03-api-integration.md                 # Retrofit, AuthInterceptor & DTOs
│   ├── 04-local-database.md                  # RydaDatabaseHelper SQLite v12 Schemas
│   ├── 05-websocket-documentation.md         # ClubRideWebSocketClient Protocol
│   ├── 06-notifications.md                   # FCM Push & Foreground Services
│   ├── 07-google-maps-integration.md         # Maps Compose, Places & Route Guidance
│   ├── 08-build-and-release-guide.md         # Build Variants, Signing & AAB Bundles
│   └── 09-club-ride-implementation.md        # Deep Dive: Club Ride Implementation
├── 03-backend/                               # Django Backend Architecture
│   ├── 01-django-architecture.md             # Apps, Models, Views & WSGI/ASGI
│   ├── 02-api-documentation.md               # REST Endpoints & Request/Response JSON
│   ├── 03-database-schema.md                 # PostgreSQL Tables, Indexes & ERD
│   ├── 04-authentication.md                  # Token Authentication & Permissions
│   ├── 05-websocket-architecture.md          # Django Channels, Redis & Consumers
│   ├── 06-complete-club-ride-lifecycle.md   # Complete Club Ride Protocol Matrix
│   ├── 07-background-tasks.md                # Celery Workers & Scheduled Cleanups
│   ├── 08-error-handling.md                  # DRF Exception Schema & Status Codes
│   └── 09-environment-configuration.md       # Production Settings & .env Inventory
├── 04-infrastructure/                        # Server & Network Setup
│   ├── 01-infrastructure-architecture.md     # Server Specs & System Topology
│   ├── 02-server-setup.md                    # Ubuntu Package Installation & Venv
│   ├── 03-nginx-configuration.md             # Nginx Sites Config & SSL Blocks
│   ├── 04-django-daphne-services.md          # Systemd Gunicorn & Daphne Daemons
│   ├── 05-database-operations.md             # PostgreSQL Dumps, Cron & Restore SOP
│   ├── 06-domain-and-ssl.md                  # DNS Records & Certbot SSL Renewal
│   ├── 07-firewall-and-ports.md              # UFW Rules & Internal Port Binding
│   └── 08-media-and-static-files.md          # Storage Directories & Media Sync
├── 05-deployment/                            # Deployment & Operations
│   └── 01-deployment-and-rollback.md         # Production Deployment & Rollback SOP
├── 06-security/                              # Security & Credentials
│   └── 01-security-and-configuration.md      # Secrets Inventory, Keys & Privacy
├── 07-testing/                               # Testing & Quality Assurance
│   ├── 01-test-plan.md                       # V1 Quality Assurance Strategy
│   ├── 02-test-cases.md                      # Feature-by-Feature Test Suite
│   ├── 03-regression-checklist.md            # Full Pre-Release Regression Checklist
│   ├── 04-device-compatibility.md            # Supported OEM Android Matrix
│   ├── 05-api-testing.md                     # Endpoint Load & Rate Limit Tests
│   ├── 06-websocket-testing.md               # WebSocket Connection Resilience Tests
│   ├── 07-performance-testing.md             # SLA Latency & Battery Benchmarks
│   ├── 08-bug-register.md                    # Bug Tracking & Workarounds
│   └── 09-club-ride-e2e-checklist.md         # Multi-Device Physical E2E Protocol
├── 08-monitoring/                            # Logs & Incident Management
│   └── 01-monitoring-and-incident-management.md # Log Locations, Alerts & Escalation
├── 09-legal/                                 # Legal & Compliance
│   └── 01-legal-privacy-user-docs.md         # Terms, Privacy Policy & Disclosures
└── 10-launch-maintenance/                    # Launch & Roadmap
    └── 01-launch-and-maintenance.md          # Pre-Launch Checklist & Versioning
```

---

## 3. Quick Links to Key Operational Procedures

- 🚀 **[Deployment SOP & Emergency Rollback](file:///E:/Ryda/android-v1/docs/05-deployment/01-deployment-and-rollback.md)**
- 🔒 **[Secrets & Keystore Inventory](file:///E:/Ryda/android-v1/docs/06-security/01-security-and-configuration.md)**
- 📱 **[Android Build & Release AAB Guide](file:///E:/Ryda/android-v1/docs/02-android/08-build-and-release-guide.md)**
- 🏍️ **[Club Ride Implementation Deep Dive](file:///E:/Ryda/android-v1/docs/02-android/09-club-ride-implementation.md)**
- ⚡ **[Complete Club Ride Protocol Matrix](file:///E:/Ryda/android-v1/docs/03-backend/06-complete-club-ride-lifecycle.md)**
- 🧪 **[Physical Multi-Device E2E Testing Checklist](file:///E:/Ryda/android-v1/docs/07-testing/09-club-ride-e2e-checklist.md)**
- 📊 **[Log Inspection & Incident Management SOP](file:///E:/Ryda/android-v1/docs/08-monitoring/01-monitoring-and-incident-management.md)**
- 🚀 **[Pre-Launch Verification Checklist](file:///E:/Ryda/android-v1/docs/10-launch-maintenance/01-launch-and-maintenance.md)**
