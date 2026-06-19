# 接口设计

## 1. 通用约定
- 统一前缀：`/api/v1`
- 数据格式：`application/json`
- 鉴权方式：`Authorization: Bearer <jwt>`
- 统一响应：`Result<T>`

```json
{
  "code": 0,
  "message": "OK",
  "data": {},
  "traceId": "uuid",
  "timestamp": "2026-04-04T00:00:00Z"
}
```

## 2. Gateway 路由归属
- Gateway 地址：`http://127.0.0.1:8080`
- 前端只调用 `/api/v1/**`，不直接访问具体业务服务。
- Gateway 校验 JWT 后向下游传递：
  - `X-User-Id`
  - `X-Role-Code`
  - `X-Request-Id`

当前路由归属：
- `POST /api/v1/user/auth/login` -> `dou-review-auth-service`
- `POST /api/v1/user/auth/register` -> `dou-review-auth-service`
- `POST /api/v1/user/auth/sms-code` -> `dou-review-auth-service`
- `POST /api/v1/user/auth/sms-login` -> `dou-review-auth-service`
- `POST /api/v1/user/auth/refresh` -> `dou-review-auth-service`
- `GET /api/v1/user/auth/me` -> `dou-review-auth-service`
- `GET /api/v1/user/movies` -> `dou-review-content-service`
- `GET /api/v1/user/movies/{movieId}` -> `dou-review-content-service`
- `GET /api/v1/user/movies/{movieId}/reviews` -> `dou-review-review-service`
- `GET/POST/PUT /api/v1/admin/movies/**` -> `dou-review-content-service`
- `POST /api/v1/admin/movies/import/tmdb/top-rated` -> `dou-review-content-service`
- `POST /api/v1/user/reviews` -> `dou-review-review-service`
- `GET /api/v1/user/reviews/**` -> `dou-review-review-service`
- `GET/PUT /api/v1/admin/reviews/**` -> `dou-review-review-service`
- `POST/DELETE /api/v1/user/interactions/**` -> `dou-review-interaction-service`
- `POST /api/v1/user/reports` -> `dou-review-interaction-service`
- `GET/PUT /api/v1/user/notifications/**` -> `dou-review-interaction-service`
- `GET /api/v1/user/search` -> `dou-review-search-service`
- `POST /api/v1/admin/search/reindex` -> `dou-review-search-service`
- `GET /api/v1/user/recommendations` -> `dou-review-recommend-service`
- `GET /api/v1/admin/dashboard/**` -> `dou-review-admin-service`
- `GET/PUT /api/v1/admin/users/**` -> `dou-review-admin-service`
- `GET/POST/PUT /api/v1/admin/permissions/**` -> `dou-review-admin-service`
- `GET /api/v1/admin/logs/**` -> `dou-review-admin-service`
- `GET/PUT /api/v1/admin/reports/**` -> `dou-review-admin-service`
- `GET /api/v1/admin/config/**` -> `dou-review-admin-service`
- `GET /api/v1/admin/analytics/**` -> `dou-review-admin-service`
- `POST /api/v1/user/ai/movie-advice` -> `dou-review-ai-service`
- `POST /api/v1/user/ai/review-assist` -> `dou-review-ai-service`
- `POST /api/v1/admin/ai/moderation-summary` -> `dou-review-ai-service`
- `GET /api/v1/admin/ai/usage` -> `dou-review-ai-service`

未声明的 `/api/v1/**` 不再回退到单体，必须显式配置 Gateway 路由。

## 3. 用户端接口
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
  - 返回电影来源和图片字段：`posterPath`、`posterUrl`、`backdropPath`、`backdropUrl`、`sourceProvider`、`sourceId`、`sourceUrl`、`sourceRank`。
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
  - 优先使用 Elasticsearch，失败时降级到 MySQL。
  - 搜索结果包含 `posterUrl`，用于展示真实电影海报。
- `GET /api/v1/user/recommendations`
- `GET /api/v1/user/notifications`
- `GET /api/v1/user/notifications/unread-count`
- `PUT /api/v1/user/notifications/{id}/read`
- `DELETE /api/v1/user/notifications/{id}`
  - 仅允许删除当前用户自己的已读消息；未读消息需先标记已读。
- `DELETE /api/v1/user/notifications/read`
  - 清空当前用户所有已读消息，返回删除数量。
- `POST /api/v1/user/ai/movie-advice`
  - 示例请求：`{ "mood": "想看安静但有余味的电影", "genres": ["剧情"], "keywords": "亲情", "durationPreference": "两小时以内", "audience": "个人观看" }`
- `POST /api/v1/user/ai/movie-insight`
  - 示例请求：`{ "movieId": 1, "focus": "写影评切入" }`
  - 返回：`aiAvailable`、`summary`、`themes`、`reviewAngles`、`watchTips`、`spoilerWarning`。
- `POST /api/v1/user/ai/review-assist`
  - 示例请求：`{ "movieId": 1, "rating": 8, "draftContent": "影评草稿", "assistType": "OUTLINE" }`

## 4. 管理端接口
- `GET /api/v1/admin/dashboard/metrics`
- `GET /api/v1/admin/users`
- `PUT /api/v1/admin/users/{id}/status`
- `GET /api/v1/admin/movies`
- `GET /api/v1/admin/movies/{id}`
- `POST /api/v1/admin/movies`
- `PUT /api/v1/admin/movies/{id}`
- `PUT /api/v1/admin/movies/{id}/status`
- `POST /api/v1/admin/movies/import/tmdb/top-rated`
  - 示例请求：`{ "limit": 250, "language": "zh-CN" }`
  - `limit` 支持 `100` 或 `250`。
  - 需要配置 `TMDB_READ_ACCESS_TOKEN`。
  - 按 `(sourceProvider=TMDB, sourceId=<tmdb movie id>)` 幂等更新。
  - 返回：`{ "added": 0, "updated": 0, "skipped": 0, "failures": [] }`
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
- `GET /api/v1/admin/ai/usage`

## 5. 状态约定
- 电影状态：`1` 上架，`0` 下架。
- 影评状态：`0` 待审核，`1` 已通过，`2` 已拒绝。
- 举报状态：`0` 待处理，`1` 已采纳，`2` 已驳回。

## 6. 后台权限
- 仪表盘：`ADMIN_SUPER`、`ADMIN_CONTENT`、`ADMIN_REVIEW`、`ADMIN_USER`、`ADMIN_AUDIT`
- 用户管理：`ADMIN_SUPER`、`ADMIN_USER`
- 内容管理：`ADMIN_SUPER`、`ADMIN_CONTENT`
- 影评和举报：`ADMIN_SUPER`、`ADMIN_CONTENT`、`ADMIN_REVIEW`
- 权限中心：`ADMIN_SUPER`
- 日志审计：`ADMIN_SUPER`、`ADMIN_AUDIT`
- AI 治理：`ADMIN_SUPER`、`ADMIN_CONTENT`、`ADMIN_REVIEW`、`ADMIN_AUDIT`

## 7. AI 接口策略
- 前端不直接保存或调用 DeepSeek Key。
- `DEEPSEEK_API_KEY` 缺失或上游失败时，AI 服务返回 `aiAvailable=false` 的结构化降级结果。
- 用户端 AI 覆盖三类演示场景：`MOVIE_ADVICE`、`MOVIE_INSIGHT`、`REVIEW_ASSIST`。
- 普通搜索、推荐、影评发布和后台审核流程不依赖 AI 成功。
