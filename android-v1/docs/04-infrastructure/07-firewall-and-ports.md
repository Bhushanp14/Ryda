# Firewall & Network Port Rules

## 1. UFW Firewall Configuration
The production server uses **UFW (Uncomplicated Firewall)** configured with default DENY incoming policy.

```bash
# Enable UFW Firewall
sudo ufw default deny incoming
sudo ufw default allow outgoing

# Allow Essential Public Services
sudo ufw allow 22/tcp comment 'SSH Remote Access'
sudo ufw allow 80/tcp comment 'HTTP Certbot Redirection'
sudo ufw allow 443/tcp comment 'HTTPS / WSS API Gateway'

# Enable Firewall
sudo ufw enable
```

---

## 2. Port Binding Matrix

| Port | Service | Listener Interface | Access Scope | Notes |
| :--- | :--- | :--- | :--- | :--- |
| `22` | OpenSSH | All (`0.0.0.0`) | Restricted via SSH Key | Public SSH administration |
| `80` | Nginx HTTP | All (`0.0.0.0`) | Public | Redirects 301 to HTTPS |
| `443` | Nginx HTTPS / WSS | All (`0.0.0.0`) | Public | Main API and WebSocket gateway |
| `5432` | PostgreSQL DB | Localhost (`127.0.0.1`) | Internal Only | Blocked from public access |
| `6379` | Redis Broker | Localhost (`127.0.0.1`) | Internal Only | Blocked from public access |
| `8000` | Gunicorn WSGI | Localhost (`127.0.0.1`) | Internal Only | Proxy target for Nginx REST |
| `8001` | Daphne ASGI | Localhost (`127.0.0.1`) | Internal Only | Proxy target for Nginx WebSockets |
