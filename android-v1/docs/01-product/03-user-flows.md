# RYDA V1 User Flows

## 1. Authentication & Onboarding Journey

```mermaid
graph TD
    A[Launch App] --> B{Authenticated?}
    B -- No --> C[Login / Register Screen]
    C --> D{Google Auth or Email?}
    D -- Email --> E[Submit Register / Login Form]
    D -- Google --> F[Credential Manager One-Tap Sign In]
    E --> G[Receive Token & Save to DataStore]
    F --> G
    G --> H[Check Onboarding Status]
    H -- Incomplete --> I[Onboarding Screen: Bike Details & Bio]
    I --> J[Permission Explainer Screen]
    J --> K[Grant Location & Notification Permissions]
    K --> L[Home Screen]
    H -- Complete --> L
    B -- Yes --> L
```

---

## 2. Solo Ride Recording Journey

```mermaid
graph TD
    A[Home Screen] --> B[Tap 'RECORD' Tab]
    B --> C[Select Motorcycle from Garage]
    C --> D[Tap 'START RIDE']
    D --> E[Start Foreground Service: RideTrackingService]
    E --> F[Active Ride Screen: Display Live Metrics & Map]
    F --> G{Rider Action}
    G -- Pause --> H[Pause Timer & Suppress Location Logging]
    H -- Resume --> F
    G -- Finish --> I[Tap 'FINISH RIDE']
    I --> J[Compute Distance, Elapsed/Moving Time, Speeds, Elevation]
    J --> K[Save Ride to Local SQLite DB with SyncStatus.PENDING]
    K --> L[Trigger WorkManager: RideUploadWorker]
    L --> M[Display Completed Ride Summary Screen]
    M --> N[Option to Open Ride Share Studio]
```

---

## 3. Club Creation & Joining Journey

1. **Creating a Club:**  
   - Navigate to `CLUBS` tab $\rightarrow$ Tap `+ Create Club`.  
   - Upload Club Banner / Avatar image $\rightarrow$ Enter Name, Description, Location, and Privacy setting (Public / Private).  
   - System registers Club $\rightarrow$ Creator automatically assigned `Role: LEADER`.

2. **Joining via Deep Link:**  
   - User receives invite URL (`https://api.ryda.bhushanparab.com/api/v1/clubs/invite/<code>`).  
   - App intercepts link via Android App Links (`MainActivity` intent filter).  
   - App parses code using `ClubInviteParser` $\rightarrow$ Displays Club Preview dialog $\rightarrow$ Tap `Accept Invitation` $\rightarrow$ User becomes Club Member.

---

## 4. Club Ride Session Journey (Admin & Participant)

```mermaid
graph TD
    A[Club Detail Screen] --> B[Tap 'Create Club Ride']
    B --> C[Set Title, Date/Time, Waypoints, Route]
    C --> D[Publish Club Ride Session]
    D --> E[Members Receive RSVP Notification / View Event]
    E --> F[Members Tap 'RSVP / Join Ride']
    F --> G[Admin Opens Club Ride Admin Screen]
    G --> H[Admin Verifies Roster & Marks Attendance]
    H --> I[Admin Taps 'START RIDE SESSION']
    I --> J[Transition Session Phase to ACTIVE]
    J --> K[Start LiveLocationService & ClubRideWebSocketClient]
    K --> L[Active Live Map View: Stream Positions via WSS]
    L --> M{Emergency?}
    M -- Yes --> N[Tap 'SOS' Button -> Broadcast SOS Alert via WS]
    M -- No --> O[Rider Completes Ride]
    O --> P[Admin Taps 'END SESSION']
    P --> Q[Close WS Connection & Send Completion Notification]
```
