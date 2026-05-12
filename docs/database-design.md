# Database Design

## 1. Design Rules
- All core tables include:
  - `id`, `created_at`, `updated_at`, `created_by`, `updated_by`, `is_deleted`
- High-concurrency behavior tables use unique constraints for idempotency.
- Counter fields stored in dedicated `*_stat` tables.

## 2. Core Tables

### 2.1 Identity and Permission
- `sys_user`
- `sys_role`
- `sys_permission`
- `sys_user_role`
- `sys_role_permission`
- `sys_data_scope`

### 2.2 Content Domain
- `movie`
- `movie_category`
- `movie_category_rel`
- `movie_tag`
- `movie_tag_rel`
- `person`
- `movie_person_rel`

Notes:
- `movie.status`: `1` published, `0` offline.
- `movie_category.category_name`, `movie_tag.tag_name`, and `(person_name, role_type)` are unique to support idempotent metadata maintenance.

### 2.3 Review and Interaction
- `review`
- `review_content`
- `review_stat`
- `review_comment`
- `review_like`
- `review_favorite`
- `user_follow`

Notes:
- `review.status`: `0` pending, `1` approved, `2` rejected.
- `review_content` stores the body separately for versioning and search.
- `review_like`, `review_favorite`, and `user_follow` use unique constraints for idempotency.

### 2.4 Moderation and Risk Control
- `content_report`
- `moderation_task`
- `sensitive_word`
- `user_penalty`

Notes:
- `content_report.status`: `0` pending, `1` accepted, `2` rejected.
- Accepted review reports create penalty records and reject the target review.

### 2.5 Search and Recommendation
- `search_history`
- `hot_keyword`
- `user_profile_tag`
- `recommend_item_log`
- `recommend_feedback`

### 2.6 Notification and Audit
- `notification`
- `notification_read`
- `sys_operation_log`
- `sys_login_log`
