# Nginx Reverse Proxy Configuration

## 1. Production Nginx Site Configuration (`/etc/nginx/sites-available/ryda`)

```nginx
upstream django_gunicorn {
    server 127.0.0.1:8000;
}

upstream daphne_websocket {
    server 127.0.0.1:8001;
}

server {
    listen 80;
    server_name api.ryda.bhushanparab.com;
    return 301 https://$host$request_uri;
}

server {
    listen 443 ssl http2;
    server_name api.ryda.bhushanparab.com;

    ssl_certificate /etc/letsencrypt/live/api.ryda.bhushanparab.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/api.ryda.bhushanparab.com/privkey.pem;
    include /etc/letsencrypt/options-ssl-nginx.conf;
    ssl_dhparam /etc/letsencrypt/ssl-dhparams.pem;

    client_max_body_size 20M;

    # Static & Media Files
    location /static/ {
        alias /var/www/ryda/static/;
        expires 30d;
        add_header Cache-Control "public, no-transform";
    }

    location /media/ {
        alias /var/www/ryda/media/;
        expires 7d;
        add_header Cache-Control "public, no-transform";
    }

    # REST API Requests
    location / {
        proxy_pass http://django_gunicorn;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # WebSocket Upgrade Block
    location /ws/ {
        proxy_pass http://daphne_websocket;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "Upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_read_timeout 86400s;
        proxy_send_timeout 86400s;
    }
}
```
