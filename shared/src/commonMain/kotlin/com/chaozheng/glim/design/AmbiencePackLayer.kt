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
        AmbienceKind.RAIN -> 3_200 // 单颗粒子跑 1~3 趟，所以实际落速仍是雨速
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

    // 窗上水痕要十几秒才滑完一趟，不能跟雨丝共用 1.4s 的相位
    val slowPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambienceSlowPhase",
    )
    val p = if (animated) phase else MotionPolicy.FROZEN_PHASE
    val f = if (animated) flicker else 0.9f
    val sp = if (animated) slowPhase else MotionPolicy.FROZEN_PHASE
    Canvas(modifier = modifier) {
        when (pack.kind) {
            AmbienceKind.RAIN -> drawRain(p, sp, tint, pack.density, intensity)
            AmbienceKind.SNOW -> drawSnow(p, tint, pack.density, intensity)
            AmbienceKind.FIREFLIES -> drawFireflies(p, tint, pack.density, intensity)
            AmbienceKind.FIREPLACE -> drawFireplace(p, f, tint, pack.density, intensity)
            AmbienceKind.NONE -> Unit
        }
    }
}

/** 确定性伪随机：同一颗粒子每帧拿到同一个"随机"参数，于是不需要存它 */
internal fun hash01(i: Int, salt: Int): Float {
    val x = sin((i * 127.1f + salt * 311.7f).toDouble()) * 43758.5453f
    return (x - kotlin.math.floor(x)).toFloat()
}

/**
 * 每颗粒子跑完整屏的**整数**次数。
 *
 * 为什么必须是整数 —— 这是雨"看起来很假"的真正原因（2026-10-25 定位）：
 *
 * 驱动相位是 `0 → 1` 的 `RepeatMode.Restart`。粒子位置算法是
 * `(phase * speed + offset) % 1`。speed 是整数时，相位回绕的瞬间
 * `(speed + offset) % 1 == offset`，位置连续；**speed 不是整数时，
 * 回绕那一帧整层粒子会瞬间位移**。
 *
 * 原来的雨按 `1 + layer * 0.35` 分三层速度 → 中景差 0.35、远景差 0.70，
 * 于是每 1.4 秒（雨的周期）整屏跳一次。眼睛抓到的就是这个 1.4 秒的节拍。
 * 雪（9s）与灰烬（2.6s）同样有这个问题，只是周期长、跳得稀，不容易察觉。
 *
 * 纵深感改由**长度、透明度、线宽、斜率**承担 —— 那些不参与回绕，可以自由取值。
 */
internal fun particleSpeedSteps(i: Int, salt: Int, maxSteps: Int): Int =
    1 + (hash01(i, salt) * maxSteps).toInt().coerceIn(0, maxSteps - 1)

/**
 * 粒子在 0..1 行程上的位置。[speedSteps] 为整数时**回绕处连续**。
 *
 * 不变量：`travel(1f, k, off) == travel(0f, k, off)`，由 `AmbienceParticleTest` 钉住。
 */
internal fun particleTravel(phase: Float, speedSteps: Int, offset: Float): Float {
    val raw = phase * speedSteps + offset
    return raw - kotlin.math.floor(raw)
}

/**
 * 雨：斜向雨丝 + 落点溅起 + 窗玻璃上的慢水痕。
 *
 * 所有尺寸都写成 dp 再换算 —— DrawScope 的单位是**像素**，
 * 直接写 26f 在 3x 屏上只有 8.7dp，细到截图里都找不到（第一版就踩了这个）。
 *
 * 三处刻意的做法：
 *
 * 1. **速度取整**（[particleSpeedSteps]）：否则相位回绕时整层雨瞬间位移，
 *    每 1.4 秒一次 —— 那就是改之前"很廉价"的来源。
 * 2. **两端渐隐**：等宽实线读作"划痕"，不是雨。雨丝要头尾化开。
 * 3. **要有落点**：雨得落在什么上面。屏幕下缘一排极短的溅起，
 *    加上几条十几秒才滑完一趟的水痕 —— 后者是"隔着窗看雨"的关键符号，
 *    而它几乎不耗性能（全屏只有 5 条）。
 */
private fun DrawScope.drawRain(
    phase: Float,
    slowPhase: Float,
    tint: Color,
    density: Float,
    intensity: Float,
) {
    val count = (110 * density).toInt().coerceAtLeast(16)
    val slantMax = size.width * 0.08f

    // —— 1. 雨丝 ——
    for (i in 0 until count) {
        // 纵深由 hash 连续取值，不再按 i % 3 分三档（分档会看出三条带）
        val depth = 0.45f + hash01(i, 18) * 0.55f
        val x0 = hash01(i, 1) * (size.width + slantMax) - slantMax
        val travel = particleTravel(phase, particleSpeedSteps(i, 2, 3), hash01(i, 19))
        val len = (30.dp.toPx() + hash01(i, 3) * 34.dp.toPx()) * depth
        val y0 = travel * (size.height + len) - len
        val slant = slantMax * (0.22f + hash01(i, 20) * 0.16f) * depth
        val end = Offset(x0 + slant, y0 + len)
        // 0.55 而不是旧版的 0.42：两端渐隐之后，整条线的平均不透明度只有峰值的
        // 约 0.65 倍，照抄旧值会比以前更淡 —— 这里补回来，雨量感才不变
        val a = 0.55f * depth * intensity
        drawLine(
            // 头尾化开：中段最实，两端透明
            brush = Brush.linearGradient(
                0f to Color.Transparent,
                0.35f to tint.copy(alpha = a),
                0.75f to tint.copy(alpha = a * 0.85f),
                1f to Color.Transparent,
                start = Offset(x0, y0),
                end = end,
            ),
            start = Offset(x0, y0),
            end = end,
            strokeWidth = (0.9f + 1.1f * depth).dp.toPx(),
        )
    }

    // —— 2. 落点：下缘一排一闪而过的溅起 ——
    val splashCount = (count * 0.22f).toInt().coerceAtLeast(4)
    val baseY = size.height * 0.97f
    for (i in 0 until splashCount) {
        // 用一个更快的整数倍速做"闪现"：接近 1 时才亮，所以多数时候是暗的
        val t = particleTravel(phase, particleSpeedSteps(i, 21, 2) + 2, hash01(i, 22))
        val pop = ((t - 0.72f) / 0.28f).coerceIn(0f, 1f)
        if (pop <= 0.02f) continue
        val fade = pop * (1f - pop) * 4f // 中间最亮，两头为 0
        val x = hash01(i, 23) * size.width
        val h = (3f + hash01(i, 24) * 4f).dp.toPx() * fade
        drawLine(
            color = tint.copy(alpha = 0.34f * fade * intensity),
            start = Offset(x, baseY),
            end = Offset(x, baseY - h),
            strokeWidth = 1.1.dp.toPx(),
        )
    }

    // —— 3. 窗玻璃上的水痕：5 条，十几秒滑完一趟 ——
    for (i in 0 until 5) {
        val travel = particleTravel(slowPhase, 1, hash01(i, 25))
        val x = (0.08f + hash01(i, 26) * 0.84f) * size.width
        // 水痕越往下越长、越淡；横向有一点很慢的摇摆（水在玻璃上不会走直线）
        val wobble = sin((travel * 2f * PI * 2).toDouble()).toFloat() * 4.dp.toPx()
        val len = (60.dp.toPx() + hash01(i, 27) * 90.dp.toPx())
        val y1 = travel * (size.height + len) - len
        val y0 = y1 - len
        drawLine(
            brush = Brush.linearGradient(
                0f to Color.Transparent,
                0.5f to tint.copy(alpha = 0.16f * intensity),
                1f to tint.copy(alpha = 0.26f * intensity),
                start = Offset(x + wobble, y0),
                end = Offset(x, y1),
            ),
            start = Offset(x + wobble, y0),
            end = Offset(x, y1),
            strokeWidth = (2.2f + hash01(i, 28) * 1.6f).dp.toPx(),
        )
    }
}

/** 雪：慢落 + 横向正弦摆动（直线下落的雪看起来像灰尘） */
private fun DrawScope.drawSnow(phase: Float, tint: Color, density: Float, intensity: Float) {
    val count = (90 * density).toInt().coerceAtLeast(12)
    for (i in 0 until count) {
        val depth = 0.5f + hash01(i, 4) * 0.5f
        // 速度必须取整，见 particleSpeedSteps 的注释（雪的周期 9s，跳变稀但同样存在）
        val travel = particleTravel(phase, particleSpeedSteps(i, 5, 2), hash01(i, 29))
        val y = travel * (size.height + 20.dp.toPx()) - 10.dp.toPx()
        // 摆动频率也要取整：travel 回绕时 sin 的相位才接得上
        val swayTurns = 1 + (hash01(i, 6) * 2f).toInt()
        val sway = sin((travel * 2f * PI * swayTurns).toDouble()).toFloat() *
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
        // 同样取整，否则每 2.6 秒灰烬集体位移一次
        val t = particleTravel(phase, particleSpeedSteps(i, 14, 2), hash01(i, 15))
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
