package com.chaozheng.glim.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.delay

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
        remember { mutableStateOf(0.8f) }
    }

    // 目标落脚点：把连续进度量化成「第几个脚印」，且按组推进 ——
    // 一组 = 一次踏步（连迈 PAW_STEPS_PER_BURST 步再停下）。
    // 为什么不能均匀迈步见 pawStepTarget 的注释。
    val target = progress?.let { pawStepTarget(it) }

    // 实际画到第几步。它自己按固定节拍追赶 target，而不是跟着 progress 走 ——
    // progress 的刷新节拍是 0.5s（UI 隐藏后 5s），根本采样不到 0.5s 一步的步频；
    // 靠 progress 驱动的话，一次踏步会变成「三枚脚印同时冒出来」。
    var shown by remember { mutableStateOf(target ?: 0) }
    LaunchedEffect(target, animated) {
        val t = target ?: return@LaunchedEffect
        // 落差过大（切后台很久、中途进入页面）直接对齐，不表演一段长征
        if (!animated || t - shown > PAW_SNAP_STEPS || t < shown) {
            shown = t
            return@LaunchedEffect
        }
        while (shown < t) {
            delay(PAW_STEP_MS)
            shown++
        }
    }

    // 新脚印落地的一点渐入。瞬间出现在余光里太"跳"，
    // 而这一页的原则是不许抢视线；260ms 足够让它像"踩下去"而不是"闪出来"。
    val landing = remember { Animatable(1f) }
    LaunchedEffect(shown, animated) {
        if (!animated) return@LaunchedEffect
        landing.snapTo(PAW_LANDING_FROM)
        landing.animateTo(1f, tween(PAW_LANDING_MS, easing = FastOutSlowInEasing))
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
        // 爪印只需轻微压深（0.95）——完全用氛围原色在近白水彩纸上会发虚，
        // 但压到 0.80 又太暗（用户反馈不像"暖金"）。0.95 保留接近全部的饱和与亮度。
        val pawColor = if (onLightBackground) glowColor.deepen(0.95f) else glowColor
        val baseA = if (onLightBackground) BASE_ALPHA_LIGHT else BASE_ALPHA_DARK
        val pawA = if (onLightBackground) PAW_ALPHA_LIGHT else PAW_ALPHA_DARK

        drawEdgeBands(bandColor, amp * baseA)

        target?.let {
            drawPawTrail(
                color = pawColor,
                headStep = shown,
                headLanding = landing.value,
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
// 步态：为什么是「阵发」而不是匀速迈步。
//
// 真猫步频约 0.5s/步，25 分钟的会话按真步频要走 3000 步/圈；而爪印互不重叠
// 的几何上限只有 33 枚/圈 —— 均匀分摊就是 45s 才迈一步，太慢不像走路、
// 太跳不像滑行，两头不靠。
//
// 出路是把这 33 步攒成 11 组：大部分时间猫是趴着的，隔一阵起身，
// 用真步频连迈三步，再停下。进度映射一点没变（走完一圈仍是一次会话），
// 但运动变成周期性的「动一下」—— 在余光里这比匀速滑行更不打扰，
// 也更像个活物。转角还白捡一个好处：90° 转向发生在两步之间，看不见突变。
private const val PAW_COUNT = 6          // 领头 1 枚 + 身后 5 枚渐隐旧印
internal const val PAW_SLOTS = 33         // 一圈的落脚点数；由「爪印不重叠」的几何上限决定
private const val PAW_STEPS_PER_BURST = 3   // 一次踏步连迈几步
private const val PAW_BURSTS_PER_LAP = PAW_SLOTS / PAW_STEPS_PER_BURST   // = 11
private const val PAW_STEP_MS = 480L     // 迈一步的间隔，取真猫步频
private const val PAW_SNAP_STEPS = 2 * PAW_STEPS_PER_BURST  // 落差超过这个就直接对齐
private const val PAW_LANDING_MS = 260   // 新脚印渐入时长
private const val PAW_LANDING_FROM = 0.35f  // 渐入起始不透明度比例
internal const val PAW_STRIDE = 1f / PAW_SLOTS   // 相邻爪印间距占周长比例
private const val PAW_SIZE = 0.130f      // 爪印外接尺寸占短边比例
private const val PAW_SIDE = 0.020f      // 沿法线左右交替的偏移占短边比例 ——
                                         // 这一条才是「脚印」与「盖章」的区别，成本只有一个正负号
private const val PAW_INSET = 0.095f     // 离屏幕边缘的最小距离（占短边比例）
private const val TAIL_DECAY = 1.2f      // 拖尾衰减指数；比平方缓，否则第 5、6 枚直接消失

/**
 * 爪印路径的圆角半径（占短边比例）。
 *
 * 直角矩形上，90° 转向只能发生在一个点上 —— 实测四个角里两个一步硬转 90°、
 * 另两个夹一枚 51° 的歪脚印。圆角把转向摊到一段有长度的弧上。
 *
 * 0.17 是按「单步最大转角」挑的（内缩矩形 356×803、33 个落脚点）：
 *
 *   r/短边   弧长/步距   单步最大转角
 *    0.00       —          90°（硬转）
 *    0.08      0.81        72°
 *    0.11      1.12        65°
 *    0.14      1.44        58°
 *    0.17      1.77        50°   ← 取这个
 *    0.20      2.11        43°
 *
 * 再大就不像「贴着屏幕边走」了，弧会吃掉太多直边。
 */
internal const val PAW_CORNER = 0.17f

/**
 * 求行进角用的割线半宽，单位同 t（占周长比例）。
 *
 * 必须和步距同量级：原先写死 0.010，只有步距（1/33 ≈ 0.030）的 1/3，
 * 于是 33 个落脚点里 31 个的割线整段落在同一条边上，角度仍是死的 0/90/180/270。
 * 取半个步距，割线正好覆盖相邻两步之间，圆角段上才拿得到中间角。
 */
internal const val TANGENT_EPS = PAW_STRIDE / 2f

/**
 * 连续进度 → 目标落脚点序号（0..[PAW_SLOTS]）。
 *
 * 按「组」推进：progress 走完 1/11 圈，目标才前进 3 步。中间那 2 分多钟
 * 目标不变，猫就是停着的 —— 这正是阵发步态想要的静止段。
 *
 * 两端是准的：progress = 0 落在起点，progress = 1 正好走满一圈。
 * 代价是中途最多滞后一组（约 1/11 圈）—— 边缘光本来就是个粗读数，
 * 换来的是「看得出在走路」，这笔买卖划算。
 */
internal fun pawStepTarget(progress: Float): Int {
    val p = progress.coerceIn(0f, 1f)
    val bursts = floor(p * PAW_BURSTS_PER_LAP).toInt().coerceAtMost(PAW_BURSTS_PER_LAP)
    return (bursts * PAW_STEPS_PER_BURST).coerceIn(0, PAW_SLOTS)
}

private fun DrawScope.drawPawTrail(
    color: Color,
    headStep: Int,
    headLanding: Float,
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
    // 圆角半径按短边取，并夹到矩形自身能容纳的上限
    val corner = (s * PAW_CORNER).coerceAtMost(minOf(rw, rh) / 2f)

    for (i in 0 until PAW_COUNT) {
        val step = headStep - i
        // 不绕回：会话刚开始时若让拖尾环绕到周长末端，
        // 脚印会出现在左侧而非顶部，与「从顶部出发」的直觉相反
        if (step < 0) break
        val t = step * PAW_STRIDE

        val fade = 1f - i.toFloat() / PAW_COUNT
        // 最新一枚带落地渐入；旧脚印不受影响，否则整条拖尾会一起闪
        val a = alpha * fade.pow(TAIL_DECAY) * if (i == 0) headLanding else 1f
        if (a < 0.004f) continue

        val deg = perimeterTangentDeg(rw, rh, t, TANGENT_EPS, corner)
        // 行进方向的法线（屏幕坐标 y 向下，顺时针转 90°）
        val theta = (deg - 90f) * DEG_TO_RAD
        val side = pawSide(step)
        val off = s * PAW_SIDE * side
        val anchor = perimeterPoint(rw, rh, t, corner)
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
 * 第 [step] 枚脚印落在路径的哪一侧（+1 / −1）。
 *
 * **参数是绝对步数，不是拖尾序号** —— 这正是 2026-12-23 修掉的那个 bug。
 * 原先写在绘制循环里：`val side = if (i % 2 == 0) 1f else -1f`，而 `i` 是
 * 「它是倒数第几枚」。每迈一步所有脚印的 i 都 +1，于是**每一枚都镜像翻到
 * 路径另一侧**：同一枚物理脚印在连续几帧里是 右→左→右→左…，横跳
 * 2 × PAW_SIDE ≈ 17.6px。脚印不是留在地上，是在原地左右摆 ——
 * 用户反馈「脚步变化不自然」，这一条比转角突变更要命。
 *
 * 抽成函数不只是为了可测：签名里写着 `step`，下一个人就很难再传成 `i`。
 */
internal fun pawSide(step: Int): Float = if (step % 2 == 0) 1f else -1f

/**
 * 生产配置下第 [step] 枚脚印的朝向（度）。测试用它锁住「单步转角」上限，
 * 避免测试里复制一份随时会和实现漂移的魔法数字。
 */
internal fun pawHeadingDeg(rw: Float, rh: Float, step: Int, corner: Float): Float =
    perimeterTangentDeg(rw, rh, step * PAW_STRIDE, TANGENT_EPS, corner)

// TODO(起跑点): 起点定在顶边正中，与 FocusScreen 顶部居中的意图名/倒计时重叠 ——
//  会话头 10 秒（UI 淡出前）第一枚爪印就压在文字后面，第一次踏步要到 1/11 圈才走开。
//  倾向的修法：把起跑相位挪到顶边左端（本函数的分支起点 + 下方 half 的含义一并改），
//  顺带让「顺时针」这件事更直观，因为起点就落在角上。
//  暂缓原因：等 Android 端也确认观感后再动，避免两端来回改相位（2026-09-06 决定）。

/**
 * t∈[0,1) → **圆角**矩形边框上的点。0 = 顶边中央，顺时针。
 * 纯函数（不依赖 DrawScope）以便直接单测 —— 这段几何一错，
 * 进度读数就整体偏移，而偏移在真机上很难一眼看出来。
 *
 * 为什么是圆角而不是直角（2026-12-23）：直角矩形的切向在四个角上是**突变**的。
 * 原先指望割线跨过转角时给出中间角度，但按真机尺寸实测（内缩矩形 356×803、
 * 33 个落脚点、步距 70px），割线半宽只有步距的 1/3 ——
 * **33 个落脚点里 31 个是轴对齐的**，四个角里两个一步之内硬转 90°，
 * 另两个夹着一枚 51° 的歪脚印，邻居却都是正南正北。两种毛病都读作「跳」。
 *
 * 圆角把 90° 的转向摊到一段有真实长度的弧上：r = 0.17 短边时弧长 ≈ 1.8 个步距，
 * 单步最大转角降到 50°，拐弯才真的是「转」。
 *
 * @param r 圆角半径；传 0 退化为直角矩形（旧行为，仅供测试对照）
 */
internal fun perimeterPoint(w: Float, h: Float, t: Float, r: Float = 0f): Offset {
    val rr = r.coerceIn(0f, minOf(w, h) / 2f)
    val sw = w - 2 * rr                       // 直边长度（横）
    val sh = h - 2 * rr                       // 直边长度（纵）
    val arc = (PI.toFloat() / 2f) * rr        // 一个圆角的弧长
    val perim = 2 * (sw + sh) + 4 * arc
    var d = wrap01(t) * perim
    val half = sw / 2f

    // 顶边右半 → 右上角 → 右边 → 右下角 → 底边 → 左下角 → 左边 → 左上角 → 顶边左半
    if (d < half) return Offset(w / 2f + d, 0f)
    d -= half
    if (d < arc) { val a = d / rr; return Offset(w - rr + rr * sin(a), rr - rr * cos(a)) }
    d -= arc
    if (d < sh) return Offset(w, rr + d)
    d -= sh
    if (d < arc) { val a = d / rr; return Offset(w - rr + rr * cos(a), h - rr + rr * sin(a)) }
    d -= arc
    if (d < sw) return Offset(w - rr - d, h)
    d -= sw
    if (d < arc) { val a = d / rr; return Offset(rr - rr * sin(a), h - rr + rr * cos(a)) }
    d -= arc
    if (d < sh) return Offset(0f, h - rr - d)
    d -= sh
    if (d < arc) { val a = d / rr; return Offset(rr - rr * cos(a), rr - rr * sin(a)) }
    d -= arc
    return Offset(rr + d, 0f)
}

/**
 * 爪印在 t 处应有的旋转角（度，顺时针，0 = 趾尖朝上）。
 *
 * 用前后取点的割线方向，而不是分四条边写死角度 —— 写死就会「啪」地翻 90°，
 * 而割线在圆角段上自然给出中间角度，四个角一个都不用特判。
 *
 * 真正让它生效的是两件事，缺一不可：
 *  1. 路径本身得是圆角的（见 [perimeterPoint]）—— 直角矩形上割线也救不了，
 *     因为转角是数学上的奇点，只有正好跨过它的那一枚才拿得到中间角度；
 *  2. [eps] 得和步距同量级。原先写死 0.010，只有步距（1/33）的 1/3，
 *     于是绝大多数落脚点的割线整段落在同一条边上，角度仍是死的 0/90/180/270。
 *     现在调用方传 `PAW_STRIDE / 2`，割线正好覆盖相邻两步之间。
 */
internal fun perimeterTangentDeg(
    w: Float,
    h: Float,
    t: Float,
    eps: Float,
    r: Float = 0f,
): Float {
    val a = perimeterPoint(w, h, t - eps, r)
    val b = perimeterPoint(w, h, t + eps, r)
    val dx = b.x - a.x
    val dy = b.y - a.y
    if (dx * dx + dy * dy < 1e-6f) return 90f
    // 爪印在 0° 时趾尖朝上（-y），故行进角再加 90°
    return atan2(dy, dx) * RAD_TO_DEG + 90f
}

private const val RAD_TO_DEG = (180.0 / PI).toFloat()

/** 供调用方判断是否处于"接近完成"，可用于收尾提示 */
fun isNearComplete(progress: Float?): Boolean = progress != null && abs(1f - progress) < 0.02f
