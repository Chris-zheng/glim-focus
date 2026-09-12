# Glim Focus · 上架前最终审查 v1

> 2026-09-11 · 审查基准：`main` 最新提交（含 Mac `chore/store-assets-ipad` 的合并）
> 本文只回答一件事：**现在能不能提审，还差什么。**
> 宣发执行见《首发宣发执行包 v1》；两端同步状态见 §七。

---

## 〇、结论

**代码与素材已经具备提审条件；卡住提审的不是代码，是三件外部事项。**

| # | 阻塞项 | 归属 | 说明 |
| :-- | :--- | :--- | :--- |
| **B-1** | **iOS 开发者账号公司迁移未完成** | 你 / Mac | 迁移完成前不要上传构建（可能签在错的主体上）。见《App Store Connect 填写清单》§〇 |
| **B-2** | **`www.glim-app.online` 未绑定** | 你 | DNS 解析失败（本次实测：`The remote name could not be resolved`）。只宣传根域就不影响提审 |
| **B-3** | **`/words` 页面尚未部署** | 你 | `npx wrangler deploy`（我的沙箱无法执行，且无法验证线上状态） |

除此之外：Android 现在就能传，iOS 只等账号。

---

## 一、代码与构建

| 项 | 状态 | 证据 |
| :--- | :--- | :--- |
| Android versionCode / versionName | ✅ `3` / `1.0.0` | `androidApp/build.gradle.kts`；merged manifest 实测 `versionName="1.0.0"` |
| Android Release 构建 | ✅ AAB 24.9 MB，`jar verified.` | `:androidApp:bundleRelease`（R8 minify + shrinkResources + lintVital 全过） |
| R8 映射与堆栈可读性 | ✅ | `mapping.txt` 随 AAB 上传，Kotlin 崩溃可还原 |
| 未打包 native 符号提示 | ✅ 可忽略 | AAB 内唯一 `.so` 是 Google 预编译的 `androidx.graphics.path` |
| iOS 版本 | ✅ 构建产物实测 `1.0.0` / build `2` | Info.plist 曾写死版本号使 pbxproj 失效，已修，见 §六-3 |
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
| `/words`（它写过的话，98 句） | **404** | ⚠️ 确认未部署。本地 `web/public/words.html` 已生成（21KB），只差 `npx wrangler deploy` |
| `www` → 根域 301 | **000**（DNS 不解析） | ❌ 未绑定 |

> ⚠️ **线上站点整体落后于仓库**，不只是少一个 `/words`。
> 实测线上 `/` 的 HTML 里**没有** `href="/words"` 这个 footer 链接，
> 而本地 `web/public/index.html:490` 已经有了 —— 说明 9-11 那批改动（index 与 words 一起）从未部署。
>
> 好消息是 `wrangler deploy` 是整目录发布，一次同时补齐两者，不会出现「有链接没页面」的死链中间态。
> 坏消息是**在部署之前，不要把 `/words` 写进任何宣发文案或商店描述**（宣发包 §4.2 第 2 条要用它的截图）。
> 因此 A-1 的优先级高于其他所有 A 项。

## 五、测试与质量

- ✅ 66 个单测（Mac 执行）：皮肤门槛、日记填充、文案防重复、英文规范、指纹几何、评分时机…
- ⚠️ **TC-01~55 人工用例尚未全量重跑**（文案与素材改过之后需要再走一遍关键路径）。
- ✅ 崩溃监控（Play Crashes & ANRs + App Store Connect）发布后首日必看。

## 六、三件需要你拍板的事

### 1. ⚠️ iOS 没有匿名分析（影响最大的一条）

`shared/src/iosMain/.../Analytics.ios.kt` 现在是**空实现**（`analyticsInit` / `analyticsTrack` 什么都不做，
注释是 `TODO(Mac 验证)：posthog-ios SPM 依赖`）。

后果：iOS 端 `app_launch` / `focus_complete` / `share_opened` / `review_requested` **全部收不到**。
《市场策略 v2》§八 的判据表（7 日留存、分享率）在 iOS 上是黑的 —— 而全球首发里 iOS 大概占相当份额。

| 选项 | 成本 | 取舍 |
| :--- | :--- | :--- |
| **A. 首发前接上 posthog-ios**（推荐） | Mac ~1–2h + 一次构建验证 | 判据表两端都能用；账号迁移本来就在等，有窗口期 |
| B. 照发，iOS 数据盲区 | 0 | 首月只能看 Android 的留存；发布后再补会丢启动期数据 |

> 建议 A，但**不许为它推迟提审**：迁移完成时若还没接上，就直接走 B。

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

重新构建实测：**1.0.0 / build 2** ✅

同时把 Android `versionName` 统一为 `"1.0.0"`。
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
3. 账号迁移完成后改 `TEAM_ID`、Archive 上传 TestFlight；
4. 决定 §六-1（是否首发前接 posthog-ios）。

## 八、上架前 To-Do（本人，按顺序）

> 这是**权威清单**，合并了《市场策略 v2》§九 与《Android 第一版发布指南》§十；
> 冲突时以本文为准。

### A. 提审前必做

| # | 事项 | 备注 |
| :-- | :--- | :--- |
| A-1 | `npx wrangler deploy` 部署 `/words`，然后点一遍 `/`、`/privacy`、`/support`、`/words` | B-3 |
| A-2 | Play：上传 `androidApp\build\outputs\bundle\release\androidApp-release.aab`（**versionCode 3**，本次合并后重建）→ Internal testing → `1.0 (build 3)` → Start rollout | 上传前三步核对见操作手册「版本号纪律」 |
| A-3 | 两个后台按《提审文案》§一~§五 填 **名称 / 副标题 / 关键词 / 描述 / 促销文本**（中英各一套） | 名称改动随版本提审 |
| A-4 | Play/App Store 换**首图**为「它记得」；App Store 三槽位都换 | 按文件名数字顺序传 |
| A-5 | App Store：账号迁移完成后改 `TEAM_ID` → Archive → TestFlight | B-1 |
| A-6 | App Store「App 隐私」：**用于追踪 = 否**；Play 数据安全表复核（匿名分析、无账号） | 与隐私页一致 |
| A-7 | 审核备注：无需账号、全部功能首启可用、《提审文案》§七 | 已备好 |
| A-8 | 决定 §六-1（iOS 分析接不接）—— **这是全表唯一还悬着的决策**；§六-2 / §六-3 已闭环，无需再议 | 5 分钟决策 |
| A-9 | **确认大陆区能否上架**（ICP 备案 / App 备案） | 决定小红书是「下载引导」还是「只做内容」，见《首发宣发执行包》§二 |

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
| D-3 | iOS 接 posthog-ios（若首发走 B 方案） | 补上数据盲区 |
| D-4 | 日记单条分享 | 独一无二那句才是传播物 |
| D-5 | 绑定 `www.glim-app.online` | 301 才会生效 |
| D-6 | 清理远程旧分支（3 个已确认可删） | 免得下次又对着旧分支判断同步 |
| D-7 | 爪印起跑点与顶部文字重叠（`TODO(起跑点)`） | 观感问题，需两端一起改+重跑几何测试 |

## 九、一句话总结

> 产品、文案、素材、双端代码都已经到位；**真正卡住提审的是 iOS 账号迁移**。
> 在那之前，Android 可以直接传到 Internal；`/words` 与 `www` 是两件 10 分钟就能清掉的小尾巴。
> 唯一值得在提审前再做决策的是：**iOS 要不要在这时接上分析** —— 数据盲区会在发布后立刻显出代价。
