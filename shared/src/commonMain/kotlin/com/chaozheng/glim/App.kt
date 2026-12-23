package com.chaozheng.glim

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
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
import com.chaozheng.glim.domain.InstallDay
import com.chaozheng.glim.domain.pro.ProService
import com.chaozheng.glim.domain.LastSeenDay
import com.chaozheng.glim.ui.account.AccountScreen
import com.chaozheng.glim.ui.diary.DiaryScreen
import com.chaozheng.glim.ui.focus.FocusScreen
import com.chaozheng.glim.ui.home.GuideOverlay
import com.chaozheng.glim.ui.home.HomeScreen
import com.chaozheng.glim.ui.home.KEY_SPLASH_LAST_DAY
import com.chaozheng.glim.ui.home.SplashLayer
import com.chaozheng.glim.ui.home.shouldShowSplash
import com.chaozheng.glim.ui.home.isOnboardingDone
import com.chaozheng.glim.ui.home.completeOnboarding
import com.chaozheng.glim.ui.stats.AchievementScreen
import com.chaozheng.glim.util.KEY_APP_LANG
import com.chaozheng.glim.util.applyAppLanguage
import com.chaozheng.glim.util.LANG_SYSTEM
import com.chaozheng.glim.util.todayEpochDay
import com.chaozheng.glim.design.provideReduceMotion
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.systemReduceMotionEnabled
import com.chaozheng.glim.util.prefsSetString

/**
 * 界面语言：
 * - 首次打开按系统语言自动选择（values/ = 中文默认，values-en/ = 英文，CMP 按系统 locale 自动命中）
 * - 设置内可手动更换并持久化（下次启动生效）
 * - TODO(Phase2)：CMP 1.11 无公开 LocalLocale API，进程内即时切换需自定义 i18n 层
 */
@Composable
fun App() {
    // 系统「减弱动态效果」：读一次放进 CompositionLocal，全 app 的动效都看它。
    // 不做实时监听 —— 改这个开关要去系统设置，回来时 app 本来就会重建。
    val reduceMotion = remember { systemReduceMotionEnabled() }
    CompositionLocalProvider(provideReduceMotion(reduceMotion)) {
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
    var focusPrefill by remember { mutableStateOf<FocusPrefill?>(null) }
    var focusAutoStart by remember { mutableStateOf(false) }
    var focusStartSource by remember { mutableStateOf("setup") }
            var showAccount by remember { mutableStateOf(false) }
            var showStats by remember { mutableStateOf(false) }
            var showWardrobe by remember { mutableStateOf(false) }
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

            // 启动即景（v0.3）：只在新安装、今天第一次打开或久别回来时出现。
            // 启动瞬间从本地读取计划，避免每次冷启动先黑一下再判断。
            val launchSplashPlan = remember {
                val first = InstallDay.anchorOrNull() == null
                val gap = LastSeenDay.gapDays()
                val today = todayEpochDay()
                val lastShown = prefsGetString(KEY_SPLASH_LAST_DAY)?.toLongOrNull()
                Triple(first, gap, shouldShowSplash(first, gap, lastShown, today))
            }
            var showSplash by remember { mutableStateOf(launchSplashPlan.third) }
            var isFirstLaunch by remember { mutableStateOf(launchSplashPlan.first) }
            // 匿名分析（PostHog）：启动初始化 + 记录启动；读取设置开关
            LaunchedEffect(Unit) {
                analyticsSetEnabled(prefsGetString("analytics_enabled") != "0")
                analyticsInit()
                isFirstLaunch = InstallDay.ensure()
                analyticsTrack(
                    AnalyticsEvents.APP_LAUNCH,
                    mapOf("first_launch" to isFirstLaunch, "days_since_install" to InstallDay.dayCount()),
                )
                LastSeenDay.touch()

                // 购买通道（T2）：启动就 configure 并拉一次权益/价格。
                // 不能等用户点开付费墙才配 —— offerings 是 configure 之后才开始
                // 缓存的，那样第一屏必然没有价格。
                // 同时这是退款/换机后把本地权益镜像纠正回来的时机。
                ProService.refresh()

                // 灯下信补生成：此前只在"周日完成一次专注"时生成，
                // 而信的内容是写给那周很少来的人的 —— 他们最不可能周日专注。
                // 这里在启动时补上一周缺失的信（那周确有记录才写）。
                val sessionManager = FocusSessionManager(
                    focusRepository = focusRepository,
                    catRepository = catRepository,
                    skinRepository = skinRepository,
                    diaryRepository = diaryRepository,
                    letterRepository = letterRepository,
                )
                // 信的语言必须是应用内容语言：这里原来传的是语言设置的原值，
                // 默认的 "system" 不等于 "zh"，中文用户补生成的信成了英文
                sessionManager.ensureLastWeekLetter(com.chaozheng.glim.util.contentLanguage())

                // 未结算专注会话保护（P0-2）：处理熄屏省电杀进程等导致的未完成会话。
                // 判定全部收在 SessionRecovery（纯函数，可穷举单测）：
                // **只有「熄屏且已过计划终点」才可能记满时长**，切走一律按中断、只计到离开那一刻 ——
                // 否则「起 90 分钟倒计时，然后切走让系统把进程杀掉」就成了白拿时长的漏洞。
                val pendingActive = com.chaozheng.glim.domain.focus.ActiveSessionStore.shared.get()
                if (pendingActive != null) {
                    // 顺序刻意是「先补录、后清除」：反过来的话，clear() 与落库之间进程若再次被杀
                    // （冷启动正是内存压力最大的时刻），这段专注就永久丢了 —— 而它正是本保护要救的东西。
                    // 重复落库不会发生：recoverActiveSession 内部用 countByStartedAt 查重（幂等）。
                    sessionManager.recoverActiveSession(
                        active = pendingActive,
                        nowMillis = com.chaozheng.glim.util.nowMillis(),
                    )
                    // 无论是否真的补录（过短会话、已落库都会返回 null）都要清掉这条记录：
                    // 它一旦残留，返回键拦截会一直把它当成「专注进行中」而失效。
                    // 用 clearIfMatches 而不是 clear：补录期间用户可能已经开始了新的一段专注。
                    com.chaozheng.glim.domain.focus.ActiveSessionStore.shared
                        .clearIfMatches(pendingActive)
                }
            }
            val cat by catRepository.observeCat().collectAsState(initial = null)

            // 首次引导（v1.0）：未完成时启动即景后显示；跳过或首轮专注完成即标记完成
            var showGuide by remember { mutableStateOf(isOnboardingDone().not()) }
            val markOnboardingDone: () -> Unit = {
                completeOnboarding("guide_skip")
                showGuide = false
            }

            // Android 物理与手势侧滑返回拦截（P1-1）：退回主页而非直接杀退出 App
            val hasActiveSubScreen = showFocus || showStats || showDiary || showAccount || showWardrobe
            com.chaozheng.glim.util.AppBackHandler(enabled = hasActiveSubScreen) {
                when {
                    showFocus -> {
                        // 专注进行中时返回键 no-op（H1）：
                        // 产品自己的"防误触"设计就是靠 5 秒长按结束专注，返回键不该成为
                        // **绕过它、又不结算**的后门 —— 那会把这一段时长静默丢掉。
                        // 这里刻意不弹窗打扰：长按结束的提示本来就在专注页上。
                        val sessionInProgress =
                            com.chaozheng.glim.domain.focus.ActiveSessionStore.shared.get() != null
                        if (!sessionInProgress) {
                            showFocus = false
                            focusPrefill = null
                            focusAutoStart = false
                            focusStartSource = "setup"
                        }
                    }
                    showWardrobe -> showWardrobe = false
                    showStats -> showStats = false
                    showDiary -> showDiary = false
                    showAccount -> showAccount = false
                }
            }

            Box {
                // 屏幕埋点（匿名，仅事件名 + 屏名）
                val currentScreen = when {
                    showFocus -> "focus"
                    showWardrobe -> "wardrobe"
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
                        autoStart = focusAutoStart,
                        startSource = focusStartSource,
                        isLoggedIn = loggedIn,
                        onRequestLogin = {
                            showFocus = false
                            focusAutoStart = false
                            focusStartSource = "setup"
                            showAccount = true
                        },
                        onOpenSkins = {
                            showFocus = false
                            focusAutoStart = false
                            focusStartSource = "setup"
                            // 解锁弹窗的「去换装」—— 原先落在成就页，用户还得自己
                            // 往下滚 1.2 屏去找皮肤那一块。现在直达换装页。
                            showWardrobe = true
                        },
                        onFinish = {
                            showFocus = false
                            focusPrefill = null
                            focusAutoStart = false
                            focusStartSource = "setup"
                            // 首轮专注完成会在 FocusScreen 里置位 onboarding_done；
                            // 回到首页时重新读一次，避免引导卡再次盖上来。
                            showGuide = !isOnboardingDone()
                        },
                    )

                    showDiary -> DiaryScreen(
                        diaryRepository = diaryRepository,
                        letterRepository = letterRepository,
                        focusRepository = focusRepository,
                        // 远端已经把 catRepository 传进来，日记页内部自己取形态/皮肤 ——
                        // 我这边原本多传的三个参数因此是多余的，去掉
                        catRepository = catRepository,
                        onBack = { showDiary = false },
                    )

                    showWardrobe -> com.chaozheng.glim.ui.skins.SkinWardrobeScreen(
                        focusRepository = focusRepository,
                        skinRepository = skinRepository,
                        catRepository = catRepository,
                        diaryRepository = diaryRepository,
                        onBack = { showWardrobe = false },
                    )

                    showStats -> AchievementScreen(
                        focusRepository = focusRepository,
                        skinRepository = skinRepository,
                        catRepository = catRepository,
                        diaryRepository = diaryRepository,
                        letterRepository = letterRepository,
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
                        diaryRepository = diaryRepository,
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
                        // 首页主按钮短按：用上次的意图+时长直接开始（首轮 5 分钟）
                        onQuickStart = {
                            focusPrefill = null
                            focusAutoStart = true
                            focusStartSource = "home_quick"
                            showFocus = true
                        },
                        // 首页「调整时长」：进设置页，不自动开始
                        onStartFocus = {
                            focusPrefill = null
                            focusAutoStart = false
                            focusStartSource = "setup"
                            showFocus = true
                        },
                        // D2 一键「和上次一样」：预填后直接开始
                        onStartFocusLikeLast = { prefill ->
                            focusPrefill = prefill
                            focusAutoStart = true
                            focusStartSource = "d2_repeat"
                            showFocus = true
                        },
                        onOpenStats = { showStats = true },
                        onOpenAccount = { showAccount = true },
                        onOpenDiary = { showDiary = true },
                        onOpenWardrobe = { showWardrobe = true },
                    )
                }

                // 启动即景覆盖层（v0.3 T0）：皮肤跟随当前猫咪（防止换装用户显示默认缅因猫）
                if (showSplash) {
                    SplashLayer(
                        form = cat?.formLevel ?: 1,
                        awakened = cat?.awakened ?: false,
                        skinId = cat?.currentSkinId ?: com.chaozheng.glim.model.SkinIds.MAINE_COON,
                        dayCount = InstallDay.dayCount(),
                        isFirstLaunch = isFirstLaunch,
                        onFinish = {
                            prefsSetString(KEY_SPLASH_LAST_DAY, todayEpochDay().toString())
                            showSplash = false
                        },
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
                            focusPrefill = null
                            focusAutoStart = true
                            focusStartSource = "guide"
                            showFocus = true
                        },
                        onSkip = markOnboardingDone,
                    )
                }
            }
        }
    }
    }
}
