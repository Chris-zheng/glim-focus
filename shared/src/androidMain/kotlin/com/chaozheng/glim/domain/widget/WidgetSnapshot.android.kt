package com.chaozheng.glim.domain.widget

import android.content.Context
import android.content.Intent
import com.chaozheng.glim.data.appContext
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.ui.skins.catDisplayImagePath
import java.io.File

actual fun syncWidgetSnapshot(snapshot: WidgetSnapshot) {
    try {
        val prefs = appContext.getSharedPreferences("glim_widget_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putInt("todayMinutes", snapshot.todayMinutes)
            .putInt("formLevel", snapshot.formLevel)
            .putString("catName", snapshot.catName)
            .putBoolean("awakened", snapshot.awakened)
            .putString("todaySentence", snapshot.todaySentence)
            .putInt("activeDays", snapshot.activeDays)
            .putLong("lastUpdatedMillis", snapshot.lastUpdatedMillis)
            .putLong("snapshotEpochDay", snapshot.snapshotEpochDay)
            .putBoolean("unlocked", snapshot.unlocked)
            .apply()

        notifyWidgets()
    } catch (_: Throwable) {
        // 允许测试环境无 appContext 时静默容错
    }
}

actual suspend fun syncWidgetCatArt(snapshot: WidgetSnapshot) {
    try {
        // Android 这边小组件和应用同一个进程、同一个 APK，本来能直接读 composeResources。
        // 仍然落成文件，是因为 AppWidgetProvider 是 BroadcastReceiver，没有协程上下文，
        // 而 Res.readBytes 是 suspend —— 读图这一步必须发生在应用侧。
        val file = File(appContext.filesDir, WIDGET_CAT_ART_FILE)
        val prefs = appContext.getSharedPreferences("glim_widget_prefs", Context.MODE_PRIVATE)

        if (!snapshot.unlocked) {
            file.delete()
            prefs.edit().remove(KEY_WIDGET_CAT_ART).apply()
            return
        }

        val path = catDisplayImagePath(snapshot.formLevel, snapshot.awakened, snapshot.skinId)
        if (prefs.getString(KEY_WIDGET_CAT_ART, null) == path && file.exists()) return

        val bytes = Res.readBytes(path)
        if (bytes.isEmpty()) return
        file.writeBytes(bytes)
        prefs.edit().putString(KEY_WIDGET_CAT_ART, path).apply()
        notifyWidgets()
    } catch (_: Throwable) {
        // 静默容错：图没写成只是桌面上少一只猫
    }
}

private fun notifyWidgets() {
    val intent = Intent("com.chaozheng.glim.ACTION_WIDGET_UPDATE").apply {
        setPackage(appContext.packageName)
    }
    appContext.sendBroadcast(intent)
}
