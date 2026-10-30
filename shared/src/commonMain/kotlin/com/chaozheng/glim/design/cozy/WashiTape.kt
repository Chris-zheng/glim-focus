package com.chaozheng.glim.design.cozy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.GlimColors

/**
 * 手账和纸胶带装饰（Washi Tape）：
 * 半透明暖橘/苔绿质感，贴在便签或卡片顶部，营造成手贴便签的治愈手作感。
 */
@Composable
fun WashiTape(
    modifier: Modifier = Modifier,
    width: Dp = 48.dp,
    height: Dp = 12.dp,
    color: Color = GlimColors.WashiOrange,
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(2.dp))
            .background(color)
            .border(width = 0.5.dp, color = GlimColors.CardBorderWarm, shape = RoundedCornerShape(2.dp)),
    )
}
