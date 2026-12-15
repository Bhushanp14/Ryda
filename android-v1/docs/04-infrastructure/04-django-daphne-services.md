# Systemd Services: Gunicorn & Daphne

## 1. Gunicorn Service (`/etc/systemd/system/ryda-backend.service`)

```ini
[Unit]
Description=RYDA Django Gunicorn Application Daemon
After=network.target postgresql.service redis.service

[Service]
User=ryda
Group=ryda
WorkingDirectory=/var/www/ryda/backend
EnvironmentFile=/var/www/ryda/.env
ExecStart=/var/www/ryda/venv/bin/gunicorn \
    --workers 4 \
    --bind 127.0.0.1:8000 \
    --access-logfile /var/www/ryda/logs/gunicorn-access.log \
    --error-logfile /var/www/ryda/logs/gunicorn-error.log \
    config.wsgi:application

Restart=always
RestartSec=3

[Install]
WantedBy=multi-user.target
```

---

## 2. Daphne Service (`/etc/systemd/system/ryda-daphne.service`)

```ini
[Unit]
Description=RYDA Django Daphne ASGI Daemon (WebSockets)
After=network.target postgresql.service redis.service

[Service]
User=ryda
Group=ryda
WorkingDirectory=/var/www/ryda/backend
EnvironmentFile=/var/www/ryda/.env
ExecStart=/var/www/ryda/venv/bin/daphne \
    -b 127.0.0.1 -p 8001 \
    --access-log /var/www/ryda/logs/daphne-access.log \
    config.asgi:application

Restart=always
RestartSec=3

[Install]
WantedBy=multi-user.target
```

---

## 3. Service Control Commands
```bash
# Reload Systemd Configuration
sudo systemctl daemon-reload

# Enable Services on Boot
sudo systemctl enable ryda-backend ryda-daphne nginx

# Start / Restart Services
sudo systemctl restart ryda-backend
sudo systemctl restart ryda-daphne
sudo systemctl restart nginx
```
