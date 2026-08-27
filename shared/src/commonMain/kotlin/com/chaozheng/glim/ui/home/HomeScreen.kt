package com.chaozheng.glim.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.home_login_entry
import com.chaozheng.glim.shared.generated.resources.home_login_hint
import com.chaozheng.glim.shared.generated.resources.home_start_focus
import com.chaozheng.glim.shared.generated.resources.home_today_minutes
import com.chaozheng.glim.shared.generated.resources.skin_maine_coon
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import com.chaozheng.glim.ui.skins.formNameRes
import com.chaozheng.glim.util.startOfTodayMillis
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 场景化首页：
 * - 背景 = 猫咪图模糊压暗填充（无生硬色块），前景 = Fit 完整猫咪
 * - 首页图底部亮度预测量测均 >0.8（浅色）→ 底部文字用深墨色
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun HomeScreen(
    focusRepository: FocusRepository,
    catRepository: CatRepository,
    isLoggedIn: Boolean,
    onStartFocus: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenAccount: () -> Unit,
) {
    val cat by catRepository.observeCat().collectAsState(initial = null)
    val todayMinutes by focusRepository.observeTodaySeconds(startOfTodayMillis()).collectAsState(initial = 0L)
    val form = cat?.formLevel ?: 1
    val awakened = cat?.awakened ?: false
    val darkTheme = isSystemInDarkTheme()
    val art = catDisplayImageRes(form, awakened)

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. 背景填充：猫咪图模糊 + 压暗（替代浅色纸块）
        Image(
            painter = painterResource(art),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(24.dp)
                .alpha(0.55f),
            contentScale = ContentScale.Crop,
        )

        // 2. 呼吸光晕（随昼夜氛围 + 形态增强）
        BreathingGlow(
            intensity = if (form >= 4) 0.9f else 0.5f,
            glowColor = GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize(),
        )

        // 3. 完整猫咪（Fit，不裁切；四边渐变柔化，与模糊背景平滑过渡）
        Image(
            painter = painterResource(art),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .softEdgeFade(),
            contentScale = ContentScale.Fit,
        )

        // 4. 右上角账号入口（唯一次级入口，避开状态栏）
        FilledTonalButton(
            onClick = onOpenAccount,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(12.dp),
        ) {
            Text(if (isLoggedIn) "👤" else stringResource(Res.string.home_login_entry))
        }

        // 4b. 左上角统计入口（Pro 看板，避开状态栏）
        FilledTonalButton(
            onClick = onOpenStats,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(12.dp),
        ) {
            Text("📊")
        }

        // 5. 底部信息区：名字/形态 · 今日分钟 · 唯一主按钮（深墨自适应色）
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "${cat?.name?.takeIf { it.isNotBlank() } ?: stringResource(formNameRes(form))} · ${stringResource(Res.string.skin_maine_coon)}",
                style = MaterialTheme.typography.titleMedium,
                color = GlimColors.Ink,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.home_today_minutes, todayMinutes / 60),
                style = MaterialTheme.typography.titleLarge,
                color = GlimColors.Ink,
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
                        color = GlimColors.InkSub,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** 图片四边渐变柔化（DstIn 用图片自身 alpha 遮罩）：与模糊背景平滑过渡，消除硬边界 */
private fun Modifier.softEdgeFade(): Modifier = this.drawWithContent {
    drawContent()
    val w = size.width
    val h = size.height
    val fade = 56.dp.toPx()
    // 上
    drawRect(
        brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black), startY = 0f, endY = fade),
        size = Size(w, fade),
        blendMode = BlendMode.DstIn,
    )
    // 下
    drawRect(
        brush = Brush.verticalGradient(listOf(Color.Black, Color.Transparent), startY = 0f, endY = fade),
        topLeft = Offset(0f, h - fade),
        size = Size(w, fade),
        blendMode = BlendMode.DstIn,
    )
    // 左
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), startX = 0f, endX = fade),
        size = Size(fade, h),
        blendMode = BlendMode.DstIn,
    )
    // 右
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = 0f, endX = fade),
        topLeft = Offset(w - fade, 0f),
        size = Size(fade, h),
        blendMode = BlendMode.DstIn,
    )
}
