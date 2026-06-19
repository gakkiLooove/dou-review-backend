# 部署说明

## 1. 运行组件
- `frontend/user-web`
- `frontend/admin-web`
- `dou-review-gateway`
- `dou-review-auth-service`
- `dou-review-content-service`
- `dou-review-review-service`
- `dou-review-interaction-service`
- `dou-review-search-service`
- `dou-review-recommend-service`
- `dou-review-admin-service`
- `dou-review-ai-service`
- MySQL
- Redis
- RabbitMQ
- Elasticsearch
- Nacos

## 2. 环境变量
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SECURITY_JWT_SECRET`
- `REDIS_HOST`
- `REDIS_PORT`
- `RABBITMQ_HOST`
- `RABBITMQ_PORT`
- `RABBITMQ_USERNAME`
- `RABBITMQ_PASSWORD`
- `NACOS_SERVER_ADDR`
- `ELASTICSEARCH_URIS`
- `ALIYUN_SMS_ACCESS_KEY_ID`
- `ALIYUN_SMS_ACCESS_KEY_SECRET`
- `ALIYUN_SMS_SIGN_NAME`
- `ALIYUN_SMS_TEMPLATE_CODE`
- `DEEPSEEK_API_KEY`
- `DEEPSEEK_BASE_URL`
- `DEEPSEEK_MODEL`
- `AI_FEATURE_ENABLED`
- `TMDB_READ_ACCESS_TOKEN`
- `TMDB_API_BASE_URL`
- `TMDB_IMAGE_BASE_URL`
- `TMDB_POSTER_SIZE`
- `TMDB_BACKDROP_SIZE`

## 3. 本地中间件
启动命令：
- `docker compose -f deploy/docker/docker-compose.yml up -d`

常用地址：
- Nacos API：`http://127.0.0.1:8848`
- Nacos 控制台：`http://127.0.0.1:8849/index.html`
- RabbitMQ 管理端：`http://127.0.0.1:15672`
- Elasticsearch：`http://127.0.0.1:9200`

## 4. 数据库迁移
- 确保 MySQL 中存在 `dou_review` 数据库。
- 对已有数据库执行 `deploy/sql/V2__movie_source_metadata.sql`，以支持 TMDb 来源字段。
- 当前 Cloud 服务共享 `dou_review` 数据库。

## 5. 启动 Cloud 后端
1. 安装公共模块和服务依赖：
   - `mvn -f backend/dou-review-cloud/pom.xml -DskipTests install`
2. 分别启动服务：
   - `mvn -f backend/dou-review-cloud/dou-review-auth-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-content-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-review-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-interaction-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-search-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-recommend-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-admin-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-ai-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-gateway/pom.xml spring-boot:run`
3. 如果本机 `8080` 被占用，可临时启动 Gateway 到其他端口：
   - `mvn -f backend/dou-review-cloud/dou-review-gateway/pom.xml spring-boot:run -Dspring-boot.run.arguments=--server.port=18080`

## 6. 启动前端
- 用户端：`cd frontend/user-web && npm run dev`
- 管理端：`cd frontend/admin-web && npm run dev`

## 7. 验证流程
- Nacos 中确认 9 个 Cloud 服务均已注册。
- 访问 `GET http://127.0.0.1:8080/api/v1/user/movies`。
- 使用管理员 Token 调用 `POST /api/v1/admin/search/reindex`。
- 配置 `TMDB_READ_ACCESS_TOKEN` 后调用 `POST /api/v1/admin/movies/import/tmdb/top-rated`。
- 配置 `DEEPSEEK_API_KEY` 后验证 AI 选片、影评助手和后台审核摘要。

## 8. 构建与测试
- Cloud 后端：`mvn -f backend/dou-review-cloud/pom.xml test`
- 用户端：`cd frontend/user-web && npm run build`
- 管理端：`cd frontend/admin-web && npm run build`

## 9. 单体归档说明
- `backend/legacy/dou-review-server` 是历史单体归档，不参与部署。
- 当前部署、演示和测试门禁均以 `backend/dou-review-cloud` 为准。
