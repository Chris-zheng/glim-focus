package com.chaozheng.glim.domain.focus

import com.chaozheng.glim.util.nowMillis
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class TimerMode { COUNTDOWN, COUNTUP }

/** 回到前台时的判定结果 */
sealed interface ReturnDecision {
    /** 继续专注 */
    data object Continue : ReturnDecision

    /** 按完成结算；[endedAtMillis] 是应计入的结束时刻（倒计时即计划终点） */
    data class Complete(val endedAtMillis: Long) : ReturnDecision

    /** 按中断结算；时长只计到离开的那一刻 */
    data class Interrupt(val endedAtMillis: Long) : ReturnDecision
}

/**
 * 专注计时器（KMP 共享，无 UI 依赖）
 * - 倒计时 / 正计时双模式
 * - 基于墙钟时间计算，后台恢复后依然准确
 * - 离开规则（2026-09-13）：**只有切到别的 app 才算离开**，走 20 秒宽容；
 *   熄屏 / 锁屏不算离开，倒计时照走，到点即按完成结算（最多计到计划时长）
 * - 结算权只发放一次：到点回调、5 秒长按、回前台判定可能先后到达，由 [claimSettlement] 收口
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
    private var settlementClaimed = false
    private var tickJob: Job? = null

    /** 每次 tick 回调（UI 刷新用，约 200ms 一次） */
    var onTick: (() -> Unit)? = null

    /**
     * 倒计时自然结束回调。
     * 回调时计时器**仍处于运行态**，由回调方调用 [claimSettlement] 取得结算权并停表。
     */
    var onCountdownFinished: (() -> Unit)? = null

    fun start(plannedSeconds: Long) {
        this.plannedSeconds = plannedSeconds
        startedAtMillis = nowMillis()
        mode = if (plannedSeconds > 0) TimerMode.COUNTDOWN else TimerMode.COUNTUP
        isRunning = true
        isHidden = false
        backgroundedAtMillis = null
        settlementClaimed = false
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

    /**
     * 回到前台。消费一次后台标记，同一次离开不会被判定两次。
     *
     * @param lockedWhileAway 离开期间是否熄屏 / 锁屏（由平台层判断，见 `ScreenLock`）
     */
    fun onForegrounded(lockedWhileAway: Boolean = false): ReturnDecision {
        val bg = backgroundedAtMillis
        backgroundedAtMillis = null
        if (!isRunning) return ReturnDecision.Continue
        return decideReturn(nowMillis(), startedAtMillis, plannedSeconds, bg, lockedWhileAway)
    }

    /**
     * 取得本轮的结算权并停表。只有第一次调用返回 true。
     *
     * 为什么不用 isRunning 当守卫：到点时若先 stop() 再回调，结算侧看到的已是停止态，
     * 会把这次到点当成「已结算」直接跳过 —— 倒计时走完却不结算（2026-09-13 回归）。
     */
    fun claimSettlement(): Boolean {
        if (!isRunning || settlementClaimed) return false
        settlementClaimed = true
        stop()
        return true
    }

    /** 停止计时（由 [claimSettlement] 调用；也可用于放弃本轮） */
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
                // 在后台时不自行结算：Android 进程未被冻结时这个循环仍在跑，
                // 若此刻按「完成」结算，切走 app 超过宽容期的会话也会被记为完成。
                // 是否完成交给回前台时的 decideReturn 统一判定（熄屏到点 → 完成；切走超时 → 中断）。
                if (isRunning && backgroundedAtMillis == null &&
                    plannedSeconds > 0 && elapsedMillis() >= plannedSeconds * 1000L
                ) {
                    // 先回调、不先停表：结算权交给回调方的 claimSettlement()
                    val finished = onCountdownFinished
                    if (finished != null) finished() else stop()
                    break
                }
                delay(TICK_MS)
            }
        }
    }

    companion object {
        const val TICK_MS = 500L // 省电节拍（UI 隐藏后调用侧降频到 HIDDEN_TICK_MS，但不停）
        const val GRACE_PERIOD_MS = 20_000L

        /**
         * 自由正计时在熄屏期间最多计入的时长。
         * 自由计时没有终点，不设上限的话锁屏一夜会记成十几个小时。
         */
        const val FREE_MODE_LOCKED_MAX_MS = 90 * 60_000L

        /**
         * 回到前台时怎么处理。纯函数，所有时间分支都由单测覆盖。
         *
         * - 倒计时已到点（无论熄屏还是宽容期内）→ 完成，计到计划终点
         * - 熄屏 / 锁屏期间 → 倒计时未到点就继续；自由计时超过上限按上限完成
         * - 切到别的 app ≤ 20 秒 → 继续
         * - 切到别的 app > 20 秒 → 中断，时长计到离开那一刻
         */
        fun decideReturn(
            nowMillis: Long,
            startedAtMillis: Long,
            plannedSeconds: Long,
            backgroundedAtMillis: Long?,
            lockedWhileAway: Boolean,
        ): ReturnDecision {
            val countdown = plannedSeconds > 0
            val plannedEnd = startedAtMillis + plannedSeconds * 1000L

            if (backgroundedAtMillis == null || lockedWhileAway) {
                if (countdown) {
                    return if (nowMillis >= plannedEnd) {
                        ReturnDecision.Complete(plannedEnd)
                    } else {
                        ReturnDecision.Continue
                    }
                }
                if (backgroundedAtMillis != null &&
                    nowMillis - backgroundedAtMillis > FREE_MODE_LOCKED_MAX_MS
                ) {
                    return ReturnDecision.Complete(backgroundedAtMillis + FREE_MODE_LOCKED_MAX_MS)
                }
                return ReturnDecision.Continue
            }

            // 切到了别的 app
            val graceEnd = backgroundedAtMillis + GRACE_PERIOD_MS
            if (countdown && plannedEnd <= minOf(nowMillis, graceEnd)) {
                // 到点发生在离开前或宽容期内：这一轮已经陪完了
                return ReturnDecision.Complete(plannedEnd)
            }
            return if (nowMillis > graceEnd) {
                ReturnDecision.Interrupt(backgroundedAtMillis)
            } else {
                ReturnDecision.Continue
            }
        }

        /** 倒计时的结束时刻不超过计划终点；自由计时不封顶 */
        fun cappedEndedAt(startedAtMillis: Long, plannedSeconds: Long, endedAtMillis: Long): Long =
            if (plannedSeconds > 0) {
                minOf(endedAtMillis, startedAtMillis + plannedSeconds * 1000L)
            } else {
                endedAtMillis
            }
    }
}
