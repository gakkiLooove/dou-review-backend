# 项目协作规范

## 项目定位
这是一个从零开始重新生成的毕业设计项目。
项目主题基于 dou-review，但不复用任何旧代码。
当前目标是开发一个基于 Spring Cloud 微服务架构的前后端分离“影评与内容交互平台”。

## 开发原则
1. 不复用旧项目代码，所有代码从零重新生成。
2. 当前运行目标是微服务版，不再以单体后端作为运行入口。
3. 所有新增后端功能必须落在 `backend/dou-review-cloud` 对应微服务中。
4. `backend/legacy/dou-review-server` 是早期单体归档，只用于论文架构演进对照，不承接新功能。
5. 所有较大改动前，先给出方案或计划。
6. 优先生成结构清晰、职责明确、适合毕业设计展示和论文编写的代码。
7. 不进行无关重构，不随意改动无关文件。
8. 生成代码时保持企业级规范和清晰注释。

## 技术栈
### 前端
- Vue 3
- Vite
- Element Plus
- Pinia
- Vue Router
- Axios

### 后端
- Java 17
- Spring Boot
- Spring Cloud
- Spring Cloud Gateway
- Spring Security
- JWT
- MyBatis-Plus
- MySQL
- Redis
- RabbitMQ
- Elasticsearch
- Nacos

## 架构目标
### 前端
- `frontend/user-web`：用户端。
- `frontend/admin-web`：管理端。

### 后端
- `backend/dou-review-cloud`：当前微服务后端。
- `backend/legacy/dou-review-server`：历史单体归档，仅用于论文对照。

### 当前微服务
- `dou-review-gateway`：统一入口、路由、JWT 校验和请求头传递。
- `dou-review-auth-service`：登录、注册、短信验证码、Token 刷新和用户资料。
- `dou-review-content-service`：电影资料、分类标签、演职员、TMDb 导入和上下架。
- `dou-review-review-service`：影评发布、详情、评论和审核。
- `dou-review-interaction-service`：点赞、收藏、关注、举报和通知。
- `dou-review-search-service`：搜索和 Elasticsearch 索引。
- `dou-review-recommend-service`：推荐结果和行为反馈。
- `dou-review-admin-service`：后台用户、权限、日志、举报治理和统计。
- `dou-review-ai-service`：AI 选片、影评助手、审核摘要和用量统计。

## 后端规范
1. Controller 只负责请求接收和响应返回。
2. Service 负责核心业务逻辑和事务编排。
3. Mapper 负责数据访问。
4. 参数尽量使用 DTO。
5. 返回结果统一使用 Result 封装。
6. 查询结果使用 VO。
7. 统一异常处理、统一鉴权、统一接口风格。
8. 跨服务能力优先通过 Gateway 路由、RabbitMQ 事件或明确的服务调用表达，不重新引入单体依赖。

## 前端规范
1. 用户端与管理端分开维护。
2. 页面结构清晰，组件职责单一。
3. API 请求统一封装。
4. 路由、状态管理、权限控制结构清晰。
5. 前端只调用 `/api/v1/**`，由 Gateway 路由到后端微服务。

## 文档要求
项目中同步维护以下中文文档：
- `README.md`
- `docs/requirements.md`
- `docs/architecture.md`
- `docs/database-design.md`
- `docs/api-design.md`
- `docs/development-plan.md`
- `docs/deployment.md`
- `docs/demo-checklist.md`
- `docs/thesis-outline.md`

## 输出要求
每次完成任务后，需要说明：
1. 修改了哪些文件。
2. 为什么这样设计。
3. 下一步建议做什么。
