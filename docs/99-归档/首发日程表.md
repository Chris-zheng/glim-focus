# Glim Focus · 首发日程表 v1

> 2026-09-12 · 配套《首发宣发执行包 v1》（文案）与《上架前最终审查 v1》（就绪度）。
> 本文只回答一件事：**从现在到上线，哪一天做什么，几点做。**
>
> 文案不在这里重复。本文只补它缺的三样：
> 日程、D0 的小时级流程、以及**上线通知邮件**（官网承诺了却还没人写）。
>
> ⚠️ **2026-09-13 起，所有文案（含 §四 上线通知邮件）以《最终宣发文案 v1》为准**，
> 本文与宣发包里引用的文案小节号一律改查该文 §三。§四 的邮件原稿有两处已修正，不要从这里复制。

---

## 〇、先说清楚：D0 不是你挑的

**倒排日程的起点不是日历上的某一天，是「iOS 审核通过、进入 Pending Developer Release」那一刻。**

反过来做——先定 D0 再等审核——是这类首发最常见的翻车方式：
宣发都排好了，审核多要了两天，于是要么带着没上架的链接发帖，要么全盘顺延而渠道位置已经占掉了。

所以本文的日程**全部相对 D0**，而 D0 由这个条件定义：

> **D0 = iOS 审核已通过并处于「手动发布」待放状态，且 Play 已在 Production 100% 放量之后的第一个合适日子。**

「合适日子」的含义见 §二。

### 三个前置，缺一件就不要开始倒排

| # | 前置 | 当前状态 |
| :-- | :--- | :--- |
| P-1 | Apple 开发者账号公司迁移**完成** | ✅ **2026-09-13 已完成**，Team ID 不变（`7APT78R6A9`） |
| P-2 | TestFlight 上跑通一轮（真机装、完成一次专注、看到日记） | ⏳ **可以开始**：iOS build 5。⚠️ 须**先合并 #23**（倒计时到点不结算的修复）再归档 |
| P-3 | Play 已在 Internal testing 且验过 | ✅ 已开始 |

> 目标窗口：**2026-11 中旬**。但**不要为了赶这个窗口压缩审核缓冲**——
> 窗口是自己定的，审核时间不是。

---

## 一、两端的发布机制不一样，这决定了日程形状

这是排期时最容易忽略、代价又最直接的一件事：

| | iOS | Google Play |
| :--- | :--- | :--- |
| 审核时长 | 通常 24–48h，偶尔更久 | Internal 几乎即时；Production 首次审核可能数天 |
| 放出方式 | 审核通过后可选**手动发布**，你控制到分钟 | Promote to Production 后**逐步生效，要数小时** |
| 回滚 | 不能撤回已发布版本，只能提新版 | 可以停掉 rollout |

**结论：两端不能同一时刻点「发布」。**

- **Play 必须提前**：D-1 就 Promote 到 Production 并设 **100% rollout**，留一整夜给它生效
- **iOS 压到最后**：审核通过后**不要选自动发布**，压到 D0 你自己挑的那一分钟手动放

否则必然出现这两种之一：小红书发出去了而 iOS 还没亮，或者 Play 刚点完还在灰度、一半人搜不到。

> ⚠️ Play 的 Production **首次**提交可能触发一次完整审核（不是 Internal 那种秒过）。
> 这意味着 D-1 点 Promote 可能来不及。**D-4 就要点**，让审核跑在前面，
> 通过后它会停在「已审核待发布」，再由你控制放量时间。

---

## 二、倒排日程（D-14 → D+30）

### 准备期

| 时间 | 事项 | 负责 | 依赖 |
| :--- | :--- | :--- | :--- |
| **D-14** | Archive → 上传 TestFlight（迁移已完成、Team ID 不变，**无需改 `TEAM_ID`**；构建号见《iOS 首发提审操作手册》§四 分配表） | Mac | P-1 ✅ |
| D-14 | 真机验一轮：装、完成一次专注、看到日记、分享出图、iPad 布局 | 你 | — |
| **D-12** | **提交 App Store 审核**，勾**手动发布** | 你 | 上一条通过 |
| D-12 | Play：Internal → **Promote 到 Production**，但**暂不放量**（或设 1%） | 你 | — |
| D-10 | 攒人名单：20–30 位真人（强关系 + 测试者 + 订阅者），一个个私聊约好 | 你 | — |
| D-10 | 少数派投稿寄出（媒体有排期，越早越好） | 你 | 宣发包 §4.5 |
| **D-7** | 提报 App Store 编辑推荐（Nominate for Featuring） | 你 | 审核已提交 |
| D-7 | 商店页最后检查：首图、名称、关键词、描述、隐私答案两端一致 | 你 | — |
| D-5 | 写好 PH 页草稿与 Maker's comment；准备 5 张图 | 你 | 宣发包 §4.3 |
| D-5 | 写好小红书首帖，配图 3 张（分享卡 / 日记页 / 首页猫） | 你 | 宣发包 §4.1 |
| **D-4** | **确认 iOS 已过审**，状态为 Pending Developer Release | 你 | — |
| D-4 | Play Production **放量到 100%** | 你 | — |
| D-3 | 导出订阅名单：`python web/tools/export_subscribers.py --csv ~/subs.csv` | 你 | — |
| D-3 | 写好上线通知邮件（中英两版，见 §四） | 你 | — |
| **D-1** | 复测 Play 商店页**真的能搜到、能装** | 你 | — |
| D-1 | 官网：`LIVE` 翻 true 之前先把下载区标题文案改掉（见 §五） | Mac | — |
| D-1 | 四个 URL 再点一遍：`/`、`/privacy`、`/support`、`/words` | 你 | — |
| D-1 | 早点睡。D0 是长的一天 | 你 | — |

### D0（小时级见 §三）

| 时间 | 事项 |
| :--- | :--- |
| D0 | iOS 手动发布 → 官网翻 `LIVE` → PH 上线 → 小红书首帖 → 私信 → 邮件通知 |

### 首发后

| 时间 | 事项 | 判据 / 说明 |
| :--- | :--- | :--- |
| **D+1** | Reddit 第一帖：`r/productivity` | 宣发包 §4.4。**先读版规** |
| D+1 | 回完 PH 昨天所有评论（漏回的补上） | — |
| **D+2** | Reddit 第二帖：`r/getdisciplined`（**不同文字**） | 跨版复制会被判 spam |
| D+3 | 看商店转化率 | < 2% → **换首图**，不要先动关键词 |
| D+3 | 看 `share_opened` / `share_failed`（Android 数据） | `share_failed` > 0 → 查 bug |
| **D+5** | 小红书第二条：「它写过的话」合集 | 宣发包 §4.2，用 `/words` 截图 |
| D+7 | Reddit 第三帖：`r/digitalminimalism` 或 `r/iosapps`（`[DEV]` 标） | — |
| **D+7** | 看 7 日留存（Android 单端） | < 15% → 停推广改体验；> 25% → 才值得投钱 |
| D+10 | 小红书第三条：「为什么我不做断签提醒」 | **不带下载引导**，见宣发包 §4.2 |
| **D+14** | 复盘三个数字，定 v1.1 优先级 | 《市场策略 v2》§八 |
| D+21 | 看首批评价，逐条回（商店评价可以回复） | — |
| **D+30** | 决定要不要做 Widget / Live Activity（D-1 项） | 取决于 D+7 留存 |

---

## 三、D0 当天（小时级，北京时间）

**锚点是 Product Hunt：它的一天从美西 00:01 开始，全天榜单按这个时刻计。**

| 发布月份 | 美西时区 | PH 00:01 对应北京时间 |
| :--- | :--- | :--- |
| 11 月中旬（目标窗口） | **PST**（UTC-8） | **16:01** |
| 3 月中 ~ 11 月初 | PDT（UTC-7） | 15:01 |

> 2026 年美国夏令时在 **11 月 1 日**结束。按目标窗口算，**PH 上线 = 北京时间 16:01**。

### 时间轴

| 北京时间 | 动作 | 为什么是这个点 |
| :--- | :--- | :--- |
| **09:00** | iOS 在 App Store Connect 点**发布**（手动放） | 生效要 0.5–2 小时，留足缓冲；也让你在白天处理意外 |
| 10:00 | 复测：App Store 能搜到、`/dl/ios` 跳得对 | 没亮就**别往下走**，宁可整体推一天 |
| 10:15 | 官网：`web/worker/index.js` 的 `LIVE` 两项翻 `true` → `npx wrangler deploy` | 二维码与 `/dl` 从这一刻起真正指向商店 |
| 10:30 | 复测 `/dl`、`/dl/ios`、`/dl/android`，以及两个二维码 | §五 有清单 |
| **11:00** | **发上线通知邮件**（中英分开发，BCC） | 订阅者是最早答应等你的人，应该最先知道 |
| 11:30 | 私信第一批（10 人左右，强关系） | 分批发，别一次性轰完 |
| **16:01** | **Product Hunt 上线**，立刻发 Maker's first comment | PH 一天的起点 |
| 16:01–24:00 | **守着 PH 回评论**，当天回完 | 这是 PH 排名与转化的关键，比任何其他动作都重要 |
| **20:00** | **小红书首帖** | 小红书晚间是流量高峰；也正好在 PH 开局之后 |
| 21:00 | 私信第二批（其余人） | 晚上发，第二天早上他们会看到 |
| 22:00 | 看一眼两个后台有没有崩溃报告 | 首日崩溃要立刻知道 |

> **不要在 D0 投任何广告。** 没有留存基线，投放等于买不会留下的人。

### D0 的三个「就地止损」点

| 触发 | 动作 |
| :--- | :--- |
| 10:00 时 App Store 还没亮 | **整体推迟一天**，PH 也改期。别发一个点不开的链接 |
| 发现会崩溃 / 数据丢失级 bug | Play 立刻停 rollout；iOS 不能撤，直接准备 1.0.1 并在商店页促销文本里说明 |
| PH 评论区出现事实性质疑（比如「这不就是 Forest」） | **认真回，不辩论**。说清楚不同在哪：没有惩罚、日记是观察不是统计 |

---

## 四、上线通知邮件（**新增，此前没有**）

> ⚠️ **官网写着「留个邮箱，上线那天我们通知你一次」——这是一句承诺，
> 但此前既没有把名单读出来的办法，也没有写过这封信。**
> 名单存在 Cloudflare KV（`SUBSCRIBERS`），当前 4 位，宣发开始后会涨。

**导出**：

```bash
python web/tools/export_subscribers.py --csv ~/glim-subs.csv
```

脚本按语言分组打印 BCC 用的地址串。**中英两版分开发**，不要混在一封里。
名单是用户数据，CSV 不要提交进 git。

**怎么发**：名单在两三百人以内，用你自己的邮箱 BCC 发即可，不必上 ESP。
超过之后再考虑，届时注意退订链接与发信域名信誉。

### 中文版

**主题**：`它上线了 🐾`

```
你好，

你之前在 glim-app.online 留了邮箱，说想在 Glim 上线的时候知道一声。
就是今天。

App Store 搜「Glim Focus」，或者直接点：
https://glim-app.online/dl

它是一个不会因为你没坚持而惩罚你的专注 app。没有连续记录，
断几天也不会有人跟你说它失望了。每次专注结束，猫会写下一句
它注意到的事 ——「你起身时碰了一下杯子，我听见了。」

免费，没有广告。猫的成长和皮肤只能靠真实的专注时间换，永远买不到。

安卓：海外的 Google Play 可以装了，中国大陆暂时还不行 ——
国内应用市场要另外备案，我先把 iOS 做好。等能装了我再告诉你一次。

说到做到：这封信只发这一次，不会变成周报。

如果你用了，随便回一句真实感受给我就行，好的坏的都要。

—— Glim 的开发者
```

### 英文版

**主题**：`Glim is out 🐾`

```
Hi,

You left your email at glim-app.online and asked to hear when Glim
went live. It's today.

Search "Glim Focus" on the App Store, or just tap:
https://glim-app.online/dl

It's a focus timer that never punishes you for missing a day. No streaks
to break, nothing telling you it's disappointed. After each session the
cat writes down one thing it noticed — "You knocked your cup when you
stood up. I heard it."

Free, no ads. The cat's growth and its skins can only be earned with real
focus time — they're never for sale.

As promised: this is the only email you'll get. It isn't turning into a
newsletter.

If you try it, I'd genuinely like one honest line back — good or bad.

— the developer of Glim
```

> 两版内容**有意不同**：中文版多一段安卓说明（读者主要在大陆，这条对他们才成立），
> 英文版没有（海外安卓能正常装，写了反而制造困惑）。
> 这正是《英文文案规范》R-06 说的「英文不必复述中文」。

---

## 五、D0 的官网切换清单

**2026-09-12 起，这一节只剩一步**：翻 `LIVE`，然后部署。
页面文案不再需要手改 —— 首屏状态行、下载区标题与说明、结尾 CTA、两张商店卡的文案，
都各放了「未上线 / 已上线」两套，由 `/api/status`（读同一个 `LIVE`）决定显示哪一套；
已上架那一端的按钮还会自动从自家的 `/dl` 换成**真实商店地址**。

| # | 改什么 | 文件 |
| :-- | :--- | :--- |
| 1 | `LIVE = { ios: false, android: false }` → 该端的项改 `true` | `web/worker/index.js` |
| 2 | `npx wrangler deploy` | — |

> **支持只翻一端**：`LIVE.ios = true` 而 `LIVE.android` 仍为 `false` 是正常用法 ——
> iOS 卡显示「立即下载」并直指 App Store，安卓卡仍写「即将上线」。
> 首屏与下载区标题用的是**平台中立**措辞（「已经可以下载了」），所以单端上线也不会说错。

**改完复测**（不要只测一条）：

```bash
curl -sI -A "iPhone" https://glim-app.online/dl        # → App Store
curl -sI -A "Android" https://glim-app.online/dl       # → Play
curl -sI https://glim-app.online/dl/ios                # → App Store
curl -s  https://glim-app.online/api/status            # → {"ios":true,"android":true}
curl -sI https://glim-app.online/words                 # → 200
curl -sI https://www.glim-app.online/words             # → 301
```

最后**在浏览器里扫一眼首页**：首屏状态行、下载区标题、两张商店卡应已变成上线后的说法。
这一步 curl 替代不了 —— 状态是页面脚本读 `/api/status` 之后套用的。

> ~~大陆安卓那条（`CF-IPCountry: CN`）在本机测不出来……~~
> **2026-09-13 核对：该分支已不存在。** 邮箱订阅下线后，`web/worker/index.js` 的 `/dl` 只按 User-Agent 分流、**不按地区区分**，
> 大陆安卓用户会被送到 Google Play（未上架时回官网）。D0 复测以上面 6 条 curl 为准。

---

## 六、判据与止损（首月）

| 指标 | 从哪看 | 判据 → 动作 |
| :--- | :--- | :--- |
| 商店转化率（曝光→下载） | 两个后台 | **首月最可靠的数，两端都有**。< 2% → 换首图，不要先动关键词 |
| 分享率 `share_opened ÷ focus_complete` | PostHog（**仅 Android**） | < 1% → 回路是断的，先做日记单条分享 |
| `share_failed` | PostHog（仅 Android） | > 0 → 按 `surface` 定位出图 bug |
| 7 日留存 | PostHog（仅 Android） | < 15% → 停推广改体验；> 25% → 才值得投钱 / 做 Widget |

> ⚠️ 后三个数**只有 Android**（iOS 分析首发走 B 方案，见最终审查 §六-1）。
> 读数时记住 Glim 的调性在 iOS 用户里大概率更吃得开，
> **拿 Android 的留存代表全体会低估真实表现**，别据此过早停掉推广。

---

## 七、红线（照抄宣发包 §五，这里只强调三条最容易破的）

1. **不买评、不互评、不刷量。** 与「不惩罚、不操控」的立场直接冲突，且封号。
2. **只说「不卖进度，永远买不到」，不要说「没有内购」**——v1.1 有 Pro，会打脸。
3. **小红书每一处下载引导都要写明平台**（A-10）。
   不要说「安卓版已上线」——海外确实上线了，但大陆读者读到的是「我能装」。
   **事实无误，理解有误，效果等同误导。**

---

## 八、一句话

> D0 由 Apple 的审核给，不由你的日历给。
> 把 Play 提前、把 iOS 压后、把 PH 当锚点，其余按小时表走。
> 唯一不能省的一件事：**PH 上线当天把评论回完。**
