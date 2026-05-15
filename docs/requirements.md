# Requirements

## 1. Project Positioning
- Graduation project rebuilt from scratch.
- Theme based on dou-review, with no legacy code reuse.
- Frontend-backend separated "movie review and content interaction platform".
- Current runtime target is the Spring Cloud distributed version under `backend/dou-review-cloud`.
- The monolith under `backend/dou-review-server` is retained as a historical comparison and fallback reference baseline.

## 2. Product Goals
- Provide complete user-side movie browsing, reviewing, and interaction flow.
- Provide admin-side governance capabilities: users, content, moderation, permissions, logs, analytics.
- Support search, recommendation, cache acceleration, and event-driven async processing.
- Support DeepSeek-powered AI movie advice, review writing assistance, and admin moderation summaries.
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
- Authentication: register, login, SMS verification code login/register, refresh token, logout.
- Home: recommendation flow, hot ranking, category entry, system announcements.
- Movie list: filter by category/tag/year, sort, paginate.
- Movie detail: base info, score distribution, short/long reviews, related movies.
- Review editor: rating, content editing, spoiler flag, draft save, publish.
- Review detail: read, like, favorite, comment/reply, report.
- Search: movie/review mixed search, suggestions, search history.
- AI: movie advice based on mood, genre, keywords, viewing duration, and audience context.
- AI review assistant: outline generation, title suggestions, expression polishing, and spoiler/sensitive-risk tips.
- Message center: interaction and system notifications, unread count management.
- Profile: user info, nickname update, own reviews, favorites, follow/fans, security settings.

### 4.2 Admin-Web
- Dashboard: key metrics, trends, pending moderation tasks.
- User management: query, status control, role assignment, penalty records.
- Content management: movie CRUD, categories/tags, publish state.
- Review management: review moderation, violation handling, featured reviews.
- Report center: report queue, evidence, decision flow.
- Permission center: role/menu/button/api/data scope management.
- Config center: sensitive words, system switches, recommendation weights.
- Audit logs: login logs, operation logs, exception logs.
- AI governance: moderation summary, risk level, suggested action, usage metrics.

### 4.3 Backend Domains
- auth, user, content, review, interaction, recommendation, search, notification, moderation, admin, analytics, ai.

## 5. Non-Functional Requirements
- Security: JWT + Spring Security, unified auth checks, role + data scope.
- Consistency: MySQL as source of truth, ES async eventual consistency.
- Performance: Redis hot data cache, idempotent MQ consumption.
- Maintainability: strict layering, DTO/VO conventions, unified Result and exception handling.
- Observability: operation logs, traceId, business metrics endpoints.
- AI safety: API keys are server-side environment variables only, and AI logs store summarized input/output rather than full sensitive text.

## 6. Out of Scope (Current Stage)
- No full per-service database schema split yet; the current Cloud services still share `dou_review`.
- No email provider integration.
- No online learning recommendation model.
