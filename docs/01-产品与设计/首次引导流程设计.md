# Glim Focus · 首次引导流程设计 v1

> **日期**：2026-08-29 ｜ **原则**：简短文艺、避免说教、避免惩罚、给足鼓励
> **流程**：启动即景 → 引导文案 → 首轮专注（5/10/15 分钟）→ 睁眼命名 → 主页 tips 轮换

---

## 一、流程与文案（中英定稿）

### 1. 启动即景（已有 SplashLayer，不改）
- zh：它刚刚来到你身边（首启）/ 第 X 天，它又在等你
- en：It just came to you / Day X — it's waiting for you again

### 2. 首次引导卡（新 GuideOverlay，启动即景后、首次且未完成引导时显示）

**提示一（主文案）**
- zh：**你的每一分钟专注都不会浪费，都会让小猫长大**
- en：**Every minute you focus is never wasted — it helps the kitten grow**

**提示二（主文案 + 行动）**
- zh：**要开始你的第一轮专注，培育这只可爱的小猫吗？每次不需要太长，但是贵在坚持**
- en：**Shall we start your first session to raise this little cat? It needn't be long — showing up is what matters**
- 按钮 zh：**开始第一轮专注** / en：**Start the first session**
- 跳过 zh：**先随便看看** / en：**Maybe later**（温和跳过，标记完成不再打扰）

### 3. 首轮时长（FocusScreen 首次，未完成引导时）
- 标题 zh：**你想专注多久呢？** / en：**How long would you like to focus?**
- 选项：**5 分钟 / 10 分钟 / 15 分钟**（胶囊显示 5 / 10 / 15；完成一次专注后恢复完整列表 15/25/45/60/90/自由）

### 4. 睁眼命名（EyeOpeningScreen 命名框，文案增强）
- 标题 zh：**你太棒了，看小猫睁眼了** / en：**You did it! The kitten opened its eyes**
- 副提示 zh：**要给它起个名字吗？** / en：**Would you like to name it?**
- 按钮：好的（已有）/ 暂不命名（已有）

### 5. 主页 Tips 轮换（引导完成后，每次打开显示一条，按天轮换）

| # | zh | en |
| :--- | :--- | :--- |
| 1 | 完成特定目标，就可以为你的猫咪解锁专属皮肤 | Reach small goals to unlock exclusive skins for your cat |
| 2 | 你可以读书、学习、画画，暂时远离手机 | Read, study, draw — take a break from your phone |
| 3 | 多久不重要，重要的是从开始坚持到结束 | It's not about how long — it's about staying from start to finish |
| 4 | 中断也没关系，它从不怪你 | It's okay to pause — it never blames you |
| 5 | 每一秒都算数，都会被它记住 | Every second counts — and it remembers |

---

## 二、状态机（prefs）

| key | 值 | 含义 |
| :--- | :--- | :--- |
| `onboarding_done` | "1" | 引导完成（跳过或首次专注完成）；此后不显示引导卡、首轮恢复完整时长列表、主页显示 tips 轮换 |

- 引导卡显示条件：`onboarding_done` 未设
- 首轮时长 5/10/15 显示条件：`onboarding_done` 未设（与引导卡同步）
- tips 显示条件：`onboarding_done` 已设（tipIndex = 今日 epochDay % 5，每天不同）
- 标记时机：引导卡"开始"进入专注 → 首次专注完成（isFirstFocus）→ 写 done；或引导卡"跳过" → 写 done

## 三、视觉

- 引导卡：半透明暖色场景（复用当前形态猫图压暗，**猫完整居中展示不被遮挡**）+ 文案与按钮沉在**底部轻量面板**（不挡猫；用户 2026-09-06 反馈居中提示挡住睡猫、打消开始念头）+ 单主按钮 + 小字跳过；呼吸光晕背景
- 引导文案要点：前两屏须点明产品机制——"你专注的每一分钟 = 陪它长大、它都会记得"（让新用户第一眼理解 app 目的，而不是只看到一只睡猫）
- Tips：首页猫言行区域小字（文艺灰），不与欢迎/回声/留痕抢位（tips 优先级最低）
