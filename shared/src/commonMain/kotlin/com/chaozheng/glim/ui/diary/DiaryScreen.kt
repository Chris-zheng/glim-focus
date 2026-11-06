package com.chaozheng.glim.ui.diary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import com.chaozheng.glim.domain.focus.FocusRecordEditor
import com.chaozheng.glim.domain.focus.SessionEditRules
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaozheng.glim.data.DiaryRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.LetterRepository
import com.chaozheng.glim.analytics.AnalyticsEvents
import com.chaozheng.glim.analytics.analyticsTrack
import com.chaozheng.glim.domain.activation.ActivationStore
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import com.chaozheng.glim.design.DateStamp
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.PastedPhoto
import com.chaozheng.glim.design.cozy.CozyCard
import com.chaozheng.glim.design.cozy.WashiTape
import com.chaozheng.glim.design.diaryShowsPhoto
import com.chaozheng.glim.design.drawOpenNotebook
import com.chaozheng.glim.design.drawPawPrint
import com.chaozheng.glim.design.drawStitchLine
import com.chaozheng.glim.design.paperDrop
import com.chaozheng.glim.design.paperGrain
import com.chaozheng.glim.design.rememberPaperGrain
import org.jetbrains.compose.resources.imageResource
import com.chaozheng.glim.design.readableWidth
import com.chaozheng.glim.domain.review.reviewEligible
import com.chaozheng.glim.util.maybeRequestAppReview
import com.chaozheng.glim.util.nowMillis
import com.chaozheng.glim.util.startOfTodayMillis
import com.chaozheng.glim.util.dateOneYearAgoString
import com.chaozheng.glim.util.localTimeLabel
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.domain.InstallDay
import com.chaozheng.glim.ui.focus.intentNameRes
import com.chaozheng.glim.model.CatDiaryEntity
import com.chaozheng.glim.model.CatLetterEntity
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.diary_back
import com.chaozheng.glim.shared.generated.resources.diary_empty
import com.chaozheng.glim.shared.generated.resources.diary_share
import com.chaozheng.glim.shared.generated.resources.diary_title
import com.chaozheng.glim.shared.generated.resources.diary_book_subtitle
import com.chaozheng.glim.shared.generated.resources.diary_your_note
import com.chaozheng.glim.shared.generated.resources.diary_today_timeline
import com.chaozheng.glim.shared.generated.resources.diary_timeline_summary
import com.chaozheng.glim.shared.generated.resources.diary_timeline_summary_one
import com.chaozheng.glim.shared.generated.resources.diary_timeline_intent_none
import com.chaozheng.glim.shared.generated.resources.diary_last_year
import com.chaozheng.glim.shared.generated.resources.diary_letters_archive
import com.chaozheng.glim.shared.generated.resources.diary_letters_collapse
import com.chaozheng.glim.shared.generated.resources.diary_edit_session
import com.chaozheng.glim.shared.generated.resources.share_recap
import com.chaozheng.glim.shared.generated.resources.share_recap_kicker
import com.chaozheng.glim.shared.generated.resources.share_recap_title
import com.chaozheng.glim.shared.generated.resources.session_edit_title
import com.chaozheng.glim.shared.generated.resources.session_edit_planned
import com.chaozheng.glim.shared.generated.resources.session_edit_minutes
import com.chaozheng.glim.shared.generated.resources.session_edit_growth_hint
import com.chaozheng.glim.shared.generated.resources.session_edit_loses_completion
import com.chaozheng.glim.shared.generated.resources.session_edit_save
import com.chaozheng.glim.shared.generated.resources.session_edit_cancel
import com.chaozheng.glim.shared.generated.resources.session_edit_delete
import com.chaozheng.glim.shared.generated.resources.session_edit_delete_title
import com.chaozheng.glim.shared.generated.resources.session_edit_delete_body
import com.chaozheng.glim.shared.generated.resources.session_edit_delete_confirm
import com.chaozheng.glim.shared.generated.resources.letter_title
import org.jetbrains.compose.resources.stringResource

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.design.GlimIcons
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import com.chaozheng.glim.ui.share.DailyShareData
import com.chaozheng.glim.ui.share.WeeklyRecapData
import com.chaozheng.glim.ui.share.WeeklyRecapLine
import com.chaozheng.glim.ui.share.rememberWeeklyRecapRenderer
import com.chaozheng.glim.ui.share.SharePreviewDialog
import com.chaozheng.glim.ui.share.rememberDailyShareRenderer
import com.chaozheng.glim.util.playSoftTapHaptic
import com.chaozheng.glim.util.shareImage
import com.chaozheng.glim.util.shareLogged

/** 统计「用过几天」的回看窗口。与 FocusSessionManager 里同口径（一年多），
 *  目的是把「跨了几天」数准，不是历史统计。 */
private const val ACTIVE_DAYS_WINDOW_MS = 400L * 24 * 3600 * 1000

/**
 * 猫咪日记页（E-01 + E-04）：顶部显示最新"灯下信"，下方为按日期倒序的日记。
 * 支持一键渲染手账拍立得卡片分享。
 */
@Composable
fun DiaryScreen(
    diaryRepository: DiaryRepository,
    letterRepository: LetterRepository,
    focusRepository: FocusRepository,
    catRepository: CatRepository? = null,
    onBack: () -> Unit,
) {
    val grain = rememberPaperGrain()
    val entries by diaryRepository.observeAll().collectAsState(initial = emptyList())
    val letters by letterRepository.observeAll().collectAsState(initial = emptyList())
    val cat by catRepository?.observeCat()?.collectAsState(initial = null) ?: remember { mutableStateOf(null) }
    val latestLetter = letters.firstOrNull()
    val olderLetters = letters.drop(1)
    var showOlderLetters by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val recordEditor = remember(focusRepository, catRepository, diaryRepository) {
        catRepository?.let { FocusRecordEditor(focusRepository, it, diaryRepository) }
    }
    var editingSession by remember { mutableStateOf<FocusSessionEntity?>(null) }


    // 今天的时间轴：直接把这一天“怎么过的”摆出来，而不是只给一个总数。
    val sessions by focusRepository.observeSessions().collectAsState(initial = emptyList())
    val todaySessions = remember(sessions) {
        sessions.filter { it.endedAt >= startOfTodayMillis() && !it.tombstone }
            .sortedBy { it.startedAt }
    }


    // 去年今天：记忆产品最该有的一眼回看
    var lastYearEntry by remember { mutableStateOf<CatDiaryEntity?>(null) }
    LaunchedEffect(Unit) {
        lastYearEntry = diaryRepository.byDate(dateOneYearAgoString())
    }

    // 拍立得手账分享卡渲染器
    val form = cat?.formLevel ?: 1
    val awakened = cat?.awakened ?: false
    val skinId = cat?.currentSkinId ?: SkinIds.MAINE_COON
    val shareCatImage = imageResource(catDisplayImageRes(form, awakened, skinId))
    // 贴进日记里的照片与分享卡用同一张图，不重复解码
    val catImage = shareCatImage
    val dailyShareRenderer = rememberDailyShareRenderer(
        catImage = shareCatImage,
        titleStyle = MaterialTheme.typography.titleLarge,
        bodyStyle = MaterialTheme.typography.bodyMedium,
    )
    val recapShareRenderer = rememberWeeklyRecapRenderer(
        catImage = shareCatImage,
        titleStyle = MaterialTheme.typography.titleLarge,
        bodyStyle = MaterialTheme.typography.bodyMedium,
    )
    var shareEntry by remember { mutableStateOf<CatDiaryEntity?>(null) }
    var showRecapShare by remember { mutableStateOf(false) }







    // 评分引导：时机判断在 domain/review/ReviewTrigger.kt，
    // 这里只负责把「用户真的用到过」的证据取出来。
    // 放在日记页而不是专注结算页：结算是仪式的收尾，弹窗会把它打断，
    // 而「不打扰」正是这个 app 卖的东西。
    // 一生只问一次，平台自己还有频次限制，见 maybeRequestAppReview。
    var completedCount by remember { mutableStateOf(0) }
    var activeDays by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        completedCount = focusRepository.countCompleted()
        activeDays = focusRepository.dailySecondsSince(nowMillis() - ACTIVE_DAYS_WINDOW_MS).size

        // 激活漏斗：打开日记 = 第一次“回看它写了什么”的机会
        val first = ActivationStore.markFirstDiaryView()
        // has_letter 必须问库，不能看 latestLetter：那是 collectAsState(initial = emptyList())
        // 的初值，这个 effect 跑在首帧、Room 还没发出第一次数据的时候 ——
        // 读它的结果是所有人都 has_letter=false，漏斗上永远看不到"有信可读的人回看得更多"。
        val hasLetter = letterRepository.hasAny()
        val props = mapOf("first" to first, "has_letter" to hasLetter) +
            ActivationStore.commonProps()
        analyticsTrack(AnalyticsEvents.DIARY_VIEW, props)
        if (first) analyticsTrack(AnalyticsEvents.FIRST_DIARY_VIEW, props)
    }

    // 有信可读：进入日记页即视为“读到信”（信是页面第一块内容，不需要再点开）
    LaunchedEffect(latestLetter?.id) {
        val letter = latestLetter ?: return@LaunchedEffect
        val first = ActivationStore.markFirstLetterOpen()
        val props = mapOf("first" to first) + ActivationStore.commonProps()
        analyticsTrack(AnalyticsEvents.LETTER_OPEN, props)
        if (first) analyticsTrack(AnalyticsEvents.FIRST_LETTER_OPEN, props)
    }
    LaunchedEffect(latestLetter?.id, completedCount, activeDays) {
        maybeRequestAppReview(
            eligible = reviewEligible(
                completedCount = completedCount,
                activeDays = activeDays,
                hasLetter = latestLetter != null,
            ),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paperGrain(grain, alpha = 0.45f, dark = isSystemInDarkTheme())
            // 日记是长文，iPad 上不限宽会让一行跨到 900pt 以上，读起来累。
            // 这一屏是根容器，没有父级来居中，靠 wrapContentWidth 自己居中
            .wrapContentWidth(Alignment.CenterHorizontally)
            .readableWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) {
                Text(stringResource(Res.string.diary_back))
            }
        }
        Text(stringResource(Res.string.diary_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(
                Res.string.diary_book_subtitle,
                InstallDay.dayCount(),
                entries.size,
                letters.size,
            ),
            style = MaterialTheme.typography.labelSmall,
            color = GlimColors.InkMuted,
        )
        if (entries.size >= 2) {
            TextButton(onClick = { showRecapShare = true }) {
                Text(
                    text = stringResource(Res.string.share_recap),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlimColors.AccentInk,
                )
            }
        }
        Spacer(Modifier.height(if (entries.size >= 2) 8.dp else 20.dp))

        if (entries.isEmpty() && latestLetter == null) {
            // 空状态不是"这里没东西"，而是"第一页在等你"：画一本摊开的空白本子（D2）
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(24.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                ) {
                    // 本子的纸始终是浅色，墨必须用固定深墨；夜间主题的 Ink 是暖米白
                    drawOpenNotebook(ink = GlimColors.InkOnLight, accent = GlimColors.CreamOrangeDark)
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    text = stringResource(Res.string.diary_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                lastYearEntry?.let { old ->
                    item { LastYearCard(old) }
                    item { Spacer(Modifier.height(6.dp)) }
                }
                if (latestLetter != null) {
                    item { LetterCard(latestLetter) }
                    item { Spacer(Modifier.height(6.dp)) }
                }
                if (todaySessions.isNotEmpty()) {
                    item {
                        TodayTimeline(
                            sessions = todaySessions,
                            onEdit = if (recordEditor != null) {
                                { editingSession = it }
                            } else null,
                        )
                    }
                    item { Spacer(Modifier.height(6.dp)) }
                }
                itemsIndexed(entries, key = { _, e -> e.id }) { index, entry ->
                    DiaryEntryCard(
                        index = index,
                        entry = entry,
                        // 偶尔贴一张照片：最新那条一定有，之后每五条一张
                        photo = if (diaryShowsPhoto(index)) catImage else null,
                        onShare = {
                            playSoftTapHaptic()
                            shareEntry = entry
                        },
                    )
                }
                if (olderLetters.isNotEmpty()) {
                    item {
                        TextButton(onClick = { showOlderLetters = !showOlderLetters }) {
                            Text(
                                text = if (showOlderLetters) {
                                    stringResource(Res.string.diary_letters_collapse)
                                } else {
                                    stringResource(Res.string.diary_letters_archive, olderLetters.size)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = GlimColors.InkSub,
                            )
                        }
                    }
                    if (showOlderLetters) {
                        items(olderLetters, key = { it.id }) { letter ->
                            LetterCard(letter)
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    editingSession?.let { session ->
        SessionEditDialog(
            session = session,
            onDismiss = { editingSession = null },
            onSave = { seconds ->
                scope.launch {
                    recordEditor?.updateSession(session.id, seconds)
                    analyticsTrack(
                        AnalyticsEvents.SESSION_UPDATED,
                        mapOf(
                            "old_seconds" to session.actualSeconds,
                            "new_seconds" to seconds,
                        ) + ActivationStore.commonProps(),
                    )
                    editingSession = null
                }
            },
            onDelete = {
                scope.launch {
                    recordEditor?.deleteSession(session.id)
                    analyticsTrack(
                        AnalyticsEvents.SESSION_DELETED,
                        mapOf("seconds" to session.actualSeconds) + ActivationStore.commonProps(),
                    )
                    editingSession = null
                }
            },
        )
    }

    shareEntry?.let { entry ->
        val kicker = stringResource(Res.string.diary_title)
        SharePreviewDialog(
            render = { theme, format ->
                dailyShareRenderer.render(
                    DailyShareData(
                        kicker = kicker,
                        sentence = entry.sentence,
                        date = entry.date,
                        catName = cat?.name,
                    ),
                    theme,
                    format,
                )
            },
            onShare = { theme, format ->
                val bitmap = dailyShareRenderer.render(
                    DailyShareData(
                        kicker = kicker,
                        sentence = entry.sentence,
                        date = entry.date,
                        catName = cat?.name,
                    ),
                    theme,
                    format,
                )
                shareLogged("diary_entry") { shareImage(bitmap, entry.sentence) }
                shareEntry = null
            },
            onDismiss = { shareEntry = null },
        )
    }

    if (showRecapShare) {
        val recapKicker = stringResource(Res.string.share_recap_kicker)
        val recapTitle = stringResource(Res.string.share_recap_title)
        val recapLines = entries.take(7).reversed().map {
            WeeklyRecapLine(date = it.date.takeLast(5), text = it.sentence)
        }
        val data = WeeklyRecapData(
            kicker = recapKicker,
            title = recapTitle,
            lines = recapLines,
            catName = cat?.name,
        )
        SharePreviewDialog(
            title = recapTitle,
            render = { theme, format -> recapShareRenderer.render(data, theme, format) },
            onShare = { theme, format ->
                val bitmap = recapShareRenderer.render(data, theme, format)
                shareLogged("diary_recap") { shareImage(bitmap, recapTitle) }
                showRecapShare = false
            },
            onDismiss = { showRecapShare = false },
        )
    }
}

/** 灯下信卡片（E-04）：本周来信，猫的视角周报 */
@Composable
private fun LetterCard(letter: CatLetterEntity) {
    CozyCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        backgroundColor = GlimColors.CardAlt,
        borderColor = GlimColors.CreamOrange.copy(alpha = 0.40f),
        elevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 蜡封：信就该有封印
                    Canvas(modifier = Modifier.size(18.dp)) {
                        drawCircle(GlimColors.CreamOrangeDark.copy(alpha = 0.22f), size.minDimension / 2f)
                        drawPawPrint(
                            center = Offset(size.width / 2f, size.height / 2f),
                            sizePx = size.minDimension * 0.62f,
                            color = GlimColors.CreamOrangeDark,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.letter_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                        color = GlimColors.CreamOrangeDark,
                    )
                }
                WashiTape(
                    width = 44.dp,
                    height = 11.dp,
                    color = GlimColors.WashiOrange,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = letter.weekStart,
                style = MaterialTheme.typography.labelSmall,
                color = GlimColors.InkMuted,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = letter.content,
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 26.sp,
                    letterSpacing = 0.4.sp,
                ),
                color = GlimColors.Ink,
            )
        }
    }
}

/**
 * 去年今天的一页。不做成“提醒”，只是把同一页纸翻回去看一眼 ——
 * 记忆产品的价值来自这个动作，而不是通知。
 */

/**
 * 编辑/删除一条误记的专注。
 *
 * 这里刻意把“成长值会重算”写在界面上：用户改的是数字，系统改的是猫的形态，
 * 不提前说清楚，删完看到猫变小会觉得 App 出 bug。
 */
@Composable
private fun SessionEditDialog(
    session: FocusSessionEntity,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit,
    onDelete: () -> Unit,
) {
    val initialMinutes = ((session.actualSeconds + 59) / 60).coerceAtLeast(1)
    var minutes by remember(session.id) { mutableStateOf(initialMinutes.toString()) }
    var confirmingDelete by remember(session.id) { mutableStateOf(false) }
    val parsed = minutes.toLongOrNull()
    val canSave = parsed != null && parsed > 0
    // 改短可能让这一条整条掉出"完成"，减掉的是它全部的分钟而不是改掉的那几分钟。
    // 不提前说，用户保存完看到猫变小只会以为是 bug。
    val losesCompletion = parsed != null &&
        SessionEditRules.losesCompletion(session, parsed * 60L)

    Dialog(onDismissRequest = onDismiss) {
        CozyCard(
            modifier = Modifier.fillMaxWidth().padding(20.dp).imePadding(),
            cornerRadius = 22.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.session_edit_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = GlimColors.Ink,
                        )
                        Text(
                            text = localTimeLabel(session.startedAt) + " · " +
                                (session.intentId?.let { stringResource(intentNameRes(it)) }
                                    ?: stringResource(Res.string.diary_timeline_intent_none)),
                            style = MaterialTheme.typography.labelSmall,
                            color = GlimColors.InkMuted,
                        )
                    }
                    if (session.plannedSeconds > 0) {
                        Text(
                            text = stringResource(
                                Res.string.session_edit_planned,
                                (session.plannedSeconds / 60).toInt(),
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = GlimColors.InkMuted,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(
                        value = minutes,
                        onValueChange = { input ->
                            if (input.length <= 5 && input.all { it.isDigit() }) minutes = input
                        },
                        textStyle = MaterialTheme.typography.titleLarge.copy(
                            color = GlimColors.Ink,
                            textAlign = TextAlign.Center,
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .width(96.dp)
                            .background(GlimColors.CardAlt, RoundedCornerShape(12.dp))
                            .padding(vertical = 10.dp, horizontal = 12.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(Res.string.session_edit_minutes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlimColors.InkSub,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.session_edit_growth_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = GlimColors.InkMuted,
                )
                if (losesCompletion) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(
                            Res.string.session_edit_loses_completion,
                            (session.actualSeconds / 60).toInt(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = GlimColors.AccentInk,
                    )
                }
                Spacer(Modifier.height(12.dp))

                if (confirmingDelete) {
                    Text(
                        text = stringResource(Res.string.session_edit_delete_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = GlimColors.Ink,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(Res.string.session_edit_delete_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = GlimColors.InkSub,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = { confirmingDelete = false }) {
                            Text(stringResource(Res.string.session_edit_cancel), color = GlimColors.InkSub)
                        }
                        Button(onClick = onDelete) {
                            Text(stringResource(Res.string.session_edit_delete_confirm))
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(stringResource(Res.string.session_edit_cancel), color = GlimColors.InkSub)
                        }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = { parsed?.let { onSave(it * 60L) } },
                            enabled = canSave,
                            modifier = Modifier.widthIn(min = 88.dp),
                        ) {
                            Text(stringResource(Res.string.session_edit_save))
                        }
                    }
                    TextButton(onClick = { confirmingDelete = true }) {
                        Text(
                            text = stringResource(Res.string.session_edit_delete),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LastYearCard(entry: CatDiaryEntity) {
    CozyCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        backgroundColor = GlimColors.CardAlt,
        borderColor = GlimColors.CreamOrange.copy(alpha = 0.28f),
        elevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            DateStamp(date = entry.date, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.diary_last_year),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlimColors.InkMuted,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = entry.sentence,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlimColors.InkSub,
                )
            }
        }
    }
}

/** 今天的时间轴：开始时刻 + 意图 + 分钟数，让“今天”先于“总数”。 */
@Composable
private fun TodayTimeline(
    sessions: List<FocusSessionEntity>,
    onEdit: ((FocusSessionEntity) -> Unit)?,
) {
    val totalMinutes = (sessions.sumOf { it.actualSeconds } / 60).toInt()
    CozyCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        elevation = 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.diary_today_timeline),
                    style = MaterialTheme.typography.titleSmall,
                    color = GlimColors.Ink,
                )
                Text(
                    text = if (sessions.size == 1) {
                        stringResource(Res.string.diary_timeline_summary_one, totalMinutes)
                    } else {
                        stringResource(Res.string.diary_timeline_summary, sessions.size, totalMinutes)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = GlimColors.InkMuted,
                )
            }
            Spacer(Modifier.height(8.dp))
            sessions.forEach { session ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = localTimeLabel(session.startedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = GlimColors.InkMuted,
                        modifier = Modifier.width(44.dp),
                    )
                    Text(
                        text = session.intentId?.let { stringResource(intentNameRes(it)) }
                            ?: stringResource(Res.string.diary_timeline_intent_none),
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlimColors.Ink,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = session.actualSeconds.let { sec ->
                            if (sec < 60) "<1m" else "${sec / 60}m"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = GlimColors.InkSub,
                    )
                    if (onEdit != null) {
                        TextButton(
                            onClick = { onEdit(session) },
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.height(28.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.diary_edit_session),
                                style = MaterialTheme.typography.labelSmall,
                                color = GlimColors.InkMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiaryEntryCard(
    index: Int,
    entry: CatDiaryEntity,
    photo: ImageBitmap?,
    onShare: () -> Unit,
) {
    // 容器用远端那套 CozyCard（全 app 已统一成它），内容是手账化那版：
    // 日期盖成邮戳、正文手写体、偶尔贴张照片、车缝线收底。
    CozyCard(
        modifier = Modifier.fillMaxWidth().paperDrop(index),
        cornerRadius = 20.dp,
        elevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                // 日期盖成邮戳：整页此前没有任何图形，眼睛没有落点
                DateStamp(date = entry.date)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = entry.sentence,
                            // 日记这一句是本页的主角，用手写体（文楷只在 titleLarge 及以上才清晰）
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 19.sp,
                                lineHeight = 30.sp,
                            ),
                            color = GlimColors.Ink,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onShare, modifier = Modifier.size(24.dp)) {
                            Icon(
                                imageVector = GlimIcons.Share,
                                contentDescription = stringResource(Res.string.diary_share),
                                tint = GlimColors.InkMuted,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    if (!entry.note.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(Res.string.diary_your_note) + entry.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GlimColors.InkSub,
                        )
                    }
                    if (photo != null) {
                        Spacer(Modifier.height(12.dp))
                        // 4:3 而不是整条通栏：通栏会把方形水彩裁成一条，猫就只剩肚子
                        PastedPhoto(
                            image = photo,
                            modifier = Modifier.fillMaxWidth(0.9f).aspectRatio(4f / 3f),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            // 车缝线收底：代替一条冷冰冰的分隔线
            Canvas(modifier = Modifier.fillMaxWidth().height(3.dp)) {
                drawStitchLine(
                    start = Offset(0f, size.height / 2f),
                    length = size.width,
                    color = GlimColors.InkSub.copy(alpha = 0.35f),
                    dash = 9f,
                    gap = 9f,
                    strokeWidth = 2f,
                )
            }
        }
    }
}

