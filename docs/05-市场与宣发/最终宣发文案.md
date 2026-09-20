# Glim Focus · 最终宣发文案 v1

> 2026-09-13 · **所有对外文案与配图排版的唯一副本。**
> 取代《首发宣发执行包 v1》§一、§二纪律、§四，以及《首发日程表 v1》§四（上线通知邮件）。
> 那两份文档里的文案**不再更新**，保留作决策记录。
>
> | 文档 | 现在负责 |
> | :--- | :--- |
> | **本文** | **说什么、配什么图、发在哪**（可直接复制） |
> | 《宣发总表 v1》 | 账号、名单、预热节奏、度量 |
> | 《首发日程表 v1》 | D-14 → D+30 的日程与 D0 小时级流程 |
> | 《提审文案 v1》 | 商店后台栏位（名称/描述/关键词/隐私答案） |
> | 《v1.1 版本清单》§七、§八 | 本次审查中**推迟到下一版本**的产品问题与商店/隐私页修改 |
>
> 纪律不变：**改文案只改这里。** 本文里每一句引用的猫的原句，都已核对在 app 与 `/words` 中逐字存在。

---

## 一、最终审查结论

对照 app 代码、`/words` 页、素材登记与现有三份宣发文档，发现以下问题。
**🔴 且「未决」的项不解决，任何渠道都不要发。**

| # | 问题 | 严重度 | 证据 | 处理 | 状态 |
| :-- | :--- | :--- | :--- | :--- | :--- |
| **F-1** | **「没有连续打卡」与产品本身冲突**：成就页与周卡显示「连续 N 天」；两款皮肤要求连续专注（RHYTHM 7 天、TIME_KEEPER 30 天） | 🟠 文案已规避 | `strings.xml` `stats_streak` / `week_card_streak`；`SkinCatalog.kt:43,46` | 所有渠道文案改为「断一天**不会失去任何东西**」，不写绝对的「没有连续记录」；备好评论区应答口径（§一-1） | ✅ **已决**：v1.0 不改产品，方案 A/B 记入《v1.1 版本清单》Q-01 |
| **F-2** | **美术来源说法不一**：编辑推荐写「原创水彩」，版权登记写「AI 生成」 | 🔴 | 版权登记 #1–#3 | 统一为「**水彩风格插画，手绘 + AI 优化**」；小红书/即刻勾选 AI 声明 | ✅ **已决**（§一-2）；版权登记同步记入 OPT-09 |
| **F-3** | **「一个人做了两年」无依据**：仓库首个提交 2026-08-26 | 🔴 | `git log` 首提交 | 文案不写开发时长 | ⏳ 若立项早于仓库，补真实时长后可加回 |
| **F-4** | **英文招牌句与 app 不一致**：商店描述写 *"You touched your cup…"*，app 里是 *"You knocked your cup when you stood up. I heard it."* | 🟠 | `DiaryTemplates.kt:152` | 本文全部用 app 原句 | 商店描述推迟 → OPT-01 |
| **F-5** | **公开文案出现竞品名**：Reddit 正文点名 Forest、Duolingo；少数派提纲点名 Forest | 🟠 | 宣发包 §4.4、§4.5 | 已重写 | ✅ |
| **F-6** | **鸟那句出处写错**：出自**每周灯下信**，不是专注后的日记 | 🟠 | `LetterGenerator.kt:55` | 本文改为「每周它还会写一封信」 | 商店描述推迟 → OPT-02 |
| **F-7** | **数据去向措辞过满**：「日记永远不离开手机」。两端都会进系统备份（iCloud / Google） | 🟠 | `AndroidManifest.xml:8`；`DatabaseFactory.ios.kt` | 本文统一为「不会上传给我们 / never sent to us」 | 商店/隐私页/FAQ 推迟 → OPT-03 ~ 06 |
| **F-8** | 编辑推荐写「98 句」，实际 96 句 | 🟡 | `/words` | 已改 | ✅ |
| **F-9** | 商店截图 `2_stats` 标题「热力图、**连续天数**」与副标题同屏矛盾 | 🟠 | `compose_play_images.py:32,41` | — | 推迟 → OPT-07 |
| **F-10** | 霞鹜文楷 OFL 声明不在 app 界面里 | 🟡 合规 | `Tokens.kt:84` | — | 推迟 → OPT-08 |
| **F-11** | 《首发日程表》§五 仍写「大陆安卓 `CF-IPCountry` 分流」，Worker 里已经没有 | 🟡 | `web/worker/index.js` | 日程表已加注 | ✅ |
| **F-12** | **社媒账号仍未开**。Reddit 需养号 4–6 周，**最晚 10-07 前**开始 | 🔴 时间 | 宣发总表 §一 | §四 排期按「本周开号」写 | 🟡 **Reddit、小红书、Product Hunt 已开号（2026-09-17 确认）**，Reddit 正在真实参与；**少数派注册一直报错，仍阻塞** —— 它是 D-10 投稿的前置，见《宣发总表》§一 |

### 一-1 F-1：首发期怎么说、被问到怎么答

**v1.0 不改产品**（方案 A/B 见《v1.1 版本清单》Q-01）。首发期的文案纪律：

| 可以说 | 不要说 |
| :--- | :--- |
| 断一天不会失去任何东西 / Missing a day costs you nothing | 没有连续记录 / no streaks |
| 没有枯萎，没有「你让它失望了」/ Nothing wilts, nothing scolds you | 没有什么可以断的 / nothing to break |
| 已经得到的不会被拿走 / Nothing you've earned is taken away | 不统计连续天数 |

> 商店副标题「没有连续打卡，只有一本日记」**保持不变**，但社媒文案里**不重复这句**，避免在评论区被放大。

**评论区被问到「那成就页的连续 N 天是什么」时的应答（认真回，不辩论）**

```
好问题。那个数字只是一条记录，断了不会失去任何已经得到的东西，猫和皮肤都还在。
不过你说得对，它和"不看连续"的说法有点打架，我在考虑下个版本怎么改得更一致。
```

```
Fair point. That number is just a record — breaking it doesn't take away anything
you've earned; the cat and its coats stay. You're right that it sits awkwardly
with the idea, though, and I'm looking at how to make it more consistent.
```

> 只说「在考虑」，**不承诺具体改法和时间**。

### 一-2 F-2：美术的对外说法（已决）

| 场合 | 中文 | English |
| :--- | :--- | :--- |
| 短句（数字口径、编辑推荐） | 水彩风格插画，手绘 + AI 优化 | Hand-drawn watercolour-style illustrations, refined with AI |
| 讲过程（小红书 P1、少数派） | 先手绘，再用 AI 工具优化细节，最后一张张挑 | Drawn by hand first, then refined with AI tools |

- **不写**「纯手绘」「原创水彩」（不提 AI）——与 AI 优化的事实不符
- **不写**「AI 绘画 / AI 生成」——与手绘为主的事实不符
- 小红书 / 即刻：含 AI 优化的图同样勾选「内容含 AI 生成」声明
- 讲过程时用得上**手绘原稿**的地方就放原稿，这是最有说服力的证据

### 一-3 推迟到下一版本的修改

§一 表中「推迟」的 8 项已移入《v1.1 版本清单》§八（OPT-01 ~ OPT-09）。
**首发期的已知不一致**：商店页英文描述里的招牌句与 app 不同（OPT-01）、隐私页「卸载即删除」的说法（OPT-05/06）。
社媒文案已按正确口径写，**不要为了和商店页一致而改回旧说法**。

### 一-4 社媒定位提案审查（2026-09-17）

一份「多渠道增长策略矩阵」提案经逐句对照代码与本文口径后，**方向保留、五处修改**：

| # | 提案原文 | 问题 | 定稿 |
| :-- | :--- | :--- | :--- |
| 1 | 小红书：「它只是静静在**日记**里写下**你想它**」 | 与产品不符：日记只在**专注结算时**生成，没来的那天没有日记；「想念」体现在**回来时的问候**（按离开天数四档）。且主语写反 | 用 app 里的原句，见 §2.2 新增的三行。例：「你三天没来，它不会生气 —— 回来时它只会说：『它睡醒过好几回，每次都先看门口。』」 |
| 2 | 「如果你断签了，它不会让**树枯死**」 | 未点名但一眼可辨是在暗讽特定竞品，踩 §2.5「竞品」红线的边 | 只讲我们的猫，不拿别人的机制当反面（§3.4 of《市场策略 v2》：说我们不做的事，不说他们做错的事） |
| 3 | 视频「配上**雨声**」 | **v1.0 没有任何声音**（代码零音频）。声景是 v1.1 付费功能；配了会让下载者以为 app 会出声 → 差评，并提前透支 v1.1 卖点 | 首发期：纯画面，或真实环境音（且不暗示来自 app）。雨声留到 v1.1 声景上线后 |
| 4 | 海外包装为「**ADHD-Friendly**」 | 对临床群体做承诺，无设计依据与用户研究；该社区对「拿诊断做营销」敏感；写进商店描述可能被审核追问 | 主标语用 **Zero-Guilt Companion**（诚实、与产品一致、竞品抄不走）。若有 ADHD 用户**自己**说好用，由他们说 |
| 5 | Reddit 主投 r/ADHD、r/CozyGamers | 大版普遍禁止自我推广；r/CozyGamers 是游戏版，Glim 不是游戏，大概率按跑题删除；「极易引发数千赞」是猜测 | 维持 §3.5 的 r/productivity、r/getdisciplined（+ D+7 候选）。Cozy 审美改投 TikTok / Instagram 视觉内容 |

保留的部分：小红书「反内卷 / 不惩罚」的痛点叙事（Q-01 已在 v1.0 按方案 A 落地，成就页现为「相伴 N 个晨昏」，与叙事一致）；
自习室实拍 + 屏幕微光 + 呼吸起伏的视觉（呼吸动效存在；工程支持 iPad，`TARGETED_DEVICE_FAMILY = 1,2`）。

---

## 二、统一口径

### 2.1 叙事主线（所有渠道）

> **我做了一个不会因为你没坚持而惩罚你的专注 app。它只是记得你来过。**
> *I made a focus app that never punishes you for not keeping up. It just remembers you came.*

三条支撑，按渠道取用：

| # | 中文 | English |
| :-- | :--- | :--- |
| 1 | **它会写下关于你的事。** 不是数据摘要，是它注意到的事 | **It writes down what it noticed.** Not a stats summary |
| 2 | **断一天不会失去任何东西。** 没有枯萎，没有「你让它失望了」 | **Missing a day costs you nothing.** Nothing wilts, nothing scolds you |
| 3 | **它不卖进度。** 成长与收集只能靠真实的专注时间换，永远买不到 | **Progress isn't for sale.** Growth and coats are earned with real focus time, never bought |

### 2.2 可引用的猫的原句（已逐字核对 app 与 `/words`）

| 中文 | English | 出处 |
| :--- | :--- | :--- |
| **你起身时碰了一下杯子，我听见了。**（招牌句） | **You knocked your cup when you stood up. I heard it.** | 日记主句 |
| 窗户开着，早上的风有点凉，你没关。 | The window was open. The morning air was cool. You left it. | 日记主句 |
| 窗台上有一小块光。 | A patch of light on the sill. | 日记补句 |
| 你的手机扣着放。 | Your phone lay face down. | 日记补句 |
| 有只虫子撞了两次窗。 | A bug hit the window twice. | 日记补句 |
| 我蹲在你影子里。 | — | 日记补句 |
| 昨天有只鸟停在窗外，我看了很久，它飞走了。 | A bird landed outside yesterday. I watched for a long time. Then it left. | **灯下信**（每周） |

| 它睡醒过好几回，每次都先看门口。 | It woke a few times, and looked at the door first each time. | **回来时的问候**（离开数天） |
| 它在门口坐了一会儿。 | It sat by the door for a while. | 回来时的问候 |
| 你走后它睡了三觉。 | It napped three times while you were gone. | 回来时的问候 |

> 最后三行（2026-09-17 补）已逐字核对 app 的 `strings.xml`（中英），**但 `/words` 尚未收录** ——
> 对外引用前应先补进 `/words`，或配 app 内截图作为出处。
>
> 不在这张表里的句子，**先去 `/words` 搜到再用**。媒体和读者会去核对。

### 2.3 事实口径（数字只用这些）

| 项 | 口径 |
| :--- | :--- |
| 价格 | 免费，无广告 |
| 内购 | 只说「不卖进度」；需要说版本时写「**首个版本**没有内购」/ *no in-app purchases in this release*。**不写「没有内购」** |
| 账号 | 不需要注册 |
| 形态 | 幼猫 → 成猫 → 灵猫 → 天界神猫 / Kitten → Cat → Sage → Celestial |
| 皮肤 | 14 款，全部靠专注赚取 |
| 句子 | 96 句（`/words`，中英各一套） |
| 意图 / 时长 | 6 种意图；15 / 25 / 45 / 60 / 90 分钟 + 自由计时 |
| 数据 | 保存在你的设备上，**不会上传给我们**；匿名使用统计可在设置里关闭 |
| 美术 | **水彩风格插画，手绘 + AI 优化**；标题字体霞鹜文楷（开源） |
| 开发 | 一人独立开发（**不写时长**，见 F-3） |
| 平台 | iOS / iPadOS + Android（Google Play，**中国大陆不可用**） |

### 2.4 下载引导（按渠道）

| 渠道 | 引导语 |
| :--- | :--- |
| 小红书 / 即刻 / 中文私信 | `App Store 搜「Glim Focus」。安卓还在路上。` |
| 上线通知邮件（中文） | 链接 `https://glim-app.online/dl` + 安卓说明段（见 §3.10） |
| PH / Reddit / X / 英文私信 | `glim-app.online` —— iOS and Android（Google Play） |
| 少数派 | 双端商店链接，并注明「安卓为 Google Play，中国大陆暂不可用」 |

### 2.5 禁用词

| 不写 | 原因 | 改写 |
| :--- | :--- | :--- |
| 没有内购 / no in-app purchases（不带版本限定） | v1.1 可能有 Pro | 不卖进度 / progress isn't for sale |
| 没有连续记录 / no streaks / nothing to break | F-1 | 断了不会失去任何东西 / missing a day costs you nothing |
| 纯手绘、原创水彩（不提 AI）/ hand-painted | F-2 | 手绘 + AI 优化 / hand-drawn, refined with AI |
| AI 绘画、AI 生成（不提手绘） | F-2 | 同上 |
| 做了两年 | F-3 | 一人独立开发 |
| 日记永远不离开手机 / never leaves your phone | F-7 | 不会上传给我们 / never sent to us |
| 任何竞品名（Forest、Duolingo…） | 红线 | 直接说我们不做什么 |
| 安卓版已上线（在中文渠道） | 大陆读者会理解成「我能装」 | 安卓还在路上 |
| 跨设备同步、声景、Pro、Widget | 未实现 | 不提 |
| 暗讽竞品机制（「不会让树枯死」之类） | 一眼可辨即等同点名（§一-4） | 只讲我们的猫 |
| 首发素材配 app 里没有的声音（雨声、呼噜） | v1.0 无音频，下载者会当成功能（§一-4） | 纯画面或真实环境音；v1.1 声景上线后再用 |
| 「在日记里写下想你」 | 日记只在专注后生成（§一-4） | 用 §2.2「回来时的问候」原句 |
| ADHD-Friendly / 适合 ADHD 等临床标签 | 无依据的群体承诺（§一-4） | Zero-Guilt Companion / 不用愧疚的陪伴 |
| 爆款体、感叹号堆叠、「绝绝子」 | 与产品语气冲突 | 白描 |

---

## 三、各渠道文案（可直接复制）

### 3.1 小红书 · 预热期（D-64 → D-14，每周 1 条，**不提「即将上线」**）

> 发布时间统一 **20:00**。含猫插画的每条都勾选「内容含 AI 生成」声明（§一-2）。
> 标题 ≤ 20 字。话题标签放正文末尾，3–5 个。

**P1 · 这些猫是怎么来的**（建议 09-16 周三）

标题：`一只猫，我画了很多遍`

```
做一个 app 的时候，最花时间的不是代码，是这只猫。

每一只都是先手绘的：线稿、上色、改表情。
再用 AI 工具把水彩的质感和细节补齐，
最后一张张挑：眼睛太亮的不要，表情太"萌"的不要，
要的是那种你坐着不动、它也坐着不动的样子。

左边是手绘原稿，右边是现在的样子。

#独立开发 #水彩 #猫咪 #设计过程
```

配图：见 §5.4 P1

---

**P2 · 挑三款皮肤讲一讲**（09-23 周三）

标题：`给猫配了十四件衣服`

```
一共十四款，这里挑三款。

橘猫：最早能遇见的一只，像午后。
美短：灰得很安静，适合深夜。
金吉拉：毛最长，要陪它久一点才会来。

它们都不卖，只能靠一点点专注时间攒出来。
我想让"收集"这件事慢一点。

#猫咪 #插画 #独立开发 #治愈
```

配图：见 §5.4 P2

---

**P3 · 为什么我不做断签提醒**（09-30 周三，国庆前一晚；**纯观点，不提产品，不带引导**）

标题：`我不想做一个会让你愧疚的 app`

```
我以前用过很多打卡类的 app。
断一天，它提醒你；断三天，它告诉你前功尽弃。
然后我就再也没打开过。

后来我想，愧疚也许能让人多坚持几天，
但也会让人在断掉的那一天彻底离开。

所以我在做的东西里定了一条规矩：
断一天，不会失去任何东西。
你回来，它还在原来的位置。

你有没有因为断签，放弃过一个本来挺喜欢的习惯？

#自我成长 #习惯养成 #独立开发 #学习方法
```

配图：见 §5.4 P3（纯文字卡）

---

**P4 · 它写下的六句话**（10-09 周五，国庆后第一条；**不说出处**）

标题：`它写下的六句话`

```
「你起身时碰了一下杯子，我听见了。」
「窗户开着，早上的风有点凉，你没关。」
「窗台上有一小块光。」
「你的手机扣着放。」
「有只虫子撞了两次窗。」
「我蹲在你影子里。」

哪一句最像你今天？

#文字 #治愈 #日常碎片 #猫咪
```

配图：见 §5.4 P4

---

**P5 · 一个人做 app 的几个取舍**（10-14 周三）

标题：`一个人做 app，我砍掉了什么`

```
一个人做，最难的是决定不做什么。

· 字体：标题用了开源的霞鹜文楷。完整字库 24MB，
  我只留了常用的 6763 个汉字，压到 3MB。
· 账号：没做。你的记录保存在你自己的设备上，不需要注册。
· 断签提醒：没做，也不会做。
· 卖进度：不做。猫的成长和皮肤只能靠专注时间换。

每砍掉一样，它就更像我想要的那只猫一点。

#独立开发 #程序员 #产品设计
```

配图：见 §5.4 P5

---

**P6 · 首页那只猫**（10-21 周三）

标题：`它在月亮上睡着了`

```
这是它最小的时候，蜷在月亮上。

你专注的时候，它就在旁边睡；
第一次陪它坐完，它会睁开眼睛，
那时候你可以给它起个名字。

快了。

#猫咪 #治愈 #水彩 #独立开发
```

配图：见 §5.4 P6

> 10-28 起不再发预热，给首发帖留出账号的「新鲜感」。若只有精力发两条，发 **P3 与 P4**。

---

### 3.2 小红书 · 首帖（D0 20:00）

标题（推荐第一个）：
1. `我的猫今天写下了这句`
2. `我做了一个不会催你的专注 app`

```
我的猫今天写下了这句：

「你起身时碰了一下杯子，我听见了。」

它住在我手机里。我专注的时候它就在旁边趴着，
做完一次专注，它会写下一句今天注意到的事。
每周它还会写一封信给我。

不催我，不打分。断一天不会失去任何东西，
中途走开它也知道，但从来不怪我。

它不卖进度 —— 猫的成长和皮肤只能靠一点点真实的专注时间换，永远买不到。
免费，没有广告，不用注册。

App Store 搜「Glim Focus」。
安卓还在路上。

#专注 #独立开发 #app推荐 #治愈 #猫咪
```

配图：见 §5.4 首帖（6 张）

---

### 3.3 小红书 · 首发后

**D+5 ·「它写过的话」合集**

标题：`它一共会写 96 句话`

```
上线几天，有人问猫到底会写些什么。
我把它会写的句子全放在了一个网页上，一共 96 句。

挑几句我自己最喜欢的放在图里。
完整的在官网 /words 页，可以搜 glim-app.online。

App Store 搜「Glim Focus」。
安卓还在路上。

#文字 #治愈 #独立开发 #猫咪
```

配图：见 §5.4 D+5

**D+10 · 立场帖**：P3 已发过，**不要重发同一篇**。改发下面这篇（仍然**不带下载引导**，想要转化就在评论区第一条补）：

标题：`上线十天，没有一个人跟我说"断签了"`

```
上线十天，收到很多留言。
有人说忘了用，隔了几天回来，猫还在原来的地方。
有人说中途被叫走，回来发现它什么也没说。

这就是我想要的。
一个工具不必记住你哪天没来，
它只需要记得你来过。

#自我成长 #习惯养成 #独立开发
```

> 这条的前两句**必须来自真实留言**。如果到 D+10 没有类似反馈，这条就不发，不要编。

---

### 3.4 Product Hunt（D0 16:01 北京时间）

| 栏位 | 内容 |
| :--- | :--- |
| Name | `Glim Focus` |
| Tagline（≤60，现 51） | `A focus timer whose cat writes down what it noticed` |
| Topics | Productivity · iOS · Android · Wellness（以提交页可选项为准，最多选 3–4 个） |
| Links | `https://glim-app.online`（让 `/dl` 分流） |
| Pricing | Free |

**Description（≤260）**

```
A focus timer that doesn't punish you for missing a day. After each session you finish, the cat writes one line about something it noticed — your cup, the open window, a patch of light. No scores, no ads. And you can't buy a bigger cat.
```

**Maker's first comment（上线立刻发）**

```
Hi PH — I'm the solo developer behind Glim.

I built it because the focus apps I tried kept score in a way that made me
feel worse, not better. Break the chain and something wilts, or the app lets
you know it's disappointed. I'd miss a day, feel bad, and stop opening it.

So Glim has one rule: missing a day costs you nothing. Nothing wilts, nothing
you've earned is taken away. Walk out mid-session and the cat notices — and
never blames you.

What it does instead: after each session it writes one line about something it
noticed. Sometimes about you ("You knocked your cup when you stood up. I heard
it."), sometimes about the room ("A patch of light on the sill."). Once a week
it writes you a short letter. It won't repeat a line it used recently.

The cat and its 14 coats are hand-drawn watercolour-style illustrations,
refined with AI. It grows and unlocks coats only through focus time you
actually finish — none of that is for sale. This release has no account, no
ads and no in-app purchases, and your diary is never sent to me.

I'd genuinely like to know: does the diary read as useful to you, or as a
gimmick?
```

**Gallery 与缩略图**：见 §5.4 PH

---

### 3.5 Reddit（D+1 / D+2 / D+7，每个版**不同文字**，链接只放评论）

**D+1 · r/productivity**

标题：
```
I made a focus timer where missing a day costs you nothing — the cat just writes a line about your session
```

正文：
```
I kept quitting habit and focus apps for the same reason: I'd miss a day, the
app would make a point of it, and the guilt made opening it again feel worse
than not opening it at all.

So I built one with a single rule: missing a day costs you nothing. Nothing
wilts, nothing you've earned is taken away.

Instead of scoring you, after each session the cat writes one line about
something it noticed — not your stats:

  "You knocked your cup when you stood up. I heard it."
  "The window was open. The morning air was cool. You left it."

Once a week it writes a short letter. It's free, no ads, no account, and the
diary is never sent to me. Solo dev, version 1.0.

I'm not here to tell anyone to switch apps. What I'd actually like to hear: if
you've dropped a habit app, what specifically pushed you out?
```

评论区第一条（自己发）：
```
Link for anyone curious: glim-app.online (iOS and Android)
```

**D+2 · r/getdisciplined**

标题：
```
[Discussion] Does guilt actually help you stick with a habit, or does it make you quit?
```

正文：
```
Something I noticed about myself: streak-style reminders kept me going for a
week or two, then the first missed day turned into a missed month. The guilt
didn't make me more disciplined — it made restarting feel like admitting failure.

I ended up building a small focus timer around the opposite idea (a cat that
notes down what it saw while you worked, and doesn't care if you skipped
yesterday). But I'm more interested in the general question than the app:

For people who've built habits that lasted — did losing a streak ever help you,
or did you have to stop counting to keep going?
```

评论区（**仅当有人问起**再发）：
```
It's called Glim — glim-app.online. Free, no account.
```

**D+7 · r/iosapps（`[DEV]` 自荐帖，先确认版规允许）**

标题：
```
[DEV] Glim Focus — a focus timer whose cat writes a line after each session
```

正文：
```
Hi r/iosapps, solo dev here.

Glim is a focus timer built around one idea: missing a day costs you nothing.
After each session you finish, the cat writes one line about something it
noticed ("You knocked your cup when you stood up. I heard it.").

- Hide the numbers with a double-tap; the time keeps running as a slow glow
- End a session by holding for five seconds
- 14 hand-drawn watercolour-style coats (refined with AI), all earned through
  focus time — none are for sale
- No account, no ads, no in-app purchases in this release
- iPhone and iPad, English and Chinese

Free on the App Store. Happy to take feedback, especially on the diary.
```

评论区：
```
App Store: https://glim-app.online/dl/ios
```

> 发完**每一条都要用无痕窗口复核可见性**（新号被 automod 移除时你自己看得见、别人看不见）。

---

### 3.6 X / Twitter（可选，若开号）

**D0 16:05 · 主帖**
```
I built a focus timer where missing a day costs you nothing.

After each session, the cat writes one line about something it noticed:

"You knocked your cup when you stood up. I heard it."

Live on Product Hunt today → [PH 链接]
```

**回复串（同时发）**
```
1/ No scores, no ads, no account. Nothing wilts if you skip a day.

2/ The cat grows and unlocks 14 coats only through focus time you actually finish. None of it is for sale.

3/ Solo dev, v1.0. iOS and Android: glim-app.online
```

配图：见 §5.4 X

---

### 3.7 即刻（可选，若开号；D0 20:30）

```
上线了一个做了很久的小东西：Glim Focus。

一只住在手机里的猫，陪你专注。做完一次，它写下一句它注意到的事：
「你起身时碰了一下杯子，我听见了。」

断一天不会失去任何东西。成长和皮肤只能靠专注时间换，买不到。
猫是手绘的水彩风格，再用 AI 优化过细节。
免费，无广告，不用注册。

App Store 搜「Glim Focus」，安卓还在路上。
```

配图：见 §5.4 即刻

---

### 3.8 少数派（D-10 投稿）

**邮件标题**
```
【投稿】一个刻意不惩罚用户的专注 app：Glim Focus 的取舍
```

**邮件正文**
```
编辑你好，

我是 Glim Focus 的独立开发者，想投一篇关于「不惩罚用户」这个设计取舍的稿子，
而不是产品介绍。

提纲如下，附 5 张配图与商店链接。预计上架时间为 11 月中旬，
如果排期合适，希望能在上架前后发布。

谢谢。
[你的名字]
```

**稿子提纲（三段，讲取舍不讲功能）**

1. **打卡机制的代价**：连续记录让人多坚持几天，也让「断掉的那一天」变成离开的理由。
   （只讲机制，**不点名任何产品**。）
2. **相反的设计**：断一天不会失去任何东西；取而代之的是猫写下的观察。
   引用 §2.2 的三句原句；加上「成长与收集只能靠专注时间换，永远不能买」。
3. **一人开发的账本**：
   - 美术：**先手绘，再用 AI 工具优化质感与细节**，最后逐张挑选——附一组手绘原稿与成稿对比
   - 霞鹜文楷从 24MB 子集化到 3MB
   - 为什么不做账号、为什么不做断签提醒

结尾链接：`App Store / Google Play（中国大陆暂不可用）`

配图：见 §5.4 少数派

---

### 3.9 私信（D0 11:30 第一批 / 21:00 第二批，一个个发）

**中文**
```
我做的 app 今天上架了 🐾 想请你帮个忙：

1. 装一下，随便用两天，想专注的时候想起来就行
2. 如果觉得还行，在商店里如实留一句评价

不用写好评，真实感受对我更有用。
App Store 搜「Glim Focus」（安卓的话目前只有海外 Google Play）。
```

**English**
```
Glim went live today 🐾 One favour, if you have a minute:

Install it, use it whenever you actually need to focus, and if it works for
you, leave an honest review in the store.

Please don't write a fake 5-star — an honest line helps me more than praise.
glim-app.online
```

---

### 3.10 上线通知邮件（D0 11:00，4 位订阅者，中英分开 BCC）

**中文 · 主题**：`它上线了 🐾`

```
你好，

你之前在 glim-app.online 留了邮箱，说想在 Glim 上线的时候知道一声。
就是今天。

App Store 搜「Glim Focus」，或者直接点：
https://glim-app.online/dl

它是一个不会因为你没坚持而惩罚你的专注 app。断几天不会失去任何东西，
也不会有人跟你说它失望了。每次专注结束，猫会写下一句
它注意到的事 ——「你起身时碰了一下杯子，我听见了。」

免费，没有广告。猫的成长和皮肤只能靠真实的专注时间换，永远买不到。

安卓：海外的 Google Play 可以装了，中国大陆暂时还不行 ——
国内应用市场要另外备案，我先把 iOS 做好。

说到做到：这封信只发这一次，不会变成周报。

如果你用了，随便回一句真实感受给我就行，好的坏的都要。

—— Glim 的开发者
```

> 原稿里「等能装了我再告诉你一次」**已删**：它和「只发这一次」自相矛盾。

**English · Subject**：`Glim is out 🐾`

```
Hi,

You left your email at glim-app.online and asked to hear when Glim
went live. It's today.

Search "Glim Focus" on the App Store or Google Play, or just tap:
https://glim-app.online/dl

It's a focus timer that never punishes you for missing a day. Nothing
wilts, nothing tells you it's disappointed. After each session the cat
writes down one thing it noticed — "You knocked your cup when you stood
up. I heard it."

Free, no ads. The cat's growth and its coats can only be earned with
real focus time — they're never for sale.

As promised, this is the only email you'll get.

If you try it, I'd genuinely like one honest line back — good or bad.

— the developer of Glim
```

---

### 3.11 App Store 编辑推荐（D-7，App Store Connect → Nominations）

**中文备注**
```
Glim Focus 是一只住在手机里的猫。它不催促、不打分，断一天不会失去任何东西；
唯一的"成长"来自用户真正完成的专注时长，成长与皮肤都无法用钱购买。

它与其他专注工具的区别是它写日记：每次专注结束后，
猫会写下一句它注意到的事 ——「你起身时碰了一下杯子，我听见了。」
这类句子共 96 句，中英各一套，近期用过的不会重复出现；每周还会写一封信。

插画为手绘水彩风格，经 AI 优化（14 款皮肤）；标题字体使用开源的霞鹜文楷。
一人独立开发，首个版本无账号、无广告、无内购。支持 iPhone 与 iPad。
```

**English notes**
```
Glim Focus is a cat that lives on your phone and sits with you while you focus.
It never nags or scores you, and missing a day costs nothing. The cat grows only
through focus time you actually complete — growth and its 14 coats can't be bought.

What sets it apart is the diary: after each session the cat writes one line about
something it noticed — "You knocked your cup when you stood up. I heard it." There
are 96 lines in English and Chinese, recent ones are not repeated, and once a week
it writes a short letter.

Hand-drawn watercolour-style illustrations, refined with AI; titles set in the
open-source LXGW WenKai typeface. Built by a solo developer. This release has no
account, no ads and no in-app purchases. iPhone and iPad.
```

---

## 四、排期（与《首发日程表》对齐）

> D0 仍然由 iOS 审核决定（日程表 §〇）。下表用 **D0 = 2026-11-17（周二）** 作示例日期。

### 4.1 D0 候选日

| 日期 | 判断 |
| :--- | :--- |
| 11-10 ~ 11-12 | ❌ 双 11 前后，小红书与国内注意力全在电商 |
| 11-14 ~ 11-15（周末） | ⚠️ PH 竞争小但流量也小；可作为「审核拖延」时的备选 |
| **11-17（二）~ 11-19（四）** | ✅ **首选**。PH 工作日流量高；小红书双 11 余波已过 |
| 11-24（二） | ✅ 备选 |
| 11-26 ~ 11-30 | ❌ 美国感恩节与黑五，PH / Reddit 流量与注意力都低 |

### 4.2 总日程（示例日期）

| 日期 | 相对 | 渠道 | 内容 | 文案 | 配图 |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **本周** | D-64 | 全部 | 注册 Reddit / 小红书 / PH / 少数派（X、即刻待决） | — | 头像、封面 §5.2 |
| 09-16 三 | D-62 | 小红书 | P1 猫是怎么来的 | §3.1 | §5.4 P1 |
| 09-23 三 | D-55 | 小红书 | P2 三款皮肤 | §3.1 | §5.4 P2 |
| 09-30 三 | D-48 | 小红书 | P3 不做断签提醒 | §3.1 | §5.4 P3 |
| 10-09 五 | D-39 | 小红书 | P4 六句话 | §3.1 | §5.4 P4 |
| 10-14 三 | D-34 | 小红书 | P5 取舍 | §3.1 | §5.4 P5 |
| 10-21 三 | D-27 | 小红书 | P6 首页那只猫 | §3.1 | §5.4 P6 |
| 09-14 → 11-03 | — | Reddit / PH | 只参与，不发帖（karma ≥ 50、账号 ≥ 30 天） | — | — |
| 11-07 六 | D-10 | 少数派 / 私聊 | 投稿寄出；约 20–30 人 | §3.8 / §3.9 | §5.4 少数派 |
| 11-10 二 | D-7 | App Store | 编辑推荐提报 | §3.11 | — |
| 11-12 四 | D-5 | PH / 小红书 | PH 草稿 + gallery；首帖与 6 张图定稿 | §3.4 / §3.2 | §5.4 |
| 11-14 六 | D-3 | 邮件 | 导出 4 位订阅者，邮件存草稿 | §3.10 | — |
| **11-17 二** | **D0** | 邮件 11:00 · 私信 11:30 · **PH 16:01** · X 16:05 · 小红书 20:00 · 即刻 20:30 · 私信 21:00 | | §3.4–3.10 | §5.4 |
| 11-18 三 | D+1 | Reddit | r/productivity | §3.5 | 无图 |
| 11-19 四 | D+2 | Reddit | r/getdisciplined | §3.5 | 无图 |
| 11-22 日 | D+5 | 小红书 | 96 句合集 | §3.3 | §5.4 D+5 |
| 11-24 二 | D+7 | Reddit | r/iosapps `[DEV]` | §3.5 | 可选 1 张 |
| 11-27 五 | D+10 | 小红书 | 立场帖（**有真实留言才发**） | §3.3 | §5.4 P3 同款 |

---

## 五、配图与排版规范

### 5.1 统一视觉（所有渠道同一套）

| 项 | 规范 |
| :--- | :--- |
| 底色 | 宣纸 `#FAF4EC`（RGB 250,244,236）——与商店截图脚本 `PAPER` 一致 |
| 正文色 | 墨 `#3A322C`（`INK`） |
| 强调色 | 暖金 `#C98B3F`（`GOLD`），只用于一行字或一个符号，不做大面积 |
| 标题字体 | 霞鹜文楷；英文同字体或系统衬线。**不用粗黑体** |
| 猫的原句 | 居中，前后用直角引号「」/ 英文弯引号 “ ”，**一张图只放一句** |
| 安全边距 | 四边 ≥ 6%（1080 宽即 ≥ 64px）；小红书底部再多留 120px 给互动栏 |
| 猫的图 | 只用 `artwork/*.jpg`、手绘原稿与 app 截图，**不做裁切变形**；主体居中偏上 |
| 禁止 | App Store / Google Play 角标；评分徽章；竞品截图；感叹号；emoji 堆叠 |
| AI 声明 | 含 AI 优化插画的帖子：小红书、即刻勾选「内容含 AI 生成」；PH / Reddit / 少数派在文字里写明「手绘 + AI 优化」 |

### 5.2 各平台尺寸

| 平台 | 画幅 | 像素 | 张数 | 备注 |
| :--- | :--- | :--- | :--- | :--- |
| 小红书 | **3:4** | **1080×1440** | 首帖 6、其余 3–6 | 第 1 张即封面，决定点击率 |
| Product Hunt 缩略图 | 1:1 | 240×240 | 1 | 用 app 图标 |
| Product Hunt Gallery | 约 16:9 | 1270×760 | 5 | 首张最重要 |
| X | 16:9 或 4:5 | 1600×900 / 1080×1350 | 1–2 | 多图会被裁成方块，放一张最清楚 |
| 即刻 | 3:4 或 1:1 | 1080×1440 / 1080×1080 | 1–3 | 可复用小红书图 |
| 少数派 | 16:9 题图 + 正文图 | 题图 ≥ 1920×1080 | 题图 1 + 正文 4 | 以投稿后台当期要求为准 |
| Reddit | — | — | 0 | 讨论帖不配图；`[DEV]` 帖可 1 张 1080×1350 |
| 邮件 / 私信 / 编辑推荐 | — | — | 0 | 纯文字 |
| 头像 | 1:1 | 1024×1024 | — | `artwork/logo-4.jpg`（全平台同一张） |
| 小红书主页背景 | 约 5:3 | 1080×640 | 1 | `artwork/02-baby-cat.jpg` 截取猫与月亮的上半部分 |

> 平台尺寸会调整。**发布当周以各平台后台提示为准**，本表是起点。

### 5.3 现有素材对应

| 代号 | 素材 | 路径 / 生成方式 |
| :--- | :--- | :--- |
| **分享卡** | 结算页分享卡（带当天日记句） | app 内出图，**1080×1350（4:5）** |
| **3:4 分享卡** | 分享卡放进小红书画幅 | 1080×1440 宣纸底，分享卡居中，上下各留 45px |
| **商店图** | 7 张：remember / home / focus / skins / stats / settle / setup | `compose_play_images.py` / `compose_store_images.py` 输出（不进 git，Mac 本地生成）。**stats 那张标题含「连续天数」，社媒不要用**（OPT-07） |
| **形态图** | 幼猫、成猫、灵猫、天界神猫 + focus 版 | `artwork/01~04-*.jpg`（3072×5504） |
| **皮肤图** | 14 款 | `artwork/10~40-*.jpg` |
| **手绘原稿** | 线稿 / 上色稿 | **你本地提供**（仓库里没有）；P1 与少数派必需 |
| **过程图** | 早期概念与图标候选 | `originalconcepts/`、`artwork/icon-candidates/` |
| **句子卡** | 纯文字卡：一句原句 | 新做：宣纸底 + 霞鹜文楷，版式见 5.1 |
| **截图** | 首页 / 专注 / 日记 / 灯下信 / 成就 / 设置 | 模拟器截图，演示数据用 `seed_demo_data.py` |

### 5.4 逐帖配图清单

**P1 · 这些猫是怎么来的**（小红书 3:4）
1. 封面：**手绘原稿（左）与成稿（右）**左右对比，中间一条细金线；顶部一行「一只猫，我画了很多遍」
2. 同一只猫的三步：线稿 → 手绘上色 → AI 优化后，横向三格
3. `artwork/02-baby-cat.jpg` 满版

**P2 · 三款皮肤**（3:4）
1. 封面：三款皮肤并排竖条（`10-orange-cat` / `11-meiduan` / `12-jinjila`），底部一行「给猫配了十四件衣服」
2–4. 每款满版一张，底部小字写名字（橘猫 / 美短 / 金吉拉）

**P3 · 不做断签提醒**（3:4，纯文字）
1. 封面句子卡：「断一天，不会失去任何东西。」
2. 句子卡：「你回来，它还在原来的位置。」

**P4 · 六句话**（3:4）
1. 封面：`artwork/02-baby-cat-focus.jpg` 满版，下 1/3 叠一层宣纸渐隐，放「你起身时碰了一下杯子，我听见了。」
2–6. 句子卡各一句（§2.2 中另外 5 句）

**P5 · 取舍**（3:4）
1. 封面句子卡：「一个人做 app，我砍掉了什么」
2. 字体对比：同一句话 系统黑体 vs 霞鹜文楷
3. app 设置页截图（体现没有登录入口）

**P6 · 首页那只猫**（3:4）
1. 首页截图放进 3:4 宣纸底（设备圆角卡片，同商店图版式）
2. `artwork/01-baby-eyesclosed.jpg` 满版
3. `artwork/01-02-transition.jpg` 满版（睁眼过渡）

**首帖 D0**（3:4，6 张）
1. **封面：3:4 分享卡**（招牌句那张）
2. 日记页截图（含多条日记）
3. 首页截图（月亮上的幼猫）
4. 专注页截图（数字隐藏、只剩光）
5. 灯下信截图
6. 皮肤图鉴截图（14 款剪影 + 已解锁）

> 2–6 统一用商店图版式（宣纸底 + 设备卡片），**去掉商店图上的标题文字**，只留截图。
> **不要用成就页里带「连续 N 天」的区域**（F-1）；截图时让该区域不入画或选未显示的部分。

**D+5 · 96 句合集**（3:4）
1. 封面：`/words` 页面截图（桌面浏览器，取标题与前几句）
2–4. 句子卡各一句，选 P4 没用过的

**Product Hunt Gallery**（1270×760，5 张）
1. **remember**（日记页），左侧大字 *It remembers you came*，右侧设备卡片
2. **focus**：*Hide the numbers. Time keeps running as a glow.*
3. **home**：*It lives in your phone*
4. **skins**：*14 coats. Earned, never bought.*
5. **settle**：*Missing a day costs you nothing*
- 缩略图：app 图标 240×240

> 版式同商店图横版：左文右图。**不用 stats 那张**（OPT-07）。

**X**：PH gallery 第 1 张（1600×900 重新导出）

**即刻**：首帖第 1、3 张

**少数派**
- 题图（16:9）：`artwork/02-baby-cat.jpg` 横向截取猫与月亮，左侧留白放标题
- 正文图 4 张：手绘原稿与成稿对比、句子卡「你起身时碰了一下杯子，我听见了。」、字体对比图、日记页截图

---

## 六、红线（合并版）

| 类别 | 规则 |
| :--- | :--- |
| **绝对不做** | 买评、互评群、求五星、刷下载、多号自问自答 |
| **事实** | 数字只用 §2.3；猫的原句只用 §2.2 或 `/words` 能搜到的 |
| **措辞** | §2.5 禁用词表 |
| **竞品** | 公开文案里永远不出现竞品名 |
| **大陆区** | 中文渠道每一处下载引导都写「安卓还在路上」；不说「安卓版已上线」 |
| **美术** | 统一说「手绘 + AI 优化」；小红书/即刻勾选 AI 声明 |
| **连续计数** | 不写「没有连续记录」；被问到按 §一-1 应答，不承诺改法与时间 |
| **编造** | 用户反馈、留言、数据，**没有就不写**（D+10 那条尤其注意） |
| **Reddit** | 先读版规；链接放评论；不跨版复制；发完无痕窗口复核 |
| **小红书** | 图文优先；一天最多 1 条；不用爆款体；预热期不提「即将上线」 |
| **PH** | 00:01 PT 上线；当天回完评论；不请人「顺手点个赞」 |
| **声音** | 首发期所有素材不暗示 app 会发声（v1.0 无音频） |
| **人群标签** | 不给产品贴临床/诊断类标签；用户自发的评价可以转述，不可代写 |
| **首发日** | 不投任何广告 |

---

## 七、发出前检查（每条都过一遍）

1. 所有猫的原句在 `/words` 能逐字搜到
2. 没有 §2.5 里的词
3. 中文渠道有「安卓还在路上」；立场帖没有任何下载引导
4. 配图没有商店角标、没有「连续 N 天」；含 AI 优化插画的已勾 AI 声明
5. 英文按《英文文案规范》：单复数、无 comma splice、英式拼写（watercolour）
6. Reddit 发完用无痕窗口看一眼

---

## 八、变更记录

| 日期 | 改动 |
| :--- | :--- |
| 2026-09-13 | 创建。合并宣发包 §一/§二/§四与日程表 §四；修正 F-1 ~ F-8 涉及的文案；补齐预热 P1–P6、X、即刻、编辑推荐英文版、D+10 新立场帖；新增配图规范与逐帖清单 |
| 2026-09-13 | 按决定调整：① F-1 v1.0 不改产品，方案 A/B 移入《v1.1 版本清单》Q-01，本文补评论区应答口径与截图避让；② 美术口径定为「水彩风格插画，手绘 + AI 优化」，改 P1、PH、Reddit、即刻、少数派、编辑推荐与配图清单；③ 原 §一-5 同步修改清单移入《v1.1 版本清单》§八（OPT-01 ~ 09） |
| 2026-09-17 | ① 账号：Reddit、小红书、Product Hunt 已开号，少数派注册报错阻塞（F-12）；② 新增 §一-4「社媒定位提案审查」：五处修改（日记写想你→回来时的问候原句、去掉暗讽竞品的「树枯死」、首发素材不配雨声、不贴 ADHD 标签、Reddit 主战场不变）；§2.2 补三句「回来时的问候」（已核对 strings.xml，`/words` 未收录）；§2.5 禁用词 +4；§六 红线 +2（声音、人群标签） |
