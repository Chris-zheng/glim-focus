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
    const val SETTINGS_OPEN = "settings_open"
}

/** 初始化分析（App 启动时调用；API_KEY 为空则跳过） */
expect fun analyticsInit()

/** 上报事件（analyticsEnabled=false 或未初始化时忽略） */
expect fun analyticsTrack(event: String, properties: Map<String, Any?> = emptyMap())

/** 便捷：启用/关闭分析（设置页调用） */
fun analyticsSetEnabled(enabled: Boolean) {
    analyticsEnabled = enabled
}
