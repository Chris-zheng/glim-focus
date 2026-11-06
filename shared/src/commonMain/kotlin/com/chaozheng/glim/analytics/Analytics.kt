package com.chaozheng.glim.analytics

/**
 * 匿名行为分析（PostHog）。
 *
 * 隐私原则：
 * - 仅采集行为事件（启动/专注/屏幕），**不采集任何内容**（专注主题、日记句子、邮箱等）
 * - 用户可在设置页关闭"帮助改进 Glim"（[analyticsEnabled]），关闭后不再上报
 * - 与"完全离线"的隐私承诺差异：分析默认开启但可关闭；商店声明与隐私政策已同步标注
 */
object AnalyticsConfig {
    /**
     * PostHog **Project** API Key（phc_ 前缀）——这一类设计上就是要嵌进客户端的，写死无妨。
     * 不要换成 phx_ 开头的 Personal API Key：那一类等同账号凭据，
     * 打进 APK/ipa 后任何人反编译即可取得，能读写整个 PostHog 账号。
     * 为空则不启动 SDK。
     */
    const val API_KEY = "phc_xTT9aLeZQeWEdd3KyW9aHMfScpEcsbCvJpoAMvZJNWCo"

    /** PostHog host（US 云为 https://us.i.posthog.com） */
    const val HOST = "https://us.i.posthog.com"
}

/** 是否允许上报（设置页开关控制，默认 true） */
var analyticsEnabled: Boolean = true

/** 事件名 */
object AnalyticsEvents {
    const val APP_LAUNCH = "app_launch"
    const val SCREEN_VIEW = "screen_view"
    const val FOCUS_START = "focus_start"
    const val FOCUS_COMPLETE = "focus_complete"
    const val FOCUS_INTERRUPTED = "focus_interrupted"
    const val ONBOARDING_DONE = "onboarding_done"
    const val DIARY_VIEW = "diary_view"
    const val LETTER_OPEN = "letter_open"
    /** 用户给今天留了一句话（只记长度，不记内容） */
    const val DIARY_NOTE_SAVED = "diary_note_saved"
    /** 用户修正/删除一条误记会话（只带时长，不带内容） */
    const val SESSION_UPDATED = "session_updated"
    const val SESSION_DELETED = "session_deleted"
    const val SETTINGS_OPEN = "settings_open"

    // ---------------- 激活漏斗（Stage 0） ----------------
    //
    // 每个 first_* 只在本地第一次发生时发一次；普通事件同时带 first=true/false，
    // 这样既能看“第一次有没有发生”，也能看“第 N 次还回不回来”。
    // 所有激活事件都带 days_since_install。

    const val FIRST_FOCUS_START = "first_focus_start"
    const val FIRST_FOCUS_COMPLETE = "first_focus_complete"
    /** 第一次在屏幕上读到猫为这次专注写下的那句话（结算或首页） */
    const val FIRST_MEMORY_SEEN = "first_memory_seen"
    const val FIRST_DIARY_VIEW = "first_diary_view"
    const val FIRST_LETTER_OPEN = "first_letter_open"
    const val FIRST_SHARE_OPEN = "first_share_open"
    const val FIRST_PAYWALL_VIEW = "first_paywall_view"

    /**
     * 分享是这个 app 唯一的零成本获客回路，此前完全没有埋点 ——
     * 卡片有没有被发出去、哪个屏在发，都无从知道。
     *
     * 只记「打开了分享面板」这一个事实：系统分享面板在两个平台上都没有可靠的
     * 「用户真的发出去了」回调（iOS 的 UIActivityViewController 有 completion，
     * Android 的 chooser 没有）。所以不设 share_completed —— 一个会骗人的指标
     * 比没有指标更糟。
     */
    const val SHARE_OPENED = "share_opened"

    /** 分享失败（出图异常 / 面板打不开）。这个必须是 0，否则说明回路是断的 */
    const val SHARE_FAILED = "share_failed"

    /** 请求过评分弹窗（含平台自己决定不弹的情况） */
    const val REVIEW_REQUESTED = "review_requested"

    // ---------------- Glim+ 付费墙（T3） ----------------
    //
    // 三个事件回答的是同一个问题的三段：有多少人看见了、有多少人按了、有多少人来恢复。
    // **不设 purchase_success** —— 成交只以 RevenueCat / 商店后台为准，
    // 客户端自己记一个"成功"会与真实账目打架，而打架时永远是客户端错。

    /** 付费墙真的显示出来了。property: surface（从哪一屏来） */
    const val PAYWALL_VIEW = "paywall_view"

    /** 按下了购买按钮（不代表买成了） */
    const val PAYWALL_PURCHASE_TAP = "paywall_purchase_tap"

    /** 按下了恢复购买 */
    const val PAYWALL_RESTORE_TAP = "paywall_restore_tap"

    // ---------------- D1–D7 每日节拍（domain/beat） ----------------
    //
    // 命名与上面一致：事件名 = 节拍发生了什么。
    // 每个节拍两个事件：_shown（真的显示出来了）与动作类（用户用它做了什么）。
    // 只看 _shown 会高估效果 —— 真正的信号是"显示了之后他有没有动手"。

    const val BEAT_D2_SHOWN = "beat_d2_shown"
    /** D2 的一键「和上次一样」被按下 */
    const val BEAT_D2_RESUME_USED = "beat_d2_resume_used"

    const val BEAT_D3_SHOWN = "beat_d3_shown"

    const val BEAT_D4_SHOWN = "beat_d4_shown"

    const val BEAT_D5_SHOWN = "beat_d5_shown"

    const val BEAT_D6_SHOWN = "beat_d6_shown"
    /** D6「猫的一天」被分享 */
    const val BEAT_D6_SHARED = "beat_d6_shared"

    const val BEAT_D7_SHOWN = "beat_d7_shown"
    /** D7 从节拍直接进了日记（那封信） */
    const val BEAT_D7_DIARY_OPENED = "beat_d7_diary_opened"
}

/** 初始化分析（App 启动时调用；API_KEY 为空则跳过） */
expect fun analyticsInit()

/** 上报事件（analyticsEnabled=false 或未初始化时忽略） */
expect fun analyticsTrack(event: String, properties: Map<String, Any?> = emptyMap())

/** 便捷：启用/关闭分析（设置页调用） */
fun analyticsSetEnabled(enabled: Boolean) {
    analyticsEnabled = enabled
}
