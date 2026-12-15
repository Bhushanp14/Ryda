# Backend Database Schema & PostgreSQL Specs

## 1. Relational Database Overview
The backend uses **PostgreSQL 14+** running on Ubuntu Linux. Tables are managed via standard Django ORM migrations.

---

## 2. Core Entity Tables

```mermaid
erDiagram
    AUTH_USER ||--o{ MOTORCYCLE : owns
    AUTH_USER ||--o{ RIDE : logs
    AUTH_USER ||--o{ CLUB_MEMBER : belongs_to
    CLUB ||--o{ CLUB_MEMBER : has
    CLUB ||--o{ CLUB_RIDE_SESSION : schedules
    CLUB_RIDE_SESSION ||--o{ CLUB_RIDE_PARTICIPANT : includes
    RIDE ||--o{ GPS_POINT : contains
    MOTORCYCLE ||--o{ RIDE : assigned_to

    AUTH_USER {
        int id PK
        string username
        string email
        string password_hash
        boolean is_active
        datetime date_joined
    }
    MOTORCYCLE {
        uuid id PK
        int user_id FK
        string make
        string model
        int year
        double odometer_km
        boolean is_primary
    }
    RIDE {
        uuid id PK
        int user_id FK
        uuid motorcycle_id FK
        string title
        datetime start_time
        datetime end_time
        double total_distance_meters
        double max_speed_kmh
        double avg_speed_kmh
        double elevation_gain_meters
        string status
    }
    GPS_POINT {
        bigint id PK
        uuid ride_id FK
        double latitude
        double longitude
        double altitude
        double speed_kmh
        float accuracy
        datetime timestamp
        int sequence_number
    }
    CLUB {
        uuid id PK
        string name
        string description
        string invite_code
        datetime created_at
    }
    CLUB_RIDE_SESSION {
        uuid id PK
        uuid club_id FK
        string title
        string phase
        datetime scheduled_start_time
    }
```

---

## 3. Indexes & Migration Rules
- **Indexes:**
  - `rides(user_id, start_time DESC)` for rapid profile history fetching.
  - `gps_points(ride_id, sequence_number)` for fast polyline streaming.
  - `club_ride_participant(session_id, user_id)` for WS connection authorization checks.
- **Migration Policy:** All schema updates must be created via `./manage.py makemigrations` and tested against a database snapshot before production deployment.
