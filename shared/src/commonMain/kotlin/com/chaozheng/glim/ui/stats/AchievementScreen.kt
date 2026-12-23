package com.chaozheng.glim.ui.stats

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.unit.sp
import com.chaozheng.glim.design.PawPrintIcon
import com.chaozheng.glim.design.cozy.CozyCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.DailyFocusSeconds
import com.chaozheng.glim.data.DiaryRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.LetterRepository
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.design.CatSilhouetteIcon
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.sp
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.PaperCard
import com.chaozheng.glim.design.drawPawPrint
import com.chaozheng.glim.design.pawStampAlpha
import com.chaozheng.glim.design.pawStampLevel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.platform.LocalDensity
import com.chaozheng.glim.design.paperDrop
import com.chaozheng.glim.design.stackCardsAtFontScale
import com.chaozheng.glim.design.paperGrain
import com.chaozheng.glim.design.rememberPaperGrain
import com.chaozheng.glim.design.stampGridDays
import com.chaozheng.glim.shared.generated.resources.stats_card_all
import com.chaozheng.glim.shared.generated.resources.stats_card_today
import com.chaozheng.glim.shared.generated.resources.stats_card_week
import com.chaozheng.glim.shared.generated.resources.stats_minutes_unit
import com.chaozheng.glim.shared.generated.resources.stats_stamp_hint
import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.domain.widget.refreshWidgetFromRepositories
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.ui.share.MilestoneShareData
import com.chaozheng.glim.ui.share.ShareFormat
import com.chaozheng.glim.ui.share.WallpaperShareData
import com.chaozheng.glim.ui.share.rememberWallpaperShareRenderer
import com.chaozheng.glim.ui.share.SharePreviewDialog
import com.chaozheng.glim.ui.share.WeeklyShareData
import com.chaozheng.glim.ui.share.rememberMilestoneShareRenderer
import com.chaozheng.glim.ui.share.rememberWeeklyShareRenderer
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import com.chaozheng.glim.ui.skins.unlockConditionRes
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.share_week
import com.chaozheng.glim.shared.generated.resources.share_weekly_kicker
import com.chaozheng.glim.shared.generated.resources.share_milestone_kicker
import com.chaozheng.glim.shared.generated.resources.share_milestone_unit
import com.chaozheng.glim.shared.generated.resources.share_milestone_stats
import com.chaozheng.glim.shared.generated.resources.share_milestone
import com.chaozheng.glim.shared.generated.resources.share_wallpaper
import com.chaozheng.glim.shared.generated.resources.share_wallpaper_title
import com.chaozheng.glim.shared.generated.resources.skin_progress_inprogress
import com.chaozheng.glim.shared.generated.resources.stats_back
import com.chaozheng.glim.shared.generated.resources.stats_heatmap
import com.chaozheng.glim.shared.generated.resources.stats_intent
import com.chaozheng.glim.shared.generated.resources.stats_pro_badge
import com.chaozheng.glim.shared.generated.resources.stats_sessions
import com.chaozheng.glim.shared.generated.resources.skin_default_badge
import com.chaozheng.glim.shared.generated.resources.skins_locked_until_adult
import com.chaozheng.glim.shared.generated.resources.skins_adult_progress
import com.chaozheng.glim.shared.generated.resources.stats_skins
import com.chaozheng.glim.shared.generated.resources.stats_active_days
import com.chaozheng.glim.shared.generated.resources.stats_title
import com.chaozheng.glim.shared.generated.resources.stats_today
import com.chaozheng.glim.shared.generated.resources.stats_all_time
import com.chaozheng.glim.shared.generated.resources.stats_total
import com.chaozheng.glim.shared.generated.resources.week_card_minutes
import com.chaozheng.glim.shared.generated.resources.week_card_sessions
import com.chaozheng.glim.shared.generated.resources.week_card_active_days
import com.chaozheng.glim.shared.generated.resources.week_card_title
import com.chaozheng.glim.ui.focus.intentNameRes
import com.chaozheng.glim.ui.skins.skinImageRes
import com.chaozheng.glim.ui.skins.skinArtHeightFor
import com.chaozheng.glim.ui.skins.skinNameRes
import com.chaozheng.glim.util.shareImage
import com.chaozheng.glim.util.shareLogged
import com.chaozheng.glim.util.shareText
import com.chaozheng.glim.util.DAY_MS
import com.chaozheng.glim.util.startOfTodayMillis
import com.chaozheng.glim.util.todayDateString
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val HEAT_DAYS = 35

/**
 * 成就页（皮肤收藏 + 换装）：
 * 近 35 天热力图 + 本周总结 + 已解锁皮肤图鉴。
 * 已解锁皮肤点击即换装（写回 cat.currentSkinId，首页/专注页即时生效）。
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalResourceApi::class)
@Composable
fun AchievementScreen(
    focusRepository: FocusRepository,
    skinRepository: SkinRepository,
    catRepository: CatRepository,
    diaryRepository: DiaryRepository,
    letterRepository: LetterRepository,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val cat by catRepository.observeCat().collectAsState(initial = null)
    val currentSkinId = cat?.currentSkinId ?: SkinIds.MAINE_COON

    var daily by remember { mutableStateOf<List<DailyFocusSeconds>>(emptyList()) }
    var todaySecs by remember { mutableStateOf(0L) }
    var weekTotal by remember { mutableStateOf(0L) }
    var weekCount by remember { mutableStateOf(0) }
    var topIntent by remember { mutableStateOf<String?>(null) }
    var loaded by remember { mutableStateOf(false) }
    var totalSeconds by remember { mutableStateOf(0L) }
    var deepWorkCount by remember { mutableStateOf(0) }
    var completedCount by remember { mutableStateOf(0) }
    var activeDays by remember { mutableStateOf(0) }
    var nightSeconds by remember { mutableStateOf(0L) }
    var morningDays by remember { mutableStateOf(0) }
    val owned by skinRepository.observeOwned().collectAsState(initial = emptyList())
    val sessions by focusRepository.observeSessions().collectAsState(initial = emptyList())
    val diaryEntries by diaryRepository.observeAll().collectAsState(initial = emptyList())
    val latestSentence = diaryEntries.firstOrNull()?.sentence
    val letters by letterRepository.observeAll().collectAsState(initial = emptyList())
    val latestLetter = letters.firstOrNull()

    val todayKey = startOfTodayMillis() / DAY_MS
    var showWeekShare by remember { mutableStateOf(false) }
    var showMilestoneShare by remember { mutableStateOf(false) }
    var showWallpaperShare by remember { mutableStateOf(false) }





    LaunchedEffect(Unit) {
        val dayStart = startOfTodayMillis()
        todaySecs = focusRepository.todaySeconds(dayStart)
        daily = focusRepository.dailySecondsSince(dayStart - (HEAT_DAYS - 1) * DAY_MS)
        weekTotal = focusRepository.todaySeconds(dayStart - 6L * DAY_MS)
        weekCount = focusRepository.countSince(dayStart - 6L * DAY_MS)
        topIntent = focusRepository.topIntentSince(dayStart - 6L * DAY_MS)?.intentId
        totalSeconds = focusRepository.totalSeconds()
        deepWorkCount = focusRepository.countCompletedByIntent("deep_work")
        completedCount = focusRepository.countCompleted()
        activeDays = focusRepository.activeDays()
        nightSeconds = focusRepository.nightSecondsSince(0L, 20, 6)
        morningDays = focusRepository.morningDaysSince(0L, 6, 9)
        loaded = true
    }

    val secondsByDay = daily.associate { it.day to it.seconds }
    val ownedIds = owned.map { it.skinId }.toSet()
    val progressData = SkinProgressData(
        totalSeconds = totalSeconds,
        deepWorkCount = deepWorkCount,
        completedCount = completedCount,
        activeDays = activeDays,
        nightSeconds = nightSeconds,
        morningDays = morningDays,
        weekSeconds = weekTotal,
    )
    // 周卡：标题一行，数据一行。拆成两段是为了能分别进分享卡的主句与小字。
    val weekCardTitle = stringResource(Res.string.week_card_title)
    val weekActiveDays = daily.count { it.day >= todayKey - 6 && it.seconds > 0 }
    val weekCardStats = stringResource(Res.string.week_card_minutes, weekTotal / 60) + " · " +
        pluralStringResource(Res.plurals.week_card_sessions, weekCount, weekCount) + " · " +
        stringResource(Res.string.week_card_active_days, weekActiveDays)
    val weekCardText = "$weekCardTitle\n$weekCardStats\n🐾"

    // 周卡分享改为出图。结算页早已出图，这里却还是一行纯文本 ——
    // 而周卡（分钟数 + 会话数 + 连续天数）恰恰是最值得晒出去的那个。
    // 复用结算页那套渲染器，版式一致，不另造一种卡片。
    val weekShareCat = imageResource(
        catDisplayImageRes(cat?.formLevel ?: 1, cat?.awakened ?: false, currentSkinId),
    )
    val weeklyShareRenderer = rememberWeeklyShareRenderer(
        catImage = weekShareCat,
        titleStyle = MaterialTheme.typography.titleLarge,
        bodyStyle = MaterialTheme.typography.bodyMedium,
    )
    val milestoneShareRenderer = rememberMilestoneShareRenderer(
        catImage = weekShareCat,
        titleStyle = MaterialTheme.typography.titleLarge,
        bodyStyle = MaterialTheme.typography.bodyMedium,
    )
    val wallpaperShareRenderer = rememberWallpaperShareRenderer(
        catImage = weekShareCat,
        titleStyle = MaterialTheme.typography.titleLarge,
        bodyStyle = MaterialTheme.typography.bodyMedium,
    )
    val weekMarks = (0..6).map { offset ->
        val key = todayKey - (6 - offset)
        daily.any { it.day == key && it.seconds > 0 }
    }
    val weeklyData = WeeklyShareData(
        kicker = stringResource(Res.string.share_weekly_kicker),
        title = weekCardTitle,
        letter = latestLetter?.content ?: latestSentence,
        stats = weekCardStats,
        dayMarks = weekMarks,
        catName = cat?.name,
    )
    val milestoneData = MilestoneShareData(
        kicker = stringResource(Res.string.share_milestone_kicker),
        value = activeDays.toString(),
        unit = stringResource(Res.string.share_milestone_unit),
        stats = stringResource(
            Res.string.share_milestone_stats,
            (totalSeconds / 3600).toInt(),
            sessions.size,
        ),
        catName = cat?.name,
    )

    val grain = rememberPaperGrain()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .paperGrain(grain, alpha = 0.45f, dark = isSystemInDarkTheme())
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TextButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.Start)
                .height(48.dp),
        ) {
            Text(stringResource(Res.string.stats_back))
        }
        Text(stringResource(Res.string.stats_title), style = MaterialTheme.typography.headlineMedium)
        // 成就页完全免费，不带 PRO 徽章（见 FeatureFlags.PRO_ENABLED）
        if (FeatureFlags.PRO_ENABLED) {
            Text(
                text = stringResource(Res.string.stats_pro_badge),
                style = MaterialTheme.typography.labelSmall,
                color = GlimColors.CreamOrangeDark,
            )
        }
        Spacer(Modifier.height(12.dp))

        // —— 今日 / 本周 / 累计：三张纸卡横排（D3）。
        //    此前是三行纯文字、字号一级比一级小，既分不清层级也没有落点。
        // 超大字号下三卡横排会折行、高度参差、数字被挤到卡片下沿（实测 accessibility 档），
        // 此时改为一行一张：横向空间有限，纵向不是。
        val stacked = stackCardsAtFontScale(LocalDensity.current.fontScale)
        val today = stringResource(Res.string.stats_card_today)
        val week = stringResource(Res.string.stats_card_week)
        val all = stringResource(Res.string.stats_card_all)
        if (stacked) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatCard(today, todaySecs / 60, Modifier.fillMaxWidth().paperDrop(0), emphasis = true)
                StatCard(week, weekTotal / 60, Modifier.fillMaxWidth().paperDrop(1))
                StatCard(all, totalSeconds / 60, Modifier.fillMaxWidth().paperDrop(2))
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatCard(today, todaySecs / 60, Modifier.weight(1f).fillMaxHeight().paperDrop(0), emphasis = true)
                StatCard(week, weekTotal / 60, Modifier.weight(1f).fillMaxHeight().paperDrop(1))
                StatCard(all, totalSeconds / 60, Modifier.weight(1f).fillMaxHeight().paperDrop(2))
            }
        }
        Spacer(Modifier.height(20.dp))

        // —— 专注指纹（E-05）：每次会话一笔，独一无二 ——
        Box(modifier = Modifier.paperDrop(3)) { FingerprintCard(sessions = sessions) }
        Spacer(Modifier.height(20.dp))

        // —— 月度热力图（近 35 天）——
        Text(stringResource(Res.string.stats_heatmap), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        if (!loaded) {
            Text("…", style = MaterialTheme.typography.titleLarge)
        } else {
            // 一行七天 = 一周。旧实现是 7 行 × 5 列按列填，行列转置后既看不出"周"
            // 也对不上日历的读法。
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                stampGridDays(todayKey, HEAT_DAYS).forEach { week ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        week.forEach { day ->
                            val minutes = ((secondsByDay[day] ?: 0L) / 60).toInt()
                            PawStampCell(minutes = minutes)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.stats_stamp_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            )
        }
        Spacer(Modifier.height(20.dp))

        // —— 会话 / 连续 / 主意图（周维度明细）——
        CozyCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            elevation = 1.dp,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = pluralStringResource(Res.plurals.stats_sessions, weekCount, weekCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlimColors.Ink,
                )
                Text(
                    text = stringResource(Res.string.stats_active_days, activeDays),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlimColors.Ink,
                )
                topIntent?.let {
                    Text(
                        text = stringResource(Res.string.stats_intent, stringResource(intentNameRes(it))),
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlimColors.Ink,
                    )
                }
            }
        }
        // 成长日记周卡雏形（v1.0）：一键分享本周陪伴
        Spacer(Modifier.height(14.dp))
        TextButton(onClick = { showWeekShare = true }) {
            Text(
                text = stringResource(Res.string.share_week),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (activeDays > 0) {
            TextButton(onClick = { showMilestoneShare = true }) {
                Text(
                    text = stringResource(Res.string.share_milestone),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        TextButton(onClick = { showWallpaperShare = true }) {
            Text(
                text = stringResource(Res.string.share_wallpaper),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(28.dp))

        // —— 皮肤图鉴（点击已解锁 = 换装）——
        Text(stringResource(Res.string.stats_skins), style = MaterialTheme.typography.titleMedium)
        // v1.0 隐藏 Pro 专属皮肤：未接 IAP 前展示为"锁定"等于给一条无法走通的路。
        // PRO_ENABLED 置为 true 后自动恢复展示。
        val visibleSkins = SkinCatalog.all.filter { FeatureFlags.PRO_ENABLED || !it.isPro }

        // 成年前皮肤一律不解锁，但必须说清楚为什么 ——
        // 只是「解锁不了」而不给理由，用户会以为是 bug 或者自己做得不够。
        val completedMinutes = cat?.completedMinutes ?: 0L
        if (!SkinCatalog.canUnlockSkins(completedMinutes)) {
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(GlimColors.CreamOrange.copy(alpha = 0.14f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    text = stringResource(Res.string.skins_locked_until_adult),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = pluralStringResource(
                        Res.plurals.skins_adult_progress,
                        (SkinCatalog.ADULT_COMPLETED_MINUTES - completedMinutes).coerceAtLeast(0L).toInt(),
                        (SkinCatalog.ADULT_COMPLETED_MINUTES - completedMinutes).coerceAtLeast(0L).toInt(),
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlimColors.CreamOrangeDark,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            visibleSkins.forEach { spec ->
                SkinChip(
                    spec = spec,
                    // 本体恒为已拥有：它是猫自己，不是解锁表里的一条记录。
                    // 此前依赖解锁表，全新安装且一次专注都没做时，
                    // 图鉴里当前正穿着的形态反而显示为「未解锁」。
                    owned = spec.isDefaultForm || spec.id in ownedIds,
                    current = spec.id == currentSkinId,
                    progress = skinProgress(spec, progressData),
                    formLevel = cat?.formLevel ?: 1,
                    awakened = cat?.awakened ?: false,
                    onClick = {
                        scope.launch {
                            val c = catRepository.getOrCreate()
                            catRepository.update(c.copy(currentSkinId = spec.id))
                            // 桌面上画哪只猫也由 currentSkinId 决定。不在这里同步的话，
                            // 要等下一次专注结算 —— 换完装回到桌面，猫还是旧的。
                            refreshWidgetFromRepositories(focusRepository, catRepository, diaryRepository)
                        }
                    },
                )
            }
        }
        Spacer(Modifier.height(32.dp))
    }

    if (showWeekShare) {
        SharePreviewDialog(
            render = { theme, format -> weeklyShareRenderer.render(weeklyData, theme, format) },
            onShare = { theme, format ->
                val bitmap = weeklyShareRenderer.render(weeklyData, theme, format)
                shareLogged("week_card") { shareImage(bitmap, weekCardText) }
                showWeekShare = false
            },
            onDismiss = { showWeekShare = false },
        )
    }

    if (showMilestoneShare) {
        SharePreviewDialog(
            render = { theme, format -> milestoneShareRenderer.render(milestoneData, theme, format) },
            onShare = { theme, format ->
                val bitmap = milestoneShareRenderer.render(milestoneData, theme, format)
                shareLogged("milestone_card") { shareImage(bitmap, milestoneData.stats) }
                showMilestoneShare = false
            },
            onDismiss = { showMilestoneShare = false },
        )
    }

    if (showWallpaperShare) {
        val wallpaperData = WallpaperShareData(
            date = todayDateString(),
            catName = cat?.name,
        )
        val wallpaperCaption = stringResource(Res.string.share_wallpaper)
        SharePreviewDialog(
            title = stringResource(Res.string.share_wallpaper_title),
            initialFormat = ShareFormat.STORY_9_16,
            render = { theme, format ->
                wallpaperShareRenderer.render(wallpaperData, theme, format)
            },
            onShare = { theme, format ->
                val bitmap = wallpaperShareRenderer.render(wallpaperData, theme, format)
                shareLogged("wallpaper") { shareImage(bitmap, wallpaperCaption) }
                showWallpaperShare = false
            },
            onDismiss = { showWallpaperShare = false },
        )
    }
}

/** 皮肤解锁进度输入（与 FocusSessionManager.unlockRareAndLegend 共用同一批统计） */
private data class SkinProgressData(
    val totalSeconds: Long,
    val deepWorkCount: Int,
    val completedCount: Int,
    val activeDays: Int,
    val nightSeconds: Long,
    val morningDays: Int,
    val weekSeconds: Long,
)

/**
 * 皮肤解锁进度（0..1），未实现/不可解锁的返回 null 不显示进度条。
 * 与 FocusSessionManager 的解锁条件共用同一数据源，保证"进度满必解锁"。
 */
private fun skinProgress(spec: com.chaozheng.glim.model.SkinSpec, d: SkinProgressData): Float? {
    // 每个条件用同一单位的「当前值 / 目标值」，避免把天数再换算成小时。
    val pair: Pair<Long, Long> = when (spec.unlockKey) {
        "unlock_3h" -> d.totalSeconds to 3L * 3600
        "unlock_10h" -> d.totalSeconds to 10L * 3600
        "unlock_30h" -> d.totalSeconds to 30L * 3600
        "unlock_100h" -> d.totalSeconds to 100L * 3600
        "unlock_200h" -> d.totalSeconds to 200L * 3600
        "unlock_deep_work_20" -> d.deepWorkCount.toLong() to 20L
        "unlock_sessions_50" -> d.completedCount.toLong() to 50L
        "unlock_night_20h" -> d.nightSeconds to 20L * 3600
        "unlock_morning_15d" -> d.morningDays.toLong() to 15L
        "unlock_active_7d" -> d.activeDays.toLong() to 7L
        "unlock_active_30d" -> d.activeDays.toLong() to 30L
        "unlock_35h_7d" -> d.weekSeconds to 35L * 3600
        else -> return null
    }
    return (pair.first.toFloat() / pair.second.toFloat()).coerceIn(0f, 1f)
}

/** 单款皮肤：已解锁 → 缩略图 + 名称（点击换装，当前皮肤描边）；未解锁 → 猫头剪影 + 进度条/进行中 */
@OptIn(ExperimentalResourceApi::class)
@Composable
private fun SkinChip(
    spec: com.chaozheng.glim.model.SkinSpec,
    owned: Boolean,
    current: Boolean,
    progress: Float?,
    /** 本体卡片按当前形态取图，故需要形态信息 */
    formLevel: Int,
    awakened: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            // 定宽：保证与相邻 chip 对齐，且任何语言的标签都不会被压到换行
            .width(96.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (owned) {
                    GlimColors.CreamOrange.copy(alpha = 0.30f)
                } else {
                    GlimColors.PaperDark.copy(alpha = 0.08f)
                }
            )
            .then(
                if (current) {
                    Modifier.border(2.dp, GlimColors.CreamOrangeDark, RoundedCornerShape(14.dp))
                } else {
                    Modifier
                }
            )
            .clickable(enabled = owned, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        if (owned) {
            // 缅因猫没有独立皮肤图（它的美术是分阶段成长图），
            // 直接用 skinImageRes 会得到 null，卡片就空了一块。
            // 本体按当前形态取图 —— 图鉴里它也该有张脸。
            val art = if (spec.isDefaultForm) {
                catDisplayImageRes(formLevel, awakened)
            } else {
                skinImageRes(spec.id)
            }
            art?.let { art ->
                Image(
                    painter = painterResource(art),
                    contentDescription = stringResource(skinNameRes(spec.id)),
                    modifier = Modifier
                        // 高度由立绘比例推出，不写死。原先是 64×88dp（比 0.727），
                        // 配 Crop 会把顶部 13dp 吃掉 —— 卡高的 15%，正好是耳朵。
                        // 详见 com.chaozheng.glim.ui.skins.SKIN_ART_ASPECT 上的说明。
                        .width(SKIN_CHIP_ART_WIDTH_DP.dp)
                        .height(skinArtHeightFor(SKIN_CHIP_ART_WIDTH_DP).dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.height(6.dp))
            }
            Text(
                text = stringResource(skinNameRes(spec.id)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
            // 缅因猫是猫自己，不是收集来的皮肤 —— 标出来，
            // 否则用户会以为「还没长大就先解锁了一个皮肤」
            if (spec.isDefaultForm) {
                Text(
                    text = stringResource(Res.string.skin_default_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    maxLines = 1,
                )
            }
        } else {
            CatSilhouetteIcon(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.30f),
                modifier = Modifier.width(28.dp).height(24.dp),
            )
            Spacer(Modifier.height(6.dp))
            // 锁定态也报出名字：不写名字的剪影只是个谜，写了才是个目标
            Text(
                text = stringResource(skinNameRes(spec.id)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.width(44.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = GlimColors.CreamOrange,
                    trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f),
                )
                Spacer(Modifier.height(4.dp))
            }
            // 解锁条件。没有条件文案时退回旧的「进行中…」——
            // 宁可含糊，也不要显示一个与实际判定对不上的条件
            val cond = unlockConditionRes(spec)
            Text(
                text = if (cond != null) stringResource(cond) else stringResource(Res.string.skin_progress_inprogress),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun PawStampCell(minutes: Int) {
    // 方格热力图是 GitHub 的语言，说的是"产出"；这个 app 要说的是"它来过"。
    // 同一份数据换一个符号，含义就从考核变成陪伴。
    val level = pawStampLevel(minutes)
    val alpha = pawStampAlpha(level)
    Canvas(modifier = Modifier.size(22.dp)) {
        drawPawPrint(
            center = Offset(size.width / 2f, size.height / 2f),
            sizePx = size.minDimension * 0.92f,
            color = GlimColors.CreamOrangeDark.copy(alpha = alpha),
        )
    }
}

/** 一张数字卡：标签在上、数字在下。数字用文楷，和计时页同一套"大数字"语言 */
@Composable
private fun StatCard(
    label: String,
    minutes: Long,
    modifier: Modifier = Modifier,
    emphasis: Boolean = false,
) {
    PaperCard(modifier = modifier, corner = 16.dp) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = GlimColors.InkSub,
        )
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            // 四位数（1000+ 分钟）在 1/3 宽卡片里用 28sp 会把 "min" 挤到下一行 ——
            // 真机截图里出现 "1963 mi / n" 的断行，所以按位数降字号并禁止换行。
            val numberSize = when {
                minutes >= 10_000 -> 15.sp
                minutes >= 1_000 -> if (emphasis) 20.sp else 18.sp
                emphasis -> 28.sp
                else -> 22.sp
            }
            Text(
                text = minutes.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = numberSize),
                color = if (emphasis) GlimColors.CreamOrangeDark else GlimColors.Ink,
                maxLines = 1,
                softWrap = false,
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = stringResource(Res.string.stats_minutes_unit),
                style = MaterialTheme.typography.labelSmall,
                color = GlimColors.InkSub,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(bottom = 3.dp),
            )
        }
    }
}

/** 图鉴卡里立绘的宽度；高度由 [skinArtHeightFor] 推出 */
private const val SKIN_CHIP_ART_WIDTH_DP = 64f
