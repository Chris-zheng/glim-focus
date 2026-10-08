package com.chaozheng.glim.analytics

import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import platform.Foundation.NSUUID

/**
 * iOS 匿名分析：**ktor 直发 PostHog capture 接口**（2026-09-12 拍板的 C 方案）。
 *
 * 为什么不引 posthog-ios：那要走 SPM、改 Xcode 工程、多一个二进制依赖与互操作面，
 * 而我们要发的只是几个事件名加几个数值字段。`iosMain` 本来就有 ktor-client-darwin
 * （Supabase 的网络引擎），零新增依赖。
 *
 * 隐私口径与 Android 侧一致：只发行为事件，不发任何用户内容；
 * 设置页关掉「帮助改进 Glim」后一个请求都不发；无 IDFA、无追踪。
 *
 * **已知取舍**（明确不做）：没有批量上报、没有离线重试队列。
 * 发失败就丢，不重试、不落盘 —— 分析数据的价值不值得为它引入一套本地队列，
 * 更不值得让它有机会拖慢或拖垮主流程。事件量级变大后再重新评估。
 */

private const val KEY_DISTINCT_ID = "analytics_distinct_id"

/** 匿名设备标识：首次生成后持久化。与 IDFA 无关，不可用于跨 app 追踪。 */
private fun distinctId(): String {
    prefsGetString(KEY_DISTINCT_ID)?.let { if (it.isNotBlank()) return it }
    val fresh = NSUUID().UUIDString()
    prefsSetString(KEY_DISTINCT_ID, fresh)
    return fresh
}

private val client: HttpClient by lazy { HttpClient(Darwin) }

/** 上报用的独立作用域：SupervisorJob 保证单次失败不影响后续事件。 */
private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

actual fun analyticsInit() {
    if (AnalyticsConfig.API_KEY.isBlank()) return
    // 提前把 distinct_id 落盘，避免首个事件与后续事件落在两个 id 上
    distinctId()
}

actual fun analyticsTrack(event: String, properties: Map<String, Any?>) {
    if (!analyticsEnabled || AnalyticsConfig.API_KEY.isBlank()) return
    val body = buildCaptureBody(
        apiKey = AnalyticsConfig.API_KEY,
        event = event,
        distinctId = distinctId(),
        properties = properties,
        timestampIso = Clock.System.now().toString(),
    )
    scope.launch {
        try {
            client.post("${AnalyticsConfig.HOST}/capture/") {
                contentType(ContentType.Application.Json)
                setBody(body)
            }
        } catch (_: Throwable) {
            // 分析失败必须静默：它永远不该影响用户正在做的事
        }
    }
}
