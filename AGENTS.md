# AGENTS.md

## 项目定位
这是一个从零开始重新生成的毕业设计项目。
项目主题基于 dou-review，但不复用任何旧代码。
目标是开发一个前后端分离的“影评与内容交互平台”终极单体版。

## 开发原则
1. 不复用旧项目代码，所有代码从零重新生成。
2. 不做最小可用版，直接按最终展示版单体架构设计与实现。
3. 当前阶段不拆微服务，但代码结构要清晰，便于后续拆分为微服务。
4. 所有较大改动前，先给出方案或计划。
5. 优先生成结构清晰、职责明确、适合毕业设计展示和论文编写的代码。
6. 不进行无关重构，不随意改动无关文件。
7. 生成代码时保持企业级规范和清晰注释。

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
- Spring MVC
- Spring Security
- JWT
- MyBatis-Plus
- MySQL
- Redis
- RabbitMQ
- Elasticsearch

## 架构目标
### 前端
- frontend/user-web：用户端
- frontend/admin-web：管理端

### 后端
- backend/dou-review-server：单体后端
- 后端按业务模块分包，便于后续拆分为微服务

## 后端规范
1. Controller 只负责请求接收和响应返回。
2. Service 负责核心业务逻辑。
3. Mapper 负责数据访问。
4. 参数尽量使用 DTO。
5. 返回结果统一使用 Result 封装。
6. 查询结果使用 VO。
7. 统一异常处理、统一鉴权、统一接口风格。

## 前端规范
1. 用户端与管理端分开维护。
2. 页面结构清晰，组件职责单一。
3. API 请求统一封装。
4. 路由、状态管理、权限控制结构清晰。

## 文档要求
项目中同步维护以下文档：
- docs/requirements.md
- docs/architecture.md
- docs/database-design.md
- docs/api-design.md
- docs/development-plan.md
- docs/deployment.md
- docs/thesis-outline.md

## 输出要求
每次完成任务后，需要说明：
1. 修改了哪些文件
2. 为什么这样设计
3. 下一步建议做什么
