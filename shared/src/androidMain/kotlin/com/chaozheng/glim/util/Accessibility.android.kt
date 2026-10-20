package com.chaozheng.glim.util

import android.provider.Settings
import com.chaozheng.glim.data.appContext

/**
 * Android 没有「减弱动态效果」开关，用动画时长缩放代替：
 * 用户把它调到 0 就是明确表达"我不要动效"。
 */
actual fun systemReduceMotionEnabled(): Boolean = runCatching {
    Settings.Global.getFloat(
        appContext.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    ) == 0f
}.getOrDefault(false)
