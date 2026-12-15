# Production Deployment & Rollback SOP

## 1. Governance & Authorization
> [!IMPORTANT]
> Deployments to the production server (`api.ryda.bhushanparab.com`) may ONLY be performed by authorized Lead DevOps / System Administrators during planned deployment windows.

---

## 2. Step-by-Step Production Deployment Workflow

### Step 1: Pre-Deployment Safety Checks
1. Log into production server via SSH as `devops` user.
2. Check working tree for uncommitted local changes (must be clean):
   ```bash
   cd /var/www/ryda/backend
   git status
   ```
3. Verify current active branch is `main` and check latest commit hash:
   ```bash
   git branch
   git log -1 --oneline
   ```

### Step 2: Automated Database Backup
**CRITICAL:** Always run a full database backup prior to pulling changes or executing migrations!
```bash
/var/www/ryda/scripts/db_backup.sh
```

### Step 3: Fetch & Pull Latest Verified Tag/Commit
```bash
git fetch origin main
git pull origin main
```

### Step 4: Environment & Dependency Verification
Verify virtual environment dependencies match `requirements.txt`:
```bash
/var/www/ryda/venv/bin/pip install -r requirements.txt
```

### Step 5: Run Django Migrations & Collect Static Files
```bash
/var/www/ryda/venv/bin/python manage.py migrate --noinput
/var/www/ryda/venv/bin/python manage.py collectstatic --noinput
```

### Step 6: Restart Systemd Services
```bash
sudo systemctl restart ryda-backend
sudo systemctl restart ryda-daphne
sudo systemctl restart nginx
```

### Step 7: Post-Deployment Smoke Verification
1. Verify systemd service health status:
   ```bash
   systemctl status ryda-backend ryda-daphne nginx
   ```
2. Verify REST API health check endpoint:
   ```bash
   curl -i https://api.ryda.bhushanparab.com/api/v1/auth/login/
   ```
3. Verify WebSocket handshake:
   ```bash
   wscat -c "wss://api.ryda.bhushanparab.com/ws/club-rides/test/location/"
   ```

---

## 3. Deployment Rollback Procedure (Emergency Recovery)

If post-deployment smoke tests fail or critical bugs are detected:

```bash
# 1. Revert Git codebase to previous stable commit/tag
cd /var/www/ryda/backend
git reset --hard <previous_stable_commit_hash>

# 2. Restore Database Backup (If migrations altered schema)
/var/www/ryda/venv/bin/python manage.py migrate <app_name> <previous_migration_number>
# Or execute full database restore from pre-deployment backup:
# gunzip -c /var/backups/ryda_db/pre_deploy_backup.sql.gz | psql -U ryda_db_user -d ryda_prod_db

# 3. Restart Application Services
sudo systemctl restart ryda-backend ryda-daphne nginx

# 4. Confirm System Recovery via Smoke Tests
```

---

## 4. Protected Files & Git Exclusions

### Files That Must NEVER Be Overwritten During Deployment
- `/var/www/ryda/.env` (Production secret keys & DB credentials)
- `/var/www/ryda/media/` (User uploads directory)
- `/etc/letsencrypt/` (SSL private keys and fullchain certs)

### Files Excluded from Git (`.gitignore`)
- `.env`, `*.env`
- `*.jks`, `*.keystore` (Android Release Signing Keys)
- `local.properties`
- `db.sqlite3`, `ryda_offline.db`
- `__pycache__/`, `*.pyc`
- `logs/*.log`
