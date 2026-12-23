package com.chaozheng.glim.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.sp
import com.chaozheng.glim.design.cozy.squishyClick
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.DiaryRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.GuessRow
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.BreathScene
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.readableWidth
import com.chaozheng.glim.design.GlimIcons
import com.chaozheng.glim.design.PawPrintOutlineIcon
import com.chaozheng.glim.design.SparklesOverlay
import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.domain.InstallDay
import com.chaozheng.glim.domain.ambience.AmbienceStore
import com.chaozheng.glim.domain.room.RoomStore
import com.chaozheng.glim.domain.room.resolveEffectiveWeather
import com.chaozheng.glim.domain.wearable.AnniversaryWearableStore
import com.chaozheng.glim.domain.wearable.resolveDisplayedBowtie
import com.chaozheng.glim.ui.room.GlimRoomBackdrop
import com.chaozheng.glim.ui.skins.layeredCatAssetForHome
import com.chaozheng.glim.ui.sound.SoundAssets
import com.chaozheng.glim.domain.activation.ActivationStore
import com.chaozheng.glim.domain.LastSeenDay
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.account_title
import com.chaozheng.glim.shared.generated.resources.home_adjust_duration
import com.chaozheng.glim.shared.generated.resources.diary_title
import com.chaozheng.glim.shared.generated.resources.echo_coding
import com.chaozheng.glim.shared.generated.resources.echo_creative
import com.chaozheng.glim.shared.generated.resources.echo_deep_work
import com.chaozheng.glim.shared.generated.resources.echo_meditation
import com.chaozheng.glim.shared.generated.resources.beat_d2_echo
import com.chaozheng.glim.shared.generated.resources.beat_d2_echo_no_intent
import com.chaozheng.glim.shared.generated.resources.beat_d2_resume
import com.chaozheng.glim.shared.generated.resources.beat_d3_hour_left
import com.chaozheng.glim.shared.generated.resources.beat_d3_hour_reached
import com.chaozheng.glim.shared.generated.resources.beat_d3_learned_1
import com.chaozheng.glim.shared.generated.resources.beat_d3_learned_2
import com.chaozheng.glim.shared.generated.resources.beat_d3_learned_3
import com.chaozheng.glim.shared.generated.resources.beat_d3_learned_4
import com.chaozheng.glim.shared.generated.resources.beat_d4_afternoon
import com.chaozheng.glim.shared.generated.resources.beat_d4_evening
import com.chaozheng.glim.shared.generated.resources.beat_d4_insight
import com.chaozheng.glim.shared.generated.resources.beat_d4_morning
import com.chaozheng.glim.shared.generated.resources.beat_d4_night
import com.chaozheng.glim.shared.generated.resources.beat_d5_adult
import com.chaozheng.glim.shared.generated.resources.beat_d5_reached
import com.chaozheng.glim.shared.generated.resources.beat_d5_target
import com.chaozheng.glim.shared.generated.resources.beat_d6_entry
import com.chaozheng.glim.shared.generated.resources.beat_d6_share
import com.chaozheng.glim.shared.generated.resources.beat_d6_share_caption
import com.chaozheng.glim.shared.generated.resources.beat_d6_summary
import com.chaozheng.glim.shared.generated.resources.beat_d7_letter
import com.chaozheng.glim.shared.generated.resources.beat_d7_open
import com.chaozheng.glim.shared.generated.resources.echo_prefix
import com.chaozheng.glim.shared.generated.resources.echo_reading
import com.chaozheng.glim.shared.generated.resources.echo_study
import com.chaozheng.glim.shared.generated.resources.home_login_hint
import com.chaozheng.glim.shared.generated.resources.home_start_focus
import com.chaozheng.glim.shared.generated.resources.home_start_focus_free
import com.chaozheng.glim.shared.generated.resources.home_start_focus_minutes
import com.chaozheng.glim.shared.generated.resources.home_sentence_empty
import com.chaozheng.glim.shared.generated.resources.home_synced
import com.chaozheng.glim.shared.generated.resources.home_today_minutes
import com.chaozheng.glim.shared.generated.resources.guess_line
import com.chaozheng.glim.shared.generated.resources.pose_back
import com.chaozheng.glim.shared.generated.resources.pose_back_rear
import com.chaozheng.glim.shared.generated.resources.encounter_dust_1
import com.chaozheng.glim.shared.generated.resources.encounter_dust_2
import com.chaozheng.glim.shared.generated.resources.encounter_play_1
import com.chaozheng.glim.shared.generated.resources.encounter_play_2
import com.chaozheng.glim.shared.generated.resources.pose_squint
import com.chaozheng.glim.shared.generated.resources.skin_orange_playing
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
import com.chaozheng.glim.ui.focus.rememberPlannedSeconds
import com.chaozheng.glim.ui.skins.formNameRes
import com.chaozheng.glim.ui.skins.skinNameRes
import com.chaozheng.glim.domain.diary.RecentPicker
import com.chaozheng.glim.domain.encounter.EncounterConfig
import com.chaozheng.glim.domain.encounter.EncounterKind
import com.chaozheng.glim.domain.encounter.EncounterStore
import com.chaozheng.glim.domain.encounter.EncounterTrigger
import com.chaozheng.glim.domain.encounter.pickEncounterKind
import com.chaozheng.glim.domain.encounter.rollEncounter
import kotlin.random.Random
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import com.chaozheng.glim.util.DAY_MS
import com.chaozheng.glim.util.startOfTodayMillis
import com.chaozheng.glim.util.todayEpochDay
// —— D1–D7 每日节拍（domain/beat）——
import com.chaozheng.glim.analytics.AnalyticsEvents
import com.chaozheng.glim.analytics.analyticsTrack
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.domain.beat.BEAT_LAST_DAY
import com.chaozheng.glim.domain.beat.Beat
import com.chaozheng.glim.domain.beat.BeatCoordinator
import com.chaozheng.glim.domain.beat.BeatEngine
import com.chaozheng.glim.domain.beat.BeatIds
import com.chaozheng.glim.domain.beat.DayPart
import com.chaozheng.glim.domain.beat.FocusPrefill
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.ui.skins.unlockConditionRes
import com.chaozheng.glim.util.localTimeLabel
import com.chaozheng.glim.util.playCatPurrHaptic
import com.chaozheng.glim.util.shareLogged
import com.chaozheng.glim.util.shareText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.chaozheng.glim.design.GlimShape
import com.chaozheng.glim.design.GlimSpacing
import com.chaozheng.glim.design.drawArtworkContain
import com.chaozheng.glim.design.rememberCatBreathScale
import org.jetbrains.compose.resources.imageResource

private const val KEY_TRACE_INTENT = "last_trace_intent"
private const val KEY_TRACE_DAY = "last_trace_day"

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
    skinRepository: SkinRepository,
    diaryRepository: DiaryRepository,
    isLoggedIn: Boolean,
    /** 首页主按钮短按：用上次的意图+时长直接开始（首轮 5 分钟） */
    onQuickStart: () -> Unit,
    /** 「调整时长」：进设置页，不自动开始 */
    onStartFocus: () -> Unit,
    /** D2 一键「和上次一样」：把上次的意图与时长预填进专注页（仍走既有的开始专注路径） */
    onStartFocusLikeLast: ((FocusPrefill) -> Unit)? = null,
    /**
     * D7「第一封信」的兑现：返回调用后是否真的有信可看。
     * 默认 false —— 不提供就不显示 D7：宁可不说，也不说一件没发生的事。
     */
    ensureFirstLetter: suspend () -> Boolean = { false },
    onOpenStats: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenDiary: () -> Unit,
    /**
     * 换装页入口。挂在「胡椒 · 缅因猫」那行字上 —— 它本来就写着当前皮肤的名字，
     * 点那个写着皮肤名字的东西去换皮肤，不需要教，也不必在底栏再加一个控件。
     * （点猫本身已经被撸猫反馈占用，不能挪用。）
     */
    onOpenWardrobe: () -> Unit = {},
) {
    val cat by catRepository.observeCat().collectAsState(initial = null)
    val diaryEntries by diaryRepository.observeAll().collectAsState(initial = emptyList())
    val latestSentence = diaryEntries.firstOrNull()?.sentence
    val todayMinutes by focusRepository.observeTodaySeconds(startOfTodayMillis()).collectAsState(initial = 0L)
    // 主按钮短按会跳过设置页直接开表，所以把它**将要用的那个时长**印在按钮上 ——
    // 否则用户按下去之前根本不知道这一轮是 5 分钟还是 90 分钟。
    // 解析与专注页共用 rememberPlannedSeconds，不另写一份（见那个文件的说明）。
    // null = 还在问库：那一会儿按钮就印原来的「开始专注」，宁可不写，也不写一个会变的数字。
    val quickStartSeconds = rememberPlannedSeconds(
        focusRepository = focusRepository,
        firstRun = !isOnboardingDone(),
    )

    // 结算页没机会发出 first_memory_seen 时（例如结算途中进程被杀），
    // 首页看到同一句话就算补发一次；markFirstMemorySeen 保证只发一次。
    LaunchedEffect(latestSentence) {
        if (latestSentence.isNullOrBlank()) return@LaunchedEffect
        if (ActivationStore.markFirstMemorySeen()) {
            analyticsTrack(
                AnalyticsEvents.FIRST_MEMORY_SEEN,
                mapOf("surface" to "home") + ActivationStore.commonProps(),
            )
        }
    }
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
    var tapSquish by remember { mutableStateOf(false) }    // 全形态/全皮肤通用轻触微弹反馈
    var tapSparkle by remember { mutableStateOf(false) }
    val tapScaleMultiplier by animateFloatAsState(
        targetValue = if (tapSquish) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        label = "catTapSquish",
    )
    // 偶遇（T11）：打开 app 时 2% 概率撞见它在做一件小事。不给任何东西，一天至多一次。
    var encounter by remember { mutableStateOf<EncounterKind?>(null) }
    val poseApplicable = form == 1 && (cat?.currentSkinId ?: SkinIds.MAINE_COON) == SkinIds.MAINE_COON
    val orangePlayApplicable = (cat?.currentSkinId ?: SkinIds.MAINE_COON) == SkinIds.ORANGE
    val onCatTap: () -> Unit = {
        playCatPurrHaptic()
        SoundAssets.playCatPurr(scope)
        catLineTap++
        // 全形态/全皮肤统一轻触微弹 + 短暂微光尘反馈
        tapSquish = true
        tapSparkle = true
        scope.launch {
            delay(150)
            tapSquish = false
            delay(950)
            tapSparkle = false
        }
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
    val poseOverrideKey: String? = when {
        orangePlayApplicable && encounter == EncounterKind.PLAY -> "skin_orange_playing"
        poseApplicable && (squintActive || encounter == EncounterKind.PLAY) -> "pose_squint"
        poseApplicable && poseStage == 2 -> "pose_back_rear"
        poseApplicable && poseStage == 1 -> "pose_back"
        else -> null
    }
    val displayArt: DrawableResource = when {
        orangePlayApplicable && encounter == EncounterKind.PLAY -> Res.drawable.skin_orange_playing
        poseApplicable && (squintActive || encounter == EncounterKind.PLAY) -> Res.drawable.pose_squint
        poseApplicable && poseStage == 2 -> Res.drawable.pose_back_rear
        poseApplicable && poseStage == 1 -> Res.drawable.pose_back
        else -> art
    }

    // —— 猫言：欢迎 / 回声 / 留痕 / 猜你 / 触碰 ——
    var catLine by remember { mutableStateOf<String?>(null) }      // 当前显示猫言（null=不显示）
    var guess by remember { mutableStateOf<GuessRow?>(null) }      // 猜你（E-03）
    var topIntentId by remember { mutableStateOf<String?>(null) }
    var traceIntent by remember { mutableStateOf<String?>(null) }  // 昨日留痕意图
    var activeDaysCount by remember { mutableIntStateOf(0) }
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

    val encounterPlayLines = listOf(
        stringResource(Res.string.encounter_play_1), stringResource(Res.string.encounter_play_2),
    )
    val encounterDustLines = listOf(
        stringResource(Res.string.encounter_dust_1), stringResource(Res.string.encounter_dust_2),
    )

    LaunchedEffect(Unit) {
        // 上次访问 gap（天数差）：档 1 当天/昨天 → 档 2 间隔 2–5 天 → 档 3 间隔 6–12 → 档 4 间隔 14+
        val gap = LastSeenDay.gapDays()
        val gapTier = when {
            gap >= 13 -> 4
            gap >= 6 -> 3
            gap >= 2 -> 2
            gap >= 1 -> 1
            else -> 0
        }
        LastSeenDay.touch()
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
        // 偶遇（T11）：2% 概率，一天至多一次，不发通知、不给资源。
        // 掷在欢迎语之后：真遇上了就盖掉常规欢迎语，否则两句会打架。
        val today = todayEpochDay()
        if (rollEncounter(
                roll = Random.nextFloat(),
                probability = EncounterConfig.probabilityOf(EncounterTrigger.APP_OPEN),
                lastDay = EncounterStore.lastDay(),
                today = today,
            )
        ) {
            val kind = pickEncounterKind(
                playFrameAvailable = poseApplicable || orangePlayApplicable,
                roll = Random.nextFloat(),
            )
            encounter = kind
            catLine = RecentPicker.pick(
                if (kind == EncounterKind.PLAY) encounterPlayLines else encounterDustLines,
                "encounter_${kind.name.lowercase()}",
            )
            poseStage = 0
            EncounterStore.markSeen(today)
        }

        // 昨日留痕
        val traceDay = prefsGetString(KEY_TRACE_DAY)?.toLongOrNull()
        if (traceDay != null && traceDay == todayEpochDay() - 1) {
            traceIntent = prefsGetString(KEY_TRACE_INTENT)?.takeIf { it.isNotBlank() }
        }
        // 意图回声（本周主意图）
        topIntentId = focusRepository.topIntentSince(startOfTodayMillis() - 6L * DAY_MS)?.intentId
        activeDaysCount = focusRepository.activeDays()
        // 猜你（E-03）：10+ 完成会话后，按当前时段猜常用 意图×时长
        if (focusRepository.countCompleted() >= 10) {
            val h = kotlinx.datetime.Clock.System.now()
                .toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault()).hour
            guess = focusRepository.guessByHourRange(h - 2, h + 2)
        }
    }

    // —— D1–D7 每日节拍：每天一件只发生一次的事 ——
    //
    // 与上面的猫言互不干扰：节拍只是**优先**出现一次，显示即消费，下一天照旧。
    // 开关全关、已消费、数据不够、或过了第 7 天，一律返回 null，
    // 主页回退到原有的 tips 轮换 —— 节拍是叠加，不是替换。
    val beatCoordinator = remember {
        BeatCoordinator(
            focusRepository = focusRepository,
            skinRepository = skinRepository,
            catRepository = catRepository,
            ensureFirstLetter = ensureFirstLetter,
        )
    }
    var beat by remember { mutableStateOf<Beat?>(null) }
    LaunchedEffect(Unit) {
        val today = beatCoordinator.currentBeat()
        if (today != null) {
            beat = today
            // 显示即消费：一次性内容，明天不该再出现
            beatCoordinator.markConsumed(today.id)
            analyticsTrack(beatShownEvent(today.id))
        }
    }

    // 猫言优先级：触碰提示 > **每日节拍** > 欢迎 > 回声 > 留痕 > 猜你 > tips 轮换
    //
    // 节拍排在"欢迎"之前是刻意的：D2–D7 的每一次回归都会命中欢迎档（gap>=1），
    // 排在它之后节拍就几乎永远不会显示。代价是这 6 天各少看到一次欢迎语，
    // 换来的是"每天都有件只发生一次的事"。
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
    // 节拍文案：引擎只出"哪天、哪个、带什么数据"，i18n 在这一层解析 ——
    // 领域层因此不需要依赖 Compose resources，纯逻辑也就还能在宿主测试里跑。
    val beatLine: String? = when (val b = beat) {
        null -> null

        is Beat.ResumeLastBeat -> {
            // 说的是**实际坐了多久**：被中断的 45 分钟会话不能说成"坐满了 45 分钟"，
            // 自由计时的计划时长是 0，更不能说"坐了 0 分钟"。
            val minutes = (b.last.actualSeconds / 60L).toInt()
            val intentId = b.last.intentId
            if (intentId != null) {
                pluralStringResource(Res.plurals.beat_d2_echo, minutes, stringResource(intentNameRes(intentId)), minutes)
            } else {
                pluralStringResource(Res.plurals.beat_d2_echo_no_intent, minutes, minutes)
            }
        }

        is Beat.FirstSmallThing -> {
            val learned = stringResource(beatLearnedKey(todayEpochDay()))
            val tail = if (b.reachedFirstHour) {
                stringResource(Res.string.beat_d3_hour_reached)
            } else {
                pluralStringResource(
                    Res.plurals.beat_d3_hour_left,
                    b.minutesToFirstHour.toInt(),
                    b.minutesToFirstHour.toInt(),
                )
            }
            "$learned · $tail"
        }

        is Beat.InsightBeat ->
            stringResource(Res.string.beat_d4_insight, stringResource(dayPartKey(b.insight.part)))

        is Beat.MilestoneBeat -> {
            val target = b.target
            val remaining = (target.remainingSeconds / 60L).toInt()
            when {
                target.unlockKey == BeatEngine.UNLOCK_ADULT ->
                    pluralStringResource(Res.plurals.beat_d5_adult, remaining, remaining)

                target.reached -> stringResource(Res.string.beat_d5_reached)

                else -> {
                    val condition = SkinCatalog.byId(target.skinId)
                        ?.let { unlockConditionRes(it) }
                        ?.let { stringResource(it) }
                        .orEmpty()
                    pluralStringResource(Res.plurals.beat_d5_target, remaining, condition, remaining)
                }
            }
        }

        is Beat.CatDayBeat ->
            pluralStringResource(Res.plurals.beat_d6_summary, b.totalMinutes.toInt(), b.totalMinutes.toInt())

        Beat.FirstLetterBeat ->
            stringResource(Res.string.beat_d7_letter, BEAT_LAST_DAY.toInt())
    }

    val displayLine: String? = when {
        catLineTap > 0 -> stringResource(Res.string.tap_cat_hint)
        beatLine != null -> beatLine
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
    // 天使 / 凤凰的增强光效跟随**皮肤本身**，与是否购买无关。
    // 这两款 2026-09-09 已改为可赚取（天使 200 小时 / 凤凰集齐其余全部），
    // 把它们的视觉效果锁在 Pro 后面，等于让赚到的人还要再付一次钱 —— 违反「不卖进度」。
    val radiantSkin = skinId == SkinIds.ANGEL || skinId == SkinIds.PHOENIX

    // —— 日间 A / 夜间 C：猫图整幅作背景，文字用渐变融进画面，不用卡片/边框 ——
    val night = darkTheme
    val catLabel = cat?.name?.takeIf { it.isNotBlank() } ?: stringResource(formNameRes(form))
    val skinLabel = stringResource(skinNameRes(cat?.currentSkinId ?: SkinIds.MAINE_COON))
    val catImage = imageResource(displayArt)
    val diaryDesc = stringResource(Res.string.diary_title)
    val catScale = rememberCatBreathScale(BreathScene.HOME_IDLE)
    val isGuessShown = guess != null && catLineTap == 0 && catLine == null &&
        topIntentId == null && traceIntent == null

    // 猫图的白底映射到哪个"纸色"：日间是页面纸，夜间是一层被月光照亮的夜窗
    // （比页面 paper 略亮一档，猫才不是一团黑；上下渐变会把这块"窗"的边缘化掉）
    val scenePaper = if (night) Color(0xFF4A4550) else GlimColors.PaperLight
    val paper = GlimColors.PaperLight
    // 夜间文字压在暗画面上，给一点柔和投影；日间不用阴影
    val lineShadow = if (night) {
        Shadow(color = Color(0x99000000), offset = Offset(0f, 1f), blurRadius = 10f)
    } else {
        null
    }

    // —— 6 层水彩房间模式 vs 极简纯纸手账模式 ——
    val activeRoom = remember { RoomStore.activeRoom() }
    val roomDecor = remember { RoomStore.decorConfig() }
    val activeAmbience = remember { AmbienceStore.activePack() }
    val effectiveWeather = resolveEffectiveWeather(activeRoom, activeAmbience)
    val layeredCat = layeredCatAssetForHome(
        form = form,
        awakened = awakened,
        skinId = cat?.currentSkinId ?: SkinIds.MAINE_COON,
        poseOverride = poseOverrideKey,
    )
    val displayedBowtie = resolveDisplayedBowtie(
        daysSinceInstall = InstallDay.dayCount().toLong(),
        activeDays = activeDaysCount,
        prefMode = remember { AnniversaryWearableStore.mode() },
        neckOccupied = layeredCat.neckOccupied,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(paper),
    ) {
        if (!activeRoom.isPurePaper) {
            GlimRoomBackdrop(
                roomSpec = activeRoom,
                decor = roomDecor,
                catAsset = layeredCat,
                night = night,
                weather = effectiveWeather,
                wearableBowtie = displayedBowtie,
                showTraceProp = traceIntent != null || diaryEntries.isNotEmpty(),
                traceIntentId = traceIntent ?: topIntentId,
                breathScene = BreathScene.HOME_IDLE,
                tapScaleMultiplier = tapScaleMultiplier,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            // 极简纯纸模式：沿用原版 UI v3 白底水彩正片叠底
            Canvas(Modifier.fillMaxSize()) {
                drawRect(paper)
                scale(catScale * tapScaleMultiplier, pivot = center) {
                    drawArtworkContain(catImage, Rect(0f, 0f, size.width, size.height), scenePaper)
                }
                if (night) {
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(GlimColors.CreamOrange.copy(alpha = 0.20f), Color.Transparent),
                            center = Offset(size.width * 0.62f, size.height * 0.20f),
                            radius = size.width * 1.1f,
                        )
                    )
                    drawRect(
                        Brush.verticalGradient(
                            listOf(
                                GlimColors.AmbienceMidnight.copy(alpha = 0.22f),
                                Color.Transparent,
                                GlimColors.NightSky.copy(alpha = 0.20f),
                            ),
                        )
                    )
                } else {
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(GlimColors.CreamOrange.copy(alpha = 0.20f), Color.Transparent),
                            center = Offset(size.width * 0.18f, size.height * 0.05f),
                            radius = size.width,
                        )
                    )
                }
            }
        }
        BreathingGlow(
            intensity = if (radiantSkin) 0.7f else if (form >= 4) 0.6f else 0.3f,
            glowColor = if (radiantSkin) GlimColors.SceneTextGold else GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize(),
        )
        if (radiantSkin || encounter == EncounterKind.DUST || tapSparkle) {
            SparklesOverlay(color = GlimColors.SceneTextGold, modifier = Modifier.fillMaxSize())
        }

        // —— 顶部：让状态栏与名字融进画面（不是一条色块，是从纸色渐隐）——
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(paper.copy(alpha = 0.96f), paper.copy(alpha = 0.70f), Color.Transparent),
                    )
                ),
        )

        // —— 底部：文字区的"融合层"，从透明渐到纸色，不画边框 ——
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.52f)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.34f to paper.copy(alpha = 0.62f),
                        0.68f to paper.copy(alpha = 0.94f),
                        1f to paper,
                    )
                ),
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // 顶栏：名字 + 今日分钟，右侧爪印直接落在画面上
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(top = GlimSpacing.sm, start = GlimSpacing.gutter, end = GlimSpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = catLabel,
                        style = MaterialTheme.typography.titleMedium.copy(shadow = lineShadow),
                        color = GlimColors.Ink,
                    )
                    Text(
                        text = stringResource(Res.string.home_today_minutes, todayMinutes / 60),
                        style = MaterialTheme.typography.labelSmall.copy(shadow = lineShadow),
                        color = GlimColors.InkSub,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenDiary)
                        .semantics { contentDescription = diaryDesc },
                    contentAlignment = Alignment.Center,
                ) {
                    PawPrintOutlineIcon(
                        fillColor = GlimColors.PurrPink.copy(alpha = 0.45f),
                        strokeColor = GlimColors.CreamOrangeDark,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // 猫言：直接压在画面上，不用卡片
            if (displayLine != null) {
                Text(
                    text = displayLine,
                    style = MaterialTheme.typography.titleSmall.copy(shadow = lineShadow),
                    color = GlimColors.Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = GlimSpacing.xxxl, vertical = GlimSpacing.md)
                        .clickable(onClick = if (isGuessShown) onStartFocus else onCatTap),
                )
            }

            // 猫的中间区域：无论有没有猫言都可以点它（回望 / 眯眼）
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(onClick = onCatTap),
            )

            // 节拍动手区（D2 / D6 / D7）
            if (beatLine != null) {
                BeatActionArea(
                    beat = beat,
                    onResume = {
                        val b = beat
                        if (b is Beat.ResumeLastBeat) {
                            analyticsTrack(AnalyticsEvents.BEAT_D2_RESUME_USED)
                            onStartFocusLikeLast?.invoke(
                                FocusPrefill(intentId = b.last.intentId, plannedSeconds = b.last.plannedSeconds)
                            )
                        }
                    },
                    onShareDay = { text ->
                        analyticsTrack(AnalyticsEvents.BEAT_D6_SHARED)
                        shareLogged("beat_d6") { shareText(text) }
                    },
                    onOpenLetter = {
                        analyticsTrack(AnalyticsEvents.BEAT_D7_DIARY_OPENED)
                        onOpenDiary()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = GlimSpacing.xxxl),
                )
            }

            // —— 底部文字：没有卡片，只有渐变纸 ——
            Column(
                modifier = Modifier
                    // readableWidth() 只是 widthIn(max = 560.dp)，**它自己不居中** ——
                    // 它的文档也写着「配合 Alignment.Center 或 horizontalAlignment 居中使用」。
                    // 这块的父级是 `Column(Modifier.fillMaxSize())`，没有 horizontalAlignment，
                    // 默认 Start，于是限宽后的整块被钉在左边。
                    //
                    // iPhone 上看不出来：屏宽约 440dp < 560dp，上限根本不生效，
                    // 这块一直是满幅的。iPad 13" 上 560/1032 = 54%，猫名、日记句、
                    // 开始专注按钮整体挤在左半边，右半边空着。
                    //
                    // 和 DiaryScreen 用同一套路：先铺满拿到父级宽度，再 wrapContentWidth
                    // 把自己居中，最后限宽。
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
                    .readableWidth()
                    .padding(horizontal = GlimSpacing.gutter)
                    .padding(top = GlimSpacing.lg, bottom = GlimSpacing.xxl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "$catLabel · $skinLabel  ›",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlimColors.AccentInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        // 整行可点，不只是那几个字：这行本来就居中且很窄，
                        // 只让文字可点的话命中区域不足一根手指。
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onOpenWardrobe,
                        )
                        .padding(vertical = 4.dp),
                )
                Spacer(Modifier.height(GlimSpacing.sm))
                Text(
                    text = latestSentence ?: stringResource(Res.string.home_sentence_empty),
                    style = MaterialTheme.typography.titleMedium,
                    color = GlimColors.Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(GlimSpacing.lg))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(GlimSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SceneIconButton(
                        onClick = onOpenStats,
                        contentDescription = stringResource(Res.string.stats_title),
                    ) {
                        Icon(
                            imageVector = GlimIcons.Trophy,
                            contentDescription = null,
                            tint = GlimColors.Ink,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .shadow(
                                elevation = if (night) 0.dp else 2.dp,
                                shape = RoundedCornerShape(GlimShape.pill),
                                ambientColor = GlimColors.ShadowWarm,
                                spotColor = GlimColors.ShadowWarm,
                            )
                            .clip(RoundedCornerShape(GlimShape.pill))
                            .background(GlimColors.CreamOrange)
                            .squishyClick(onClick = onQuickStart)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = when {
                                quickStartSeconds == null ->
                                    stringResource(Res.string.home_start_focus)
                                quickStartSeconds == 0L ->
                                    stringResource(Res.string.home_start_focus_free)
                                else -> stringResource(
                                    Res.string.home_start_focus_minutes,
                                    (quickStartSeconds / 60).toInt(),
                                )
                            },
                            style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 0.8.sp),
                            color = GlimColors.OnAccent,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                    }
                    SceneIconButton(
                        onClick = onOpenAccount,
                        contentDescription = stringResource(Res.string.account_title),
                    ) {
                        Icon(
                            imageVector = GlimIcons.Settings,
                            contentDescription = null,
                            tint = GlimColors.Ink,
                        )
                    }
                }
                TextButton(
                    onClick = onStartFocus,
                    modifier = Modifier.height(32.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.home_adjust_duration),
                        style = MaterialTheme.typography.labelSmall,
                        color = GlimColors.InkSub,
                    )
                }
                // v1.0 不展示登录/同步状态（FeatureFlags.ACCOUNTS_ENABLED = false）。
                if (FeatureFlags.ACCOUNTS_ENABLED) {
                    Spacer(Modifier.height(GlimSpacing.sm))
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
}

/**
 * 直接落在画面上的小图标键：无底色、无描边，只有一个 48dp 的点击区。
 * 首页上所有"方框感"都来自这些容器，文字区已经交给渐变。
 */
@Composable
private fun SceneIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** 结算后写入首日留痕（FocusScreen 调用） */
fun recordTrace(intentId: String?) {
    prefsSetString(KEY_TRACE_INTENT, intentId ?: "")
    prefsSetString(KEY_TRACE_DAY, todayEpochDay().toString())
}

// ---------------- D1–D7 每日节拍（domain/beat）的 UI 辅助 ----------------

/** 节拍 id → 展示埋点事件名。动作类事件在点击处记，这里只记"真的显示了" */
private fun beatShownEvent(beatId: String): String = when (beatId) {
    BeatIds.D2_RESUME -> AnalyticsEvents.BEAT_D2_SHOWN
    BeatIds.D3_FIRST -> AnalyticsEvents.BEAT_D3_SHOWN
    BeatIds.D4_INSIGHT -> AnalyticsEvents.BEAT_D4_SHOWN
    BeatIds.D5_MILESTONE -> AnalyticsEvents.BEAT_D5_SHOWN
    BeatIds.D6_DAY -> AnalyticsEvents.BEAT_D6_SHOWN
    else -> AnalyticsEvents.BEAT_D7_SHOWN
}

/** 时段 → 文案 key */
private fun dayPartKey(part: DayPart): StringResource = when (part) {
    DayPart.MORNING -> Res.string.beat_d4_morning
    DayPart.AFTERNOON -> Res.string.beat_d4_afternoon
    DayPart.EVENING -> Res.string.beat_d4_evening
    DayPart.NIGHT -> Res.string.beat_d4_night
}

/**
 * 「今天它学会了一件小事」的池子：按天取一条，同一天看到的是同一件。
 *
 * 刻意不用 RecentPicker：那条路径要读 prefs（宿主测试里需要 Android Context），
 * 而这里按日期取就够了 —— 一天只说一次，不存在"最近说过"的问题。
 */
private fun beatLearnedKey(day: Long): StringResource = when ((day % 4L).toInt()) {
    0 -> Res.string.beat_d3_learned_1
    1 -> Res.string.beat_d3_learned_2
    2 -> Res.string.beat_d3_learned_3
    else -> Res.string.beat_d3_learned_4
}

/**
 * 节拍的动手区。
 *
 * 六个节拍里三个只需要"看到"（D3/D4/D5 的文案本身就是内容），
 * 另外三个需要动手：
 * - D2 → 一键「和上次一样」
 * - D6 → 今天的时间线 + 分享
 * - D7 → 进日记看那封信
 */
@Composable
private fun BeatActionArea(
    beat: Beat?,
    onResume: () -> Unit,
    onShareDay: (String) -> Unit,
    onOpenLetter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        when (beat) {
            is Beat.ResumeLastBeat -> {
                // 上次的时长在设置页里选不到（首轮 5 分钟、自由计时）就不给一键复刻，只保留回声
                if (beat.last.canResume) {
                    TextButton(onClick = onResume) {
                        Text(stringResource(Res.string.beat_d2_resume))
                    }
                }
            }

            is Beat.CatDayBeat -> {
                val caption = stringResource(Res.string.beat_d6_share_caption)
                val lines = ArrayList<String>(beat.entries.size)
                beat.entries.forEach { entry ->
                    val line = stringResource(
                        Res.string.beat_d6_entry,
                        localTimeLabel(entry.startedAt),
                        entry.minutes.toInt(),
                    )
                    lines += line
                    // 屏幕上最多列 6 条；分享出去的文本仍是全量
                    if (lines.size <= 6) {
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodySmall,
                            color = GlimColors.InkSub,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                TextButton(onClick = { onShareDay((listOf(caption) + lines).joinToString("\n")) }) {
                    Text(stringResource(Res.string.beat_d6_share))
                }
            }

            Beat.FirstLetterBeat -> {
                TextButton(onClick = onOpenLetter) {
                    Text(stringResource(Res.string.beat_d7_open))
                }
            }

            else -> Unit
        }
    }
}
