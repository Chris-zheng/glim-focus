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
        if (active) {
            // 常亮 + 微光省电（Eco Dim：亮度降到 60%，AMOLED 省电显著）
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val lp = window.attributes
            lp.screenBrightness = 0.6f
            window.attributes = lp
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val lp = window.attributes
            lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            window.attributes = lp
        }
    }
}
