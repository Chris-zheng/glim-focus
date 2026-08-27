package com.chaozheng.glim.util

import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

/** iOS 通知权限在 schedule 时统一请求，这里无需额外处理 */
actual fun requestNotificationPermissionIfNeeded() {}

/**
 * iOS 陪伴提醒：申请通知权限 + 每 24 小时触发一次（首触发 1 秒后，简单方案；
 * 每日固定 20:00 需 Calendar trigger，Mac 构建时完善）。
 */
actual fun scheduleCompanionReminder(enabled: Boolean) {
    val center = UNUserNotificationCenter.currentNotificationCenter()
    center.removePendingNotificationRequestsWithIdentifiers(listOf("companion_reminder"))
    if (!enabled) return

    center.requestAuthorizationWithOptions(
        UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
    ) { granted, _ ->
        if (!granted) return@requestAuthorizationWithOptions
        val content = UNMutableNotificationContent().apply {
            setTitle("它想你了")
            setBody("回来坐 15 分钟吧 🐾")
        }
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
            timeInterval = 24 * 60 * 60.0,
            repeats = true,
        )
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = "companion_reminder",
            content = content,
            trigger = trigger,
        )
        center.addNotificationRequest(request, null)
    }
}
