# 架构设计

## 1. 总体架构
- 前端：
  - `frontend/user-web`：用户端，基于 Vue 3、Vite、Element Plus、Pinia、Vue Router 和 Axios。
  - `frontend/admin-web`：管理端，独立维护路由、权限和页面。
- 后端：
  - `backend/dou-review-cloud`：当前 Spring Cloud 微服务运行目标。
  - `backend/legacy/dou-review-server`：早期单体归档，仅用于论文架构演进对照。
- 中间件：
  - MySQL、Redis、RabbitMQ、Elasticsearch、Nacos。

## 2. 微服务划分
当前所有前端请求统一访问 `/api/v1/**`，由 Gateway 路由到对应服务。

```mermaid
flowchart LR
  UserWeb["用户端 :5173"] --> Gateway["dou-review-gateway :8080"]
  AdminWeb["管理端 :5174"] --> Gateway
  Gateway --> Auth["auth-service :8081"]
  Gateway --> Content["content-service :8082"]
  Gateway --> Review["review-service :8083"]
  Gateway --> Interaction["interaction-service :8084"]
  Gateway --> Search["search-service :8085"]
  Gateway --> Recommend["recommend-service :8086"]
  Gateway --> Admin["admin-service :8087"]
  Gateway --> AI["ai-service :8088"]
  Auth --> MySQL[("MySQL")]
  Content --> MySQL
  Review --> MySQL
  Interaction --> MySQL
  Search --> MySQL
  Recommend --> MySQL
  Admin --> MySQL
  AI --> MySQL
  Auth --> Redis[("Redis")]
  Content --> Redis
  Content --> RabbitMQ[("RabbitMQ")]
  Review --> RabbitMQ
  Interaction --> RabbitMQ
  Search --> Elasticsearch[("Elasticsearch")]
  Search --> RabbitMQ
  Recommend --> Redis
  Recommend --> RabbitMQ
  AI --> DeepSeek["DeepSeek API"]
  Gateway --> Nacos[("Nacos")]
```

## 3. 服务职责
- `dou-review-gateway`：统一入口、CORS、JWT 校验、`401/403` 返回、用户上下文请求头传递和路由。
- `dou-review-auth-service`：登录、注册、短信验证码、Token 刷新、退出登录和用户资料。
- `dou-review-content-service`：电影列表、详情、后台电影维护、分类标签、演职员和 TMDb 导入。
- `dou-review-review-service`：影评发布、详情、评论、电影影评列表和后台审核。
- `dou-review-interaction-service`：点赞、收藏、关注、举报、通知和未读数量。
- `dou-review-search-service`：用户搜索、后台重建索引和 Elasticsearch 同步。
- `dou-review-recommend-service`：推荐结果查询和行为反馈消费。
- `dou-review-admin-service`：仪表盘、用户管理、权限、日志、举报处理、敏感词和统计。
- `dou-review-ai-service`：AI 选片、影评助手、审核摘要和 AI 用量统计。

## 4. 核心数据流
1. 用户或管理员通过前端访问 Gateway。
2. Gateway 校验 JWT，并将用户 ID、角色和请求 ID 写入下游请求头。
3. 业务服务写入 MySQL，并在事务提交后发布 RabbitMQ 领域事件。
4. 搜索服务消费事件并更新 Elasticsearch。
5. 推荐服务消费事件并更新推荐反馈和 Redis 缓存。
6. Redis 缓存电影详情、影评详情、推荐列表、短信验证码和未读数量。
7. AI 服务只在服务端调用 DeepSeek，未配置密钥时返回结构化降级结果。
8. TMDb 导入由内容服务发起，保存来源字段和图片路径，再通过事件刷新搜索和缓存。

## 5. 中间件职责
- Nacos：服务发现和后续配置中心。
- Redis：热点缓存、验证码、推荐列表、未读数量和事件幂等。
- RabbitMQ：领域事件投递，支撑搜索和推荐异步更新。
- Elasticsearch：保存电影和已审核影评的搜索文档。
- MySQL：保存核心业务数据，是系统事实数据源。
- DeepSeek：提供 AI 选片、影评辅助和审核摘要能力。
- TMDb：提供真实电影榜单、元数据和图片路径。

## 6. 单体归档说明
- Gateway 已经移除单体回退路由。
- 所有公开 `/api/v1/**` 接口都必须明确路由到 Cloud 服务。
- `backend/legacy/dou-review-server` 不参与运行、部署和演示，只保留为论文对照材料。

## 7. 答辩证据建议
- Nacos 服务列表显示 9 个 Cloud 服务。
- Gateway 路由配置和请求日志。
- Gateway 对未知 `/api/v1/**` 返回自身 `404`，不落回单体。
- RabbitMQ 队列、Redis Key、Elasticsearch 索引截图。
- TMDb 导入结果、真实海报展示和数据来源页面截图。
- AI 成功调用或降级响应，以及 `ai_interaction_log` 记录。
