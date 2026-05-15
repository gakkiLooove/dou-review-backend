# Deployment

## 1. Runtime Components
- Frontend user-web
- Frontend admin-web
- Spring Cloud Gateway
- Spring Cloud auth-service
- Spring Cloud content-service
- Spring Cloud review-service
- Spring Cloud interaction-service
- Spring Cloud search-service
- Spring Cloud recommend-service
- Spring Cloud admin-service
- Spring Cloud ai-service
- MySQL
- Redis
- RabbitMQ
- Elasticsearch
- Nacos

## 2. Environment Profiles
- `dev`: local development
- `test`: integration testing
- `prod`: production-like demo environment

## 3. Deployment Strategy
- Docker Compose for integrated environment.
- Backend and frontend configured through environment variables.
- Database schema managed by SQL migration scripts.

## 4. Observability and Ops
- Enable operation/login/error logs.
- Collect basic API latency and error-rate metrics.
- Track MQ backlog and consumer failure metrics.

## 5. Environment Variables
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SECURITY_JWT_SECRET`
- `ALIYUN_SMS_ACCESS_KEY_ID`
- `ALIYUN_SMS_ACCESS_KEY_SECRET`
- `ALIYUN_SMS_SIGN_NAME`
- `ALIYUN_SMS_TEMPLATE_CODE`
- `ALIYUN_SMS_ENDPOINT` (optional, default `dysmsapi.aliyuncs.com`)
- `NACOS_SERVER_ADDR` (optional, default `127.0.0.1:8848`)
- `ELASTICSEARCH_URIS` (optional, default `http://127.0.0.1:9200`)
- `DEEPSEEK_API_KEY` (optional; AI endpoints return structured fallback responses when absent)
- `DEEPSEEK_BASE_URL` (optional, default `https://api.deepseek.com`)
- `DEEPSEEK_MODEL` (optional, default `deepseek-v4-pro`)
- `AI_FEATURE_ENABLED` (optional, default `true`)

## 6. SMS Login Notes
- The backend uses Aliyun SMS when all Aliyun SMS variables are configured.
- If Aliyun SMS variables are missing, the backend falls back to logging the verification code, which keeps local development and graduation-demo startup stable.
- Verification codes are stored in Redis when Redis is available. If Redis is unavailable in local development, the backend falls back to in-memory storage.

## 7. Middleware Verification
- Start middleware with `docker compose -f deploy/docker/docker-compose.yml up -d`.
- Nacos API: `http://127.0.0.1:8848`.
- Nacos 3 console in local Compose: `http://127.0.0.1:8849/index.html`.
- Nacos 3 requires a Base64 auth token even when local auth is disabled, so `deploy/docker/docker-compose.yml` provides a local-only demo token and identity pair.
- RabbitMQ management UI: `http://127.0.0.1:15672` (`guest` / `guest`).
- Elasticsearch health check: `curl http://127.0.0.1:9200`.
- Rebuild search index after importing demo data:
  - `POST /api/v1/admin/search/reindex`
- If Redis or Elasticsearch is temporarily unavailable, the backend keeps core MySQL flows available and logs fallback messages.
- See `docs/demo-checklist.md` for the full demo and thesis screenshot flow.

## 8. Spring Cloud Runbook
1. Start middleware:
   - `docker compose -f deploy/docker/docker-compose.yml up -d`
2. Install Cloud modules once, so service modules can resolve `dou-review-common` locally:
   - `mvn -f backend/dou-review-cloud/pom.xml -DskipTests install`
3. Start Cloud services:
   - `mvn -f backend/dou-review-cloud/dou-review-auth-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-content-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-review-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-interaction-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-search-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-recommend-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-admin-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-ai-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-gateway/pom.xml spring-boot:run`
   - If local port `8080` is already occupied during validation, keep the default config unchanged and start Gateway temporarily with:
     - `mvn -f backend/dou-review-cloud/dou-review-gateway/pom.xml spring-boot:run -Dspring-boot.run.arguments=--server.port=18080`
4. Verify service discovery in Nacos:
   - `dou-review-gateway`
   - `dou-review-auth-service`
   - `dou-review-content-service`
   - `dou-review-review-service`
   - `dou-review-interaction-service`
   - `dou-review-search-service`
   - `dou-review-recommend-service`
   - `dou-review-admin-service`
   - `dou-review-ai-service`
5. Gateway smoke tests:
   - `POST http://127.0.0.1:8080/api/v1/user/auth/login`
   - `GET http://127.0.0.1:8080/api/v1/user/movies`
   - `GET http://127.0.0.1:8080/api/v1/user/movies/{movieId}/reviews`
   - `GET http://127.0.0.1:8080/api/v1/user/reviews/{reviewId}` with `Authorization: Bearer <token>`
   - `POST http://127.0.0.1:8080/api/v1/user/interactions/likes` with `Authorization: Bearer <token>`
   - `POST http://127.0.0.1:8080/api/v1/user/reports` with `Authorization: Bearer <token>`
   - `GET http://127.0.0.1:8080/api/v1/user/notifications` with `Authorization: Bearer <token>`
   - `GET http://127.0.0.1:8080/api/v1/user/notifications/unread-count` with `Authorization: Bearer <token>`
   - `GET http://127.0.0.1:8080/api/v1/user/search?keyword=...`
   - `GET http://127.0.0.1:8080/api/v1/user/recommendations` with `Authorization: Bearer <token>`
   - `POST http://127.0.0.1:8080/api/v1/admin/search/reindex` with an admin token
   - `GET http://127.0.0.1:8080/api/v1/admin/dashboard/metrics` with any admin token
   - `GET http://127.0.0.1:8080/api/v1/admin/users` with an `ADMIN_SUPER` or `ADMIN_USER` token
   - `GET http://127.0.0.1:8080/api/v1/admin/logs/operations` with an `ADMIN_SUPER` or `ADMIN_AUDIT` token
   - `GET http://127.0.0.1:8080/api/v1/admin/reports` with an `ADMIN_SUPER`, `ADMIN_CONTENT`, or `ADMIN_REVIEW` token
   - `GET http://127.0.0.1:8080/api/v1/user/auth/me` with `Authorization: Bearer <token>`
   - `POST http://127.0.0.1:8080/api/v1/user/ai/movie-advice` with `Authorization: Bearer <token>`
   - `POST http://127.0.0.1:8080/api/v1/user/ai/review-assist` with `Authorization: Bearer <token>`
   - `POST http://127.0.0.1:8080/api/v1/admin/ai/moderation-summary` with an admin token
   - `GET http://127.0.0.1:8080/api/v1/admin/ai/usage` with an admin token
6. RabbitMQ evidence:
   - `dou-review.search.events`
   - `dou-review.recommend.events`
7. AI evidence:
   - Without `DEEPSEEK_API_KEY`, AI endpoints return `aiAvailable=false` fallback responses and write failed/degraded logs.
   - With `DEEPSEEK_API_KEY`, AI endpoints call DeepSeek and write successful `ai_interaction_log` rows.

## 9. Delivery Verification
- Legacy monolith comparison project: `cd backend/dou-review-server && mvn test -q`
- Spring Cloud: `mvn -f backend/dou-review-cloud/pom.xml clean test`
- User web: `cd frontend/user-web && npm run build`
- Admin web: `cd frontend/admin-web && npm run build`
- The backend test suite includes a Mockito test-resource override that uses the subclass mock maker, avoiding Byte Buddy self-attach issues on local OpenJDK 17.0.2.
