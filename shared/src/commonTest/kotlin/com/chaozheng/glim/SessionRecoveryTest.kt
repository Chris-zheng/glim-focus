package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.ActiveSession
import com.chaozheng.glim.domain.focus.FocusTimer
import com.chaozheng.glim.domain.focus.LeftBy
import com.chaozheng.glim.domain.focus.SessionRecovery
import com.chaozheng.glim.domain.focus.SettleReasons
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * 进程被杀后的补录判定。
 *
 * 这套判定的要害只有一句：**只有「熄屏且已过计划终点」才可能记满时长**。
 * 所以下面最要紧的两个用例是：
 * - [switch_away_beyond_grace_is_interrupted_at_leave_time] —— 起长倒计时后切走让系统杀进程，不许白得时长；
 * - [locked_past_planned_end_is_completed] —— 熄屏到点该记满（产品承诺的「熄屏不算离开」）。
 *
 * 纯函数，所以全部时间分支都可以直接摆出来断言，不需要设备、不需要时钟。
 */
class SessionRecoveryTest {

    private val t0 = 1_788_537_600_000L
    private val min = 60_000L
    private val planned25 = 1500L
    private val planned25Ms = planned25 * 1000L
    private val grace = FocusTimer.GRACE_PERIOD_MS

    private fun session(
        plannedSeconds: Long = planned25,
        leftAt: Long? = null,
        leftBy: LeftBy = LeftBy.UNKNOWN,
    ) = ActiveSession(
        startedAtMillis = t0,
        plannedSeconds = plannedSeconds,
        intentId = "study",
        leftAtMillis = leftAt,
        leftBy = leftBy,
    )

    // ---------------- 熄屏 / 锁屏 ----------------

    @Test
    fun locked_past_planned_end_is_completed() {
        val d = SessionRecovery.decide(
            session(leftAt = t0 + 5 * min, leftBy = LeftBy.SCREEN_OFF),
            nowMillis = t0 + 30 * min,
        )
        assertNotNull(d)
        assertEquals(SettleReasons.COMPLETED, d.settleReason)
        assertEquals(t0 + planned25Ms, d.endedAtMillis, "熄屏到点必须计到计划终点，不多不少")
    }

    @Test
    fun locked_before_planned_end_is_interrupted_at_leave_time() {
        // 熄屏了但还没到点，进程却死了：无法继续，保守地只记到离开那一刻
        val leave = t0 + 5 * min
        val d = SessionRecovery.decide(
            session(leftAt = leave, leftBy = LeftBy.SCREEN_OFF),
            nowMillis = t0 + 10 * min,
        )
        assertNotNull(d)
        assertEquals(SettleReasons.INTERRUPTED, d.settleReason)
        assertEquals(leave, d.endedAtMillis)
    }

    // ---------------- 切到别的 app ----------------

    @Test
    fun switch_away_reaching_planned_end_within_grace_is_completed() {
        // 离开时只差 10 秒到点：20 秒宽容期内到点，算跑完
        val leave = t0 + planned25Ms - 10_000L
        val d = SessionRecovery.decide(
            session(leftAt = leave, leftBy = LeftBy.APP_SWITCH),
            nowMillis = t0 + planned25Ms + 5_000L,
        )
        assertNotNull(d)
        assertEquals(SettleReasons.COMPLETED, d.settleReason)
        assertEquals(t0 + planned25Ms, d.endedAtMillis)
    }

    @Test
    fun switch_away_beyond_grace_is_interrupted_at_leave_time() {
        // ★ H2 的核心反例：起 25 分钟倒计时，5 分钟后切走并让系统杀掉进程。
        // 重开时已经过了计划终点，但那是「离开之后才到点」的 —— 不许按完成记账。
        val leave = t0 + 5 * min
        val d = SessionRecovery.decide(
            session(leftAt = leave, leftBy = LeftBy.APP_SWITCH),
            nowMillis = t0 + 30 * min,
        )
        assertNotNull(d)
        assertEquals(SettleReasons.INTERRUPTED, d.settleReason)
        assertEquals(leave, d.endedAtMillis, "只能记到离开那一刻")
    }

    @Test
    fun switch_away_within_grace_is_interrupted_at_leave_time() {
        val leave = t0 + 5 * min
        val d = SessionRecovery.decide(
            session(leftAt = leave, leftBy = LeftBy.APP_SWITCH),
            nowMillis = leave + 10_000L,
        )
        assertNotNull(d)
        assertEquals(SettleReasons.INTERRUPTED, d.settleReason)
        assertEquals(leave, d.endedAtMillis)
    }

    @Test
    fun grace_period_is_honoured_not_hard_coded() {
        // 同一组输入，放宽宽容期就变成「跑完」——证明用的是传入的 grace 而不是写死的 20 秒
        val leave = t0 + 24 * min
        val now = t0 + 30 * min

        val strict = SessionRecovery.decide(
            session(leftAt = leave, leftBy = LeftBy.APP_SWITCH),
            nowMillis = now,
        )
        val lenient = SessionRecovery.decide(
            session(leftAt = leave, leftBy = LeftBy.APP_SWITCH),
            nowMillis = now,
            gracePeriodMs = 10 * min,
        )

        assertEquals(SettleReasons.INTERRUPTED, strict?.settleReason)
        assertEquals(SettleReasons.COMPLETED, lenient?.settleReason)
    }

    // ---------------- 自由正计时（plannedSeconds = 0）----------------

    @Test
    fun free_mode_locked_beyond_cap_is_completed_at_cap() {
        // 自由计时没有终点：熄屏最多计入 90 分钟，否则锁屏一夜会记成十几个小时
        val leave = t0 + 10 * min
        val d = SessionRecovery.decide(
            session(plannedSeconds = 0L, leftAt = leave, leftBy = LeftBy.SCREEN_OFF),
            nowMillis = leave + 91 * min,
        )
        assertNotNull(d)
        assertEquals(SettleReasons.COMPLETED, d.settleReason)
        assertEquals(leave + FocusTimer.FREE_MODE_LOCKED_MAX_MS, d.endedAtMillis)
    }

    @Test
    fun free_mode_locked_within_cap_is_interrupted_at_leave_time() {
        val leave = t0 + 10 * min
        val d = SessionRecovery.decide(
            session(plannedSeconds = 0L, leftAt = leave, leftBy = LeftBy.SCREEN_OFF),
            nowMillis = leave + 30 * min,
        )
        assertNotNull(d)
        assertEquals(SettleReasons.INTERRUPTED, d.settleReason)
        assertEquals(leave, d.endedAtMillis)
    }

    @Test
    fun free_mode_switch_away_is_interrupted_at_leave_time() {
        val leave = t0 + 10 * min
        val d = SessionRecovery.decide(
            session(plannedSeconds = 0L, leftAt = leave, leftBy = LeftBy.APP_SWITCH),
            nowMillis = t0 + 120 * min,
        )
        assertNotNull(d)
        assertEquals(SettleReasons.INTERRUPTED, d.settleReason)
        assertEquals(leave, d.endedAtMillis)
    }

    // ---------------- 门槛与旧格式 ----------------

    @Test
    fun too_short_session_is_discarded() {
        // 既有门槛：不足 60 秒不补录（刚点开始就退出不产生碎片记录）
        val d = SessionRecovery.decide(
            session(leftAt = t0 + 10_000L, leftBy = LeftBy.SCREEN_OFF),
            nowMillis = t0 + 59_000L,
        )
        assertNull(d)
    }

    @Test
    fun just_at_threshold_is_recovered() {
        val leave = t0 + 30_000L
        val d = SessionRecovery.decide(
            session(leftAt = leave, leftBy = LeftBy.SCREEN_OFF),
            nowMillis = t0 + 60_000L,
        )
        assertNotNull(d, "恰好 60 秒应当补录")
        assertEquals(SettleReasons.INTERRUPTED, d.settleReason)
        assertEquals(leave, d.endedAtMillis)
    }

    @Test
    fun legacy_payload_without_leave_info_past_end_is_completed() {
        // 旧格式不知道离开方式：已过计划终点仍按完成（改动前的行为，保持兼容）
        val d = SessionRecovery.decide(
            session(leftAt = null, leftBy = LeftBy.UNKNOWN),
            nowMillis = t0 + 30 * min,
        )
        assertNotNull(d)
        assertEquals(SettleReasons.COMPLETED, d.settleReason)
        assertEquals(t0 + planned25Ms, d.endedAtMillis)
    }

    @Test
    fun legacy_payload_without_leave_info_before_end_is_interrupted_at_now() {
        val now = t0 + 10 * min
        val d = SessionRecovery.decide(
            session(leftAt = null, leftBy = LeftBy.UNKNOWN),
            nowMillis = now,
        )
        assertNotNull(d)
        assertEquals(SettleReasons.INTERRUPTED, d.settleReason)
        // 不知道何时离开，只能退化成"计到重开时刻"——这是改动前的行为
        assertEquals(now, d.endedAtMillis)
    }

    @Test
    fun unknown_leave_with_timestamp_is_treated_like_switch_away() {
        // 有离开时刻但方式未知：走向保守分支（不白送时长）
        val leave = t0 + 5 * min
        val d = SessionRecovery.decide(
            session(leftAt = leave, leftBy = LeftBy.UNKNOWN),
            nowMillis = t0 + 30 * min,
        )
        assertNotNull(d)
        assertEquals(SettleReasons.INTERRUPTED, d.settleReason)
        assertEquals(leave, d.endedAtMillis)
    }
}
