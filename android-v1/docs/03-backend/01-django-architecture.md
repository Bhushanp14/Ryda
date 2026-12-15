# Django Architecture & Backend Design

## 1. Overview
The RYDA backend is built on **Django 4.2+** and **Django REST Framework (DRF)** for HTTP REST APIs, coupled with **Django Channels 4.0+** and **Daphne (ASGI)** for asynchronous WebSocket real-time location streaming.

```
+-----------------------------------------------------------------------------------+
|                                  NGINX REVERSE PROXY                              |
+-----------------------------------------------------------------------------------+
           |                                                       |
     HTTP Requests (/api/v1/)                                WebSocket (/ws/)
           v                                                       v
+-----------------------+                               +-----------------------+
|  GUNICORN / WSGI      |                               |  DAPHNE / ASGI        |
|  (Django REST FW)     |                               |  (Django Channels)    |
+-----------------------+                               +-----------------------+
           |                                                       |
           +---------------------------+---------------------------+
                                       v
                        +------------------------------+
                        |   POSTGRESQL DATABASE        |
                        |   REDIS CHANNEL LAYER        |
                        +------------------------------+
```

---

## 2. Modular Django Apps Structure

```
ryda_backend/
├── config/
│   ├── settings.py                 # Core settings, database, channels config
│   ├── urls.py                     # Root URL routing (/api/v1/ and /ws/)
│   ├── asgi.py                     # ASGI configuration (Channels & Daphne)
│   └── wsgi.py                     # WSGI configuration (Gunicorn)
├── apps/
│   ├── authentication/             # Custom User model, Token Auth, Google OAuth
│   ├── profile_app/                # Rider profiles, tags, achievements
│   ├── rides/                      # Solo rides, batch GPS points, telemetry
│   ├── motorcycles/                # Garage inventory & bike odometer stats
│   ├── clubs/                      # Clubs, memberships, roles, invitations
│   ├── club_rides/                 # Group ride sessions, REST & WS Consumers
│   ├── community/                  # Feed posts, likes, comments
│   └── notifications/              # FCM push notification dispatcher
```

---

## 3. ASGI / WSGI Request Dispatching
- **WSGI Requests:** Static assets, REST endpoints (`/api/v1/*`), file uploads, and admin interface are handled by Gunicorn application workers.
- **ASGI Requests:** Real-time location streams (`/ws/club-rides/<session_id>/location/`) are routed through Daphne to `ClubRideConsumer` via Django Channels using **Redis** as the Channel Layer backend.
