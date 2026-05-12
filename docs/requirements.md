# Requirements

## 1. Project Positioning
- Graduation project rebuilt from scratch.
- Theme based on dou-review, with no legacy code reuse.
- Frontend-backend separated "movie review and content interaction platform".
- Monolithic backend in current stage, with clear domain boundaries for later microservice split.

## 2. Product Goals
- Provide complete user-side movie browsing, reviewing, and interaction flow.
- Provide admin-side governance capabilities: users, content, moderation, permissions, logs, analytics.
- Support search, recommendation, cache acceleration, and event-driven async processing.
- Deliver architecture and documentation quality suitable for demo and thesis writing.

## 3. User Roles
- Visitor: browse public content and search.
- Registered User: review, comment, like, favorite, follow, report, receive notifications.
- Admin Roles:
  - ADMIN_SUPER
  - ADMIN_CONTENT
  - ADMIN_REVIEW
  - ADMIN_USER
  - ADMIN_AUDIT

## 4. Functional Requirements

### 4.1 User-Web
- Authentication: register, login, refresh token, logout.
- Home: recommendation flow, hot ranking, category entry, system announcements.
- Movie list: filter by category/tag/year, sort, paginate.
- Movie detail: base info, score distribution, short/long reviews, related movies.
- Review editor: rating, content editing, spoiler flag, draft save, publish.
- Review detail: read, like, favorite, comment/reply, report.
- Search: movie/review mixed search, suggestions, search history.
- Message center: interaction and system notifications, unread count management.
- Profile: user info, own reviews, favorites, follow/fans, security settings.

### 4.2 Admin-Web
- Dashboard: key metrics, trends, pending moderation tasks.
- User management: query, status control, role assignment, penalty records.
- Content management: movie CRUD, categories/tags, publish state.
- Review management: review moderation, violation handling, featured reviews.
- Report center: report queue, evidence, decision flow.
- Permission center: role/menu/button/api/data scope management.
- Config center: sensitive words, system switches, recommendation weights.
- Audit logs: login logs, operation logs, exception logs.

### 4.3 Backend Domains
- auth, user, content, review, interaction, recommendation, search, notification, moderation, admin, analytics.

## 5. Non-Functional Requirements
- Security: JWT + Spring Security, unified auth checks, role + data scope.
- Consistency: MySQL as source of truth, ES async eventual consistency.
- Performance: Redis hot data cache, idempotent MQ consumption.
- Maintainability: strict layering, DTO/VO conventions, unified Result and exception handling.
- Observability: operation logs, traceId, business metrics endpoints.

## 6. Out of Scope (Current Stage)
- No microservice split yet.
- No SMS/email provider integration.
- No online learning recommendation model.
