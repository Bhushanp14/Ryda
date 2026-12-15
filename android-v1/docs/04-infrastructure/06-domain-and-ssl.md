# Domain, DNS & SSL Certificate Management

## 1. DNS Resolution Setup
- **Domain Name:** `api.ryda.bhushanparab.com`
- **Record Type:** `A` Record pointing to Production Server Public IPv4 address.
- **TTL:** 300 seconds.

---

## 2. SSL Provisioning via Certbot & Let's Encrypt
```bash
# Provision SSL Certificate for Nginx
sudo certbot --nginx -d api.ryda.bhushanparab.com \
    --non-interactive --agree-tos -m admin@bhushanparab.com

# Verify Automatic Renewal Timer
sudo systemctl status certbot.timer

# Dry Run SSL Renewal Test
sudo certbot renew --dry-run
```

---

## 3. SSL Configuration Parameters
- **Protocols Supported:** TLS v1.2, TLS v1.3 only (SSLv3, TLS 1.0, TLS 1.1 disabled).
- **Ciphers:** High-security ECDHE-ECDSA/RSA ciphers enabled.
- **Auto-Renewal:** Certbot cron executes twice daily; Nginx reloads automatically post-renewal via hook `/etc/letsencrypt/renewal-hooks/post/nginx-reload.sh`.
