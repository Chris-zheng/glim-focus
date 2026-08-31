package com.chaozheng.glim.analytics

/**
 * iOS：PostHog iOS SDK 接入点。
 * TODO(Mac 验证)：posthog-ios SPM 依赖 + PostHogSDK.setup；当前占位（API_KEY 空时不启动）。
 */
actual fun analyticsInit() {
    // PostHog iOS SDK 待 Mac 集成（pod/SPM：posthog-ios）
}

actual fun analyticsTrack(event: String, properties: Map<String, Any?>) {
    // iOS 上报待 Mac 集成后启用
}
