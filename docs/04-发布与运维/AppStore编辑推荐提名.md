# App Store 编辑推荐提名（Featuring Nomination）· Glim Focus

> 2026-10-03 建。提交入口：**App Store Connect → 你的 App → 功能推荐（Nominations）→ 新建提名**。
> 文案来源：《最终宣发文案》§3.11 与 §2.3 事实口径；数字**只用 §2.3 表里的**，不要临场改写。
> 带 `【核对】` 的字段按打开表单时的实际字段调整 —— 表单是 JS 渲染的，字段名会变。

## 〇、提名什么、什么时候提

| | 内容 |
| :--- | :--- |
| 提名类型 | **New App / 新应用**【核对类型名】 |
| 时机 | **立刻**。app 已于 2026-10-03 上架，新应用的编辑窗口很短；Apple 建议至少提前两周，但「新应用」这件事本身就是提名理由，晚交不如早交 |
| 下一次提名 | v1.1 商业化版本（买断 + 氛围包 + 拍立得分享）发布前 2–4 周，按 App Enhancements 再提一次 |

## 一、事实卡（提名里出现的每个数字都在这里）

| 项 | 值 | 来源 |
| :--- | :--- | :--- |
| App Store ID | `6803034794` | `/dl/ios` 跳转实测（10-03） |
| 名称 | Glim Focus: Cat Timer & Diary | App Store 实测（2026-11-01 改名，见《提审文案》§十四） |
| 版本 / 上架日 | 1.0 / **2026-10-03** | iTunes Lookup（10-03） |
| 价格 | 免费，无广告 | §2.3 |
| 内购 | **「首个版本没有内购」** —— 不要写「没有内购」 | §2.3（v1.1 会有买断） |
| 账号 | 不需要注册 | §2.3 |
| 皮肤 | **14 款**，全部靠专注赚取 | §2.3；代码核实：`SkinCatalog` 15 条中 1 条是缅因猫本体（`isDefaultForm`，非收集品） |
| 句子 | **96 句**（`/words`，中英各一套） | §2.3 |
| 意图 / 时长 | 6 种意图；15 / 25 / 45 / 60 / 90 分钟 + 自由计时 | §2.3 |
| 平台 | iPhone + iPad（`TARGETED_DEVICE_FAMILY = 1,2`） | 工程核实 |
| 语言 | 界面中英双语 | 工程核实 |

## 二、表单可粘贴内容（英文）

### Nomination name【内部识别用】

```
Glim Focus 1.0 — a focus app that writes you a diary instead of a streak
```

### Short description

```
Glim Focus is a focus timer with a watercolour cat that keeps you company.
It never nags and never scores you. After each session the cat writes one
line about something it noticed, and once a week it writes you a letter.
```

### Detailed description / Why this should be featured

```
Most companion focus apps punish you for stopping: a tree dies, a streak
breaks, a number resets. Glim Focus is built on the opposite rule. Missing a
day costs nothing. The cat is still there, in the same place, when you come
back.

What it does

You pick an intent — study, deep work, reading, coding, creative, meditation
— and a length: 15, 25, 45, 60 or 90 minutes, or an open-ended timer. The cat
breathes on screen while the time passes. When the session ends, it writes one
line in its diary about what it noticed:

"You knocked your cup when you stood up. I heard it."
"The window was open. The morning air was cool. You left it."

There are 96 such lines, an English set and a Chinese set, and recent ones are
not repeated. Once a week the cat writes a short letter — addressed, on
purpose, to whoever came least that week.

What makes it different

- Nothing in the app can be bought. The cat grows through four forms and
  unlocks 14 watercolour coats, and every one of them is earned with focus
  time you actually completed. This release has no in-app purchases.
- Screen-off is not leaving. Lock your phone during a session and the
  countdown keeps running — the app only treats it as leaving when you switch
  to another app, and even then it allows a 20-second grace period.
- No account, no ads, no sign-up. The diary stays on the device and is never
  uploaded to us. Anonymous usage statistics can be switched off in Settings.
- Hand-drawn watercolour illustrations, refined with AI. Titles are set in
  LXGW WenKai, an open-source typeface.
- Built by one person, in English and Simplified Chinese, for iPhone and iPad.

The diary is the part people keep. It is the only thing in the app that could
not be copied from another timer, because it is written in the cat's voice
about your room, not about your productivity.
```

### Localization【若表单有此项】

```
Interface: English and Simplified Chinese.
Diary and letters: a separate set written in each language, not translated.
Store listing: English and Simplified Chinese.
```

### Accessibility【若表单有此项 —— 只写做到的】

```
Primary controls meet a 10.7:1 contrast ratio. Light and dark appearance are
both supported and follow the system setting. Text scales with the system
Dynamic Type setting.
```

### 无障碍验证记录（2026-10-03 实测）

在 iPhone 17 Pro 模拟器上用 **当前 main 构建**逐项验的，不是凭印象：

| 项 | 结果 | 依据 |
| :--- | :--- | :--- |
| 对比度 | ✅ 可写 | 主按钮 10.7:1（既有记录） |
| 深浅色 | ✅ 可写 | 跟随系统设置 |
| **动态字体** | ✅ **可写**（见下方限制） | `simctl ui content_size` 实测：从 `large` 调到 `extra-extra-extra-large`，文字确实跟着放大、换行重排，版面完好 |
| **VoiceOver** | ⚠️ **暂不写** | 仅代码核实：图标按钮（成就 / 设置 / 返回）有 `contentDescription`；图标 + 文字的控件由文字承载；猫插画按装饰处理（`null`）。**运行时没验** —— 模拟器工具的无障碍树功能当前不可用 |
| **减弱动态效果** | ❌ **不能写** | 代码里**零处**读取该设置（`UIAccessibility` / `reduceMotion` 全无命中），而 `FocusScreen` 有 8 处动画 API。开了 Reduce Motion，呼吸与淡入淡出照常运行 |

> **⚠️ 实测发现一个缺陷**：在**无障碍字号档位**（`accessibility-extra-extra-extra-large`）下，
> 首页主按钮的文字从「Start Focus」被截成「Start」，「Kitten · Maine Coon」顶到屏幕右缘。
> 常规最大档（`extra-extra-extra-large`）完全正常。
>
> 这不影响「文字跟随系统字号」这句话的真实性，但**编辑真的会把字号拉到最大来看**。
> 建议在 v1.1 修（按钮文字允许换行或缩放），修完再把无障碍这段写满。

### Assets / links【若表单有此项】

```
App Store: https://apps.apple.com/app/id6803034794
Website:   https://glim-app.online
The sentences the cat can write: https://glim-app.online/words
Privacy:   https://glim-app.online/privacy
```

## 三、中文备注（**本次提交不使用** —— 2026-10-03 定：先只交英文版）

> 留着给两种场合：表单日后出现中国区字段，或与中国区编辑直接沟通时。

```
Glim Focus 是一只住在手机里的猫。它不催促、不打分，断一天不会失去任何东西；
唯一的"成长"来自真正完成的专注时长，成长与皮肤都无法用钱购买。

它与其他专注工具的区别是它写日记：每次专注结束后，猫会写下一句它注意到的事 ——
「你起身时碰了一下杯子，我听见了。」这类句子共 96 句，中英各一套，近期用过的不会重复；
每周还会写一封信，写给那一周来得最少的人。

专注期间熄屏不算离开，倒计时照走；只有切到别的应用才算，且有 20 秒宽容。

插画为水彩风格，手绘 + AI 优化（14 款皮肤）；标题字体使用开源的霞鹜文楷。
一人独立开发，首个版本无账号、无广告、无内购。支持 iPhone 与 iPad。
```

## 四、不能写进提名的话（红线）

| 不写 | 为什么 | 改写 |
| :--- | :--- | :--- |
| 「没有内购」（不带版本限定） | v1.1 就会有买断 | 「首个版本没有内购」 |
| 「没有连续记录 / no streaks」 | 成就页仍有「相伴 N 个晨昏」 | 「断一天不会失去任何东西」 |
| 任何竞品名（Forest、Duolingo…） | 红线 | 只说我们不做什么 |
| 暗讽竞品机制（「不会让树枯死」） | 一眼可辨即等同点名 | 只讲我们的猫 |
| 声景 / 白噪音 / 小组件 / 灵动岛 / 跨端同步 | **v1.0 全都没有**（代码里零音频） | 不提 |
| 「纯手绘」或「AI 生成」单说一半 | 口径必须完整 | 「手绘 + AI 优化」 |
| ADHD-friendly 之类的临床标签 | 无依据的群体承诺 | 「不会让你愧疚的陪伴」 |
| 开发时长（「做了两年」） | F-3 | 只写「一人独立开发」 |
| 任何未验证的无障碍能力 | 向编辑做不可兑现的承诺 | 只写对比度与深浅色 |

## 五、提交后

- Apple **不会回复**提名结果，入选与否只能从「App Store 今日/精选」或后台的推荐数据里看到。
- 提名不占用审核资源，也不影响版本审核。
- 若 v1.1 定档，在发布前 2–4 周按 App Enhancements 再提一次，届时可以写买断、氛围包与拍立得分享卡。

## 六、提交前要你确认的三件

1. ~~截图是否已是线上版本~~ —— ✅ **已确认是线上版本**（2026-10-03）。
2. ~~无障碍验了哪几项~~ —— ✅ **已逐项实测（2026-10-03）**，结果见 §二 的验证记录。提名里写对比度 + 深浅色 + 动态字体；VoiceOver 与减弱动态效果**不写**。
3. ~~中文备注怎么用~~ —— ✅ **本次只交英文版**，中文段留后（见 §三）。
