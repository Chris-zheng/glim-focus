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
import com.chaozheng.glim.design.GlimShape

/**
 * 手账风温润卡片容器：
 * 采用大弧度圆角、温暖纯净的烤奶白底色、微光暖白/暖金描边与暖金漫反射微阴影。
 * 日间 A 圆角 18dp，夜间 C 圆角 22dp —— 由 [GlimShape.card] 跟着主题走。
 */
@Composable
fun CozyCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlimShape.card,
    backgroundColor: Color = GlimColors.CardAlt,
    borderColor: Color = GlimColors.CardBorderWarm,
    elevation: Dp = if (GlimColors.isNight) 0.dp else 1.dp,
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
