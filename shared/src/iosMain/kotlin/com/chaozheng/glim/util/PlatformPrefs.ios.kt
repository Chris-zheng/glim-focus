package com.chaozheng.glim.util

import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
// Kotlin/Native 把 ObjC 类属性 +[NSLocale currentLocale] 生成为 companion 的扩展属性，
// 必须显式导入，否则 NSLocale.currentLocale 解析不到。
import platform.Foundation.currentLocale
import platform.Foundation.languageCode

private val defaults: NSUserDefaults
    get() = NSUserDefaults.standardUserDefaults

actual fun prefsGetString(key: String): String? = defaults.stringForKey(key)

actual fun prefsSetString(key: String, value: String) {
    defaults.setObject(value, forKey = key)
}

actual fun currentSystemLanguage(): String = NSLocale.currentLocale.languageCode ?: "en"
