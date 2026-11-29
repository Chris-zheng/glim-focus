# Bug 台账

> 从 git 历史与 PR 归纳。**记这份的目的不是记账，是不要再踩第二次** —— 每条都带「教训」。
> 新 bug 修完后在此追加一行；重新发版的流程见《Bug 修复后双端更新速查》。

## 教训汇总（按重复出现的次数排序）

| # | 教训 | 代价 |
| :-- | :--- | :--- |
| 1 | **只在一端暴露的错误，必须靠双端 CI 拦**（缺 import、缺 opt-in、ObjC 选择器参数名、Room KMP 签名） | 2026-08-28 一次性发现 5 个；2026-09-17 又栽两次 |
| 2 | **Kotlin/Native 的 ObjC 互操作不能凭印象写**：可变参数不桥接 Kotlin 对象、`CValue` 需 opt-in、命名参数取参数名而非选择器片段 | 进专注页即崩溃（用户实际遇到） |
| 3 | **产品规则改了，依赖它的判定要一起改**，否则会出现「语义正确但口径错」的 bug | 结算/节拍口径修了两轮 |
| 4 | **商店后台的问卷与元数据要逐项对照实际功能**，不能凭印象勾 | iOS 首次提审被拒（2.3.6） |
| 5 | **版本号/构建号先占号再构建**，表与后台对不上必然撞号 | Android code 撞号、iOS build 5/6 错位 |
| 6 | **状态落盘的顺序决定丢不丢数据**：先落库后清记录，永远不要反过来 | 冷启动补录险些丢整段专注 |
| 7 | **「这次发生了什么」不能靠 UI 里「记下的旧值 vs 现在的值」比大小**：旧值在首帧可能还没加载（Flow 首份数据是异步的），比较永远成立 | 每次结算都弹「它长大了」（2026-11-29 内测） |
| 8 | **按条件挑机器时，步骤门控必须与挑机器用同一个条件**：只写一半，就会在"省钱的机器"上执行只有另一台机器才有的命令 | `ios-build` 在纯文档改动后必红（2026-11-29，第三次） |

## v1.1 内测（2026-11-29）

| 日期 | 症状 | 根因 | 修复 | 教训 |
| :--- | :--- | :--- | :--- | :--- |
| 11-29 | **每次**专注结束都先弹全屏「它长大了 · 现在是成猫」，把结算页整个盖住 | 专注页记下「开表时的形态档位」（初值 1），结算时与「现在的档位」比大小。首页一键开始 / 首次引导 / D2「和上次一样」在**首帧**就开表，而猫的档位来自 Room 的 Flow（`collectAsState(initial = null)`），那一刻猫还是 null，记下的值恒为 1 —— 猫过了成猫档后每次都是 `3 > 1`。同一条缝隙还让结算场景与过渡图取到**上一档**的猫图 | 判定搬进 `FocusSessionManager`（before / after 完成分钟数都在手上），抽成纯函数 `GrowthAdvance.advanced()` 只看有没有跨 90 / 600 / 1800；`FocusResult` 增 `formAdvanced` / `formLevel`，UI 不再自己比。`GrowthAdvanceTest` 9 例 + 走查清单 §3.7 | #7 |

## 无障碍（2026-10-03 实测）

| 日期 | 症状 | 根因 / 现状 | 处理 |
| :--- | :--- | :--- | :--- |
| 10-03 | **无障碍字号下首页按钮文字被截断**：`accessibility-extra-extra-extra-large` 档位下「Start Focus」只显示「Start」，「Kitten · Maine Coon」顶到屏幕右缘 | 按钮宽度固定、文字单行不缩放。常规最大档（`extra-extra-extra-large`）正常 | 待修（建议 v1.1）：按钮文字允许换行或自动缩放。**修完才能在提名里把无障碍写满** |
| 10-03 | **减弱动态效果（Reduce Motion）完全不支持** | 代码零处读取该设置；`FocusScreen` 有 8 处动画 API，呼吸与淡入淡出照常运行 | 待做（v1.1+）：读取系统设置，开启时跳过呼吸与淡入淡出 |
| 10-03 | VoiceOver 朗读**未在运行时验证** | 代码层面：图标按钮有 `contentDescription`，图标+文字控件由文字承载，猫插画按装饰处理。但工具的无障碍树功能不可用，没真机验 | 真机开 VoiceOver 走一遍主链路；验过再写进提名 |

> 验证方法：`xcrun simctl ui <device> content_size <档位>` 可直接切字号档位，重启应用即可对比截图。
> Reduce Motion 模拟器没有开关，但代码层面已足以判定。

## v1.0 提审前（2026-09-13 → 09-18）

| 日期 | 症状 | 根因 | 修复 | 教训 |
| :--- | :--- | :--- | :--- | :--- |
| 09-18 | App Store 审核被拒（Guideline 2.3.6） | 年龄分级问卷勾了 In-App Controls / Parental Controls，而 app 并无此功能。代码里的 `adult` 指**猫咪成年**（`SkinCatalog.canUnlockSkins`），与年龄验证无关 | 纯元数据：问卷改 None，同一构建重新提交 | #4 |
| 09-17 | 进专注页即崩溃 `EXC_BAD_ACCESS`（模拟器实测，崩溃地址 `0x65736c617e` = "false" 的 ASCII） | `NSLog("...%@", locked.toString())` —— Kotlin/Native 不把可变参数里的 Kotlin String 桥接成 NSString，字符串字节被当对象指针解引用 | 抽 `lockLog()`：消息在 Kotlin 拼好、`%` 转义后作格式串，不传可变参数；新增 `ScreenLockIosTest` 回归 | #2 |
| 09-17 | CI 的 `compileKotlinIosSimulatorArm64` 失败 | ① `UNCalendarNotificationTrigger` 命名参数应为 `dateComponents`（ObjC 选择器取参数名）；② `top.view.bounds` 是 `CValue<CGRect>`，文件只 import 了 `ExperimentalForeignApi` 没真正 opt-in | 改参数名 + 补 `@file:OptIn` | #1 #2 |
| 09-17 | 专注页静置淡出后单击，倒计时被切成正计时 → 那次专注永远到不了点 | 按下即唤醒 UI，但抬手无条件 `toggleMode()`，「唤醒」必然顺带切模式 | 抽纯函数 `tapOutcome()`：隐去/微光下单击只唤回；双击语义逐字不变。`FocusTapGestureTest` 断言 6 种组合 | 手势耦合逻辑改错不会有编译错误，必须用纯函数 + 穷举单测钉住 |
| 09-17 | 长按提前结束被记为 `completed` | `settleReason` 字面语义与真实语义不符，只看字符串的地方全部误判（`BeatEngine.completedSeconds` 已踩） | 新增 `ended_early`，判定收进 `SettleRules` | #3 |
| 09-17 | 杀后台丢失整段专注 | 会话只在结算时落库，进程被系统杀掉即全丢 | `ActiveSessionStore` 落盘 + `SessionRecovery` 纯函数判定补录；**切走一律按中断**，堵住「起 90 分钟然后切走让系统杀进程」白拿时长的漏洞 | #6 |
| 09-17 | 冷启动补录顺序有丢数据窗口 | 先 `clear()` 再补录，两步之间再次被杀就永久丢失 | 改为先落库、成功后 `clearIfMatches()`；重复由 `countByStartedAt` 挡 | #6 |
| 09-14 | 第七天说「它给你写了第一封信」，日记里却是空的 | 信按自然周生成，周一开始用的人第七天正好是同一周周日，那一刻还没有信 | `ensureFirstLetter()`：补上周 → 本周有记录则提前写本周 | #3 |
| 09-14 | D2 回声用计划时长而非实际时长；一键复刻出现设置页没有的时长 | 口径与可选时长未收口 | 统一到 `FocusDurations`（`SELECTABLE_DURATION_MINUTES` / `isSelectableDuration` / `isCompletedSession`） | #3 |
| 09-13 | **倒计时自然到点不结算**（#21 引入的回归） | 到点回调、长按、回前台判定竞争结算权 | `claimSettlement()`：结算权由计时器发放且仅一次 | 改「离开/结算」这类多路径汇聚的逻辑，必须显式定义谁有权结算 |

## 更早（v0.3 → v1.0 首发准备）

| 日期 | 症状 | 根因 / 修复 |
| :--- | :--- | :--- |
| 09-14 | `check_aab_version.py` 在 Windows 输出中文即崩溃 | 控制台编码；脚本改为显式 UTF-8 |
| 09-12 | `www` 的 301 只对不存在的路径生效 | Worker 必须跑在静态资源之前 |
| 09-12 | `/words` 页面中英错位（第 4 条起） | 中英配对索引错位，部署前发现并修 |
| 09-11 | 评分引导在非 Play 渠道也弹 | 加「安装来源必须是 Play」闸门 |
| 09-11 | 商店截图写「十五款皮肤」，实际 14 款 | 合成脚本 × 中英双语同步改 |
| 09-08 | 天界神猫形态掉回幼猫图 | 形态与图资源映射错误 |
| 09-08 | iPad 上整幅界面被拉伸 | 控件层限宽 |
| 08-28 | 一次性暴露 5 类「只在一端出现」的问题 | gradlew 可执行位、AGP 要 JDK 25、Room KMP 缺 `@ConstructedBy`、K/N 缺 opt-in、ObjC 类属性未显式导入 → 促成双端 CI |

## CI / 工程链路

| 日期 | 症状 | 根因 / 修复 |
| :--- | :--- | :--- |
| 11-29 | **只有文档的改动合进 main 后 `ios-build` 必红**：日志里 `xcodebuild: command not found`（exit 127），而 PR 阶段同样的树是绿的 | `ios` job 按 `changes.outputs.code` 挑机器：有代码 → 自托管 `glim-mac`，纯文档 → `ubuntu-latest`（省 10 倍计费）。job 里**每一步**都写了 `if: needs.changes.outputs.code == 'true'`，唯独最后那步「Build iOS app」只写了 `github.event_name == 'push' && ref == main` —— 于是纯文档改动跑在 ubuntu 上时，跳过通知打完之后它照跑，`xcodebuild` 不存在。PR 阶段因为 event 不是 `push` 而侥幸跳过，所以只在「文档 PR 合并后」暴露：10-11 `9ed8fb2`、11-29 `0cc83aa` / `4a4e4df`，三次。修：补上 `code == 'true'`，并在该步上方写清"本 job 每一步都必须带这个门" |
| 09-17 | android job 稳定失败，发生在任何 gradle 步骤之前 | `setup-android` 默认装的 `tools` 包已被 Google 下架 → 显式 `packages: 'platform-tools'` |
| 09-15 | Xcode Cloud `PhaseScriptExecution failed` | 镜像无 JDK，`./gradlew` 起不来 → 新增 `iosApp/ci_scripts/ci_post_clone.sh` 装 Temurin 并校验 SHA-256 |
| 09-15 | 归档报「Signing requires a development team」 | 在 Signing & Capabilities 里动过 Team，Xcode 把 `DEVELOPMENT_TEAM` 写成空串覆盖了 xcconfig → 恢复 `${TEAM_ID}`，**永远不要在该页面改 Team** |
| 09-15 | 「No Account for Team」/ 无描述文件 | 开发者账号从个人迁到公司（Team ID 不变但主体变了），Xcode 登录里暂时看不到该团队 → 重新登录后自动创建证书与描述文件 |
| 09-14~17 | CI 全部 job 秒失败、日志为空 | **不是代码问题**：Actions 付款失败 / 消费上限。注意账单 API 此时返回 $0.00，极易误判 |
