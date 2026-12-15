# Django REST API Documentation

## 1. Authentication Headers
All protected API endpoints require HTTP Token Authentication:
`Authorization: Token <token_key>`

---

## 2. Core API Endpoints

### 1. User Authentication
#### `POST /api/v1/auth/login/`
- **Request:**
  ```json
  {
    "username": "rider_bhushan",
    "password": "SecurePassword123!"
  }
  ```
- **Response (200 OK):**
  ```json
  {
    "token": "e4d7f8a9b2c1d3e5f6a7b8c9d0e1f2a3",
    "user_id": 42,
    "username": "rider_bhushan",
    "email": "bhushan@example.com",
    "email_verified": true
  }
  ```

---

### 2. Solo Ride Management
#### `POST /api/v1/rides/`
- **Request:**
  ```json
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "title": "Evening Western Ghats Run",
    "start_time": "2025-03-30T16:00:00Z",
    "end_time": "2025-03-30T18:30:00Z",
    "motorcycle": "b2c3d4e5-f6a7-8b9c-0d1e-2f3a4b5c6d7e",
    "total_distance_meters": 124500.0,
    "moving_time_seconds": 7200,
    "elapsed_time_seconds": 9000,
    "max_speed_kmh": 118.5,
    "avg_speed_kmh": 62.25,
    "elevation_gain_meters": 1420.0,
    "is_private": false
  }
  ```

#### `POST /api/v1/rides/{id}/batch_points/`
- Uploads compressed GPS telemetry array:
  ```json
  {
    "batch_id": "b1-001",
    "batch_index": 0,
    "sequence_start": 0,
    "sequence_end": 2,
    "points": [
      {
        "latitude": 18.52043,
        "longitude": 73.85674,
        "altitude": 560.2,
        "speed_kmh": 64.5,
        "accuracy": 3.8,
        "timestamp": "2025-03-30T16:00:05Z",
        "sequence_number": 0
      }
    ]
  }
  ```

---

### 3. Club Ride Operations
#### `POST /api/v1/club-rides/{id}/join/`
- **Response (200 OK):**
  ```json
  {
    "status": "JOINED",
    "session_id": "c101-4433-8822",
    "user_id": 42,
    "message": "Successfully RSVP'd for Club Ride"
  }
  ```
