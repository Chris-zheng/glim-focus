package com.chaozheng.glim.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.splash_day_x
import com.chaozheng.glim.shared.generated.resources.splash_first_day
import com.chaozheng.glim.shared.generated.resources.splash_tap_skip
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 启动即景（计划书 T0）：替代闪屏——
 * 黑场 → 猫咪在暖光中渐现（未睁眼幼猫用闭眼图）→ 字幕"第 X 天，它又在等你"→ 自动淡出。
 * 全程可轻触跳过。总时长约 4 秒：渐入 0.9s + 字幕完整停留 2.4s + 渐出 0.8s，
 * 保证一句话被真正读完再消失（用户反馈"还没看清就没了"，此前字幕只停留约 1 秒）。
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun SplashLayer(
    form: Int,
    awakened: Boolean,
    skinId: String = com.chaozheng.glim.model.SkinIds.MAINE_COON,
    dayCount: Int,
    isFirstLaunch: Boolean,
    onFinish: () -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()
    val art = catDisplayImageRes(form, awakened, skinId)

    val appear = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        appear.animateTo(1f, tween(900))
        delay(2400) // 字幕完整停留：留足阅读时间（此前仅 1000ms，用户反馈看不清）
        fade.animateTo(0f, tween(800))
        onFinish()
    }

    val vis = appear.value * fade.value

    // 自适应对比色：本层从黑场渐入到浅色水彩插画，两端的正确文字色相反，
    // 单一颜色必然有一端不可读（原先固定用 SceneText 近白，插画显现后即消失）。
    // 随渐入进度在"深底浅字"与"浅底深字"之间插值；阴影沿用专注页的柔和参数。
    val titleColor = lerp(GlimColors.SceneText, GlimColors.Ink, vis)
    val subColor = lerp(GlimColors.SceneTextSoft, GlimColors.InkSub, vis)
    val textShadow = Shadow(color = Color(0x33000000), offset = Offset(0f, 1f), blurRadius = 3f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onFinish() },
    ) {
        Image(
            painter = painterResource(art),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().alpha(vis),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(vis)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x66FFC978), Color.Transparent),
                    )
                ),
        )
        BreathingGlow(
            intensity = 0.6f,
            glowColor = GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize().alpha(vis),
        )

        Text(
            text = if (isFirstLaunch) {
                stringResource(Res.string.splash_first_day)
            } else {
                stringResource(Res.string.splash_day_x, dayCount)
            },
            style = MaterialTheme.typography.titleLarge.copy(shadow = textShadow),
            color = titleColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 120.dp)
                .alpha(vis),
        )
        Text(
            text = stringResource(Res.string.splash_tap_skip),
            style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow),
            color = subColor,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .statusBarsPadding()
                .padding(bottom = 24.dp),
        )
    }
}
