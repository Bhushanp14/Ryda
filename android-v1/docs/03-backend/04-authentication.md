# Backend Authentication & Security Controls

## 1. Authentication Lifecycle
RYDA uses DRF's **TokenAuthentication** scheme (`rest_framework.authtoken.models.Token`).

```
[ User Register / Login ] ---> [ Server Generates 40-char Hex Token ]
                                              |
                                  (Returned in JSON Payload)
                                              |
                                  (Saved in Android DataStore)
                                              |
                                  [ Header Attached to HTTP/WSS ]
                                  Authorization: Token <token_key>
```

---

## 2. Token Refresh & Expiration
- Tokens persist until explicitly invalidated by user logout (`POST /api/v1/auth/logout/`) or password reset.
- Token rotation can be triggered by server administrators if a credential leak is suspected.

---

## 3. Permission Classes & Security Headers
- **Default Permission:** `IsAuthenticated` enforces auth on all endpoints by default.
- **Custom Permissions:**
  - `IsClubAdmin`: Verifies caller has `LEADER` or `ADMIN` role in target club before allowing modification of club details or ride session state transitions.
  - `IsOwner`: Verifies ride or motorcycle record belongs to requesting `user_id`.
- **Security Headers:**
  - `Strict-Transport-Security: max-age=31536000; includeSubDomains` (HSTS)
  - `X-Content-Type-Options: nosniff`
  - `X-Frame-Options: DENY`
