# 演示验收清单

## 1. 启动顺序
1. 启动中间件：
   - `docker compose -f deploy/docker/docker-compose.yml up -d`
2. 启动 Cloud 后端服务：
   - `mvn -f backend/dou-review-cloud/dou-review-auth-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-content-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-review-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-interaction-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-search-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-recommend-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-admin-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-ai-service/pom.xml spring-boot:run`
   - `mvn -f backend/dou-review-cloud/dou-review-gateway/pom.xml spring-boot:run`
3. 启动用户端：
   - `cd frontend/user-web && npm run dev`
4. 启动管理端：
   - `cd frontend/admin-web && npm run dev`

说明：`backend/legacy/dou-review-server` 是历史单体归档，不参与 Gateway 演示链路。

## 2. 中间件与 Gateway
- Nacos：确认 9 个 Cloud 服务健康注册。
- Gateway：访问未知 `/api/v1/**` 返回 Gateway `404`，不回退单体。
- MySQL：`dou_review` 数据库存在，Cloud 服务启动无表结构错误。
- Redis：验证码、推荐缓存、未读数量和详情缓存可以写入。
- RabbitMQ：确认领域事件、搜索事件和推荐事件队列存在。
- Elasticsearch：`GET http://127.0.0.1:9200` 返回集群信息。

## 3. 用户端流程
1. 打开 `http://127.0.0.1:5173/login`。
2. 使用 `13800000000 / Demo123456` 登录。
3. 打开首页、电影库和电影详情页。
4. 确认电影海报优先展示 TMDb 真实图片，缺失时使用占位图。
5. 查看电影影评、影评详情和写影评页面。
6. 执行点赞、收藏、评论、关注和举报。
7. 打开搜索页，确认混合搜索、搜索历史和推荐关键词正常。
8. 切换 AI 选片，使用场景预设生成推荐，确认可查看电影或搜索片名。
9. 打开电影详情页，点击 AI 影片解读，确认展示主题解读、影评切入角度、观影提示和剧透提醒。
10. 打开影评编辑页，使用 AI 影评助手生成提纲、标题、润色和风险提示，并确认可应用标题、提纲和润色文本。
11. 打开推荐页或首页推荐区域，确认推荐结果通过 Gateway 加载。
12. 打开消息中心，确认通知、未读数量、标记已读、删除已读和清空已读。
13. 打开个人中心，确认用户资料、影评历史、收藏记录和互动统计。

## 4. 管理端流程
1. 使用统一登录页登录 `13800000002 / Demo123456`。
2. 确认超级管理员跳转到 `http://127.0.0.1:5174/dashboard`。
3. 打开仪表盘、用户管理、内容管理、影评管理、举报中心、权限中心、配置中心和日志审计。
4. 在内容管理中配置 `TMDB_READ_ACCESS_TOKEN` 后导入 TMDb Top 100 或 Top 250。
5. 导入后执行 `重建搜索索引`，确认搜索结果包含真实海报。
6. 在影评管理中点击 AI 摘要。
7. 在举报中心中点击 AI 摘要。
8. 使用角色受限账号登录，确认菜单和接口权限符合预期：
   - `13800000001 / Demo123456`：内容管理员。
   - `13800000003 / Demo123456`：审核管理员。

## 5. 演示账号
- 普通用户：`13800000000 / Demo123456`
- 内容管理员：`13800000001 / Demo123456`
- 超级管理员：`13800000002 / Demo123456`
- 审核管理员：`13800000003 / Demo123456`
- 用户管理员：`13800000004 / Demo123456`
- 审计管理员：`13800000005 / Demo123456`

## 6. 构建验证
- Cloud 后端：`mvn -f backend/dou-review-cloud/pom.xml test`
- 用户端：`cd frontend/user-web && npm run build`
- 管理端：`cd frontend/admin-web && npm run build`

## 7. 建议截图
- Nacos 9 个服务列表。
- Gateway 路由配置和未知接口 `404`。
- TMDb 导入结果、真实海报和数据来源页面。
- RabbitMQ 队列。
- Redis 缓存 Key。
- Elasticsearch 索引重建和搜索结果。
- 用户端首页、电影详情、搜索、AI 选片、影评助手、消息中心和个人中心。
- 管理端仪表盘、AI 用量、影评 AI 摘要、举报 AI 摘要、权限中心、配置中心和日志审计。
- `ai_interaction_log` 中 `MOVIE_ADVICE`、`MOVIE_INSIGHT`、`REVIEW_ASSIST`、`MODERATION_SUMMARY` 成功或降级的 AI 调用记录。
