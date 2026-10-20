package com.chaozheng.glim.design

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * 呼吸光晕：径向暖光按 1200~1800ms 周期平滑律动（《UI 视觉设计规范》§五）
 * 全屏/局部通用；glowColor 随主题传日/夜暖金光，intensity 随形态/场景调整。
 */
@Composable
fun BreathingGlow(
    intensity: Float,
    glowColor: Color,
    modifier: Modifier = Modifier,
    /**
     * 呼吸周期。专注页必须与猫的缩放周期传同一个值 ——
     * 此前光晕固定 1.8s 而猫是 3s，两者速率相差近两倍会互相打拍，
     * 是"看久了觉得死板/烦躁"的来源之一。
     */
    periodMs: Long = GlimMotion.BreathMaxMs,
) {
    val reduceMotion = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "breath")
    val alpha by transition.animateFloat(
        initialValue = 0.16f * intensity,
        targetValue = 0.42f * intensity,
        animationSpec = infiniteRepeatable(
            animation = tween(periodMs.toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )
    val scale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(periodMs.toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowScale",
    )
    // 减弱动态效果：光晕停在中间亮度与原尺寸，不再一呼一吸
    val a = MotionPolicy.pulseAlpha(0.16f * intensity, 0.42f * intensity, reduceMotion, alpha)
    val s = if (reduceMotion) 1f else scale
    Canvas(modifier = modifier) {
        val radius = size.minDimension * 0.55f * s
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = a), Color.Transparent),
                center = Offset(size.width / 2f, size.height * 0.42f),
                radius = radius,
            ),
            radius = radius,
            center = Offset(size.width / 2f, size.height * 0.42f),
        )
    }
}
