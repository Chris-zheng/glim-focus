package com.chaozheng.glim.util

import platform.Foundation.NSUserDefaults

/**
 * iOS 语言覆盖：写入本 app 域的 AppleLanguages。
 *
 * iOS 在解析本地化资源时，会优先读取应用自身 NSUserDefaults 中的 AppleLanguages，
 * 再回落到系统偏好。因此在此处写入即可让 CMP 的资源解析命中目标语言。
 *
 * 实测（iPhone 17 Pro Max，系统语言为简体中文）：
 *   写入 ["en"] 并重启进程后，界面变为英文 —— 方案有效。
 *
 * 限制：**必须重启进程才生效**。iOS 没有公开 API 能在进程内重新绑定
 * 已加载的本地化资源，因此设置页需要明确告知用户"下次启动生效"。
 */
actual fun applyAppLanguage(tag: String): Boolean {
    val defaults = NSUserDefaults.standardUserDefaults
    val bcp47 = bcp47Of(tag)
    if (bcp47 == null) {
        // 跟随系统：移除覆盖，交回系统偏好
        defaults.removeObjectForKey(KEY_APPLE_LANGUAGES)
    } else {
        defaults.setObject(listOf(bcp47), KEY_APPLE_LANGUAGES)
    }
    defaults.synchronize()
    return true // iOS 恒需重启
}

private const val KEY_APPLE_LANGUAGES = "AppleLanguages"
