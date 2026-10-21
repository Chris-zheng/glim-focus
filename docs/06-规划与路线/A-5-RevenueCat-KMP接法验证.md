# A-5 · RevenueCat × KMP 接法技术验证

> **日期**：2026-10-05 ｜ **结论**：**RevenueCat 有官方 KMP SDK，接法成立，不需要手写 expect/actual 包层。**
> 原假设「无官方 KMP SDK，需 expect/actual 包一层」**不成立** → **T2 由 3–4 天下调为 2–3 天**，v1.1 合计 **16–20 → 15–19 天**。
>
> **性质**：技术尖峰（1 天）。验证用的改动留在分支 **`spike/a5-purchases-kmp`**（commit `6b440ec`，3 files / +35），**未合并 main**；真正的接入在 T2 做。
> **权威范围**：本文只负责「怎么接、代价多大」。任务顺序与 DoD 见 [v1.1 开发计划](v1.1开发计划.md)。

---

## 一、结论与依据

| # | 结论 | 依据 |
| :-- | :--- | :--- |
| 1 | 用 **官方 `purchases-kmp` 3.11.0**，纯 Gradle 依赖，一行 `implementation` | Maven Central 有 `purchases-kmp-core`（含 `iosarm64` klib）、GitHub 3.11.0 于 2026-10-01 发布 |
| 2 | **iOS 不需要 CocoaPods / Podfile / SPM**，原生 SDK 随 shared 的 framework 一起产出 | 官方 codelab：3.0.0 起移除 `PurchasesHybridCommon` 与 `kotlin-cocoapods`；本项目本来就无 Podfile，且已是 `isStatic = true` |
| 3 | **Android 侧已实测编译通过**（含在 commonMain 引用 SDK 类型） | 本机 `.\gradlew.bat :androidApp:assembleDebug` → `BUILD SUCCESSFUL in 1m 50s`（61 tasks） |
| 4 | iOS 侧**只差一次链接验证**（本机是 Windows，无 Apple 工具链） | 见 §五；CI 的 `ios-build` 只跑 `:shared:compileKotlinIosSimulatorArm64`，**不链接** |

**一句话**：接法从「自己包一层原生 SDK」变成「加一个依赖 + 配置一次」，T2 少掉的是那层包壳工作量，剩下的仍是权益接线与双端沙盒验证。

---

## 二、SDK 事实（2026-10-05 核实）

| 项 | 值 |
| :--- | :--- |
| 必需依赖 | `com.revenuecat.purchases:purchases-kmp-core` |
| 可选依赖 | `purchases-kmp-either`（Arrow `Either`）/ `purchases-kmp-result`（`kotlin.Result`）——都只是 suspend 变体的返回风格 |
| Paywall UI | `purchases-kmp-ui`（服务端驱动 Paywall；README 注明 Paywalls 与 Customer Center **iOS only**）→ **v1.1 的 Paywall 仍自绘（T3）**，与本项目设计/文案一致 |
| 选定版本 | **3.11.0**（Maven `<latest>`，2026-10-01；`lastUpdated 20261001084632`） |
| 要求 | Kotlin **2.3.20+**、Android **6.0+ / API 23**（官方文档页另一处写 API 21+，口径不一致，取严）、iOS **13.0+**、Java 8+ |
| 版本禁忌 | **必须 ≥3.10.0** —— 3.8.0 / 3.9.0 的 release note 明确警告：从 <3.0.0 升级的用户可能被登出、需手动恢复购买，3.10.0+ 才自动修复 |
| 底层 | Android = Google Play Billing（`purchases-android` 10.24.0）+ AndroidX App Startup；iOS = StoreKit（`purchases-ios` 5.92.0）；服务端校验与跨端状态由 RevenueCat 负责 |

---

## 三、逐条对照本项目

| SDK 要求 | 本项目现状 | 判定 |
| :--- | :--- | :--- |
| Kotlin ≥ 2.3.20 | **2.4.10**（`gradle/libs.versions.toml:15`） | ✅ |
| Android minSdk ≥ 23 | **24**（`gradle/libs.versions.toml:5`） | ✅ |
| iOS 部署目标 ≥ 13.0 | **15.3**（`iosApp/iosApp.xcodeproj/project.pbxproj:253`、`:310`、`:336`、`:366`） | ✅ |
| iOS framework 需静态 | `isStatic = true`（`shared/build.gradle.kts:19`） | ✅ 已满足 |
| iOS 不再需要 CocoaPods | 本仓库**没有 Podfile** | ✅ 零改动 |
| Android `launchMode` = `standard`/`singleTop` | `androidApp/src/main/AndroidManifest.xml:27` 的 `.MainActivity` **未设 launchMode** → 默认 `standard` | ✅ 零改动（**不要**为了别的目的改成 `singleInstance`） |
| 不得整体删除 `androidx.startup.InitializationProvider` | 清单里只声明了 `FileProvider` 与 `CompanionReminderReceiver`，未动 App Startup | ✅ |
| iOS source set 需 opt-in `ExperimentalForeignApi` | 目前没有该 opt-in | ⚠️ T2 加（尖峰已验证加进去后 Android 侧照常编译） |

---

## 四、实测：Android 侧编译通过

尖峰改动（3 个文件，`spike/a5-purchases-kmp` 的 `6b440ec`）：

1. `gradle/libs.versions.toml`：`purchases-kmp = "3.11.0"` + `purchases-kmp-core = { module = "com.revenuecat.purchases:purchases-kmp-core", version.ref = "purchases-kmp" }`
2. `shared/build.gradle.kts`：commonMain 加 `implementation(libs.purchases.kmp.core)`；`sourceSets` 内加
   ```kotlin
   named { it.lowercase().startsWith("ios") }.configureEach {
       languageSettings { optIn("kotlinx.cinterop.ExperimentalForeignApi") }
   }
   ```
3. `shared/src/commonMain/kotlin/com/chaozheng/glim/spike/A5Probe.kt`：只把 `Purchases` 与 `models` 的 5 个类型写进签名，做**编译期**存在性验证（验证后已删）。

命令与结果：

```text
.\gradlew.bat :androidApp:assembleDebug --console=plain
→ :shared:compileAndroidMain / :androidApp:packageDebug …
→ BUILD SUCCESSFUL in 1m 50s（61 actionable tasks）
```

唯一相关警告是尖峰探针自身的 `A5Probe.kt:21:5 Expression is unused` —— 说明类型**解析成功**、依赖真的在编译类路径上。**结论：AGP 9.3.2 + Kotlin 2.4.10 消费 3.11.0 的 Android 变体没问题。**

---

## 五、尚未验证的部分（T2 第一天就做）

**① iOS 侧 klib 编译 + framework 链接** —— ✅ **2026-10-21 在 Mac 上验证通过（T2 落地时）**

| 命令 | 结果 |
| :--- | :--- |
| `./gradlew :shared:compileKotlinIosSimulatorArm64` | 通过（只有既有的 deprecation 警告） |
| `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64` | `BUILD SUCCESSFUL`；产出的 `Shared.framework` 里 `nm -gU` 能数到 **57,940 个 RevenueCat 符号** —— 原生 SDK 确实被静态链接进去了 |
| `xcodebuild -scheme iosApp -sdk iphonesimulator CODE_SIGNING_ALLOWED=NO build` | `** BUILD SUCCEEDED **` |

实际用的版本是 **3.14.0**（2026-10-15），不是尖峰时的 3.11.0。

> 一并发现：A-5 原来写「`ProService` 用 Flow 订阅 `customerInfo` 变化（SDK 原生暴露 Flow）」——
> **这句是错的**。`purchases-kmp-core` 3.14.0 里没有任何 Flow，customerInfo 的推送走
> `PurchasesDelegate.onCustomerInfoUpdated`。T2 因此自己持有 `MutableStateFlow`，
> 由 delegate 写入（见 `ProService.EntitlementDelegate`）。

以下是当时留的待办命令，保留以备回归时重跑：

```bash
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp \
  -configuration Debug -sdk iphonesimulator -arch arm64 CODE_SIGNING_ALLOWED=NO build
```

⚠️ **CI 不能替代这一步**：`.github/workflows/ci.yml:262` 只跑 `:shared:compileKotlinIosSimulatorArm64`（编译，不链接），而完整 `xcodebuild`（`:283-291`）只在 push 到 main 时执行。也就是说「链接期才发现的问题」在 PR 阶段不会被拦下，必须手动在 Mac 上验证一次。

**② 真机沙盒购买 / 恢复购买**：需要 A-3 的 RevenueCat key 与双端商品（外部等待，非技术未知）。

---

## 六、T2 的接法（按此执行）

1. **依赖**：`gradle/libs.versions.toml` 加 `purchases-kmp = "3.11.0"` 与 `purchases-kmp-core`（若想要 `kotlin.Result` 风格再加 `purchases-kmp-result`）；`shared/build.gradle.kts` 的 commonMain 加 `implementation`，并补 `ExperimentalForeignApi` opt-in（照抄 §四）。
2. **初始化**：`Purchases.configure(apiKey = <平台 public key>)`，key 走 expect/actual 或 `Info.plist`/`BuildConfig`；**只放 public SDK key**（secret key 绝不进客户端）。`appUserId` 暂不传 → 用 RevenueCat 匿名 ID；将来接账号再 `Purchases.sharedInstance.logIn(...)`（与 v1.2 同步一起做）。
3. **权益**：`Purchases.sharedInstance.awaitCustomerInfo()` → `customerInfo.entitlements[BillingIds.ENTITLEMENT]?.isActive == true`。
   ⚠️ **SDK 没有 Flow**（3.14.0 实测，此处原文有误）：customerInfo 的推送走
   `PurchasesDelegate.onCustomerInfoUpdated`，所以 `ProService` 自己持有 `MutableStateFlow`、由 delegate 写入。
   权益一律写回 T1 的 `Entitlements` —— **不要再引入第二套状态**。
4. **购买与恢复**：`awaitGetProducts(listOf(<商品 id>))` / `awaitOfferings()` / `awaitPurchase(storeProduct)` / `Purchases.sharedInstance.restorePurchases()`；异常统一映射成 `PurchaseResult`（用户取消 ≠ 失败）。
5. **开关**：完成并沙盒验证后，`shared/src/commonMain/kotlin/com/chaozheng/glim/domain/FeatureFlags.kt:17-19` 的 `PRO_ENABLED` 才置 true（注释里写的开启条件正是这一项）。
6. **合规**：`iosApp/iosApp/PrivacyInfo.xcprivacy` 加 RevenueCat 的数据类型声明（`originalconcepts/PRE-EXECUTION-CHECKLIST.md:183`）；Play 数据安全表同步；商店描述里「v1.0 没有任何内购」那半句随版本改（`docs/04-发布与运维/提审文案.md:142` 的「含内购：否」也要改）。
7. **红线**：不删 `androidx.startup.InitializationProvider`；不给 `MainActivity` 设 `launchMode`（默认 standard 就是对的）；不用 `purchases-kmp-ui` 的托管 Paywall（文案与设计必须与 Glim 一致）。

---

## 七、代价与影响

| 项 | 原假设 | 实测后 |
| :--- | :--- | :--- |
| T2 工期 | 3–4 天（含自写 expect/actual 包层） | **2–3 天**（包层消失；剩下权益接线 + 沙盒验证） |
| v1.1 合计 | 16–20 天 | **15–19 天** |
| 新增第三方 | — | 1 个（RevenueCat KMP core；Android 侧会带入 Play Billing 与 App Startup） |
| 遗留风险 | 「工时不可估」 | 「iOS 链接未经 Mac 验证」——范围更小、且 T2 第一天就能证伪 |

---

## 八、修订记录

- **2026-10-05**：新建。结论「有官方 KMP SDK」；T2 3–4 → **2–3 天**；合计 16–20 → **15–19 天**；[v1.1 开发计划](v1.1开发计划.md) 的 T2 行、§三 A-5 段、§四 前置 4、§六 R-1 同步改写。
