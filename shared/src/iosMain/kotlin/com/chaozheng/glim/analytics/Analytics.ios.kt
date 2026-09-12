package com.chaozheng.glim.analytics

/**
 * iOS：匿名分析**尚未接通** —— 这里是空实现，事件全部丢弃。
 *
 * 现状（2026-09-12 决定，v1.0 首发照此发布）：
 * iOS 端 `app_launch` / `focus_complete` / `share_opened` / `review_requested`
 * 一个都收不到，《市场策略 v2》§八 的判据表在 iOS 上是黑的。
 * 之所以带着这个缺口发版：Apple 开发者账号正在做公司迁移，
 * 迁移窗口内提交不了更新，现在接上也发不出去。
 *
 * TODO(v1.1 接分析)：走 **ktor 直发 PostHog capture 接口**，不要引 posthog-ios。
 *
 *   为什么不引 SDK：`posthog-android` 是 Android 专属产物，iOS 只能走 SPM 引
 *   Swift 版的 posthog-ios —— 那要改 Xcode 工程、多一个二进制依赖和互操作面。
 *   而我们要上报的就是几个事件名加几个字段，不值这个代价。
 *
 *   为什么 ktor 够：`iosMain` 已经有 ktor-client-darwin（Supabase 的网络引擎），
 *   零新增依赖；[AnalyticsConfig] 的 API_KEY 与 HOST 在 commonMain，两端共用。
 *   PostHog capture 就是一个 POST：{api_key, event, distinct_id, properties}。
 *
 *   还需要：自己生成并持久化一个匿名 distinct_id（NSUserDefaults 即可）。
 *   已知取舍：没有批量与离线重试队列，事件量大了要重新评估。
 *   不影响隐私标签 —— 仍然无追踪、无 IDFA，与 Android 侧口径一致。
 */
actual fun analyticsInit() {
    // 见上：v1.1 按 ktor 直发方案接通
}

actual fun analyticsTrack(event: String, properties: Map<String, Any?>) {
    // 见上：v1.1 按 ktor 直发方案接通
}
