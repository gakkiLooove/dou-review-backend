# Development Plan

## Phase A: Foundation
- Scaffold frontend dual apps and backend monolith.
- Establish coding conventions, unified response/error model, and docs baseline.

## Phase B: Auth and Admin Foundation
- JWT auth flow.
- RBAC + data scope.
- Admin permission center and audit logs.
- Current progress: role-code authorization, `/auth/me`, admin user list/status, dashboard metrics, operation log query are implemented.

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
- Current progress: MySQL-backed search and rule-based high-score recommendation are implemented as the API-compatible first version.

## Phase G: Analytics and Demo Polish
- Dashboard metrics and trends.
- Performance optimization and observability polish.

## Phase H: Integration and Delivery
- End-to-end integration testing.
- Deployment scripts and thesis evidence artifacts.
