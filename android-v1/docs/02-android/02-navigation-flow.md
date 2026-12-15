# Android Navigation Flow & Screen Hierarchy

## 1. Jetpack Navigation 3 Architecture
RYDA V1 utilizes **Jetpack Navigation 3** (`androidx.navigation3.ui` & `androidx.navigation3.runtime`), providing type-safe screen transitions, modular backstack management, and custom transition animations.

The central entry point is [`AppNavigation.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/ui/navigation/AppNavigation.kt).

---

## 2. Navigation Tab Structure (`NavTab`)
The main application navigation bar contains 5 primary bottom navigation destinations:

| Tab Enum | Label | Icon | Default Screen |
| :--- | :--- | :--- | :--- |
| `NavTab.HOME` | Home | `Icons.Default.Home` | `HomeScreen` |
| `NavTab.COMMUNITY` | Feed | `Icons.Default.Groups` | `CommunityScreen` |
| `NavTab.RECORD` | Record | `Icons.Default.FiberManualRecord` | `ActiveRideScreen` / Setup |
| `NavTab.CLUBS` | Clubs | `Icons.Default.Shield` | `ClubsScreen` |
| `NavTab.PROFILE` | Profile | `Icons.Default.Person` | `ProfileScreen` |

---

## 3. Complete Screen Hierarchy Diagram

```
Root App Entry
├── Auth Flow (When Unauthenticated)
│   ├── LoginScreen
│   └── RegisterScreen
├── Onboarding Flow (When Auth Complete, Profile Incomplete)
│   ├── OnboardingScreen
│   └── PermissionExplainerScreen
└── Main Content (Authenticated)
    ├── HOME Tab
    │   ├── HomeScreen
    │   ├── NotificationsDrawer
    │   └── HelpCentreScreen
    ├── COMMUNITY Tab
    │   ├── CommunityScreen
    │   └── ProfileScreen (View Other Rider Profile)
    ├── RECORD Tab
    │   ├── ActiveRideScreen (Solo Ride Tracking)
    │   └── CompletedRideSummaryScreen
    │       └── RideShareStudioScreen (PNG/SVG Customization)
    ├── CLUBS Tab
    │   ├── ClubsScreen
    │   ├── CreateClubRideScreen
    │   ├── ClubDetailScreen
    │   ├── ClubGroupInfoScreen
    │   ├── ClubRideAdminScreen
    │   └── ClubRideActiveScreen (Live WebSocket Map)
    └── PROFILE Tab
        ├── ProfileScreen
        ├── GarageScreen
        │   └── MotorcycleDetailScreen
        ├── AchievementsScreen
        ├── TagSelectionScreen
        └── AdvancedSettingsScreen / SettingsScreen
```

---

## 4. Deep Link & External Intent Navigation
- **Club Invitation App Links:**  
  Configured in `AndroidManifest.xml` via host `api.ryda.bhushanparab.com` and path prefix `/api/v1/clubs/invite/`.
- When tapped, `MainActivity` parses the path segment, navigates directly to `ClubsScreen`, and triggers the invite confirmation dialog.
