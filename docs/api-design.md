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

## 3. Gateway Compatibility
The Spring Cloud version keeps the public HTTP contract stable. The frontend continues to call `/api/v1/**`; Gateway performs routing without changing Axios `baseURL`.

- Gateway entry: `http://127.0.0.1:8080`
- Auth service: `dou-review-auth-service`, port `8081`
- Content service: `dou-review-content-service`, port `8082`
- Review service: `dou-review-review-service`, port `8083`
- Interaction service: `dou-review-interaction-service`, port `8084`
- Search service: `dou-review-search-service`, port `8085`
- Recommend service: `dou-review-recommend-service`, port `8086`
- Admin service: `dou-review-admin-service`, port `8087`
- AI service: `dou-review-ai-service`, port `8088`
- Gateway injects trusted downstream headers after JWT validation:
  - `X-User-Id`
  - `X-Role-Code`
  - `X-Request-Id`

Current Cloud route ownership:
- `POST /api/v1/user/auth/login` -> auth-service
- `POST /api/v1/user/auth/register` -> auth-service
- `POST /api/v1/user/auth/sms-code` -> auth-service
- `POST /api/v1/user/auth/sms-login` -> auth-service
- `POST /api/v1/user/auth/refresh` -> auth-service
- `GET /api/v1/user/auth/me` -> auth-service
- `GET /api/v1/user/movies` -> content-service
- `GET /api/v1/user/movies/{movieId}` -> content-service
- `GET/POST/PUT /api/v1/admin/movies/**` -> content-service
- `GET /api/v1/user/movies/{movieId}/reviews` -> review-service
- `POST /api/v1/user/reviews` -> review-service
- `GET /api/v1/user/reviews/**` -> review-service
- `GET/PUT /api/v1/admin/reviews/**` -> review-service
- `POST/DELETE /api/v1/user/interactions/**` -> interaction-service
- `POST /api/v1/user/reports` -> interaction-service
- `GET/PUT /api/v1/user/notifications/**` -> interaction-service
- `GET /api/v1/user/search` -> search-service
- `POST /api/v1/admin/search/reindex` -> search-service
- `GET /api/v1/user/recommendations` -> recommend-service
- `GET /api/v1/admin/dashboard/**` -> admin-service
- `GET/PUT /api/v1/admin/users/**` -> admin-service
- `GET/POST/PUT /api/v1/admin/permissions/**` -> admin-service
- `GET /api/v1/admin/logs/**` -> admin-service
- `GET/PUT /api/v1/admin/reports/**` -> admin-service
- `GET /api/v1/admin/config/**` -> admin-service
- `GET /api/v1/admin/analytics/**` -> admin-service
- `POST /api/v1/user/ai/movie-advice` -> ai-service
- `POST /api/v1/user/ai/review-assist` -> ai-service
- `POST /api/v1/admin/ai/moderation-summary` -> ai-service
- `GET /api/v1/admin/ai/usage` -> ai-service
- Unmatched `/api/v1/**` APIs are not routed; new APIs must be explicitly owned by a Cloud service and Gateway route.

## 4. User-Side APIs
- `POST /api/v1/user/auth/register`
- `POST /api/v1/user/auth/login`
- `POST /api/v1/user/auth/sms-code`
- `POST /api/v1/user/auth/sms-login`
- `POST /api/v1/user/auth/refresh`
- `POST /api/v1/user/auth/logout`
- `GET /api/v1/user/auth/me`
- `PUT /api/v1/user/auth/profile`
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
  - Notification read APIs are served by interaction-service.
- `POST /api/v1/user/ai/movie-advice`
  - Body: `{ "mood": "想看安静但有余味的电影", "genres": ["剧情"], "keywords": "亲情", "durationPreference": "两小时以内", "audience": "个人观看" }`
  - Returns movie suggestions, reasons, fit notes, confidence labels, viewing tips, and an `aiAvailable` flag.
- `POST /api/v1/user/ai/review-assist`
  - Body: `{ "movieId": 1, "rating": 8, "draftContent": "影评草稿", "assistType": "OUTLINE" }`
  - `assistType`: `OUTLINE`, `POLISH`, `TITLE`, or `RISK`.
  - Returns title suggestions, writing outline, polished content, risk tips, and an `aiAvailable` flag.

## 5. Admin-Side APIs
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
- `POST /api/v1/admin/search/reindex`
- `POST /api/v1/admin/ai/moderation-summary`
  - Body: `{ "reviewId": 1 }` or `{ "reportId": 1 }`
  - Returns summary, risk level, risk reasons, suggested action, admin note, and an `aiAvailable` flag.
- `GET /api/v1/admin/ai/usage`
  - Returns today's AI calls, failures, average latency, and calls grouped by scenario.

Admin role rules:
- dashboard: `ADMIN_SUPER`, `ADMIN_CONTENT`, `ADMIN_REVIEW`, `ADMIN_USER`, `ADMIN_AUDIT`
- users: `ADMIN_SUPER`, `ADMIN_USER`
- permissions: `ADMIN_SUPER`
- logs: `ADMIN_SUPER`, `ADMIN_AUDIT`
- reports: `ADMIN_SUPER`, `ADMIN_CONTENT`, `ADMIN_REVIEW`
- config: `ADMIN_SUPER`, `ADMIN_CONTENT`
- analytics: `ADMIN_SUPER`
- admin AI: `ADMIN_SUPER`, `ADMIN_CONTENT`, `ADMIN_REVIEW`, `ADMIN_AUDIT`

## 6. Status Conventions
- Movie status: `1` published, `0` offline.
- Review status: `0` pending, `1` approved, `2` rejected.
- Report status: `0` pending, `1` accepted, `2` rejected.

## 7. SMS Authentication
- `POST /api/v1/user/auth/sms-code`
  - Body: `{ "mobile": "13800000000", "scene": "LOGIN" }`
  - `scene`: `LOGIN` or `REGISTER`.
  - Verification codes are valid for 5 minutes and can be requested once per 60 seconds for the same mobile and scene.
- `POST /api/v1/user/auth/sms-login`
  - Body: `{ "mobile": "13800000000", "code": "123456" }`
  - Existing users receive normal JWT tokens.
  - New mobiles are registered as `USER` and can continue logging in by SMS code.
- `POST /api/v1/user/auth/register`
  - Body: `{ "mobile": "13800000000", "code": "123456", "nickname": "viewer", "password": "Demo123456" }`
  - `password` is optional. If provided, it must be 8-32 characters and contain both letters and digits.
- `PUT /api/v1/user/auth/profile`
  - Body: `{ "nickname": "new_name" }`
  - Updates the current logged-in user's display name.

## 8. Search Operations
- `GET /api/v1/user/search`
  - Uses Elasticsearch first and falls back to MySQL when Elasticsearch is unavailable.
- `POST /api/v1/admin/search/reindex`
  - Rebuilds movie and approved review documents into Elasticsearch.
  - Requires an admin token with `ADMIN_SUPER` or `ADMIN_CONTENT`.
- `GET /api/v1/user/recommendations`
  - Returns Redis-cached recommendation results based on movie score and user behavior feedback.
  - Requires a user or admin access token.

## 9. AI Operations
- AI is always called through `dou-review-ai-service`; frontend code never calls DeepSeek directly and never stores the API key.
- Runtime configuration:
  - `DEEPSEEK_API_KEY`
  - `DEEPSEEK_BASE_URL` (default `https://api.deepseek.com`)
  - `DEEPSEEK_MODEL` (default `deepseek-v4-pro`)
  - `AI_FEATURE_ENABLED` (default `true`)
- When the key is missing or the upstream provider fails, the service returns a structured fallback response with `aiAvailable=false`; normal search, recommendation, review submission, and admin moderation still work.
- AI request logs are stored in `ai_interaction_log` with summarized input/output only, not full sensitive long text.
