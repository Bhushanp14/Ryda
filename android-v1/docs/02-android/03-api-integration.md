# Android API Integration & Retrofit Layer

## 1. Networking Infrastructure
RYDA V1 communicates with the Django REST backend using **Retrofit 2**, **OkHttp 4**, and **kotlinx.serialization**.

The HTTP networking stack is built via [`RetrofitBuilder.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/core/network/RetrofitBuilder.kt).

### Production Fail-Closed Rules
In `release` builds (`BuildConfig.IS_PRODUCTION == true`), `RetrofitBuilder` enforces strict validation on the API URL:
- Scheme MUST be `https`
- Host MUST be exactly `api.ryda.bhushanparab.com`
- Port MUST be standard HTTPS `443`
- Path MUST start with `/api/v1/`

If any rule is violated, `RetrofitBuilder` throws an `IllegalStateException`, failing closed to protect user credentials.

---

## 2. Authentication Interceptor (`AuthInterceptor`)
Every outgoing HTTP request passes through [`AuthInterceptor.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/core/network/AuthInterceptor.kt):
1. Reads token synchronously from `TokenDataStore`.
2. If token exists, appends header: `Authorization: Token <token_string>`.
3. Passes request to OkHttp chain.

---

## 3. Core API Endpoints Summary ([`RydaApiService.kt`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/core/network/RydaApiService.kt))

| Category | HTTP Method | Endpoint Path | Description |
| :--- | :---: | :--- | :--- |
| **Auth** | `POST` | `/api/v1/auth/register/` | Register new user account |
| **Auth** | `POST` | `/api/v1/auth/login/` | Obtain token credentials |
| **Auth** | `POST` | `/api/v1/auth/google/` | Google Credential Manager login |
| **Profile** | `GET` / `PUT` | `/api/v1/profile/` | Fetch/update rider profile & tags |
| **Rides** | `GET` / `POST` | `/api/v1/rides/` | List or upload solo rides |
| **Rides** | `POST` | `/api/v1/rides/{id}/batch_points/` | Upload chunked GPS telemetry points |
| **Rides** | `POST` | `/api/v1/rides/{id}/complete/` | Finalize ride recording status |
| **Garage** | `GET` / `POST` | `/api/v1/motorcycles/` | Fetch or add bikes to garage |
| **Clubs** | `GET` / `POST` | `/api/v1/clubs/` | Discover or create riding clubs |
| **Clubs** | `POST` | `/api/v1/clubs/{id}/rides/` | Schedule new Club Ride session |
| **Club Rides** | `POST` | `/api/v1/club-rides/{id}/join/` | RSVP/Join a club ride session |
| **Club Rides** | `POST` | `/api/v1/club-rides/{id}/ready/` | Admin marks ride session ready |
| **Club Rides** | `POST` | `/api/v1/club-rides/{id}/start/` | Admin starts live ride session |
| **Club Rides** | `POST` | `/api/v1/club-rides/{id}/complete/` | Admin completes ride session |
| **Community** | `GET` / `POST` | `/api/v1/community/posts/` | Fetch feed or create post |
| **Community** | `POST` | `/api/v1/community/posts/{id}/like/` | Toggle like on community post |

---

## 4. Custom Serialization (`LenientIdSerializer`)
Due to legacy backend IDs varying between integers and UUID strings, [`LenientIdSerializer`](file:///E:/Ryda/android-v1/app/src/main/kotlin/com/ryda/app/core/network/RydaApiService.kt#L13-L37) safely parses any JSON primitive (numeric or string) into a clean string representation, preventing crash bugs during JSON deserialization.
