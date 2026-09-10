# Glim Focus · Bug 修复后双端更新速查 v1

> **用途**：测试或上线后发现问题 → 修复 → **最快**推给测试者 / 用户。
> **原则**：不新建轨道、不重加名单、不重发邀请链接 —— 沿用现有通道，测试者/用户自动收到更新。
> 配套：《Google Play 发布操作手册 v1》（Android 全流程）、《iOS 首发提审操作手册》（Mac 侧）

---

## 〇、先判断你在哪个阶段（流程难度差一倍）

| 阶段 | Android | iOS |
| :--- | :--- | :--- |
| **测试中**（未上架） | Internal / Closed testing 更新：**免 Google 审核**，几分钟-数小时生效 | TestFlight **内部测试**：免 Beta Review，上传处理完即分发 |
| **已上架** | Production 新版本：**需审核**（数小时-1 天） | App Store 新版本：**需审核**（1-3 天） |

> 测试阶段是"改完就推"，正式版是"改完排队审"。所以**能早测就早测**。

---

## 一、Android 最快路径（3 步）

```bash
# ① 版本号 +1（androidApp/build.gradle.kts）
#    versionCode = 2      ← 必须比上次大（已上传过的 code 不能再用）
#    versionName = "1.0"  ← 用户可见；内部测试可不变，正式版建议 1.0.1
# ② 重建
gradlew.bat :androidApp:bundleRelease
# ③ 验证签名
jarsigner -verify androidApp/build/outputs/bundle/release/androidApp-release.aab
```

**上传（Play Console）**
1. `Test and release → Testing → Internal testing → Releases`（**沿用原轨道**）
2. **Create new release** → 上传新的 `.aab`
3. 确认 **"signed with the correct key"** + versionCode 是 2
4. 填 release notes（中/英）→ **Next → Save**
5. **Review release → Start rollout to Internal testing** ★

**测试者侧**：什么都不用做 —— 已 opt-in 的人打开 Play 商店 → 我的应用 → 更新（或自动更新）即可拿到新版本。
**不用重新加邮箱、不用重发 opt-in 链接。**

> 已上架后：同流程走 **Production** 轨道，但要过审核；可先 20% 分阶段放量。

---

## 二、iOS 最快路径（3 步）

**Xcode 侧**
1. 递增 **Build**（不是 Marketing version）：
   - Xcode → target → General → **Build** 从 `1` 改成 `2`
   - 或 `iosApp.xcodeproj/project.pbxproj` 的 `CURRENT_PROJECT_VERSION = 2`
   - `MARKETING_VERSION`（1.0.0）**可保持不变** —— 只有对外版本号变化时才改
2. **Product → Archive** → Distribute App → **App Store Connect** → Upload
3. 等待处理（几分钟-1 小时，App Store Connect → TestFlight 出现新 build）

**分发**
| 场景 | 动作 | 审核 |
| :--- | :--- | :--- |
| 内部测试员（Internal Testing，≤100 人） | 新 build 加到内部测试组 → **自动分发** | **免审** |
| 外部测试员（External Testing） | 提交 **Beta App Review** | 首个 build 必审；后续补充说明可加快 |
| App Store 正式版 | App Store 标签 → **Add for Review** → 提交 | 1-3 天 |

**测试者侧**：TestFlight app 里自动提示更新，点 Update 即可。

> ⚠️ 区分 Build 与 Marketing Version：Build（`CFBundleVersion`）必须**每次上传都递增**；
> Marketing（`CFBundleShortVersionString`）是商店显示的版本号，改它才会出现"新版本"。

---

## 三、双端"同日更新"协同

Android 审核快、iOS 慢，所以：

1. **iOS 先提**（打包上传 → 提交审核）
2. **Android 后提**，并打开 **Managed publishing**（Play Console → Publishing overview）
   —— 审核通过后**不由 Google 自动上线**，而是等你手动点 **Publish**
3. 等 iOS 过审 → 两端在同一时间点放行（iOS 点 Release / Android 点 Publish）

> 若可接受错峰（3-5 天），Android 可以先放，不必等。

---

## 四、每次 Bug 修复更新的检查清单

```
□ 1 只改必要代码（不顺手重构/不加新功能 —— 降低回归面）
□ 2 修复后本地冒烟：改动的路径 + 主链路（启动→专注→结算）
□ 3 递增版本号：Android versionCode / iOS Build
□ 4 更新 CHANGELOG.md
□ 5 若改动涉及「商店承诺 / 隐私 / 权限」→ 同步商店描述与数据安全表
     （例：新增联网行为必须更新 Data safety + 隐私政策，否则审核被拒）
□ 6 构建 + 验签
□ 7 上传到原轨道 → **rollout / 分发**（两端都别漏这一步）
□ 8 测试者确认收到新版本 → 复现原 bug 确认已修
□ 9 补记发版记录表
```

---

## 五、最容易踩的坑

| 坑 | 后果 | 避免 |
| :--- | :--- | :--- |
| versionCode / Build 没递增 | 上传被直接拒绝 | 构建前先改版本号 |
| Android 只上传没 **Start rollout** | 测试者永远收不到 | 状态必须是 Available |
| iOS 改了 Marketing version 而非 Build | 上传报"重复 build" | Build 每次 +1 |
| 把修复发到 Production 却想只给测试者 | 全量用户收到未验证版本 | 测试阶段先走 Internal/TestFlight |
| 热修里夹带新功能 | 引入新回归、审核风险 | 热修只修 bug |
| 改动隐私相关却不更新数据安全表 | 审核被拒 / 合规问题 | 走检查清单第 5 条 |
| 忘记测试者名单需要"重新 opt-in" | —— | 其实**不需要**，同一轨道同一名单长期有效 |

---

## 六、命令与路径速查

```bash
# ---------- Android ----------
# 改版本号：androidApp/build.gradle.kts  (versionCode / versionName)
gradlew.bat :androidApp:bundleRelease
jarsigner -verify androidApp/build/outputs/bundle/release/androidApp-release.aab
# 产物: androidApp/build/outputs/bundle/release/androidApp-release.aab
# 上传: Play Console → Test and release → [Internal testing | Production] → Create new release
#       → 上传 → notes → Save → Review → **Start rollout**

# ---------- iOS（Mac）----------
# 改 Build: iosApp/iosApp.xcodeproj/project.pbxproj → CURRENT_PROJECT_VERSION = 2
# 或 Xcode → target → General → Build
# 然后: Product → Archive → Distribute App → App Store Connect → Upload
# 分发: App Store Connect → TestFlight（内部免审）或 App Store（需审核）
```

**版本号对照（当前基线）**
| 平台 | 字段 | 当前值 | 下次 |
| :--- | :--- | :--- | :--- |
| Android | versionCode / versionName | 1 / "1.0" | 2 / "1.0"（或 1.0.1） |
| iOS | CURRENT_PROJECT_VERSION / MARKETING_VERSION | 1 / 1.0.0 | 2 / 1.0.0（或 1.0.1） |

---

## 七、一句话总结

**测试阶段**：改代码 → 版本号 +1 → 构建 → 传回原轨道 → rollout → 测试者自动收到（Android 免审 / iOS 内部免审）。
**正式版**：同样流程，但走 Production 轨道并等审核；iOS 先提、Android 用 Managed publishing 配合同日放行。
