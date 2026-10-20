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

/** 启动即景上次展示日（epochDay），用于避免每次冷启动都播放。 */
const val KEY_SPLASH_LAST_DAY = "splash_last_day"

/**
 * 启动即景是否应该出现：首次安装、今天还没看过、或离开 ≥3 天回来。
 *
 * 这是一个纯函数，便于把「每天最多一次」「久别回来仍然有仪式感」
 * 两条规则钉在单测里，而不是散落在 Compose 状态里。
 */
fun shouldShowSplash(
    isFirstLaunch: Boolean,
    gapDays: Int,
    lastSplashDay: Long?,
    today: Long,
): Boolean = isFirstLaunch || gapDays >= 3 || lastSplashDay != today

/**
 * 启动即景（计划书 T0）：替代闪屏——
 * 黑场 → 猫咪在暖光中渐现 → 字幕 → 自动淡出。
 * 全程可轻触跳过。总时长约 1.5 秒：渐入 0.45s + 停留 0.7s + 渐出 0.3s。
 * 每天最多一次；不是每次冷启动都拦在用户面前。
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
        appear.animateTo(1f, tween(450))
        delay(700)
        fade.animateTo(0f, tween(300))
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
