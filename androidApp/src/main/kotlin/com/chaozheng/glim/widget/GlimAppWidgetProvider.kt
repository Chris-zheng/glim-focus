package com.chaozheng.glim.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.RemoteViews
import com.chaozheng.glim.MainActivity
import com.chaozheng.glim.R
import com.chaozheng.glim.domain.widget.WIDGET_CAT_ART_FILE
import com.chaozheng.glim.util.todayEpochDay
import java.io.File

class GlimAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "com.chaozheng.glim.ACTION_WIDGET_UPDATE") {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, GlimAppWidgetProvider::class.java)
            val allWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            for (widgetId in allWidgetIds) {
                updateWidget(context, appWidgetManager, widgetId)
            }
        }
    }

    private fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val prefs = context.getSharedPreferences("glim_widget_prefs", Context.MODE_PRIVATE)
        // 小组件属于 Glim+。未解锁时共享存储里本来就没有真实数据（见 widgetSnapshotFor），
        // 这里只负责把那一格画成"门"而不是一堆 0 —— 0 分钟会被读成"今天没专注"，
        // 那是说谎；说清楚是 Glim+ 内容才诚实。
        val unlocked = prefs.getBoolean("unlocked", false)
        val snapshotDay = prefs.getLong("snapshotEpochDay", 0L)
        val isToday = snapshotDay == todayEpochDay()
        val todayMinutes = if (isToday) prefs.getInt("todayMinutes", 0) else 0
        val catName = prefs.getString("catName", null)?.takeIf { it.isNotBlank() } ?: context.getString(R.string.widget_name_fallback)
        val activeDays = prefs.getInt("activeDays", 0)

        val views = RemoteViews(context.packageName, R.layout.glim_app_widget_small).apply {
            setTextViewText(
                R.id.widget_cat_name,
                if (unlocked) catName else context.getString(R.string.widget_locked_title),
            )
            setTextViewText(
                R.id.widget_today_minutes,
                if (unlocked) context.getString(R.string.widget_minutes, todayMinutes) else "—",
            )
            setTextViewText(
                R.id.widget_subtitle,
                when {
                    !unlocked -> context.getString(R.string.widget_locked_subtitle)
                    activeDays > 0 -> context.getString(R.string.widget_active_days, activeDays)
                    else -> context.getString(R.string.widget_quiet_subtitle)
                },
            )

            // 猫。图由应用侧写进 filesDir（见 WidgetSnapshot.android.kt）——
            // 映射表只在 Kotlin 的 SkinArt.kt 一处，这里只管画。
            // 未解锁时应用会把文件删掉，所以这里拿不到就只能是那只爪印。
            val cat = if (unlocked) catBitmap(context) else null
            if (cat != null) {
                setImageViewBitmap(R.id.widget_cat_image, cat)
                setViewVisibility(R.id.widget_cat_image, android.view.View.VISIBLE)
                setViewVisibility(R.id.widget_cat_art, android.view.View.GONE)
            } else {
                setViewVisibility(R.id.widget_cat_image, android.view.View.GONE)
                setViewVisibility(R.id.widget_cat_art, android.view.View.VISIBLE)
            }

            // 点击小组件启动主页面
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    /**
     * 读共享文件里的那只猫，解码时就降采样。
     *
     * 必须降采样，而且要降得狠：原图 1143×2048，整解是 ~9MB，而 RemoteViews 要
     * 整个塞进一次 Binder 事务（上限 1MB 量级），直接 decodeFile 会抛
     * TransactionTooLargeException —— 不是慢，是整个小组件画不出来。
     * 480px 对一格小组件绰绰有余。
     */
    private fun catBitmap(context: Context): Bitmap? = try {
        val file = File(context.filesDir, WIDGET_CAT_ART_FILE)
        if (!file.exists()) {
            null
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sample > MAX_CAT_PIXEL) sample *= 2
            BitmapFactory.decodeFile(
                file.absolutePath,
                BitmapFactory.Options().apply { inSampleSize = sample },
            )
        }
    } catch (_: Throwable) {
        // 画不出猫就退回爪印，不该让整个小组件挂掉
        null
    }
}

private const val MAX_CAT_PIXEL = 480
