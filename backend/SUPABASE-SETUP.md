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
   - **Google**：Enable 并按提示填 OAuth Client ID/Secret（获取方法见**附录 B**）
   - **Apple**：Enable 并按提示填 Service ID / Team ID / Key ID / Private Key（获取方法见**附录 A**）
2. 邮箱验证：默认开启确认邮件。测试时可在 **Authentication → Providers → Email** 关闭 "Confirm email" 以减少测试摩擦（正式发布再开）。
3. 若暂不接入 Apple/Google，可先跳过本步（仅邮箱登录即可测试 M1 同步）。

## 第 4.5 步：配置 OAuth 回跳深链（Google/Apple 一键登录必需）

> 一键登录走"浏览器 OAuth → 完成后跳回 App"流程，需要深链回跳。

1. Supabase → **Authentication → URL Configuration → Redirect URLs** → 添加：
   ```
   glim://login-callback
   ```
2. 客户端已内置：
   - Android：`AndroidManifest.xml` 已注册 scheme `glim` / host `login-callback`
   - iOS：`Info.plist` 已注册 `CFBundleURLTypes` scheme `glim`
3. 未配置此项 → 浏览器 OAuth 授权后无法跳回 App（表现为浏览器停在 Supabase 页面）。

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

---

# 附录 A：Apple 开发者后台信息获取（Sign in with Apple）

> 给 Supabase 的 Apple Provider 需要 **4 项**：Service ID（即 Client ID）、Apple Team ID、Key ID、Private Key（.p8）。
> 前置：**Apple Developer Program 付费会员**（$99/年，你已具备）。以下操作均在 https://developer.apple.com → **Certificates, Identifiers & Profiles** 页面进行。

## A.1 获取 Apple Team ID

1. developer.apple.com → 右上角头像 → **Membership**
2. 页面顶部 **Team ID**（10 位字母数字，如 `A1B2C3D4E5`）→ 复制

## A.2 创建 App ID（应用标识）

> 让"Sign in with Apple"能力挂到你的 App 上。

1. **Identifiers** → 点 **+**（Register a New Identifier）
2. 选 **App IDs** → Continue
3. **App** 类型 → Bundle ID 选 **Explicit**，填 `com.chaozheng.glim`
4. Capabilities 勾选 **Sign in with Apple** → Continue → Register

## A.3 创建 Services ID（这就是 Supabase 要的 Service ID）

> Sign in with Apple 的 OAuth 客户端标识，供 Supabase 后台回调使用。

1. **Identifiers** → 点 **+**
2. 选 **Services IDs** → Continue
3. **Identifier** 填一个唯一值，例如 `com.chaozheng.glim.signin`（记下它，就是 Service ID）→ 描述随意 → Continue
4. 勾选 **Sign in with Apple** → 点 **Configure**：
   - **Primary App ID**：选 A.2 创建的 App ID（`com.chaozheng.glim`）
   - **Domains and Subdomains**：填 `你的项目ref.supabase.co`（即回调地址的**域名部分**，不带 https/路径；Apple 要求 Return URL 的域名必须在此登记过。以后有自己的官网域名可追加）
   - **Return URLs**：填 Supabase 回调地址 `https://<你的项目ref>.supabase.co/auth/v1/callback` —— 这里**不是 Glim 自己的域名**，是 Supabase 的认证回调；`<项目ref>` 见 Supabase Dashboard → Project Settings → General → **Reference ID**（或 Project URL 中间那段，与 `SupabaseConfig.URL` 里的必须一致）
   - Save → Continue → Register

## A.4 创建 Key 并下载 Private Key（.p8）

> ⚠️ **.p8 只允许下载一次**，丢失只能重建 Key。

1. 左侧 **Keys** → 点 **+**
2. Key Name 随意（如 `glim-signin`）→ 勾选 **Sign in with Apple** → **Configure** → Primary App ID 选 A.2 的 App ID → Save
3. **Key ID**（8~10 位）→ 记下
4. 点 **Download** → 得到 `.p8` 文件 → **立即妥善保存**（内容是 PEM 文本，含 `-----BEGIN PRIVATE KEY-----`）

## A.5 填入 Supabase

Supabase → **Authentication → Providers → Apple** → Enable：

| Supabase 字段 | 对应 |
| :--- | :--- |
| Service ID | A.3 的 Services ID（`com.chaozheng.glim.signin`） |
| Apple Team ID | A.1 的 Team ID |
| Key ID | A.4 的 Key ID |
| Private Key | A.4 下载的 `.p8` **全文内容**（含 BEGIN/END 行） |

> 提示：Service ID 与 App 的 Bundle ID 不同——Apple 强制"App 内登录"与"服务端回调登录"用两个标识，Supabase 走的是服务端流程，所以填 Services ID。

---

# 附录 B：Google 开发者后台信息获取（Google Sign-In）

> 给 Supabase 的 Google Provider 需要 **2 项**：OAuth Client ID + Client Secret（**Web application** 类型）。
> 另需为 App 原生登录创建 Android / iOS 客户端（Phase 1 后半接入时用）。全部在 https://console.cloud.google.com 操作。

## B.1 创建项目

1. console.cloud.google.com → 顶部项目下拉 → **New Project** → 命名 `glim-focus` → Create
2. 确认右上角项目切换到 `glim-focus`

## B.2 配置 OAuth 同意屏幕（必须，否则无法创建 OAuth 客户端）

1. **APIs & Services → OAuth consent screen**
2. User Type 选 **External** → Create
3. 填写：App name（如 Glim Focus）、User support email、Developer contact email → Save and Continue
   （后续"Scopes / Test users"页可直接 Continue；发布状态保持 **Testing** 即可，测试邮箱可加进 Test users）

## B.3 创建 Web OAuth 客户端（给 Supabase 用）

1. **APIs & Services → Credentials** → 点 **Create Credentials** → **OAuth client ID**
2. Application type 选 **Web application**
3. **Authorized redirect URIs** 点 Add URI，填 `https://<你的项目ref>.supabase.co/auth/v1/callback`
4. Create → 弹窗显示 **Client ID** 和 **Client Secret** → 复制（也可在 Credentials 列表点铅笔图标随时查看）

## B.4 填入 Supabase

Supabase → **Authentication → Providers → Google** → Enable：

| Supabase 字段 | 对应 |
| :--- | :--- |
| Client ID | B.3 的 Web Client ID |
| Client Secret | B.3 的 Web Client Secret |

## B.5（App 原生 Google 登录用，Phase 1 后半接入时创建）

同样在 **Credentials → Create Credentials → OAuth client ID**：

- **Android**：Application type 选 Android → Package name 填 `com.chaozheng.glim` → SHA-1 指纹（见 B.6）→ Create
- **iOS**：Application type 选 iOS → Bundle ID 填 `com.chaozheng.glim` → Create

> 三者关系：Web 客户端 = Supabase 后台做 OAuth 跳转用；Android/iOS 客户端 = App 内"原生 Google 登录按钮"用。缺 Web 客户端，Supabase 侧登录会失败；缺 Android/iOS 客户端，App 内一键登录按钮不可用（仍可用邮箱登录）。

## B.6 获取 Android SHA-1 指纹（仅 B.5 Android 客户端需要）

**Debug 签名**（日常开发）——Windows PowerShell：

```powershell
keytool -list -v -keystore "$env:USERPROFILE\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
```

macOS：

```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

找到 **SHA1:** 行（形如 `AA:BB:CC:...`）→ 填入 B.5 的 Android 客户端。

> Release 签名：发布前用正式 keystore 生成对应 SHA-1，再补建一个 Android 客户端（Phase 3 处理）。
