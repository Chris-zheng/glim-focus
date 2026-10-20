package com.chaozheng.glim.design.cozy

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import com.chaozheng.glim.design.LocalReduceMotion
import com.chaozheng.glim.design.MotionPolicy
import com.chaozheng.glim.util.playSoftTapHaptic

/**
 * 软萌肉垫回弹按压扩展：
 * 用户按压时，微弱缩放到 0.94f，松手时带微弱物理阻尼弹簧回弹。
 * 配合轻微触觉反馈（playSoftTapHaptic），双端 100% 跨平台流畅运行。
 */
@Composable
fun Modifier.squishyClick(
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
    hapticFeedback: Boolean = true,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    LaunchedEffect(isPressed) {
        if (isPressed && enabled && hapticFeedback) {
            playSoftTapHaptic()
        }
    }
    // 减弱动态效果时只关形变，触感照留 —— 触觉不是动效，
    // 对前庭敏感的用户反而是更可靠的那条反馈
    val targetScale = MotionPolicy.pressScale(pressedScale, LocalReduceMotion.current)
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) targetScale else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "squishyScale",
    )
    return this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = null, // 自带弹性形变反馈，消除数码生硬灰圈水波纹
            enabled = enabled,
            onClick = onClick,
        )
}
