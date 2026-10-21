# A-3 · RevenueCat 配置操作指引（后台侧）

> **日期**：2026-10-08 ｜ **性质**：操作手册，**本人在三个后台里点**，不是写代码。
> **权威范围**：本文只负责「两端商店与 RevenueCat 后台怎么配」。
> **代码怎么接**见《[A-5 接法验证](A-5-RevenueCat-KMP接法验证.md)》§六，**任务顺序与 DoD** 见《[v1.1 开发计划](v1.1开发计划.md)》。
> 文中的后台菜单名以 2026-10-08 核实的官方文档为准；Apple / Google 改版频繁，**找不到就按文末「来源」里的文档重新定位**，不要凭记忆点。

---

## 零、开工条件

| 条件 | 状态 |
| :--- | :--- |
| ASC 付费应用协议（Paid Apps Agreement）、税务与银行信息 | ✅ 已闭环（A-2，2026-10-05）—— **这是总闸，没过的话商品建了也查不到** |
| Play 商户账号已绑定 | ✅ 1.0 已正式上架，Production 已 Published |
| 代码侧权益层 | ✅ T1 已完成（`domain/pro/Entitlements.kt`，PR #67）。RevenueCat 接进来**只替换这一层的 store 实现**，不引入第二套状态 |

---

## 一、先把名字定死（之后代码里出现的就是这几个字符串）

这一步看着琐碎，但改名意味着两端商店重新建商品、重新过审，所以**现在定、以后不动**。

| 项 | 值 | 说明 |
| :--- | :--- | :--- |
| RevenueCat Entitlement ID | `glim_plus` | 代码里只认这一个。与 A-5 §六.3 一致 |
| 商品 ID（**两端同名**） | `glim_plus_lifetime` | iOS 非消耗型 / Android 一次性商品。同名能省掉一张映射表 |
| Offering ID | `default` | RevenueCat 默认展示的那一组 |
| Package | `$rc_lifetime` | RevenueCat 预置的 Lifetime 包类型 |
| 对外展示名 | Glim+ | 中文文案不叫「专业版」「会员」——它不是会员制 |

**商品只有一个**（2026-10-05 拍板）：一次买断全部、含后续追加，不做任何单项商品。
价格（2026-10-21 定）：**单一价 $6.99 / ¥28 / SGD 7.98**，**不设早鸟与原价两档**。**Apple 与 Google 都只能选固定价位点**，按最接近的选，选完把实际值回填到《最终宣发文案》。

---

## 二、App Store Connect：建商品

1. ASC → 你的 App → **Monetization → In-App Purchases** → 「+」
2. 类型选 **Non-Consumable（非消耗型）**。
   ⚠️ 不是「Auto-Renewable Subscription」—— 订阅整块推到 v1.2，现在选错类型以后无法改。
3. **Product ID** 填 `glim_plus_lifetime`；Reference Name 随意（仅后台可见）。
4. 价格：选 $6.99 对应的价位点（中国区 ¥28、新加坡 SGD 7.98）。
5. **本地化至少两条**：简体中文 + 英文（显示名与描述）。**文案已定稿，直接抄**：《[Glim+ 商店与付费墙文案](../04-发布与运维/Glim+商店与付费墙文案.md)》§二。显示名与描述**不得相同**（Apple 2.3.2 会打回）。
6. **审核信息**：截图（Paywall 那一屏）+ 审核备注。
   ⚠️ 没有截图就提交不了审核，这是最常见的卡点。
7. 状态推进到 **Ready to Submit**。
   内购可以随新版本一起提交，也可以单独提交审核；**无论哪种，审核通过前 SDK 查不到这个商品**。

---

## 三、App Store Connect：给 RevenueCat 的凭据

RevenueCat 用 StoreKit 2，**不配这把钥匙交易就记不上账**。

1. ASC → **Users and Access → Integrations → In-App Purchase** → **Generate In-App Purchase Key**
2. 下载 `.p8`。**只能下载一次**，丢了只能作废重建；按密码对待，不进仓库、不进聊天工具。
3. 同一页顶部记下 **Issuer ID**。
   看不到 Issuer ID 的话，在同一区域随便建一把 App Store Connect API Key，Issuer ID 就会显示出来（两种 key 共用同一个 Issuer ID）。
4. RevenueCat → 项目 → **Apps & providers** → 你的 iOS app → **In-app purchase key configuration** → 上传 `.p8`，填 Issuer ID。
5. 确认该区域显示为 valid。报错一般是 `.p8`、Key ID、Issuer ID 三者对不上。

> App Store Connect API Key 与 In-App Purchase Key 是**两把不同的钥匙**，别混用。

---

## 四、Play Console：建商品

1. Play Console → 你的应用 → **Monetize with Play → Products → One-time products**
2. 新建，Product ID 填 **同样的** `glim_plus_lifetime`，设定价格与名称/描述（文案见《[Glim+ 商店与付费墙文案](../04-发布与运维/Glim+商店与付费墙文案.md)》§二；中文描述要压在 66 字内，Play 的 200 字符是**单字节**口径）。
3. **激活（Active）**。未激活的商品 RevenueCat 导不进来。

---

## 五、Google Cloud：服务账号（Play 侧凭据）

RevenueCat 官方文档提供两条路，**优先用自动脚本**（手动步骤多、容易漏权限）：

- **自动**：按官方文档在 Google Cloud Shell 里跑它给的脚本，产出 `revenuecat-key.json`。
- **手动**：建服务账号 → 启用 **Google Play Android Developer API**（实时通知还需 **Cloud Pub/Sub API**）→ 下载 JSON 密钥。

然后：

1. Play Console → **Users and permissions** → 邀请服务账号邮箱，按官方文档给权限（财务数据查看 / 订单管理一类）。**权限项以官方文档当前版本为准**。
2. RevenueCat → Project Settings → Google Play app → **Service account credentials** → 上传 `revenuecat-key.json`。
3. ⏳ **最多 36 小时生效**。期间会报 `Invalid Play Store credentials`（503 / 521），**这是正常的，不要反复重配**。
   这一条决定了排期：Play 侧凭据要**提前一天半**配好，别卡在 T2 当天。

---

## 六、RevenueCat：项目结构

1. 建 Project（一个 Glim 项目，底下挂两个 app）。
2. 加 **App Store app**（bundle id `com.chaozheng.glim`）与 **Play app**（同包名）。
3. **Products**：把两端的 `glim_plus_lifetime` 导入 / 录入。
4. **Entitlements**：建 `glim_plus`，把上面两个商品都挂上去。
   ⚠️ 商品挂漏一个，就会出现「安卓买了、换 iOS 不认」。
5. **Offerings**：建 `default`，加一个 `$rc_lifetime` 包，指向商品。
6. **API Keys**：记下两个 **public SDK key**（`appl_…` / `goog_…`）。
   ⚠️ **secret key 永远不进客户端**。public key 进仓库是允许的，但按本项目惯例统一放一处配置对象（参照 `analytics/AnalyticsConfig`），别散落在两端。

---

## 七、配置完成后，交回给开发的四样东西

T2 开工只需要这四个值，其余都在后台里：

1. iOS public SDK key（`appl_…`）
2. Android public SDK key（`goog_…`）
3. 确认 Entitlement ID = `glim_plus`
4. 确认商品 ID = `glim_plus_lifetime`（两端一致）

---

## 八、沙盒验证（T2 的 DoD 一部分）

| 端 | 怎么测 |
| :--- | :--- |
| iOS | ASC → Users and Access → **Sandbox** 建测试账号；真机设置里登录沙盒账号后购买。**模拟器不验证真实交易** |
| Android | Play Console → **License testing** 加测试账号；应用需走**内部测试轨道**安装（直接 sideload 的包查不到商品） |

必测四条（缺一条都可能被拒或被差评）：

1. 购买成功 → `glim_plus` 立刻生效，杀进程重开仍然生效
2. **恢复购买**（换机 / 重装）→ 必须有可见入口，这是 Apple Guideline 3.1.1 的硬要求
3. **用户取消购买 ≠ 失败**：不弹错误提示
4. 未购买时专注主流程**完全不受影响**（氛围包落回「跟随昼夜」，拍立得基础版式仍免费）

---

## 九、容易踩的坑

| 坑 | 说明 |
| :--- | :--- |
| 商品过审前 SDK 查不到 | Offering 为空不是代码 bug，先看商店后台状态 |
| Play 凭据 36 小时 | 见 §五，提前配 |
| 税务/银行未结清 | 商品永远 "Waiting for Upload"/查不到（A-2 已闭环） |
| 商品类型选成订阅 | 不可改，只能重建新 ID |
| 两端 ID 不一致 | 能跑，但要写映射表，没必要 |
| `PRO_ENABLED` 提前打开 | 购买通道没通就露出入口 = 推不开的门，Guideline 2.1。**沙盒验证全过之后才置 true** |
| 合规文件忘了改 | `PrivacyInfo.xcprivacy`、Play 数据安全表、《提审文案》里「含内购：否」都要随 v1.1 改 |

---

## 十、来源（2026-10-08 核实）

- [In-App Purchase Key Configuration — RevenueCat](https://www.revenuecat.com/docs/service-credentials/itunesconnect-app-specific-shared-secret/in-app-purchase-key-configuration)
- [Google Play Store 服务凭据 — RevenueCat](https://www.revenuecat.com/docs/service-credentials/creating-play-service-credentials)
- [Android 订阅教程（含 Play Console 商品位置）— RevenueCat Blog](https://www.revenuecat.com/blog/engineering/android-in-app-subscriptions-tutorial)

## 十一、修订记录

- **2026-10-08**：新建。对应待办 A-3；代码侧接法仍以 A-5 为准。
