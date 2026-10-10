package com.chaozheng.glim.design.cozy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.GlimColors

/**
 * 手账风温润卡片容器：
 * 采用大弧度超椭圆/圆角、温暖纯净的燕麦烤奶白底色、微光暖白/暖金描边与暖金漫反射微阴影。
 * 彻底告别生硬工业方块与冷黑数码阴影。
 */
@Composable
fun CozyCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    backgroundColor: Color = GlimColors.CardWarm,
    borderColor: Color = GlimColors.CardBorderWarm,
    elevation: Dp = 1.dp,
    shape: Shape = RoundedCornerShape(cornerRadius),
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = GlimColors.ShadowWarm,
                spotColor = GlimColors.ShadowWarm,
            )
            .clip(shape)
            .background(backgroundColor)
            .border(width = 0.8.dp, color = borderColor, shape = shape),
        content = content,
    )
}
