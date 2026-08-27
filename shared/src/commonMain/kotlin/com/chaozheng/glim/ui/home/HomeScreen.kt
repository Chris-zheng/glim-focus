package com.chaozheng.glim.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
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
import com.chaozheng.glim.shared.generated.resources.home_cat_placeholder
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
        // 呼吸光晕背景（随形态增强：天界神猫最强；随主题切换日/夜暖金光）
        BreathingGlow(
            intensity = if (form >= 4) 1f else 0.55f,
            glowColor = if (darkTheme) GlimColors.GlowDark else GlimColors.GlowLight,
            modifier = Modifier.fillMaxSize(),
        )

        // 右上角账号入口（未登录显示"登录"，已登录显示 👤）
        FilledTonalButton(
            onClick = onOpenAccount,
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        ) {
            Text(if (isLoggedIn) "👤" else stringResource(Res.string.home_login_entry))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))

            // 缅因猫形态图（幼猫→成猫→灵猫→天界神猫）
            Image(
                painter = painterResource(formImageRes(form)),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.78f)
                    .clip(RoundedCornerShape(28.dp)),
                contentScale = ContentScale.Crop,
            )

            Spacer(Modifier.height(20.dp))
            Text(
                text = "${stringResource(formRes(form))} · ${stringResource(Res.string.skin_maine_coon)}",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(Res.string.home_cat_placeholder),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(Res.string.home_today_minutes, todayMinutes / 60),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(28.dp))
            Button(onClick = onStartFocus, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.home_start_focus))
            }
            if (!isLoggedIn) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onOpenAccount) {
                    Text(
                        text = stringResource(Res.string.home_login_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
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
        initialValue = 0.22f * intensity,
        targetValue = 0.62f * intensity,
        animationSpec = infiniteRepeatable(
            animation = tween(GlimMotion.BreathMaxMs.toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )
    val scale by transition.animateFloat(
        initialValue = 0.9f,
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
