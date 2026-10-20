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
import androidx.compose.foundation.border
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
import com.chaozheng.glim.design.cozy.CozyCard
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.DiaryRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.GuessRow
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.BreathScene
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.catBreath
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.readableWidth
import com.chaozheng.glim.design.GlimIcons
import com.chaozheng.glim.design.PawPrintOutlineIcon
import com.chaozheng.glim.design.SparklesOverlay
import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.domain.LastSeenDay
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.account_title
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
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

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
) {
    val cat by catRepository.observeCat().collectAsState(initial = null)
    val diaryEntries by diaryRepository.observeAll().collectAsState(initial = emptyList())
    val latestSentence = diaryEntries.firstOrNull()?.sentence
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
    // 偶遇（T11）：打开 app 时 2% 概率撞见它在做一件小事。不给任何东西，一天至多一次。
    var encounter by remember { mutableStateOf<EncounterKind?>(null) }
    val poseApplicable = form == 1 && (cat?.currentSkinId ?: SkinIds.MAINE_COON) == SkinIds.MAINE_COON
    val onCatTap: () -> Unit = {
        playCatPurrHaptic()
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
            val kind = pickEncounterKind(playFrameAvailable = poseApplicable, roll = Random.nextFloat())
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

    Box(modifier = Modifier.fillMaxSize()) {
        // 呼吸（T8）：首页的猫此前是完全静止的一张图 —— 一只"陪着你"的猫不应该一动不动。
        // 最慢最轻的一档，余光里几乎察觉不到；缩放走 graphicsLayer，不触发重新布局。
        Image(
            painter = painterResource(displayArt),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().catBreath(BreathScene.HOME_IDLE),
            contentScale = ContentScale.Crop,
        )
        BreathingGlow(
            intensity = if (radiantSkin) 0.9f else if (form >= 4) 0.9f else 0.5f,
            glowColor = if (radiantSkin) GlimColors.GlowDark else GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize(),
        )
        if (radiantSkin || encounter == EncounterKind.DUST) {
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
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 114.dp, start = 28.dp, end = 28.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(GlimColors.CardWarm.copy(alpha = 0.90f))
                    .border(0.8.dp, GlimColors.CardBorderWarm, RoundedCornerShape(22.dp))
                    .clickable(onClick = if (isGuessShown) onStartFocus else onCatTap)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 0.3.sp),
                    color = GlimColors.Ink,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // 节拍的"动手"部分：D2 一键复刻 / D6 时间线与分享 / D7 进日记。
        // 只在这一天有节拍时出现，其余时候界面与现在完全一致。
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
                    .align(Alignment.TopCenter)
                    .padding(top = 176.dp, start = 32.dp, end = 32.dp),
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
            CozyCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                elevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "${cat?.name?.takeIf { it.isNotBlank() } ?: stringResource(formNameRes(form))} · ${stringResource(skinNameRes(cat?.currentSkinId ?: SkinIds.MAINE_COON))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlimColors.InkSub,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = latestSentence ?: stringResource(Res.string.home_sentence_empty),
                        style = MaterialTheme.typography.titleMedium,
                        color = GlimColors.Ink,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(Res.string.home_today_minutes, todayMinutes / 60),
                        style = MaterialTheme.typography.bodySmall,
                        color = GlimColors.InkSub,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .shadow(
                            elevation = 2.dp,
                            shape = CircleShape,
                            ambientColor = GlimColors.ShadowWarm,
                            spotColor = GlimColors.ShadowWarm,
                        )
                        .clip(CircleShape)
                        .background(GlimColors.CardWarm)
                        .border(0.8.dp, GlimColors.CardBorderWarm, CircleShape)
                        .squishyClick(onClick = onOpenStats),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = GlimIcons.Trophy,
                        contentDescription = stringResource(Res.string.stats_title),
                        tint = GlimColors.Ink,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .shadow(
                            elevation = 3.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = GlimColors.ShadowWarm,
                            spotColor = GlimColors.ShadowWarm,
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(GlimColors.CreamOrange)
                        .squishyClick(onClick = onStartFocus),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.home_start_focus),
                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.8.sp),
                        color = GlimColors.Ink,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .shadow(
                            elevation = 2.dp,
                            shape = CircleShape,
                            ambientColor = GlimColors.ShadowWarm,
                            spotColor = GlimColors.ShadowWarm,
                        )
                        .clip(CircleShape)
                        .background(GlimColors.CardWarm)
                        .border(0.8.dp, GlimColors.CardBorderWarm, CircleShape)
                        .squishyClick(onClick = onOpenAccount),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = GlimIcons.Settings,
                        contentDescription = stringResource(Res.string.account_title),
                        tint = GlimColors.Ink,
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
