# API Design

## 1. Global Rules
- Base path: `/api/v1`
- Media type: `application/json`
- Auth: `Authorization: Bearer <jwt>`
- Response wrapper: `Result<T>`

## 2. Result Schema
```json
{
  "code": 0,
  "message": "OK",
  "data": {},
  "traceId": "uuid",
  "timestamp": "2026-04-04T00:00:00Z"
}
```

## 3. User-Side APIs
- `POST /api/v1/user/auth/register`
- `POST /api/v1/user/auth/login`
- `GET /api/v1/user/movies`
- `GET /api/v1/user/movies/{id}`
- `POST /api/v1/user/reviews`
- `GET /api/v1/user/reviews/{id}`
- `POST /api/v1/user/interactions/likes`
- `POST /api/v1/user/interactions/favorites`
- `POST /api/v1/user/reports`
- `GET /api/v1/user/search`
- `GET /api/v1/user/recommendations`
- `GET /api/v1/user/notifications`

## 4. Admin-Side APIs
- `GET /api/v1/admin/dashboard/metrics`
- `GET /api/v1/admin/users`
- `PUT /api/v1/admin/users/{id}/status`
- `GET /api/v1/admin/movies`
- `POST /api/v1/admin/movies`
- `PUT /api/v1/admin/reviews/{id}/moderate`
- `GET /api/v1/admin/reports`
- `PUT /api/v1/admin/reports/{id}/decision`
- `GET /api/v1/admin/permissions/roles`
- `GET /api/v1/admin/logs/operations`
