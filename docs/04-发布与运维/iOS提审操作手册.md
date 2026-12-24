# Glim Focus · iOS 首发提审操作手册 v1

> 2026-09-09 · 适用于 **1.0 首次上架**，不适用于后续更新
> 手册里的配置值都是从仓库里核出来的，不是模板值。
> 商店后台的界面和尺寸要求会变，**以你操作当天的后台为准**；
> 本手册负责的是「我们这边要准备什么、哪里容易翻车」。

---

## 〇、现在能做 vs 必须等公司账号

分界线很清楚：**一切与证书相关的事都要等 Apple Developer 公司账号。**

| 现在就能做 | 等账号 |
| :--- | :--- |
| 素材、文案、隐私合规（都已完成） | 证书与 Provisioning Profile |
| 本地 Release 构建验证 | 归档上传 |
| ~~网站部署~~ ✅ `/support` `/privacy` 均已上线（2026-09-09 实测 200） | App Store Connect 建 App 记录 |
| ICP 备案（若上大陆区） | TestFlight |

---

## 一、关键配置

来源：`iosApp/Configuration/Config.xcconfig`、`iosApp/iosApp/Info.plist`、
`iosApp/iosApp.xcodeproj`。

| 项 | 当前值 | 说明 |
| :--- | :--- | :--- |
| Bundle ID | `com.chaozheng.glim` | 双端一致；App Store Connect 建 App 时必须逐字符相同 |
| App 名称 | `Glim Focus` | |
| **Team ID** | **`7APT78R6A9`** | ✅ 公司账号迁移已完成（2026-09-13），**Team ID 不变**，无需改 |
| 版本号 | `1.0`（`CFBundleShortVersionString` ← `MARKETING_VERSION`） | |
| 构建号 | `5`（`CFBundleVersion` ← `CURRENT_PROJECT_VERSION`） | 每次上传必须递增；分配记录见 §四 |
| 部署目标 | iOS **15.3** | |
| 设备族 | `1,2` = iPhone + iPad | 决定了 iPad 截图是必交项 |
| 出口合规 | `ITSAppUsesNonExemptEncryption = false` | 已写入，免去每次上传手答 |
| 隐私清单 | `iosApp/iosApp/PrivacyInfo.xcprivacy` | 已验证会打进 `.app` bundle |
| 脚本沙箱 | `ENABLE_USER_SCRIPT_SANDBOXING = NO` | KMP 构建脚本需要，**不要改成 YES** |

### 公司账号到位后要改的两处 —— ✅ 已完成（2026-09-13）

1. ~~`iosApp/Configuration/Config.xcconfig` → `TEAM_ID=<公司 Team ID>`~~ —— 个人转公司，**Team ID 不变**，无需改
2. ~~Xcode → Signing & Capabilities → Team 选公司实体~~ —— **不要在这里切 Team**：
   工程里 `DEVELOPMENT_TEAM` 必须保持 `"${TEAM_ID}"`。在界面上改过会被 Xcode 写成空字符串、覆盖 xcconfig，
   归档时报「Signing for "iosApp" requires a development team」（2026-09-13 新 Mac 上实际踩过）

新 Mac 上初始没有任何签名证书：先在 Xcode → Settings → Accounts 登录能管理该团队的 Apple ID，
真机跑一次确认自动签名能出证书，再谈归档。

---

## 二、提审前的本地验证

> 逐条打勾的版本在《正式发布检查清单》§三·B（B-01~B-26），
> 那里是操作当天照着划的清单；本节讲的是为什么要这么做。

CI **不覆盖发布路径** —— 它只构建 Debug 模拟器版，从不归档、从不为设备构建。
所以下面几步是首次执行，别指望 CI 已经帮你验过。

```bash
# 1. 共享层双端编译 + 单元测试
./gradlew :shared:compileKotlinIosSimulatorArm64 :shared:compileAndroidMain :shared:iosSimulatorArm64Test

# 2. Release 模式的设备端 framework（这一步 CI 从没跑过）
./gradlew :shared:linkReleaseFrameworkIosArm64
```

第 2 步 2026-09-09 已验证通过，耗时约 3 分半，产物 148MB
（未裁剪，含调试符号；打包时会瘦身）。

---

## 三、证书与 App 记录

1. **Apple Developer 公司账号**（需 D-U-N-S 编号，申请本身约 1–2 周）
2. Xcode → Settings → Accounts 登录公司账号
3. 保持 **Automatic signing**。KMP 工程的签名由
   `embedAndSignAppleFrameworkForXcode` 参与，手动配置 profile 容易和它打架
4. App Store Connect → 我的 App → 新建
   - 平台 iOS，名称 `Glim Focus`，主要语言**简体中文**
   - Bundle ID 选 `com.chaozheng.glim`
   - SKU 自定（如 `glim-focus-ios`），仅内部可见

---

## 四、归档与上传

```
Xcode → 目标设备选 "Any iOS Device (arm64)" → Product → Archive
```

⚠️ 选模拟器是归档不了的，这是最常见的第一次卡点。

归档成功后 Organizer → Distribute App → App Store Connect → Upload。

**构建号规则**：`CFBundleVersion` 每次上传必须比上一次大。
被拒后重传也算一次 —— 改 `iosApp/iosApp.xcodeproj/project.pbxproj` 里的
`CURRENT_PROJECT_VERSION`（**Debug 与 Release 两处一起改**）。

**版本号（`MARKETING_VERSION`）规则**：一个版本号就是一条「预发布线」（pre-release train）。
**该版本一旦过审，这条线就关闭** —— 再传同号的包，无论是提审包还是 TestFlight 内测包，
ASC 都会以 `Invalid Pre-Release Train. The train version 'x.y' is closed for new build submissions`
退回（2026-12-24 在 1.1 上实际撞到）。那时必须升版本号，而不是只升 build 号。

> `Info.plist` 已改为引用 `$(CURRENT_PROJECT_VERSION)` / `$(MARKETING_VERSION)`（见《上架前最终审查》§六-3），
> **不要再直接改 `Info.plist`** —— 那样会重新写死，pbxproj 里的改动又变成无效。

### 构建号分配表

> 改构建号的**唯一**依据是这张表：改之前先在这里占号，上传后立刻补「状态」。
> 表与 App Store Connect 对不上，就会撞上 "The bundle version must be higher than the previously uploaded version"。
> 同 Android《Google Play 发布操作手册》§二 的 versionCode 分配表是同一套纪律，两端号码**不要求一致**。

| Build | 版本 | 日期 | 状态 | 内容 |
| :-- | :-- | :-- | :-- | :-- |
| 1 | 1.0 | 2026-09-09 | 未上传 | Info.plist 写死版本号时期的本地构建 |
| 2 | 1.0 | 2026-09-12 | 未上传 | Info.plist 改为引用构建设置后的本地验证构建（截至 2026-09-12 iOS 从未上传过） |
| 3–4 | — | — | **未使用**（2026-09-13 确认） | iOS 从未用过，直接跳到 5。注意：Play 上用掉的 versionCode 3、4 是 Android 的号，与这里无关 |
| **5** | 1.0 | 2026-09-14 | **待归档上传** | 熄屏不算离开（#21）+ 倒计时到点结算（#23）+ D1–D7 每日节拍 D2 / D5 / D7 与引导预告第一封信（#27 / #28）+ 节拍修复。⚠️ **须在节拍修复合并后归档**：#21 之后、节拍修复之前任一提交归档的包都带已知问题（倒计时到点不结算 / 第七天说有信而日记为空 / D2 回声与预填错误） |
| **6** | 1.0 | 2026-09-18 | **审核中**（重新提交） | 实际提交审核的构建。2026-09-18 审核设备 iPhone 17 Pro Max / iPad Air 11-inch (M3)，**因 Guideline 2.3.6 被拒 —— 纯元数据问题**：年龄分级问卷勾了 In-App Controls（Parental Controls），而 app 并无家长控制或年龄验证。**代码未改**，在 App Store Connect 把该项改为 None 后用同一构建重新提交，现审核中 |
| **7** | 1.1 | 2026-10-21 | **本地归档通过** | **v1.1 第一个构建**：手账风 UI 改造（D0–D5）+ 邂逅 + 桌面小组件 + 无障碍退让。⚠️ 归档前两件前置：① App ID 要启用 **App Groups**（`group.com.chaozheng.glim`）并重新生成描述文件，否则带 Widget 的归档必然签名失败（CI 用 `CODE_SIGNING_ALLOWED=NO`，查不出这个）；② 内购上线前 `PRO_ENABLED` 需为 true。**2026-10-21 本地 `xcodebuild archive` 已通过**，签出的 `GlimWidget.appex` 里带着 `group.com.chaozheng.glim` —— 说明开发描述文件已支持 App Groups（分发描述文件仍待首次正式归档确认） |
| **8** | 1.1 | 2026-10-22 | **已归档，待上传 TestFlight** | **沙盒验收用的包**：凭据四项已全部 valid，付费墙可购买。本地 `xcodebuild archive` 通过，app 与 GlimWidget 均 1.1 (8)。build 7 已上传过，故从 8 起。⚠️ 这不是提审包 —— `STORE_DIAGNOSIS_ROW` 还是 true |
| **9** | 1.1 | 2026-11-01 | **占号，未归档** | **沙盒验收真正要用的包**：激活漏斗 + 日记成册（**DB v8 → v9**）+ 分享模板 + UI v3（PR #95）＋**品牌改版（改名 + 新图标）**。build 8 的内容已经作废（#95 改了 4497 行），故递增到 9。 好消息（**2026-11-10 限定**）：#95 没动工程文件，但桌面名改名动了 —— `project.yml` 与 entitlements **仍然一行没动**，pbxproj 只多了一个 `InfoPlist.strings` 的 `PBXVariantGroup`（en + zh-Hans）并挂进 Resources 阶段，Info.plist 只多了一个 `CFBundleDisplayName` 键。**签名相关设置一行未改**，所以签名与描述文件和 build 8 那次成功归档仍然一致，build 7/8 踩过的两个签名坑（GlimWidget 缺 `baseConfigurationReference`、App Groups 未注册）这轮不会重演。⚠️ **品牌资产换完才归档** —— 装上去应当看到：中文设备 `微光猫`、英文设备 `Glim Focus`；仍不是提审包，`STORE_DIAGNOSIS_ROW` 还是 true |
| **10** | 1.1 | 2026-11-11 | **未归档，号已作废** | ⚠️ **补登（2026-12-21）**：这一行此前**根本没写进表**，而 `project.yml` 与 pbxproj 早在 11-11 就改成了 10 —— 正是本表开头那条「改构建号的唯一依据是这张表，改之前先占号」被跳过的一次。内容本应是：#103–#107 新图标 / 桌面名按语言分 / 时长档位 + `CFBundleLocalizations`。**从未归档**，#115 之后内容也已作废，直接跳到 11 |
| **11** | 1.1 | 2026-12-21 | **占号，待归档** | **内测与沙盒验收真正要用的包**：build 10 的全部 ＋ **#115 Phase 2A/2B**（6 层水彩房间引擎 + 6 套房间（4 套 Glim+）+ 皮肤 14→20 + 形态 4 + 纪念日领结 + 前台声景）。⚠️ 声景是本版第一次引入音频：iOS 侧只用 `AVAudioSessionCategoryAmbient`、**没有也不要加 `UIBackgroundModes: audio`**（加了就要向审核解释后台音频用途）。`project.yml` / entitlements / 签名设置本轮一行未动，归档风险与 build 8 那次一致。仍不是提审包，`STORE_DIAGNOSIS_ROW` 还是 true |
| **12** | 1.1 | 2026-12-22 | **号已作废** | **build 11 作废，改用这一号。** 11 虽已在 2026-12-21 归档导出签名 IPA（63,275,583 字节），但**从未上传**，而其后合入了四个用户能直接看见的修复：**#121** 付费墙漏列房间与声景、**#123** 专注页十款整版画带白点毛边（`SELF_CONTAINED_PLATE`，顺带删掉 10 张抠坏的 PNG，−1.22 MB）、**#124** 结算页画成闭眼小猫（外观三值改由 `FocusResult` 带出）、**#125** 小组件猫被卡边切掉 + 英文日记截半句（改读 `layer_*.png` + 等比装下）。`project.yml` / entitlements / 签名设置本轮仍一行未动（只改了两处 `CURRENT_PROJECT_VERSION`），归档风险与 build 8 那次一致。仍不是提审包，`STORE_DIAGNOSIS_ROW` 还是 true | ⛔ **2026-12-23 作废**：12 这一号**从未归档上传**，期间 main 又合入七个 PR，按本表纪律递进到 13。（12 曾在 12-23 本地归档并导出过 App Store IPA 做「能否上传」的验证，产物已删，未上传。）
| **13** | ~~1.1~~ | 2026-12-23 | ⛔ **上传被退回（train 关闭）** —— 改用 1.2 (13) 重传，内容同下 | **内测与沙盒验收真正要用的包。** build 12 的全部，外加：猫耳朵不再被裁（#130）、解锁揭晓分七拍、皮肤独立成换装页且入口不新增控件（#132）、五款意图皮肤补进度条（#133）、iPad 首页底部居中（#134）、换装页宽屏六列（#135）、ASC 内购审核截图重拍（#129）。商店截图已按此构建重拍：首页与换装页各 4 张，连同既有 7 屏共 56 张成品。 |
| **13**（1.2） | **1.2** | 2026-12-24 | **待归档上传** | **与上一行同一份代码**，只把 `MARKETING_VERSION` 由 `1.1` 升到 `1.2`（`project.yml` 两个 target 各一处，`xcodegen generate` 重新生成），外加 `STORE_DIAGNOSIS_ROW` 置回 `false`（#137）。**build 号不重置**：`CFBundleVersion` 只在同一 train 内要求唯一，而 1.1 (13) 那个包被 ASC 在校验阶段就退了、从未被受理。**TestFlight 不需要先建版本记录** —— 预发布线是**上传本身**按包里的 `CFBundleShortVersionString` 创建的，传上去 TestFlight 里就会出现 1.2 这一组。ASC 里的 **1.2 版本记录**是**提审**才需要的（「What's New」挂在它上面），内测阶段可以不建。 |

> **build 5 的最终状态请按实际补登**（上表仍记为「待归档上传」，而实际提交审核的是 build 6）。
>
> **2.3.6 被拒复盘（2026-09-18）**：代码里的 `adult` 指的是**猫咪成年**
> （`SkinCatalog.canUnlockSkins()`，累计专注分钟到阈值后解锁皮肤），与年龄验证无关 ——
> 所以不能回复「功能存在、只是没找到」，唯一正确的处理是改问卷。
> 教训：**年龄分级问卷的每一项都要按 app 实际功能逐项确认**，不要凭印象勾选。

上传后等 10–30 分钟处理完毕，构建才会出现在版本页的「构建」栏里。

### Xcode Cloud 为什么一直失败（2026-10-21 定位）

收到的邮件是 `** ARCHIVE FAILED **`，根因与 Xcode Cloud 本身无关 —— **在任何机器上都会失败**：

```
error: Signing for "GlimWidget" requires a development team.
       Select a development team in the Signing & Capabilities editor.
```

`GlimWidget` 两份构建配置（Debug / Release）都**没有引用 `Configuration/Config.xcconfig`**，
只有 `iosApp` 那两份引用了。于是 `DEVELOPMENT_TEAM = "$(TEAM_ID)"` 展开成空字符串，
自动签名拿不到团队就直接停下。小组件目标是从另一条开发线合进来的，当时漏了这一行。

**修法**：给 `GlimWidget` 的两份配置补上 `baseConfigurationReference`。
验证方式是真的归档一次（`-destination 'generic/platform=iOS'`），
`** ARCHIVE SUCCEEDED **` 才算过。

⚠️ **CI 查不出这一类问题**：`.github/workflows/ci.yml` 的 iOS 作业用
`CODE_SIGNING_ALLOWED=NO`，它跳过的正是 GatherProvisioningInputs 这一步。
**凡是动了 target、entitlements、签名或版本号的改动，都要在本地真归档一次。**

另一半原因：**共享 scheme 一直没进仓库**。Xcode Cloud 只认
`xcshareddata/xcschemes/` 里的 scheme，而这个目录是 2026-10-21 才由 #83 建起来的。
在那之前 Xcode Cloud 连 scheme 都找不到。两件事一起修完，归档链路才通。

---

## 五、填元数据：哪个字段抄哪里

全部在 **《Glim Focus · 提审文案（App Store 与 Google Play）v1》** 里，
按节对应：

| App Store Connect 字段 | 出处 | 备注 |
| :--- | :--- | :--- |
| 名称（30） | §一 | |
| 副标题（30） | §二 | |
| 描述 | §三（中）/ §四（英） | |
| 关键词（100） | §五 | 逗号分隔**不加空格**，空格会占字符 |
| 促销文本（170） | §九 | 唯一改动不需重新审核的栏位 |
| 更新说明 | §十 | 首版写「这是什么」 |
| 支持 URL | §十一 | `https://glim-app.online/support` |
| 隐私政策 URL | §十一 | `https://glim-app.online/privacy` |
| 营销 URL | §十一 | 可选 |
| 年龄分级 | §六 | 目标 4+ |
| App 隐私（问卷） | §六 | PostHog 匿名分析；**「用于追踪」必须选否** |
| 审核备注 | §七 | 说明无账号无内购、无需测试账号 |

### 截图

在 `artwork/store/composed/`（**不在 git 里**，见该目录 README）。

| 槽位 | 文件前缀 | 张数 |
| :--- | :--- | :--- |
| iPhone 6.9"（1320×2868） | `AppStore_iPhone69_zh_*` / `_en_*` | 各 7 |
| iPad 13"（2064×2752） | `AppStore_iPad13_zh_*` / `_en_*` | 各 4 |

**四组要分别上传**：尺寸是两个独立槽位，中英是两个 localization。
裸图在 `raw/`，万一审核觉得带文案的图不合适，可以直接换。

---

## 六、本地化

至少建 **简体中文** 与 **English** 两个 localization，每个都要有自己的
描述、关键词、截图。少传一组截图就提交不了。

---

## 七、已知风险

| 风险 | 说明 | 处置 |
| :--- | :--- | :--- |
| **大陆区 ICP 备案** | 2023 起 Apple 要求大陆区上架应用提供备案号，备案主体须为境内公司 | 你在办；未就绪则先不勾大陆区，其余区照常 |
| **Team ID 未换** | 仓库里仍是个人 `7APT78R6A9` | 见 §一 |
| **Release 路径无 CI 覆盖** | CI 只构建 Debug 模拟器版 | 归档前先跑 §二 |
| **iPad 质量** | 支持 iPad 意味着审核员会在 iPad 上试。已做控件限宽（560dp），但布局仍是手机版按比例放大 | 已可提交；若被质疑「未针对 iPad 优化」，退路是把设备族改回 `1` 重提 |
| **签名身份** | Release 配置里写着 `CODE_SIGN_IDENTITY = "Apple Development"` | 自动签名通常会在归档时替换为分发证书。若归档报「找不到签名证书」，把 Release 配置里这一行删掉，交给自动签名 |
| ~~**PostHog 旧密钥**~~ ✅ | 曾误填 `phx_` 开头的个人密钥并进过 git 历史 | 已换为 `phc_` project key，旧密钥已于 2026-09-09 在 PostHog 后台删除。git 历史里仍留有那串字符，但它已失效 |

---

## 八、提交后

- 审核通常 24–48 小时，首次提交可能更久
- 被拒不要慌：绝大多数是元数据问题（截图不符、描述与功能不符），
  改完在同一版本页回复即可，不必重新上传构建
- 通过后可选「手动发布」，自己挑上架时间
- 上架当天：再确认一次 `/support` 与 `/privacy` 可访问 —— 填了打不开的 URL 会被拒
  （2026-09-09 已验证两者均 200、无重定向；但发布日再点一次，成本一分钟）

---

## 九、本手册未覆盖

- **Google Play**：在 Android 端做，另见《商店素材清单》
- **TestFlight 外部测试**：需额外的 Beta 审核，首发不走这条
- **App 内购买 / 订阅**：v1.0 无内购（`FeatureFlags.PRO_ENABLED = false`）
