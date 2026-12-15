# RYDA V1 Feature Test Cases

## 1. Authentication & Onboarding Test Suite

| Test Case ID | Test Scenario | Preconditions | Steps | Expected Result | Pass/Fail |
| :--- | :--- | :--- | :--- | :--- | :---: |
| `TC-AUTH-01` | Valid Email Registration | App launched, user unauthenticated | Fill username, email, password $\rightarrow$ Tap Register | Account created, auth token received and saved to DataStore, transitions to Onboarding | Pass |
| `TC-AUTH-02` | One-Tap Google Sign In | Credential Manager available | Tap 'Sign in with Google' $\rightarrow$ Select account | Google ID Token exchanged with `/auth/google/`, user logged in | Pass |
| `TC-AUTH-03` | Account Isolation on Logout | Pending rides in local SQLite DB | Logout user A $\rightarrow$ Login user B | User B cannot view or upload user A's pending outbox rides | Pass |

---

## 2. Solo Ride Tracking Test Suite

| Test Case ID | Test Scenario | Preconditions | Steps | Expected Result | Pass/Fail |
| :--- | :--- | :--- | :--- | :--- | :---: |
| `TC-RIDE-01` | Start & Record Ride | Fine location granted | Tap 'RECORD' $\rightarrow$ Tap 'START RIDE' | `RideTrackingService` starts foreground notification, updates distance & timer | Pass |
| `TC-RIDE-02` | Short Ride Rejection | Active ride $< 30$ seconds | Start ride $\rightarrow$ Tap Finish immediately | System displays 'Short Ride' dialog; ride is discarded without saving | Pass |
| `TC-RIDE-03` | Offline Outbox Queueing | Airplane mode enabled | Record 1km ride $\rightarrow$ Tap Finish | Ride saved to SQLite with `sync_status = PENDING`. `RideUploadWorker` queues task | Pass |
| `TC-RIDE-04` | Auto-Sync Network Recovery| Outbox item pending | Disable Airplane mode | `SyncCoordinator` detects network, uploads pending ride, updates status to `SYNCED` | Pass |

---

## 3. Ride Share Studio Test Suite

| Test Case ID | Test Scenario | Preconditions | Steps | Expected Result | Pass/Fail |
| :--- | :--- | :--- | :--- | :--- | :---: |
| `TC-STUDIO-01`| Export High-Res PNG | Completed ride available | Open Studio $\rightarrow$ Select 'Dark Mode' $\rightarrow$ Tap Export PNG | Image rendered to cache, Android Share Intent triggered with valid PNG attachment | Pass |
| `TC-STUDIO-02`| Export Vector SVG | Completed ride available | Open Studio $\rightarrow$ Tap Export SVG | `SvgExporter` builds clean XML string, saves `.svg` file to external storage | Pass |
