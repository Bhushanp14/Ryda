# Security, Secrets & Configuration Management

## 1. Secrets Inventory & Storage Location
> [!CAUTION]
> Hardcoding passwords, private keys, API tokens, or Android signing credentials inside source repositories is strictly prohibited.

| Secret Item | Usage | Storage Location | Authorized Access |
| :--- | :--- | :--- | :--- |
| **Django `SECRET_KEY`** | Session signing, CSRF security | `/var/www/ryda/.env` (Mode `600`) | System User `ryda`, DevOps Lead |
| **PostgreSQL Credentials** | DB authentication | `/var/www/ryda/.env` | System User `ryda` |
| **Android Release Keystore (`.jks`)**| APK/AAB release signing | Offline Encrypted Vault / Secure CI Secret Manager | Lead Mobile Engineer |
| **Google Maps API Key** | Client map rendering | `local.properties` / Environment Var | Restricted to app SHA-1 fingerprint |
| **Firebase Service Account JSON**| FCM push notifications | `/etc/ryda/firebase_service_account.json` | System User `ryda` |

---

## 2. Secret Rotation Procedures
- **Database & Django Secret Key:** Rotated semi-annually or immediately upon team offboarding. Updates require restarting `ryda-backend` and `ryda-daphne`.
- **Google Maps API Key:** Configured with HTTP Referrer and Android Package Name (`com.ryda.app`) + SHA-1 Fingerprint restriction in Google Cloud Console.
- **Android Signing Keystore:** Primary `.jks` file backed up in three geographically separated offline encrypted USB vaults. Key passphrases managed in Bitwarden Enterprise Vault.

---

## 3. Communication Security (HTTPS & WSS)
- **Transport Security:** TLS 1.2+ mandatory for all HTTP endpoints (`https://api.ryda.bhushanparab.com`) and WebSockets (`wss://api.ryda.bhushanparab.com`). Plain HTTP redirects to HTTPS automatically.
- **Certificate Renewal:** Managed by Certbot with automated SSL renewal.

---

## 4. User Privacy & Data Protection
- **Location Storage Policy:** GPS points recorded during rides are attached exclusively to the user's account (`rider_id`). Live location streams during Club Rides are broadcast only to authorized members of that active session.
- **Account Deletion & Data Retention:**  
  Riders can initiate account deletion via `Settings` $\rightarrow$ `Delete Account` or by submitting a web request. Deletion purges user profile, auth tokens, garage vehicles, and ride history from production databases within 30 days.
