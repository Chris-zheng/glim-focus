package com.chaozheng.glim.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.GlimIcons
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.account_title
import com.chaozheng.glim.shared.generated.resources.home_login_entry
import com.chaozheng.glim.shared.generated.resources.home_login_hint
import com.chaozheng.glim.shared.generated.resources.home_start_focus
import com.chaozheng.glim.shared.generated.resources.home_synced
import com.chaozheng.glim.shared.generated.resources.home_today_minutes
import com.chaozheng.glim.shared.generated.resources.skin_maine_coon
import com.chaozheng.glim.shared.generated.resources.stats_title
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import com.chaozheng.glim.ui.skins.formNameRes
import com.chaozheng.glim.util.startOfTodayMillis
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 场景化首页：
 * - 单层背景 = 猫咪图 Crop 拉伸铺满全屏（与专注页同构，无前景/背景双层的接缝）
 * - 图片为 1143×2048（比例 0.558）竖构图：顶部/底部为纯色留白（顶部 12.5%、底部 22.9%），
 *   猫横贯 96% 宽度 → Crop 铺满时手机屏幕上下几乎零裁切（≤0.4%），猫完整、顶部天然无缝延伸
 * - 底部文字用深墨色（图片底部为浅色留白，可读性佳）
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
        // 1. 背景：单张图 Crop 拉伸铺满全屏（无边界、无柔化；顶部即图片留白延伸，无缝）
        Image(
            painter = painterResource(art),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        // 2. 呼吸光晕（随昼夜氛围 + 形态增强）
        BreathingGlow(
            intensity = if (form >= 4) 0.9f else 0.5f,
            glowColor = GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize(),
        )

        // 5. 底部信息区：名字/形态 · 今日分钟 · 主操作行（深墨自适应色）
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
            // 主操作行：[🏆成就] [开始专注] [⚙️设置] —— 放底部，不受刘海/状态栏影响
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(
                    onClick = onOpenStats,
                    modifier = Modifier.height(56.dp),
                ) {
                    Icon(
                        imageVector = GlimIcons.Trophy,
                        contentDescription = stringResource(Res.string.stats_title),
                    )
                }
                Button(
                    onClick = onStartFocus,
                    modifier = Modifier.weight(1f).height(56.dp),
                ) {
                    Text(stringResource(Res.string.home_start_focus), style = MaterialTheme.typography.titleMedium)
                }
                FilledTonalButton(
                    onClick = onOpenAccount,
                    modifier = Modifier.height(56.dp),
                ) {
                    Icon(
                        imageVector = GlimIcons.Settings,
                        contentDescription = stringResource(Res.string.account_title),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            if (isLoggedIn) {
                // 登录后：显示同步状态（不空白）
                Text(
                    text = stringResource(Res.string.home_synced),
                    style = MaterialTheme.typography.bodySmall,
                    color = GlimColors.InkSub,
                    textAlign = TextAlign.Center,
                )
            } else {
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
