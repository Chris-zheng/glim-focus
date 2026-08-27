package com.chaozheng.glim.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.GlimMotion
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.cat_form_1
import com.chaozheng.glim.shared.generated.resources.cat_form_2
import com.chaozheng.glim.shared.generated.resources.cat_form_3
import com.chaozheng.glim.shared.generated.resources.form_cat
import com.chaozheng.glim.shared.generated.resources.form_celestial
import com.chaozheng.glim.shared.generated.resources.form_kitten
import com.chaozheng.glim.shared.generated.resources.form_sage
import com.chaozheng.glim.shared.generated.resources.home_login_entry
import com.chaozheng.glim.shared.generated.resources.home_login_hint
import com.chaozheng.glim.shared.generated.resources.home_start_focus
import com.chaozheng.glim.shared.generated.resources.home_today_minutes
import com.chaozheng.glim.shared.generated.resources.skin_maine_coon
import com.chaozheng.glim.util.startOfTodayMillis
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 场景文字用色：暖米白，浮在图片暗衬底上（保证可读） */
private val SceneText = Color(0xFFFFF6E9)
private val SceneTextSoft = Color(0xCCFFF6E9)

/**
 * 场景化首页（《UI 视觉设计规范》C1）：
 * 整幅猫咪 artwork 铺满为主视觉（非卡片），呼吸光晕叠加，底部一个主按钮，
 * 右上角唯一的次级入口（账号）。
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun HomeScreen(
    focusRepository: FocusRepository,
    catRepository: CatRepository,
    isLoggedIn: Boolean,
    onStartFocus: () -> Unit,
    onOpenAccount: () -> Unit,
) {
    val cat by catRepository.observeCat().collectAsState(initial = null)
    val todayMinutes by focusRepository.observeTodaySeconds(startOfTodayMillis()).collectAsState(initial = 0L)
    val form = cat?.formLevel ?: 1
    val darkTheme = isSystemInDarkTheme()

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. 整幅猫咪场景铺满
        Image(
            painter = painterResource(formImageRes(form)),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        // 2. 呼吸光晕叠加（随主题与形态）
        BreathingGlow(
            intensity = if (form >= 4) 0.9f else 0.5f,
            glowColor = if (darkTheme) GlimColors.GlowDark else GlimColors.GlowLight,
            modifier = Modifier.fillMaxSize(),
        )

        // 3. 底部渐变暗衬底，保证文字可读
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(300.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xB8000000)))),
        )

        // 4. 右上角账号入口（唯一次级入口）
        FilledTonalButton(
            onClick = onOpenAccount,
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
        ) {
            Text(if (isLoggedIn) "👤" else stringResource(Res.string.home_login_entry))
        }

        // 5. 底部信息区：形态·名字 / 今日分钟 / 唯一主按钮
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "${stringResource(formRes(form))} · ${stringResource(Res.string.skin_maine_coon)}",
                style = MaterialTheme.typography.titleMedium,
                color = SceneText,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.home_today_minutes, todayMinutes / 60),
                style = MaterialTheme.typography.titleLarge,
                color = SceneText,
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onStartFocus,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                Text(stringResource(Res.string.home_start_focus), style = MaterialTheme.typography.titleMedium)
            }
            if (!isLoggedIn) {
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = onOpenAccount) {
                    Text(
                        text = stringResource(Res.string.home_login_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = SceneTextSoft,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** 呼吸光晕：径向暖光按 1200~1800ms 周期平滑律动 */
@Composable
private fun BreathingGlow(
    intensity: Float,
    glowColor: Color,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "breath")
    val alpha by transition.animateFloat(
        initialValue = 0.16f * intensity,
        targetValue = 0.42f * intensity,
        animationSpec = infiniteRepeatable(
            animation = tween(GlimMotion.BreathMaxMs.toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )
    val scale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(GlimMotion.BreathMaxMs.toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowScale",
    )
    Canvas(modifier = modifier) {
        val radius = size.minDimension * 0.55f * scale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = alpha), Color.Transparent),
                center = Offset(size.width / 2f, size.height * 0.42f),
                radius = radius,
            ),
            radius = radius,
            center = Offset(size.width / 2f, size.height * 0.42f),
        )
    }
}

@OptIn(ExperimentalResourceApi::class)
private fun formImageRes(form: Int): DrawableResource = when (form) {
    3 -> Res.drawable.cat_form_3
    2 -> Res.drawable.cat_form_2
    else -> Res.drawable.cat_form_1 // 形态 1；形态 4 复用形态 3 图 + 增强光效
}

private fun formRes(form: Int): StringResource = when (form) {
    4 -> Res.string.form_celestial
    3 -> Res.string.form_sage
    2 -> Res.string.form_cat
    else -> Res.string.form_kitten
}
