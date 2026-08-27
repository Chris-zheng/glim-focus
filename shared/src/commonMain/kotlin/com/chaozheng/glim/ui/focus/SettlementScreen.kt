package com.chaozheng.glim.ui.focus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.domain.focus.FocusResult
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.settlement_done
import com.chaozheng.glim.shared.generated.resources.settlement_evolved
import com.chaozheng.glim.shared.generated.resources.settlement_exp
import com.chaozheng.glim.shared.generated.resources.settlement_minutes_unit
import com.chaozheng.glim.shared.generated.resources.settlement_title
import com.chaozheng.glim.shared.generated.resources.settlement_unlocked
import com.chaozheng.glim.shared.generated.resources.settlement_words
import com.chaozheng.glim.ui.skins.formImageRes
import com.chaozheng.glim.ui.skins.formNameRes
import com.chaozheng.glim.ui.skins.skinNameRes
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 结算全屏仪式页（《UI 视觉设计规范》C3 / 旧版"结算页"）：
 * 整幅场景 + 大数字时长 + EXP + 解锁/进化揭晓 + 猫咪心得，替代打断式弹窗。
 * 铁律：进阶动画只在结算页呈现，绝不打断专注。
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun SettlementScreen(
    result: FocusResult,
    form: Int,
    formAdvanced: Boolean,
    onFinish: () -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()

    Box(modifier = Modifier.fillMaxSize()) {
        // 场景：当前形态猫图 + 压暗 + 呼吸光晕（进化时增强）
        Image(
            painter = painterResource(formImageRes(form)),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x66000000), Color(0xB8000000)))),
        )
        BreathingGlow(
            intensity = if (formAdvanced) 0.9f else 0.5f,
            glowColor = if (darkTheme) GlimColors.GlowDark else GlimColors.GlowLight,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(Res.string.settlement_title),
                style = MaterialTheme.typography.headlineMedium,
                color = GlimColors.SceneText,
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = "${result.actualSeconds / 60}",
                style = MaterialTheme.typography.displayLarge,
                color = GlimColors.SceneText,
            )
            Text(
                text = stringResource(Res.string.settlement_minutes_unit),
                style = MaterialTheme.typography.titleMedium,
                color = GlimColors.SceneTextSoft,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.settlement_exp, result.expEarned),
                style = MaterialTheme.typography.titleMedium,
                color = GlimColors.SceneTextGold,
            )

            result.unlockedSkinId?.let { skinId ->
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.settlement_unlocked, stringResource(skinNameRes(skinId))),
                    style = MaterialTheme.typography.titleMedium,
                    color = GlimColors.SceneTextGold,
                )
            }
            if (formAdvanced) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.settlement_evolved, stringResource(formNameRes(form))),
                    style = MaterialTheme.typography.titleMedium,
                    color = GlimColors.SceneTextGold,
                )
            }

            Spacer(Modifier.height(28.dp))
            Text(
                text = stringResource(Res.string.settlement_words),
                style = MaterialTheme.typography.bodyMedium,
                color = GlimColors.SceneTextSoft,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(36.dp))
            Button(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                Text(stringResource(Res.string.settlement_done), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
