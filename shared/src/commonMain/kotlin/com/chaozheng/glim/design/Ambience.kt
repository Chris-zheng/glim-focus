package com.chaozheng.glim.design

import androidx.compose.ui.graphics.Color
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * 氛围光效（《UI 视觉设计规范》§五）：
 * 光感随系统时间昼夜变化——晨曦/日间/暮色/烛光。
 * 深色主题强制夜景；浅色主题按本地时间取时段氛围。
 */
object GlimAmbience {
    /** 返回当前氛围光色（呼吸光晕基色） */
    fun glow(darkTheme: Boolean): Color {
        if (darkTheme) return GlimColors.GlowDark // 夜景：暖金烛光
        return when (hour()) {
            in 6..10 -> GlimColors.AmbienceAmber  // 晨曦暖阳
            in 11..16 -> GlimColors.CreamOrange   // 日间奶油橘
            in 17..19 -> GlimColors.AmbienceSunset // 暮色晚霞
            else -> GlimColors.AmbienceCandle     // 夜晚烛光
        }
    }

    /** 当前本地小时（0-23） */
    fun hour(): Int =
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour
}
