package com.chaozheng.glim.design

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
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
    if (!enabled) return this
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
