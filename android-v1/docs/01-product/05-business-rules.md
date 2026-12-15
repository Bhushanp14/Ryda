# RYDA V1 Business Rules & Logic

## 1. User & Access Permissions

### Role-Based Access Control (RBAC) in Clubs
1. **Club Leader (Creator):**
   - Full administrative privileges over the club.
   - Can promote/demote Members to Admins or demote Admins to Members.
   - Can transfer ownership, edit club settings, approve/reject join requests, delete the club, and create/manage Club Rides.
2. **Club Admin:**
   - Can approve/reject join requests.
   - Can create, start, manage, and end Club Rides.
   - Cannot delete the club or demote/remove the Leader.
3. **Club Member:**
   - Can view club details, member roster, public events, and leaderboards.
   - Can RSVP and join scheduled Club Rides.
   - Cannot edit club settings or initiate admin commands.

---

## 2. Ride Tracking & GPS Filtering Rules

1. **GPS Point Rejection Thresholds (`GpsFilter`):**
   - Points with horizontal accuracy $> 35.0$ meters are dropped.
   - Points indicating speed $> 280.0$ km/h are flagged as teleports and discarded.
   - Consecutive points occurring within $< 1.0$ second or with distance $< 2.0$ meters are filtered out to prevent stationary drift.
2. **Short Ride Rejection:**
   - Rides with total calculated distance $< 100$ meters or total moving time $< 30$ seconds are classified as accidental/short rides and discarded upon finish.
3. **Speed & Moving Time Logic:**
   - Threshold for "moving" is speed $\ge 2.5$ km/h.
   - When speed drops below $2.5$ km/h for $> 10$ seconds, moving time stops accumulating while elapsed time continues.

---

## 3. Club Ride Phase Lifecycle Rules

```
[ SCHEDULED ] --(Mark Ready)--> [ READY ] --(Start Session)--> [ ACTIVE ] --(End Session)--> [ COMPLETED ]
                                                                     |
                                                               (Cancel Session)
                                                                     v
                                                                [ CANCELLED ]
```

1. **State Transition Controls:**
   - Only a Club Admin or Leader can transition a session from `SCHEDULED` to `READY` or `ACTIVE`.
   - Participants can only connect to the WebSocket live stream when session phase is `READY` or `ACTIVE`.
   - Once a session transitions to `COMPLETED`, no further WS location updates are accepted by backend or clients.
2. **Attendance Verification:**
   - Admins must verify attendee presence before transitioning session from `SCHEDULED` to `READY`. Unverified RSVP participants are marked as `ABSENT`.

---

## 4. Offline & Outbox Processing Rules

1. **Outbox Retry Policy (`SyncCoordinator`):**
   - Failed HTTP upload attempts trigger exponential backoff: $5\text{s}, 15\text{s}, 45\text{s}, 135\text{s}, \dots$ up to a maximum of 5 attempts.
   - After 5 consecutive failures, status changes from `PENDING` to `FAILED`. A manual retry action is required from the UI.
2. **Account Isolation Rule:**
   - When a user logs out, unsynced local DB records associated with their `rider_id` are preserved locally but isolated. Another user logging into the same device cannot access or upload the previous user's pending outbox queue.
