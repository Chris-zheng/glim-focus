package com.chaozheng.glim.util

import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults

private val defaults: NSUserDefaults
    get() = NSUserDefaults.standardUserDefaults

actual fun prefsGetString(key: String): String? = defaults.stringForKey(key)

actual fun prefsSetString(key: String, value: String) {
    defaults.setObject(value, forKey = key)
}

actual fun currentSystemLanguage(): String = NSLocale.currentLocale.languageCode ?: "en"
