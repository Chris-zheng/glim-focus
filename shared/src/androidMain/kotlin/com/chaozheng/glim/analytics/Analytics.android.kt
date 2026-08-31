package com.chaozheng.glim.analytics

import com.posthog.PostHog
import com.posthog.PostHogConfig

/** Android：PostHog SDK（官方，KMP 3.x）。API_KEY 为空时不启动（离线兜底）。 */
actual fun analyticsInit() {
    if (AnalyticsConfig.API_KEY.isBlank()) return
    val config = PostHogConfig(
        apiKey = AnalyticsConfig.API_KEY,
        host = AnalyticsConfig.HOST,
    ).apply {
        // 隐私默认：KMP SDK 不自动采集屏幕/生命周期（captureScreenViews 等已移除），
        // 我们只手动上报核心事件；不启用会话回放与 surveys。
        sessionReplay = false
        surveys = false
    }
    PostHog.setup(config)
}

actual fun analyticsTrack(event: String, properties: Map<String, Any?>) {
    if (!analyticsEnabled || AnalyticsConfig.API_KEY.isBlank()) return
    // SDK 期望 Map<String, Any>?：过滤掉 null 值，避免类型不匹配
    val clean: Map<String, Any> = properties
        .filterValues { it != null }
        .mapValues { it.value!! }
    PostHog.capture(event, properties = clean)
}
