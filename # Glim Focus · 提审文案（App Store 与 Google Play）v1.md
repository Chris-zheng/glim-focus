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

**十五款水彩皮肤**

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

No nagging, no scores, no red streak-broken alarms. If you walk away mid-session, nothing scolds you — it knows, but it never blames you.

**A small idea about time**

Once you begin, double-tap and the numbers dissolve into a slow, breathing glow. Time still passes; you just stop watching it. To end a session, hold for five seconds — not a punishment, just enough time to change your mind.

**It grows up**

From a kitten curled on the moon, through Cat and Sage, to a Celestial form. Growth is driven only by the hours you actually complete. No shortcuts.

The first time you finish a session, it opens its eyes. That is when you get to give it a name.

**Fifteen watercolour coats**

Some unlock with accumulated hours. Others come from how you focus — the person who works at midnight and the person who rises at dawn will meet different cats.

**What we don't do**

- Your data stays yours. Focus records live only on your own phone, no account required, diary content is never uploaded. The app only reports fully anonymous usage analytics (PostHog, disable anytime in Settings) to help us improve.
- No guilt loops. No broken-streak alarms, no "you let it down."
- No paid shortcuts. Growth and collection are earned with real focused time. This release has no in-app purchases at all.

Available in English and Chinese, following your system language.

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

- [ ] 7 场景 × 中英 × 双端截图（见《商店素材清单 v1》）
- [ ] 隐私政策与用户协议公开 URL（可托管在 glim-app.online）
- [ ] App Store 预览视频（可选）
