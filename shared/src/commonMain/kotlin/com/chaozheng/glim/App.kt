package com.chaozheng.glim

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.chaozheng.glim.analytics.AnalyticsEvents
import com.chaozheng.glim.analytics.analyticsInit
import com.chaozheng.glim.analytics.analyticsSetEnabled
import com.chaozheng.glim.analytics.analyticsTrack
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.DiaryRepository
import com.chaozheng.glim.data.LetterRepository
import com.chaozheng.glim.data.DevRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.data.createGlimDatabase
import com.chaozheng.glim.data.remote.SupabaseAuthRepository
import com.chaozheng.glim.design.GlimTheme
import com.chaozheng.glim.domain.focus.FocusSessionManager
import com.chaozheng.glim.domain.beat.FocusPrefill
import com.chaozheng.glim.domain.ProService
import com.chaozheng.glim.ui.account.AccountScreen
import com.chaozheng.glim.ui.diary.DiaryScreen
import com.chaozheng.glim.ui.focus.FocusScreen
import com.chaozheng.glim.ui.home.GuideOverlay
import com.chaozheng.glim.ui.home.HomeScreen
import com.chaozheng.glim.ui.home.KEY_ONBOARDING_DONE
import com.chaozheng.glim.ui.home.SplashLayer
import com.chaozheng.glim.ui.home.isOnboardingDone
import com.chaozheng.glim.ui.stats.AchievementScreen
import com.chaozheng.glim.util.KEY_APP_LANG
import com.chaozheng.glim.util.applyAppLanguage
import com.chaozheng.glim.util.LANG_SYSTEM
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import com.chaozheng.glim.util.startOfTodayMillis

private const val KEY_LAST_SEEN_DAY = "last_seen_day"

/** 今日 epoch 天数（跨端一致，用于首日/想念计算） */
private fun todayEpochDay(): Long = startOfTodayMillis() / 86_400_000L

/**
 * 界面语言：
 * - 首次打开按系统语言自动选择（values/ = 中文默认，values-en/ = 英文，CMP 按系统 locale 自动命中）
 * - 设置内可手动更换并持久化（下次启动生效）
 * - TODO(Phase2)：CMP 1.11 无公开 LocalLocale API，进程内即时切换需自定义 i18n 层
 */
@Composable
fun App() {
    GlimTheme(darkTheme = isSystemInDarkTheme()) {
        Surface {
            val db = remember { createGlimDatabase() }
            val focusRepository = remember { FocusRepository(db.focusSessionDao()) }
            val catRepository = remember { CatRepository(db.catProfileDao()) }
            val skinRepository = remember { SkinRepository(db.skinOwnershipDao()) }
            val diaryRepository = remember { DiaryRepository(db.catDiaryDao()) }
            val letterRepository = remember { LetterRepository(db.catLetterDao()) }
            val devRepository = remember {
                DevRepository(db.focusSessionDao(), db.catProfileDao(), db.skinOwnershipDao())
            }
            val authRepository = remember { SupabaseAuthRepository() }
            val loggedIn by authRepository.sessionStatus.collectAsState(initial = false)

            var showFocus by remember { mutableStateOf(false) }
    // D2 一键「和上次一样」的预填：只影响进专注页时选中的意图与时长
    var focusPrefill by remember { mutableStateOf<FocusPrefill?>(null) }
            var showAccount by remember { mutableStateOf(false) }
            var showStats by remember { mutableStateOf(false) }
            var showDiary by remember { mutableStateOf(false) }

            // 语言设置：持久化 + 真正应用到平台层。
            // 此前只写 prefs 从未使用，用户点选后重启仍是系统语言（坏开关）。
            // CMP 1.11 无公开 locale 覆盖 API（ResourceEnvironment 构造函数为 internal），
            // 因此走平台层：iOS 写 app 域 AppleLanguages，Android 用 Per-app language。
            var lang by remember { mutableStateOf(prefsGetString(KEY_APP_LANG) ?: LANG_SYSTEM) }
            var langNeedsRestart by remember { mutableStateOf(false) }
            val onLangChange: (String) -> Unit = { newLang ->
                lang = newLang
                prefsSetString(KEY_APP_LANG, newLang)
                langNeedsRestart = applyAppLanguage(newLang)
            }

            // 启动即景（v0.3）：首次启动标记 + 天数 + 记录最后访问
            var showSplash by remember { mutableStateOf(true) }
            var isFirstLaunch by remember { mutableStateOf(false) }
            // 匿名分析（PostHog）：启动初始化 + 记录启动；读取设置开关
            LaunchedEffect(Unit) {
                analyticsSetEnabled(prefsGetString("analytics_enabled") != "0")
                analyticsInit()
                analyticsTrack(AnalyticsEvents.APP_LAUNCH)
                isFirstLaunch = ProService.ensureFirstLaunch()
                prefsSetString(KEY_LAST_SEEN_DAY, todayEpochDay().toString())

                // 灯下信补生成：此前只在"周日完成一次专注"时生成，
                // 而信的内容是写给那周很少来的人的 —— 他们最不可能周日专注。
                // 这里在启动时补上一周缺失的信（那周确有记录才写）。
                FocusSessionManager(
                    focusRepository = focusRepository,
                    catRepository = catRepository,
                    skinRepository = skinRepository,
                    diaryRepository = diaryRepository,
                    letterRepository = letterRepository,
                    // 信的语言必须是应用内容语言：这里原来传的是语言设置的原值，
                    // 默认的 "system" 不等于 "zh"，中文用户补生成的信成了英文
                ).ensureLastWeekLetter(com.chaozheng.glim.util.contentLanguage())

                // 未结算专注会话保护（P0-2）：处理锁屏省电杀进程等导致的未完成会话
                val pendingActive = com.chaozheng.glim.domain.focus.ActiveSessionStore.get()
                if (pendingActive != null) {
                    com.chaozheng.glim.domain.focus.ActiveSessionStore.clear()
                    val now = com.chaozheng.glim.util.nowMillis()
                    val elapsedMs = now - pendingActive.startedAtMillis
                    // 至少进行了 60 秒才补录入库，防止刚点开始就退出的碎片数据
                    if (elapsedMs >= 60_000L) {
                        val plannedMs = pendingActive.plannedSeconds * 1000L
                        val isCompleted = pendingActive.plannedSeconds > 0 && elapsedMs >= plannedMs
                        val endedAt = if (isCompleted) {
                            pendingActive.startedAtMillis + plannedMs
                        } else {
                            minOf(now, pendingActive.startedAtMillis + (pendingActive.plannedSeconds.takeIf { it > 0 }?.times(1000L) ?: (90 * 60_000L)))
                        }
                        val reason = if (isCompleted) {
                            com.chaozheng.glim.domain.focus.SettleReasons.COMPLETED
                        } else {
                            com.chaozheng.glim.domain.focus.SettleReasons.ENDED_EARLY
                        }
                        FocusSessionManager(
                            focusRepository = focusRepository,
                            catRepository = catRepository,
                            skinRepository = skinRepository,
                            diaryRepository = diaryRepository,
                            letterRepository = letterRepository,
                        ).settleAndRecord(
                            startedAtMillis = pendingActive.startedAtMillis,
                            plannedSeconds = pendingActive.plannedSeconds,
                            intentId = pendingActive.intentId,
                            settleReason = reason,
                            endedAtMillis = endedAt,
                        )
                    }
                }
            }
            val cat by catRepository.observeCat().collectAsState(initial = null)

            // 首次引导（v1.0）：未完成时启动即景后显示；跳过或首轮专注完成即标记完成
            var showGuide by remember { mutableStateOf(isOnboardingDone().not()) }
            val markOnboardingDone: () -> Unit = {
                if (!isOnboardingDone()) {
                    prefsSetString(KEY_ONBOARDING_DONE, "1")
                }
                showGuide = false
            }

            // Android 物理与手势侧滑返回拦截（P1-1）：退回主页而非直接杀退出 App
            val hasActiveSubScreen = showFocus || showStats || showDiary || showAccount
            com.chaozheng.glim.util.AppBackHandler(enabled = hasActiveSubScreen) {
                when {
                    showFocus -> {
                        showFocus = false
                        focusPrefill = null
                    }
                    showStats -> showStats = false
                    showDiary -> showDiary = false
                    showAccount -> showAccount = false
                }
            }

            Box {
                // 屏幕埋点（匿名，仅事件名 + 屏名）
                val currentScreen = when {
                    showFocus -> "focus"
                    showStats -> "stats"
                    showAccount -> "settings"
                    showDiary -> "diary"
                    else -> "home"
                }
                LaunchedEffect(currentScreen) {
                    analyticsTrack(AnalyticsEvents.SCREEN_VIEW, mapOf("screen" to currentScreen))
                }

                when {
                    showFocus -> FocusScreen(
                        focusRepository = focusRepository,
                        catRepository = catRepository,
                        skinRepository = skinRepository,
                        diaryRepository = diaryRepository,
                        letterRepository = letterRepository,
                        firstRun = !isOnboardingDone(),
                        prefill = focusPrefill,
                        isLoggedIn = loggedIn,
                        onRequestLogin = {
                            showFocus = false
                            showAccount = true
                        },
                        onOpenSkins = {
                            showFocus = false
                            showStats = true
                        },
                        onFinish = {
                            showFocus = false
                            focusPrefill = null
                        },
                    )

                    showDiary -> DiaryScreen(
                        diaryRepository = diaryRepository,
                        letterRepository = letterRepository,
                        focusRepository = focusRepository,
                        onBack = { showDiary = false },
                    )

                    showStats -> AchievementScreen(
                        focusRepository = focusRepository,
                        skinRepository = skinRepository,
                        catRepository = catRepository,
                        onBack = { showStats = false },
                    )

                    showAccount -> AccountScreen(
                        authRepository = authRepository,
                        focusRepository = focusRepository,
                        catRepository = catRepository,
                        devRepository = devRepository,
                        lang = lang,
                        langNeedsRestart = langNeedsRestart,
                        onLangChange = onLangChange,
                        onBack = { showAccount = false },
                    )

                    else -> HomeScreen(
                        focusRepository = focusRepository,
                        catRepository = catRepository,
                        skinRepository = skinRepository,
                        isLoggedIn = loggedIn,
                        // D7「第一封信」：第七天打开时保证真的有一封信可看
                        ensureFirstLetter = {
                            FocusSessionManager(
                                focusRepository = focusRepository,
                                catRepository = catRepository,
                                skinRepository = skinRepository,
                                diaryRepository = diaryRepository,
                                letterRepository = letterRepository,
                            ).ensureFirstLetter(com.chaozheng.glim.util.contentLanguage())
                        },
                        onStartFocus = {
                            focusPrefill = null
                            showFocus = true
                        },
                        // D2 一键「和上次一样」：预填意图与时长后仍走同一条开始专注路径
                        onStartFocusLikeLast = { prefill ->
                            focusPrefill = prefill
                            showFocus = true
                        },
                        onOpenStats = { showStats = true },
                        onOpenAccount = { showAccount = true },
                        onOpenDiary = { showDiary = true },
                    )
                }

                // 启动即景覆盖层（v0.3 T0）：皮肤跟随当前猫咪（防止换装用户显示默认缅因猫）
                if (showSplash) {
                    SplashLayer(
                        form = cat?.formLevel ?: 1,
                        awakened = cat?.awakened ?: false,
                        skinId = cat?.currentSkinId ?: com.chaozheng.glim.model.SkinIds.MAINE_COON,
                        dayCount = ProService.dayCount(),
                        isFirstLaunch = isFirstLaunch,
                        onFinish = { showSplash = false },
                    )
                }

                // 首次引导卡（v1.0）：启动即景后显示
                if (showGuide && !showSplash) {
                    GuideOverlay(
                        form = cat?.formLevel ?: 1,
                        awakened = cat?.awakened ?: false,
                        skinId = cat?.currentSkinId ?: com.chaozheng.glim.model.SkinIds.MAINE_COON,
                        onStart = {
                            showGuide = false
                            showFocus = true
                        },
                        onSkip = markOnboardingDone,
                    )
                }
            }
        }
    }
}
