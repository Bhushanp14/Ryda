# Ubuntu Server Setup & Package Environment

## 1. Directory Structure

```
/var/www/ryda/
├── backend/                        # Django backend repository checkout
│   ├── config/
│   ├── apps/
│   └── manage.py
├── venv/                           # Python 3.10 virtual environment
├── static/                         # Static assets collected via collectstatic
├── media/                          # Uploaded photos & avatars
└── logs/                           # Django, Gunicorn, Daphne application logs
```

---

## 2. System Packages & Python Environment
```bash
# Core System Package Installation
sudo apt update && sudo apt upgrade -y
sudo apt install -y python3-pip python3-venv python3-dev \
    postgresql postgresql-contrib redis-server nginx \
    git curl ufw certbot python3-certbot-nginx

# System User Creation
sudo useradd -rs /bin/false ryda
sudo chown -R ryda:ryda /var/www/ryda

# Virtual Environment Setup
cd /var/www/ryda
sudo -u ryda python3 -m venv venv
sudo -u ryda /var/www/ryda/venv/bin/pip install --upgrade pip
sudo -u ryda /var/www/ryda/venv/bin/pip install -r backend/requirements.txt
```
