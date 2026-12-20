package com.chaozheng.glim.ui.focus

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.sp
import com.chaozheng.glim.design.cozy.squishyClick
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.chaozheng.glim.analytics.AnalyticsEvents
import com.chaozheng.glim.analytics.analyticsTrack
import com.chaozheng.glim.domain.activation.ActivationStore
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.design.AmbientEdgeLight
import com.chaozheng.glim.design.GlimMotion
import com.chaozheng.glim.design.AmbiencePackLayer
import com.chaozheng.glim.design.BreathScene
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.breathSpecFor
import com.chaozheng.glim.design.catBreath
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.domain.ambience.AmbienceStore
import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.domain.room.RoomStore
import com.chaozheng.glim.domain.room.resolveEffectiveWeather
import com.chaozheng.glim.domain.sound.SoundStore
import com.chaozheng.glim.domain.sound.resolveBgmId
import com.chaozheng.glim.domain.sound.resolveSoundscapeId
import com.chaozheng.glim.ui.room.GlimRoomBackdrop
import com.chaozheng.glim.ui.skins.layeredCatAssetForFocus
import com.chaozheng.glim.ui.skins.layeredCatAssetForHome
import com.chaozheng.glim.ui.sound.SoundAssets
import com.chaozheng.glim.ui.sound.SyncDualTrackSoundscape
import com.chaozheng.glim.shared.generated.resources.sound_focus_mute
import com.chaozheng.glim.shared.generated.resources.sound_focus_unmute
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.readableWidth
import com.chaozheng.glim.design.GlimIcons
import com.chaozheng.glim.design.PawPrintIcon
import com.chaozheng.glim.domain.focus.defaultPlannedSeconds
import com.chaozheng.glim.domain.focus.FIRST_RUN_PLANNED_SECONDS
import com.chaozheng.glim.domain.focus.durationOptionMinutes
import com.chaozheng.glim.domain.focus.FocusResult
import com.chaozheng.glim.domain.focus.FocusSessionManager
import com.chaozheng.glim.domain.focus.FocusTimer
import com.chaozheng.glim.domain.focus.ReturnDecision
import com.chaozheng.glim.domain.focus.SettleReasons
import com.chaozheng.glim.domain.focus.TimerMode
import com.chaozheng.glim.model.FocusIntent
import com.chaozheng.glim.model.FocusIntents
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.focus_countdown
import com.chaozheng.glim.shared.generated.resources.focus_countup
import com.chaozheng.glim.shared.generated.resources.focus_duration_label
import com.chaozheng.glim.shared.generated.resources.focus_end_pill
import com.chaozheng.glim.shared.generated.resources.focus_pause_dialog_title
import com.chaozheng.glim.shared.generated.resources.focus_pause_dialog_subtitle
import com.chaozheng.glim.shared.generated.resources.focus_pause_dialog_resume
import com.chaozheng.glim.shared.generated.resources.focus_pause_dialog_settle
import com.chaozheng.glim.shared.generated.resources.focus_free
import com.chaozheng.glim.shared.generated.resources.focus_back
import com.chaozheng.glim.shared.generated.resources.focus_hidden
import com.chaozheng.glim.shared.generated.resources.focus_hold_hint
import com.chaozheng.glim.shared.generated.resources.focus_intent_label
import com.chaozheng.glim.shared.generated.resources.focus_start
import com.chaozheng.glim.shared.generated.resources.focus_tap_hint
import com.chaozheng.glim.shared.generated.resources.focus_title
import com.chaozheng.glim.shared.generated.resources.first_run_hint
import com.chaozheng.glim.shared.generated.resources.intent_coding
import com.chaozheng.glim.shared.generated.resources.intent_creative
import com.chaozheng.glim.shared.generated.resources.intent_deep_work
import com.chaozheng.glim.shared.generated.resources.intent_meditation
import com.chaozheng.glim.shared.generated.resources.intent_reading
import com.chaozheng.glim.shared.generated.resources.intent_study
import com.chaozheng.glim.shared.generated.resources.breathe_guide_first
import com.chaozheng.glim.shared.generated.resources.meditation_breathe
import com.chaozheng.glim.shared.generated.resources.paw_guide
import com.chaozheng.glim.ui.home.completeOnboarding
import com.chaozheng.glim.ui.home.recordTrace
import com.chaozheng.glim.ui.skins.catDisplayFocusImageRes
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import com.chaozheng.glim.util.nowMillis
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import com.chaozheng.glim.util.setFocusDisplayMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private enum class FocusPhase { SETUP, ACTIVE }

/** 专注页 UI 自动隐藏时长：10 秒后只留猫，触屏重新显示 */
private const val HIDE_UI_MS = 10_000L
private const val HIDDEN_TICK_MS = 5_000L   // UI 隐藏后的降频节拍，只为驱动边缘进度光

/** 双击判定窗口（两次点击间隔 < 300ms 视为双击） */
private const val DOUBLE_TAP_MS = 300L

/**
 * 一次点击（抬手时短于 HOLD_MS）应该产生什么效果。
 *
 * 抽成纯函数是因为这段判定**在真机上才看得见效果**，而三条手势互相耦合在
 * 「双击 = 先切一次模式再切回来」这个配对技巧上：改错任何一个分支都不会有编译错误，
 * 只会在用户手里悄悄坏掉（长按结算、双击隐形、单击切模式）。
 * 纯函数可以在这里把每种组合都穷举断言，见 `FocusTapGestureTest`。
 */
internal data class TapOutcome(
    /** 是否切一次模式：单击 = 切；双击 = 撤销上一次的那次切换 */
    val toggleMode: Boolean,
    /** 是否切换隐形微光：只有双击 */
    val toggleHidden: Boolean,
    /** 本次点击是否计入配对窗口。false = 清空（下一次点击不会与它配成双击） */
    val rememberAsLastTap: Boolean,
    /** 需要记住的「上一次点击是否切过模式」 */
    val lastTapToggledMode: Boolean,
)

/**
 * @param wokeFromDim 手指按下时界面是否处于隐去/微光状态（静置自动淡出，或双击进入的隐形微光）
 * @param pairedWithPreviousTap 与上一次点击的间隔是否落在 [DOUBLE_TAP_MS] 内
 * @param previousTapToggledMode 上一次点击是否真的切过模式
 */
internal fun tapOutcome(
    wokeFromDim: Boolean,
    pairedWithPreviousTap: Boolean,
    previousTapToggledMode: Boolean,
): TapOutcome = when {
    // 双击：撤销上一次的切换（仅当它真的切过），再切换隐形微光，并清空配对窗口
    pairedWithPreviousTap -> TapOutcome(
        toggleMode = previousTapToggledMode,
        toggleHidden = true,
        rememberAsLastTap = false,
        lastTapToggledMode = false,
    )

    // 隐去/微光下的第一次点击：只唤回界面，不切模式。
    // 否则用户只想看一眼还剩多久，就会把倒计时悄悄变成正计时 —— 而正计时没有终点，
    // 那一次专注永远等不到「到点」。
    // 仍然计入配对窗口：这样「隐去状态下双击」依旧能切换隐形微光
    // （第一次点击不切模式，第二次点击因此也不需要撤销，净效果与改动前一致）。
    wokeFromDim -> TapOutcome(
        toggleMode = false,
        toggleHidden = false,
        rememberAsLastTap = true,
        lastTapToggledMode = false,
    )

    // 正常单击：切换模式，并计入配对窗口
    else -> TapOutcome(
        toggleMode = true,
        toggleHidden = false,
        rememberAsLastTap = true,
        lastTapToggledMode = true,
    )
}


@Composable
fun FocusScreen(
    focusRepository: FocusRepository,
    catRepository: CatRepository,
    skinRepository: SkinRepository,
    diaryRepository: com.chaozheng.glim.data.DiaryRepository,
    letterRepository: com.chaozheng.glim.data.LetterRepository,
    firstRun: Boolean = false,
    /**
     * 预填（D2 一键「和上次一样」）：决定进页时选中的意图与时长。
     * 有 autoStart 时直接开始；没有时仍停在设置页等 Start。
     */
    prefill: com.chaozheng.glim.domain.beat.FocusPrefill? = null,
    /**
     * 一键开始：跳过设置页，直接用当前默认/预填的意图与时长开始。
     * 由首页主按钮、首次引导、D2「和上次一样」传入。
     */
    autoStart: Boolean = false,
    /** 开始来源，仅用于漏斗：home_quick / guide / d2_repeat / setup */
    startSource: String = "setup",
    isLoggedIn: Boolean,
    onRequestLogin: () -> Unit,
    /** 解锁弹窗的「去换上」直达成就页；为 null 时该按钮不出现 */
    onOpenSkins: (() -> Unit)? = null,
    onFinish: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val manager = remember {
        FocusSessionManager(focusRepository, catRepository, skinRepository, diaryRepository, letterRepository)
    }
    val timer = remember { FocusTimer(scope) }
    val cat by catRepository.observeCat().collectAsState(initial = null)

    var phase by remember { mutableStateOf(FocusPhase.SETUP) }
    // 预填优先于"上次的意图记忆"：D2 的整条价值就是不用再选一遍
    var intentId by remember { mutableStateOf<String?>(prefill?.intentId) }
    // 进页时生效的时长。解析规则与首页主按钮**共用同一个挂件** —— 两处各写一遍的话，
    // 迟早有一处忘了"prefs 为空要回头问库"，于是按钮上印着 5 分钟、进来却从 25:00 走表。
    // null = 还在问库；这一会儿 autoStart 不许开表，否则会按一个还没定的数字起跑。
    val resolvedPlannedSeconds = rememberPlannedSeconds(
        focusRepository = focusRepository,
        firstRun = firstRun,
        prefillSeconds = prefill?.plannedSeconds,
    )
    val durationResolved = resolvedPlannedSeconds != null
    // 用户在设置页点过的档位优先；没点过就跟着解析结果走。
    var pickedSeconds by remember { mutableStateOf<Long?>(null) }
    val plannedSeconds = pickedSeconds ?: resolvedPlannedSeconds ?: FIRST_RUN_PLANNED_SECONDS
    // 时长档位按**进页时**生效的那个值补档（见 durationOptionMinutes），不跟着用户点选变：
    // 跟着变的话，补出来的那一档会在他切走的瞬间从列表里消失 —— 列表抖一下，而且他再也回不去。
    val durationOptionSeconds = resolvedPlannedSeconds ?: FIRST_RUN_PLANNED_SECONDS
    var result by remember { mutableStateOf<FocusResult?>(null) }
    var showResult by remember { mutableStateOf(false) }
    var showEyeOpening by remember { mutableStateOf(false) }

    // 意图记忆：上次选择的意图自动预选；无记录默认"学习"
    LaunchedEffect(cat?.lastIntentId) {
        val c = cat
        if (intentId == null && c != null) {
            intentId = c.lastIntentId ?: "study"
        }
    }

    // 爪印引导：首次进入专注设置时提示（点一次后不再显示）
    var pawGuideShown by remember { mutableStateOf(prefsGetString(KEY_PAW_GUIDE) != null) }
    val markPawGuideDone: () -> Unit = {
        if (!pawGuideShown) {
            pawGuideShown = true
            prefsSetString(KEY_PAW_GUIDE, "1")
        }
    }

    /**
     * 开始专注的唯一入口：设置页的 Start、首页一键开始、首次引导、D2 都走这里。
     *
     * 一键开始时 skip 设置页，但计时/落盘/补录旧会话的语义与手动开始完全一致 ——
     * 不能为了快而绕过 ActiveSessionStore。
     */
    val startFocus: () -> Unit = {
        if (phase == FocusPhase.SETUP) {
            markPawGuideDone()
            val startIntent = intentId ?: cat?.lastIntentId ?: "study"
            intentId = startIntent

            val firstStart = ActivationStore.markFirstFocusStart()
            val baseProps = mapOf(
                "planned" to plannedSeconds,
                "source" to startSource,
                "first" to firstStart,
                "intent" to startIntent,
            ) + ActivationStore.commonProps()
            analyticsTrack(AnalyticsEvents.FOCUS_START, baseProps)
            if (firstStart) analyticsTrack(AnalyticsEvents.FIRST_FOCUS_START, baseProps)

            prefsSetString(KEY_LAST_PLANNED_SECONDS, plannedSeconds.toString())
            timer.start(plannedSeconds)
            // H1 兜底：save() 会把被顶掉的旧记录交还回来。只要它非 null，说明上一次还有一条
            // 未结算的会话 —— 先补录再继续，否则那一段专注会被这次写入直接覆盖掉、永久丢失。
            val displaced = com.chaozheng.glim.domain.focus.ActiveSessionStore.shared.save(
                startedAtMillis = timer.startedAtMillis,
                plannedSeconds = plannedSeconds,
                intentId = startIntent,
            )
            if (displaced != null) {
                scope.launch {
                    manager.recoverActiveSession(displaced, nowMillis())
                    com.chaozheng.glim.domain.focus.ActiveSessionStore.shared.clearIfMatches(displaced)
                }
            }
            phase = FocusPhase.ACTIVE
        }
    }

    // 一键开始：等首帧组合完成、且默认时长已经定下来之后再启动。
    // 前者避免在 composition 里写计时器状态，后者避免拿占位时长开表。
    LaunchedEffect(autoStart, durationResolved) {
        if (autoStart && durationResolved) startFocus()
    }

    // endedAt：回前台判定给出的应计结束时刻（锁屏期间到点 = 计划终点；切走超时 = 离开时刻）
    val settleAt: (String, Long) -> Unit = settle@{ reason, endedAt ->
        // 到点回调、5 秒长按、回前台判定可能先后到达：只有第一个拿到结算权（同时停表）
        if (!timer.claimSettlement()) return@settle
        SoundAssets.playSettleChime(scope)
        val started = timer.startedAtMillis
        val planned = timer.plannedSeconds
        val intent = intentId
        scope.launch {
            val r = manager.settleAndRecord(started, planned, intent, reason, endedAt)
            // 匿名分析：完成/中断事件（仅秒数与完成态，不含内容）
            val settleProps = mapOf(
                "seconds" to r.actualSeconds,
                "completed" to r.completed,
                "intent" to (intent ?: "none"),
                "source" to startSource,
                "first" to r.isFirstFocus,
            ) + ActivationStore.commonProps()
            analyticsTrack(
                if (r.interrupted) AnalyticsEvents.FOCUS_INTERRUPTED else AnalyticsEvents.FOCUS_COMPLETE,
                settleProps,
            )
            // 首次“完成”（不是首次开始）单独发一个事件：它才是激活漏斗的关键节点。
            if (r.completed && ActivationStore.markFirstFocusComplete()) {
                analyticsTrack(
                    AnalyticsEvents.FIRST_FOCUS_COMPLETE,
                    mapOf("seconds" to r.actualSeconds, "intent" to (intent ?: "none")) +
                        ActivationStore.commonProps(),
                )
            }
            result = r
            if (r.isFirstFocus) {
                showEyeOpening = true
                // 首轮专注完成 → 引导结束；completeOnboarding 只在第一次发事件
                completeOnboarding("first_focus_complete")
            }
            showResult = true
            com.chaozheng.glim.domain.focus.ActiveSessionStore.shared.clear()
            // 首日留痕：记录本次意图与日期（首页"它还记得昨天"）
            if (r.actualSeconds >= 60) {
                recordTrace(intent)
            }
        }
    }

    val settleWith: (String) -> Unit = { reason -> settleAt(reason, nowMillis()) }

    // 倒计时自然结束 → 自动结算（完成）
    LaunchedEffect(Unit) {
        timer.onCountdownFinished = { settleWith(SettleReasons.COMPLETED) }
    }

    // 离开规则：熄屏 / 锁屏不算离开，倒计时照走、到点回来直接进结算（按计划时长）；
    // 切到别的 app 才走 20 秒宽容 —— 超时返回按中断结算，时长计到离开那一刻
    var isForeground by remember { mutableStateOf(true) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        isForeground = false
        if (timer.isRunning) {
            timer.onBackgrounded()
            com.chaozheng.glim.util.beginLockWatch()
            // H2：把「怎么离开的」一并落进活跃会话记录。
            // 进程一旦被杀，ScreenLock 内存里的判断就没了，补录时只能靠这条持久化信息
            // 区分「熄屏到点（该记满）」与「切走让系统杀进程（不该记满）」。
            // peek 不消费状态，所以 ON_START 那条判定路径的语义完全不受影响。
            // 顺序要紧：beginLockWatch() 必须在 Activity 真正进入非交互之前调用，紧邻它读才准。
            com.chaozheng.glim.domain.focus.ActiveSessionStore.shared.markLeft(
                leftAtMillis = nowMillis(),
                screenOff = com.chaozheng.glim.util.peekLockedWhileAway(),
            )
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        isForeground = true
        val locked = com.chaozheng.glim.util.consumeLockedWhileAway()
        if (timer.isRunning) {
            when (val d = timer.onForegrounded(locked)) {
                is ReturnDecision.Continue -> Unit
                is ReturnDecision.Complete -> settleAt(SettleReasons.COMPLETED, d.endedAtMillis)
                is ReturnDecision.Interrupt -> settleAt(SettleReasons.INTERRUPTED, d.endedAtMillis)
            }
        }
    }

    // 专注期间：允许自动熄屏 + 微光省电（Eco Dim）；识别不了锁屏的设备保持常亮，见 DisplayMode
    DisposableEffect(phase) {
        setFocusDisplayMode(phase == FocusPhase.ACTIVE)
        onDispose { setFocusDisplayMode(false) }
    }

    var showPauseDialog by remember { mutableStateOf(false) }

    when (phase) {
        FocusPhase.SETUP -> SetupContent(
            backdropForm = cat?.formLevel ?: 1,
            awakened = cat?.awakened ?: false,
            skinId = cat?.currentSkinId ?: SkinIds.MAINE_COON,
            firstRun = firstRun,
            selectedIntentId = intentId,
            onIntentSelected = { intentId = it },
            selectedPlannedSeconds = plannedSeconds,
            durationOptionSeconds = durationOptionSeconds,
            onDurationSelected = { pickedSeconds = it },
            pawGuide = !pawGuideShown,
            onPawGuideDone = markPawGuideDone,
            onBack = onFinish,
            onStart = startFocus,
        )

        FocusPhase.ACTIVE -> Box(modifier = Modifier.fillMaxSize()) {
            ActiveContent(
                timer = timer,
                intentId = intentId,
                form = cat?.formLevel ?: 1,
                awakened = cat?.awakened ?: false,
                skinId = cat?.currentSkinId ?: SkinIds.MAINE_COON,
                firstRun = firstRun,
                soundActive = isForeground && !showResult,
                // 5 秒长按触发反内疚非警告温情弹窗
                onSettle = { showPauseDialog = true },
            )

            if (showPauseDialog) {
                FocusPauseDialog(
                    onResume = { showPauseDialog = false },
                    onConfirmSettle = {
                        showPauseDialog = false
                        settleWith(SettleReasons.ENDED_EARLY)
                    },
                )
            }
        }
    }

    result?.let { r ->
        if (showResult) {
            if (r.isFirstFocus && showEyeOpening) {
                // 睁眼时刻：首次专注仪式（3 秒动画 + 命名）→ 完成后再进入结算仪式页
                EyeOpeningScreen(
                    catRepository = catRepository,
                    onFinish = { showEyeOpening = false },
                )
            } else {
                // 结算全屏仪式页（C3）：进化/解锁揭晓 + 猫咪心得，替代弹窗。
                // 形态档位与「是否长大」都取结算算好的值（r.formLevel / r.formAdvanced）：
                // cat 的 Flow 在这里可能还没刷到新值，用它比大小会让「长大」每次都成立。
                SettlementScreen(
                    result = r,
                    form = r.formLevel,
                    skinId = cat?.currentSkinId ?: SkinIds.MAINE_COON,
                    formAdvanced = r.formAdvanced,
                    awakened = cat?.awakened ?: false,
                    interrupted = r.interrupted,
                    interruptedToday = r.interruptedToday,
                    isLoggedIn = isLoggedIn,
                    onRequestLogin = onRequestLogin,
                    onOpenSkins = onOpenSkins,
                    onSaveNote = { note ->
                        val date = result?.diaryDate
                        if (date != null) {
                            scope.launch {
                                diaryRepository.setNote(date, note)
                                analyticsTrack(
                                    AnalyticsEvents.DIARY_NOTE_SAVED,
                                    mapOf("length" to note.length) + ActivationStore.commonProps(),
                                )
                            }
                        }
                    },
                    onFinish = onFinish,
                )
            }
        }
    }
}

/**
 * 反内疚专注退出弹窗（非警告、充满依恋与包容的世界观）：
 * “想要休息一下了吗？今天到这里也完全没有关系。小憩也是生活的一部分，我随时在这里等你回来，绝不走开。”
 */
@Composable
private fun FocusPauseDialog(
    onResume: () -> Unit,
    onConfirmSettle: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99000000))
            .clickable(onClick = onResume),
        contentAlignment = Alignment.Center,
    ) {
        com.chaozheng.glim.design.cozy.CozyCard(
            modifier = Modifier
                .readableWidth()
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .clickable(enabled = false) {},
            cornerRadius = 24.dp,
            elevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                com.chaozheng.glim.design.cozy.WashiTape(
                    width = 48.dp,
                    height = 11.dp,
                    color = GlimColors.WashiOrange,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(Res.string.focus_pause_dialog_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = GlimColors.Ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(Res.string.focus_pause_dialog_subtitle),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 22.sp,
                        letterSpacing = 0.3.sp,
                    ),
                    color = GlimColors.InkSub,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(26.dp))
                // 选项 1：只是活动下手腕（继续专注）
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(GlimColors.CreamOrange)
                        .squishyClick(onClick = onResume),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.focus_pause_dialog_resume),
                        style = MaterialTheme.typography.titleSmall,
                        color = GlimColors.Ink,
                    )
                }
                Spacer(Modifier.height(10.dp))
                // 选项 2：今天先到这，抱抱小猫（安心结算）
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, GlimColors.CardBorderWarm, RoundedCornerShape(22.dp))
                        .background(GlimColors.CardAlt)
                        .squishyClick(onClick = onConfirmSettle),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.focus_pause_dialog_settle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlimColors.InkSub,
                    )
                }
            }
        }
    }
}

// ---------------- Setup（场景 + 底部轻量控制面板，C2） ----------------

@OptIn(ExperimentalResourceApi::class, ExperimentalLayoutApi::class)
@Composable
private fun SetupContent(
    backdropForm: Int,
    awakened: Boolean,
    skinId: String,
    firstRun: Boolean,
    selectedIntentId: String?,
    onIntentSelected: (String) -> Unit,
    selectedPlannedSeconds: Long,
    /** 补档依据：进页时生效的时长，不随点选变化 */
    durationOptionSeconds: Long,
    onDurationSelected: (Long) -> Unit,
    pawGuide: Boolean,
    onPawGuideDone: () -> Unit,
    onBack: () -> Unit,
    onStart: () -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()
    // 日间 A：少压暗，保留水彩的亮度，标题用深墨；夜间 C：压成夜窗，标题用暖米白
    val setupTitleColor = if (darkTheme) GlimColors.SceneText else GlimColors.InkOnLight

    val activeRoom = remember { RoomStore.activeRoom() }
    val roomDecor = remember { RoomStore.decorConfig() }
    val activeAmbience = remember { AmbienceStore.activePack() }
    val effectiveWeather = resolveEffectiveWeather(activeRoom, activeAmbience)

    Box(modifier = Modifier.fillMaxSize()) {
        if (!activeRoom.isPurePaper) {
            GlimRoomBackdrop(
                roomSpec = activeRoom,
                decor = roomDecor,
                catAsset = layeredCatAssetForHome(backdropForm, awakened, skinId),
                night = darkTheme,
                weather = effectiveWeather,
                showTraceProp = false,
                weatherIntensity = 0.85f,
                breathScene = BreathScene.ROOM_SETUP,
                parallaxEnabled = false,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onBack)
                    .background(
                        if (darkTheme) {
                            Brush.verticalGradient(listOf(Color(0x550C0F17), Color(0x880B0E15)))
                        } else {
                            Brush.verticalGradient(listOf(Color(0x10000000), Color(0x48000000)))
                        }
                    ),
            )
        } else {
            // 极简纯纸模式：沿用原版场景图 + 呼吸光晕 + 粒子层
            Image(
                painter = painterResource(catDisplayImageRes(backdropForm, awakened, skinId)),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().catBreath(BreathScene.ROOM_SETUP),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onBack)
                    .background(
                        if (darkTheme) {
                            Brush.verticalGradient(listOf(Color(0xB00C0F17), Color(0xD80B0E15)))
                        } else {
                            Brush.verticalGradient(listOf(Color(0x1A000000), Color(0x8A000000)))
                        }
                    ),
            )
            AmbiencePackLayer(
                pack = activeAmbience,
                modifier = Modifier.fillMaxSize(),
                intensity = 0.8f,
            )
        }
        BreathingGlow(
            intensity = 0.45f,
            glowColor = GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize(),
        )

        // 顶部栏：返回（左上）+ 标题（居中）—— 场景之上，独立于底部面板。
        // 之前整个 Setup 屏没有返回入口：用户进来后只能点 Start 或按系统返回
        // （而系统返回在纯状态切换的 App 里是直接退出应用），Android 用户尤其会卡住。
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 16.dp, start = 8.dp, end = 8.dp),
        ) {
            Text(
                text = stringResource(Res.string.focus_title),
                style = MaterialTheme.typography.headlineMedium,
                color = setupTitleColor,
                modifier = Modifier.align(Alignment.Center),
            )
            // 返回按钮：半透明圆底 + 浅色箭头（压在水彩/深色渐变上都清晰）
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0x33000000))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = GlimIcons.Back,
                    contentDescription = stringResource(Res.string.focus_back),
                    tint = setupTitleColor,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        // 底部轻量控制面板（唯一区块：两个选择行 + 一个主按钮）
        // 面板自身消费点击（无视觉反馈）：防止面板内空白处的点击穿透到背景的"点场景返回"。
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                // 面板本身仍满幅（圆角贴底更自然）；限宽加在下面的内容列上
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.focus_intent_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
            Spacer(Modifier.height(10.dp))
            // 意图改为两行平铺，不再横向滚动。
            // 6 个意图在任何屏宽下都放不进一行，横滚会把末项截断
            // （实测 iPhone 17 Pro Max 上截成 "Codi…"），既需要用户主动划一下才能
            // 发现剩余选项，在商店截图里也像渲染缺陷。
            // 每行 3 个正好两行对称，一屏尽览。
            FlowRow(
                modifier = Modifier.readableWidth().fillMaxWidth(),
                // 居中排列：iPad 上左对齐会让六个胶囊挤在左上角、右边空一大片
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 3,
            ) {
                FocusIntents.all.forEach { intent ->
                    IntentPill(
                        intent = intent,
                        selected = intent.id == selectedIntentId,
                        onClick = { onIntentSelected(intent.id) },
                    )
                }
            }
            Spacer(Modifier.height(20.dp))

            // 首轮仍然**推荐** 5 分钟（"陪它坐五分钟"叙事锚点），但不再把时长选择整段藏掉：
            // 到得了这个页面，说明用户走的是首页的「调整时长」或猫言那一跳 ——
            // 他是明确开口要挑时长的，摆一句"第一轮，就五分钟。"然后什么都不给，是一条死路。
            // 首页主按钮「开始专注」仍然一键直开、不经过这里，摩擦没有变。
            if (firstRun) {
                Text(
                    text = stringResource(Res.string.first_run_hint),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                Text(
                    text = stringResource(Res.string.focus_duration_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
            }
            Spacer(Modifier.height(10.dp))
            FadingScrollRow {
                durationOptionMinutes(durationOptionSeconds).forEach { minutes ->
                    DurationPill(
                        text = "$minutes",
                        selected = plannedSecondsOf(minutes) == selectedPlannedSeconds,
                        onClick = { onDurationSelected(plannedSecondsOf(minutes)) },
                    )
                }
                DurationPill(
                    text = stringResource(Res.string.focus_free),
                    selected = selectedPlannedSeconds == 0L,
                    onClick = { onDurationSelected(0L) },
                )
            }
            Spacer(Modifier.height(24.dp))

            // 爪印引导（首次）："点这里，它陪你开始"
            if (pawGuide) {
                PawGuideBubble(onDone = onPawGuideDone)
                Spacer(Modifier.height(14.dp))
            }

            Box(
                modifier = Modifier
                    .readableWidth()
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(
                        elevation = 3.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = GlimColors.ShadowWarm,
                        spotColor = GlimColors.ShadowWarm,
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(GlimColors.CreamOrange)
                    .squishyClick(onClick = onStart),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.focus_start),
                    style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.8.sp),
                    color = GlimColors.Ink,
                )
            }
        }
    }
}

/** 爪印引导气泡：脉冲爪印 + 一句提示，点击消失 */
@Composable
private fun PawGuideBubble(onDone: () -> Unit) {
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "pawGuide")
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(900),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
        ),
        label = "pawPulse",
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(GlimColors.CreamOrange.copy(alpha = 0.30f))
            .clickable(onClick = onDone)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PawPrintIcon(
            color = GlimColors.CreamOrangeDark,
            modifier = Modifier.size(22.dp).scale(pulse),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(Res.string.paw_guide),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** 意图轻量胶囊：彩色圆点 + 文字，温润米白底与微光选中态 */
@Composable
private fun IntentPill(
    intent: FocusIntent,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val textColor = if (selected) GlimColors.Ink else GlimColors.InkSub
    val bgColor = if (selected) GlimColors.CreamOrange.copy(alpha = 0.24f) else GlimColors.CardWarm.copy(alpha = 0.70f)
    val borderColor = if (selected) GlimColors.CreamOrangeDark.copy(alpha = 0.50f) else GlimColors.CardBorderWarm
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .border(0.8.dp, borderColor, RoundedCornerShape(50))
            .squishyClick(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(parseHexColor(intent.colorHex)))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(intentNameRes(intent.id)), style = MaterialTheme.typography.bodyMedium, color = textColor)
    }
}

/** 时长轻量胶囊 */
@Composable
private fun DurationPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val textColor = if (selected) GlimColors.Ink else GlimColors.InkSub
    val bgColor = if (selected) GlimColors.CreamOrange.copy(alpha = 0.24f) else GlimColors.CardWarm.copy(alpha = 0.70f)
    val borderColor = if (selected) GlimColors.CreamOrangeDark.copy(alpha = 0.50f) else GlimColors.CardBorderWarm
    Text(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .border(0.8.dp, borderColor, RoundedCornerShape(50))
            .squishyClick(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = textColor,
    )
}

private fun plannedSecondsOf(minutes: Long): Long = minutes * 60L

private fun parseHexColor(hex: String): Color {
    val h = hex.removePrefix("#")
    return Color(
        h.substring(0, 2).toInt(16),
        h.substring(2, 4).toInt(16),
        h.substring(4, 6).toInt(16),
    )
}

// ---------------- Active（沉浸式：猫为主角） ----------------

/**
 * 专注态图片顶部文字区是否浅色背景（决定文字用深墨还是暖白）。
 * 预测量测（.tools/Luminance.java）：三张 -focus 图顶部条带亮度均 ≈0.98（接近纯白）→ 用深色字。
 */
// TODO(皮肤接入): 此处恒返回 true，是 2d4a92b 预测量"缅因猫专注图顶部亮度≈0.98"
//  得出的硬编码结论 —— 前提是所有专注背景都是浅色插画。
//  图鉴里的「深海守护」(30-legend-deep-sea) 与「迷雾之夜」(20-rare-misty-night)
//  从命名看是深色调；这些皮肤接入专注页后本函数仍返回 true，
//  会导致深墨色时间数字压在深色背景上不可读。
//  接深色皮肤时改为数据驱动（建议在 SkinSpec 增加 isDarkArtwork 字段）。
private fun focusBackgroundIsLight(form: Int): Boolean = true

/**
 * 专注中：整幅专注态（-focus）猫咪背景，绝大部分界面是安静呼吸的猫。
 * - UI 10 秒后自动隐藏，只留猫；触屏任意位置重新显示
 * - 单击：切换倒/正计时；双击：隐形微光；任意处长按 5 秒：安全结算
 * - 顶部/底部小号文字，中间留给猫；长按按钮为底部小胶囊
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
private fun ActiveContent(
    timer: FocusTimer,
    intentId: String?,
    form: Int,
    awakened: Boolean,
    skinId: String,
    firstRun: Boolean = false,
    soundActive: Boolean = true,
    onSettle: () -> Unit,
) {
    val darkTheme = isSystemInDarkTheme()
    var uiVisible by remember { mutableStateOf(true) }
    var pressing by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var now by remember { mutableStateOf(nowMillis()) }

    val uiAlpha by animateFloatAsState(
        targetValue = if (uiVisible) 1f else 0f,
        animationSpec = tween(400),
        label = "uiAlpha",
    )

    // 10 秒后自动隐藏 UI，只留猫
    LaunchedEffect(uiVisible) {
        if (uiVisible) {
            delay(HIDE_UI_MS)
            uiVisible = false
        }
    }

    // 墙钟节拍：UI 可见时按 TICK_MS 刷新数字，隐藏后降频但**不能停**。
    //
    // 原先这里是 `while (timer.isRunning && uiVisible)`，UI 一淡出节拍就停，
    // now 冻结 → elapsedMs 冻结 → 边缘进度光停在原地不动（真机实测：
    // 100 秒内爪印一步没挪）。而边缘光存在的理由恰恰是「隐藏时间后仍有进度感」，
    // 等于在它唯一该干活的场景里把它关掉了。
    //
    // 结算不受影响：那是 FocusTimer 自己的循环在管，与这里的显示节拍无关。
    // 降频到 5s 的依据：一圈约 33 枚爪印，5 秒里进度只走几个 pt，
    // 余光里看不出跳变，而唤醒次数只有原来的 1/10。
    LaunchedEffect(timer.isRunning, uiVisible) {
        if (timer.isRunning) {
            now = nowMillis()
            val tick = if (uiVisible) FocusTimer.TICK_MS else HIDDEN_TICK_MS
            while (timer.isRunning) {
                delay(tick)
                now = nowMillis()
            }
        }
    }

    // 5 秒长按结算（全屏任意位置）
    LaunchedEffect(pressing) {
        if (pressing) {
            val start = nowMillis()
            while (pressing) {
                progress = ((nowMillis() - start) / HOLD_MS.toFloat()).coerceIn(0f, 1f)
                if (progress >= 1f) {
                    onSettle()
                    break
                }
                delay(50)
            }
            progress = 0f
        }
    }

    // 猫咪呼吸。两条线在这里合流：
    //  - 节奏表（design/CatBreath.kt）：六个场景一张表，口径是**一次完整呼吸**。
    //    此前 `tween(period) + Reverse` 被按"一次呼吸"用，实际慢了一倍，
    //    首次专注想要的共振呼吸（5.5 次/分）从来没真正生效过。
    //  - 双轴拟真（远端手账风重构带来的）：Y 轴起伏大于 X 轴，像腹部微凸。
    // 合并后：节奏来自表，形态保留双轴。
    val breathSpec = breathSpecFor(
        when {
            firstRun -> BreathScene.FOCUS_FIRST
            intentId == "meditation" -> BreathScene.FOCUS_MEDITATION
            else -> BreathScene.FOCUS_REST
        },
    )
    // 光晕与边缘光要和猫同一节奏，传的也是半程时长
    val breathPeriod = breathSpec.halfCycleMs
    val breath = rememberInfiniteTransition(label = "catBreath")
    // 生理呼吸拟真：腹部微凸（Y 轴起伏略大于 X 轴），吸气舒展、呼气沉静
    val breathScaleY by breath.animateFloat(
        initialValue = 1f,
        targetValue = 1f + breathSpec.amplitude,
        animationSpec = infiniteRepeatable(
            animation = tween(breathPeriod.toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathScaleY",
    )
    val breathScaleX by breath.animateFloat(
        initialValue = 1f,
        // X 轴比 Y 轴小一截（腹部微凸）：比例沿用远端那版的 0.6，
        // 但幅度从同一张节奏表派生，不再两处各写一个魔数
        targetValue = 1f + breathSpec.amplitudeX,
        animationSpec = infiniteRepeatable(
            animation = tween(breathPeriod.toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathScaleX",
    )

    val elapsedMs = (now - timer.startedAtMillis).coerceAtLeast(0)
    val remainingMs = (timer.plannedSeconds * 1000L - elapsedMs).coerceAtLeast(0)
    val showCountdown = timer.plannedSeconds > 0 && timer.mode == TimerMode.COUNTDOWN
    val displayMs = if (showCountdown) remainingMs else elapsedMs

    var lastTapAt by remember { mutableStateOf(0L) }
    // 上一次"计入双击配对"的点击是否真的切换过模式。隐去状态下的唤醒点击不切模式，
    // 双击时也就不能去撤销它 —— 否则会凭空多切一次。
    var lastTapToggledMode by remember { mutableStateOf(false) }

    // 自适应对比色：专注图顶部近白 → 用深墨色文字 + 柔和阴影（替代生硬色块）
    // 注意：浅色 artwork 上必须用**固定深墨** InkOnLight —— 夜间主题的 Ink 是暖米白，
    // 直接用它会在白底插画上变成浅字压白底。
    // 夜间 C：整幅水彩压成夜色，文字统一走场景暖米白（不再按插画明暗自适应）
    val bgLight = focusBackgroundIsLight(form) && !darkTheme
    val timeColor = if (bgLight) GlimColors.InkOnLight else GlimColors.SceneText
    val subColor = if (bgLight) GlimColors.DayInkSub else GlimColors.SceneTextSoft
    val textShadow = Shadow(color = Color(0x33000000), offset = Offset(0f, 1f), blurRadius = 3f)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                // 自定义手势：手指按下即显示 UI；区分 单击/双击/长按
                awaitEachGesture {
                    // 子控件（例如「结束」胶囊）先消费点击；只有点在背景上时，
                    // 才进入全屏 单击/双击/长按 判定。
                    val down = awaitFirstDown(requireUnconsumed = true)
                    // 必须在下面把 uiVisible 置 true 之前取：本手势开始时界面是否处于隐去/微光。
                    // 两处来源都要覆盖 —— 静置 HIDE_UI_MS 自动淡出（uiVisible=false），
                    // 以及双击进入的隐形微光（timer.isHidden，它是粘性状态，uiVisible 仍是 true）。
                    val wokeFromDim = !uiVisible || timer.isHidden
                    uiVisible = true // 任意触碰立即显示时间与 UI
                    pressing = true
                    val downAt = nowMillis()
                    val up = waitForUpOrCancellation()
                    pressing = false
                    if (up != null) {
                        val heldMs = nowMillis() - downAt
                        if (heldMs < HOLD_MS) {
                            val nowT = nowMillis()
                            // 判定本身是纯函数（tapOutcome），这里只负责把它落到 timer 与配对窗口上
                            val outcome = tapOutcome(
                                wokeFromDim = wokeFromDim,
                                pairedWithPreviousTap = nowT - lastTapAt < DOUBLE_TAP_MS,
                                previousTapToggledMode = lastTapToggledMode,
                            )
                            if (outcome.toggleMode) timer.toggleMode()
                            if (outcome.toggleHidden) timer.toggleHidden()
                            lastTapAt = if (outcome.rememberAsLastTap) nowT else 0L
                            lastTapToggledMode = outcome.lastTapToggledMode
                        }
                        // heldMs >= HOLD_MS：长按结算（由 pressing 计时 effect 处理）
                    }
                }
            },
    ) {
        val isLandscape = maxWidth > maxHeight

        val activeRoom = remember { RoomStore.activeRoom() }
        val roomDecor = remember { RoomStore.decorConfig() }
        val activeAmbience = remember { AmbienceStore.activePack() }
        val effectiveWeather = resolveEffectiveWeather(activeRoom, activeAmbience)
        val soundPrefs = remember { SoundStore.load() }
        val isPro = remember { Entitlements.isPro() }
        var sessionMuted by remember { mutableStateOf(false) }
        val effectiveSoundscapeId = resolveSoundscapeId(
            enabled = soundPrefs.enabled,
            savedId = soundPrefs.soundscapeId,
            room = activeRoom,
            weather = effectiveWeather,
            isPro = isPro,
        )
        val effectiveBgmId = resolveBgmId(
            enabled = soundPrefs.enabled,
            savedId = soundPrefs.bgmId,
            isPro = isPro,
        )
        SyncDualTrackSoundscape(
            enabled = soundActive && soundPrefs.enabled && !sessionMuted,
            soundscapeId = effectiveSoundscapeId,
            ambienceVolume = soundPrefs.ambienceVolume,
            bgmId = effectiveBgmId,
            bgmVolume = soundPrefs.bgmVolume,
        )
        val focusBreathScene = when {
            intentId == "meditation" -> BreathScene.FOCUS_MEDITATION
            firstRun -> BreathScene.FOCUS_FIRST
            else -> BreathScene.FOCUS_REST
        }

        if (!activeRoom.isPurePaper) {
            // 6 层水彩房间专注态：D 族自带卧具自动开启 12dp 景深虚化，E 族传说皮肤全画幅沉浸；
            // 专注期间关闭拖动视差（parallaxEnabled = false），确保单击/双击/5秒长按手势零冲突且省电。
            GlimRoomBackdrop(
                roomSpec = activeRoom,
                decor = roomDecor,
                catAsset = layeredCatAssetForFocus(form, awakened, skinId),
                night = darkTheme,
                weather = effectiveWeather,
                showTraceProp = false,
                weatherIntensity = if (uiVisible) 1f else 0.5f,
                breathScene = focusBreathScene,
                parallaxEnabled = false,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            // 极简纯纸模式：沿用原版专注页渲染
            Image(
                painter = painterResource(catDisplayFocusImageRes(form, awakened, skinId)),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = breathScaleX
                        scaleY = breathScaleY
                    },
                contentScale = ContentScale.Crop,
            )
            if (darkTheme) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x7010141C), Color(0xA80B0E15)),
                            )
                        ),
                )
            }
            AmbiencePackLayer(
                pack = activeAmbience,
                modifier = Modifier.fillMaxSize(),
                intensity = if (uiVisible) 1f else 0.5f,
            )
        }

        // 氛围呼吸光晕（随昼夜，微弱常驻——猫在呼吸）
        BreathingGlow(
            intensity = 0.3f,
            glowColor = GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize(),
            periodMs = breathPeriod, // 与猫同一节奏，避免两套速率互相打拍
        )

        // 边缘氛围光：亮弧沿边框行进，走完一圈 = 一次会话。
        // 产品鼓励双击隐藏时间，但隐藏后用户会完全失去时间感而不敢藏 ——
        // 这里给的是余光可感的进度：不看数字，心里有数。
        // 自由正计时无终点，传 null 退化为纯呼吸。
        // UI 隐藏后强度减半而非归零：省电，但保留时间感。
        AmbientEdgeLight(
            progress = if (timer.plannedSeconds > 0) {
                (elapsedMs.toFloat() / (timer.plannedSeconds * 1000f)).coerceIn(0f, 1f)
            } else null,
            glowColor = GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize(),
            periodMs = breathPeriod,
            intensity = if (uiVisible) 1f else 0.55f,
            // 爪印让开状态栏/灵动岛/home 指示条，否则顶边整段会和状态栏图标糊在一起
            safeInsets = WindowInsets.safeDrawing,
            onLightBackground = bgLight,
        )

        if (isLandscape) {
            // —— iOS StandBy 横屏 / 平板横屏：左右双栏极简沉浸布局 ——
            // 左侧：意图 + 呼吸微光大数字 + 模式轻提示
            // 右下：长按道别胶囊
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 48.dp, vertical = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.alpha(uiAlpha),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = intentId?.let { stringResource(intentNameRes(it)) } ?: "",
                        style = MaterialTheme.typography.titleMedium.copy(color = timeColor, shadow = textShadow),
                    )
                    Spacer(Modifier.height(8.dp))
                    if (timer.isHidden) {
                        Text(
                            text = "◕",
                            style = MaterialTheme.typography.displayLarge.copy(color = GlimColors.PurrPink, shadow = textShadow),
                        )
                    } else {
                        Text(
                            text = formatDuration(displayMs),
                            style = MaterialTheme.typography.displayLarge.copy(color = timeColor, shadow = textShadow),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = when {
                            timer.isHidden -> stringResource(Res.string.focus_hidden)
                            showCountdown -> stringResource(Res.string.focus_countdown)
                            else -> stringResource(Res.string.focus_countup)
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(color = subColor, shadow = textShadow),
                    )
                }

                Column(
                    modifier = Modifier.alpha(uiAlpha),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    HoldPill(progress = progress, onClick = onSettle)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(Res.string.focus_hold_hint),
                        style = MaterialTheme.typography.bodySmall.copy(color = subColor, shadow = textShadow),
                    )
                }
            }
        } else {
            // —— 竖屏常规模式：顶部小字 / 时间 + 底部小胶囊 ——
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
                    .alpha(uiAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = intentId?.let { stringResource(intentNameRes(it)) } ?: "",
                    style = MaterialTheme.typography.titleSmall.copy(color = timeColor, shadow = textShadow),
                )
                Spacer(Modifier.height(8.dp))
                if (timer.isHidden) {
                    Text(
                        text = "◕",
                        style = MaterialTheme.typography.headlineLarge.copy(color = GlimColors.PurrPink, shadow = textShadow),
                    )
                } else {
                    Text(
                        text = formatDuration(displayMs),
                        style = MaterialTheme.typography.headlineLarge.copy(color = timeColor, shadow = textShadow),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = when {
                        timer.isHidden -> stringResource(Res.string.focus_hidden)
                        showCountdown -> stringResource(Res.string.focus_countdown)
                        else -> stringResource(Res.string.focus_countup)
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = subColor, shadow = textShadow),
                )
                Text(
                    text = stringResource(Res.string.focus_tap_hint),
                    style = MaterialTheme.typography.bodySmall.copy(color = subColor, shadow = textShadow),
                )
                if (firstRun || intentId == "meditation") {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            if (firstRun) Res.string.breathe_guide_first else Res.string.meditation_breathe
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = GlimColors.SceneTextGold,
                            shadow = textShadow,
                        ),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .readableWidth()
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 36.dp)
                    .alpha(uiAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                HoldPill(progress = progress, onClick = onSettle)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(Res.string.focus_hold_hint),
                    style = MaterialTheme.typography.bodySmall.copy(color = subColor, shadow = textShadow),
                )
            }
        }

        // 右上角一键静音胶囊（仅开启房间声景且 UI 可见时显示，消费自身点击不触发全屏手势）
        if (soundPrefs.enabled && uiVisible) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 18.dp, end = 16.dp)
                    .alpha(uiAlpha)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x52000000))
                    .clickable { sessionMuted = !sessionMuted }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = if (sessionMuted) GlimIcons.VolumeOff else GlimIcons.VolumeUp,
                    contentDescription = stringResource(
                        if (sessionMuted) Res.string.sound_focus_mute else Res.string.sound_focus_unmute
                    ),
                    tint = GlimColors.SceneText,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(
                        if (sessionMuted) Res.string.sound_focus_mute else Res.string.sound_focus_unmute
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlimColors.SceneText,
                )
            }
        }
    }
}

/** 长按结算胶囊（仅视觉：长按手势在全屏层处理，按下时胶囊进度填充） */
@Composable
private fun HoldPill(progress: Float, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(150.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0x59000000))
            // 可见、可点、可无障碍聚焦的退出入口。
            // 长按仍是防误触路径；轻触会打开已有的反内疚暂停弹窗。
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .clip(RoundedCornerShape(50))
                .background(GlimColors.CreamOrange.copy(alpha = 0.4f)),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = GlimIcons.Power,
                contentDescription = null,
                tint = GlimColors.SceneText,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(Res.string.focus_end_pill),
                style = MaterialTheme.typography.titleSmall,
                color = GlimColors.SceneText,
            )
        }
    }
}

// ---------------- helpers ----------------

private fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val m = totalSec / 60
    val s = totalSec % 60
    return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
}

fun intentNameRes(id: String): StringResource = when (id) {
    "study" -> Res.string.intent_study
    "deep_work" -> Res.string.intent_deep_work
    "reading" -> Res.string.intent_reading
    "coding" -> Res.string.intent_coding
    "creative" -> Res.string.intent_creative
    else -> Res.string.intent_meditation
}

private const val HOLD_MS = 5000L

/** 爪印引导已展示标记 key */
private const val KEY_PAW_GUIDE = "paw_guide_shown"

/**
 * 横向可滚动行 + 右侧渐隐。
 *
 * 纯 Row + horizontalScroll 在内容溢出时被硬裁在容器边缘，看起来像渲染出错而不是
 * "右边还有"（实测 iPhone 17 Pro 上 6 个意图只露出 3 个半，第 4 个仅剩一个色点）。
 * 渐隐在滚到末尾后自动消失；覆盖层不带 pointerInput，不拦截点击。
 */
@Composable
private fun FadingScrollRow(content: @Composable RowScope.() -> Unit) {
    val scrollState = rememberScrollState()
    val surface = MaterialTheme.colorScheme.surface
    // 阈值：几像素的溢出不算"右边还有内容"。没有它，恰好铺满的行也会被渐隐盖住
    // 末项（实测「Free」被洗白，看起来像禁用），比原本的硬裁更糟。
    val minOverflowPx = with(LocalDensity.current) { 16.dp.toPx() }
    val showFade = scrollState.maxValue - scrollState.value > minOverflowPx
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
        if (showFade) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Transparent,
                            0.94f to Color.Transparent,
                            1f to surface,
                        )
                    ),
            )
        }
    }
}
