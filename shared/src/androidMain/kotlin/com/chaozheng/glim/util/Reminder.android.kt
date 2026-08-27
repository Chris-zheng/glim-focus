package com.chaozheng.glim.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.chaozheng.glim.data.appContext

/** 通知渠道 id */
const val REMINDER_CHANNEL_ID = "companion_reminder"

/** Android 13+ 通知运行时权限 */
actual fun requestNotificationPermissionIfNeeded() {
    val ctx = appContext
    val activity = ActivityHolder.current ?: return
    if (Build.VERSION.SDK_INT >= 33) {
        if (ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            activity.requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
    }
}

/** 陪伴提醒接收器：到点发本地通知 */
class CompanionReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val channelId = REMINDER_CHANNEL_ID
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                channelId,
                "陪伴提醒",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "它想你时，轻轻唤你一声"
            }
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("它想你了")
            .setContentText("回来坐 15 分钟吧 🐾")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(20260827, notification)
    }
}

/** 每日 20:00 陪伴提醒（setInexactRepeating，避免精确闹钟权限） */
actual fun scheduleCompanionReminder(enabled: Boolean) {
    val ctx = appContext
    val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(ctx, CompanionReminderReceiver::class.java)
    val pi = PendingIntent.getBroadcast(
        ctx,
        0,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    if (!enabled) {
        am.cancel(pi)
        return
    }
    val cal = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 20)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) {
            add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
    }
    am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY, pi)
}
