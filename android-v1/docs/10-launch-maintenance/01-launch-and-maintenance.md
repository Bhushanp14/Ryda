# Launch, Versioning & Maintenance SOP

## 1. V1 Pre-Launch Verification Checklist

- [ ] **Codebase Freeze:** V1 branch tagged and merged into `main`. No pending unreviewed PRs.
- [ ] **Android Build:** Release AAB generated with `versionCode = 1`, `versionName = "1.0"`, signed with production keystore.
- [ ] **Backend Environment:** Production settings `settings_prod.py` active (`DEBUG = False`).
- [ ] **Database & Migrations:** Production PostgreSQL database migrated cleanly; automated nightly backup cron job verified.
- [ ] **SSL & Domain:** `https://api.ryda.bhushanparab.com` and `wss://api.ryda.bhushanparab.com` active with valid Certbot TLS certificate.
- [ ] **Google Play Console:** Privacy policy URL, prominent location disclosure video, store listing graphics, and data safety disclosures uploaded and verified.
- [ ] **Monitoring Active:** Systemd services (`ryda-backend`, `ryda-daphne`, `nginx`) enabled and running cleanly.

---

## 2. Release Notes & Versioning Standard

### Versioning Rules (Semantic Versioning `MAJOR.MINOR.PATCH`)
- `versionCode` (Integer): Monotonically increasing build counter (e.g. 1, 2, 3...).
- `versionName` (String): `1.0.0` (Public Major Release . Minor Update . Patch Fix).

### RYDA V1.0.0 Release Notes Template
```markdown
# RYDA V1.0.0 Release Notes

### Core Features
- **Solo Ride Telemetry:** Offline GPS tracking, elevation gain calculation, speed profiles, and distance splits.
- **Club Rides:** Group creation, deep-link invite links, attendance roster verification, and WebSocket live position streaming.
- **Emergency SOS:** Real-time location alert broadcast to club members during active rides.
- **Garage Management:** Odometer tracking and motorcycle profile management.
- **Ride Share Studio:** Export custom vector SVG and high-resolution PNG ride summaries.
```

---

## 3. Maintenance Schedule & Disaster Recovery Plan

### Routine Maintenance Schedule
- **Daily (02:00 AM):** Automated PostgreSQL database dump to `/var/backups/ryda_db/`.
- **Weekly (Sunday 03:00 AM):** Server OS security package updates (`apt update && apt upgrade -y`).
- **Bi-Monthly:** SSL Certificate auto-renewal audit (`certbot renew`).

### Disaster Recovery Plan (Server / DB Failure)
1. Provision replacement Ubuntu 22.04 LTS instance.
2. Run Server Setup scripts (`/docs/04-infrastructure/02-server-setup.md`).
3. Restore latest PostgreSQL backup (`/docs/04-infrastructure/05-database-operations.md`).
4. Re-point DNS `A` Record `api.ryda.bhushanparab.com` to new IP address.
5. Provision SSL certificate via Certbot and start Gunicorn/Daphne systemd services.
6. Target Recovery Time Objective (RTO): $< 2\text{ hours}$. Target Recovery Point Objective (RPO): $< 24\text{ hours}$.

---

## 4. Post-Launch Roadmap (V1.1+)
- **V1.1 (Planned):** Turn-by-Turn Voice Navigation guidance, dark map mode expansion.
- **V1.2 (Planned):** Automatic crash detection via accelerometer sensors.
- **V1.3 (Planned):** Bluetooth intercom hardware integration (Cardo/Sena).
