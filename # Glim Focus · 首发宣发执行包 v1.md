# Glim Focus · 首发宣发执行包 v1

> 2026-09-11 · 配套《市场策略 v2》§七，把「做什么」落成「发什么、发在哪、怎么说」。
> 所有文案**可以直接复制**。改的时候只改语气，不要改事实（尤其别承诺未实现的功能）。

> ⚠️ **2026-09-13 起，本文 §一、§二纪律、§四 的文案已被《最终宣发文案 v1》取代，不再更新。**
> 本文保留作决策记录。复制文案请去《最终宣发文案 v1》——这里的几处原句与事实已被证实有误
> （英文招牌句与 app 不一致、Reddit 正文出现竞品名、编辑推荐「原创水彩」「98 句」等，详见该文 §一）。

---

## 一、叙事主线（所有渠道统一）

> **我做了一个不会因为你没坚持而惩罚你的专注 app，它只是记得你来过。**

三条支撑（按渠道取用）：

1. **它会写下关于你的事** ——「你起身时碰了一下杯子，我听见了。」不是数据摘要，是观察。
2. **它不惩罚你** —— 没有断签警告，没有「你让它失望了」。这条对手抄不了：Forest 的树会枯。
3. **它不卖进度** —— 成长与收集只能靠真实专注时间换取，永远不能买。（**说这句，不要说「没有内购」**，v1.1 有 Pro。）

---

## 二、大陆区 —— **已决（2026-09-12）：可以上架，但只有一半**

**结论：小红书是主战场，下载引导照发 —— 但只引导 iOS。**

| 用户在哪 | 能不能装 | 原因 |
| :--- | :--- | :--- |
| 海外 / 港澳台 iOS + Android | ✅ | App Store 对应区 + Google Play |
| **大陆 iOS** | ✅ **已确认可上架** | 备案问题已解决 |
| **大陆 Android** | ❌ **仍然不行** | Google Play 在大陆不可用。要触达只能上国内应用市场（华为/小米/OPPO/vivo/应用宝），另需软著 + 应用备案 |

原来的 A/B 二选一作废了 —— 那道题问的是「大陆区能不能上」，答案是能。
**但它把 iOS 和 Android 当成了一件事，而现在这两端的答案分叉了。**

**已决（A-10）：走方案 ① —— 首发聚焦「大陆 iOS + 海外双端」，国内安卓渠道不做。**
国内五个市场各自一套素材、一套审核、一套版本号纪律，会把首发推迟数周，
而收益要等所有渠道都过审才兑现。大陆安卓用户是**算过代价之后明确放弃的人群**。

| 方案 | 做法 | 代价 |
| :--- | :--- | :--- |
| **① 首发只引导 iOS** ✅ **已选** | 文案写明「先上 iOS，安卓在路上」 | 首发少一半大陆量，但**不会让人白点一趟** |
| ② 同时上国内安卓渠道 | 软著 + 应用备案 + 5 个市场各自审核 | 首发推迟数周，每个渠道一套素材与版本号纪律 |
| ③ 不说明，硬发 | — | **不要**。安卓用户找不到下载，会把火气写进 iOS 的评论区 |

### 选了 ① 之后，本文的硬性纪律

| # | 纪律 | 说明 |
| :-- | :--- | :--- |
| ① | 小红书**每一处**下载引导都写明平台 | 「App Store 搜 Glim Focus；安卓还在路上」。§4.1 首帖已改好，后续 §4.2 各条也要带 |
| ② | ~~安卓读者导向官网邮件订阅~~ **2026-09-12 作废** | 官网已下线邮箱收集（首发在即，「上线时通知我」不再有意义）。安卓读者只告知「还在路上」，**不再给留资口**。已留邮箱的 4 人照常收信，见《首发日程表》§四 |
| ③ | **不要**在小红书说「安卓版已上线」 | 海外安卓确实上线了，但小红书读者读到的是「我能装」——**事实无误，理解有误**，效果等同于误导 |
| ④ | Product Hunt / Reddit / 少数派**不受此限** | 那三个渠道的读者主要在海外，两端都能装，照常双端引导 |

> ③ 是这条决定里最容易违反的一条：写文案的人知道安卓已上线，
> 读文案的人不知道自己在例外区里。**平台说明不是免责声明，是信息本身。**

---

## 三、时间表

> ⚠️ **这张表已被《首发日程表 v1》取代**（更细，且相对 D0 而不是相对日历）。
> 冲突时以日程表为准；本表保留作为粗略概览。
> 日程表还补了两样本文没有的：D0 的小时级流程（含 PH 的时区换算），
> 以及**上线通知邮件**——官网承诺了「上线那天通知你一次」，但此前没人写过那封信。

| 时间 | 动作 | 渠道 |
| :--- | :--- | :--- |
| **D-7 ~ D-3** | 攒 20–30 位真人（强关系 + 测试者 + 关注者），约好首发日安装 | 私聊 |
| D-7 | 首图/名称/关键词换定；提报 App Store 编辑推荐 | 后台 |
| D-3 | 写好首帖、PH 页草稿、两张分享卡（1080×1350）备好 | — |
| **D-1** | **官网下载区换掉「即将上线」占位**：填入两个商店的真实链接与二维码（`web/public/index.html` 的 `data-qr`），`npx wrangler deploy` | 官网（A-11） |
| **D0** | 双端发布；小红书首帖；Product Hunt 上线；私信 20–30 人 | 全部 |
| D0 全天 | PH 回评论（回完当天所有评论，这是 PH 排名的关键） | PH |
| D+1 | Reddit 第一帖（r/productivity）；隔天再发第二个版，**不要同一天跨版复制** | Reddit |
| D+2 | 少数派投稿 | 少数派 |
| D+3 | 看转化率（< 2% 换首图）；看 `share_opened` | 后台 |
| D+5 | 小红书第二条（用户反馈 / 日记原句系列） | 小红书 |
| D+7 | 看 7 日留存，对照判据表 | PostHog |
| D+14 | 复盘三个数字，定 v1.1 优先级 | — |

---

## 四、可直接复制的文案

### 4.1 小红书 · 首帖（中文）

**标题**（三选一，我推荐第一个 —— 内容优先，不像广告）

1. `我的猫今天写下了这句`
2. `我做了一个不会催你的专注 app`
3. `它不会因为你断签而生气`

**正文**

```
我的猫今天写下了这句：

「你起身时碰了一下杯子，我听见了。」

它住在我手机里。我专注的时候它就在旁边趴着，
做完一次专注，它会写下一句今天注意到的事。

有时候写我，有时候写它自己：
「昨天有只鸟停在窗外，我看了很久，它飞走了。」

不催我，不打分，断签也不生气。
中途走开它也知道，但从来不怪我。

它不卖进度 —— 猫的成长和皮肤只能靠一点点真实的专注时间换，永远买不到。
免费，没有广告。

App Store 搜「Glim Focus」。
安卓还在路上。
```

> ⚠️ 最后一句是 **2026-09-12 按 §二 方案 ① 加的**，不要删。
> 大陆安卓装不了 Google Play，不写明的话安卓读者会白点一趟，
> 这种失望最后会落在 iOS 的评论区里。
> 原来这里还有一句「留个邮箱」，**已随官网表单下线一并删掉**——
> 指向一个不存在的输入框比不写更糟。
> 若将来国内安卓渠道上了，把这句换成对应商店名即可。

**配图 3 张**：① 分享卡（带那句日记）② 日记页 ③ 首页猫
**标签**：`#专注 #独立开发 #app推荐 #治愈 #猫咪 #效率工具 #番茄钟`

> 小红书三条纪律：**图文优先**（外链会限流）；**同一内容不重复发**；**不要用「爆款体」**（和产品语气冲突）。

### 4.2 小红书 · 后续内容（D+5 起，每条只讲一件事）

| # | 主题 | 素材 |
| :-- | :--- | :--- |
| 2 | 「它写过的话」合集（挑 6 句最好的） | `/words` 页面截图 —— **已部署可用**（`glim-app.online/words`，96 句） |
| 3 | 一个人做了两年：猫的水彩稿怎么改的 | 过程图 |
| 4 | 为什么我不做断签提醒 | 纯文字，讲立场（这条最容易被转发） |

> 每条结尾的下载引导统一用这两句（§二 纪律 ①）：
>
> ```
> App Store 搜「Glim Focus」。
> 安卓还在路上。
> ```
>
> 第 4 条例外：讲立场的帖子**不要带下载引导**，带了就从「观点」掉回「广告」，
> 而这条恰恰是最有转发相的一条。想要转化就放在评论区第一条。

### 4.3 Product Hunt（英文）

**Tagline（≤60）**
```
A focus timer whose cat writes down what it noticed
```

**Description（≤260）**
```
A focus timer that never punishes you for missing a day. Every session you finish, the cat writes a line about something it noticed — your cup, the wind, the bird outside. No streaks, no scores, no ads. And you can't buy a bigger cat.
```

**Maker's first comment（必发，PH 的排名与转化都靠它）**
```
I built Glim because every focus app I tried kept score in a way that made me
feel worse, not better. Miss a day and the tree dies. Miss a week and the app
tells you it's disappointed.

So this one doesn't do that. There's no streak to break. If you walk away
mid-session, nothing scolds you — the cat notices, and never blames you.

What it does instead: after each session it writes one line about something it
noticed. Sometimes about you ("You touched your cup when you got up. I heard
it."), sometimes about itself (a bird outside, a broom downstairs, the moment
it fell asleep). It never repeats the same line twice in a row.

I'm a solo developer and this is v1.0. No account, no ads, no in-app purchases
in this release, and your diary never leaves your phone.

Happy to answer anything — and I'd genuinely like to know: does the diary idea
sound useful to you, or does it read as a gimmick?
```

**上线时间**：美西时间 00:01（PH 一天从这时开始计）。**准备 5 张图**（直接用商店截图）。

### 4.4 Reddit（英文）

**版块顺序**：`r/productivity` → `r/getdisciplined` → `r/digitalminimalism`；`r/iosapps`、`r/androidapps` 允许开发者自荐，
可以另外发**一条**带 `[DEV]` 的。**每次只发一个版，间隔 ≥1 天。**

**标题**
```
I made a focus timer that never guilt-trips you — instead, the cat writes a line about your day
```

**正文（讨论帖，不是广告）**
```
Every focus app I've used keeps score. Forest kills the tree. Most apps warn you
about your streak. Duolingo's owl is famously disappointed in you.

I don't think that works for everyone. It certainly didn't for me — I'd break a
streak, feel bad, and stop opening the app entirely.

So I built the opposite: a timer with nothing to break. Miss a week and nothing
happens except the cat mentions it wrote to you.

The part I'm most curious about is the diary. After each session it writes one
line about something it noticed — not a summary of your stats:

  "You knocked your cup when you stood up. I heard it."
  "A bird landed outside yesterday. I watched for a long time. Then it left."

It's free, no ads, no account, and the diary never leaves your device. I'm a
solo dev, this is 1.0, and I'm not here to argue anyone should abandon their
current app.

If you've quit a habit app because of the guilt mechanics, I'd like to hear what
specifically pushed you out — that's the feedback that would actually change
what I build next.
```

> Reddit 三条纪律：**先读版规**（多数版对推广有明确限制，有的只允许特定日/特定帖）；
> **链接放评论不放正文**；**不要用同一段文字跨版复制**（会被判定为 spam，直接封）。

### 4.5 少数派（中文媒体，投稿）

**邮件标题**
```
【投稿】我做了一个刻意不惩罚用户的专注 app：Glim Focus
```

**稿子提纲（三段，媒体爱的是「立场 + 证据」）**

1. **这个品类靠焦虑驱动** —— Forest 的树会枯、多数 app 警告断签；这套机制的代价是「一断就弃」。
2. **我做了相反的**：没有连续记录、没有惩罚，取而代之是猫会写下关于你的观察（举例 3 句），
   加上「一切可赚取、不可购买」的承诺。
3. **我的一人开发账本**：水彩美术怎么产、字库/包体积的取舍、为什么坚持不做断签。
   附 3–5 张图与商店链接。

> 少数派吃「设计理念 + 取舍」这一套，**不要把投稿写成产品介绍**。

### 4.6 私信话术（首发日，20–30 位真人）

**中文（熟人 / 测试者）**
```
我做的 app 今天上架了 🐾 想请你帮个忙：

1. 装一下，随便用两天（不用特意去用，想专注的时候想起来就行）
2. 如果觉得还行，在商店里**如实**留一句评价就行

不用写好评，真实感受反而对我有用 —— 差评也比没有评价强，
因为一个零评价的 app 基本不会有人点。
```

**English**
```
Glim went live today 🐾 One favour, if you have a minute:

Install it, use it whenever you actually need to focus (no obligation to
schedule anything), and if you like it, leave an honest review in the store.

Please don't write a fake 5-star — an honest line helps me more than praise,
and an app with zero reviews essentially doesn't exist.
```

> **这不是刷评**：真人、真使用、真实评价。**买评/互评群绝对不要碰**（封号，且与产品立场直接冲突）。

### 4.7 App Store 编辑推荐提报表（Notes 怎么写）

```
Glim Focus 是一只住在手机里的猫。它不催促、不打分、没有连续记录，
唯一的"成长"来自用户真正完成的专注时长。

它与其他专注工具的区别是它写日记：每次专注结束后，
猫会写下一句它注意到的事 ——「你起身时碰了一下杯子，我听见了。」
（这类观察共 98 句，中英各一套，且不会连续重复同一句。）

所有插画为原创水彩（14 款皮肤），标题字体使用开源楷体霞鹜文楷。
一人独立开发，v1.0 无账号、无广告、无内购；成长与收集永远无法用钱购买。
```

---

## 五、注意事项 / 红线

| 类别 | 规则 |
| :--- | :--- |
| **绝对不做** | 买评、互评群、求五星话术、刷下载、多号自问自答 —— 封号风险，且与「不惩罚、不操控」的立场直接冲突 |
| **措辞纪律** | 只说「**不卖进度，永远买不到**」；**不要写「没有内购」**（v1.1 有 Pro，会打脸） |
| **不承诺未实现的功能** | 跨设备同步、Pro 订阅、声景 —— 现在都没有。写进描述或帖子会被平台判「与实际不符」 |
| **素材规范** | 截图里不要出现 App Store / Google Play 角标；不要用其他商店的评分徽章 |
| **大陆区** | iOS 可以引导下载；**安卓不行**（Google Play 在大陆不可用），文案必须写明平台，见 §二 |
| **首发日不投广告** | 没有留存基线，投放等于买不会留下的人 |
| **Reddit** | 先读版规；链接放评论；不跨版复制；不争论 |
| **小红书** | 图文优先；一天不超过 1–2 条相关内容；不要用「爆款体」标题 |
| **Product Hunt** | 00:01 PT 上线；当天把评论回完；不要请人「顺手点个赞」 |

---

## 六、度量与复盘（发布后立刻要看的四个数）

| 指标 | 从哪看 | 判据 → 动作 |
| :--- | :--- | :--- |
| 商店转化率（曝光→下载） | App Store Connect / Play Console | < 2% → **换首图**，不要先动关键词 |
| 分享率 | PostHog：`share_opened` ÷ `focus_complete` | < 1% → 回路是断的，先做日记单条分享 |
| `share_failed` | PostHog | > 0 → 按 `surface` 定位出图 bug |
| 7 日留存 | PostHog | < 15% → **停止一切推广**，回去改体验；> 25% → 才值得投钱/做 Widget |

> ⚠️ **已定：首发 iOS 收不到任何事件**（《上架前最终审查》§六-1，决定走 B）。
> **所以上表是 Android 的单端判据**，四个数字全部只反映 Android 用户。
>
> 用它做决策时记住两件事：
> 1. **样本偏了** —— Glim 的调性（水彩、手写楷体、不打分）在 iOS 用户里大概率更吃得开，
>    拿 Android 的留存去代表全体，会低估真实表现。别据此过早「停止一切推广」。
> 2. **转化率不受影响** —— 商店曝光→下载来自 App Store Connect 与 Play Console 后台，
>    两端都有。首月真正可靠的只有这一个数，优先看它。
>
> v1.1 按 ktor 直发方案补上 iOS 之后，这张表才两端都成立。

---

## 七、一句话

> 内容本身就是广告：一句「你起身时碰了一下杯子，我听见了。」比任何一句产品介绍都更像 Glim。
> 所有渠道都从这句话开始，不要从功能列表开始。
