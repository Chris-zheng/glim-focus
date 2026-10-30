package com.chaozheng.glim.ui.home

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.analytics.AnalyticsEvents
import com.chaozheng.glim.analytics.analyticsTrack
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.readableWidth
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.guide_continue
import com.chaozheng.glim.shared.generated.resources.guide_first_hint
import com.chaozheng.glim.shared.generated.resources.guide_second_hint
import com.chaozheng.glim.shared.generated.resources.guide_skip
import com.chaozheng.glim.shared.generated.resources.guide_start
import com.chaozheng.glim.domain.activation.ActivationStore
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 首次引导完成标记（跳过或首轮专注完成即置位） */
const val KEY_ONBOARDING_DONE = "onboarding_done"

/** 引导是否已完成 */
fun isOnboardingDone(): Boolean = prefsGetString(KEY_ONBOARDING_DONE) != null

/**
 * 完成引导（跳过或首轮专注完成都走这里）。
 *
 * 只在本地第一次置位时发 `onboarding_done` —— 两个入口（跳过、首轮完成）
 * 不应该产生两条事件。
 */
fun completeOnboarding(source: String) {
    if (prefsGetString(KEY_ONBOARDING_DONE) != null) return
    prefsSetString(KEY_ONBOARDING_DONE, "1")
    analyticsTrack(
        AnalyticsEvents.ONBOARDING_DONE,
        mapOf("source" to source) + ActivationStore.commonProps(),
    )
}

/**
 * 首次引导卡（v1.0）：启动即景后、首次使用显示。
 * 步骤 1 一句鼓励（每分专注都会让小猫长大）→ 步骤 2 邀请开始第一轮专注（单主按钮 + 温和跳过）。
 * 全程无说教、无惩罚，只有陪伴口吻。
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun GuideOverlay(
    form: Int,
    awakened: Boolean,
    skinId: String,
    onStart: () -> Unit,
    onSkip: () -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()
    var step by remember { mutableStateOf(0) } // 0 = 提示一, 1 = 提示二

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Image(
            painter = painterResource(catDisplayImageRes(form, awakened, skinId)),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x33000000), Color(0x88000000)))),
        )
        BreathingGlow(
            intensity = 0.6f,
            glowColor = GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize(),
        )

        // 底部轻量面板（与专注设置页同款观感）：猫咪完整展示在画面中央，
        // 文案/按钮沉到底部，不再遮挡睡猫 —— 用户反馈"提示正好挡住猫，
        // 看不到它可爱的样子会打消开始第一轮专注的念头"。
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                // 引导是审核员看到的第一屏，iPad 上按钮会拉成横贯全屏的色带
                .readableWidth()
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x00F2E9DC),
                            GlimColors.PaperLight.copy(alpha = 0.96f),
                        )
                    )
                )
                .padding(horizontal = 36.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (step == 0) {
                // 第一段：告知性文案，按钮是"好"推进到邀请段（不在此处开始专注）
                Text(
                    text = stringResource(Res.string.guide_first_hint),
                    style = MaterialTheme.typography.headlineSmall,
                    color = GlimColors.Ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { step = 1 },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Text(stringResource(Res.string.guide_continue), style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onSkip) {
                    Text(
                        text = stringResource(Res.string.guide_skip),
                        style = MaterialTheme.typography.bodySmall,
                        color = GlimColors.InkSub,
                    )
                }
            } else {
                // 第二段：邀请开始第一轮专注，专注入口只在这里出现
                Text(
                    text = stringResource(Res.string.guide_second_hint),
                    style = MaterialTheme.typography.headlineSmall,
                    color = GlimColors.Ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    Text(stringResource(Res.string.guide_start), style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onSkip) {
                    Text(
                        text = stringResource(Res.string.guide_skip),
                        style = MaterialTheme.typography.bodySmall,
                        color = GlimColors.InkSub,
                    )
                }
            }
        }
    }
}
