# Backend API & Endpoint Test Suite

## 1. Automated REST API Verification Scripts
API endpoints are validated using **Postman** collection runners and Python `pytest` suites.

---

## 2. API Test Specifications

### 1. Endpoint Rate Limiting Test
- **Target:** `POST /api/v1/auth/login/`
- **Procedure:** Execute 70 POST requests within 60 seconds from single IP address.
- **Expected Result:** Requests 1-60 return HTTP 200/400; request 61+ returns `HTTP 429 Too Many Requests`.

### 2. Invalid Token Verification
- **Target:** `GET /api/v1/profile/`
- **Procedure:** Supply header `Authorization: Token invalid_token_12345`.
- **Expected Result:** `HTTP 401 Unauthorized` with JSON error payload:
  ```json
  { "error": { "code": "INVALID_TOKEN", "message": "Invalid authentication token." } }
  ```

### 3. Large Telemetry Batch Payload Test
- **Target:** `POST /api/v1/rides/{id}/batch_points/`
- **Procedure:** Send batch request containing 1,000 GPS point objects in single array.
- **Expected Result:** Server processes payload within $< 800\text{ms}$ and returns `HTTP 200 OK`.
