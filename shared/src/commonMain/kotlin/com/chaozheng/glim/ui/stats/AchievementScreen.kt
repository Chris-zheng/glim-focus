package com.chaozheng.glim.ui.stats

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.DailyFocusSeconds
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.design.CatSilhouetteIcon
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.domain.ProService
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.share_week
import com.chaozheng.glim.shared.generated.resources.skin_progress_inprogress
import com.chaozheng.glim.shared.generated.resources.stats_back
import com.chaozheng.glim.shared.generated.resources.stats_heatmap
import com.chaozheng.glim.shared.generated.resources.stats_intent
import com.chaozheng.glim.shared.generated.resources.stats_pro_badge
import com.chaozheng.glim.shared.generated.resources.stats_sessions
import com.chaozheng.glim.shared.generated.resources.stats_skins
import com.chaozheng.glim.shared.generated.resources.stats_skins_locked
import com.chaozheng.glim.shared.generated.resources.stats_streak
import com.chaozheng.glim.shared.generated.resources.stats_title
import com.chaozheng.glim.shared.generated.resources.stats_total
import com.chaozheng.glim.shared.generated.resources.week_card_minutes
import com.chaozheng.glim.shared.generated.resources.week_card_sessions
import com.chaozheng.glim.shared.generated.resources.week_card_streak
import com.chaozheng.glim.shared.generated.resources.week_card_title
import com.chaozheng.glim.ui.focus.intentNameRes
import com.chaozheng.glim.ui.skins.skinNameRes
import com.chaozheng.glim.util.shareText
import com.chaozheng.glim.util.startOfTodayMillis
import org.jetbrains.compose.resources.stringResource

private const val DAY_MS = 86_400_000L
private const val HEAT_DAYS = 35

/**
 * 成就页（Pro 功能 + 皮肤收藏）：
 * 近 35 天热力图 + 本周总结 + 已解锁皮肤图鉴。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AchievementScreen(
    focusRepository: FocusRepository,
    skinRepository: SkinRepository,
    onBack: () -> Unit,
) {
    var daily by remember { mutableStateOf<List<DailyFocusSeconds>>(emptyList()) }
    var weekTotal by remember { mutableStateOf(0L) }
    var weekCount by remember { mutableStateOf(0) }
    var topIntent by remember { mutableStateOf<String?>(null) }
    var loaded by remember { mutableStateOf(false) }
    var totalSeconds by remember { mutableStateOf(0L) }
    val owned by skinRepository.observeOwned().collectAsState(initial = emptyList())

    LaunchedEffect(Unit) {
        val dayStart = startOfTodayMillis()
        daily = focusRepository.dailySecondsSince(dayStart - (HEAT_DAYS - 1) * DAY_MS)
        weekTotal = focusRepository.todaySeconds(dayStart - 6L * DAY_MS)
        weekCount = focusRepository.countSince(dayStart - 6L * DAY_MS)
        topIntent = focusRepository.topIntentSince(dayStart - 6L * DAY_MS)?.intentId
        totalSeconds = focusRepository.totalSeconds()
        loaded = true
    }

    val todayKey = startOfTodayMillis() / DAY_MS
    val secondsByDay = daily.associate { it.day to it.seconds }
    val ownedIds = owned.map { it.skinId }.toSet()
    val weekCardText = stringResource(Res.string.week_card_title) + "\n" +
        stringResource(Res.string.week_card_minutes, weekTotal / 60) + " · " +
        stringResource(Res.string.week_card_sessions, weekCount) + " · " +
        stringResource(Res.string.week_card_streak, computeStreak(secondsByDay, todayKey)) + "\n🐾"

    Column(
        modifier = Modifier
            .fillMaxSize()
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
        // v1.0 成就页完全免费，不应带 PRO 徽章（ProService.PRO_ENABLED = false）
        if (ProService.PRO_ENABLED) {
            Text(
                text = stringResource(Res.string.stats_pro_badge),
                style = MaterialTheme.typography.labelSmall,
                color = GlimColors.CreamOrangeDark,
            )
        }
        Spacer(Modifier.height(24.dp))

        // —— 月度热力图（近 35 天）——
        Text(stringResource(Res.string.stats_heatmap), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        if (!loaded) {
            Text("…", style = MaterialTheme.typography.titleLarge)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                for (row in 0 until 7) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        for (col in 0 until 5) {
                            val offset = col * 7 + row
                            if (offset < HEAT_DAYS) {
                                val day = todayKey - (HEAT_DAYS - 1 - offset)
                                val minutes = (secondsByDay[day] ?: 0L) / 60
                                HeatCell(minutes = minutes.toInt())
                            } else {
                                Spacer(Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))

        // —— 本周总结 ——
        Text(stringResource(Res.string.stats_total, weekTotal / 60), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(Res.string.stats_sessions, weekCount),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        )
        Text(
            text = stringResource(Res.string.stats_streak, computeStreak(secondsByDay, todayKey)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        )
        topIntent?.let {
            Text(
                text = stringResource(Res.string.stats_intent, stringResource(intentNameRes(it))),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            )
        }
        // 成长日记周卡雏形（v1.0）：一键分享本周陪伴
        Spacer(Modifier.height(14.dp))
        TextButton(onClick = { shareText(weekCardText) }) {
            Text(
                text = stringResource(Res.string.share_week),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(28.dp))

        // —— 已解锁皮肤图鉴 ——
        Text(stringResource(Res.string.stats_skins), style = MaterialTheme.typography.titleMedium)
        // v1.0 隐藏 Pro 专属皮肤：未接 IAP 前展示为"锁定"等于给一条无法走通的路。
        // PRO_ENABLED 置为 true 后自动恢复展示。
        val visibleSkins = SkinCatalog.all.filter { ProService.PRO_ENABLED || !it.isPro }

        // 用 FlowRow 自动换行，不再按固定条数硬分两行。
        // 原先是 Row + take(n)/drop(n)：Row 不换行也不滚动，条目多时最后一个只剩几像素，
        // 文字被逐字竖排（英文「In progress…」实测挤成 5 行）。
        // 皮肤数量会随版本增减，定长分行迟早再坏一次。
        Spacer(Modifier.height(12.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            visibleSkins.forEach { spec ->
                SkinChip(
                    spec = spec,
                    owned = spec.id in ownedIds,
                    progress = skinProgress(spec, totalSeconds),
                )
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

/**
 * 皮肤解锁进度（仅对"已实现解锁逻辑"的皮肤返回 0..1，其余返回 null 不显示进度条）。
 *
 * 此前这里给深海守护硬编码了 100 小时阈值，于是成就页会显示一条能走到 100% 的进度条 ——
 * 但 FocusSessionManager.unlockCommonSkins() 在 rarity != COMMON 处就 continue 了，
 * 用户专注满 100 小时也不会解锁。承诺后违约比不展示更糟，故移除。
 *
 * TODO(解锁引擎): RARE/LEGEND 解锁逻辑接入后，进度与解锁必须由同一份条件派生，
 *  避免再次出现"进度满但不解锁"。
 */
private fun skinProgress(spec: com.chaozheng.glim.model.SkinSpec, totalSeconds: Long): Float? {
    val threshold = SkinCatalog.commonThresholdSeconds(spec.id) ?: return null
    return (totalSeconds.toFloat() / threshold).coerceIn(0f, 1f)
}

/** 单款皮肤：已解锁 → 名称；未解锁 → 猫头剪影 + 进度条/进行中 */
@Composable
private fun SkinChip(
    spec: com.chaozheng.glim.model.SkinSpec,
    owned: Boolean,
    progress: Float?,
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
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        if (owned) {
            Text(
                text = stringResource(skinNameRes(spec.id)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
        } else {
            CatSilhouetteIcon(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.30f),
                modifier = Modifier.width(28.dp).height(24.dp),
            )
            Spacer(Modifier.height(6.dp))
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.width(44.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = GlimColors.CreamOrange,
                    trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f),
                )
            } else {
                Text(
                    text = stringResource(Res.string.skin_progress_inprogress),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SkinChipRow(
    skins: List<com.chaozheng.glim.model.SkinSpec>,
    ownedIds: Set<String>,
    totalSeconds: Long,
) {
    skins.forEach { spec ->
        val ownedSkin = spec.id in ownedIds
        SkinChip(spec = spec, owned = ownedSkin, progress = skinProgress(spec, totalSeconds))
    }
}

@Composable
private fun HeatCell(minutes: Int) {
    val color = when {
        minutes <= 0 -> GlimColors.PaperDark.copy(alpha = 0.15f)
        minutes < 30 -> GlimColors.CreamOrange.copy(alpha = 0.30f)
        minutes < 60 -> GlimColors.CreamOrange.copy(alpha = 0.55f)
        minutes < 120 -> GlimColors.CreamOrange.copy(alpha = 0.80f)
        else -> GlimColors.CreamOrange
    }
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(color),
    )
}

/** 连续天数：从今天（或昨天）往前数有专注记录的天数 */
private fun computeStreak(secondsByDay: Map<Long, Long>, todayKey: Long): Int {
    var streak = 0
    var day = todayKey
    if ((secondsByDay[day] ?: 0L) == 0L) day -= 1
    while ((secondsByDay[day] ?: 0L) > 0L) {
        streak++
        day -= 1
    }
    return streak
}
