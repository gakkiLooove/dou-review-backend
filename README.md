# dou-review

Graduation project rebuilt from scratch: frontend-backend separated movie review and content interaction platform.

## Project Structure
- `frontend/user-web`: user-facing web app
- `frontend/admin-web`: admin console
- `backend/dou-review-server`: Spring Boot monolith backend
- `docs/`: requirements, architecture, database, API, plan, deployment, thesis outline
- `deploy/docker`: local middleware stack

## Quick Start
1. Start middleware stack: `docker compose -f deploy/docker/docker-compose.yml up -d`
2. Backend: `cd backend/dou-review-server && mvn spring-boot:run`
3. User web: `cd frontend/user-web && npm install && npm run dev`
4. Admin web: `cd frontend/admin-web && npm install && npm run dev`

## Notes
- Current stage is monolith by design, with domain-based package boundaries for future microservice split.
- No legacy code is reused.
