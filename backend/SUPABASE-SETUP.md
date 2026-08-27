# Glim Focus · Supabase 项目搭建步骤（M1）

> 目标：创建 Supabase 项目 → 执行 `backend/schema_v1.sql` → 把 URL/anon key 填入客户端 → 测试登录与同步。
> 前置：一个可登录 supabase.com 的邮箱账号（免费额度即可）。

---

## 第 1 步：创建项目

1. 打开 https://supabase.com → Sign in（GitHub / 邮箱均可）。
2. Dashboard → **New project**：
   - Name：`glim-focus`
   - Database Password：记好（之后用得到，先放着）
   - Region：**Singapore** 或 **Tokyo**（全球访问延迟均衡；若主要面向中国大陆用户可考虑香港/新加坡）
3. 等待 provisioning（约 1~2 分钟）。

## 第 2 步：执行 Schema

1. 左侧菜单 → **SQL Editor** → New query。
2. 粘贴 `backend/schema_v1.sql` 全部内容 → **Run**。
3. 确认输出无 error（6 张表 + RLS 策略创建成功）。

## 第 3 步：获取并填入客户端配置

> ⚠️ **必须复制 legacy anon key（旧版 anon public key），不要复制新版 publishable key。**

1. 左侧菜单 → **Project Settings → API**。
2. 在 **Project API keys** 区域：
   - **不要**使用带 `sb_publishable_` 前缀的 **Publishable key**（新版 key 会让 supabase-kt 报 "JWT is invalid"，见[官方迁移说明](https://supabase.com/docs/guides/getting-started/migrating-to-new-api-keys)）
   - **展开 "Legacy API keys" 区域**，复制其中的 **anon public** 值（`eyJ...` 开头的 JWT）
3. 复制两项并填入 `shared/src/commonMain/kotlin/com/chaozheng/glim/data/remote/SupabaseConfig.kt`：
   ```kotlin
   const val URL = "https://你的项目ref.supabase.co"
   const val ANON_KEY = "你的legacy-anon-key（eyJ开头）"
   ```

> 若 Dashboard 未显示 "Legacy API keys"：在 Project Settings → API 顶部切换视图，或点击 "Show legacy keys" 展开旧版密钥。

## 第 4 步：启用登录方式（邮箱必开；Google/Apple 可选）

1. 左侧菜单 → **Authentication → Providers**：
   - **Email**：Enable（默认允许新用户注册）
   - **Google**：Enable 并按提示填 OAuth Client ID/Secret（Google Cloud Console 创建）
   - **Apple**：Enable 并按提示填 Services ID/Key（Apple Developer 后台）
2. 邮箱验证：默认开启确认邮件。测试时可在 **Authentication → Providers → Email** 关闭 "Confirm email" 以减少测试摩擦（正式发布再开）。

## 第 5 步：验证

1. 重新构建 Android（`./gradlew :androidApp:assembleDebug`），安装。
2. 进入登录页 → 注册邮箱账号 → 登录成功。
3. 完成一次专注 → 数据落本地；登录后触发同步（跨端验证在 iOS 接入后）。

## 常见问题

| 现象 | 处理 |
| :--- | :--- |
| 登录报 `Failed to fetch` | URL/anon key 填错；确认第 3 步复制无误 |
| 报 `JWT is invalid` | **填成了新版 publishable key**（`sb_publishable_` 前缀）；改填 Legacy API keys 里的 anon public（见第 3 步） |
| 注册成功但登录失败 | Email 确认未点击；或临时关闭 Confirm email |
| 同步无数据 | 确认 schema 已执行；检查 RLS（anon 已被 revoke，必须登录态操作） |
| CORS（仅 Web 测试） | 客户端 App 不受 CORS 限制，无需配置 |

## 安全备忘

- anon key 仅能访问 RLS 允许的数据（每行必须 `auth.uid() = user_id`），泄露不构成风险。
- **service_role key 绝不进客户端**（Dashboard 里能看到，勿复制到 App）。
- 生产发布前：把 URL/anon key 改为构建期注入（Phase 3 处理）。
