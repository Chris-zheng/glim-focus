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

