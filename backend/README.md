# Glim Focus · Backend（Supabase）Schema v1

> 阶段：M1 同步地基 · Schema 已定稿（2026-08-26），客户端接入在 M1 实施

## 一、Schema 总览（`schema_v1.sql`）

| 表 | 用途 | 主键 | 备注 |
| :--- | :--- | :--- | :--- |
| `users_profile` | 用户扩展资料 | `id` = auth.users.id | 资料/昵称 |
| `devices` | 设备管理 | `id` (uuid) | 平台 android/ios，多端去重 |
| `focus_sessions` | 专注会话（云端副本） | `id` (uuid) | 与本地 Room 表同构 |
| `cat_profile` | 猫咪档案（每用户单行） | `user_id` | exp / form_level / current_skin_id |
| `skin_ownership` | 皮肤拥有记录 | `(user_id, skin_id)` | 解锁状态跨端同步 |
| `sync_meta` | 增量同步游标 | `user_id` | 每表 since cursor |

## 二、同步协议 v1（设计要点）

1. **离线优先**：一切写入先落本地 Room，联网后异步上云；弱网体验与在线一致。
2. **幂等**：`focus_sessions.id` = 客户端生成的 UUID（会话幂等键），云端 upsert 不重不漏——双端同一次专注只记一次。
3. **冲突策略**：`updated_at`（epoch millis，客户端写入）Last-Write-Wins；云端字段 `updated_at timestamptz` 由客户端显式写入（非 now()），保证 LWW 语义一致。
4. **删除语义**：tombstone 软删除传播，双端删除行为一致。
5. **增量拉取**：`sync_meta.cursor_*` 记录各表最后拉取时间戳；客户端 `GET ?since=cursor&user_id=me` 拉取 `updated_at > cursor` 的行，合并后推进游标。
6. **鉴权**：Supabase Auth（邮箱 + Apple + Google）；RLS 以 `auth.uid()` 隔离数据；仅 `authenticated` 角色可读写（anon 已 revoke）。

## 三、RLS 原则

- 全部 6 张表启用 RLS，策略统一为 `auth.uid() = user_id`（`users_profile`/`sync_meta` 为 `= id`）。
- 客户端永远通过 Supabase client（JWT）访问，不暴露 service_role key。

## 四、后续实施（M1 计划）

- [ ] Supabase 项目创建 + `schema_v1.sql` 执行
- [ ] Auth：邮箱验证、Apple / Google OAuth、令牌刷新
- [ ] 客户端：Supabase Kotlin SDK（KMP）接入 shared，同步引擎（离线队列 + since cursor + LWW 合并）
- [ ] `devices` 注册 / 撤销（登录时 upsert 当前设备）
- [ ] 同步专项测试：双设备并发、断网恢复、卸载重装
