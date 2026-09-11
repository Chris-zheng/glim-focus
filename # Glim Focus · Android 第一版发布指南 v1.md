# Glim Focus · Android 第一版发布指南（v1.0.0）

> **版本**：v1.0.0（versionCode 1 / versionName "1.0"）
> **日期**：2026-09-09 ｜ **账号状态**：公司 D-U-N-S ✅ / Google Play 公司账号 ✅
> **目标**：Google Play Console 首次发布（production track）

---

## 〇、发布前资产核对表（全部就绪 ✅）

| 资产 | 位置 | 状态 |
| :--- | :--- | :--- |
| 签名 AAB | `androidApp/build/outputs/bundle/release/androidApp-release.aab`（24.8MB） | ✅ |
| 签名 APK（自测用） | `androidApp/build/outputs/apk/release/androidApp-release.apk`（20.7MB） | ✅ |
| 上传密钥 .jks | `keys/android/glim-upload.jks`（**已离线备份**） | ✅ |
| 签名配置 | `keystore.properties`（gitignore） | ✅ |
| 截图 zh | `.tools/play-shots/Play_zh_*.png` ×7（1280×2856） | ✅ |
| 截图 en | `.tools/play-shots/Play_en_*.png` ×7 | ✅ |
| 特色图 | `.tools/play-shots/feature_zh.png` / `feature_en.png`（1024×500） | ✅ |
| 隐私政策 URL | `https://glim-app.online/privacy` | ✅ 线上 |
| 支持 URL | `https://glim-app.online/support` | ✅ 已上线（2026-09 验证 200） |
| 商店文案（描述/短描述/关键词） | 《提审文案 v1》§三~四 | ✅ |
| 数据安全表答案 | 《提审文案 v1》§六 | ✅ |
| 图标 | androidApp res mipmap（Mac 新图标） | ✅ |

> 证书：SHA-256 `6a53f74bd2e70fbdb0507e1fad21ca15d44fa6588e01bd30e87aec5bfef3f456`
> 支持邮箱：`hello@glim-app.online`

---

## 一、上传密钥登记（Play Console 一次性操作）

首次发布无需此步（用上传密钥签名 AAB 上传即可），但**强烈建议**在首次上传时开启 **Play App Signing**：
1. Play Console → 你的应用 → **Setup → App integrity**
2. 选择 **Let Google manage and protect your app signing key**（推荐）
3. 上传密钥（就是你签 AAB 用的 .jks）由你保管，Google 保管签名密钥
4. 确认后 Google 会给一组 PEPK 上传指引 —— 按其要求上传加密的公钥即可

> ⚠️ 一旦上传密钥在 AAB 中注册，后续版本必须用**同一 .jks** 签名。
> .jks 已离线备份（`keys/android/README-KEY-BACKUP.txt`），切勿丢失。

---

## 二、创建应用与商店信息

1. **Play Console** → 顶部 **All apps** → **Create app**
2. 填写：
   - 应用名称：**Glim Focus**
   - 默认语言：**English (United States)**（默认；中文用户看英文名，界面内可切）
   - 应用或游戏：**应用**
   - 免费或付费：**免费**
   - 声明：勾选遵守政策
3. Create → 进入应用控制台

### 商店列表信息（Store listing）
| 字段 | 值 | 来源 |
| :--- | :--- | :--- |
| 应用名称 | `Glim Focus 猫会写日记`（en: `Glim Focus: A Cat Who Writes`） | 《提审文案》§一，2026-09-11 改 |
| **短描述**（80 字符内） | zh：极简专注计时。每次专注结束后，这只猫会写下一句关于你的话。 | 《提审文案》§二 |
| **完整描述** | 用《提审文案 v1》§三/§四全文 | 《提审文案》 |
| 应用图标 | 512×512（从 mipmap-xxxhdpi 导出 PNG） | Android res |
| **特色图** | `feature_zh.png` / `feature_en.png` | 本轮生成 |
| **截图** | 手机 7 张 zh + 7 张 en，**按文件名数字顺序上传**（`Play_zh_1_remember` = 它记得那一屏，是首图） | `.tools/play-shots/` |
| 分类 | 效率（Productivity） | 计划 |
| 标签 | Focus, Timer, Cat, Mindfulness | ASO |
| 联系方式 | 邮箱 `hello@glim-app.online` | 定稿 |
| **隐私政策 URL** | `https://glim-app.online/privacy` | ✅ |
| **支持 URL** | `https://glim-app.online/support` | ✅ 已上线 |

> 截图上传时可让 Play 自动裁剪到 1080×2400；或保留 1280×2856（Play 接受）。

---

## 三、内容分级（Content rating）

1. **Policy → App content**（或 Create release 时引导）
2. **Content rating questionnaire**：
   - 类别：无暴力、无性、无毒品、无 UGC 分享 → 全最低
   - 邮箱/隐私：**不收集**（无需邮箱验证流程）
   - 预期结果：**Everyone**（全年龄）
3. 提交后通常即时或数分钟内生效

---

## 四、目标受众（Audience）

1. **Policy → App content → Target audience**
2. 是否面向儿童：**否**（虽内容老少皆宜，但无 COPPA 专设，如实选"否"避免额外要求）
3. 应用含广告：**否**
4. 含付费功能：**否**（v1.0 无 IAP）
5. 需登录：**否**

---

## 五、数据安全表（Data safety）

按《提审文案 v1》§六 Google Play 数据安全表逐项填写：

| 问题 | 填写 |
| :--- | :--- |
| 是否收集或分享数据 | 收集（**匿名分析**，PostHog） |
| 数据类型 | 应用使用情况（启动/专注/屏幕事件）——非个人身份信息 |
| 加密传输 | 是（HTTPS） |
| 可删除 | 是（设置页"帮助改进 Glim"关闭即停；卸载即删本地） |

> 在 **App content → Data safety** 如实申报；与隐私政策口径一致。

---

## 六、上传 AAB 与发布

### 六·前置：测试要求与账号类型（2026-09 核实）

> **结论：本项目用公司（Organization）账号发布，不需要"12 人 × 14 天"封闭测试。**

官方原文（[App testing requirements for new personal developer accounts](https://support.google.com/googleplay/android-developer/answer/14151465)）：

> "Developers with **personal accounts** created after November 13, 2023, must run a **closed test**
> for their app with a minimum of **12 testers** who have been **opted in continuously for at least 14 days**."

要点澄清：

| 问题 | 答案 |
| :--- | :--- |
| 谁受这条规则约束 | **仅 2023-11-13 之后注册的个人账号**（Personal） |
| 公司/组织账号（Organization，需 D-U-N-S） | **豁免** —— 组织账号是唯一跳过该要求的类型 |
| 要求的是哪种测试 | **Closed testing（封闭测试）**，不是 Internal testing |
| Internal testing 算不算数 | **不算**（internal 是可选的自测通道，不计入 14 天） |
| 我们的情况 | 公司账号 + D-U-N-S ✅ → 直接可申请 Production，无 12/14 门槛 |

在 Play Console 自查账号类型：**Account details / Developer account** 页应显示
**Organization**（企业）+ 已验证的 D-U-N-S。若误注册为 Personal，才会看到
Dashboard 上的 "Apply for production access" 门槛提示。

**组织账号仍需完成（与 12/14 无关）：**
1. 账号验证（D-U-N-S / 公司信息 / 可能要求上传营业执照）
2. App content 全部必填项 + Store listing + Countries/regions（见 A.0）
3. 首次发布仍要过 Google 审核（1-3 天，新账号可能更久）
4. 建议仍先跑 Internal testing 自测（**可选**，不是强制）

> 扩展背景：该规则 2023-11 首发时是 20 人，后降为 12 人；组织账号始终豁免。
> 若未来改用个人账号发布，则必须先完成 12 人 × 连续 14 天的 closed test 才能申请生产访问。

### 上传 AAB 与发布

> **⚠️ 2026-09-09 皮肤订正后需重建 AAB**：天使/凤凰已从 Pro 改为可赚取（200h / 集齐全部），
> v1.0 图鉴现显示全部 **14 款**（商店文案同步"十四款"）。当前构建产物若早于该改动需重新
> `gradlew :androidApp:bundleRelease`——本指南生成的 AAB（`7801cc3` 之后）已含此改动。

### 首次内部测试（Internal testing 完整流程）

> **最常见的卡点**：上传了 AAB、也加了测试者邮箱，但测试者就是装不上。
> 原因几乎总是**没点 Start rollout**——只上传 AAB 只是草稿（Draft），
> 草稿对测试者完全不可见。必须走完 §A.3 的发布动作。

#### A.0 先决条件（Dashboard 全绿才允许发布）
Play Console → **Dashboard**，把 "Set up your app" 下的任务全部完成，
否则 Release 页的 **Start rollout** 会是灰的：
- App access（选"所有功能无需特殊访问权限"）
- Ads（否）· Content rating（问卷）· Target audience（否儿童）
- Data safety（匿名分析）· Government apps（否）· Financial features（否）
- Privacy policy（填 `https://glim-app.online/privacy`）
- Store listing（描述/截图/图标/特色图）
- **Countries/regions（至少选 1 个国家/地区，否则测试者看不到）**

#### A.1 建测试者名单（Testers）
1. **Test and release → Testing → Internal testing → Testers 标签页**
2. Create email list → 粘贴测试者 Google 账号邮箱（逗号/换行分隔）
3. Save changes
> 邮箱必须与测试者**手机登录的 Google 账号完全一致**，否则对方看到"应用不可用"。

#### A.2 上传 AAB 到内部测试轨道
1. **Internal testing → Releases 标签页 → Create new release**
2. **App bundle** → Upload → 选 `androidApp-release.aab`
3. 确认提示 **"Your app bundle is signed with the correct key"**（密钥匹配）
4. **Release name**：`1.0.0`（Play 会自动填 versionName）
5. **Release notes**（可中英各一条）：
   - zh：第一版。一只住在你手机里的猫，陪你专注。
   - en：First release. A cat that lives in your phone, keeping you company while you focus.
6. 若上传后显示 "This release is not available to testers yet"，属正常——继续 A.3

#### A.3 ★ 发布（Start rollout）—— 最关键的一步
1. 点 **Next** → **Save**（此时仍是 Draft）
2. 回到 **Releases** 标签页，Draft 那一行右侧点 **Review release**
3. 检查无误 → 点 **Start rollout to Internal testing** → 确认
4. 状态从 **Draft** 变为 **Available**（或 "Active"）才算真正分发出去
> 只上传不 rollout = 测试者点链接只会看到"我们找不到你要找的内容"。

#### A.4 把 opt-in 链接发给测试者
1. **Internal testing → Testers 标签页** → 找到 **Join on the web / Copy link**
2. 复制形如 `https://play.google.com/apps/internaltest/xxxxxxxxxxxx` 的链接
3. 发给测试者（邮件/微信/群都行）。**Play 不会自动发邀请邮件**，需要你手动分享。
> 也可以让对方直接用 Play 商店链接，但**必须先通过 opt-in 链接加入测试**，
> 否则商店页显示"未找到"或只能看到正式版（当前还没有）。

#### A.5 测试者侧操作（把这 4 步发给对方）
1. 在**手机浏览器**打开你给的 opt-in 链接
2. 确认页面右上角登录的 Google 账号 = 你登记的邮箱 → 点 **Become a tester**
3. 看到 "You're a tester" 后，点 **Download it on Google Play**（或 Play 商店搜索 Glim Focus）
4. 安装后打开 → 开始测试

#### A.6 生效时间与更新
- 首次 rollout 后通常 **几分钟到几小时**生效（新账号首次可能更久）
- 之后每次改代码：重新 `gradlew :androidApp:bundleRelease` → 上传新 AAB →
  **Create new release → 同样要 Start rollout**（版本号需递增 versionCode）
- 测试者会自动收到更新（Play 商店后台更新即可）

#### A.7 排查表（测试者装不上时）
| 现象 | 原因 | 处理 |
| :--- | :--- | :--- |
| "我们找不到你要找的内容" | Release 仍是 **Draft** | 回到 A.3 点 Start rollout |
| 链接打开后无 Become a tester | 登录的 Google 账号 ≠ 名单邮箱 | 换账号登录，或把该邮箱加进名单 |
| "此应用与您的设备不兼容" | 设备 Android 版本 < minSdk 24 或 ABI 不匹配 | 换 Android 7.0+ 设备 |
| 安装失败/签名冲突 | 旧 debug 版（不同签名）占用 | 卸载旧版再装 |
| 搜不到应用 | 未通过 opt-in 加入测试 | 先走 opt-in 链接 |
| 测试者点链接无反应 | 国家/地区不在分发范围 | A.0 的 Countries/regions 加上对方地区 |

> Internal testing 上限 **100 人**；更大范围测试用 Closed testing（Alpha）。

### 正式发布（Production）

> **完整可复用 SOP 见《Google Play 发布操作手册 v1》**——含发版前检查清单、versionCode 策略、
> Promote 免重传路径、分阶段发布、热修流程、发版记录表与排错速查。以下为要点。
1. **Testing → Production** → Create new release
2. **App bundle**：上传 `androidApp-release.aab`
3. **Release notes**（What's new）—— 用《提审文案 v1》§九促销口径或简版：
   - zh：第一版。一只住在你手机里的猫，陪你专注。
   - en：First release. A cat that lives in your phone, keeping you company while you focus.
4. 确认版本 code=1 / name=1.0 无误
5. Review → 提交审核

> ⚠️ 上传后显示 **"Your app bundle is signed with the correct key"** 才是上传密钥匹配；
> 若提示 key mismatch，说明用了别的密钥 —— 停止并核对 .jks。

---

## 七、提交审核与发布后

1. **Review app** → 确认所有必填项（列表/分级/数据安全）为绿色
2. 点 **Submit for review**
3. 审核通常 1-3 天（新账号首审可能稍长；无账号/无 IAP 大幅简化）
4. 通过后手动点 **Publish** 或设定时发布

### 发布后当天
- 验证商店页截图/描述渲染正常
- PostHog 后台确认新安装产生 `app_launch` 事件（说明 SDK 联网正常）
- 留存基线记录：D1 激活 + 崩溃面板 48h 无 P0

---

## 八、已知事项与风险

| 事项 | 说明 |
| :--- | :--- |
| 上传密钥不可恢复 | .jks + 密码已离线备份；丢失 = 无法更新应用 |
| 首审新账号 | 公司账号首审可能要求额外验证，预留 1 周缓冲 |
| 同日双端 | 与 iOS 提审同日为目标；若 iOS 慢，允许 3-5 天错峰 |
| 截图语言 | zh/en 各一套，截图内文字需与所选语言一致（已按播种数据拍） |
| PostHog | 确认 key 为 production 项目 key（`Analytics.kt` 已填 `phx_...`） |
| **Native symbols 提示** | Play 上传页提示"未上传 native debug symbols"——**可忽略**：AAB 内唯一 .so 是 Google 预编译的 `androidx.graphics.path`（系统组件），无自有 NDK 代码，AGP 不产出符号是预期。Kotlin 层崩溃由 R8 mapping.txt 分析（随 AAB 自动关联）。`ndk.debugSymbolLevel="FULL"` 已配置以备将来自有 native 代码 |

---

## 九、速查命令

```bash
# 重新构建签名 AAB（改代码后）
gradlew.bat :androidApp:bundleRelease

# 验证签名
jarsigner -verify androidApp/build/outputs/bundle/release/androidApp-release.aab

# 部署支持页（仓库根目录）
npx wrangler deploy
```

---

## 十、当前待办（发布前最后一步）

- [ ] **部署 support page + /words 页**：终端 `npx wrangler deploy`（我沙箱无法执行）
- [ ] **离线备份密钥**：复制 `keys/android/glim-upload.jks` + README-KEY-BACKUP 到 U 盘/密码管理器
- [ ] 目检特色图/截图构图（`.tools/play-shots/`），**按文件名数字顺序上传**（`1_remember` 是首图）
- [ ] **上传前核对 versionCode**：`python tools/check_aab_version.py androidApp/build/outputs/bundle/release/androidApp-release.aab`
      —— 确认这个号在《Google Play 发布操作手册》§二 分配表里**没出现过**（已用过的号永久失效，跨轨道也一样）
- [ ] 上传 AAB 到 Internal testing 自测 → 内容有改动就**递增 versionCode 重建**，轨道间转移用 **Promote release**（不要重传）
- [ ] 上传成功后立刻在手册 §二 分配表与 §九 发版记录表补行
