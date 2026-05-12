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
- `POST /api/v1/user/auth/refresh`
- `POST /api/v1/user/auth/logout`
- `GET /api/v1/user/auth/me`
- `GET /api/v1/user/movies`
- `GET /api/v1/user/movies/{id}`
- `GET /api/v1/user/movies/{id}/reviews`
- `POST /api/v1/user/reviews`
- `GET /api/v1/user/reviews/{id}`
- `POST /api/v1/user/reviews/comments`
- `GET /api/v1/user/reviews/{id}/comments`
- `POST /api/v1/user/interactions/likes`
- `DELETE /api/v1/user/interactions/likes/{reviewId}`
- `POST /api/v1/user/interactions/favorites`
- `DELETE /api/v1/user/interactions/favorites/{reviewId}`
- `POST /api/v1/user/interactions/follows`
- `DELETE /api/v1/user/interactions/follows/{followingId}`
- `POST /api/v1/user/reports`
- `GET /api/v1/user/search`
- `GET /api/v1/user/recommendations`
- `GET /api/v1/user/notifications`
- `GET /api/v1/user/notifications/unread-count`
- `PUT /api/v1/user/notifications/{id}/read`

## 4. Admin-Side APIs
- `GET /api/v1/admin/dashboard/metrics`
- `GET /api/v1/admin/users`
- `PUT /api/v1/admin/users/{id}/status`
- `GET /api/v1/admin/movies`
- `GET /api/v1/admin/movies/{id}`
- `POST /api/v1/admin/movies`
- `PUT /api/v1/admin/movies/{id}`
- `PUT /api/v1/admin/movies/{id}/status`
- `GET /api/v1/admin/reviews`
- `PUT /api/v1/admin/reviews/{id}/moderate`
- `GET /api/v1/admin/reports`
- `PUT /api/v1/admin/reports/{id}/decision`
- `GET /api/v1/admin/permissions/roles`
- `GET /api/v1/admin/permissions`
- `GET /api/v1/admin/config/sensitive-words`
- `GET /api/v1/admin/logs/operations`
- `GET /api/v1/admin/analytics/overview`

## 5. Status Conventions
- Movie status: `1` published, `0` offline.
- Review status: `0` pending, `1` approved, `2` rejected.
- Report status: `0` pending, `1` accepted, `2` rejected.
