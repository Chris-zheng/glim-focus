# Glim Focus · 上架前最终审查 v1

> 2026-09-11 · 审查基准：`main` 最新提交（含 Mac `chore/store-assets-ipad` 的合并）
> 本文只回答一件事：**现在能不能提审，还差什么。**
> 宣发执行见《首发宣发执行包 v1》；两端同步状态见 §七。

---

## 〇、结论

**代码与素材已经具备提审条件；卡住提审的不是代码，是外部事项。**

> **2026-09-12 更新**：原三件阻塞**已清掉两件**（`/words` 与 `www`），并确认了大陆区可上架。剩下的只有账号迁移。
>
> **2026-09-13 更新**：账号迁移**已完成**，Team ID 不变（`7APT78R6A9`）。**三件阻塞全部清掉。**

| # | 阻塞项 | 归属 | 状态 |
| :-- | :--- | :--- | :--- |
| ~~B-1~~ | ~~iOS 开发者账号公司迁移~~ | — | ✅ **2026-09-13 已完成**，Team ID 不变，`Config.xcconfig` 无需改。签名注意事项见《App Store Connect 填写清单》§〇 |
| ~~B-2~~ | ~~`www.glim-app.online` 未绑定~~ | — | ✅ **2026-09-12 已完成**：四条路径实测全部 301 到根域 |
| ~~B-3~~ | ~~`/words` 页面尚未部署~~ | — | ✅ **2026-09-12 已部署**，四个页面实测全部 200。部署前发现并修掉了页面中英错位的 bug，见下 |

**除此之外：双端都可以上传。** ⚠️ 但 main 上的 #21（熄屏不算离开）带着一个回归 ——
倒计时自然到点不结算，修复在 **#23**。**#23 合并之前打出来的包（iOS build 5、Android code 4）都带这个 bug，
不要拿去提审或发给测试者**；合并后 iOS 用 build 5 归档，Android 需另起一个新的 versionCode。

> ⚠️ 部署 `/words` 时发现该页面**中英错位**：清晨、午后两段从第 4 条起，
> 中文句子被配上了别人的英文，各有一条整行显示英文原文。
> 一个卖点是「猫写的中文句子」的页面，中文读者会读到英文。
>
> 根因不在 app 的文案池（那是对齐的），在 `gen_words_page.py`：
> 它在**配对之前**就过滤掉带槽位的模板，而同一下标中英不一定都有槽位，
> 于是两边长度不等、`zip` 错位，多出来的英文又被兜底逻辑塞进了中文栏。
> 三个各自合理的兜底叠在一起，静默产出了错误内容。已修（PR #10），重新生成 96 句。
>
> **教训**：这个页面从来没有人逐行读过。生成脚本的产物和手写内容一样需要 review，
> 而且越是「自动生成所以应该没问题」的东西越没人看。

---

## 一、代码与构建

| 项 | 状态 | 证据 |
| :--- | :--- | :--- |
| Android versionCode / versionName | ✅ `3` / `1.0` | `androidApp/build.gradle.kts`；merged manifest 实测 `versionName="1.0"` |
| Android Release 构建 | ✅ AAB 24.9 MB，`jar verified.` | `:androidApp:bundleRelease`（R8 minify + shrinkResources + lintVital 全过） |
| R8 映射与堆栈可读性 | ✅ | `mapping.txt` 随 AAB 上传，Kotlin 崩溃可还原 |
| 未打包 native 符号提示 | ✅ 可忽略 | AAB 内唯一 `.so` 是 Google 预编译的 `androidx.graphics.path` |
| iOS 版本 | ✅ `1.0` / build **`5`**（2026-09-13 由 2 提到 5，待归档上传） | Info.plist 曾写死版本号使 pbxproj 失效，已修，见 §六-3；分配记录见《iOS 首发提审操作手册》§四 |
| iOS 编译验证 | ✅ Mac 于 2026-09-12 验证 | `:shared:iosSimulatorArm64Test` 66 项全过；Xcode 构建产物版本号已核 |
| 权限 | ✅ 仅 `INTERNET` + `POST_NOTIFICATIONS` + FileProvider | `AndroidManifest.xml`，与商店声明一致 |
| DB 迁移 | ✅ 到 v8，Release 无 destructive fallback | v5→v6→v7→v8 链路完整；Debug 才允许重建 |
| v1.0 范围开关 | ✅ `ACCOUNTS_ENABLED=false`、`PRO_ENABLED=false` | 账号/Pro 表面不出现，与描述「无需注册、首版无内购」一致 |
| 单测 | ✅ 66 个用例 | `shared/src/commonTest`；**只能在 Mac 跑**（Windows 无 iOS target） |

## 二、功能就绪度（v1.0 五大粘性功能）

| 功能 | 状态 |
| :--- | :--- |
| E-01 猫咪日记 | ✅ 4 时段 ×8 主句 + 各类 ×8 + 补句 ×6/时段，防重复（RecentPicker） |
| E-02 呼吸同步 | ✅ 隐藏数字后的呼吸光晕 |
| E-03 猜你 | ✅ 按小时段取最常用 意图×时长 |
| E-04 灯下信 | ✅ 每周一封，事实概率出现 + 顺序打乱 + 闲笔；升级前信也能补生成 |
| E-05 专注指纹 | ✅ 指纹成图分享（≥5 次会话后出现），分享按钮按门槛显示 |
| 分享出图 | ✅ 结算页 + 周卡 + 指纹，统一 1080×1350 / 1080×1080 卡片 |
| 评分引导 | ✅ 灯下信 或（完成 ≥3 次且跨 ≥2 天）；一生一次；Android 侧有「安装来源必须是 Play」闸门 |
| 匿名分析 | ⚠️ **仅 Android**，见 §六-1 |

## 三、商店素材

### Google Play ✅

| 素材 | 状态 |
| :--- | :--- |
| 截图 14 张（1280×2856，zh/en 各 7） | ✅ `.tools/play-shots/Play_{zh,en}_{1..7}_{slug}.png`，**首图已换成 `1_remember`** |
| 特色图 2 张（1024×500） | ✅ `feature_zh.png` / `feature_en.png` |
| 应用图标 512×512 | ✅ 从 `mipmap-xxxhdpi` 导出 |
| 名称 / 简短描述 / 完整描述 / 关键词 | ✅ 《提审文案》§一~§五（2026-09-11 换定位后定稿） |
| 内容分级问卷 / 数据安全表 / 目标受众 | ⚠️ 后台填，需与隐私页口径一致（无账号、匿名分析可关） |

### App Store ✅（素材在 Mac）

| 素材 | 状态 |
| :--- | :--- |
| iPhone 6.9″ / 6.5″ 各 7 张 + iPad 13″ 各 4 张 | ✅ Mac 已生成三槽位，顺序与 Play 一致（首图「它记得」） |
| 1024 图标 | ✅ 由构建包 asset catalog 提供，RGB 无 alpha 合规 |
| 预览视频 | ⏸ 首发不做（可选） |
| 名称/副标题/关键词/描述/促销文本/更新说明 | ✅ 《提审文案》+《App Store Connect 填写清单》 |

## 四、网站（glim-app.online）

**Mac 于 2026-09-12 实测线上状态（`curl -o /dev/null -w %{http_code} -L`）：**

| 页面 | HTTP | 状态 |
| :--- | :--- | :--- |
| `/`（中英双语落地页） | **200** | ✅ 已上线。footer 已加 `/words` 链接 |
| `/privacy` | **200** | ✅ 已上线（提审必填 URL） |
| `/support` | **200** | ✅ 已上线，含 6 条 FAQ |
| `/words`（它写过的话，96 句） | **200** | ✅ **已部署**（原 404）。句数从 98 降为 96：那 2 条是错位产物，不是真句子 |
| `www` → 根域 301 | **301** | ✅ `/`、`/words`、`/privacy`、`/support` 四条全部 301。**第一次部署时只有不存在的路径会跳**，见下 |

**部署过程（2026-09-12，Mac）**：`npx wrangler deploy` 上传 4 个文件，
`/`、`/privacy`、`/support`、`/words` 复测**全部 200**，线上 `/` 已含 `href="/words"`。

> 部署前线上整站落后于仓库：9-11 那批改动（index 与 words 一起）从未部署，
> 所以线上 `/` 里根本没有那个 footer 链接 —— 不存在「有链接没页面」的死链期。
> wrangler 是整目录发布，一次补齐。
>
> **`/words` 现在可以写进宣发文案了**（宣发包 §4.2 第 2 条要用它的截图）。

### www 绑定里藏的一个坑（2026-09-12 实测）

把 `www` 挂成 Custom Domain 之后，**301 只对「不存在的路径」生效**：

```
www/                 → 200   ← 直接返回了全站内容
www/words            → 200
www/privacy          → 200
www/nonexistent-path → 301   ← 只有这个跳了
```

原因是 Workers Static Assets 默认让**静态资源匹配跑在 Worker 之前**，
而 `REDIRECT_HOSTS` 的判断在 Worker 里。真实页面都能命中静态资源，
于是根本没走到那段代码。

后果不是「少个跳转」，是**两个域名各自提供一份完整站点**：
没有规范化（搜索引擎两边都收）、宣发里两种链接并存、
而且「绑定 www」这件事看起来做完了其实没有 —— 只测不存在的路径才会发现。

修法：`wrangler.jsonc` 的 `assets` 加 `"run_worker_first": true`。
改完四条路径全部 301，根域四条仍全部 200。

> 教训：验证重定向要拿**真实存在的页面**去测。拿 `/test` 之类的路径测，
> 恰好落在唯一能通过的那条路上。

## 五、测试与质量

- ✅ 66 个单测（Mac 执行）：皮肤门槛、日记填充、文案防重复、英文规范、指纹几何、评分时机…
- ⚠️ **TC-01~55 人工用例尚未全量重跑**（文案与素材改过之后需要再走一遍关键路径）。
- ✅ 崩溃监控（Play Crashes & ANRs + App Store Connect）发布后首日必看。

## 六、三件需要你拍板的事 —— **全部已决（2026-09-12）**

### 1. iOS 没有匿名分析 —— **已决：首发走 B，v1.1 走 C**

`shared/src/iosMain/.../Analytics.ios.kt` 是**空实现**（`analyticsInit` / `analyticsTrack` 都不做事）。
后果：iOS 端 `app_launch` / `focus_complete` / `share_opened` / `review_requested` **全部收不到**，
《市场策略 v2》§八 的判据表（7 日留存、分享率）在 iOS 上是黑的。

**决定：首发照发（B）。** 理由是账号迁移正在进行，迁移窗口期内**不能提交更新**，
接了也发不出去；等迁移完成再动代码，只会把提审又往后推。

> **2026-09-13 更新**：迁移已完成，上面「发不出去」的前提不再成立。
> **决定不变（仍走 B，C 排在 v1.1）**：首发构建 build 5 已在归档路上，此时再改代码会多一轮验证。
> 若首发前还有一次构建机会，可以顺带接入 C（约 1 小时、零新依赖）。

**但方案定了：以后走 C，不走 A。**

| 选项 | 成本 | 取舍 |
| :--- | :--- | :--- |
| A. SPM 接 posthog-ios | Mac 1–2h + **改 Xcode 工程** | 多一个 Swift 二进制依赖与互操作面；原推荐，**已否决** |
| **C. ktor 直发 PostHog capture 接口** ✅ | ~1h，约 80 行，**零新依赖、不动 Xcode 工程** | 没有批量/离线重试队列（首发期事件量下够用） |
| **B. 首发照发** ✅ 当前 | 0 | 首月只能看 Android；启动期的 iOS 数据永久缺失 |

**C 为什么可行**（2026-09-12 核实）：

- `posthog-android` 是 Android 专属产物，iOS 用不了 —— 这是 A 方案存在的唯一原因
- 但 **`iosMain` 已经有 `ktor-client-darwin`**（Supabase 的网络引擎），不必新增依赖
- `AnalyticsConfig.API_KEY` 与 `HOST` 都在 commonMain，两端共用
- PostHog 的 capture 就是一个 HTTP POST：`{api_key, event, distinct_id, properties}`
- 需要自己生成并持久化一个匿名 `distinct_id`（NSUserDefaults 即可）
- 不影响隐私标签：仍然无追踪、无 IDFA，与 Android 侧口径一致

> ⚠️ **这个决定同时写进了代码**：`Analytics.ios.kt` 的 TODO 已改为指向 C 方案。
> 只写在文档里的决定活不过三个月 —— `Tokens.kt` 那条过期 TODO 就是反例，
> 只不过它的方向相反：代码里的注释没跟上文档。两处必须一起改。

### 2. ~~字体 24MB~~ —— **此条不成立（Mac 于 2026-09-12 核实）**

字体**早在 2026-08-28 就已子集化**：`lxgw_wenkai_regular.ttf` 现为 **3.22MB**
（原 24.4MB，GB2312 全量 6763 字 + 拉丁 + 标点，之外走系统 fallback）。
《正式发布检查清单》R-05 记录的就是已完成。

误判来源：`design/Tokens.kt` 里的 `TODO(包体积)` 注释写于子集化**当天稍早**，
事情做完后没人回来更新它，于是它以事实的身份存活了两周。该注释已改为记录实况。

**无需任何动作。** v1.1 也不必再排这一项。

> 教训：改动做完就更新注释。一条过期 TODO 的破坏力等同于一条错误的文档。

### 3. ~~两端版本号字符串不一致~~ —— **已修，但真正的问题比这严重（Mac 2026-09-12）**

原判断只说了「Android 1.0 / iOS 1.0.0 不一致」。核实后发现更要命的一层：

**`iosApp/Info.plist` 把版本号和构建号写死了**，`project.pbxproj` 里的
`MARKETING_VERSION = 1.0.0` 与 `CURRENT_PROJECT_VERSION = 2` **完全不生效** ——
构建产物实测是 `1.0 / build 1`。

后果：按手册去改 `CURRENT_PROJECT_VERSION` 递增构建号，**改了等于没改**，
上传时会撞上 "The bundle version must be higher than the previously uploaded version"。
这正是 Play 那边刚踩过的「Version code 2 has already been used」的同一类错，
只是 iOS 还没上传过所以没暴露。

已修：`Info.plist` 改为引用构建设置

```xml
<key>CFBundleShortVersionString</key><string>$(MARKETING_VERSION)</string>
<key>CFBundleVersion</key><string>$(CURRENT_PROJECT_VERSION)</string>
```

重新构建实测：**1.0 / build 2** ✅

**版本号定为两位的 `1.0`（2026-09-12 决定），两端一致。**
先统一成 `1.0.0`，随后改回 `1.0`：首发之前没发过任何补丁，
第三位是个恒为 0 的占位，却要在 pbxproj 和 build.gradle.kts 两处各维护一次。
真发补丁时直接升 `1.0.1`，商店和用户都认这个写法，不会因为「跳过了 1.0.0」而困惑。

今后递增构建号只改 `CURRENT_PROJECT_VERSION` 一处。

## 七、双端同步状态（本次已核对）

**`main` 现在是唯一的集成点，本地 = 远程。**

| 分支 | 处理 |
| :--- | :--- |
| `chore/store-assets-ipad`（iPad 槽位 + 周卡出图 + App Store Connect 清单） | ✅ **本次已合并**（`e1592b5`，无冲突；合并后 Android Release 构建通过） |
| `feat/share-card-and-review`、`chore/release-prep`、`docs/copy-draft-and-paw-todo`、`feat/paw-progress-trail`、`fix/skin-unlock-gate`、`chore/push-guard` | ✅ 早已并入 main |
| `chore/quota-and-privacy` | 🗑 已被 main 超越（main 的 `ci.yml` 更新，隐私标签答案已在《提审文案》§六与 Mac 的填写清单 §五）→ **可删** |
| `fix/ios-blockers-v0.3` | 🗑 图标改动已在 main（同一 blob `425192a`）→ **可删** |
| `fix/kmp-migration-compile` | 🗑 `GlimDatabase.kt` 与 main 逐字节相同 → **可删** |

**Mac 侧仍需做**（Windows 做不到的）：
1. `git pull` 最新 main，跑一次 iOS 构建 + 66 个单测；
2. 按新顺序重跑截图合成（`compose_store_images.py ... iPhone69,iPhone65,iPad13`）；
3. ~~账号迁移完成后改 `TEAM_ID`~~（2026-09-13 迁移完成，Team ID 不变，无需改）→ **#23 合并后**用 build 5 Archive 上传 TestFlight；
4. ~~决定 §六-1~~ ✅ 已决：首发走 B，v1.1 走 C（ktor 直发）。

## 八、上架前 To-Do（本人，按顺序）

> 这是**权威清单**，合并了《市场策略 v2》§九 与《Android 第一版发布指南》§十；
> 冲突时以本文为准。

### A. 提审前必做

> **2026-09-12 盘点：9 项里 7 项已清。**
> **2026-09-13 更新**：账号迁移完成，A-5 不再被阻塞。

| # | 事项 | 状态 |
| :-- | :--- | :--- |
| ~~A-1~~ | ~~部署 `/words` 并复测四个 URL~~ | ✅ **已部署**，四个页面实测 200。顺带修掉页面中英错位 bug（PR #10） |
| ~~A-3~~ | ~~两个后台填名称 / 副标题 / 关键词 / 描述 / 促销文本~~ | ✅ **已提交** |
| ~~A-4~~ | ~~换首图为「它记得」，App Store 三槽位都换~~ | ✅ **已提交** |
| ~~A-6~~ | ~~隐私：App Store「用于追踪 = 否」+ Play 数据安全表~~ | ✅ **已修改** |
| ~~A-8~~ | ~~决定 iOS 分析接不接~~ | ✅ **已决：首发走 B，v1.1 走 C（ktor 直发）**，见 §六-1 |
| ~~A-9~~ | ~~确认大陆区能否上架~~ | ✅ **可以上架** → 小红书是主战场，下载引导照发。**但带出一个新决策，见 A-10** |
| **A-2** | Play：Internal testing | 🔄 **已开始**。后续 `Promote → Production` 见 B-1。⚠️ code 4 编于 #23 之前，带「倒计时到点不结算」回归，需 #23 合并后另起新 versionCode |
| **A-5** | App Store：Archive → TestFlight | 🔄 **可以做了**：迁移已完成（2026-09-13），Team ID 不变。用 **build 5**，且须在 **#23 合并后**归档。签名注意事项见《App Store Connect 填写清单》§〇 |
| **A-7** | 审核备注：无需账号、全部功能首启可用、《提审文案》§七 | ⏳ 文案已备好，随提审一起填 |
| ~~A-10~~ | ~~大陆 Android 怎么办~~ | ✅ **已决：首发聚焦「大陆 iOS + 海外双端」，国内安卓渠道不做**。见下，带三条执行要求 |
| ~~A-11~~ | ~~官网下载区还是「即将上线」占位~~ | ✅ **已完成（PR #14）**：二维码指向自家 `/dl`，图永不用重做；上架当天只翻 `LIVE` 开关。D0 的切换清单见《首发日程表 v1》§五 |

#### ~~A-10~~ —— **已决（2026-09-12）：首发聚焦「大陆 iOS + 海外双端」，国内安卓渠道不做**

大陆区可上架**只对 iOS 成立**。Google Play 在大陆不可用，所以覆盖面是：

| 用户 | 首发能不能装 |
| :--- | :--- |
| 海外 / 港澳台 iOS + Android | ✅ |
| **大陆 iOS** | ✅ App Store 中国区 |
| **大陆 Android** | ❌ **不做** —— 国内应用市场（华为/小米/OPPO/vivo/应用宝）需软著 + 应用备案 + 5 套审核，太重 |

**决定：走方案 ①。** 大陆安卓用户在首发期是**明确放弃的人群**，
不是忘了他们——是算过代价之后不追：国内五个渠道各自一套素材、一套审核、
一套版本号纪律，会把首发推迟数周，而收益要等所有渠道都过审才兑现。

**这个决定带三条执行要求，缺一条就会变成「不说明，硬发」：**

| # | 要求 | 为什么 |
| :-- | :--- | :--- |
| ① | 小红书**所有**下载引导都写明平台（「先上 iOS，安卓在路上」） | 不写明，安卓读者白点一趟；这种失望最后会落在 iOS 的评论区 |
| ② | 给安卓留邮件订阅出口（官网 `/api/subscribe`） | 白来一趟至少留下一个可召回的人。已实测：Worker 端点在线、KV 已绑定、重复邮箱返回 409 |
| ③ | **不要**在小红书说「安卓版已上线」 | 海外安卓确实上线了，但小红书读者读到的是「我能装」——事实无误，理解有误 |

> 记一笔：这条原文档完全没有。原 §二 假设「大陆区不可上」时两端都不引导，
> 答案变成「可以」之后，**iOS 与 Android 的结论分叉了**，而分叉本身没人去看。
> 一个决策项的答案变了，要回头检查它的前提还覆不覆盖新情况。

#### A-11：二维码不必等上架，但直接指商店就必须等

常见的误解是「要等 App 正式上架才能拿到链接」。实际上：

| 商店 | 链接 | 什么时候能知道 |
| :--- | :--- | :--- |
| App Store | `https://apps.apple.com/app/id<APP_ID>` | **建了 App 记录就有**（Apple ID 数字在 App Store Connect 里），但**上架前访问是 404** |
| Google Play | `https://play.google.com/store/apps/details?id=com.chaozheng.glim` | **现在就能推出来**（包名即链接），同样**发布前 404** |

所以链接本身早就可知，卡住的不是「知不知道」，是**指过去会不会 404**。

**建议不要把商店链接直接编进二维码，改成指向自家的 `glim-app.online/dl`。** 三个好处：

1. **二维码在 D-3 就能定稿，之后永不变** —— 印进小红书配图、海报、名片都不怕，
   商店链接变了（换区、改 App ID）也不用重做图
2. **上架当天只改 Worker 的一行跳转目标**，不用重新生成图片再部署
3. **可以按平台分流**，这一条直接解决 A-10 的纪律 ②：
   - iOS → App Store
   - 海外 Android → Google Play
   - **大陆 Android → 官网邮件订阅**，而不是把人丢到一个装不了的 Play 页面

第 3 条是关键：扫码的人不会读平台说明，`/dl` 是唯一能在「人已经扫了」之后还纠正落点的地方。

> 未做。实现量约 20 行（`web/worker/index.js` 加一个 `/dl` 分支，
> 按 `User-Agent` 与 `CF-IPCountry` 分流）。

### B. 首发日（详见《首发宣发执行包 v1》）

| # | 事项 |
| :-- | :--- |
| B-1 | Play：`Internal testing → Promote release → Production`（同一 AAB，免重传） |
| B-2 | iOS：**手动发布**，自己挑上架时间与宣发对齐 |
| B-3 | 通知 20–30 位真人安装 + **如实**评价 |
| B-4 | 小红书首发帖（文案在宣发包里） |
| B-5 | Product Hunt 上线（同一份故事） |
| B-6 | 提报 App Store 编辑推荐 |

### C. 首发后

| # | 事项 | 判据 |
| :-- | :--- | :--- |
| C-1 | D+1 Reddit 两帖（讲立场不硬广） | — |
| C-2 | D+3 看转化率 | < 2% → 换首图，别先动关键词 |
| C-3 | D+3 看 `share_opened` / `share_failed` | `share_failed` > 0 → 查 bug |
| C-4 | D+7 看 7 日留存 | 《市场策略 v2》§八 判据表 |
| C-5 | 三个数字记回 v2 §八 | 决定 v1.1 优先级 |

### D. 不阻塞、按优先级

| # | 事项 | 理由 |
| :-- | :--- | :--- |
| D-1 | **Widget / Live Activity** | 桌面可见性 = 旁人免费曝光，v1.1 最高优先 |
| ~~D-2~~ | ~~字体子集化~~ | **已于 2026-08-28 完成（3.22MB），此条作废** —— 见 §六-2 |
| **D-3** | **iOS 接分析：ktor 直发 capture（不是 posthog-ios）** | 首发已定走 B，这是补盲区的既定方案。方案细节与理由见 §六-1，代码里的 TODO 同步指向它 |
| D-4 | 日记单条分享 | 独一无二那句才是传播物 |
| ~~D-5~~ | ~~绑定 `www.glim-app.online`~~ | ✅ **2026-09-12 已完成**。做法：`wrangler.jsonc` 里加 `routes` 两条 `custom_domain`（**根域必须一起声明**，否则 wrangler 面对的是一份少了根域的期望状态），`wrangler deploy` 自动建解析并签证书。顺带把 `workers_dev` 显式设为 `true` —— 加了 `routes` 之后它会默认关掉，而它原本是开着的 |
| D-6 | 清理远程旧分支 | 3 个已核实可删：`chore/quota-and-privacy`、`fix/ios-blockers-v0.3`、`fix/kmp-migration-compile`。另有 6 个已完全并入 main（`0 ahead`）也可删 |
| D-7 | 爪印起跑点与顶部文字重叠（`TODO(起跑点)`） | 观感问题，需两端一起改+重跑几何测试 |

## 九、一句话总结

> **2026-09-13 版**：账号迁移已完成（Team ID 不变），**提审前不再有外部阻塞**。
> 剩下的是执行：合并 #23（倒计时到点结算修复）→ iOS build 5 归档上传 TestFlight、Android 另起新 versionCode → 真机跑一轮 P0 → 提审。
>
> **2026-09-12 版**：提审前的决策全部做完，站点已上线，Play 已进 Internal testing。
> ~~现在只剩一件事卡着：iOS 开发者账号的公司迁移。~~ 迁移一完成就能 Archive 上传。
>
> 带着走的两个已知缺口，都是算过代价之后有意选的，不是忘了：
> ① iOS 首月没有任何分析数据（方案已定为 ktor 直发，v1.1 补上）；
> ② 大陆安卓不覆盖（Google Play 不可用，国内渠道太重），小红书每一处下载引导都必须写明平台。
>
> 提审前的决策**全部做完了**，A-11 也已实现。
> 从这里往后是执行，不是决策 —— 逐日安排见**《首发日程表 v1》**。
