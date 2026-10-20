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
import com.chaozheng.glim.design.BreathScene
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.SparklesOverlay
import com.chaozheng.glim.design.catBreath
import com.chaozheng.glim.design.BadgeFirstIcon
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.readableWidth
import com.chaozheng.glim.design.cozy.CozyCard
import com.chaozheng.glim.domain.focus.FocusResult
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.badge_first_caption
import com.chaozheng.glim.shared.generated.resources.badge_first_title
import com.chaozheng.glim.shared.generated.resources.settlement_done
import com.chaozheng.glim.shared.generated.resources.settlement_evolved
import com.chaozheng.glim.shared.generated.resources.settlement_evolved_sub
import com.chaozheng.glim.shared.generated.resources.settlement_exp
import com.chaozheng.glim.shared.generated.resources.settlement_exp_label
import com.chaozheng.glim.shared.generated.resources.settlement_login_prompt
import com.chaozheng.glim.shared.generated.resources.settlement_minutes_unit
import com.chaozheng.glim.shared.generated.resources.settlement_rub
import com.chaozheng.glim.shared.generated.resources.settlement_title
import com.chaozheng.glim.shared.generated.resources.settlement_unlocked
import com.chaozheng.glim.shared.generated.resources.settlement_noticed_label
import com.chaozheng.glim.shared.generated.resources.settlement_partial
import com.chaozheng.glim.shared.generated.resources.settlement_witness
import com.chaozheng.glim.shared.generated.resources.settlement_words
import com.chaozheng.glim.shared.generated.resources.week_card_minutes
import com.chaozheng.glim.shared.generated.resources.encounter_dust_1
import com.chaozheng.glim.shared.generated.resources.encounter_dust_2
import com.chaozheng.glim.shared.generated.resources.paywall_entry_from_share
import com.chaozheng.glim.shared.generated.resources.share_caption
import com.chaozheng.glim.shared.generated.resources.share_moment
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import com.chaozheng.glim.ui.skins.formNameRes
import com.chaozheng.glim.ui.skins.formTransitionImageRes
import com.chaozheng.glim.ui.skins.SkinUnlockDialog
import com.chaozheng.glim.ui.skins.skinNameRes
import com.chaozheng.glim.domain.card.CardStyleStore
import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import com.chaozheng.glim.domain.diary.RecentPicker
import com.chaozheng.glim.domain.encounter.EncounterConfig
import com.chaozheng.glim.domain.encounter.EncounterStore
import com.chaozheng.glim.domain.encounter.EncounterTrigger
import com.chaozheng.glim.domain.encounter.rollEncounter
import kotlin.random.Random
import com.chaozheng.glim.util.todayDateString
import com.chaozheng.glim.util.todayEpochDay
import com.chaozheng.glim.ui.share.rememberPolaroidCardRenderer
import com.chaozheng.glim.util.shareImage
import com.chaozheng.glim.util.shareLogged
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 结算全屏仪式页（《UI 视觉设计规范》C3）：
 * 整幅场景 + 大数字时长 + EXP + 解锁/进化揭晓 + 猫咪心得，替代打断式弹窗。
 * 被见证（C5）：中断结算时台灯光闪一瞬，心得换为"它知道，但从不怪你"；当日第 3 次中断 → 蹭手。
 */
/** 「第一次分享后弹一次付费墙」的一次性标记 */
private const val KEY_PAYWALL_AFTER_SHARE = "paywall_after_share_v1"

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
    /** 解锁弹窗里的「去换上」；为 null 时只显示「知道了」 */
    onOpenSkins: (() -> Unit)? = null,
    onFinish: () -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()
    val shareCaption = stringResource(Res.string.share_caption)
    // 屏幕上显示的那句心得，同时也是卡片上写的那一句 ——
    // 分享出去的图和用户刚看到的那一屏说的必须是同一句话。
    val insightLine = when {
        interrupted -> stringResource(Res.string.settlement_witness)
        // 未达完成门槛：不能用"陪到底"的口径，否则与"没有成长"自相矛盾
        !result.completed -> stringResource(Res.string.settlement_partial)
        else -> stringResource(Res.string.settlement_words)
    }

    // 分享卡渲染器。必须在 composition 里建 —— 字体度量与图片资源都只在这里拿得到。
    // 此前这里分享的是一行纯文本，传播价值约等于零。
    // 卡片下方的小字：本次专注多少分钟，复用周卡那条已有文案
    val minutesLine = stringResource(Res.string.week_card_minutes, result.actualSeconds / 60)
    val shareCat = imageResource(catDisplayImageRes(form, awakened, skinId))
    // 结算页分享的是 3:4 拍立得日记卡（T4）：形状本身就在说"这是一张被留下来的照片"。
    // 版式与印章在 composition 里一次性读出 —— 出图函数保持纯粹，可预览、可测。
    val cardStyle = remember { CardStyleStore.activeStyle() }
    val cardStamp = remember { CardStyleStore.stampVisible() }
    val polaroidRenderer = rememberPolaroidCardRenderer(
        catImage = shareCat,
        style = cardStyle,
        stamp = cardStamp,
        headlineStyle = MaterialTheme.typography.titleLarge,
        markStyle = MaterialTheme.typography.bodyMedium,
    )

    // Glim+ 付费墙（T3）。第一触点是「第一次想分享日记卡」那一刻 ——
    // 不是第 7 天读信（那时的情绪是「被记住」，不是「想拥有」）。
    // 而且**绝不打断分享本身**：先把分享面板调起来，付费墙在它背后，
    // 用户关掉分享面板才看见。分享是唯一的获客回路，任何打断都是在买断自己的传播。
    val isPro = remember { Entitlements.isPro() }
    var showPaywall by remember { mutableStateOf(false) }

    // 偶遇（T11）：结算后 2% 概率撞见光尘。不给任何东西、不发通知，一天至多一次。
    // 结算页是整幅场景，换不了猫的姿态帧，所以这一处只会是光尘。
    val encounterLines = listOf(
        stringResource(Res.string.encounter_dust_1), stringResource(Res.string.encounter_dust_2),
    )
    var encounterLine by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        val today = todayEpochDay()
        if (rollEncounter(
                roll = Random.nextFloat(),
                probability = EncounterConfig.probabilityOf(EncounterTrigger.SESSION_END),
                lastDay = EncounterStore.lastDay(),
                today = today,
            )
        ) {
            encounterLine = RecentPicker.pick(encounterLines, "encounter_dust")
            EncounterStore.markSeen(today)
        }
    }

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

    // —— 进化全屏揭晓（C3 升级版）：进入新形态时，transition 图以整幅场景展开，
    //    不再是一张嵌在结算页里的小图 —— 黑场 → 全屏过渡图渐现 → 短暂定格 → 淡出到结算页。
    var evoShown by remember(formAdvanced) { mutableStateOf(formAdvanced) }
    val evoAlpha = remember(formAdvanced) { Animatable(if (formAdvanced) 0f else 1f) }
    LaunchedEffect(formAdvanced) {
        if (formAdvanced) {
            evoAlpha.snapTo(0f)
            evoAlpha.animateTo(1f, tween(450))   // 渐现
            delay(2000)                          // 全屏定格约 2 秒（看清"它长大了"）
            evoAlpha.animateTo(0f, tween(650))   // 淡出
            evoShown = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 场景：当前形态猫图 + 压暗 + 呼吸光晕（进化时增强）
        Image(
            painter = painterResource(catDisplayImageRes(form, awakened, skinId)),
            contentDescription = null,
            // 结算页的主角是数字与揭晓，猫只是在旁边呼吸 —— 取最轻的一档（T8）
            modifier = Modifier.fillMaxSize().catBreath(BreathScene.SETTLEMENT),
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

        // 偶遇的光尘：复用既有 SparklesOverlay
        if (encounterLine != null) {
            SparklesOverlay(color = GlimColors.SceneTextGold, modifier = Modifier.fillMaxSize())
        }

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
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(Res.string.settlement_noticed_label),
                style = MaterialTheme.typography.labelLarge,
                color = GlimColors.SceneTextGold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            // 句子的优先级高于数字：这是 Glim 与普通番茄钟唯一不可替代的瞬间。
            CozyCard(
                modifier = Modifier.readableWidth().fillMaxWidth(),
                cornerRadius = 22.dp,
            ) {
                Text(
                    text = insightLine,
                    style = MaterialTheme.typography.titleLarge,
                    color = GlimColors.Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
                )
            }

            Spacer(Modifier.height(18.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${result.actualSeconds / 60}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = GlimColors.SceneText,
                    )
                    Text(
                        text = stringResource(Res.string.settlement_minutes_unit),
                        style = MaterialTheme.typography.bodySmall,
                        color = GlimColors.SceneTextSoft,
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "+${result.expEarned}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = GlimColors.SceneTextGold,
                    )
                    Text(
                        text = stringResource(Res.string.settlement_exp_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = GlimColors.SceneTextSoft,
                    )
                }
            }

            result.unlockedSkinId?.let { skinId ->
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.settlement_unlocked, stringResource(skinNameRes(skinId))),
                    style = MaterialTheme.typography.titleMedium,
                    color = GlimColors.SceneTextGold,
                    modifier = Modifier.scale(popScale).alpha(popAlpha),
                )
            }

            Spacer(Modifier.height(22.dp))
            encounterLine?.let { line ->
                Spacer(Modifier.height(10.dp))
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlimColors.SceneTextGold,
                    textAlign = TextAlign.Center,
                )
            }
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
            // 分享这一刻：3:4 拍立得，写的是刚才那句猫咪心得（而不是一句通用标语）。
            // 基础版式永远免费 —— 没买也能分享，这条回路不能锁。
            TextButton(onClick = {
                shareLogged("settlement_polaroid") {
                    shareImage(
                        // 日期 + 时长：日记卡没有日期就只是一张图，有日期才是"那天"
                        polaroidRenderer.render(insightLine, "${todayDateString()} · $minutesLine"),
                        shareCaption,
                    )
                }
                // 第一次分享之后、且仅此一次：把付费墙留在分享面板背后
                if (FeatureFlags.PRO_ENABLED && !isPro && prefsGetString(KEY_PAYWALL_AFTER_SHARE) == null) {
                    prefsSetString(KEY_PAYWALL_AFTER_SHARE, "1")
                    showPaywall = true
                }
            }) {
                Text(
                    text = stringResource(Res.string.share_moment),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlimColors.SceneTextSoft,
                )
            }
            if (FeatureFlags.PRO_ENABLED && !isPro) {
                TextButton(onClick = { showPaywall = true }) {
                    Text(
                        text = stringResource(Res.string.paywall_entry_from_share),
                        style = MaterialTheme.typography.bodySmall,
                        color = GlimColors.SceneTextSoft,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onFinish,
                // iPad 上 fillMaxWidth 会拉到 966pt 宽（实测），一条横贯全屏的胶囊不像按钮
                modifier = Modifier.readableWidth().fillMaxWidth().height(56.dp),
            ) {
                Text(stringResource(Res.string.settlement_done), style = MaterialTheme.typography.titleMedium)
            }
        }

        if (showPaywall) {
            com.chaozheng.glim.ui.paywall.PaywallScreen(
                form = form,
                awakened = awakened,
                skinId = skinId,
                surface = "settlement_share",
                // T2 接好 RevenueCat 之前：价格取不到、购买与恢复都还没有实现，
                // 按钮因此置灰 —— 宁可是一扇明显关着的门，也不做一扇推不开的门。
                priceText = null,
                onPurchase = null,
                onRestore = null,
                onClose = { showPaywall = false },
            )
        }

        // —— 进化全屏揭晓 overlay：transition 图整幅铺满，替代嵌在内容里的小图 ——
        if (evoShown) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .alpha(evoAlpha.value),
            ) {
                Image(
                    painter = painterResource(formTransitionImageRes(form)),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                // 上下压暗，保证文字可读
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x55000000), Color(0x22000000), Color(0x77000000))
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp, vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.settlement_evolved, stringResource(formNameRes(form))),
                        style = MaterialTheme.typography.headlineMedium,
                        color = GlimColors.SceneTextGold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(Res.string.settlement_evolved_sub, stringResource(formNameRes(form))),
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlimColors.SceneTextSoft,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        // 解锁庆祝层。刻意晚 1.2 秒 —— 结算页本身有一段揭晓节奏，
        // 立刻弹窗会和它撞在一起，两个都没看清；错开之后读起来是「先结算，再庆祝」。
        result.unlockedSkinId?.let { skinId ->
            var showUnlock by remember(skinId) { mutableStateOf(false) }
            LaunchedEffect(skinId) {
                delay(UNLOCK_DIALOG_DELAY_MS)
                showUnlock = true
            }
            if (showUnlock) {
                SkinUnlockDialog(
                    skinId = skinId,
                    onDismiss = { showUnlock = false },
                    onGoToSkins = onOpenSkins,
                )
            }
        }
    }
}

/** 解锁弹窗相对结算页揭晓动画的延迟 */
private const val UNLOCK_DIALOG_DELAY_MS = 1200L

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
