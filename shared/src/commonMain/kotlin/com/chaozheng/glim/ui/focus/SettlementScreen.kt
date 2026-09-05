package com.chaozheng.glim.ui.focus

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.BadgeFirstIcon
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.domain.focus.FocusResult
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.badge_first_caption
import com.chaozheng.glim.shared.generated.resources.badge_first_title
import com.chaozheng.glim.shared.generated.resources.settlement_done
import com.chaozheng.glim.shared.generated.resources.settlement_evolved
import com.chaozheng.glim.shared.generated.resources.settlement_exp
import com.chaozheng.glim.shared.generated.resources.settlement_login_prompt
import com.chaozheng.glim.shared.generated.resources.settlement_minutes_unit
import com.chaozheng.glim.shared.generated.resources.settlement_rub
import com.chaozheng.glim.shared.generated.resources.settlement_title
import com.chaozheng.glim.shared.generated.resources.settlement_unlocked
import com.chaozheng.glim.shared.generated.resources.settlement_partial
import com.chaozheng.glim.shared.generated.resources.settlement_witness
import com.chaozheng.glim.shared.generated.resources.settlement_words
import com.chaozheng.glim.shared.generated.resources.share_caption
import com.chaozheng.glim.shared.generated.resources.share_moment
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import com.chaozheng.glim.ui.skins.formNameRes
import com.chaozheng.glim.ui.skins.formTransitionImageRes
import com.chaozheng.glim.ui.skins.skinNameRes
import com.chaozheng.glim.util.shareText
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 结算全屏仪式页（《UI 视觉设计规范》C3）：
 * 整幅场景 + 大数字时长 + EXP + 解锁/进化揭晓 + 猫咪心得，替代打断式弹窗。
 * 被见证（C5）：中断结算时台灯光闪一瞬，心得换为"它知道，但从不怪你"；当日第 3 次中断 → 蹭手。
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun SettlementScreen(
    result: FocusResult,
    form: Int,
    skinId: String = com.chaozheng.glim.model.SkinIds.MAINE_COON,
    formAdvanced: Boolean,
    awakened: Boolean,
    interrupted: Boolean = false,
    interruptedToday: Int = 0,
    isLoggedIn: Boolean = true,
    onRequestLogin: () -> Unit = {},
    onFinish: () -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()
    val shareCaption = stringResource(Res.string.share_caption)

    // 皮肤解锁 / 进化揭晓：金色弹入动画
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val popScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.7f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "popScale",
    )
    val popAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(300),
        label = "popAlpha",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // 场景：当前形态猫图 + 压暗 + 呼吸光晕（进化时增强）
        Image(
            painter = painterResource(catDisplayImageRes(form, awakened, skinId)),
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
            glowColor = GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize(),
        )

        // 被见证：台灯光闪一瞬（中断结算）
        if (interrupted) {
            LampFlicker(modifier = Modifier.fillMaxSize())
        }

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
                    modifier = Modifier.scale(popScale).alpha(popAlpha),
                )
            }
            if (formAdvanced) {
                Spacer(Modifier.height(12.dp))
                // 进化过渡图漫画跳出（transition 帧弹入）
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .scale(popScale)
                        .alpha(popAlpha),
                ) {
                    Image(
                        painter = painterResource(formTransitionImageRes(form)),
                        contentDescription = null,
                        modifier = Modifier.width(160.dp).height(200.dp),
                        contentScale = ContentScale.Crop,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.settlement_evolved, stringResource(formNameRes(form))),
                    style = MaterialTheme.typography.titleMedium,
                    color = GlimColors.SceneTextGold,
                )
            }

            Spacer(Modifier.height(28.dp))
            // 猫咪心得：正常"陪到底" / 被见证"它知道，但从不怪你"
            Text(
                text = when {
                    interrupted -> stringResource(Res.string.settlement_witness)
                    // 未达完成门槛：不能用"陪到底"的口径，否则与"没有成长"自相矛盾
                    !result.completed -> stringResource(Res.string.settlement_partial)
                    else -> stringResource(Res.string.settlement_words)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = GlimColors.SceneTextSoft,
                textAlign = TextAlign.Center,
            )
            if (interruptedToday >= 3) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.settlement_rub),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlimColors.SceneTextGold,
                )
            }
            Spacer(Modifier.height(36.dp))
            // 首次专注完成：开端徽章（你们的第一段时光）+ 登录提醒
            if (result.isFirstFocus) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BadgeFirstIcon(
                        color = GlimColors.SceneTextGold,
                        modifier = Modifier.width(36.dp).height(36.dp).scale(popScale).alpha(popAlpha),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(Res.string.badge_first_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = GlimColors.SceneTextGold,
                            modifier = Modifier.scale(popScale).alpha(popAlpha),
                        )
                        Text(
                            text = stringResource(Res.string.badge_first_caption),
                            style = MaterialTheme.typography.bodySmall,
                            color = GlimColors.SceneTextSoft,
                            modifier = Modifier.scale(popScale).alpha(popAlpha),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
            // v1.0 账号功能已关闭（FeatureFlags.ACCOUNTS_ENABLED=false），
            // 首页与设置页的入口都已隐藏，此处是唯一漏网的登录提示。
            // 点进去会走到一个无法完成的流程 —— 与 Pro 试用、语言开关同属
            // "界面在、行为不在"，是本项目反复出现的一类缺陷。
            if (FeatureFlags.ACCOUNTS_ENABLED && result.isFirstFocus && !isLoggedIn) {
                TextButton(onClick = onRequestLogin) {
                    Text(
                        text = stringResource(Res.string.settlement_login_prompt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlimColors.SceneTextGold,
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            // 分享这一刻（v1.0）：生成分享卡
            TextButton(onClick = {
                shareText("Glim Focus 🐾 $shareCaption")
            }) {
                Text(
                    text = stringResource(Res.string.share_moment),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlimColors.SceneTextSoft,
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                Text(stringResource(Res.string.settlement_done), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** 被见证信号：台灯熄灭一瞬再亮起（120ms 暗 → 420ms 恢复） */
@Composable
private fun LampFlicker(modifier: Modifier = Modifier) {
    val dark = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        dark.snapTo(0f)
        dark.animateTo(0.55f, tween(120))
        dark.animateTo(0f, tween(420))
    }
    Box(modifier = modifier.background(Color.Black.copy(alpha = dark.value * 0.6f)))
}
