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
        val isEn = intent.getBooleanExtra("is_en", false)
        val catName = intent.getStringExtra("cat_name")?.takeIf { it.isNotBlank() }

        val title = if (isEn) {
            catName?.let { "$it is waiting for you" } ?: "Your cat is waiting for you"
        } else {
            catName?.let { "${it}想你了" } ?: "它想你了"
        }
        val contentText = if (isEn) {
            "Come sit with me for 15 minutes 🐾"
        } else {
            "回来坐 15 分钟吧 🐾"
        }
        val channelName = if (isEn) "Companion Reminder" else "陪伴提醒"
        val channelDesc = if (isEn) "A gentle nudge when it misses you" else "它想你时，轻轻唤你一声"

        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = channelDesc
            }
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }

        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = if (launchIntent != null) {
            PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        } else null

        // 通知小图标必须是**单色 alpha** 的 drawable：系统只取它的 alpha 通道并统一着色，
        // 直接传启动图标（自适应 mipmap，彩色带背景层）会被渲染成一个白块。
        // 资源随 shared 库合并进应用，所以按名字取 —— 跨模块引用 R 类不可移植。
        val smallIcon = context.resources
            .getIdentifier("ic_notification", "drawable", context.packageName)
            .takeIf { it != 0 }
            ?: android.R.drawable.ic_lock_idle_alarm
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(smallIcon)
            .setContentTitle(title)
            .setContentText(contentText)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        if (contentPendingIntent != null) {
            builder.setContentIntent(contentPendingIntent)
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(20260827, builder.build())
    }
}

/** 每日 20:00 陪伴提醒（setInexactRepeating，避免精确闹钟权限） */
actual fun scheduleCompanionReminder(enabled: Boolean, catName: String?, isEn: Boolean) {
    val ctx = appContext
    val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(ctx, CompanionReminderReceiver::class.java).apply {
        putExtra("is_en", isEn)
        putExtra("cat_name", catName)
    }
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
