# Legal, Privacy, Compliance & User Documentation

## 1. Terms & Conditions Summary
RYDA operates under strict Terms of Use governed by applicable motor vehicle and digital privacy laws:
- **Rider Responsibility:** RYDA is a telemetry and social utility app. Riders are solely responsible for operating their vehicles safely in compliance with speed limits and traffic regulations. RYDA explicitly disclaims liability for accidents or traffic violations incurred while using the app.
- **Service Availability:** RYDA does not guarantee 100% continuous cellular or GPS availability during rides.

---

## 2. Location Data Prominent Disclosure & Privacy Policy

### Prominent Location Disclosure (Google Play Compliance)
> **Prominent Disclosure Statement:**  
> RYDA collects background location data to enable solo ride recording, distance calculation, speed telemetry, and live location sharing with riding club members **even when the app is closed or not in use**. Location data is collected only while a ride tracking session or live group location sharing session is actively running.

### User Consent & Runtime Permission Explanation
- **Foreground Service Usage:** RYDA displays an ongoing status bar notification whenever background location tracking or live location sharing is active.
- **Data Sharing Policy:** Location data is never sold to third-party advertisers. Live location coordinates broadcast via WebSockets are visible only to verified members of the specific active Club Ride session.

---

## 3. Account Deletion Instructions & Data Retention
- **In-App Account Deletion:** Users can request full account deletion via `Settings` $\rightarrow$ `Privacy` $\rightarrow$ `Delete My Account`.
- **Web Account Deletion Portal:** Available at `https://api.ryda.bhushanparab.com/privacy/delete-account/`.
- **Data Retention & Scrubbing:** Upon account deletion request, user profiles, motorcycles, community posts, and ride logs are permanently purged from PostgreSQL production databases within 30 days.

---

## 4. Support SOP & Content Moderation

### Support Channels
- **Email Support:** `support@ryda.bhushanparab.com`
- **In-App Help Centre:** Accessible via `Profile` $\rightarrow$ `Help & Support`. Response target for support tickets is 24 business hours.

### Community Guidelines & Content Moderation
- **Prohibited Content:** Hate speech, abusive language in club descriptions, hazardous stunt encouragement, or offensive imagery.
- **Moderation Workflow:** Users can tap `Report Post` or `Report Member`. Flagged content is queued for admin review within 12 hours. Violating accounts receive a 7-day suspension or permanent ban.
