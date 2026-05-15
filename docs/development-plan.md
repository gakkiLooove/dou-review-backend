# Development Plan

## Phase A: Foundation
- Scaffold frontend dual apps and backend monolith.
- Establish coding conventions, unified response/error model, and docs baseline.

## Phase B: Auth and Admin Foundation
- JWT auth flow.
- Mobile SMS verification code login/register.
- RBAC + data scope.
- Admin permission center and audit logs.
- Current progress: role-code authorization, `/auth/me`, mobile/password login, SMS code login/register, profile nickname update, admin user list/status, dashboard metrics, operation log query are implemented.

## Phase C: Content and Browse
- Movie metadata management.
- User-side movie list and detail flows.
- Current progress: movie CRUD, publish/offline status, category/tag/person relations, user/admin paging and detail APIs are implemented.

## Phase D: Review and Interaction
- Review draft/publish.
- Like/favorite/follow/comment/report full flow.
- Current progress: review publish/detail/movie review list/admin review list/moderation, comment, like, favorite and follow APIs are implemented.

## Phase E: Moderation and Notification
- Sensitive word check.
- Moderation tasks and penalty flow.
- Site notifications and unread management.
- Current progress: sensitive word query/check, report queue, report decision, penalty creation, notification list/unread/read APIs are implemented.

## Phase F: Search and Recommendation
- ES indexing/query.
- Rule + collaborative recommendation.
- Feedback loop.
- Current progress: Elasticsearch-first search with MySQL fallback, RabbitMQ-driven index sync, Redis-cached recommendations, and behavior feedback are implemented.

## Phase G: Analytics and Demo Polish
- Dashboard metrics and trends.
- Performance optimization and observability polish.
- Current progress: dashboard metrics, notification unread counts, movie details, review details, SMS codes and recommendation lists use Redis cache with fallback.

## Phase H: Integration and Delivery
- End-to-end integration testing.
- Deployment scripts and thesis evidence artifacts.
- Current progress: backend test gate is stable with Mockito subclass mock maker, both frontend production builds pass, and demo-facing profile/search/config-center closure is implemented.

## Phase I: Spring Cloud Distributed Upgrade
- Goal: evolve the completed monolith into a Spring Cloud distributed graduation-design version while keeping the existing frontend and demo flows available.
- Strategy: keep `backend/dou-review-server` as a historical comparison project and use `backend/dou-review-cloud` as the distributed runtime target.
- Stage 1 scope:
  - Create Cloud parent project with Spring Boot `3.5.0`, Spring Cloud `2025.0.0`, and Spring Cloud Alibaba `2025.0.0.0`.
  - Add `dou-review-common`, `dou-review-gateway`, `dou-review-auth-service`, and `dou-review-content-service`.
  - Route login/register/SMS/auth profile APIs to auth-service.
  - Route movie list/detail/admin movie APIs to content-service.
  - Early migration stages temporarily routed unmigrated `/api/v1/**` APIs to the monolith fallback on `8090`.
  - Register Gateway/auth/content in Nacos and keep shared `dou_review` database access for the first migration stage.
- Stage 2 progress:
  - Added `dou-review-review-service` on port `8083` and migrated review publish/detail, movie review list, comments, and admin review moderation routes.
  - Added `dou-review-interaction-service` on port `8084` and migrated like, favorite, follow, and user report submission routes.
  - Gateway routed review and interaction APIs to Cloud services while later stages completed search, recommendation, admin governance, and notification migration.
  - Nacos service discovery now includes Gateway, auth-service, content-service, review-service, and interaction-service.
- Stage 3 progress:
  - Added `dou-review-search-service` on port `8085` and migrated user search plus admin Elasticsearch index rebuild.
  - Added `dou-review-recommend-service` on port `8086` and migrated recommendation query plus recommendation feedback consumption.
  - Search and recommendation now consume independent RabbitMQ queues, `dou-review.search.events` and `dou-review.recommend.events`, with consumer-scoped Redis idempotency.
  - Nacos service discovery now includes seven Cloud services.
- Stage 4 progress:
  - Added `dou-review-admin-service` on port `8087` and migrated dashboard metrics, admin user management, permissions, logs, reports, sensitive-word config query, and analytics overview.
  - Report decisions now call review-service through OpenFeign for review rejection and publish `REPORT_DECIDED` events for downstream search synchronization.
  - Nacos service discovery now includes eight Cloud services.
- Stage 5 progress:
  - Migrated user notification list, unread count, and mark-read APIs into `dou-review-interaction-service`.
  - Removed the broad Gateway monolith fallback route; all frontend `/api/v1/**` calls must now be explicitly routed to Cloud services.
  - The monolith is retained for code comparison and rollback reference, not as a required runtime process.
- Stage 6 progress:
  - Added `dou-review-ai-service` on port `8088` with DeepSeek OpenAI-compatible Chat Completions integration.
  - Added user AI movie advice and review writing assistance, plus admin moderation summaries and AI usage metrics.
  - AI calls are server-side only, use `DEEPSEEK_API_KEY` from environment variables, and return structured fallback responses when the provider is unavailable.
  - User-web and admin-web were reorganized around a restrained, high-contrast product interface with real AI entry points in home, search, movie detail, review editor, dashboard, review moderation, and report governance.
  - Nacos service discovery now includes nine Cloud services.
- Next stages:
  - Run a full browser demo pass through Gateway with a configured DeepSeek key and capture final screenshots for the project defense.
