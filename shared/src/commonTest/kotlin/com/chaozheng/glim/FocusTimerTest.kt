package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.FocusTimer
import com.chaozheng.glim.domain.focus.ReturnDecision
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 计时器的离开规则与结算权。
 *
 * 时间分支由纯函数 [FocusTimer.decideReturn] 承载，这里用固定时刻覆盖：
 * 熄屏不算离开、切走 20 秒宽容、到点按计划时长完成、自由计时熄屏封顶。
 */
class FocusTimerTest {

    private val start = 1_000_000L
    private val min = 60_000L
    private val sec = 1_000L
    private val planned25 = 25 * 60L

    @Test
    fun grace_period_is_twenty_seconds() {
        // 20 秒是产品口径：接个电话、回条消息不该被判为放弃。
        // 改动此值等于改动"什么算离开"，必须是有意为之。
        assertEquals(20_000L, FocusTimer.GRACE_PERIOD_MS)
    }

    @Test
    fun tick_interval_is_power_friendly() {
        // 500ms 节拍是省电取舍；降到更小会显著增加专注期间的唤醒次数
        assertEquals(500L, FocusTimer.TICK_MS)
    }

    @Test
    fun foregrounding_without_backgrounding_is_not_a_leave() {
        // 从未进入后台就回到前台（例如权限弹窗、系统横幅）不应触发结算
        val timer = FocusTimer(CoroutineScope(Dispatchers.Default))
        assertEquals(ReturnDecision.Continue, timer.onForegrounded())
    }

    @Test
    fun repeated_foregrounding_does_not_double_fire() {
        // 消费一次后台标记后应清空，避免同一次离开被判定两次
        val timer = FocusTimer(CoroutineScope(Dispatchers.Default))
        timer.onForegrounded()
        assertEquals(ReturnDecision.Continue, timer.onForegrounded())
    }

    // ——— 结算权：只发放一次 ———

    @Test
    fun settlement_can_be_claimed_only_once() {
        val timer = FocusTimer(CoroutineScope(Dispatchers.Default))
        timer.start(planned25)
        assertTrue(timer.claimSettlement(), "第一次应取得结算权")
        assertFalse(timer.isRunning, "取得结算权即停表")
        assertFalse(timer.claimSettlement(), "同一轮不能结算两次")
    }

    @Test
    fun settlement_cannot_be_claimed_before_start() {
        val timer = FocusTimer(CoroutineScope(Dispatchers.Default))
        assertFalse(timer.claimSettlement())
    }

    @Test
    fun countdown_end_callback_can_still_settle() = runBlocking {
        // 回归（2026-09-13）：到点时计时器先 stop() 再回调，结算侧以 isRunning 作守卫，
        // 结果倒计时走完却不结算。这里真实跑一个 1 秒的倒计时，确认回调里仍能取得结算权。
        val timer = FocusTimer(CoroutineScope(Dispatchers.Default))
        val claimed = CompletableDeferred<Boolean>()
        timer.onCountdownFinished = { claimed.complete(timer.claimSettlement()) }
        timer.start(1)
        assertTrue(withTimeout(5_000) { claimed.await() }, "倒计时到点后必须能结算")
        assertFalse(timer.isRunning)
    }

    @Test
    fun restarting_grants_a_fresh_settlement() {
        // 首轮 5 分钟中途结束后，下一轮是全新的一轮，必须能再次结算
        val timer = FocusTimer(CoroutineScope(Dispatchers.Default))
        timer.start(5 * 60)
        assertTrue(timer.claimSettlement())
        timer.start(5 * 60)
        assertTrue(timer.claimSettlement())
    }

    // ——— 熄屏 / 锁屏：不算离开 ———

    @Test
    fun screen_off_past_session_end_completes_at_planned_duration() {
        // 25 分钟的会话，第 5 分钟熄屏，40 分钟后才打开 → 按完成结算，只记 25 分钟
        val bg = start + 5 * min
        val d = FocusTimer.decideReturn(bg + 40 * min, start, planned25, bg, lockedWhileAway = true)
        assertEquals(ReturnDecision.Complete(start + 25 * min), d)
    }

    @Test
    fun screen_off_before_session_end_keeps_running() {
        // 熄屏 10 分钟，远超 20 秒宽容，但没切走 app → 倒计时继续
        val bg = start + 5 * min
        val d = FocusTimer.decideReturn(bg + 10 * min, start, planned25, bg, lockedWhileAway = true)
        assertEquals(ReturnDecision.Continue, d)
    }

    @Test
    fun countdown_already_over_when_returning_without_leave_completes() {
        // 倒计时回调还没来得及跑（例如 iOS 挂起了计时循环）→ 回前台时按计划终点完成
        val d = FocusTimer.decideReturn(start + 26 * min, start, planned25, null, lockedWhileAway = false)
        assertEquals(ReturnDecision.Complete(start + 25 * min), d)
    }

    // ——— 切到别的 app：20 秒宽容 ———

    @Test
    fun switching_away_within_grace_continues() {
        val bg = start + 5 * min
        val d = FocusTimer.decideReturn(bg + 19 * sec, start, planned25, bg, lockedWhileAway = false)
        assertEquals(ReturnDecision.Continue, d)
    }

    @Test
    fun switching_away_past_grace_interrupts_at_leave_time() {
        // 中断只计到离开那一刻，离开期间不计入
        val bg = start + 5 * min
        val d = FocusTimer.decideReturn(bg + 21 * sec, start, planned25, bg, lockedWhileAway = false)
        assertEquals(ReturnDecision.Interrupt(bg), d)
    }

    @Test
    fun session_ending_inside_grace_window_still_completes() {
        // 最后 10 秒切走、30 秒后回来：到点发生在宽容期内，这一轮算陪完了
        val bg = start + 25 * min - 10 * sec
        val d = FocusTimer.decideReturn(bg + 30 * sec, start, planned25, bg, lockedWhileAway = false)
        assertEquals(ReturnDecision.Complete(start + 25 * min), d)
    }

    @Test
    fun session_ending_after_grace_window_while_switched_away_interrupts() {
        // 最后 1 分钟切走、10 分钟后回来：宽容期结束时还没到点 → 中断
        val bg = start + 24 * min
        val d = FocusTimer.decideReturn(bg + 10 * min, start, planned25, bg, lockedWhileAway = false)
        assertEquals(ReturnDecision.Interrupt(bg), d)
    }

    // ——— 自由正计时 ———

    @Test
    fun free_mode_screen_off_is_capped() {
        val bg = start + 30 * min
        val d = FocusTimer.decideReturn(bg + 8 * 60 * min, start, 0, bg, lockedWhileAway = true)
        assertEquals(ReturnDecision.Complete(bg + FocusTimer.FREE_MODE_LOCKED_MAX_MS), d)
    }

    @Test
    fun free_mode_short_screen_off_keeps_running() {
        val bg = start + 30 * min
        val d = FocusTimer.decideReturn(bg + 20 * min, start, 0, bg, lockedWhileAway = true)
        assertEquals(ReturnDecision.Continue, d)
    }

    @Test
    fun free_mode_switching_away_past_grace_interrupts() {
        val bg = start + 30 * min
        val d = FocusTimer.decideReturn(bg + 1 * min, start, 0, bg, lockedWhileAway = false)
        assertEquals(ReturnDecision.Interrupt(bg), d)
    }

    // ——— 结算封顶 ———

    @Test
    fun countdown_duration_never_exceeds_plan() {
        assertEquals(start + 25 * min, FocusTimer.cappedEndedAt(start, planned25, start + 65 * min))
        assertEquals(start + 10 * min, FocusTimer.cappedEndedAt(start, planned25, start + 10 * min))
    }

    @Test
    fun free_mode_duration_is_not_capped_at_settlement() {
        assertEquals(start + 65 * min, FocusTimer.cappedEndedAt(start, 0, start + 65 * min))
    }
}
