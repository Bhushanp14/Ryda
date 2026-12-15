# Monitoring, Log Inspection & Incident Management

## 1. Production Log Inspection Matrix

| Subsystem | Log File Location | Inspection Command |
| :--- | :--- | :--- |
| **Django REST API** | `/var/www/ryda/logs/gunicorn-error.log` | `tail -f /var/www/ryda/logs/gunicorn-error.log` |
| **Gunicorn Access** | `/var/www/ryda/logs/gunicorn-access.log` | `tail -f /var/www/ryda/logs/gunicorn-access.log` |
| **Daphne WebSocket** | `/var/www/ryda/logs/daphne-access.log` | `tail -f /var/www/ryda/logs/daphne-access.log` |
| **Nginx Access & Error**| `/var/log/nginx/access.log` & `error.log` | `tail -f /var/log/nginx/error.log` |
| **PostgreSQL Error** | `/var/log/postgresql/postgresql-14-main.log` | `tail -f /var/log/postgresql/postgresql-14-main.log` |
| **Redis Broker** | `/var/log/redis/redis-server.log` | `tail -f /var/log/redis/redis-server.log` |
| **Database Backups** | `/var/www/ryda/logs/backup.log` | `cat /var/www/ryda/logs/backup.log` |

---

## 2. Server Resource Monitoring Commands

```bash
# Check CPU, RAM, and Process Usage
htop

# Check Disk Storage Space & Inodes
df -h
df -i

# Inspect Failed Systemd Services
systemctl --failed

# Monitor Active Network Connections & WS Ports
netstat -tulpn | grep -E '8000|8001|5432|6379'
```

---

## 3. Trouble Investigation SOPs

### 1. Investigating Failed API Requests (5xx Errors)
```bash
grep "HTTP/1.1\" 500" /var/log/nginx/access.log | tail -n 20
grep -i "Traceback" /var/www/ryda/logs/gunicorn-error.log -A 10
```

### 2. Investigating Unexpected WebSocket Disconnections
```bash
grep -i "websocket disconnected" /var/www/ryda/logs/daphne-access.log | tail -n 30
```

### 3. Service Restart SOP (Service Outage Recovery)
```bash
# Restart Services in Order: DB -> Broker -> Application -> Proxy
sudo systemctl restart postgresql redis
sudo systemctl restart ryda-backend ryda-daphne
sudo systemctl restart nginx
```

---

## 4. Incident Severity Classification & Escalation Matrix

| Severity Level | Definition | Example Scenario | Initial Response Time | Resolution Target | Action / Escalation |
| :--- | :--- | :--- | :---: | :---: | :--- |
| **Critical (P0)** | Whole system down or data corruption | Nginx/Gunicorn offline, DB corruption | $< 15\text{ mins}$ | $< 2\text{ hours}$ | Page Lead DevOps & Backend Lead. Execute Rollback if needed. |
| **High (P1)** | Key functionality broken for all users | Login API or WebSocket server failing | $< 30\text{ mins}$ | $< 4\text{ hours}$ | On-call engineer inspects logs and restarts affected service. |
| **Medium (P2)** | Feature partially degraded | Image uploads failing on 3G network | $< 2\text{ hours}$ | $< 24\text{ hours}$ | Issue logged in Bug Register; hotfix prepared for next release. |
| **Low (P3)** | Minor inconvenience / cosmetic | Typo in screen banner or minor chart glitch | $< 24\text{ hours}$ | Next Sprint | Defer to regular release schedule. |
