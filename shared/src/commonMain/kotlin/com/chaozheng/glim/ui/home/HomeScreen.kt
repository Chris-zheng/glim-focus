package com.chaozheng.glim.ui.home

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.GuessRow
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.readableWidth
import com.chaozheng.glim.design.GlimIcons
import com.chaozheng.glim.design.PawPrintOutlineIcon
import com.chaozheng.glim.design.SparklesOverlay
import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.domain.ProService
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.account_title
import com.chaozheng.glim.shared.generated.resources.echo_coding
import com.chaozheng.glim.shared.generated.resources.echo_creative
import com.chaozheng.glim.shared.generated.resources.echo_deep_work
import com.chaozheng.glim.shared.generated.resources.echo_meditation
import com.chaozheng.glim.shared.generated.resources.echo_prefix
import com.chaozheng.glim.shared.generated.resources.echo_reading
import com.chaozheng.glim.shared.generated.resources.echo_study
import com.chaozheng.glim.shared.generated.resources.home_login_hint
import com.chaozheng.glim.shared.generated.resources.home_start_focus
import com.chaozheng.glim.shared.generated.resources.home_synced
import com.chaozheng.glim.shared.generated.resources.home_today_minutes
import com.chaozheng.glim.shared.generated.resources.guess_line
import com.chaozheng.glim.shared.generated.resources.pose_back
import com.chaozheng.glim.shared.generated.resources.pose_back_rear
import com.chaozheng.glim.shared.generated.resources.pose_squint
import com.chaozheng.glim.shared.generated.resources.skin_maine_coon
import com.chaozheng.glim.shared.generated.resources.stats_title
import com.chaozheng.glim.shared.generated.resources.tap_cat_hint
import com.chaozheng.glim.shared.generated.resources.tip_every_second
import com.chaozheng.glim.shared.generated.resources.tip_never_blame
import com.chaozheng.glim.shared.generated.resources.tip_offline
import com.chaozheng.glim.shared.generated.resources.tip_skin
import com.chaozheng.glim.shared.generated.resources.tip_stay
import com.chaozheng.glim.shared.generated.resources.trace_coding
import com.chaozheng.glim.shared.generated.resources.trace_creative
import com.chaozheng.glim.shared.generated.resources.trace_deep_work
import com.chaozheng.glim.shared.generated.resources.trace_line
import com.chaozheng.glim.shared.generated.resources.trace_meditation
import com.chaozheng.glim.shared.generated.resources.trace_reading
import com.chaozheng.glim.shared.generated.resources.trace_study
import com.chaozheng.glim.shared.generated.resources.welcome_1_a
import com.chaozheng.glim.shared.generated.resources.welcome_1_b
import com.chaozheng.glim.shared.generated.resources.welcome_1_c
import com.chaozheng.glim.shared.generated.resources.welcome_1_d
import com.chaozheng.glim.shared.generated.resources.welcome_1_e
import com.chaozheng.glim.shared.generated.resources.welcome_2_a
import com.chaozheng.glim.shared.generated.resources.welcome_2_b
import com.chaozheng.glim.shared.generated.resources.welcome_2_c
import com.chaozheng.glim.shared.generated.resources.welcome_2_d
import com.chaozheng.glim.shared.generated.resources.welcome_2_e
import com.chaozheng.glim.shared.generated.resources.welcome_3_a
import com.chaozheng.glim.shared.generated.resources.welcome_3_b
import com.chaozheng.glim.shared.generated.resources.welcome_3_c
import com.chaozheng.glim.shared.generated.resources.welcome_3_d
import com.chaozheng.glim.shared.generated.resources.welcome_3_e
import com.chaozheng.glim.shared.generated.resources.welcome_4_a
import com.chaozheng.glim.shared.generated.resources.welcome_4_b
import com.chaozheng.glim.shared.generated.resources.welcome_4_c
import com.chaozheng.glim.shared.generated.resources.welcome_4_d
import com.chaozheng.glim.shared.generated.resources.welcome_4_e
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import com.chaozheng.glim.ui.focus.intentNameRes
import com.chaozheng.glim.ui.skins.formNameRes
import com.chaozheng.glim.domain.diary.RecentPicker
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import com.chaozheng.glim.util.startOfTodayMillis
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val KEY_TRACE_INTENT = "last_trace_intent"
private const val KEY_TRACE_DAY = "last_trace_day"
private const val KEY_LAST_SEEN_DAY = "last_seen_day"
private const val DAY_MS = 86_400_000L

/** 今日 epoch 天数 */
private fun todayEpochDay(): Long = startOfTodayMillis() / DAY_MS

/** 意图 → 留痕名称 key（结算时写入，首页展示） */
fun traceNameKey(intentId: String?): StringResource = when (intentId) {
    "study" -> Res.string.trace_study
    "reading" -> Res.string.trace_reading
    "coding" -> Res.string.trace_coding
    "creative" -> Res.string.trace_creative
    "meditation" -> Res.string.trace_meditation
    else -> Res.string.trace_deep_work
}

/** 意图 → 回声文案 key */
private fun echoKey(intentId: String?): StringResource = when (intentId) {
    "study" -> Res.string.echo_study
    "reading" -> Res.string.echo_reading
    "coding" -> Res.string.echo_coding
    "creative" -> Res.string.echo_creative
    "meditation" -> Res.string.echo_meditation
    else -> Res.string.echo_deep_work
}

/**
 * 场景化首页（v0.3 增强）：
 * - 单层 Crop 背景无缝铺满 + 呼吸光晕；Pro 皮肤附加星尘特效
 * - 猫言行（欢迎回来 / 意图回声 / 首日留痕 / 触碰互动）
 * - 底部信息区 + [🏆][开始专注][⚙️] 主操作行 + 登录/同步状态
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
    onOpenDiary: () -> Unit,
) {
    val cat by catRepository.observeCat().collectAsState(initial = null)
    val todayMinutes by focusRepository.observeTodaySeconds(startOfTodayMillis()).collectAsState(initial = 0L)
    val form = cat?.formLevel ?: 1
    val awakened = cat?.awakened ?: false
    val darkTheme = isSystemInDarkTheme()
    val art = catDisplayImageRes(form, awakened, cat?.currentSkinId ?: SkinIds.MAINE_COON)

    // —— 姿态包（美工需求单：背对等待 → 轻触回望；平时点击眯眼满足）——
    // 姿态图只有幼猫·缅因猫版：非默认皮肤或成猫以上时禁用（避免与当前形态/皮肤混淆），
    // 回退当前形态/皮肤图，仅保留猫言交互。
    val scope = rememberCoroutineScope()
    var catLineTap by remember { mutableIntStateOf(0) }            // 触碰计数（切换"它想你了"）
    var poseStage by remember { mutableIntStateOf(0) }   // 0 正常, 1 背对（欢迎）, 2 回望
    var squintActive by remember { mutableStateOf(false) } // 眯眼（点击互动）
    val poseApplicable = form == 1 && (cat?.currentSkinId ?: SkinIds.MAINE_COON) == SkinIds.MAINE_COON
    val onCatTap: () -> Unit = {
        catLineTap++
        if (poseApplicable) {
            if (poseStage == 1) {
                poseStage = 2
            } else {
                squintActive = true
                scope.launch {
                    delay(1500)
                    squintActive = false
                }
            }
        }
    }
    val displayArt: DrawableResource = when {
        poseApplicable && squintActive -> Res.drawable.pose_squint
        poseApplicable && poseStage == 2 -> Res.drawable.pose_back_rear
        poseApplicable && poseStage == 1 -> Res.drawable.pose_back
        else -> art
    }

    // —— 猫言：欢迎 / 回声 / 留痕 / 猜你 / 触碰 ——
    var catLine by remember { mutableStateOf<String?>(null) }      // 当前显示猫言（null=不显示）
    var guess by remember { mutableStateOf<GuessRow?>(null) }      // 猜你（E-03）
    var topIntentId by remember { mutableStateOf<String?>(null) }
    var traceIntent by remember { mutableStateOf<String?>(null) }  // 昨日留痕意图
    // 4 档问候（《沉浸感构想》A-3：按离开天数分档，离开越久越温柔）
    val welcome1 = listOf(
        stringResource(Res.string.welcome_1_a), stringResource(Res.string.welcome_1_b), stringResource(Res.string.welcome_1_c), stringResource(Res.string.welcome_1_d), stringResource(Res.string.welcome_1_e),
    )
    val welcome2 = listOf(
        stringResource(Res.string.welcome_2_a), stringResource(Res.string.welcome_2_b), stringResource(Res.string.welcome_2_c), stringResource(Res.string.welcome_2_d), stringResource(Res.string.welcome_2_e),
    )
    val welcome3 = listOf(
        stringResource(Res.string.welcome_3_a), stringResource(Res.string.welcome_3_b), stringResource(Res.string.welcome_3_c), stringResource(Res.string.welcome_3_d), stringResource(Res.string.welcome_3_e),
    )
    val welcome4 = listOf(
        stringResource(Res.string.welcome_4_a), stringResource(Res.string.welcome_4_b), stringResource(Res.string.welcome_4_c), stringResource(Res.string.welcome_4_d), stringResource(Res.string.welcome_4_e),
    )

    LaunchedEffect(Unit) {
        // 上次访问 gap（天数差）：档 1 当天/昨天 → 档 2 间隔 2–5 天 → 档 3 间隔 6–12 → 档 4 间隔 14+
        val lastSeen = prefsGetString(KEY_LAST_SEEN_DAY)?.toLongOrNull()
        val gap = if (lastSeen == null) 0 else (todayEpochDay() - lastSeen).toInt()
        val gapTier = when {
            gap >= 13 -> 4
            gap >= 6 -> 3
            gap >= 2 -> 2
            gap >= 1 -> 1
            else -> 0
        }
        prefsSetString(KEY_LAST_SEEN_DAY, todayEpochDay().toString())
        // 每档 5 条，档内避开最近说过的 —— 每档只有一条时，
        // 隔一天回来看到的永远是同一句，「它记得你」会变成「它只会这一句」。
        val pool = when {
            gap >= 13 -> welcome4
            gap >= 6 -> welcome3
            gap >= 2 -> welcome2
            gap >= 1 -> welcome1
            else -> null
        }
        val welcomeText = pool?.let { RecentPicker.pick(it, "welcome_tier_$gapTier") }
        if (welcomeText != null) {
            catLine = welcomeText
            poseStage = 1
        }
        // 昨日留痕
        val traceDay = prefsGetString(KEY_TRACE_DAY)?.toLongOrNull()
        if (traceDay != null && traceDay == todayEpochDay() - 1) {
            traceIntent = prefsGetString(KEY_TRACE_INTENT)?.takeIf { it.isNotBlank() }
        }
        // 意图回声（本周主意图）
        topIntentId = focusRepository.topIntentSince(startOfTodayMillis() - 6L * DAY_MS)?.intentId
        // 猜你（E-03）：10+ 完成会话后，按当前时段猜常用 意图×时长
        if (focusRepository.countCompleted() >= 10) {
            val h = kotlinx.datetime.Clock.System.now()
                .toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault()).hour
            guess = focusRepository.guessByHourRange(h - 2, h + 2)
        }
    }

    // 猫言优先级：欢迎 > 触碰提示 > 回声 > 留痕 > 猜你 > tips 轮换
    val tips = listOf(
        Res.string.tip_skin,
        Res.string.tip_offline,
        Res.string.tip_stay,
        Res.string.tip_never_blame,
        Res.string.tip_every_second,
    )
    val tipLine = if (isOnboardingDone()) {
        stringResource(tips[((todayEpochDay() % tips.size).toInt())])
    } else {
        null
    }
    val displayLine: String? = when {
        catLineTap > 0 -> stringResource(Res.string.tap_cat_hint)
        catLine != null -> catLine
        topIntentId != null -> stringResource(Res.string.echo_prefix) + stringResource(echoKey(topIntentId))
        traceIntent != null -> stringResource(Res.string.trace_line, stringResource(traceNameKey(traceIntent)))
        guess != null -> pluralStringResource(
            Res.plurals.guess_line,
            (guess!!.plannedSeconds / 60).toInt(),
            (guess!!.plannedSeconds / 60).toInt(),
            stringResource(intentNameRes(guess!!.intentId)),
        )
        tipLine != null -> tipLine
        else -> null
    }

    val skinId = cat?.currentSkinId
    val proSkin = (skinId == SkinIds.ANGEL || skinId == SkinIds.PHOENIX) && ProService.isPro()

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(displayArt),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        BreathingGlow(
            intensity = if (proSkin) 0.9f else if (form >= 4) 0.9f else 0.5f,
            glowColor = if (proSkin) GlimColors.GlowDark else GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize(),
        )
        if (proSkin) {
            SparklesOverlay(color = GlimColors.SceneTextGold, modifier = Modifier.fillMaxSize())
        }

        // 猫咪日记入口（E-01）：右上角爪印书签，随时翻看"它记得"
        // 配色要融进水彩场景：白色冷底 + 近黑爪印在暖插画上像贴了块黑色补丁。
        // 换暖奶油半透明底 + 暖金爪印（与全 app 主色 CreamOrangeDark 一致），温柔不抢。
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 12.dp, end = 20.dp)
                .clip(CircleShape)
                .background(GlimColors.CreamOrange.copy(alpha = 0.16f))
                .clickable(onClick = onOpenDiary)
                .padding(10.dp),
        ) {
            // 实心单色在 20dp 里糊成一团色块，看不出是爪子。
            // 淡粉填充 + 金边：靠描边把每个垫的边界画回来，形状才立得住。
            PawPrintOutlineIcon(
                fillColor = GlimColors.PurrPink.copy(alpha = 0.55f),
                strokeColor = GlimColors.CreamOrangeDark,
                modifier = Modifier.size(22.dp),
            )
        }

        // 猫言行（触碰猫咪区域：欢迎时回望，平时眯眼；猜你行点击进专注设置）
        val isGuessShown = guess != null && catLineTap == 0 && catLine == null &&
            topIntentId == null && traceIntent == null
        displayLine?.let { line ->
            Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium,
                color = GlimColors.Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 120.dp, start = 32.dp, end = 32.dp)
                    .clickable(onClick = if (isGuessShown) onStartFocus else onCatTap),
            )
        }
        if (catLineTap == 0 && displayLine == null) {
            // 无猫言时整个中部留作猫咪区，触碰有回响
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 180.dp)
                    .clickable(onClick = onCatTap),
            )
        }

        // 底部文字底衬：文字直接压在水彩插画上，小屏（iPhone SE 375pt）尤其不清晰。
        // 专注页已有同款 scrim（FocusScreen 的墨色渐变），此处补上首页缺的那一层。
        // 注意用固定浅色而非 colorScheme.background —— 首页文字色是硬编码的深墨 Ink
        // （插画本身不随主题变化），夜间若渐变到深色会变成深字压深底。
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            GlimColors.PaperLight.copy(alpha = 0f),
                            GlimColors.PaperLight.copy(alpha = 0.62f),
                            GlimColors.PaperLight.copy(alpha = 0.92f),
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                // 控件层限宽；上方渐变与猫的插画仍然满幅。
                // widthIn 必须在 fillMaxWidth 之外，否则 fill 先把宽度撑满
                .readableWidth()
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
            // v1.0 不展示登录/同步状态（FeatureFlags.ACCOUNTS_ENABLED = false）。
            // ⚙️ 按钮仍通向设置页 —— 那里承载语言与提醒开关。
            if (FeatureFlags.ACCOUNTS_ENABLED) {
                Spacer(Modifier.height(6.dp))
                if (isLoggedIn) {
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
}

/** 结算后写入首日留痕（FocusScreen 调用） */
fun recordTrace(intentId: String?) {
    prefsSetString(KEY_TRACE_INTENT, intentId ?: "")
    prefsSetString(KEY_TRACE_DAY, todayEpochDay().toString())
}
