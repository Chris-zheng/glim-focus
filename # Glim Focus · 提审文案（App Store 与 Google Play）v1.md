# Glim Focus · 提审文案 v1

面向 App Store 与 Google Play 的上架文案，中英双语。
基于 v1.0 **实际功能**撰写——不描述任何未实现或已关闭的能力
（账号同步、Pro 订阅、声景均为 v1.1+，此处一律不提）。

---

## 一、应用名称

| 平台 | 中文 | 英文 |
| :--- | :--- | :--- |
| App Store（30 字符） | Glim Focus 一只陪你专注的猫 | Glim Focus: A Cat Who Sits With You |
| Google Play（30 字符） | Glim Focus 专注陪伴 | Glim Focus — Focus Companion |

---

## 二、副标题 / 简短描述

**App Store 副标题（30 字符）**
- 中：专注时间，会变成它的成长
- 英：Your focus becomes its growth

**Google Play 简短描述（80 字符）**
- 中：极简专注计时。你每一次完成的专注，都会喂养一只慢慢长大的水彩猫咪。
- 英：A minimal focus timer. Every session you finish feeds a watercolour cat that grows.

---

## 三、完整描述 · 中文

**Glim Focus 是一只住在你手机里的猫。**

你开始专注，它安静地陪着；你完成一次，它就长大一点。

不催促，不打分，不用连续记录的红色警告绑住你。中途走开也不会被责备——它知道，但从不怪你。

**关于时间的一点小设计**

按下开始后，双击屏幕，数字就会消失，只剩一团随呼吸起伏的微光。时间还在走，但你不必再盯着它。想结束时需要按住五秒——这五秒不是惩罚，是给你一个反悔的机会。

**它会长大**

从蜷在月亮上的幼猫，到成猫、灵猫，最后是天界神猫。成长只看你真正完成的专注时长，没有捷径。第一次完成专注时，它会睁开眼睛——那一刻，你可以给它取一个名字。

**十四款水彩皮肤**

橘猫、美短、金吉拉靠累计时长解锁；咖啡大师、晨光、深海守护、时间守望者等则来自你的专注习惯——深夜工作的人和清晨早起的人，会遇见不同的猫。

**我们不做的事**

- 你的数据留在你手里。专注记录只存在你自己的手机里，不需要注册，日记内容永远不上传。应用只上报一份完全匿名的使用统计（PostHog，可随时在设置页关闭），帮助我们改进产品。
- 不用愧疚感留住你。没有连续记录被打断的警告，没有"你让它失望了"。
- 不卖进度。成长与收集只能靠真实的专注时间换取。首个版本没有任何内购。

支持中文与英文，跟随系统语言。

---

## 四、完整描述 · English

**Glim Focus is a cat that lives in your phone.**

You start a session; it quietly stays with you. You finish one; it grows a little.

No nagging, no scores, no red alarm when a streak breaks. If you walk away mid-session, nothing scolds you — it knows, but it never blames you.

**A small idea about time**

Once you begin, double-tap and the numbers dissolve into a slow, breathing glow. Time still passes; you just stop watching it. To end a session, hold for five seconds — not a punishment, just enough time to change your mind.

**It grows up**

From a kitten curled on the moon, through Cat and Sage, to a Celestial form. Growth is driven only by the hours you actually complete. No shortcuts.

The first time you finish a session, it opens its eyes. That is when you get to give it a name.

**Fourteen watercolour coats**

Some unlock with accumulated hours. Others come from how you focus — the person who works at midnight and the person who rises at dawn will meet different cats.

**What we don't do**

- Your data stays yours. Focus records live only on your phone. No account required. Your diary is never uploaded. The app sends nothing but anonymous usage analytics (PostHog — you can switch it off in Settings), which help us improve it.
- No guilt loops. No broken-streak alarms, no "you let it down."
- No paid shortcuts. Growing it and collecting coats take real time spent focusing — nothing else. This release has no in-app purchases at all.

Available in English and Chinese; it follows your system language.

---

## 五、关键词（App Store，100 字符上限，逗号分隔无空格）

中文区
```
专注,番茄钟,计时器,养猫,习惯,自律,冥想,极简,学习,效率,陪伴,时间管理
```

英文区
```
focus,pomodoro,timer,study,habit,cat,pet,minimal,deep work,productivity,mindful,calm
```

> 不堆砌 best/top 类词与竞品名——App Store 会因此拒绝或降权。

---

## 六、分级与合规

| 项 | 填写 |
| :--- | :--- |
| App Store 年龄分级 | 4+ |
| Google Play 内容分级 | Everyone |
| 含广告 | 否 |
| 含内购 | **否**（v1.0 无 IAP） |
| 数据收集 | **匿名分析（可关闭）** |

### Apple 隐私标签

不能填 **Data Not Collected** —— 应用集成了 PostHog 匿名分析。
App Store Connect 的表单对每个类别会连问三题，逐条答案如下：

| 数据类别 | 是否收集 | 关联到用户身份 | 用于追踪 | 用途 |
| :--- | :--- | :--- | :--- | :--- |
| Product Interaction | **是** | **否** | **否** | Analytics |
| Identifiers → Device ID | **是**（PostHog 匿名 id） | **否** | **否** | Analytics |
| 其余全部类别 | 否 | — | — | — |

**「用于追踪（Used for Tracking）」必须选「否」。**
选「是」会强制要求接入 ATT 弹窗（App Tracking Transparency），
而本应用不与第三方数据合并、不做定向广告，如实填「否」即可。

「关联到用户身份」选「否」的依据：无账号体系，事件不携带任何可识别信息。

### Google Play 数据安全表

| 问题 | 回答 |
| :--- | :--- |
| 是否收集或分享用户数据 | 收集**匿名分析**（行为事件，不含内容与身份信息） |
| 数据类型 | 应用使用情况（启动/专注/屏幕事件）；非个人身份信息 |
| 数据是否加密传输 | 是（HTTPS） |
| 数据是否可删除 | 是——关闭"帮助改进 Glim"即停止收集；历史匿名数据与身份无关联 |
| 是否可请求删除数据 | 是——卸载即删除本地数据；设置页提供导出 |

---

## 七、审核备注（Review Notes）

```
This release is offline-first: there is no account system and no in-app
purchase. All focus records, diary and settings are stored locally in the
app sandbox and are removed when the app is uninstalled.

The only network activity is fully anonymous usage analytics (PostHog) for
feature statistics: app launch, screen views, and focus session start/end.
No content (focus topics, diary text) and no personal identifiers are ever
collected, and analytics can be disabled in Settings ("Help improve Glim").
Once disabled, nothing is sent.

Settings > Export lets users take their data out via the system share sheet
(CSV or JSON).

No demo account is required: all functionality is available immediately on
first launch.
```

> 最后一句能显著减少审核往返——审核员最常见的退回理由之一就是找不到登录凭据。

---

## 八、待补

- [x] ~~7 场景 × 中英 × 双端截图~~ iOS 侧已出（2026-09-08，`artwork/store/`，
      iPhone 6.9" 中英各 7 张 + iPad 13" 中英各 4 张，裸图与合成图各一套）；
      Android 侧在 Android 端出
- [x] ~~隐私政策公开 URL~~ `https://glim-app.online/privacy` 已上线
- [x] ~~支持 URL~~ `https://glim-app.online/support`（✅ 2026-09 上线，验证 200）
- [x] ~~Google Play 特色图 1024×500~~ 已出（`artwork/store/compose_play_feature.py`，
      中英各一张，1024×500 完整猫版）
- [ ] App Store 预览视频（可选）

---

## 九、促销文本（App Store，170 字符上限）

> 这一栏**不需要重新审核就能改**，是上架后唯一可以随时调整的文案位。
> 首发先用「初次见面」的口径；之后做活动、上新皮肤都从这里说。

**中文（59/170）**

> 初次见面。它还没长大，也还不认识你——陪它安静地坐几次，它会睁开眼睛，会慢慢长大，会开始在日记里记下你来过的那些下午。

**English（156/170）**

> You two haven't met yet. It hasn't grown up and doesn't know you — sit with it a few times: it opens its eyes, grows, and remembers the afternoons you came.

---

## 十、更新说明 / What's New（首版）

> App Store 上限 4000 字符，Google Play 上限 **500 字符**（以 Play 为准写）。
> 首版没有"更新"可写，所以写的是"这是什么"，并把三条不做的事放在最后 ——
> 无账号/无广告/数据不出设备，这三点是选择 Glim 的实际理由。

**中文（78/500）**

```
初次见面。

一只住在手机里的水彩猫，陪你专注。你每完成一次专注，它就长大一点；十四款皮肤，等你慢慢收集。

没有账号，没有广告，数据只留在你自己的设备上。
```

**English（241/500）**

```
First release.

A watercolour cat that lives in your phone and sits with you while you focus. Every session you finish helps it grow, and there are fourteen coats to collect along the way.

No account, no ads. Your data stays on your device.
```

---

## 十一、URL 栏位

| 栏位 | 值 | 平台 | 必填 |
| :--- | :--- | :--- | :--- |
| 支持 URL（Support URL） | `https://glim-app.online/support` | App Store | ✅ |
| 隐私政策 URL | `https://glim-app.online/privacy` | 双端 | ✅ |
| 营销 URL（Marketing URL） | `https://glim-app.online` | App Store | 可选 |
| 支持邮箱 | `hello@glim-app.online` | Google Play | ✅ |

支持页含联系方式、回复时限（2 个工作日）与 6 条常见问题。
其中「换手机能不能带走记录」如实写了**目前没有跨设备同步**、
导出文件不能导回 —— 审核和用户都会试这条路，不如自己先说清楚。

---

## 十二、变现边界（2026-09-09 拍板）

商店描述里那句 **「不卖进度。成长与收集只能靠真实的专注时间换取。」**
是**永久承诺**，不随版本失效。后半句「首个版本没有任何内购」才是留门的那句。

原本预留的两款 Pro 皮肤（圣羽天使 `unlock_pro`、涅槃凤凰 `unlock_pro_all`）
与这句承诺直接冲突 —— 卖皮肤就是卖收集。已于本日改为可赚取：

| 皮肤 | 新条件 |
| :--- | :--- |
| 圣羽天使 | 累计专注 200 小时 |
| 涅槃凤凰 | 集齐其余全部皮肤 |

### 将来可以卖什么

判据一句话：**用户花钱买到的东西，不能是本来要靠专注时间换的东西。**

| 可以 | 理由 |
| :--- | :--- |
| 跨设备同步 | 有真实且持续的服务器成本 —— 这是订阅制唯一站得住的理由 |
| 云备份与恢复 | 同上 |
| 小组件 / 灵动岛 | 便利性，不影响成长与收集 |
| 声景 | 氛围内容，不解锁任何进度 |

| 不可以 | 理由 |
| :--- | :--- |
| 付费解锁皮肤 | 直接违反承诺 |
| 加速成长 / 买经验 | 同上 |
| 付费跳过解锁条件 | 同上 |

### 数量口径

目录 14 款（含缅因猫本体），全部可赚取，**用户可见 14 款**。
文案与代码必须一致 —— 已加测试 `皮肤数量与商店文案口径一致` 钉住。

---

## 十三、按《市场策略 v1》需要在 App Store 作出的改动

> 2026-09-11 提出。**提交前逐条勾掉**；每条都标了「为什么」，不同意就别改。
> 依据见《Glim Focus · 市场策略 v1》。

### A. 必改（影响转化，成本低）

| # | 栏位 | 现在 | 改为 | 为什么 |
| :--- | :--- | :--- | :--- | :--- |
| A-1 | 副标题（中，30 字符） | 专注时间，会变成它的成长 | **每次专注后，它写下一句** | 现文案 = Forest 的机制，在它最强处正面对抗；新文案指向唯一抄不走的东西 |
| A-2 | 副标题（EN，30 字符） | Your focus becomes its growth | **It writes down your afternoons** | 同上（29 字符，需在后台复核计数） |
| A-3 | **截图 #1** | 首页（一只猫） | **「它记得」那一屏**（信 + 日记） | 截图 #1 是转化率影响最大的单一元素；现在那张放竞品旁边看不出区别 |
| A-4 | 截图顺序 | 首页 / 专注 / 结算 / 它记得 / 成就 / 图鉴 / 设置 | **它记得 / 首页 / 专注 / 图鉴 / 成就 / 结算 / 设置** | 把差异化前置，把「和别人一样」的后置 |
| A-5 | 关键词（100 字符） | 全头部词 | 见 B 节 | 头部词下排几百名 = 零曝光 |

### B. 关键词重配

**中文**（现：专注,番茄钟,计时器,养猫,习惯,自律,冥想,极简,学习,效率,陪伴,时间管理）

```
专注,番茄钟,不打卡,无压力,专注日记,猫咪陪伴,温柔,静心,自律,学习,效率,陪伴
```

**英文**（现：focus,pomodoro,timer,study,habit,cat,pet,minimal,deep work,productivity,mindful,calm）

```
focus,pomodoro,gentle,no streak,cat diary,companion,calm,quiet,study,habit,mindful,pet
```

保留少量头部词做基础覆盖，主力押长尾。逗号后**不加空格**（空格占字符）。

### C. 描述结构调整

| # | 改动 | 为什么 |
| :--- | :--- | :--- |
| C-1 | 把「它会写下关于你的事」从第四段提到**第一段**，开头直接给日记原句 | 现在开头是「一只住在手机里的猫」，和竞品同构 |
| C-2 | 「不用愧疚感」从「我们不做的事」里抽出来，单独成段，**正面陈述** | 现在是防守姿态；它该是进攻卖点，且是媒体愿意写的故事 |
| C-3 | 「无内购」保留在「我们不做的事」 | 它是留存理由不是拉新理由，不该占开头位置 |

### D. 促销文本（170 字符，改动不需重审）

首发后一周若无起色，可换成日记原句 + 一句说明，作为最低成本的 A/B 试验位。

### E. 提交时顺带做的

| # | 动作 |
| :--- | :--- |
| E-1 | App Store Connect → 营销 → **提报编辑推荐**（成本只有填表时间，水彩美术是编辑偏好类型） |
| E-2 | 确认「App 隐私」问卷里**「用于追踪」选否** |
| E-3 | 首发后第 3 天看一次转化率（曝光 → 下载），若 <2% 优先换截图 #1 而不是换关键词 |

### F. 不要做

| | 为什么 |
| :--- | :--- |
| 堆砌 best / top / 竞品名 | App Store 会拒或降权 |
| 买评分 | 封号风险，且与产品立场相悖 |
| 上架时就冲榜投放 | 没有留存基线，投放等于烧钱买不会留下的人 |
