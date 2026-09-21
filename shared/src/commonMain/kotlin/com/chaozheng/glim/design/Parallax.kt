package com.chaozheng.glim.design

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * 2.5D 视差：把一幅画按远近拆成若干层，各层随输入做不同幅度的位移，造出景深。
 *
 * 为什么是这个方案而不是实时 3D：见《未来版本展望》§九。
 * 一句话：水彩笔触是本产品的差异化，把它换成通用 3D mesh 等于自毁差异化；
 * 而视差完全在现有 Compose/Skia 栈内完成，零新依赖、零新渲染栈。
 *
 * 位移与缩放都抽成纯函数（[parallaxShiftPx] / [parallaxCoverScale]），便于单测穷举 ——
 * 这类「只有真机上肉眼可见」的逻辑，改错不会有编译错误。
 */

/** 一层画面。[depth] 0 = 最远（几乎不动），1 = 最近（位移最大）。 */
data class ParallaxLayer(
    val depth: Float,
    val content: @Composable (Modifier) -> Unit,
)

/**
 * 归一化输入（[-1,1]）→ 该层位移像素。
 * 越靠近观察者的层位移越大，这正是产生景深错觉的原因。
 */
fun parallaxShiftPx(input: Float, depth: Float, maxShiftPx: Float): Float =
    input.coerceIn(-1f, 1f) * depth.coerceIn(0f, 1f) * maxShiftPx

/**
 * 每层需要的放大倍数：层要移动 ±shift，就必须比容器大出 2×shift，否则位移时会露出边缘。
 * [sizePx] <= 0（首帧还没测量到尺寸）时返回 1，不放大。
 */
fun parallaxCoverScale(depth: Float, maxShiftPx: Float, sizePx: Float): Float {
    if (sizePx <= 0f) return 1f
    return 1f + (2f * depth.coerceIn(0f, 1f) * maxShiftPx) / sizePx
}

/**
 * 视差场景容器。
 *
 * 输入来源：手指拖动（松手后弹回）+ 静置时的缓慢自动漂移。
 * **刻意不接陀螺仪**：传感器要走 expect/actual，且在「放下手机」的产品语境里，
 * 手机通常是扣着的 —— 先用触摸与漂移验证机制与性能，传感器留到美术分层就绪后再评估。
 */
@Composable
fun ParallaxScene(
    layers: List<ParallaxLayer>,
    modifier: Modifier = Modifier,
    maxShift: Dp = 20.dp,
    autoDrift: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    var dragging by remember { mutableStateOf(false) }
    var rawX by remember { mutableStateOf(0f) }
    var rawY by remember { mutableStateOf(0f) }

    val drift = rememberInfiniteTransition(label = "parallaxDrift")
    val phase by drift.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(12_000), RepeatMode.Restart),
        label = "parallaxPhase",
    )

    // 静置时缓慢漂移（幅度只有手动的三分之一），让画面「活着」而不喧宾夺主
    val targetX = if (dragging) rawX else if (autoDrift) sin(phase) * 0.33f else 0f
    val targetY = if (dragging) rawY else if (autoDrift) sin(phase * 0.6f) * 0.2f else 0f

    val inputX by animateFloatAsState(targetX, spring(), label = "parallaxX")
    val inputY by animateFloatAsState(targetY, spring(), label = "parallaxY")

    val density = LocalDensity.current
    val maxShiftPx = with(density) { maxShift.toPx() }

    Box(
        modifier = modifier
            .onSizeChanged { size = it }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = { dragging = false; rawX = 0f; rawY = 0f },
                    onDragCancel = { dragging = false; rawX = 0f; rawY = 0f },
                ) { change, drag ->
                    change.consume()
                    val w = size.width.takeIf { it > 0 } ?: 1
                    val h = size.height.takeIf { it > 0 } ?: 1
                    rawX = (rawX + drag.x / (w / 2f)).coerceIn(-1f, 1f)
                    rawY = (rawY + drag.y / (h / 2f)).coerceIn(-1f, 1f)
                }
            },
    ) {
        layers.forEach { layer ->
            val scale = parallaxCoverScale(layer.depth, maxShiftPx, size.width.toFloat())
            layer.content(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = parallaxShiftPx(inputX, layer.depth, maxShiftPx)
                        translationY = parallaxShiftPx(inputY, layer.depth, maxShiftPx)
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }
        content()
    }
}
