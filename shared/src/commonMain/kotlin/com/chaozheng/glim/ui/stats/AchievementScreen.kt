package com.chaozheng.glim.ui.stats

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
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.shared.generated.resources.Res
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
import com.chaozheng.glim.ui.focus.intentNameRes
import com.chaozheng.glim.ui.skins.skinNameRes
import com.chaozheng.glim.util.startOfTodayMillis
import org.jetbrains.compose.resources.stringResource

private const val DAY_MS = 86_400_000L
private const val HEAT_DAYS = 35

/**
 * 成就页（Pro 功能 + 皮肤收藏）：
 * 近 35 天热力图 + 本周总结 + 已解锁皮肤图鉴。
 */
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
    val owned by skinRepository.observeOwned().collectAsState(initial = emptyList())

    LaunchedEffect(Unit) {
        val dayStart = startOfTodayMillis()
        daily = focusRepository.dailySecondsSince(dayStart - (HEAT_DAYS - 1) * DAY_MS)
        weekTotal = focusRepository.todaySeconds(dayStart - 6L * DAY_MS)
        weekCount = focusRepository.countSince(dayStart - 6L * DAY_MS)
        topIntent = focusRepository.topIntentSince(dayStart - 6L * DAY_MS)?.intentId
        loaded = true
    }

    val todayKey = startOfTodayMillis() / DAY_MS
    val secondsByDay = daily.associate { it.day to it.seconds }
    val ownedIds = owned.map { it.skinId }.toSet()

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
        Text(
            text = stringResource(Res.string.stats_pro_badge),
            style = MaterialTheme.typography.labelSmall,
            color = GlimColors.CreamOrangeDark,
        )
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
        Spacer(Modifier.height(28.dp))

        // —— 已解锁皮肤图鉴 ——
        Text(stringResource(Res.string.stats_skins), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // 前 7 款
            SkinChipRow(SkinCatalog.all.take(7), ownedIds)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SkinChipRow(SkinCatalog.all.drop(7), ownedIds)
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SkinChipRow(skins: List<com.chaozheng.glim.model.SkinSpec>, ownedIds: Set<String>) {
    skins.forEach { spec ->
        val ownedSkin = spec.id in ownedIds
        Text(
            text = if (ownedSkin) stringResource(skinNameRes(spec.id)) else "?",
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    if (ownedSkin) {
                        GlimColors.CreamOrange.copy(alpha = 0.3f)
                    } else {
                        Color.Transparent
                    }
                )
                .padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (ownedSkin) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f)
            },
        )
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
