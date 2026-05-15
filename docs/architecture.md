# Architecture

## 1. High-Level Architecture
- Frontend:
  - `frontend/user-web` (Vue3 + Vite + Element Plus + Pinia + Router + Axios)
  - `frontend/admin-web` (same stack, independent module)
- Backend:
  - `backend/dou-review-server` (Spring Boot monolith, retained as a historical comparison project)
  - `backend/dou-review-cloud` (Spring Cloud distributed target)
    - `dou-review-common`
    - `dou-review-gateway`
    - `dou-review-auth-service`
    - `dou-review-content-service`
    - `dou-review-review-service`
    - `dou-review-interaction-service`
    - `dou-review-search-service`
    - `dou-review-recommend-service`
    - `dou-review-admin-service`
    - `dou-review-ai-service`
- Data and middleware:
  - MySQL, Redis, RabbitMQ, Elasticsearch, Nacos

## 2. Spring Cloud Distributed Architecture
The first distributed upgrade keeps the existing frontend API paths unchanged. All browser traffic still uses `/api/v1/**`, but the entry point becomes Spring Cloud Gateway on port `8080`.

```mermaid
flowchart LR
  UserWeb["frontend/user-web :5173"] --> Gateway["dou-review-gateway :8080"]
  AdminWeb["frontend/admin-web :5174"] --> Gateway
  Gateway --> Auth["dou-review-auth-service :8081"]
  Gateway --> Content["dou-review-content-service :8082"]
  Gateway --> Review["dou-review-review-service :8083"]
  Gateway --> Interaction["dou-review-interaction-service :8084"]
  Gateway --> Search["dou-review-search-service :8085"]
  Gateway --> Recommend["dou-review-recommend-service :8086"]
  Gateway --> Admin["dou-review-admin-service :8087"]
  Gateway --> AI["dou-review-ai-service :8088"]
  Auth --> MySQL[("MySQL dou_review")]
  Content --> MySQL
  Review --> MySQL
  Interaction --> MySQL
  Search --> MySQL
  Recommend --> MySQL
  Admin --> MySQL
  AI --> MySQL
  Auth --> Redis[("Redis")]
  Content --> RabbitMQ[("RabbitMQ")]
  Content --> Redis
  Review --> RabbitMQ
  Review --> Redis
  Interaction --> RabbitMQ
  Interaction --> Redis
  Search --> RabbitMQ
  Search --> Elasticsearch[("Elasticsearch")]
  Recommend --> RabbitMQ
  Recommend --> Redis
  Admin --> RabbitMQ
  Admin --> Redis
  Admin --> Review
  AI --> DeepSeek["DeepSeek Chat Completions API"]
  Gateway --> Nacos[("Nacos :8848")]
  Auth --> Nacos
  Content --> Nacos
  Review --> Nacos
  Interaction --> Nacos
  Search --> Nacos
  Recommend --> Nacos
  Admin --> Nacos
  AI --> Nacos
```

- `dou-review-gateway` validates JWT, handles CORS, returns unified `401/403`, injects `X-User-Id`, `X-Role-Code`, and `X-Request-Id`, and routes migrated APIs to Cloud services.
- `dou-review-auth-service` owns login, register, SMS code login, refresh token, logout, `/auth/me`, and profile update.
- `dou-review-content-service` owns user movie list/detail and admin movie CRUD/status operations.
- `dou-review-review-service` owns review publish/detail, movie review list, comments, and admin review moderation.
- `dou-review-interaction-service` owns like, favorite, follow, user report submission, and user notification read APIs.
- `dou-review-search-service` owns user search, admin index rebuild, and asynchronous Elasticsearch index sync.
- `dou-review-recommend-service` owns recommendation query and asynchronous recommendation feedback persistence.
- `dou-review-admin-service` owns dashboard metrics, admin user management, permissions, operation logs, report decisions, sensitive-word config query, and analytics overview.
- `dou-review-ai-service` owns DeepSeek-backed movie advice, review writing assistance, admin moderation summaries, and AI interaction logs.
- Gateway no longer has a broad monolith fallback route. Every public `/api/v1/**` API used by the frontend must be explicitly routed to a Cloud service.
- Stage 1 uses the existing shared `dou_review` database. The service boundary is enforced in code and documentation first; schema splitting is deferred.

## 3. Backend Layering
- Controller: request/response only.
- Service: core business logic and transaction orchestration.
- Mapper: persistence via MyBatis-Plus.
- DTO: input model.
- VO: output model.
- Result: unified response wrapper.

## 4. Domain Boundary
- `content`: movie metadata lifecycle.
- `review`: review write/read and state.
- `interaction`: like/favorite/follow/comment behavior and events.
- `moderation`: sensitive word and moderation result generation.
- `admin`: backstage governance, RBAC maintenance, audit log query, report decisions, and analytics.
- `recommendation`: recommendation result generation only.
- `search`: ES indexing and retrieval facade.
- `ai`: server-side AI orchestration, fallback response generation, and lightweight usage logging.

## 5. Core Data Flow
1. User behavior written to MySQL.
2. The service publishes domain events after transaction commit through RabbitMQ.
3. Consumers update Elasticsearch indexes and recommendation feedback records asynchronously.
4. Redis caches hot aggregates, movie/review details, notification unread counts, SMS codes, and recommendation read models.
5. Elasticsearch serves mixed movie/review search, with MySQL fallback when ES is unavailable.
6. Recommendation combines movie score, hot behavior feedback, and Redis cached result sets.
7. AI requests are handled server-side, call DeepSeek only when `DEEPSEEK_API_KEY` is configured, and write summarized usage records to `ai_interaction_log`.

## 6. Middleware Responsibilities
- Nacos:
  - Service discovery for Gateway, auth-service, content-service, review-service, interaction-service, search-service, recommend-service, admin-service, and ai-service.
  - Configuration center for later distributed environment overrides.
- Redis:
  - SMS verification codes and send cooldowns.
  - Movie detail, review detail, admin dashboard metrics, notification unread counts, and recommendation lists.
- RabbitMQ:
  - Domain event delivery for movie changes, review lifecycle, comments, interactions, and reports.
  - Search and recommendation use independent queues, `dou-review.search.events` and `dou-review.recommend.events`, so each service receives its own copy of a domain event.
  - Consumers use Redis-based idempotency with consumer scope to avoid repeated side effects.
- Elasticsearch:
  - `dou_review_search` stores movie and approved review search documents.
  - Admin can rebuild the index through `/api/v1/admin/search/reindex`.
- DeepSeek:
  - AI requests use the OpenAI-compatible Chat Completions API through `dou-review-ai-service`.
  - API keys are supplied only by environment variables and are never exposed to frontend code.

## 7. API Contract
- Prefix: `/api/v1`
- User side: `/api/v1/user/*`
- Admin side: `/api/v1/admin/*`
- Unified response:
  - `code`
  - `message`
  - `data`
  - `traceId`
  - `timestamp`

## 8. Distributed Evidence Checklist
- Nacos service list showing `dou-review-gateway`, `dou-review-auth-service`, `dou-review-content-service`, `dou-review-review-service`, `dou-review-interaction-service`, `dou-review-search-service`, `dou-review-recommend-service`, `dou-review-admin-service`, and `dou-review-ai-service`.
  - API port: `8848`
  - Console port in local Compose: `8849`
- Gateway route configuration and startup logs.
- Multi-service startup logs with ports `8080`, `8081`, `8082`, `8083`, `8084`, `8085`, `8086`, `8087`, and `8088`.
- Gateway request headers showing `X-User-Id`, `X-Role-Code`, and `X-Request-Id` propagation.
- RabbitMQ event queues `dou-review.search.events` and `dou-review.recommend.events`, Redis recommendation keys, and Elasticsearch index screenshots.
- AI evidence: `DEEPSEEK_API_KEY` configured through environment variables, AI fallback screenshots without a key, successful AI calls with a key, and rows in `ai_interaction_log`.
