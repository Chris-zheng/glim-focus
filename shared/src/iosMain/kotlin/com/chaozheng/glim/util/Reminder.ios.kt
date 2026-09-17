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

import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNCalendarNotificationTrigger

/**
 * iOS 陪伴提醒：申请通知权限 + 每日固定 20:00 触发（UNCalendarNotificationTrigger）。
 */
actual fun scheduleCompanionReminder(enabled: Boolean, catName: String?, isEn: Boolean) {
    val center = UNUserNotificationCenter.currentNotificationCenter()
    center.removePendingNotificationRequestsWithIdentifiers(listOf("companion_reminder"))
    if (!enabled) return

    center.requestAuthorizationWithOptions(
        UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
    ) { granted, _ ->
        if (!granted) return@requestAuthorizationWithOptions
        val title = if (isEn) {
            catName?.let { "$it is waiting for you" } ?: "Your cat is waiting for you"
        } else {
            catName?.let { "${it}想你了" } ?: "它想你了"
        }
        val body = if (isEn) {
            "Come sit with me for 15 minutes 🐾"
        } else {
            "回来坐 15 分钟吧 🐾"
        }

        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(body)
        }
        val dateComponents = NSDateComponents().apply {
            setHour(20)
            setMinute(0)
        }
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
            dateMatchingComponents = dateComponents,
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
