# Demo Checklist

## 1. Start Runtime
1. Start middleware:
   - `docker compose -f deploy/docker/docker-compose.yml up -d`
2. Start Cloud backend services:
   - `mvn -f backend/dou-review-cloud/dou-review-gateway/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-auth-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-content-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-review-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-interaction-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-search-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-recommend-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-admin-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-ai-service/pom.xml spring-boot:run`
3. Start user web:
   - `cd frontend/user-web`
   - `npm run dev`
4. Start admin web:
   - `cd frontend/admin-web`
   - `npm run dev`

The legacy monolith under `backend/dou-review-server` is a historical comparison project in this stage. It is not required for the Gateway demo flow.

## 2. Middleware And Gateway Health
- Nacos: open `http://127.0.0.1:8848/nacos` and confirm 9 healthy services.
- Gateway: `GET http://127.0.0.1:8080/api/v1/unknown` returns Gateway `404`, not a legacy monolith response.
- MySQL: database `dou_review` exists and Cloud services start without schema errors.
- Redis: unread counts, recommendation cache, and login/session data can be written.
- RabbitMQ: open `http://127.0.0.1:15672` with `guest` / `guest`, and confirm domain/search/recommend queues exist.
- Elasticsearch: `GET http://127.0.0.1:9200` returns cluster information.

## 3. User Flow
1. Open `http://127.0.0.1:5173/login`.
2. Login with `13800000000 / Demo123456`.
3. Open home, movie list, and movie detail pages.
4. Open movie reviews, review detail, and review editor.
5. Like, favorite, comment, follow, and report where demo data allows it.
6. Open Search and confirm mixed search plus local history/suggestions.
7. In Search, switch to AI 选片 and confirm movie advice returns either DeepSeek results or a structured fallback.
8. Open Movie Detail and click AI 影片解读.
9. Open Review Editor and use AI 影评助手 for outline, title, polish, and risk checks.
10. Open Recommendations and confirm the list loads through Gateway.
11. Open Message Center and confirm notifications plus unread count.
12. Open Profile and confirm profile data, review history, favorite records, notification count, and recommendation count.
13. Logout and confirm protected pages redirect to login with the original target preserved.

## 4. Admin Flow
1. Login from the unified user login page with `13800000002 / Demo123456`.
2. Confirm super admin redirects to `http://127.0.0.1:5174/dashboard`.
3. Open dashboard, user management, movie management, review moderation, report governance, permission center, config center, and logs.
4. On Dashboard, confirm AI usage renders if the role can access `/admin/ai/usage`.
5. In Review Moderation, click AI 摘要 on a review.
6. In Report Governance, click AI 摘要 on a report.
7. In Config Center, click `重建搜索索引` and confirm success.
8. Logout from admin web and confirm it returns to the unified user-web login page.
9. Login with role-limited admin accounts and confirm menu/API permission behavior:
   - `13800000001 / Demo123456`: content admin, defaults to `/movies`.
   - `13800000003 / Demo123456`: review admin, defaults to `/reviews`.

## 5. Demo Accounts
- User: `13800000000 / Demo123456`
- Content admin: `13800000001 / Demo123456`
- Super admin: `13800000002 / Demo123456`
- Review admin: `13800000003 / Demo123456`
- User admin: `13800000004 / Demo123456`
- Audit admin: `13800000005 / Demo123456`

## 6. Build Verification
- Cloud backend: `mvn -f backend/dou-review-cloud/pom.xml test`
- User web: `cd frontend/user-web && npm run build`
- Admin web: `cd frontend/admin-web && npm run build`

## 7. Evidence To Capture
- Nacos service list with 9 Cloud services.
- Gateway route smoke tests for auth, movies, reviews, interactions, notifications, search, recommendations, admin APIs, and AI APIs.
- Gateway `404` for an undeclared `/api/v1/**` path.
- RabbitMQ domain/search/recommend queues.
- Redis notification/recommendation/cache keys.
- Elasticsearch index rebuild and search result.
- User search, AI movie advice, movie detail AI interpretation, review editor AI assistant, review interaction, message center, and profile pages.
- Admin dashboard AI usage, review AI summary, report AI summary, permission center, config center reindex success, and log audit pages.
- `ai_interaction_log` rows showing successful or degraded AI requests.
