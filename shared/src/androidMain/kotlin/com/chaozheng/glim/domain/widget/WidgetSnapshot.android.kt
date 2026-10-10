package com.chaozheng.glim.domain.widget

import android.content.Context
import android.content.Intent
import com.chaozheng.glim.data.appContext

actual fun syncWidgetSnapshot(snapshot: WidgetSnapshot) {
    try {
        val prefs = appContext.getSharedPreferences("glim_widget_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putInt("todayMinutes", snapshot.todayMinutes)
            .putInt("formLevel", snapshot.formLevel)
            .putString("catName", snapshot.catName)
            .putBoolean("awakened", snapshot.awakened)
            .putString("todaySentence", snapshot.todaySentence)
            .putInt("currentStreakDays", snapshot.currentStreakDays)
            .putLong("lastUpdatedMillis", snapshot.lastUpdatedMillis)
            .putBoolean("unlocked", snapshot.unlocked)
            .apply()

        val intent = Intent("com.chaozheng.glim.ACTION_WIDGET_UPDATE").apply {
            setPackage(appContext.packageName)
        }
        appContext.sendBroadcast(intent)
    } catch (_: Throwable) {
        // 允许测试环境无 appContext 时静默容错
    }
}
