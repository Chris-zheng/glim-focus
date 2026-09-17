package com.chaozheng.glim.util

import android.app.Activity
import android.view.WindowManager

/** 当前前台 Activity（由 MainActivity 注册，供显示模式切换使用） */
object ActivityHolder {
    @Volatile
    var current: Activity? = null
}

actual fun setFocusDisplayMode(active: Boolean) {
    val activity = ActivityHolder.current ?: return
    activity.runOnUiThread {
        val window = activity.window
        val lp = window.attributes
        // 不再加 FLAG_KEEP_SCREEN_ON：系统按用户设置自动熄屏，熄屏不算离开（见 ScreenLock）。
        // 微光省电（Eco Dim：将屏幕亮度平滑限至 20% 舒适微光，防夜间刺眼且大幅优化 AMOLED 功耗）
        lp.screenBrightness = if (active) 0.20f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        window.attributes = lp
    }
}
