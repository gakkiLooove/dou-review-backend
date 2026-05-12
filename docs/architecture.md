# Architecture

## 1. High-Level Architecture
- Frontend:
  - `frontend/user-web` (Vue3 + Vite + Element Plus + Pinia + Router + Axios)
  - `frontend/admin-web` (same stack, independent module)
- Backend:
  - `backend/dou-review-server` (Spring Boot monolith)
- Data and middleware:
  - MySQL, Redis, RabbitMQ, Elasticsearch

## 2. Backend Layering
- Controller: request/response only.
- Service: core business logic and transaction orchestration.
- Mapper: persistence via MyBatis-Plus.
- DTO: input model.
- VO: output model.
- Result: unified response wrapper.

## 3. Domain Boundary
- `content`: movie metadata lifecycle.
- `review`: review write/read and state.
- `interaction`: like/favorite/follow/comment behavior and events.
- `moderation`: sensitive word and moderation result generation.
- `recommendation`: recommendation result generation only.
- `search`: ES indexing and retrieval facade.

## 4. Core Data Flow
1. User behavior written to MySQL.
2. Current backend milestone updates counters and notifications transactionally inside the monolith.
3. Next middleware milestone will publish domain events to RabbitMQ.
4. Consumers will update ES index and notification/read models.
5. Redis will cache hot aggregates and recommendation read models.
6. Recommendation pipeline starts with rule-based high-score candidates and can later add online re-ranking.

## 5. API Contract
- Prefix: `/api/v1`
- User side: `/api/v1/user/*`
- Admin side: `/api/v1/admin/*`
- Unified response:
  - `code`
  - `message`
  - `data`
  - `traceId`
  - `timestamp`
