package com.chaozheng.glim.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** 品牌色板：暖色极简，与四大氛围光效同源 */
object GlimColors {
    val WarmAmber = Color(0xFFE8B46A)     // 晨曦暖阳
    val SunsetGlow = Color(0xFFE08E6A)    // 暮色晚霞
    val MidnightDeep = Color(0xFF2E3A55)  // 静谧深蓝
    val CandleCozy = Color(0xFFF2C78F)    // 烛光柔和
    val CatCream = Color(0xFFF7EFE3)      // 猫咪奶油（浅色背景）
    val CatInk = Color(0xFF3A322B)        // 猫咪墨（文字）
    val PurrPink = Color(0xFFF2A6B4)      // 爱心 / 呼噜
}

/** 动效参数（与 v1.2 文档一致） */
object GlimMotion {
    const val BreathMinMs = 1200L          // 呼吸光晕最小周期
    const val BreathMaxMs = 1800L          // 呼吸光晕最大周期
    const val PurrMs = 600L                // 呼噜动画
    const val HoldToExitMs = 5000L         // 5 秒长按安全结算
    const val GracePeriodMs = 20_000L      // 20 秒宽容保护
}

@Composable
fun GlimTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = GlimColors.WarmAmber,
            background = GlimColors.MidnightDeep,
            surface = GlimColors.MidnightDeep,
            onBackground = GlimColors.CatCream,
        )
    } else {
        lightColorScheme(
            primary = GlimColors.WarmAmber,
            background = GlimColors.CatCream,
            surface = GlimColors.CatCream,
            onBackground = GlimColors.CatInk,
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
