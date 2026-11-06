package com.chaozheng.glim.design

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * 猫咪呼吸微动效。
 *
 * **节奏取舍（这是本文件存在的主要理由）**：
 * 外部建议书给的是 2400ms 一个循环（≈25 次/分）。那个数字来自"让画面活起来"的
 * 动效直觉，但成年人静息呼吸是 12–20 次/分，猫睡着时更慢 ——
 * 25 次/分的起伏在一只趴着睡觉的猫身上是**喘**，不是呼吸，
 * 而且用户会不自觉地跟着它呼吸（这正是专注页用共振频率的原因）。
 * 所以这里一律取慢档：最快的常规专注也只有 11 次/分。
 *
 * **零美术成本**：整图缓慢缩放，不做分层 PNG、不引 Rive（v1.2 再评估）。
 * 因此 14 款皮肤全量生效 —— 缩放的是当前显示的那张图，与是哪张无关。
 *
 * 振幅都压在 1.2%–5%：整图缩放一旦超过约 5%，看起来就不是"呼吸"而是"镜头推拉"。
 *
 * **一个被修正的口径错误**：此前专注页写的是 `tween(10_900) + RepeatMode.Reverse`，
 * 注释标"5.5 次/分"。但 Reverse 的一个来回才是一次呼吸，
 * 所以实际是 21.8 秒一次 ≈ 2.75 次/分 —— 文档里每一处节奏都比实现快一倍，
 * 共振呼吸（5.5 次/分）也就从来没真正生效过。
 * 现在用 [BreathSpec.fullBreathMs]（一次完整呼吸）作为唯一口径，
 * 半程时长由 [BreathSpec.halfCycleMs] 算出来，单位写进类型里，不再靠注释约定。
 */
enum class BreathScene {
    /** 首页/房间里趴着的猫：最慢、最轻，余光里几乎察觉不到 */
    HOME_IDLE,

    /** 进专注前的房间：比首页略明显一点，暗示"它准备好了" */
    ROOM_SETUP,

    /** 首次专注：共振呼吸频率 5.5 次/分 */
    FOCUS_FIRST,

    /** 常规专注：11 次/分静息节奏 */
    FOCUS_REST,

    /** 冥想意图：4s 吸 / 6s 呼，引导周期 10s */
    FOCUS_MEDITATION,

    /** 结算页：和首页同档 —— 这一屏的主角是数字与揭晓，猫只是在旁边呼吸 */
    SETTLEMENT,
}

/**
 * @param fullBreathMs 一次完整呼吸（一吸一呼）的时长
 * @param amplitude 缩放峰值（1f + amplitude）
 */
data class BreathSpec(val fullBreathMs: Long, val amplitude: Float) {
    /** 动画半程（吸 或 呼）—— `tween` + `RepeatMode.Reverse` 要的是这个值 */
    val halfCycleMs: Long get() = fullBreathMs / 2

    /**
     * 横向振幅：比纵向小一截，像腹部微凸而不是整只猫在放大缩小。
     * 0.6 这个比例来自手账风重构里那版双轴呼吸（1.025 / 1.015），
     * 这里把它变成从同一张表派生，而不是两处各写一个魔数。
     */
    val amplitudeX: Float get() = amplitude * 0.6f
}

fun breathSpecFor(scene: BreathScene): BreathSpec = when (scene) {
    // 趴着睡觉的猫：慢而几乎看不见，余光里只觉得"它在"
    BreathScene.HOME_IDLE -> BreathSpec(fullBreathMs = 8_000L, amplitude = 0.012f)
    BreathScene.ROOM_SETUP -> BreathSpec(fullBreathMs = 7_000L, amplitude = 0.016f)
    // 共振呼吸 5.5 次/分：首次专注时用户会不自觉地跟上它
    BreathScene.FOCUS_FIRST -> BreathSpec(fullBreathMs = GlimMotion.BreathCalmMs, amplitude = 0.025f)
    // 11 次/分，成人静息区间的下沿
    BreathScene.FOCUS_REST -> BreathSpec(fullBreathMs = GlimMotion.BreathRestMs, amplitude = 0.025f)
    // 冥想引导 6 次/分，振幅最大（这一档是要被跟随的）
    BreathScene.FOCUS_MEDITATION -> BreathSpec(fullBreathMs = 10_000L, amplitude = 0.05f)
    BreathScene.SETTLEMENT -> BreathSpec(fullBreathMs = 8_000L, amplitude = 0.012f)
}

/** 每分钟呼吸次数 */
fun breathsPerMinute(spec: BreathSpec): Float = 60_000f / spec.fullBreathMs

/**
 * 给整幅猫图加呼吸。
 *
 * 用 `graphicsLayer` 而不是改布局尺寸：缩放只发生在绘制阶段，
 * 不触发重新测量/布局，也就不会把旁边的文字顶来顶去。
 */
@Composable
fun Modifier.catBreath(scene: BreathScene): Modifier = catBreath(breathSpecFor(scene))

@Composable
fun Modifier.catBreath(spec: BreathSpec): Modifier {
    // 呼吸是"它还活着"的唯一信号，减弱动态效果时降幅而不是关掉 ——
    // 彻底静止的猫看起来是死的（见 MotionPolicy 的说明）
    val amplitude = MotionPolicy.breathAmplitude(spec.amplitude, LocalReduceMotion.current)
    val transition = rememberInfiniteTransition(label = "catBreath")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f + amplitude,
        animationSpec = infiniteRepeatable(
            animation = tween(spec.halfCycleMs.toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "catBreathScale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * 呼吸缩放值，供 **Canvas 绘制**使用。
 *
 * 为什么不直接用 [catBreath]：`graphicsLayer` 会把内容渲染进一张透明离屏层，
 * 层里没有纸色，`BlendMode.Multiply` 就等于对着透明底叠底 —— 白底不会被吃掉，
 * 首页会出现一块明显的浅色矩形（真机实测）。把缩放放进 DrawScope 里，
 * 正片叠底仍作用于屏幕上的纸色，白底才会真正消失。
 */
@Composable
fun rememberCatBreathScale(scene: BreathScene): Float {
    val spec = breathSpecFor(scene)
    val amplitude = MotionPolicy.breathAmplitude(spec.amplitude, LocalReduceMotion.current)
    val transition = rememberInfiniteTransition(label = "catBreathDraw")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f + amplitude,
        animationSpec = infiniteRepeatable(
            animation = tween(spec.halfCycleMs.toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "catBreathDrawScale",
    )
    return scale
}
