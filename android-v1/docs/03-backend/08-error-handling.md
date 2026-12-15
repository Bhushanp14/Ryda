# Backend Error Handling & Response Standards

## 1. Uniform Error Response Schema
All DRF REST API errors return a standardized JSON error envelope:

```json
{
  "error": {
    "code": "PERMISSION_DENIED",
    "message": "Only club leaders or admins can perform this action.",
    "details": {
      "user_role": "MEMBER",
      "required_roles": ["LEADER", "ADMIN"]
    }
  }
}
```

---

## 2. HTTP Status Code Mapping

| Status Code | Description | Typical Scenario |
| :--- | :--- | :--- |
| `200 OK` | Success | Standard GET/PUT/POST operations returning payload. |
| `201 Created` | Resource Created | Successful user registration, ride upload, or club creation. |
| `400 Bad Request` | Validation Failure | Invalid JSON body, missing required fields, or malformed GPS points. |
| `401 Unauthorized` | Invalid / Missing Token | Missing `Authorization: Token` header or expired credentials. |
| `403 Forbidden` | Permission Denied | Member attempting admin action in a club. |
| `404 Not Found` | Resource Missing | Non-existent ride ID or club ID. |
| `409 Conflict` | State Conflict | Attempting to join a completed or cancelled ride session. |
| `429 Too Many Requests` | Rate Limited | Exceeding 60 requests/minute throttling limit on login API. |
| `500 Internal Error` | Server Failure | Unhandled database error or unexpected python exception. |
