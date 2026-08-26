package com.chaozheng.glim.ui.focus

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.domain.focus.FocusResult
import com.chaozheng.glim.domain.focus.FocusSessionManager
import com.chaozheng.glim.domain.focus.FocusTimer
import com.chaozheng.glim.domain.focus.TimerMode
import com.chaozheng.glim.model.FocusIntents
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.focus_countdown
import com.chaozheng.glim.shared.generated.resources.focus_countup
import com.chaozheng.glim.shared.generated.resources.focus_done
import com.chaozheng.glim.shared.generated.resources.focus_duration_label
import com.chaozheng.glim.shared.generated.resources.focus_free
import com.chaozheng.glim.shared.generated.resources.focus_hidden
import com.chaozheng.glim.shared.generated.resources.focus_hold_hint
import com.chaozheng.glim.shared.generated.resources.focus_intent_label
import com.chaozheng.glim.shared.generated.resources.focus_result_summary
import com.chaozheng.glim.shared.generated.resources.focus_result_title
import com.chaozheng.glim.shared.generated.resources.focus_start
import com.chaozheng.glim.shared.generated.resources.focus_tap_hint
import com.chaozheng.glim.shared.generated.resources.focus_title
import com.chaozheng.glim.shared.generated.resources.focus_unlocked_skin
import com.chaozheng.glim.shared.generated.resources.intent_coding
import com.chaozheng.glim.shared.generated.resources.intent_creative
import com.chaozheng.glim.shared.generated.resources.intent_deep_work
import com.chaozheng.glim.shared.generated.resources.intent_meditation
import com.chaozheng.glim.shared.generated.resources.intent_reading
import com.chaozheng.glim.shared.generated.resources.intent_study
import com.chaozheng.glim.ui.skins.skinNameRes
import com.chaozheng.glim.util.nowMillis
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private enum class FocusPhase { SETUP, ACTIVE }

/** 可选时长（分钟）；"自由"= 0 → 正计时 */
private val durationOptionsMinutes = listOf(15L, 25L, 45L, 60L, 90L)

@Composable
fun FocusScreen(
    focusRepository: FocusRepository,
    catRepository: CatRepository,
    skinRepository: SkinRepository,
    onFinish: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val manager = remember { FocusSessionManager(focusRepository, catRepository, skinRepository) }
    val timer = remember { FocusTimer(scope) }

    var phase by remember { mutableStateOf(FocusPhase.SETUP) }
    var intentId by remember { mutableStateOf<String?>(null) }
    var plannedSeconds by remember { mutableStateOf(25L * 60) }
    var result by remember { mutableStateOf<FocusResult?>(null) }
    var showResult by remember { mutableStateOf(false) }

    val settle: () -> Unit = {
        val started = timer.startedAtMillis
        val planned = timer.plannedSeconds
        val intent = intentId
        timer.stop()
        scope.launch {
            result = manager.settleAndRecord(started, planned, intent)
            showResult = true
        }
    }

    // 倒计时自然结束 → 自动结算
    LaunchedEffect(Unit) {
        timer.onCountdownFinished = settle
    }

    // 20 秒宽容保护：切出应用超时返回 → 温馨结算；宽容期内返回 → 继续专注
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { timer.onBackgrounded() }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        if (timer.isRunning && timer.onForegrounded()) settle()
    }

    when (phase) {
        FocusPhase.SETUP -> SetupContent(
            selectedIntentId = intentId,
            onIntentSelected = { intentId = it },
            selectedPlannedSeconds = plannedSeconds,
            onDurationSelected = { plannedSeconds = it },
            onStart = {
                timer.start(plannedSeconds)
                phase = FocusPhase.ACTIVE
            },
        )

        FocusPhase.ACTIVE -> ActiveContent(
            timer = timer,
            intentId = intentId,
            onSettle = settle,
        )
    }

    result?.let { r ->
        if (showResult) {
            AlertDialog(
                onDismissRequest = { /* 必须点完成 */ },
                title = { Text(stringResource(Res.string.focus_result_title)) },
                text = {
                    Column {
                        Text(stringResource(Res.string.focus_result_summary, r.actualSeconds / 60, r.expEarned))
                        r.unlockedSkinId?.let { skinId ->
                            Text(
                                text = stringResource(Res.string.focus_unlocked_skin, stringResource(skinNameRes(skinId))),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = onFinish) { Text(stringResource(Res.string.focus_done)) }
                },
            )
        }
    }
}

// ---------------- Setup ----------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SetupContent(
    selectedIntentId: String?,
    onIntentSelected: (String) -> Unit,
    selectedPlannedSeconds: Long,
    onDurationSelected: (Long) -> Unit,
    onStart: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(32.dp))
        Text(stringResource(Res.string.focus_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(32.dp))

        Text(stringResource(Res.string.focus_intent_label), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FocusIntents.all.forEach { intent ->
                FilterChip(
                    selected = intent.id == selectedIntentId,
                    onClick = { onIntentSelected(intent.id) },
                    label = { Text(stringResource(intentNameRes(intent.id))) },
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        Text(stringResource(Res.string.focus_duration_label), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            durationOptionsMinutes.forEach { minutes ->
                FilterChip(
                    selected = plannedSecondsOf(minutes) == selectedPlannedSeconds,
                    onClick = { onDurationSelected(plannedSecondsOf(minutes)) },
                    label = { Text("$minutes") },
                )
            }
            FilterChip(
                selected = selectedPlannedSeconds == 0L,
                onClick = { onDurationSelected(0L) },
                label = { Text(stringResource(Res.string.focus_free)) },
            )
        }
        Spacer(Modifier.height(32.dp))

        Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.focus_start))
        }
    }
}

private fun plannedSecondsOf(minutes: Long): Long = minutes * 60L

// ---------------- Active ----------------

@Composable
private fun ActiveContent(
    timer: FocusTimer,
    intentId: String?,
    onSettle: () -> Unit,
) {
    // 墙钟节拍驱动重绘（后台恢复后依然准确）
    var now by remember { mutableStateOf(nowMillis()) }
    LaunchedEffect(timer.isRunning) {
        while (timer.isRunning) {
            now = nowMillis()
            delay(200)
        }
    }

    val elapsedMs = (now - timer.startedAtMillis).coerceAtLeast(0)
    val remainingMs = (timer.plannedSeconds * 1000L - elapsedMs).coerceAtLeast(0)
    val showCountdown = timer.plannedSeconds > 0 && timer.mode == TimerMode.COUNTDOWN
    val displayMs = if (showCountdown) remainingMs else elapsedMs

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = intentId?.let { stringResource(intentNameRes(it)) } ?: "",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(24.dp))

        // 时间主体：单击切换倒/正，双击隐形微光
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { timer.toggleMode() },
                        onDoubleTap = { timer.toggleHidden() },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            if (timer.isHidden) {
                Text(
                    text = "◕",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                Text(
                    text = formatDuration(displayMs),
                    style = MaterialTheme.typography.displayLarge,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = when {
                timer.isHidden -> stringResource(Res.string.focus_hidden)
                showCountdown -> stringResource(Res.string.focus_countdown)
                else -> stringResource(Res.string.focus_countup)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        )
        Text(
            text = stringResource(Res.string.focus_tap_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
        )
        Spacer(Modifier.height(48.dp))

        HoldToExitButton(onSettled = onSettle)
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.focus_hold_hint),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
        )
    }
}

/** 5 秒长按安全结算：圆形进度环 + 振动提示（振动在 Phase 2 接平台 API） */
@Composable
private fun HoldToExitButton(onSettled: () -> Unit) {
    var pressing by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(pressing) {
        if (pressing) {
            val start = nowMillis()
            while (pressing) {
                progress = ((nowMillis() - start) / HOLD_MS.toFloat()).coerceIn(0f, 1f)
                if (progress >= 1f) {
                    onSettled()
                    break
                }
                delay(50)
            }
            progress = 0f
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(96.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressing = true
                        tryAwaitRelease()
                        pressing = false
                    }
                )
            },
    ) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
            strokeWidth = 4.dp,
        )
        Text("⏻", style = MaterialTheme.typography.headlineMedium)
    }
}

// ---------------- helpers ----------------

private fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val m = totalSec / 60
    val s = totalSec % 60
    return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
}

private fun intentNameRes(id: String): StringResource = when (id) {
    "study" -> Res.string.intent_study
    "deep_work" -> Res.string.intent_deep_work
    "reading" -> Res.string.intent_reading
    "coding" -> Res.string.intent_coding
    "creative" -> Res.string.intent_creative
    else -> Res.string.intent_meditation
}

private const val HOLD_MS = 5000L
