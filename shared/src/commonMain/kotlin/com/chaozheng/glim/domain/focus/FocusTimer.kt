package com.chaozheng.glim.domain.focus

import com.chaozheng.glim.util.nowMillis
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class TimerMode { COUNTDOWN, COUNTUP }

/**
 * 专注计时器（KMP 共享，无 UI 依赖）
 * - 倒计时 / 正计时双模式
 * - 基于墙钟时间计算，后台恢复后依然准确
 * - 20 秒宽容保护：onBackgrounded/onForegrounded 配合
 */
class FocusTimer(
    private val scope: CoroutineScope,
) {
    var plannedSeconds: Long = 0
        private set
    var startedAtMillis: Long = 0
        private set
    var mode: TimerMode = TimerMode.COUNTDOWN
        private set
    var isRunning: Boolean = false
        private set
    var isHidden: Boolean = false
        private set

    private var backgroundedAtMillis: Long? = null
    private var tickJob: Job? = null

    /** 每次 tick 回调（UI 刷新用，约 200ms 一次） */
    var onTick: (() -> Unit)? = null

    /** 倒计时自然结束回调 */
    var onCountdownFinished: (() -> Unit)? = null

    fun start(plannedSeconds: Long) {
        this.plannedSeconds = plannedSeconds
        startedAtMillis = nowMillis()
        mode = if (plannedSeconds > 0) TimerMode.COUNTDOWN else TimerMode.COUNTUP
        isRunning = true
        isHidden = false
        backgroundedAtMillis = null
        startTicking()
    }

    fun elapsedMillis(): Long = (nowMillis() - startedAtMillis).coerceAtLeast(0)

    fun remainingMillis(): Long = (plannedSeconds * 1000L - elapsedMillis()).coerceAtLeast(0)

    /** 单击：倒计时 ⇄ 正计时 */
    fun toggleMode() {
        mode = if (mode == TimerMode.COUNTDOWN) TimerMode.COUNTUP else TimerMode.COUNTDOWN
    }

    /** 双击：时间数字 ⇄ 隐形微光 */
    fun toggleHidden() {
        isHidden = !isHidden
    }

    fun onBackgrounded() {
        if (isRunning) backgroundedAtMillis = nowMillis()
    }

    /** @return true 表示离开超过 20 秒宽容期，需要温馨结算 */
    fun onForegrounded(): Boolean {
        val bg = backgroundedAtMillis ?: return false
        backgroundedAtMillis = null
        return nowMillis() - bg > GRACE_PERIOD_MS
    }

    /** 停止计时（结算前调用；5 秒长按 / 完成 / 宽容超时） */
    fun stop() {
        isRunning = false
        tickJob?.cancel()
        tickJob = null
    }

    private fun startTicking() {
        tickJob?.cancel()
        tickJob = scope.launch {
            while (isActive) {
                onTick?.invoke()
                if (isRunning && plannedSeconds > 0 && elapsedMillis() >= plannedSeconds * 1000L) {
                    stop()
                    onCountdownFinished?.invoke()
                    break
                }
                delay(TICK_MS)
            }
        }
    }

    companion object {
        const val TICK_MS = 500L // 省电节拍（UI 隐藏后调用侧降频到 HIDDEN_TICK_MS，但不停）
        const val GRACE_PERIOD_MS = 20_000L
    }
}
