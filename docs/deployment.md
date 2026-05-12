# Deployment

## 1. Runtime Components
- Frontend user-web
- Frontend admin-web
- Backend dou-review-server
- MySQL
- Redis
- RabbitMQ
- Elasticsearch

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
