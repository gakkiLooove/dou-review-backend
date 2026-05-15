# Thesis Outline

## 1. Introduction
- Research background and motivation.
- Problem statement and project goals.

## 2. Requirement Analysis
- Business process and user role analysis.
- Functional and non-functional requirements.

## 3. System Design
- Overall architecture.
- Domain module boundaries.
- Permission model and security design.
- Spring Cloud evolution design:
  - Gateway as the unified entrance for `/api/v1/**`.
  - Nacos service discovery and configuration center.
  - Auth, content, review, interaction, search, recommend, admin, and AI services as the distributed runtime boundary.
  - Monolith fallback removal and explicit Gateway routing for every `/api/v1/**` API.
- AI feature design:
  - DeepSeek server-side integration.
  - AI fallback responses when the provider is unavailable.
  - AI interaction log design for demo evidence and troubleshooting.

## 4. Database and Interface Design
- Core table design rationale.
- API contract and data exchange model.

## 5. Implementation
- Frontend implementation highlights.
  - User center integrates profile, submitted review history, favorite records, notifications, recommendation count, and account status.
  - Search page integrates mixed search, local search history, suggestion chips, and AI movie advice.
  - Review editor integrates AI outline, title, polish, and risk-check assistance.
  - Admin config center integrates sensitive words, search reindexing, system switches, and recommendation weights.
- Backend layered design and domain implementation.
- Search/recommendation/cache/MQ integration.
- Distributed upgrade implementation:
  - `dou-review-common` extracts unified result, exception, JWT, cache key, user context, and domain event models.
  - `dou-review-gateway` validates JWT, injects user context headers, and routes requests without monolith fallback.
  - Cloud services preserve existing API paths for frontend compatibility.
  - `dou-review-ai-service` calls DeepSeek through an OpenAI-compatible API and records summarized AI usage.

## 6. Testing and Evaluation
- Functional tests.
- Permission and consistency tests.
- Automated build gates: backend Maven tests, user-web production build, admin-web production build.
- Performance baseline.
- Distributed evidence:
  - Nacos service list.
  - Gateway route configuration and request logs.
  - Gateway login/movie-list/auth-me/search/recommendation/admin/AI smoke tests.
  - RabbitMQ event, Redis key, Elasticsearch index, and AI interaction log screenshots.

## 7. Conclusion and Future Work
- Project summary.
- Microservice evolution path:
  - replace shared database access with service-owned schemas.
  - add OpenFeign calls and distributed tracing.
- Recommendation and AI enhancement direction.
