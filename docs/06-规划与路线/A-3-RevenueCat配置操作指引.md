# RevenueCat 配置指南（Glim Focus v1.1）

> **版本**：2.1（2026-10-22 补 §3 凭证排障）｜ **性质**：操作手册 —— **在三个后台里点**，不写代码
> **适用**：v1.1 唯一的内购商品 `glim_plus_lifetime`
>
> | 本文负责 | 本文不负责 |
> | :--- | :--- |
> | ASC / Play Console / Google Cloud / RevenueCat 四个后台怎么配 | 代码怎么接 → 《[A-5 接法验证](A-5-RevenueCat-KMP接法验证.md)》§六 |
> | 配完要交回给开发的值 | 对外文案 → 《[Glim+ 商店与付费墙文案](../04-发布与运维/Glim+商店与付费墙文案.md)》 |
> | 沙盒怎么验、哪些坑 | 任务顺序与 DoD → 《[v1.1 开发计划](v1.1开发计划.md)》 |
>
> 后台菜单名以 2026-10-20 核实的官方文档为准。Apple / Google 改版频繁，**找不到就按 §10 的来源重新定位，不要凭记忆点**。

---

## 1. 先看这张时间表

有两处**必须等**，决定了整件事的顺序。先做要等的，别留到最后。

| 顺序 | 步骤 | 耗时 | 为什么排这儿 |
| :-- | :--- | :--- | :--- |
| ① | §3 Google Cloud 服务账号 | 点完 10 分钟，**生效要等最多 36 小时** | 最长的等待，第一天就要做掉 |
| ② | §4 ASC 建商品 + 提交审核 | 30 分钟，**审核要等** | 审核通过前 SDK 查不到商品 |
| ③ | §5 ASC 内购密钥 | 10 分钟 | 不依赖别的 |
| ④ | §6 Play 建商品 | 15 分钟 | 不依赖别的 |
| ⑤ | §7 RevenueCat 项目结构 | 20 分钟 | 要等 ①②④ 都就绪 |
| ⑥ | §8 退款通知 | 20 分钟 | 要等 ① 满 36 小时，否则连接会报错 |
| ⑦ | §9 沙盒验证 | 半天 | T2 代码接完之后 |

**开工前确认三件已经就绪的事**：

- ASC 付费应用协议、税务与银行信息已结清（2026-10-05 闭环）—— 这是总闸，没过的话商品建了也查不到
- Play 商户账号已绑定（1.0 已正式上架）
- 代码侧权益层已在 main（`domain/pro/Entitlements.kt`）—— RevenueCat 接进来只替换这一层的 store 实现，不引入第二套状态

---

## 2. 先把名字定死

改名意味着两端重建商品、重新过审。**现在定，以后不动。**

| 项 | 值 |
| :--- | :--- |
| Entitlement ID | `glim_plus` |
| 商品 ID（**两端同名**） | `glim_plus_lifetime` |
| Offering ID | `default` |
| Package | `$rc_lifetime`（RevenueCat 预置的 Lifetime 类型） |
| iOS Bundle ID | `com.chaozheng.glim` |
| Widget Bundle ID | `com.chaozheng.glim.widget` |
| App Group | `group.com.chaozheng.glim` |
| 对外展示名 | **Glim+**（不叫「专业版」「会员」——它不是会员制） |

**商品只有一个**：一次买断全部、含后续追加，不做任何单项商品（2026-10-05 拍板）。

**价格**（2026-10-21 拍板）：**单一价 $6.99 / ¥28 / SGD 7.98**，**不设早鸟与原价两档**。
两端都只能选固定价位点，按最接近的选，选完把实际值回填《最终宣发文案》。

---

## 3. Google Cloud：服务账号（最先做，要等 36 小时）

RevenueCat 靠它读 Play 的订单与退款。官方给了两条路，**优先用自动脚本** —— 手动步骤多、最容易漏权限。

1. 按官方文档在 **Google Cloud Shell** 跑 RevenueCat 给的脚本，产出 `revenuecat-key.json`
   - 脚本会自动启用 `androidpublisher.googleapis.com`、`playdeveloperreporting.googleapis.com`、`pubsub.googleapis.com`，并建服务账号 `revenuecat-service-account`
   - 手动路线：建服务账号 → 启用 **Google Play Android Developer API**、**Google Play Developer Reporting API** 与 **Cloud Pub/Sub API** → 下载 JSON
   - ⚠️ **API 必须和 JSON 里的 `project_id` 在同一个 Cloud 项目**。开在别的项目会一路红到 36 小时之后才发现白等
2. **Play Console → Users and permissions → Invite user**，邮箱填 **JSON 里的 `client_email`**（形如 `revenuecat-service-account@<project>.iam.gserviceaccount.com`），**不是自己的 Google 账号**
   - **App permissions**：把你的 app 加进去
   - **Account permissions**（四项，注意是**账号级**，授在 App permissions 下不算数）：

     | 权限 | 为什么需要 |
     | :--- | :--- |
     | View app information and download bulk reports (read-only) | 读 app 与商品目录 |
     | View financial data, orders, and cancellation survey responses | 校验购买、读订单 |
     | Manage orders and subscriptions | 退款/撤销 —— §8 依赖它；少勾会导致退款/撤销读不到 |
     | Manage store presence（在 Store presence 分类下） | 仅 RC 的 Product Editor 需要；我们商品手工建，可不给 |
3. **RevenueCat → Project Settings → Google Play app → Service account credentials** → 上传 JSON

⏳ **最多 36 小时生效。** 期间报 `Invalid Play Store credentials`（503 / 521），或后台三条检查变红，**是正常的，不要反复重配**。
这 36 小时也是 §8 的前置：不满 36 小时去连 Pub/Sub 会报凭据错误。

**等不及的三招（按这个顺序试）**

1. **手动重跑验证**：RC → Apps → Play Store app → 上传 JSON 那栏下方的状态标签（如 `Credentials need attention`）→ **Credentials Validation Details** → 点 **Check credentials**。
   这个弹窗同时显示 **Project ID / Private Key ID / Client Email**，正好用来核对上传的是不是那一份 JSON。
2. **官方加速技巧**（官方文档第 3 步 info 注记）：Play Console → app Dashboard → **Monetize** → **Products** → **Subscriptions / In-app products** → 把**任意一个商品的描述改一下并保存** → 等 3–5 分钟 → 回 RC 点 **Check credentials** → 生效后把描述改回。
   原理是逼 Google 刷新该开发者账号的 API 授权缓存。官方原文：「不保证成功，但历史上对不少人有效」。
3. **核对服务账号状态**：Cloud Console → IAM & Admin → Service Accounts，看是否 **Enabled**。Google 检测到密钥泄露会**自动禁用**账号；这种情况官方建议**重新生成** JSON，而不是重新启用。

**判定标准（我们只有一个 INAPP，没有订阅）**

只看 `Can read the Google Play in-app product catalog` 变绿 **+ 一次沙盒购买成功**。
`Can validate Google Play subscription purchases` 和 `Can read the Google Play subscription catalog and base plans` 对没有订阅的商品可能长期红 —— 那是探测端点的行为，不是配置错，不要为此反复重配。

> 凭证没绿之前，RC 拿不到 Offering → 付费墙不可购买、诊断行显示 `NO_OFFERINGS` / `PRODUCT_UNAVAILABLE`，属预期状态。
> 这段时间先跑 iOS 侧，Android 只验非购买路径（详见《[v1.1 沙盒验收清单](../04-发布与运维/v1.1-沙盒验收清单.md)》§0.1）。

---

## 4. App Store Connect：建商品

1. ASC → 你的 App → **Monetization → In-App Purchases** → 「+」
2. 类型选 **Non-Consumable（非消耗型）**

   ⚠️ **不是** Auto-Renewable Subscription。订阅整块推到 v1.2；**选错类型不可改，只能换新 ID 重建**。
3. **Product ID**：`glim_plus_lifetime`；Reference Name 随意（仅后台可见）
4. 价格：选 **$6.99** 对应的价位点（中国区 **¥28**、新加坡 **SGD 7.98**，见 §2）
5. **本地化至少两条**（简体中文 + 英文）：文案直接抄《[Glim+ 商店与付费墙文案](../04-发布与运维/Glim+商店与付费墙文案.md)》§二

   ⚠️ **显示名与描述不得相同** —— Apple 以 Guideline 2.3.2 打回过这种写法。
6. **审核信息**：Paywall 那一屏的截图 + 审核备注

   ⚠️ 没有截图提交不了。截图要用**真实价格**重拍，别用占位价。
7. 状态推进到 **Ready to Submit**

内购可随版本一起提交，也可单独提交审核；**无论哪种，审核通过前 SDK 查不到这个商品**（Offering 会是空的，那不是代码 bug）。

---

## 5. App Store Connect：内购密钥（RevenueCat 的钥匙）

RevenueCat 走 StoreKit 2，**不配这把钥匙交易记不上账**。

1. ASC → **Users and Access → Integrations → In-App Purchase** → **Generate In-App Purchase Key**
2. 下载 `.p8`。**只能下载一次**，丢了只能作废重建。按密码对待：不进仓库、不进聊天工具
3. 同页顶部记下 **Issuer ID**

   看不到的话，在同一区域随便建一把 App Store Connect API Key，Issuer ID 就会显示出来（两种 key 共用同一个 Issuer ID）
4. **RevenueCat → Apps & providers → 你的 iOS app → In-app purchase key configuration** → 上传 `.p8` + 填 Issuer ID
5. 确认该区域显示 **valid**。报错通常是 `.p8`、Key ID、Issuer ID 三者对不上

> **App Store Connect API Key 与 In-App Purchase Key 是两把不同的钥匙**，别混用。

---

## 6. Play Console：建商品

⚠️ **先传一个声明过 BILLING 的包，否则这一页是空的。** Play 的原话是
「To add one-time products, you need to add the BILLING permission to your APK」——
它要求**已上传的** APK/AAB 里有 `com.android.vending.BILLING`。这条权限正常由
Play Billing Library 合并进来；v1.1 的 `androidApp/src/main/AndroidManifest.xml`
已手写一条，先传一个**内部测试**包即可解锁本页（versionCode 7，见
《[GooglePlay 发布操作手册](../04-发布与运维/GooglePlay发布操作手册.md)》§二）。

1. **Monetize with Play → Products → One-time products** → 新建
2. Product ID 填**同样的** `glim_plus_lifetime`，价格与名称/描述见文案文档
   （中文描述压在 **66 字**内 —— Play 的 200 字符是**单字节**口径，CJK 一字三字节）
3. **激活（Active）** —— 未激活的商品 RevenueCat 导不进来

---

## 7. RevenueCat：项目结构

1. 建 Project（一个 Glim 项目，底下挂两个 app）
2. 加 **App Store app**（`com.chaozheng.glim`）与 **Play app**（同包名）
3. **Products**：把两端的 `glim_plus_lifetime` 导入 / 录入
4. **Entitlements**：建 `glim_plus`，**两个商品都挂上去**

   挂漏一个的后果：那一端买完 `glim_plus` 不生效，等于买了没用。

   > ⚠️ **挂齐 ≠ 能跨端。** v1.1 用 RevenueCat **匿名 App User ID**（账号体系在 v1.2），
   > 匿名 ID 是**设备/平台绑定**的：iOS 上买的，Android 上既查不到也恢复不了 ——
   > Apple 的凭据在 Android 无从查询，反之亦然。
   > 同一端换机/重装可以靠「恢复购买」找回（走的是商店账号，不是匿名 ID）。
   > **对外不要承诺「一次购买，双端通用」。**
5. **Offerings**：建 `default`，加一个 `$rc_lifetime` 包，指向商品
6. **API Keys**：记下两个 **public SDK key**（`appl_…` / `goog_…`）

   ⚠️ **secret key 永远不进客户端。** public key 可以进仓库，但统一放一处配置对象
   （参照 `analytics/AnalyticsConfig`），别散落两端。

---

## 8. 退款通知（别跳过）

没有这一步产品不会崩，但会出现一个很难查的现象：**用户退款了，App 里仍显示「已解锁」**，
直到他下次打开 app 触发同步。官方文档对一次性商品明确写了这个后果。

Glim 对撤销比一般 app 敏感：**桌面小组件的权益门**（`widgetSnapshotFor`）在未解锁时会把共享容器
整个清空 —— 收不到退款通知，退款用户的桌面上会一直停着购买期间的数据。

### 8.1 Google Play（Pub/Sub 实时开发者通知）

1. 确认服务账号所在的 Cloud 项目已启用 **Pub/Sub**
2. **RevenueCat → Google Play App Settings → Connect to Google**：选现有 topic 或让它新建，复制 topic 名
3. **Play Console → Monetize → Monetization setup**：粘贴 topic 名，
   **Notification content 选「Subscriptions, voided purchases, and all one-time products」**

   ⚠️ 只勾订阅 **收不到一次性商品的退款** —— 我们只有一次性商品。
4. 点 **Send test notification**，回 RevenueCat 看到 **Last received** 有新时间戳才算通

**三个已知坑**（均来自官方 troubleshooting）：

- 服务凭据创建后**不满 36 小时**就去连，会报凭据错误（同 §3 的等待窗口）
- 测试通知失败时，可能要把 `google-play-developer-notifications@system.gserviceaccount.com`
  以 **Pub/Sub Publisher** 角色加到该 topic
- Cloud 项目开了 **Domain Restricted Sharing** 时连接会报 server error

### 8.2 Apple（App Store Server Notifications）

**ASC → 你的 App → App Information → App Store Server Notifications**，
把 RevenueCat 给的 URL 填进 **Production** 与 **Sandbox** 两个槽（两个都要）。

> RevenueCat 对 Apple 这侧的措辞是「不强制、但强烈建议」。
> 对我们而言它决定退款多久反映到权益上，**按必做处理**。

---

## 9. 沙盒验证

### 9.0 先在模拟器上跑通（不需要沙盒账号）

仓库里有 `iosApp/Glim.storekit`，已接在共享 scheme 的 Run 动作上：
**Xcode 直接运行就会走本地 StoreKit 配置**，模拟器上即可完成一次「假购买」。

它验不了服务端（RevenueCat、收据、退款通知都不经过），但能在动用沙盒账号之前
把**代码接线**的问题挤干净：商品 ID 拼错、权益名对不上、购买回调没处理，都会在这里现形。
商品 ID 与代码的一致性由 `tools/check_billing_ids.py` 在 CI 上守着（见 `domain/pro/BillingIds.kt`）。

### 9.1 怎么进沙盒

| 端 | 做法 |
| :--- | :--- |
| iOS | ASC → Users and Access → **Sandbox** 建测试账号。**在 设置 → App Store → 沙盒账户 里登录**，不是在 App Store 里登录。别用自己的真实 Apple ID 买 |
| Android | Play Console → **License testing** 加测试账号；该账号还必须是**测试轨道的测试人员**，且安装的包来自轨道 —— 直接 sideload 的包查不到商品 |

### 9.2 必测六条

1. **购买成功** → `glim_plus` 立刻生效；杀进程重开仍然生效
2. **恢复购买**（同一端换机 / 重装）→ 入口必须常驻可见（Apple Guideline 3.1.1 硬要求）
3. **用户取消购买 ≠ 失败** → 不弹错误提示
4. **未购买时专注主流程完全不受影响** → 氛围落回「跟随昼夜」、拍立得基础版式仍免费可分享
5. **退款后权益真的撤销**（依赖 §8）→ 氛围落回「跟随昼夜」、日记卡落回经典版式并重新盖上落款、
   **桌面小组件变回锁定态且不再显示任何真实数据**
6. **跨端不要误报** → iOS 买过之后在 Android 上应显示未解锁（这是 v1.1 的预期行为，不是 bug），
   提示文案不能说「你已购买，请恢复」

> 第 5 条里 Apple 沙盒的退款要在 ASC 的沙盒用户管理里手动触发，真机上没有入口。
> 具体点法等 T2 接完补进来 —— 现在写等于猜。

---

## 10. 配完交回给开发的四样东西

T2 开工只需要这四个值，其余都在后台里：

1. iOS public SDK key（`appl_…`）
2. Android public SDK key（`goog_…`）
3. 确认 Entitlement ID = `glim_plus`
4. 确认商品 ID = `glim_plus_lifetime`（两端一致）

之后代码侧按《A-5》§六 接；**沙盒六条全过之后，`FeatureFlags.PRO_ENABLED` 才置 true** ——
购买通道没通就露出入口，等于一扇推不开的门（Guideline 2.1）。

---

## 11. 坑表

| 坑 | 说明 |
| :--- | :--- |
| 商品过审前 SDK 查不到 | Offering 为空不是代码 bug，先看商店后台状态 |
| Play 凭据 36 小时 | 见 §3，提前配；§8 也卡这个窗口 |
| 税务 / 银行未结清 | 商品永远查不到（已闭环，但换主体会重来一遍） |
| 商品类型选成订阅 | **不可改**，只能换新 ID 重建 |
| 两端 ID 不一致 | 能跑，但要写映射表，没必要 |
| **以为挂齐商品就能跨端** | 匿名 ID 平台绑定，跨端要等 v1.2 账号。见 §7.4 |
| **Play 通知只勾了订阅** | 一次性商品的退款收不到。见 §8.1 |
| **带 Widget 的构建签不出来** | CI 用 `CODE_SIGNING_ALLOWED=NO`，**永远不会提醒你**。2026-10-21 实测的根因不是 App Groups，而是 `GlimWidget` 没引用 `Config.xcconfig` → `$(TEAM_ID)` 为空。已修并加了静态检查（`tools/check_xcode_signing.py`）；动过 target/签名/版本号就在本地真归档一次 |
| `PRO_ENABLED` 提前打开 | 沙盒六条全过之后才置 true |
| 审核截图用了占位价 | 价格与商店不一致会引起质疑，T2 接通后用真实价格重拍 |
| **没传过含 BILLING 的包就去 Play 建商品** | 商品页根本不让建。见 §6 开头 |

### 11.1 付费墙是空的 —— 先看 app 自己的诊断

「连不上 RevenueCat / 看不到 offering」的原因有五六种，症状完全一样：价格空、按钮灰。
T2 因此在代码里加了一层体检（`domain/pro/StoreDiagnosis.kt`），**它会直接说断在哪一环**：

| `StoreDiagnosis` | 含义 | 去哪修 |
| :--- | :--- | :--- |
| `NOT_CONFIGURED` | key 为空或前缀不对（两端粘反了） | 本文 §10 的 key；`PurchasesConfig` |
| `NO_OFFERINGS` | 后台一个 offering 都没有 | §7 |
| `OFFERING_MISSING` | 有别的 offering，没有 `default` | §7 |
| `PACKAGE_MISSING` | offering 里没有 `$rc_lifetime`，或 package 没挂商品 | §7 |
| `PRODUCT_ID_MISMATCH` | package 挂的商品不是 `glim_plus_lifetime` | §2 |
| `PRODUCT_UNAVAILABLE` | 商店侧查不到商品（ASC 未过审 / Play 未 Active） | §4、§6 |
| `CREDENTIALS` | Play 服务账号未满 36 小时，或 ASC 内购密钥没传 | §3、§5 |
| `NETWORK` / `STORE_PROBLEM` | 与配置无关，重试 | — |

前五种 `isConfigIssue` 为 true —— **这类重试一万次也不会好**，必须回后台改。

---

## 12. 随 v1.1 一起要改的合规项

配置之外、但同属「这版开始卖东西」的一揽子：

- [x] `iosApp/iosApp/PrivacyInfo.xcprivacy` 补购买相关的数据类型声明
      （2026-10-21：`NSPrivacyCollectedDataTypePurchaseHistory`，值与 RevenueCat 上游清单一致。
      必须写在我们自己的清单里 —— SDK 那份随 SPM 分发的清单不会跟着 Kotlin 静态 framework 进包）
- [ ] Play 数据安全表同步更新
- [x] 《提审文案》里「含内购：**否**」翻面（2026-10-21）
- [x] ASC 的 App ID 启用 **App Groups** 并重建 provisioning profile（Widget 必需）
      2026-10-21 本地归档通过，签出的 `GlimWidget.appex` 里确实带着 `group.com.chaozheng.glim` ——
      **开发**描述文件已支持。分发描述文件待首次正式归档上传时确认
- [ ] 商店中文 localization 提交（10-17 拍板时仍未提交）

---

## 13. 配置核对清单

全部打勾再交给开发：

- [ ] 服务账号 JSON 已传 RevenueCat，且**已过 36 小时**（或 `Check credentials` 已通过）
- [ ] Play 权限四项勾在 **Account permissions**，邀请邮箱 = JSON 的 `client_email`
- [ ] RC 的 `Can read the Google Play in-app product catalog` 已变绿（另两条订阅检查红属预期）
- [ ] ASC 商品 = Non-Consumable，ID = `glim_plus_lifetime`，中英本地化各一套且显示名 ≠ 描述
- [ ] ASC 商品已到 Ready to Submit 并提交审核
- [ ] `.p8` + Issuer ID 已传，RevenueCat 显示 valid
- [ ] Play 商品已 Active
- [ ] RevenueCat：两个 app、两个商品、entitlement `glim_plus` 挂齐两端、offering `default` + `$rc_lifetime`
- [ ] Pub/Sub topic 已连，Play 侧选了「包含 all one-time products」，测试通知已收到
- [ ] Apple Server Notifications 的 Production 与 Sandbox 两个 URL 都填了
- [ ] 两个 public key 已交给开发；secret key 没有出现在任何代码或聊天记录里

---

## 14. 来源（2026-10-20 核实）

- [In-App Purchase Key Configuration — RevenueCat](https://www.revenuecat.com/docs/service-credentials/itunesconnect-app-specific-shared-secret/in-app-purchase-key-configuration)
- [Google Play 服务凭据 — RevenueCat](https://www.revenuecat.com/docs/service-credentials/creating-play-service-credentials)
- [Play 服务凭据排障 — RevenueCat](https://www.revenuecat.com/docs/service-credentials/creating-play-service-credentials/troubleshooting)
- [Google 实时开发者通知 — RevenueCat](https://www.revenuecat.com/docs/platform-resources/server-notifications/google-server-notifications)
- [平台服务器通知总览 — RevenueCat](https://www.revenuecat.com/docs/platform-resources/server-notifications)
- [识别用户（匿名 ID 的限制）— RevenueCat](https://www.revenuecat.com/docs/customers/identifying-customers)
- [创建一次性商品 — Google](https://developer.android.com/guide/playpoints/create-products-one-time)

---

## 15. 修订记录

- **2026-10-22（v2.1）**：补 §3 的凭证排障 —— 官方四项账号级权限（原写「两项」不全）、`client_email` 核对、`Check credentials` 手动重跑、改商品描述刷新授权的官方加速技巧、服务账号被自动禁用的坑，以及「只有 INAPP 时两条订阅检查红属预期」的判定口径。同步进《[v1.1 沙盒验收清单](../04-发布与运维/v1.1-沙盒验收清单.md)》§0.1。
- **2026-10-20（v2.0）**：全文重写为可以从头走到尾的完整指南。相对初版：
  - 新增 §1 时间表（两处等待决定顺序）、§8 退款通知（初版整节缺失）、
    §12 合规项、§13 核对清单
  - 修正 §7.4 的跨端表述 —— 初版暗示「挂齐商品就能跨端」，实际匿名 ID 平台绑定
  - 价格更新为 10-21 拍板的单一价 $6.99 / ¥28 / SGD 7.98（取消早鸟与原价两档）
  - Play 权限写成确切条目；沙盒必测由四条扩到六条（补退款撤销、跨端不误报）
- **2026-10-08（v1.0）**：初版，对应待办 A-3。
