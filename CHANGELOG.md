# Glim Focus · Changelog

## 未发布 · 版本号跳到 10（2026-11-11）

- 上传 AAB 时 Play 报 `Version code 9 has already been used`：《Google Play 发布操作手册》§二
  把 9 记成「占号，未出包」，实际号已被用掉 —— 与 2026-09 的 code 5 是同一个坑，
  只是这次连"谁传的、传到哪条轨道"都没记录。规矩改成：**写进表的号一律当作可能已用**，
  下一版 +1，不再回头复用「占号但没出包」的号。
- `androidApp/build.gradle.kts` → `versionCode = 10`；iOS 的 `project.yml` 与 pbxproj 四处
  `CURRENT_PROJECT_VERSION` → `10`（iOS 的 9 从未上传 TestFlight，跳号不浪费什么，
  两端同号更便于对表）。`versionName` / `MARKETING_VERSION` 仍是 `1.1`。
- 重出 AAB：`28,327,443` 字节、`versionCode 10` / `versionName 1.1`、`jar verified.`，
  日志 `.tools/aab-build-v11-build10.log`。

## 未发布 · 商店与工具链收口（2026-11-11）

- **Play 商店列表图标**：`tools/make_app_icons.py` 现在多导 `store-icon-512.png`，
  产物落在 `artwork/store/play-icon-512.png`（512²、RGB、全不透明、直角）。
  这张图**不在安装包里**，要在 Play Console → 商店设置单独上传 —— 换图标时最容易漏。
- **iOS 商店语言声明**：`Info.plist` 补 `CFBundleLocalizations = [en, zh-Hans]`。
  在此之前商店页的「语言」栏只列英语，中文用户会以为这个 App 没有中文。
  要等下一个上传的包才会生效；`.lproj` 仍是真正提供译文的资源。
- **六个工具的 Windows 崩溃**：`check_skin_art` / `check_billing_ids` / `check_widget_strings` /
  `check_xcode_signing` / `content_audit/audit` / `make_app_icons` 会打印中文或 `✓`，
  在 cp1252 控制台上 `UnicodeEncodeError` 直接退出 1 —— 本地跑守卫脚本全是"失败"，
  CI（ubuntu）却一直绿。统一在入口把 stdout/stderr 重设为 UTF-8，与 `check_aab_version.py` 一致。

## 未发布 · 桌面名按语言分（2026-11-10）

- 桌面显示名不再两端两语都是 `Glim Focus`：**中文设备 `微光猫`、英文设备 `Glim Focus`**，
  和商店名称栏里的品牌词、小组件库里那一条对齐。
- Android：`values/strings.xml` 的 `app_name` 改为 `微光猫`，并在 `values-en/strings.xml`
  补一条 `Glim Focus`。后者不能省 —— `values/` 同时是所有未匹配语言的 fallback。
- iOS：`APP_NAME` 经 `PRODUCT_NAME` → `CFBundleName`，是单个构建期值、**不可本地化**。
  改走新建的 `iosApp/iosApp/{en,zh-Hans}.lproj/InfoPlist.strings` 覆盖 `CFBundleDisplayName`；
  `APP_NAME` / `CFBundleName` 仍是 `Glim Focus`（那是 `.app` 的包名，不是桌面名）。
- 这是 iosApp target 的**第一批本地化资源**。`developmentRegion` 本来就是 `en`，
  所以非中非英的设备仍落英文，`normalizeContentLanguage` 的行为不变。

## 未发布 · 品牌新图标（2026-11-08）

- 两端换上品牌改版图标（缅因猫剪影 + 单层笔尖负形 + 星芒）。母图
  `artwork/icon-candidates/logo-5-rebrand-master.jpg`（2048²，满幅纸色底），
  由 `tools/make_app_icons.py` 切出：iOS 满幅 1024 不缩；Android 前景层按**最小包围圆**
  定心，从画布半边的 71.5% 缩到 66.0%，圆形遮罩（66.7%）下尾巴尖不被削 —— 脚本导出后复验。
- `mipmap-anydpi-v26/ic_launcher.xml`（及 `_round`）改回**正常的前景/背景分层**，
  视差动效随之拿回来。旧图标那句「整幅放背景层、前景留空」是连续光晕渐变逼出来的取舍，
  新图标是平涂矢量、抠得干净，不需要了。
- 新增 `<monochrome>` 层（Android 13+ 主题图标）：整只猫压成纯白、项圈并进去，笔尖负形仍然透空。
- 旧版方形/圆形图标沿用换图标前的做法：`ic_launcher.png` 满幅，`ic_launcher_round.png` 满幅 + 整圆遮罩。

## 未发布 · 设置页时长档位（2026-11-08）
- 首页主按钮印出它将要用的时长：「开始专注 · 25 分钟」（自由计时写「自由计时」）。
  主按钮短按**跳过设置页直接开表**，原先按下去之前完全看不出这一轮是 5 分钟还是 90 分钟。
  解析与专注设置页共用 `rememberPlannedSeconds`，不另写一份 —— 两处各写一遍迟早有一处
  忘了"prefs 为空要回头问库"，那时按钮上印着 5 分钟、进去却从 25:00 走表。
  还在问库的那一小会儿按钮印回原来的「开始专注」：宁可不写，也不写一个马上会变的数字。

- 修复：设置页的时长档位里**没有当前生效的那一档**时，五个胶囊一个都不亮，
  用户看不到点"开始"真正会用的数字。三条真实路径都会踩到：
  首轮（5 分钟，原先干脆整段藏掉时长选择 —— 首页的「调整时长」点进来是一条死路）、
  跳过引导又从没专注过（也是 5 分钟，但 `firstRun` 已经是 false）、
  库里留着老版本的时长（例如 30 分钟）。
  现在档位按进页时生效的值补一档、插在顺序上的正确位置，首轮的"第一轮，就五分钟。"
  保留为推荐语。首页主按钮「开始专注」仍然一键直开、不经过设置页，摩擦没有变。

## 未发布 · 内容审计与复核队列（2026-11-05）

- 新增 `tools/content_audit/`：零依赖的文案审计，覆盖中英文 `strings.xml`、
  iOS Widget 本地化、日记/灯下信模板，以及 Kotlin/Swift 源码里的用户可见字符串。
- 规则分三层：连续/打卡、内疚/惩罚为阻断；依恋/催促表达与源码硬编码进入复核队列。
- 新增 `golden.json` 反例集，先验证审计规则本身不会误判/漏判，再扫描全量文案。
- 新增 `DiaryGoldenSetTest`：固定 UTC 时区、随机种子和内存历史，把日记生成输出钉成快照；
  `DiaryGenerator` 因此向测试开放了 `timeZone` / `historyStore` 注入，生产默认行为不变。
- CI 新增 `content-audit` job：每次 PR/push 跑 `--check`，并上传可打开的
  `content-audit-report`（违规 + 待复核 + Golden 自测结果）。

## 未发布 · 界面走查修复（2026-10-29）

- 分享卡：所有猫窗改为 **contain（完整猫，不裁切）**；窗口边缘向卡纸色渐隐，
  不再是一块硬边白色相纸。相纸色改为 `photoSurface`：日间接近页面纸、夜间暖褐。
- 夜间：首页猫窗提亮（`#4A4550`）并降低午夜蓝/夜纸压暗；专注夜景压暗层降低；
  分享夜间相纸提亮到暖褐 —— 猫不再是一团黑。
- 卡片：`CozyCard` 默认底色从近白 `CardWarm` 改为 `CardAlt`（日 `#F7EFE4` / 夜 `#1E2130`）；
  日记照片 `PastedPhoto` 改用 `PhotoSurface`。日记 / 结算 / 付费墙 / 设置不再出现大块白色方块。
- 修复：成就页 1000+ 分钟把 `min` 挤到下一行；付费墙 Close 在猫脸上对比度不足。

### 日签与结算二次走查（2026-10-30）

- 日签的猫完全去掉白色/圆角方框：改用 `BlendMode.Multiply` 让白纸底自然消失，
  猫、月亮及配件的内部颜色完整保留；日间用卡纸色、夜间用暖光托底，图片矩形不可见。
- 结算页句子不再用 `CozyCard`：改为跟随句子实际位置的全屏宽纸色光带，
  上下长距离渐隐、左右出屏，没有可见边框；文字保持深色可读。

## 未发布 · 分享模板（Stage 3 · 2026-10-28）

- 新增三套分享模板，全部支持 **日间 A / 夜间 C** 与 **4:5 / 9:16**：
  - **日签**：一句猫的话 + 猫窗 + 日期 + 落款；
  - **窗边手账**：周信正文 + 猫窗 + 本周统计 + 7 枚爪印；
  - **里程碑**：大数字（第 N 个晨昏）+ 猫窗 + 累计小时/次数。
- 新增 `SharePreviewDialog`：出图前可预览、切日/夜、切 4:5/9:16，再调起系统分享。
- 接入位置：
  - 结算页「分享日签」走日签；「拍立得」保留原 3:4 卡片；
  - 日记条目分享走日签；
  - 成就页「分享本周」走窗边手账（优先用最新周信，没有信时退回最新日记句），并新增「分享这一程」里程碑。
- 分享事件新增 surface：`settlement_daily`、`diary_entry`、`week_card`、`milestone_card`、`diary_recap`、`wallpaper`。
- 新增「最近七条」回顾卡：把最近 7 条日记排成一张卡片（日期 + 一句话 + 小猫窗）。
- 新增「窗边壁纸」：9:16、日/夜两版、无长文，从成就页进入预览后保存/分享。

## 未发布 · 日记成册（Stage 2 · 2026-10-28）

- `cat_diary` 新增 `note` 列（DB v9，迁移 `8→9`）：用户可以在结算页“给今天留一句”，
  同一天再次专注时猫的新句子会覆盖 sentence，但**不会冲掉用户 note**。
- 结算页新增“给今天留一句”入口：轻量纸色弹窗，可选、可跳过；只写长度埋点，不采集内容。
- 日记页从“卡片列表”升级成“一册”：
  - 页头显示“第 N 天 · M 条记得 · K 封信”；
  - “今天的时间轴”：当天的开始时刻 + 意图 + 分钟数；
  - “去年的今天，它写过”：一年前的同一天回看；
  - 每条日记显示用户留下的那句话；
  - 往期信件可展开回看（不再只保留最新一封）。
- 今天的时间轴支持**编辑/删除误记会话**：
  - 时长按计划终点封顶；保存后 EXP、完成分钟、形态从剩余会话重算；
  - 睁眼/命名不回退，已解锁皮肤不撤销；形态可按真实记录回退（弹窗提前说明）；
  - 删除为 tombstone（为未来同步保留），并由该会话生成的日记一并删除；
  - 小组件快照同步刷新。
- 新增事件 `diary_note_saved`、`session_updated`、`session_deleted`（只带时长/安装天数，不采集内容）。

## 未发布 · 激活漏斗与首次体验（Stage 0/1 · 2026-10-28）

### Stage 0 · 能看见漏斗
- 新增一次性激活事件：`first_focus_start`、`first_focus_complete`、`first_memory_seen`、
  `first_diary_view`、`first_letter_open`、`first_share_open`、`first_paywall_view`。
- 普通事件补 `first` / `days_since_install` / `source` 属性：
  `focus_start`（source: home_quick / guide / d2_repeat / setup）、`focus_complete`、
  `focus_interrupted`、`diary_view`、`letter_open`、`share_opened`、`share_failed`、`paywall_view`。
- `onboarding_done` 真正接线：跳过引导、首轮专注完成都只发一次。
- 说明：`share_completed` 仍不采集 —— 系统分享面板没有可靠的“真的发出去”回调，
  用 `share_opened` + `share_failed=0` 作为回路指标。

### Stage 1 · 第一周就产生一个记忆
- 首页主按钮改为**一键开始**：用上次的意图 + 时长直接进入计时（首轮/从未开始过 → 5 分钟）；
  下方新增“调整时长”入口，进设置页手动选。
- D2「和上次一样」改为直接开始，不再停在设置页。
- 首次引导的“开始”也直接开始首轮 5 分钟。
- 结算页优先显示**本次真实写进日记的那句话**（`FocusResult.sentence`），
  不再用通用标语替代；分享卡同步使用同一句话。
- 修复：首轮专注完成后返回首页仍会再次弹出引导卡 —— 现在 `onFinish` 重新读取 onboarding 状态。
- 首次开始时长会持久化（`last_planned_seconds`），一键开始时复用；自由计时（0）也会复用。
- 首页在结算页之外补发 `first_memory_seen`（进程被杀等情况下不丢漏斗节点）。

## v1.0.0（待发布 · 2027-05 目标）

> 正式版范围：**无账号 / 无同步 / 无 Pro / 无 IAP**（`FeatureFlags` 关闭，v1.1 恢复）

### 专注引擎
- 倒计时 / 正计时（15/25/45/60/90 分钟 + 自由）
- 单击切换模式、双击隐形微光、**任意位置长按 5 秒安全结算**
- **离开规则：熄屏 / 锁屏不算离开**（倒计时照走，到点按计划时长结算，最多计到计划终点）；
  切到其他应用才算离开，走 20 秒宽容 —— 超时按中断记录，时长计到离开那一刻
- 首次引导：引导卡（"每分专注都会让小猫长大"）→ 首轮 5/10/15 分钟 → 睁眼命名鼓励
- 冥想意图：猫呼吸 4s/6s 引导

### 陪伴体系
- 猫咪成长：幼猫→成猫→灵猫→天界神猫（完成制：跑满计划时长才算完成）
- **27 张皮肤素材接入** + 图鉴换装（点击已解锁皮肤即时生效）+ 解锁进度条
- 皮肤解锁：普通 3 款（3h/10h/30h）+ 稀有/传说 8 款（行为成就：深度工作 20 次/会话 50 次/夜间 20h/晨间 15 天/7 天 Streak/100h/35h-7 天/30 天 Streak）
- 仪式感：睁眼时刻（首次专注 3 秒动画+命名）、结算全屏仪式页、被见证信号（中断灯闪+蹭手）、开端徽章

### 留存功能（v0.3）
- 启动即景（"第 X 天，它又在等你"）、首日留痕、等待/想念回流、意图回声、主页 tips 轮换
- 陪伴提醒（每日 20:00"它想你了"）、成就页热力图+周卡分享、冥想呼吸
- **D1–D7 每日节拍**：D2 记忆回声 + 一键「和上次一样」、D5 下一个目标、D7 第一封信（D3 / D4 / D6 待开）；
  引导里预告「第七天，它会写给你第一封信」，第七天保证有信可看

### 视觉与基础
- 场景化首页（单层 Crop 无缝）、文楷标题字体（子集化 3.22MB）
- 设置页（语言/陪伴提醒/DEV 仅 Debug）、分享（图片+文本）、Eco Dim 常亮省电
- i18n 中英 147 key、无障碍对比度修复（主按钮 10.7:1）
- DB 正式迁移策略（Debug 可重建 / Release 强制迁移）

### 提审前安全加固与体验修复（2026-09-17）
- **iOS iPad 分享崩溃防御**：显式挂载 Popover 锚点（`sourceView` + `sourceRect`），彻底杜绝 iPadOS 弹出分享控制器时的未捕获异常与退审隐患。
- **进行中专注持久化与防杀后台丢失**：新增 `ActiveSessionStore` 轻量暂存，App 冷启动自动检测并安全补录未结算的有效专注（≥60s），保障熄屏杀进程不丢时长。
- **Android 系统返回手势与按键支持**：补齐 `AppBackHandler` 拦截，子页面（图鉴/设置/日记/专注设置）侧滑返回主页，不再误杀退出应用。
- **Android 陪伴提醒点击唤起与图标优化**：添加 `PendingIntent` 确保点击通知直接拉起应用；小图标改用**单色矢量** `ic_notification`（猫耳剪影）。此前传的是启动图标——通知小图标只取 alpha 通道并统一着色，彩色自适应图标会被渲染成一个白块。
- **陪伴提醒多语言与个性化猫名**：消除硬编码中文，英文环境自动适配英文通知文案，并带入用户起的猫咪真名。
- **iOS 陪伴提醒时间校准**：改用 `UNCalendarNotificationTrigger` 严格锁定每日 20:00 触发，杜绝半夜打扰用户。
- **文案去打卡化（Q-01 方案 A）**：成就与皮肤解锁文案统一调整为“相伴 X 个晨昏 / %1$d days together”，消除与副标题“没有连续打卡”的自相矛盾。
- **Android Eco Dim 微光暗度优化**：微光亮度由 0.6f 优化至舒适的 0.20f，避免夜间或暗光专注时刺眼。

### 匿名分析（PostHog，v1.0）
- 匿名行为事件：启动 / 屏幕浏览 / 专注开始·完成·中断（仅时长与完成与否，不含内容）
- 设置页"帮助改进 Glim"开关（默认开，关闭即不再上报）；API Key 未配置时不启动 SDK

### 高级温柔手账风 UI 重构（阶段一 · 2026-10-10）
- **温润莫兰迪与暖茶墨色盘（Tokens.kt）**：
  - 页面基底全面升级为燕麦烤奶白（`#FDFBF7`），告别生硬工业白；
  - 正文字体升级为冷杉深茶褐（`#2D2725`），次级文字升级为烤栗暖棕（`#756A63`），弱提示升级为燕麦灰棕（`#A3978D`），彻底消除数码死灰；
  - 引入暖金漫反射微阴影（`#1FC98B3F`）与和纸胶带装饰色；
  - 规范排版呼吸感：大标题 letter-spacing 0.5~1.2sp，正文行高拉宽至 1.5 倍（22~24sp）。
- **手账质感基础控件库（commonMain/design/cozy/）**：
  - `CozyCard`：温润超椭圆卡片容器（20~24dp 饱满圆角、纯净暖白底、0.8dp 极细暖边框、暖金色漫反射微弱发光）；
  - `WashiTape`：手账和纸胶带装饰条（半透明暖橘/苔绿，带有微光边）；
  - `SquishyModifier`：软萌肉垫回弹按压交互扩展（带物理阻尼弹性形变，消除生硬灰圈水波纹）。
- **核心界面质感蜕变（双端 100% 共享实现）**：
  - **主页（HomeScreen）**：猫咪名字与今日专注收拢进温润手账卡片；底部操作栏升级为悬浮磨砂胶囊与肉垫主按钮；顶部猫言升级为半透明悬浮气泡便签；
  - **成就与统计（AchievementScreen）**：今日/本周/累计三段式重构为清晰整齐的手账概览卡；月度热力图从单调小方块重构为“小猫爪印步道（Pawprints Trail）”；明细统计封装进温润小卡；
  - **猫咪日记（DiaryScreen）**：周度灯下信与猫咪日记卡片全面升级为带和纸胶带的手撕便签纸质感；
  - **专注设置（FocusScreen）**：意图与时长标签升级为温润米白底与微光选中态，开始按钮升级为饱满肉垫胶囊。

### 跨平台触觉反馈与拍立得手账分享卡（阶段二 · 2026-10-10）
- **跨平台触觉反馈引擎（`Haptics.kt`）**：
  - `playCatPurrHaptic()`：模拟 40Hz 猫咪打呼噜肉感低频微震。Android 采用多段微脉冲波形（`VibrationEffect.createWaveform` 40ms 微震 + 20ms 间歇，振幅平缓微弱），杜绝廉价工业马达爆震；iOS 采用 `UIImpactFeedbackStyleSoft`；
  - `playSoftTapHaptic()`：软萌轻触按压反馈（Android `VibrationEffect.EFFECT_CLICK` / iOS `UIImpactFeedbackStyleLight`）；
  - **交互触觉挂载**：在主页摸猫咪（`onCatTap`）时触发打呼噜微震；肉垫按压效果（`SquishyModifier`）触发时连带轻微软触。
- **拍立得手账卡高保真离线渲染（`ShareCard.kt`）**：
  - 重构 1080×1350（4:5 IG / 小红书黄金比例）分享图渲染流水线：
  - **拍立得白边相框**：外层燕麦棉纸留白，内层烤奶白超椭圆相框与 2px 极细微描边；
  - **和纸胶带装饰**：在拍立得顶部中央渲染真实质感的和纸胶带；
  - **视窗水彩猫咪**：等比内嵌裁切与柔和内阴影描边；
  - **排版与落款印章**：文楷主句、时间落款，以及底部专属猫爪印章 + `Glim Focus` 品牌微标；
  - **一键分享入口拓展**：除原专注结算页外，在 `DiaryScreen` 猫咪日记条目右侧新增一键分享图标，随时把小猫写下的日记导出为精美拍立得图片直接调起系统分享。

### 反内疚温情中途退出与爆款社媒文案库（阶段三 · 2026-10-10）
- **反内疚专注退出交互（Anti-Guilt Pause & Settle）**：
  - 彻底摒弃传统番茄钟惩罚性、焦虑性的“Focus Failed / 枯死树木”设计；
  - 5 秒长按结束专注时，弹出充满依恋与包容的温情非警告手账弹窗（`FocusPauseDialog`）：
    - 标题：“想要休息一下了吗？🐾”
    - 副标题：“今天到这里也完全没有关系。小憩也是生活的一部分，我随时在这里等你回来，绝不走开。”
    - 双温情操作胶囊：“只是活动下手腕”（平滑继续当前专注）与“今天先到这，抱抱小猫”（安心结算）；
- **核心场景化掉落纸条文案库接入（`DiaryTemplates.kt`）**：
  - **凌晨深夜专注（00:00 - 05:00）**：“窗外的风把树叶吹得沙沙响，全世界好像只剩我们了。你写完了这一行，我也刚好抓到梦里那只蓝色的飞蛾。累了就闭眼，月亮我替你看着。🐾”
  - **清晨破晓专注（05:30 - 08:30）**：“第一缕阳光照在你杯子边缘的时候，我们已经偷偷往前跑了半个小时。今天的风是薄荷味的，伸个懒腰，出发吧。🐾”
  - **长时间深度专注（超 45 分钟 / 破纪录）**：“你保持这个姿势很久了，背挺直一下。我刚刚换了三个睡姿，顺便帮你数了数，秒针走了三千下。你很认真，但水必须去喝一口了。🐾”
  - 中英全语系对齐，自动化单测严格校验无花括号槽位残留。

- **iOS StandBy 待机时钟与横屏极简双栏沉浸布局（`FocusScreen.kt`）**：
  - 接入 `BoxWithConstraints` 动态适配横竖屏模式；
  - 当 iPhone 横置吸附于 MagSafe 充电支架触发 StandBy 待机模式（或 iPad 横屏）时，界面自动无缝自适应为极简左右分栏沉浸态：
    - **左侧**：意图微标 + 霞鹜文楷呼吸微光巨号时间数字 + 模式柔光提示；
    - **中央/全景**：水彩小猫生理呼吸起伏 + 柔光月色背景；
    - **右下侧**：静默退让的 5 秒安全长按道别胶囊；
  - 完美契合 TikTok / YouTube“15 秒 MagSafe 伴学 ASMR”镜头脚本呈现。

### 睁眼命名仪式感、桌面小组件与社媒工业化 SOP（阶段四与阶段五 · 2026-10-10）
- **睁眼时刻与仪式感命名（`EyeOpeningScreen.kt`）**：
  - 接入温润手账卡片 `CozyCard` 与和纸胶带装饰，排版留白与呼吸感全面提升；
  - 接入治愈系诗意文案：“在过去的时光里，周围很安静。这只水彩小猫因为你的专注而第一次睁开双眼。从这一秒起，它不再是代码，而是你的写字搭子。请为它起一个名字吧：”；
  - 命名确认即刻触发 40Hz 肉感低频猫咪打呼噜微震（`playCatPurrHaptic`），完成初次羁绊建立。
- **跨平台桌面小组件深度系统集成（iOS WidgetKit & Android AppWidget）**：
  - **轻量快照跨进程数据桥（`WidgetSnapshot.kt`）**：
    - 在 Compose Multiplatform 中定义 `WidgetSnapshot` 与 `syncWidgetSnapshot()` 跨平台接口；
    - Android 端持久化至 `glim_widget_prefs` 并广播唤起小组件刷新；iOS 端持久化至 AppGroup `group.com.chaozheng.glim` 共享 `UserDefaults`；
    - `FocusSessionManager.settleAndRecord` 结算时自动同步最新今日专注分钟数、猫咪形态、名字、今日手账金句与连续天数；
  - **iOS WidgetKit 原生实现（`iosApp/GlimWidget/GlimWidget.swift`）**：
    - 支持 `.systemSmall`（微光月亮 + 陪伴小猫 + 今日时长）与 `.systemMedium`（长条手账便签风格）；
    - 接入 `.containerBackground(.black, for: .widget)`，原生完美适配 iOS 17 StandBy 待机红黑夜光模式；
  - **Android 桌面微件原生实现（`androidApp`）**：
    - 落地 `GlimAppWidgetProvider`、`glim_app_widget_small.xml`、`glim_app_widget_info.xml` 与超椭圆背景 `widget_background.xml`；
    - 支持一键点击直达主页并保持系统极致省电。
- **社媒短视频工业化 SOP 与爆款脚本库（`docs/05-市场与宣发/社媒短视频工业化SOP与爆款脚本库.md`）**：
  - 整理完成 4 组精确到秒的分镜头脚本库（情绪痛点反差型、MagSafe StandBy 极简伴学 Loop、深夜纸条破防流、睁眼命名仪式感）；
  - 梳理单人工业化制作工作流：B-roll 素材库 4 大机位拍摄指南、ElevenLabs 耳语级温润音色参数预设、CapCut/剪映暖胶片调色预设；
  - 制定 YouTube “Cat & Rain · 1 Hour Cozy Study Session”长尾伴学视频录制与留存策略。

### 后续演进计划（Stage 6+）
- **待办任务 1**：依据用户留存数据，评估在 iOS 端追加 Live Activity 灵动岛实时陪伴进程；
- **待办任务 2**：Android Material You 动态色彩提取与可变色调深化；
- **待办任务 3**：依据 SOP 拍摄首批 3 条 TikTok / 小红书实操视频并监控完播率。



