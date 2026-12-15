# Backend Environment Configuration

## 1. Production Settings Overview
Production settings are isolated from development using `config/settings_prod.py` loaded via environment variable:  
`DJANGO_SETTINGS_MODULE=config.settings_prod`

---

## 2. Environment Variables Inventory (`/var/www/ryda/.env`)

```ini
# Django Core
DEBUG=False
SECRET_KEY=prod_django_secret_key_change_me_in_vault
ALLOWED_HOSTS=api.ryda.bhushanparab.com,127.0.0.1

# Database Configuration (PostgreSQL)
DB_NAME=ryda_prod_db
DB_USER=ryda_db_user
DB_PASSWORD=SecurePostgresPassword123!
DB_HOST=127.0.0.1
DB_PORT=5432

# Redis & Channels Configuration
REDIS_URL=redis://127.0.0.1:6379/0

# Media & Static Files
STATIC_ROOT=/var/www/ryda/static/
MEDIA_ROOT=/var/www/ryda/media/

# Firebase FCM Credentials Path
FIREBASE_CREDENTIALS_PATH=/etc/ryda/firebase_service_account.json
```

---

## 3. Production Security Overrides
- `DEBUG = False`
- `SECURE_SSL_REDIRECT = True`
- `SESSION_COOKIE_SECURE = True`
- `CSRF_COOKIE_SECURE = True`
- `SECURE_HSTS_SECONDS = 31536000`
- `SECURE_HSTS_INCLUDE_SUBDOMAINS = True`
- `SECURE_HSTS_PRELOAD = True`
