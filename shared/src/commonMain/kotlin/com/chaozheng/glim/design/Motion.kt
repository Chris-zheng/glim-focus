package com.chaozheng.glim.design

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * 动效收口（D5）。
 *
 * 全 app 只允许两种运动语言，多一种就开始"花"：
 *
 *  1. **纸张落下**（本文件 [paperDrop]）：进场时下沉 8dp、淡入，120ms。
 *     用 [FastOutSlowInEasing] —— 快起慢落，像纸被放下而不是弹出来。
 *  2. **肉垫回弹**（`cozy/SquishyModifier.kt` 的 `squishyClick`）：按压缩到 0.94，
 *     松手带阻尼弹簧。这一条已在首页与专注页用着，D5 把其余可点区域也接上。
 *
 * 呼吸（`CatBreath.kt`）不算在内：它是常驻的生命体征，不是交互反馈。
 */
object GlimEnter {
    /** 单项进场时长。超过 ~150ms 就会被感知成"等待"，而不是"出现" */
    const val DurationMs = 120

    /** 相邻两项的错开间隔 */
    const val StaggerMs = 30

    /**
     * 参与错开的最大项数。
     *
     * 不设上限的话，长列表里第 40 条要等 1.2 秒才出现 —— 用户滑到那儿时
     * 看到的是一片空白慢慢长出来，像卡顿而不是动效。
     * 前 6 项错开已经足够让人读出"一张张落下"的节奏，之后一起出现。
     */
    const val MaxStaggerItems = 6

    /** 第 index 项该等多久。纯函数，便于把上面那条上限钉住 */
    fun delayMsFor(index: Int): Long {
        val capped = index.coerceIn(0, MaxStaggerItems)
        return capped.toLong() * StaggerMs
    }

    /** 下沉距离（dp）：8 刚好能看见，再多就像在"掉" */
    const val DropDp = 8f
}

/**
 * 纸张落下：进场时轻轻下沉并淡入。
 *
 * 用 `graphicsLayer` 而不是改布局：位移只发生在绘制阶段，
 * 不会把相邻元素顶来顶去，也不触发重新测量。
 *
 * @param index 在同一组里的序号，用来错开（见 [GlimEnter.delayMsFor]）
 */
@Composable
fun Modifier.paperDrop(index: Int = 0, enabled: Boolean = true): Modifier {
    // 减弱动态效果时直接按最终态渲染：进场动画是纯装饰，关掉没有信息损失
    if (!enabled || !MotionPolicy.enterEnabled(LocalReduceMotion.current)) return this
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(GlimEnter.delayMsFor(index))
        shown = true
    }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(GlimEnter.DurationMs, easing = FastOutSlowInEasing),
        label = "paperDrop",
    )
    return this.graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * GlimEnter.DropDp.dp.toPx()
    }
}


// ---------------------------------------------------------------- 减弱动态效果

/**
 * 当前是否要减弱动态效果。由 `App()` 在顶层提供（读系统设置），全 app 的动效都看它。
 *
 * 默认 false：没有被显式提供时（比如单独预览一个屏）按正常动效走。
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** 给整棵树提供减弱动态效果的值 */
fun provideReduceMotion(enabled: Boolean): ProvidedValue<Boolean> = LocalReduceMotion provides enabled

/**
 * 减弱动态效果时各处怎么退让。
 *
 * **不是一刀切地"全关"**，三条分别对待：
 *
 * 1. **纯装饰性的运动直接取消**（进场落下、按压回弹的缩放）——
 *    它们只负责好看，关掉没有信息损失。
 * 2. **携带信息的运动降幅但不消失**（呼吸）——
 *    呼吸是"它还活着"的唯一信号，关掉会让猫看起来死了；
 *    降到 0.4% 几乎看不出起伏，但光影仍在极缓地变化。
 * 3. **买来的内容不关，只冻结**（氛围粒子）——
 *    雨雪萤火是 Glim+ 的商品。关掉等于让付过钱的人"因为开了无障碍而少拿东西"，
 *    所以改为停在一个固定相位：还是下着雨的房间，只是雨不动了。
 *
 * 触感反馈不受影响 —— 它不是动效，而且对前庭敏感的用户反而是更可靠的反馈。
 */
object MotionPolicy {

    /** 进场落下：纯装饰，关掉 */
    fun enterEnabled(reduceMotion: Boolean): Boolean = !reduceMotion

    /** 呼吸振幅：降到极低但不为零（见上面第 2 条） */
    fun breathAmplitude(base: Float, reduceMotion: Boolean): Float =
        if (reduceMotion) 0.004f else base

    /** 按压缩放：关掉形变，触感照旧 */
    fun pressScale(base: Float, reduceMotion: Boolean): Float = if (reduceMotion) 1f else base

    /** 氛围粒子是否继续流动。false 表示冻结在 [FROZEN_PHASE]，而不是不画 */
    fun particlesAnimated(reduceMotion: Boolean): Boolean = !reduceMotion

    /**
     * 冻结相位。取 0.35 而不是 0：
     * 0 那一帧雨丝正好都在画面顶端、萤火全灭，看起来像没画出来。
     */
    const val FROZEN_PHASE = 0.35f

    /** 光晕/星尘这类脉动的透明度：冻结成中间值，不再一亮一暗 */
    fun pulseAlpha(min: Float, max: Float, reduceMotion: Boolean, animated: Float): Float =
        if (reduceMotion) (min + max) / 2f else animated
}


// ---------------------------------------------------------------- 超大字号

/**
 * 字号放大到多少时，横排的若干张卡要改成竖排。
 *
 * 1.6 这个门槛来自实测：iPhone 的 accessibility 档位下，
 * 「This week」这种两词标签在三等分宽度里会折行，三张卡高度参差、数字被挤到卡片下沿。
 * 与其让它们挤在一行，不如一行一张 —— 横向空间是有限的，纵向不是。
 */
fun stackCardsAtFontScale(fontScale: Float): Boolean = fontScale > 1.6f

/**
 * 固定比例图形（日期邮戳这类）内部允许的最大字号倍率。
 *
 * 邮戳是一个圆：文字无限放大会把圆撑破或被裁掉。
 * 因此圆本身随字号放大（到 1.3 倍封顶），文字也在同一倍率内缩放 ——
 * 代价是超大字号下邮戳里的日期不会继续变大，所以**必须给它补 VoiceOver 读法**，
 * 让读不清的人仍然拿得到日期。
 */
const val FIXED_GRAPHIC_MAX_FONT_SCALE = 1.3f

fun clampGraphicFontScale(fontScale: Float): Float =
    fontScale.coerceIn(1f, FIXED_GRAPHIC_MAX_FONT_SCALE)
