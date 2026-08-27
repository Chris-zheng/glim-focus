package com.chaozheng.glim.util

/** 轻量本地偏好（设备级，不同步） */
expect fun prefsGetString(key: String): String?

expect fun prefsSetString(key: String, value: String)

/** 当前系统语言（"zh" / "en" / 其他，取语言代码） */
expect fun currentSystemLanguage(): String
