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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.abs

/**
 * 边缘氛围光。
 *
 * 解决的问题：专注页长时间只有一张几乎静止的猫，看久了显得呆板；
 * 而单纯加一圈匀速呼吸的光，三次会话后同样会退化成壁纸 ——
 * 运动本身不解决单调，**携带信息的运动**才可以。
 *
 * 因此这里做两件事：
 *  1. [progress] > 0 时，一段亮弧沿屏幕边缘行进，走完一圈正好是一次会话。
 *     这补上了产品里的一个现存矛盾：鼓励用户双击隐藏时间，可一旦隐藏就完全
 *     失去时间感，很多人因此不敢藏。边缘光给的是余光可感的进度 ——
 *     不看数字，心里有数。
 *  2. 整体亮度随 [periodMs] 缓慢起伏，与猫的呼吸同一节奏。
 *
 * 自由正计时没有终点，传 progress = null，退化为纯呼吸。
 *
 * 存在感刻意压得很低：它属于余光，一旦抢视线就破坏专注。
 */
@Composable
fun AmbientEdgeLight(
    /** 0f..1f；null 表示无终点（自由正计时），只呼吸不走位 */
    progress: Float?,
    glowColor: Color,
    modifier: Modifier = Modifier,
    /** 与猫的呼吸周期保持一致 */
    periodMs: Long = GlimMotion.BreathRestMs,
    /** 0f..1f 总体强度；UI 隐藏后调用方应调低而非归零，以保留时间感 */
    intensity: Float = 1f,
    /** 系统开启"减弱动效"时传 false，改为静态弧线 */
    animated: Boolean = true,
    /**
     * 背景是否为浅色。猫咪插画是近白水彩纸，暖亮色打上去等于没有 ——
     * 与 FocusScreen 里 focusBackgroundIsLight 处理文字色是同一个问题。
     * 浅底时改用加深的暖影，深底时才用发光。
     */
    onLightBackground: Boolean = true,
) {
    val breath by if (animated) {
        rememberInfiniteTransition(label = "edgeBreath").animateFloat(
            initialValue = 0.55f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(periodMs.toInt(), easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "edgeBreathAlpha",
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0.8f) }
    }

    Canvas(modifier = modifier) {
        val amp = intensity.coerceIn(0f, 1f) * breath
        if (amp <= 0.01f) return@Canvas

        // 浅底：把氛围色压深成"暖影"，靠变暗而非发光来显形
        // 包边压深到接近中性暖影；进度头保留饱和度，读起来是"一点金光"而非灰斑
        val bandColor = if (onLightBackground) glowColor.deepen(0.42f) else glowColor
        val headColor = if (onLightBackground) glowColor.deepen(0.80f) else glowColor
        val baseA = if (onLightBackground) BASE_ALPHA_LIGHT else BASE_ALPHA_DARK
        val headA = if (onLightBackground) HEAD_ALPHA_LIGHT else HEAD_ALPHA_DARK

        drawEdgeBands(bandColor, amp * baseA)

        progress?.let { p ->
            drawProgressHead(headColor, p.coerceIn(0f, 1f), amp * headA, onLightBackground)
        }
    }
}

// 包边与进度头必须拉开对比 —— 两者画在同一条边缘线上，
// 若用同一压深色与相近不透明度，头部会淹没在自己的背景里（实测确认）。
// 现在：包边极淡只作氛围，进度头用更饱和的暖金 + 明显更高的不透明度。
private const val BASE_ALPHA_LIGHT = 0.07f   // 几乎只是一层暖影
private const val BASE_ALPHA_DARK = 0.16f
private const val HEAD_ALPHA_LIGHT = 0.44f   // 与包边拉开 6 倍
private const val HEAD_ALPHA_DARK = 0.42f

/** 把氛围色压深，用于浅色背景上的"暖影" */
private fun Color.deepen(factor: Float) = Color(
    red = red * factor, green = green * factor, blue = blue * factor, alpha = alpha,
)
private const val BAND = 0.10f           // 包边宽度占短边比例
private const val TAIL = 0.16f           // 拖尾长度占周长比例

/** 四边渐隐包边 */
private fun DrawScope.drawEdgeBands(color: Color, alpha: Float) {
    val w = size.width
    val h = size.height
    val band = size.minDimension * BAND
    val c = color.copy(alpha = alpha)
    val clear = Color.Transparent

    fun band(topLeft: Offset, sz: Size, from: Offset, to: Offset) {
        drawRect(
            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(c, clear), start = from, end = to,
            ),
            topLeft = topLeft, size = sz,
        )
    }
    band(Offset(0f, 0f), Size(w, band), Offset(0f, 0f), Offset(0f, band))
    band(Offset(0f, h - band), Size(w, band), Offset(0f, h), Offset(0f, h - band))
    band(Offset(0f, 0f), Size(band, h), Offset(0f, 0f), Offset(band, 0f))
    band(Offset(w - band, 0f), Size(band, h), Offset(w, 0f), Offset(w - band, 0f))
}

/**
 * 进度亮点：把 0..1 映射到矩形周长上的一点，从顶部中央顺时针出发。
 * 头部最亮，向后 [TAIL] 段渐隐 —— 像一滴光沿着边框缓缓流过。
 */
private fun DrawScope.drawProgressHead(
    color: Color,
    progress: Float,
    alpha: Float,
    onLight: Boolean,
) {
    val steps = 48
    for (i in 0 until steps) {
        val back = i.toFloat() / steps * TAIL          // 距头部的相对距离
        val raw = progress - back
        // 不绕回：会话刚开始时（progress≈0）若让拖尾环绕到周长末端，
        // 光看起来会出现在左侧而非顶部，与"从顶部出发"的直觉相反。
        if (raw < 0f) continue
        val t = raw
        val fade = (1f - i.toFloat() / steps)
        val a = alpha * fade * fade                   // 平方衰减，尾部更快消失
        if (a < 0.004f) continue
        // 向内偏移一点：完全压在边缘线上时有一半在屏幕外，
        // 且与包边完全重叠，看不出是独立的光点
        val p = pointOnPerimeter(t).nudgeInward(size.width, size.height, size.minDimension * 0.045f)
        drawCircle(
            color = color.copy(alpha = a),
            radius = size.minDimension * 0.055f,
            center = p,
            // Plus 在近白背景上会饱和成白，亮点直接消失 —— 浅底走正常混合
            blendMode = if (onLight) {
                androidx.compose.ui.graphics.BlendMode.SrcOver
            } else {
                androidx.compose.ui.graphics.BlendMode.Plus
            },
        )
    }
}

/** 把边缘上的点朝画布内侧推一段距离 */
private fun Offset.nudgeInward(w: Float, h: Float, d: Float): Offset {
    val nx = when {
        x <= 1f -> x + d
        x >= w - 1f -> x - d
        else -> x
    }
    val ny = when {
        y <= 1f -> y + d
        y >= h - 1f -> y - d
        else -> y
    }
    return Offset(nx, ny)
}

/** t∈[0,1) → 矩形边框上的点。0 = 顶边中央，顺时针。 */
private fun DrawScope.pointOnPerimeter(t: Float): Offset {
    val w = size.width
    val h = size.height
    val half = w / 2f
    val perim = 2 * (w + h)
    val d = t * perim

    // 顶边右半 → 右边 → 底边 → 左边 → 顶边左半
    return when {
        d < half -> Offset(half + d, 0f)
        d < half + h -> Offset(w, d - half)
        d < half + h + w -> Offset(w - (d - half - h), h)
        d < half + 2 * h + w -> Offset(0f, h - (d - half - h - w))
        else -> Offset(d - (half + 2 * h + w), 0f)
    }
}

/** 供调用方判断是否处于"接近完成"，可用于收尾提示 */
fun isNearComplete(progress: Float?): Boolean = progress != null && abs(1f - progress) < 0.02f
