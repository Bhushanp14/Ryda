# Android Local Database & SQLite Architecture

## 1. Database Overview & Helper
The local database layer is managed by [`RydaDatabaseHelper.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/core/database/RydaDatabaseHelper.kt), an Android `SQLiteOpenHelper` singleton (`DATABASE_NAME = "ryda_offline.db"`, `DATABASE_VERSION = 12`).

It provides thread-safe access to persistent offline storage, outbox queues, and cached cloud data.

---

## 2. Table Schemas & Entities

### Table: `rides`
Stores recorded solo and club ride sessions on the device.
```sql
CREATE TABLE rides (
    id TEXT PRIMARY KEY,
    rider_id TEXT DEFAULT '',
    title TEXT NOT NULL,
    start_time TEXT NOT NULL,
    end_time TEXT,
    motorcycle_id TEXT,
    motorcycle_name TEXT,
    total_distance_meters REAL DEFAULT 0,
    moving_time_seconds INTEGER DEFAULT 0,
    elapsed_time_seconds INTEGER DEFAULT 0,
    max_speed_kmh REAL DEFAULT 0,
    avg_speed_kmh REAL DEFAULT 0,
    elevation_gain_meters REAL DEFAULT 0,
    elevation_loss_meters REAL DEFAULT 0,
    is_private INTEGER DEFAULT 1,
    status TEXT DEFAULT 'COMPLETED',
    sync_status TEXT DEFAULT 'PENDING',
    photo_uri TEXT,
    created_at TEXT NOT NULL
);
```

### Table: `gps_points`
Stores granular GPS telemetry points linked to a ride ID.
```sql
CREATE TABLE gps_points (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ride_id TEXT NOT NULL,
    latitude REAL NOT NULL,
    longitude REAL NOT NULL,
    altitude REAL DEFAULT 0,
    speed_kmh REAL DEFAULT 0,
    accuracy REAL DEFAULT 0,
    timestamp TEXT NOT NULL,
    sequence_number INTEGER NOT NULL,
    FOREIGN KEY(ride_id) REFERENCES rides(id) ON DELETE CASCADE
);
CREATE INDEX idx_gps_points_ride_seq ON gps_points(ride_id, sequence_number);
```

### Table: `sync_outbox`
Queues offline operations (rides, photos, motorcycle updates) for background synchronization.
```sql
CREATE TABLE sync_outbox (
    id TEXT PRIMARY KEY,
    rider_id TEXT DEFAULT '',
    operation_type TEXT NOT NULL,  -- RIDE_UPLOAD, PHOTO_UPLOAD, MOTORCYCLE_ADD
    payload_json TEXT NOT NULL,
    status TEXT DEFAULT 'PENDING',  -- PENDING, IN_PROGRESS, FAILED, SYNCED
    retry_count INTEGER DEFAULT 0,
    created_at TEXT NOT NULL,
    last_attempt_at TEXT
);
```

### Additional System Tables
- `rider_profile`: Single-row cache storing current user's profile, bio, active tag, and stats.
- `motorcycles`: Cached garage inventory, primary bike flag, image URIs.
- `user_achievements` & `rider_tags`: Unlocked badges and tag assignments.
- `community_posts`: Offline cached community feed items.

---

## 3. Account Isolation & Migration Strategy
- **Account Isolation:** `rider_id` columns exist on `rides`, `sync_outbox`, and `motorcycles`. SQLite queries automatically append `WHERE rider_id = ?` based on the currently authenticated user session.
- **Incremental Upgrades:** `onUpgrade` handles migrations across database versions (v1 through v12), using defensive `ALTER TABLE` statements (`ensureColumnExists`) to guarantee schema integrity.
