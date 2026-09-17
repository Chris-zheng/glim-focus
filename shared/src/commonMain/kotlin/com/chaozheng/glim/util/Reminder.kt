package com.chaozheng.glim.util

/**
 * 陪伴提醒（v0.3）：每日 20:00 本地通知"它想你了，回来坐 15 分钟吧 🐾"。
 * enabled=true 开启 / false 关闭。平台实现：Android AlarmManager + NotificationChannel；iOS UNUserNotificationCenter。
 */
expect fun scheduleCompanionReminder(enabled: Boolean, catName: String? = null, isEn: Boolean = false)

/** 请求通知权限（Android 13+ 运行时权限；iOS 在 schedule 时一并请求） */
expect fun requestNotificationPermissionIfNeeded()
