# RYDA V1 Open Bug Register & Workarounds

## 1. Severity Definitions
- **Critical (P0):** Total app crash, loss of ride data, or system security breach.
- **High (P1):** Major feature broken without simple workaround (e.g., WS fails to connect).
- **Medium (P2):** Secondary feature affected or minor performance lag.
- **Low (P3):** Cosmetic alignment issues or minor text typos.

---

## 2. Bug Tracking Register

| Bug ID | Summary | Severity | Status | Known Workaround / Status Notes |
| :--- | :--- | :---: | :---: | :--- |
| `BUG-01` | High-speed polyline jitter on low-cost GPS chips | Medium | Resolved | Implemented Kalman velocity matrix filter in `GpsFilter.kt`. |
| `BUG-02` | MIUI Doze Mode kills background tracking after 2 hours | Medium | Open / Mitigated | Prompt user via `BatteryGuidanceDialog` to select 'No Restrictions' in MIUI Settings. |
| `BUG-03` | Avatar image upload failure on slow 3G networks | Low | Resolved | Client compresses images to JPEG 85% / 1920x1080 resolution prior to HTTP multipart upload. |
| `BUG-04` | Accidental short ride creation on quick start/stop | Low | Resolved | Implemented minimum thresholds (distance $\ge 100\text{m}$, time $\ge 30\text{s}$) in `ShortRideDialog.kt`. |
