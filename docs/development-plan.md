# 开发计划

## 阶段 A：基础工程
- 搭建用户端、管理端和后端基础工程。
- 建立统一响应、统一异常、DTO/VO 和基础文档。
- 当前状态：已完成。

## 阶段 B：认证与后台基础
- 实现 JWT 登录、注册、短信验证码和 Token 刷新。
- 实现后台 RBAC、用户管理、权限中心和操作日志。
- 当前状态：已完成，并已迁移到 Cloud 服务。

## 阶段 C：内容与浏览
- 实现电影资料、分类、标签、演职员、上下架和用户端浏览。
- 实现 TMDb Top Rated 导入、来源字段和真实海报展示。
- 当前状态：已完成，当前实现位于 `dou-review-content-service`。

## 阶段 D：影评与互动
- 实现影评发布、详情、评论、点赞、收藏、关注和举报。
- 当前状态：已完成，相关能力分别位于 `dou-review-review-service` 和 `dou-review-interaction-service`。

## 阶段 E：审核与通知
- 实现敏感词、举报处理、处罚联动和通知中心。
- 当前状态：已完成。

## 阶段 F：搜索与推荐
- 实现 Elasticsearch 搜索、MySQL 降级查询、RabbitMQ 事件同步和 Redis 推荐缓存。
- 当前状态：已完成。

## 阶段 G：AI 与演示增强
- 实现 AI 选片、影评助手、审核摘要和 AI 用量统计。
- 当前状态：已完成，AI 能力位于 `dou-review-ai-service`。

## 阶段 H：Spring Cloud 微服务化
- 建立 `dou-review-cloud` 父工程和公共模块。
- 拆分 Gateway、认证、内容、影评、互动、搜索、推荐、后台和 AI 服务。
- 移除 Gateway 单体回退路由，所有 `/api/v1/**` 必须显式路由到 Cloud 服务。
- 当前状态：已完成，微服务版是当前运行目标。

## 阶段 I：单体归档
- 将早期单体后端移动到 `backend/legacy/dou-review-server`。
- 单体只作为论文架构演进对照，不承接新功能。
- 当前状态：已归档。

## 后续工作
- 完成全链路浏览器演示。
- 使用配置好的 `TMDB_READ_ACCESS_TOKEN` 导入真实电影数据。
- 使用配置好的 `DEEPSEEK_API_KEY` 捕获 AI 成功调用证据。
- 补充论文截图：Nacos、Gateway、RabbitMQ、Redis、Elasticsearch、TMDb 导入、AI 日志和后台治理。
