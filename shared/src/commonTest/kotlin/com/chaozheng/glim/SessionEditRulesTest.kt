package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.FREE_MODE_MIN_COMPLETE_SECONDS
import com.chaozheng.glim.domain.focus.SessionEditRules
import com.chaozheng.glim.domain.focus.SettleReasons
import com.chaozheng.glim.model.FocusSessionEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SessionEditRulesTest {

    private fun session(
        id: String,
        startedAt: Long,
        planned: Long,
        actual: Long,
        reason: String = SettleReasons.COMPLETED,
        intent: String? = null,
        exp: Int = 1,
    ) = FocusSessionEntity(
        id = id,
        startedAt = startedAt,
        endedAt = startedAt + actual * 1000L,
        plannedSeconds = planned,
        actualSeconds = actual,
        intentId = intent,
        expEarned = exp,
        updatedAt = startedAt + actual * 1000L,
        settleReason = reason,
    )

    @Test
    fun `编辑时长被限制在 1 秒到计划终点之间`() {
        assertEquals(1L, SessionEditRules.sanitizedActualSeconds(plannedSeconds = 900, requestedSeconds = 0))
        assertEquals(900L, SessionEditRules.sanitizedActualSeconds(plannedSeconds = 900, requestedSeconds = 5000))
        assertEquals(300L, SessionEditRules.sanitizedActualSeconds(plannedSeconds = 900, requestedSeconds = 300))
        // 自由计时没有计划终点，但一次专注也不可能跑一天
        assertEquals(7200L, SessionEditRules.sanitizedActualSeconds(plannedSeconds = 0, requestedSeconds = 7200))
    }

    @Test
    fun `自由计时也有硬上限_一个手误不能把形态顶到最高`() {
        // 编辑框收 5 位数：99999 分钟。曾经不封顶，一次手误就跳过整条成长线与收集线，
        // 而睁眼与已解锁皮肤都不回退。
        assertEquals(
            SessionEditRules.MAX_SESSION_SECONDS,
            SessionEditRules.sanitizedActualSeconds(plannedSeconds = 0, requestedSeconds = 99999L * 60),
        )
        assertEquals(24L * 60 * 60, SessionEditRules.MAX_SESSION_SECONDS)
        // 上限之内照常原样采用
        assertEquals(
            SessionEditRules.MAX_SESSION_SECONDS,
            SessionEditRules.sanitizedActualSeconds(plannedSeconds = 0, requestedSeconds = SessionEditRules.MAX_SESSION_SECONDS),
        )
    }

    @Test
    fun `改短会让跑满的会话掉出完成_界面据此提前告知`() {
        val full = session("a", 1, planned = 1500, actual = 1500)
        // 只差一秒，整条就不再算完成 —— 减掉的是 25 分钟而不是那一秒
        assertTrue(SessionEditRules.losesCompletion(full, 1499L))
        assertFalse(SessionEditRules.losesCompletion(full, 1500L))
        // 本来就没跑满的会话无所谓"丢掉完成"
        val early = session("b", 2, planned = 1500, actual = 300, reason = SettleReasons.ENDED_EARLY)
        assertFalse(SessionEditRules.losesCompletion(early, 60L))
        // 自由计时：跌破 5 分钟门槛同样会掉出完成
        val free = session("c", 3, planned = 0, actual = FREE_MODE_MIN_COMPLETE_SECONDS)
        assertTrue(SessionEditRules.losesCompletion(free, FREE_MODE_MIN_COMPLETE_SECONDS - 60))
        assertFalse(SessionEditRules.losesCompletion(free, FREE_MODE_MIN_COMPLETE_SECONDS + 60))
    }

    @Test
    fun `重算只把跑满计划的会话算进完成分钟`() {
        val sessions = listOf(
            session("a", 1, planned = 900, actual = 900, exp = 15),          // 完成 15 分钟
            session("b", 2, planned = 1500, actual = 1500, exp = 25),        // 完成 25 分钟
            session("c", 3, planned = 900, actual = 300, reason = SettleReasons.ENDED_EARLY),
            session("d", 4, planned = 900, actual = 200, reason = SettleReasons.INTERRUPTED),
        )
        assertEquals(40L, SessionEditRules.completedMinutesOf(sessions))
        assertEquals(42L, SessionEditRules.expOf(sessions)) // 15+25+1+1（测试里 c/d 默认 exp=1）
    }

    @Test
    fun `自由计时按 5 分钟门槛算完成`() {
        val sessions = listOf(
            session("a", 1, planned = 0, actual = FREE_MODE_MIN_COMPLETE_SECONDS - 1),
            session("b", 2, planned = 0, actual = FREE_MODE_MIN_COMPLETE_SECONDS),
        )
        assertEquals(5L, SessionEditRules.completedMinutesOf(sessions))
    }

    @Test
    fun `上次意图取最近一条会话`() {
        val sessions = listOf(
            session("a", 100, 900, 900, intent = "study"),
            session("b", 200, 900, 900, intent = "coding"),
        )
        assertEquals("coding", SessionEditRules.latestIntentOf(sessions))
        assertEquals(null as String?, SessionEditRules.latestIntentOf(emptyList()))
    }
}
