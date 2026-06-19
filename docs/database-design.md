# 数据库设计

## 1. 设计原则
- MySQL 是核心事实数据源。
- 所有核心表保留 `id`、`created_at`、`updated_at`、`created_by`、`updated_by`、`is_deleted`。
- 高频行为表通过唯一约束保证幂等。
- 统计字段优先放在独立统计表或读模型中，避免频繁更新主表。
- 当前微服务阶段共享 `dou_review` 数据库，后续可继续拆为服务独立数据库。

## 2. 用户与权限
- `sys_user`
- `auth_refresh_token`
- `sys_role`
- `sys_permission`
- `sys_user_role`
- `sys_role_permission`
- `sys_data_scope`

说明：
- `sys_user.role_code` 保存主要角色。
- 后台权限通过角色、权限和数据范围共同表达。

## 3. 内容域
- `movie`
- `movie_category`
- `movie_category_rel`
- `movie_tag`
- `movie_tag_rel`
- `person`
- `movie_person_rel`

说明：
- `movie.status`：`1` 表示上架，`0` 表示下架。
- `movie.source_provider` 和 `movie.source_id` 标识外部数据来源，`(source_provider, source_id)` 唯一，保证 TMDb 重复导入时更新而不是重复插入。
- `movie.poster_path` 和 `movie.backdrop_path` 保存 TMDb 图片路径或完整图片 URL，后端返回可展示的 `posterUrl` 和 `backdropUrl`。
- `movie.source_rank`、`vote_count`、`popularity` 和 `imported_at` 用于保留榜单和导入证据。
- `movie_category.category_name`、`movie_tag.tag_name`、`(person_name, role_type)` 唯一，便于幂等维护分类、标签和演职员。

## 4. 影评与互动
- `review`
- `review_content`
- `review_stat`
- `review_comment`
- `review_like`
- `review_favorite`
- `user_follow`

说明：
- `review.status`：`0` 待审核，`1` 已通过，`2` 已拒绝。
- `review_content` 单独保存正文，便于版本扩展和搜索索引。
- `review_like`、`review_favorite`、`user_follow` 使用唯一约束保证用户重复操作幂等。

## 5. 审核与风控
- `content_report`
- `moderation_task`
- `sensitive_word`
- `user_penalty`

说明：
- `content_report.status`：`0` 待处理，`1` 已采纳，`2` 已驳回。
- 举报采纳后可联动影评状态、处罚记录和通知。

## 6. 搜索、推荐与通知
- `search_history`
- `hot_keyword`
- `user_profile_tag`
- `recommend_item_log`
- `recommend_feedback`
- `notification`
- `notification_read`

说明：
- 搜索主读模型在 Elasticsearch 中，MySQL 保留必要的历史和业务数据。
- 推荐反馈用于异步更新推荐结果和论文展示。
- 通知读状态拆分为 `notification_read`，便于统计未读数量。

## 7. 日志与 AI
- `sys_operation_log`
- `sys_login_log`
- `ai_interaction_log`

说明：
- 操作日志用于后台审计。
- AI 日志只保存摘要和状态，不保存完整敏感输入。

## 8. 迁移脚本
- 当前共享库迁移脚本位于 `deploy/sql`。
- TMDb 来源字段迁移脚本：`deploy/sql/V2__movie_source_metadata.sql`。
