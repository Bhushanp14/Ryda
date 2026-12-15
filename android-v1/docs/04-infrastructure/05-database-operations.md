# Database Operations, Backup & Restoration

## 1. Automated PostgreSQL Backup Script (`/var/www/ryda/scripts/db_backup.sh`)

```bash
#!/usr/bin/env bash
set -euo pipefail

BACKUP_DIR="/var/backups/ryda_db"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
FILENAME="ryda_prod_db_${TIMESTAMP}.sql.gz"

mkdir -p "${BACKUP_DIR}"

# Dump and compress PostgreSQL database
pg_dump -U ryda_db_user -h 127.0.0.1 ryda_prod_db | gzip > "${BACKUP_DIR}/${FILENAME}"

# Retain backups for 14 days, delete older backups
find "${BACKUP_DIR}" -name "ryda_prod_db_*.sql.gz" -mtime +14 -delete

echo "Database backup completed successfully: ${FILENAME}"
```

### Cron Schedule (`/etc/cron.d/ryda_db_backup`)
```cron
# Run daily at 02:00 AM
0 2 * * * root /var/www/ryda/scripts/db_backup.sh >> /var/www/ryda/logs/backup.log 2>&1
```

---

## 2. Database Restoration Procedure
To restore the production database from a compressed backup:

```bash
# 1. Stop background services to prevent write locks
sudo systemctl stop ryda-backend ryda-daphne

# 2. Drop and recreate production database
sudo -u postgres psql -c "DROP DATABASE ryda_prod_db;"
sudo -u postgres psql -c "CREATE DATABASE ryda_prod_db OWNER ryda_db_user;"

# 3. Restore schema and data from backup file
gunzip -c /var/backups/ryda_db/ryda_prod_db_20250330_020000.sql.gz | psql -U ryda_db_user -h 127.0.0.1 -d ryda_prod_db

# 4. Restart backend services
sudo systemctl start ryda-backend ryda-daphne
```
