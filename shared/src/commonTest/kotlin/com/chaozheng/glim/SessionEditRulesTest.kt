package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.FREE_MODE_MIN_COMPLETE_SECONDS
import com.chaozheng.glim.domain.focus.SessionEditRules
import com.chaozheng.glim.domain.focus.SettleReasons
import com.chaozheng.glim.model.FocusSessionEntity
import kotlin.test.Test
import kotlin.test.assertEquals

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
        // 自由计时没有终点，不封顶
        assertEquals(7200L, SessionEditRules.sanitizedActualSeconds(plannedSeconds = 0, requestedSeconds = 7200))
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
