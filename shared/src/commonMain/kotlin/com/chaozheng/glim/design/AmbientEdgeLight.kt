package com.chaozheng.glim.design

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

/**
 * 边缘氛围光。
 *
 * 解决的问题：专注页长时间只有一张几乎静止的猫，看久了显得呆板；
 * 而单纯加一圈匀速呼吸的光，三次会话后同样会退化成壁纸 ——
 * 运动本身不解决单调，**携带信息的运动**才可以。
 *
 * 因此这里做两件事：
 *  1. [progress] > 0 时，一串猫爪印沿屏幕边缘行进，走完一圈正好是一次会话。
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
    /** 系统开启"减弱动效"时传 false，爪印仍按进度落位，只是不再随呼吸起伏 */
    animated: Boolean = true,
    /**
     * 安全区。爪印是实体形状，压在状态栏/灵动岛/home 指示条下面会糊成一片
     * （真机实测：顶边整段爪印与状态栏图标混在一起）。包边不受此影响，
     * 仍然满幅出血 —— 它本来就该贴着屏幕边。
     */
    safeInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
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

    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val safeTop = safeInsets.getTop(density).toFloat()
    val safeBottom = safeInsets.getBottom(density).toFloat()
    val safeLeft = safeInsets.getLeft(density, layoutDirection).toFloat()
    val safeRight = safeInsets.getRight(density, layoutDirection).toFloat()

    Canvas(modifier = modifier) {
        val amp = intensity.coerceIn(0f, 1f) * breath
        if (amp <= 0.01f) return@Canvas

        // 浅底：把氛围色压深成"暖影"，靠变暗而非发光来显形
        // 包边压深到接近中性暖影；进度头保留饱和度，读起来是"一点金光"而非灰斑
        val bandColor = if (onLightBackground) glowColor.deepen(0.42f) else glowColor
        val pawColor = if (onLightBackground) glowColor.deepen(0.80f) else glowColor
        val baseA = if (onLightBackground) BASE_ALPHA_LIGHT else BASE_ALPHA_DARK
        val pawA = if (onLightBackground) PAW_ALPHA_LIGHT else PAW_ALPHA_DARK

        drawEdgeBands(bandColor, amp * baseA)

        progress?.let { p ->
            drawPawTrail(
                color = pawColor,
                progress = p.coerceIn(0f, 1f),
                alpha = amp * pawA,
                onLight = onLightBackground,
                safeTop = safeTop,
                safeBottom = safeBottom,
                safeLeft = safeLeft,
                safeRight = safeRight,
            )
        }
    }
}

// 包边与爪印必须拉开对比 —— 两者画在同一条边缘线上，
// 若用同一压深色与相近不透明度，爪印会淹没在自己的背景里（实测确认）。
// 现在：包边极淡只作氛围，爪印用更饱和的暖金 + 明显更高的不透明度。
private const val BASE_ALPHA_LIGHT = 0.07f   // 几乎只是一层暖影
private const val BASE_ALPHA_DARK = 0.16f
private const val PAW_ALPHA_LIGHT = 0.44f    // 与包边拉开 6 倍
private const val PAW_ALPHA_DARK = 0.42f

/** 把氛围色压深，用于浅色背景上的"暖影" */
private fun Color.deepen(factor: Float) = Color(
    red = red * factor, green = green * factor, blue = blue * factor, alpha = alpha,
)
private const val BAND = 0.10f           // 包边宽度占短边比例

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

// —— 进度爪印：一串猫脚印沿边框走，走完一圈正好是一次会话 ——
//
// 从圆点换成爪印不只是为了可爱。圆点是各向同性的：它告诉你「在哪」，
// 不告诉你「往哪走」；用户要在余光里读懂它，得先知道「顶部中央出发、
// 顺时针」这个我们从没讲过的约定。爪印有朝向，趾尖指着行进方向，
// 转圈方向不需要教。
//
// 这里刻意**不追求「像猫在走路」**：真猫步频约 0.5s/步，25 分钟的会话
// 按真步频要走 3000 步/圈；而爪印互不重叠的几何上限只有约 33 枚/圈
// （相当于 43s 才迈一步）。二者差三个数量级，不可兼得。
// 本版取「连续滑行 + 爪印形态」；阵发式踏步（睡一阵、快走三步）成本更高，
// 留到看过真机观感之后再决定，不在这一版里赌。
private const val PAW_COUNT = 6          // 领头 1 枚 + 身后 5 枚渐隐旧印
private const val PAW_STRIDE = 0.034f    // 相邻爪印间距占周长比例（≈ 33 枚/圈）
private const val PAW_SIZE = 0.130f      // 爪印外接尺寸占短边比例
private const val PAW_SIDE = 0.020f      // 沿法线左右交替的偏移占短边比例 ——
                                         // 这一条才是「脚印」与「盖章」的区别，成本只有一个正负号
private const val PAW_INSET = 0.095f     // 离屏幕边缘的最小距离（占短边比例）
private const val TAIL_DECAY = 1.2f      // 拖尾衰减指数；比平方缓，否则第 5、6 枚直接消失
private const val TANGENT_EPS = 0.010f   // 求行进角用的差分半径

private fun DrawScope.drawPawTrail(
    color: Color,
    progress: Float,
    alpha: Float,
    onLight: Boolean,
    safeTop: Float,
    safeBottom: Float,
    safeLeft: Float,
    safeRight: Float,
) {
    val s = size.minDimension
    // Plus 在近白背景上会饱和成白，爪印直接消失 —— 浅底走正常混合
    val blend = if (onLight) BlendMode.SrcOver else BlendMode.Plus

    // 爪印走的是一个内缩矩形，而不是"贴边再往里推一把"。
    // 后者曾经可行是因为进度头是一团柔光：靠近转角时，顶边的点被往下推、
    // 右边的点被往左推，两者会塌到同一个位置 —— 柔光看不出来，
    // 离散爪印会直接叠成一堆（真机实测）。走内缩矩形则处处等距。
    //
    // 每条边取「离屏幕边缘的最小距离」与「让开安全区再留半个爪印」中的大者：
    // 前者保证不被屏幕边切掉，后者保证不糊在状态栏/灵动岛/home 指示条上。
    val minInset = s * PAW_INSET
    val halfPaw = s * PAW_SIZE * 0.5f
    val left = maxOf(minInset, safeLeft + halfPaw)
    val right = size.width - maxOf(minInset, safeRight + halfPaw)
    val top = maxOf(minInset, safeTop + halfPaw)
    val bottom = size.height - maxOf(minInset, safeBottom + halfPaw)
    val rw = right - left
    val rh = bottom - top
    if (rw <= 0f || rh <= 0f) return

    for (i in 0 until PAW_COUNT) {
        val t = progress - i * PAW_STRIDE
        // 不绕回：会话刚开始时（progress≈0）若让拖尾环绕到周长末端，
        // 脚印会出现在左侧而非顶部，与「从顶部出发」的直觉相反
        if (t < 0f) break

        val fade = 1f - i.toFloat() / PAW_COUNT
        val a = alpha * fade.pow(TAIL_DECAY)
        if (a < 0.004f) continue

        val deg = perimeterTangentDeg(rw, rh, t, TANGENT_EPS)
        // 行进方向的法线（屏幕坐标 y 向下，顺时针转 90°）
        val theta = (deg - 90f) * DEG_TO_RAD
        val side = if (i % 2 == 0) 1f else -1f
        val off = s * PAW_SIDE * side
        val anchor = perimeterPoint(rw, rh, t)
        val center = Offset(
            left + anchor.x - sin(theta) * off,
            top + anchor.y + cos(theta) * off,
        )

        drawPawPrint(
            center = center,
            sizePx = s * PAW_SIZE,
            color = color.copy(alpha = a),
            toes = PAW_TOES_TRAIL,
            rotationDeg = deg,
            blendMode = blend,
        )
    }
}

private const val DEG_TO_RAD = (PI / 180.0).toFloat()

internal fun wrap01(t: Float): Float = t - floor(t)

/**
 * t∈[0,1) → 矩形边框上的点。0 = 顶边中央，顺时针。
 * 纯函数（不依赖 DrawScope）以便直接单测 —— 这段几何一错，
 * 进度读数就整体偏移，而偏移在真机上很难一眼看出来。
 */
internal fun perimeterPoint(w: Float, h: Float, t: Float): Offset {
    val half = w / 2f
    val perim = 2 * (w + h)
    val d = wrap01(t) * perim

    // 顶边右半 → 右边 → 底边 → 左边 → 顶边左半
    return when {
        d < half -> Offset(half + d, 0f)
        d < half + h -> Offset(w, d - half)
        d < half + h + w -> Offset(w - (d - half - h), h)
        d < half + 2 * h + w -> Offset(0f, h - (d - half - h - w))
        else -> Offset(d - (half + 2 * h + w), 0f)
    }
}

/**
 * 爪印在 t 处应有的旋转角（度，顺时针，0 = 趾尖朝上）。
 *
 * 用前后取点的割线方向，而不是分四条边写死角度：矩形的切向在四个角上是
 * 突变的，写死就会「啪」地翻 90°；割线跨过转角时自然给出中间角度，
 * 于是拐弯是「转」而不是「跳」，四个角一个都不用特判。
 */
internal fun perimeterTangentDeg(w: Float, h: Float, t: Float, eps: Float): Float {
    val a = perimeterPoint(w, h, t - eps)
    val b = perimeterPoint(w, h, t + eps)
    val dx = b.x - a.x
    val dy = b.y - a.y
    if (dx * dx + dy * dy < 1e-6f) return 90f
    // 爪印在 0° 时趾尖朝上（-y），故行进角再加 90°
    return atan2(dy, dx) * RAD_TO_DEG + 90f
}

private const val RAD_TO_DEG = (180.0 / PI).toFloat()

/** 供调用方判断是否处于"接近完成"，可用于收尾提示 */
fun isNearComplete(progress: Float?): Boolean = progress != null && abs(1f - progress) < 0.02f
