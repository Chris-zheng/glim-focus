# PostHog 分析使用指南（Plume 充分利用 + Glim 从零接入）

> 日期：2026-08-19
> 背景：Plume（`~/Documents/Plume`，项目 id 236776，EU 区域）已集成但产品能力未开全；Glim（本仓库）已埋 6 事件只差项目配置
> 对照基准：`Plume/docs/devops/posthog-setup.md`（配置总览）+ `posthog-v13-audit.md`（代码盘点）

---

## A. Plume：把已集成的 PostHog 真正"用透"

### A1 · 补齐 3 个产品开关（Self-driving 报告已点名）

| 产品 | 开启方式 | 前置 |
|---|---|---|
| **Session Replay** | PostHog → Settings → Session replay → Record user sessions；**SDK 需同步**：`app-dev/src/lib/analytics.ts` 初始化加 `enableSessionRecording: true`（移动端服务端开关不够） | 隐私政策声明"会话录屏" |
| **Error Tracking** | Settings → Error tracking → Enable exception autocapture + SDK 加 exception capture | 无需额外声明 |
| **Support / Conversations** | PostHog 侧边栏 Support → Enable → 接 inbound 渠道（邮箱/Inbox/Slack） | 客服人力 |

> ⚠️ 三个开关都涉及数据采集范围变更，**先更新隐私政策再开**（见 A5）。

### A2 · 建立 4 张核心 Dashboard（把 20 个事件组织成决策资产）

**① 新用户激活漏斗（onboarding）**
```
onboarding_started → onboarding_step_completed → onboarding_completed → goal_selected
```
- 看每步流失率；重点看 `onboarding_completed` 之后是否当天就触发 `learning_activity`
- 这是 Plume 的 Aha 时刻：**完成 onboarding 后第一次有效学习**。建一个 Insight：`首次 learning_activity 距 onboarding_completed 的时间分布`

**② 付费转化漏斗（RevenueCat 事件已接）**
```
paywall_dismissed → purchase_started → purchase_succeeded
```
- 拆 `PaywallSource`（11 个来源）看哪个入口转化最好；`purchase_timeout` / `retry_skipped` 是真实痛点的信号
- 交叉留存：**付费用户 7 日留存 vs 免费用户**（付费是否真的带来回本留存）

**③ 留存看板（核心指标）**
- 以 `app_opened` / `app_foreground` 为主事件，按**首见日（first_seen）**建队列：D0/D1/D7/D30
- 建留存目标线：D1 ≥ 35%、D7 ≥ 15%（语言学习类常见基准，先跑 2 周数据校准）
- **留存分桶看来源**：`screen_view` 的入口 → 学习深度（`practice_completed` 次数）→ 留存，找出"养成习惯"的最短路径

**④ 收入看板**
- 订阅：MRR 估算（`purchase_succeeded` + 周期）、退订无事件时用留存近似
- 事件金额属性：RevenueCat 事件已带 `price` / `period` 之类属性，Insight 里做 SUM/AVG

**⑤ 行为分布（回答"用户在练什么"）**
- `learning_activity` 按活动类型分布、`practice_completed` 每日次数直方图
- 用 SQL 探索（PostHog SQL tab）：如"完成 ≥3 次 practice 的用户，30 日留存 vs <3 次"

### A3 · 数据质量（审计已证明 100% 覆盖，守住即可）

- **事件命名**：保持 snake_case + 动词过去式（`practice_completed`）——已有；新增事件按此约定
- **超级属性**：`app_version` / `app_build` 已在 `identify` 时上报 —— **看版更新后的指标要按版本过滤**（v1.2→v1.3 行为可能突变）
- **属性版本化**：若改事件属性含义，改属性名（如 `duration_s` → `duration_ms`）而非复用同名
- **定期审计**：每次发版跑一遍 `posthog-v13-audit.md` §二 的脚本比对法（AnalyticsEvent union ↔ 代码调用点），防死事件/野事件

### A4 · Experiments（A/B 测试）

- 首批值得测的 2 个：
  1. **Onboarding 步骤数**：4 步 vs 3 步（看 `onboarding_completed` 完成率）
  2. **练习完成后的下一步引导文案**（看 `practice_completed` → 次日留存）
- posthog-react-native 支持 flags + experiments；用 `posthog.getFeatureFlag()` 读变体，事件属性带 `$feature/...` 自动进 funnel

### A5 · 隐私合规（EU 项目，红线）

- 隐私政策更新项：**Session Replay（录屏）、Error Tracking（堆栈）、Support 渠道、第三方（Google/Apple 支付信息不经过 PostHog）**
- 已有 `setAnalyticsOptOut()` 设置页开关 —— **Replay 必须尊重 opt-out**（SDK 的 optOut 会停掉 Replay）
- `disableGeoip: true` 已开 ✅；`distinct_id` 是匿名持久化（SQLite KV），不绑账号 ✅
- Self-driving 的 AI 处理 consent 已 approved —— 保持组织级 consent 有效，否则会话重放分析会停

### A6 · 日常运营节奏（每周 30 分钟）

1. 周一看 4 张 dashboard（激活/付费/留存/行为）
2. 异常信号设**告警**：`app_opened` 环比 -20%、`purchase_succeeded` 归零
3. 每月把 2-3 个"高流失点"转成 Experiments 迭代
4. 版本发布 48h 后，按 `app_version` 对比核心指标（防回归）

---

## B. Glim：从零接入（复用 Plume 全部经验）

### B1 · 创建 PostHog 项目

1. 同一组织（`eu.posthog.com`）下新建项目，命名 `Glim`，**区域 EU**（与 Plume 同组织便于统一看板/权限，项目隔离数据）
2. 项目 Settings → API keys → 复制 `phc_...` key
3. 在 **Self-driving** 里开 3 个产品（同 A1），但**先改代码再开**（见 B3）

### B2 · 配置 env

```bash
# .env（已 gitignore；首次创建可从 .env.example 复制）
EXPO_PUBLIC_POSTHOG_HOST=https://eu.i.posthog.com
EXPO_PUBLIC_POSTHOG_KEY=phc_xxx
```

### B3 · 需改的 3 处代码（对照 Plume 最佳实践）

| # | 当前（`src/analytics/index.ts` / `App.tsx`） | 建议改为 |
|---|---|---|
| 1 | `disableGeoip: false`（App.tsx:67） | `disableGeoip: true`（隐私，与 Plume 一致） |
| 2 | `POSTHOG_HOST/KEY` 仅 env 读取，无 fallback | 加硬编码 fallback（client key 公开设计，无 .env 的 CI 也能上报）——照抄 Plume `analytics.ts:12-14` |
| 3 | 无 `screen_view` 事件 | 在 `useGlim.setScreen` 处统一打点 `screen_view, { screen }`（一次覆盖全部 9 屏） |

> 可选（对齐 Plume）：`app_foreground`（AppState active）、`app_background`；持久化 distinct_id 用现有 `meta` 表（posthog-react-native 默认自动生成并持久化匿名 ID，可不改）

### B4 · 事件清单

**现有 6 个（PRD §13 闸门对齐）**：
| 事件 | 用途 |
|---|---|
| `session_started` | 专注开始（计划时长） |
| `session_completed` / `session_interrupted` | 完成率 / 中断率（§13 核心） |
| `onboarding_ceremony` | 首日漏斗（睁眼仪式） |
| `branch_panel_click` | 分支面板探索 |
| `return_welcome_shown` | 回归时刻（48h/7d/30d 回流） |

**建议补充（对照 Plume 模式）**：
- `screen_view`（B3 #3）—— 无它无法做任何漏斗
- `app_foreground` / `app_opened` —— 留存看板的 D 系分母
- `settings_updated`（改了时长/名字/主题）—— 配置行为
- 后续接 RevenueCat 后：`purchase_started/succeeded`（与 Plume 同一套命名）

**Glim 特有看板（接入后立刻建）**：
1. **首日完成漏斗**：`onboarding_ceremony` → 当天 `session_completed` → 次日 `app_opened`（D1 留存）
2. **专注完成率**：`session_started` → `session_completed`（目标 ≥70%，中断用 `session_interrupted` 归因）
3. **回归漏斗**：`return_welcome_shown`（tier 属性）→ 当次 `session_started`（回归是否促成再专注）
4. **分支成长**：`branch_panel_click` → 对应分支专注

### B5 · 两个必须处理的合规冲突

1. **⚠️ App Store 描述写了 "No tracking"**（`APP-STORE-METADATA.md` 描述里 "No account. No cloud. No tracking."）
   - 接 PostHog 后此句**不再成立**，必须改为如实声明，例如：
     > "No account. No cloud for your data. We use privacy-friendly, anonymous analytics (EU-hosted) to improve the app."
   - 中文版同样改：「数据只存设备；仅用匿名聚合分析（EU 托管）改进产品」
2. **隐私政策 URL**（App Store 必填）：需声明 PostHog 采集（匿名 ID、事件、可选录屏）与 opt-out 方式。Glim 目前**无 opt-out 开关**，建议补一个（设置页，照抄 Plume `setAnalyticsOptOut`）

---

## C. 两者共用的 PostHog 后台清单

- [ ] 组织级 AI 处理 consent 确认（Self-driving 前提）
- [ ] Session Replay：服务端开关 + SDK `enableSessionRecording`（Plume 待做 / Glim 新做时一次开对）
- [ ] Error Tracking：服务端 + SDK 异常捕获
- [ ] 4 张 dashboard（激活/付费/留存/行为）—— Plume 立即可建；Glim 补齐事件后建
- [ ] 告警 3 条（活跃骤降 / 付费归零 / 完成率跌破阈值）
- [ ] 隐私政策双端更新（录屏/异常/匿名声明 + opt-out 入口）
- [ ] 发版流程加一条：`posthog-v13-audit.md` §二 的脚本比对（防死事件）
