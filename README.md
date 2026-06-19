# 微服务影评平台（dou-review）

`dou-review` 是一个面向毕业设计的前后端分离影评与内容交互平台。当前后端运行目标是 Spring Cloud 微服务版本，入口位于 `backend/dou-review-cloud`。

## 项目结构
- `frontend/user-web`：用户端 Web 应用。
- `frontend/admin-web`：后台管理端。
- `backend/dou-review-cloud`：当前 Spring Cloud 微服务后端。
- `backend/legacy/dou-review-server`：早期单体后端归档，仅用于论文架构演进对照。
- `deploy/docker`：本地中间件编排。
- `deploy/sql`：数据库迁移脚本。
- `docs`：需求、架构、数据库、接口、部署、验收和论文提纲文档。

## 快速启动
1. 启动中间件：
   - `docker compose -f deploy/docker/docker-compose.yml up -d`
2. 初始化 Cloud 模块依赖：
   - `mvn -f backend/dou-review-cloud/pom.xml -DskipTests install`
3. 启动后端微服务：
   - `mvn -f backend/dou-review-cloud/dou-review-auth-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-content-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-review-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-interaction-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-search-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-recommend-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-admin-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-ai-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-gateway/pom.xml spring-boot:run`
4. 启动前端：
   - `cd frontend/user-web && npm run dev`
   - `cd frontend/admin-web && npm run dev`

## 重要说明
- 当前项目以微服务版本为准，Gateway 是统一后端入口。
- 单体后端已经归档，不参与运行、部署、测试门禁和答辩演示。
- 新增后端功能必须落在 `backend/dou-review-cloud` 对应服务中。
- 第三方电影数据通过 TMDb 官方 API 导入，海报使用 TMDb 图片 CDN，不引入 MinIO 存储第三方海报。
