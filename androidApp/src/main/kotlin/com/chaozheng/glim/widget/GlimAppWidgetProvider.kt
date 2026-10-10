package com.chaozheng.glim.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.chaozheng.glim.MainActivity
import com.chaozheng.glim.R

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
        val todayMinutes = prefs.getInt("todayMinutes", 0)
        val catName = prefs.getString("catName", null)?.takeIf { it.isNotBlank() } ?: "Glim 专注猫"
        val streakDays = prefs.getInt("currentStreakDays", 0)

        val views = RemoteViews(context.packageName, R.layout.glim_app_widget_small).apply {
            setTextViewText(R.id.widget_cat_name, catName)
            setTextViewText(R.id.widget_today_minutes, "$todayMinutes 分钟")
            setTextViewText(
                R.id.widget_subtitle,
                if (streakDays > 0) "已相伴 $streakDays 天" else "温和专注，静静陪伴"
            )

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
}
