package com.chaozheng.glim.design

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.domain.ambience.AmbienceKind
import com.chaozheng.glim.domain.ambience.AmbiencePack
import kotlin.math.PI
import kotlin.math.sin

/**
 * 氛围包的粒子层（雨 / 雪 / 萤火 / 壁炉）。
 *
 * 三条自我约束：
 *
 * 1. **零美术成本**：全部是 Canvas 画的线和圆，没有一张图、没有 Rive。
 *    氛围包要能在 v1.1 就上，而美工排期在皮肤那边。
 * 2. **不持有状态**：每颗粒子的位置都由"序号 + 一个全局相位"算出来
 *    （[hash01] 是确定性伪随机），所以没有粒子数组、没有逐帧 recomposition，
 *    整层只有一个 animateFloat 在动。重组成本与粒子数无关。
 * 3. **永远画在猫之上、交互之下**：本层不接任何手势，
 *    专注页的单击/双击/长按必须照原样穿过去 —— 氛围包不能动主流程。
 *
 * [AmbienceKind.NONE] 直接什么都不画（连 Canvas 都不建），
 * 免费用户的专注页因此与 v1.0 完全一致。
 */
@Composable
fun AmbiencePackLayer(
    pack: AmbiencePack,
    modifier: Modifier = Modifier,
    /** 整层强度。UI 隐去（微光模式）时调低，省电也更安静 */
    intensity: Float = 1f,
) {
    if (pack.kind == AmbienceKind.NONE || intensity <= 0f) return

    val tint = pack.tintHex?.let { parseAmbienceColor(it) } ?: Color.White
    // 氛围包是买来的内容。减弱动态效果时**不关掉**，只冻结在一个固定相位 ——
    // 关掉等于让开了无障碍的人因此少拿到自己付过钱的东西。
    val animated = MotionPolicy.particlesAnimated(LocalReduceMotion.current)
    val transition = rememberInfiniteTransition(label = "ambience")
    // 一个 0→1 线性相位驱动全部粒子；周期按形态定（雨最快、雪最慢）
    val periodMs = when (pack.kind) {
        AmbienceKind.RAIN -> 1_400
        AmbienceKind.SNOW -> 9_000
        AmbienceKind.FIREFLIES -> 7_000
        AmbienceKind.FIREPLACE -> 2_600
        AmbienceKind.NONE -> 1_000
    }
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(periodMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambiencePhase",
    )
    // 壁炉的火光另有一条慢起伏：火不是匀速的，匀速的火看起来像霓虹灯
    val flicker by transition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ambienceFlicker",
    )

    val p = if (animated) phase else MotionPolicy.FROZEN_PHASE
    val f = if (animated) flicker else 0.9f
    Canvas(modifier = modifier) {
        when (pack.kind) {
            AmbienceKind.RAIN -> drawRain(p, tint, pack.density, intensity)
            AmbienceKind.SNOW -> drawSnow(p, tint, pack.density, intensity)
            AmbienceKind.FIREFLIES -> drawFireflies(p, tint, pack.density, intensity)
            AmbienceKind.FIREPLACE -> drawFireplace(p, f, tint, pack.density, intensity)
            AmbienceKind.NONE -> Unit
        }
    }
}

/** 确定性伪随机：同一颗粒子每帧拿到同一个"随机"参数，于是不需要存它 */
private fun hash01(i: Int, salt: Int): Float {
    val x = sin((i * 127.1f + salt * 311.7f).toDouble()) * 43758.5453f
    return (x - kotlin.math.floor(x)).toFloat()
}

/**
 * 雨：斜向细线，近处长而亮、远处短而淡（三层视差）。
 *
 * 所有尺寸都写成 dp 再换算 —— DrawScope 的单位是**像素**，
 * 直接写 26f 在 3x 屏上只有 8.7dp，细到截图里都找不到（第一版就踩了这个）。
 */
private fun DrawScope.drawRain(phase: Float, tint: Color, density: Float, intensity: Float) {
    val count = (110 * density).toInt().coerceAtLeast(16)
    val slant = size.width * 0.07f
    for (i in 0 until count) {
        val layer = i % 3 // 0 近 / 2 远
        val depth = 1f - layer * 0.28f
        val x0 = hash01(i, 1) * (size.width + slant) - slant
        // 每层速度不同 → 有纵深；+ hash 偏移避免整排同时落下
        val travel = (phase * (1f + layer * 0.35f) + hash01(i, 2)) % 1f
        val len = (34.dp.toPx() + hash01(i, 3) * 30.dp.toPx()) * depth
        val y0 = travel * (size.height + len) - len
        drawLine(
            color = tint.copy(alpha = 0.42f * depth * intensity),
            start = Offset(x0, y0),
            end = Offset(x0 + slant * 0.3f * depth, y0 + len),
            strokeWidth = 1.6.dp.toPx() * depth,
        )
    }
}

/** 雪：慢落 + 横向正弦摆动（直线下落的雪看起来像灰尘） */
private fun DrawScope.drawSnow(phase: Float, tint: Color, density: Float, intensity: Float) {
    val count = (90 * density).toInt().coerceAtLeast(12)
    for (i in 0 until count) {
        val depth = 0.5f + hash01(i, 4) * 0.5f
        val travel = (phase * (0.6f + depth * 0.8f) + hash01(i, 5)) % 1f
        val y = travel * (size.height + 20.dp.toPx()) - 10.dp.toPx()
        val sway = sin((travel * 2f * PI * (1f + hash01(i, 6))).toDouble()).toFloat() *
            10.dp.toPx() * depth
        val x = hash01(i, 7) * size.width + sway
        drawCircle(
            color = tint.copy(alpha = 0.62f * depth * depth * intensity),
            radius = (1.2f + 1.8f * depth).dp.toPx(),
            center = Offset(x, y),
        )
    }
}

/** 萤火：稀疏的暖点，各自亮灭、各自漂移；亮灭相位错开，避免整屏同时闪 */
private fun DrawScope.drawFireflies(phase: Float, tint: Color, density: Float, intensity: Float) {
    val count = (40 * density).toInt().coerceAtLeast(6)
    for (i in 0 until count) {
        val t = (phase + hash01(i, 8)) % 1f
        val blink = sin((t * 2f * PI).toDouble()).toFloat().coerceAtLeast(0f) // 一半时间是暗的
        if (blink <= 0.02f) continue
        val driftX = sin(((phase + hash01(i, 9)) * 2f * PI).toDouble()).toFloat() * 14.dp.toPx()
        val driftY = sin(((phase * 0.7f + hash01(i, 10)) * 2f * PI).toDouble()).toFloat() * 9.dp.toPx()
        val cx = hash01(i, 11) * size.width + driftX
        val cy = (0.25f + hash01(i, 12) * 0.6f) * size.height + driftY
        val r = (3f + hash01(i, 13) * 2.5f).dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tint.copy(alpha = 0.75f * blink * intensity), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 2.4f,
            ),
            radius = r * 2.4f,
            center = Offset(cx, cy),
        )
    }
}

/** 壁炉：底部一层会呼吸的火光 + 向上飘散的灰烬 */
private fun DrawScope.drawFireplace(
    phase: Float,
    flicker: Float,
    tint: Color,
    density: Float,
    intensity: Float,
) {
    // 火光：从底边往上化开，亮度随 flicker 起伏
    val glowH = size.height * 0.42f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, tint.copy(alpha = 0.3f * flicker * intensity)),
            startY = size.height - glowH,
            endY = size.height,
        ),
        topLeft = Offset(0f, size.height - glowH),
        size = androidx.compose.ui.geometry.Size(size.width, glowH),
    )
    // 灰烬：上升过程中逐渐变淡、变小，到顶即灭
    val count = (30 * density).toInt().coerceAtLeast(6)
    for (i in 0 until count) {
        val t = (phase * (0.7f + hash01(i, 14) * 0.6f) + hash01(i, 15)) % 1f
        val y = size.height - t * size.height * 0.75f
        val sway = sin(((t + hash01(i, 16)) * 2f * PI).toDouble()).toFloat() * 12.dp.toPx()
        val x = (0.1f + hash01(i, 17) * 0.8f) * size.width + sway
        val fade = (1f - t) * (1f - t)
        drawCircle(
            color = tint.copy(alpha = 0.75f * fade * flicker * intensity),
            radius = (1.2f + 1.8f * fade).dp.toPx(),
            center = Offset(x, y),
        )
    }
}

/** "#RRGGBB" → Color。认不出就给白色：氛围层出问题不能影响专注页 */
internal fun parseAmbienceColor(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    if (cleaned.length != 6) return Color.White
    val v = cleaned.toLongOrNull(16) ?: return Color.White
    return Color(0xFF000000L or v)
}
