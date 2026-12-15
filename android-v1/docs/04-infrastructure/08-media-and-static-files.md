# Media & Static Files Management

## 1. File Storage Paths
- **Static Assets (`STATIC_ROOT`):** `/var/www/ryda/static/`
  - Aggregated via `python manage.py collectstatic --noinput`.
  - Includes Django admin CSS/JS, API documentation assets, default avatars.
- **Media Uploads (`MEDIA_ROOT`):** `/var/www/ryda/media/`
  - Uploaded user profile photos, motorcycle images, ride photos, community post attachments.

---

## 2. Directory Permissions & Web Serving
- Owned by system user `ryda:ryda` with permissions `755` for directories and `644` for files.
- Nginx serves static and media assets directly via alias blocks, bypassing Python application workers to optimize throughput.

---

## 3. Media Backup Strategy
- Media folder `/var/www/ryda/media/` is included in nightly incremental backups synced to offsite storage via `rsync`.
```bash
# Backup Media Directory Command
rsync -avz --delete /var/www/ryda/media/ backupuser@backup.storage.internal:/backups/ryda/media/
```
