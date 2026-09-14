package com.chaozheng.glim

import com.chaozheng.glim.domain.beat.Beat
import com.chaozheng.glim.domain.beat.BeatEngine
import com.chaozheng.glim.domain.beat.BeatIds
import com.chaozheng.glim.domain.beat.BeatInput
import com.chaozheng.glim.domain.beat.DAY_MS
import com.chaozheng.glim.domain.beat.DayPart
import com.chaozheng.glim.domain.beat.InMemoryBeatStore
import com.chaozheng.glim.domain.beat.SessionFact
import com.chaozheng.glim.model.SkinIds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 每日节拍引擎的单测。
 *
 * 这些断言之所以写得动，是因为引擎是纯函数：时间、已消费状态、历史会话
 * 全部当参数传进去，没有一个分支依赖真机时钟或 prefs。
 *
 * 覆盖重点（对应发布前最该确认的几件事）：
 * - 天数与"一天只有一个"
 * - 已消费 / 开关关闭 → 回退（返回 null，由主页交给 tips）
 * - D7 的预约不依赖任何历史数据
 * - D5 的三个边界：无历史、恰好达标、超出
 * - D4 的两道闸门：样本不足、分布过于平均
 */
class BeatEngineTest {

    private val firstDay = 100L

    private companion object {
        val ALL_BEATS = setOf(
            BeatIds.D2_RESUME,
            BeatIds.D3_FIRST,
            BeatIds.D4_INSIGHT,
            BeatIds.D5_MILESTONE,
            BeatIds.D6_DAY,
            BeatIds.D7_LETTER,
        )
    }

    private fun fact(
        hour: Int,
        minutes: Long,
        intent: String? = "study",
        completed: Boolean = true,
        startedAt: Long = 1_700_000_000_000L,
    ) = SessionFact(
        startedAt = startedAt,
        hourOfDay = hour,
        plannedSeconds = minutes * 60L,
        actualSeconds = minutes * 60L,
        intentId = intent,
        completed = completed,
    )

    private fun input(
        day: Long,
        enabled: Set<String> = ALL_BEATS,
        consumed: Set<String> = emptySet(),
        sessions: List<SessionFact> = emptyList(),
        owned: Set<String> = emptySet(),
        totalSeconds: Long = 0L,
        dayStart: Long = 0L,
    ) = BeatInput(
        firstDay = firstDay,
        today = firstDay + day - 1,
        consumed = consumed,
        enabledIds = enabled,
        sessions = sessions,
        ownedSkinIds = owned,
        totalSeconds = totalSeconds,
        dayStart = dayStart,
        dayEndExclusive = dayStart + DAY_MS,
    )

    // ---------------- 天数与"一天只有一个" ----------------

    @Test
    fun dayNumber_countsFromFirstUse() {
        assertEquals(1L, BeatEngine.dayNumber(firstDay, firstDay))
        assertEquals(2L, BeatEngine.dayNumber(firstDay, firstDay + 1))
        assertEquals(7L, BeatEngine.dayNumber(firstDay, firstDay + 6))
        assertEquals(8L, BeatEngine.dayNumber(firstDay, firstDay + 7))
    }

    @Test
    fun beatId_mapsDaysTwoToSevenOnly() {
        assertNull(BeatEngine.beatIdForDay(1), "D1 是既有的首轮体验，不该有节拍")
        assertEquals(BeatIds.D2_RESUME, BeatEngine.beatIdForDay(2))
        assertEquals(BeatIds.D7_LETTER, BeatEngine.beatIdForDay(7))
        assertNull(BeatEngine.beatIdForDay(8), "第 8 天起交回 tips 轮换")
    }

    @Test
    fun oneBeatPerDay_theReturnedBeatBelongsToThatDay() {
        assertEquals(
            BeatIds.D2_RESUME,
            BeatEngine.decide(input(day = 2, sessions = listOf(fact(20, 30))))?.id,
        )
        assertEquals(BeatIds.D3_FIRST, BeatEngine.decide(input(day = 3))?.id)
        assertEquals(BeatIds.D7_LETTER, BeatEngine.decide(input(day = 7))?.id)
        assertNull(BeatEngine.decide(input(day = 1)))
        assertNull(BeatEngine.decide(input(day = 8)))
    }

    // ---------------- 回退路径 ----------------

    @Test
    fun consumedBeat_fallsBackToTips() {
        assertNull(
            BeatEngine.decide(input(day = 3, consumed = setOf(BeatIds.D3_FIRST))),
            "已消费的节拍不能再出现，应回退到 tips",
        )
    }

    @Test
    fun disabledFlag_fallsBackToTips() {
        assertNull(BeatEngine.decide(input(day = 3, enabled = emptySet())))
        assertNull(BeatEngine.decide(input(day = 7, enabled = setOf(BeatIds.D2_RESUME))))
    }

    @Test
    fun beatWithoutUsableData_fallsBackInsteadOfShowingEmptyContent() {
        // D2 需要一次真实发生过的上次专注
        assertNull(BeatEngine.decide(input(day = 2)))
        // D2：只有一次 30 秒的尝试，不足一分钟不算"上次"
        assertNull(BeatEngine.decide(input(day = 2, sessions = listOf(fact(20, 0).copy(actualSeconds = 30)))))
        // D6：今天没有会话
        assertNull(BeatEngine.decide(input(day = 6)))
        // D4：样本不足
        assertNull(BeatEngine.decide(input(day = 4, sessions = List(4) { fact(20, 30) })))
    }

    // ---------------- D2 ----------------

    @Test
    fun d2_resumeCarriesIntentAndPlannedDuration() {
        val sessions = listOf(
            fact(9, 25, intent = "reading", startedAt = 1_000L),
            fact(20, 45, intent = "deep_work", startedAt = 9_000L),
        )
        val beat = BeatEngine.decide(input(day = 2, sessions = sessions))
        assertTrue(beat is Beat.ResumeLastBeat)
        assertEquals("deep_work", beat.last.intentId)
        assertEquals(45L * 60L, beat.last.plannedSeconds, "一键复刻要带上原来的时长")
    }

    @Test
    fun d2_skipsTooShortAttemptsWhenLookingForTheLastSession() {
        val sessions = listOf(
            fact(9, 30, intent = "study", startedAt = 1_000L),
            fact(21, 0, intent = "study", startedAt = 9_000L).copy(actualSeconds = 20L),
        )
        val last = BeatEngine.resumeCandidate(sessions)
        assertNotNull(last)
        assertEquals(30L * 60L, last.plannedSeconds, "应回退到那一次真正的专注")
    }

    // ---------------- D3 ----------------

    @Test
    fun d3_firstHourProgress() {
        val below = BeatEngine.decide(input(day = 3, totalSeconds = 59L * 60L))
        assertTrue(below is Beat.FirstSmallThing)
        assertFalse(below.reachedFirstHour)
        assertEquals(1L, below.minutesToFirstHour)

        val reached = BeatEngine.decide(input(day = 3, totalSeconds = 60L * 60L))
        assertTrue(reached is Beat.FirstSmallThing)
        assertTrue(reached.reachedFirstHour)
        assertEquals(0L, reached.minutesToFirstHour)
    }

    // ---------------- D4 ----------------

    @Test
    fun partOf_boundaries() {
        assertEquals(DayPart.NIGHT, BeatEngine.partOf(0))
        assertEquals(DayPart.NIGHT, BeatEngine.partOf(4))
        assertEquals(DayPart.MORNING, BeatEngine.partOf(5))
        assertEquals(DayPart.MORNING, BeatEngine.partOf(11))
        assertEquals(DayPart.AFTERNOON, BeatEngine.partOf(12))
        assertEquals(DayPart.AFTERNOON, BeatEngine.partOf(17))
        assertEquals(DayPart.EVENING, BeatEngine.partOf(18))
        assertEquals(DayPart.EVENING, BeatEngine.partOf(23))
    }

    @Test
    fun d4_insightPicksTheDominantPart() {
        val sessions = List(5) { fact(20, 30) }
        val insight = BeatEngine.pickInsight(sessions)
        assertNotNull(insight)
        assertEquals(DayPart.EVENING, insight.part)
        assertEquals(150L, insight.minutes)
        assertEquals(5, insight.sessions)
    }

    @Test
    fun d4_noInsightWhenSampleTooSmall() {
        assertNull(BeatEngine.pickInsight(List(4) { fact(20, 30) }), "4 次推不出规律")
    }

    @Test
    fun d4_noInsightWhenDistributionIsFlat() {
        // 早/午/晚各 2 次，最大占比 1/3 < 40% —— 说"你更喜欢晚上"就是把噪声说成规律
        val sessions = List(2) { fact(8, 30) } + List(2) { fact(14, 30) } + List(2) { fact(20, 30) }
        assertNull(BeatEngine.pickInsight(sessions))
    }

    @Test
    fun d4_ignoresSessionsShorterThanOneMinute() {
        val sessions = List(5) { fact(9, 0).copy(actualSeconds = 20L) }
        assertNull(BeatEngine.pickInsight(sessions))
    }

    // ---------------- D5 ----------------

    @Test
    fun d5_noHistory_pointsAtGrowingUpFirst() {
        val target = BeatEngine.nextMilestone(totalSeconds = 0L, completedSeconds = 0L, ownedSkinIds = emptySet())
        assertNotNull(target)
        assertEquals(BeatEngine.UNLOCK_ADULT, target.unlockKey)
        assertEquals(90L * 60L, target.targetSeconds, "成猫门槛 90 完成分钟")
        assertEquals(90L * 60L, target.remainingSeconds)
        assertFalse(target.reached)
    }

    @Test
    fun d5_justBelowTheTarget_showsOneMinuteLeft() {
        val target = BeatEngine.nextMilestone(
            totalSeconds = 3L * 3600L - 60L,
            completedSeconds = 90L * 60L,      // 已成年，皮肤线开启
            ownedSkinIds = emptySet(),
        )
        assertNotNull(target)
        assertEquals(SkinIds.ORANGE, target.skinId)
        assertEquals(60L, target.remainingSeconds)
        assertFalse(target.reached)
    }

    @Test
    fun d5_exactlyAtTheTarget_isReachedAndMovesOn() {
        val target = BeatEngine.nextMilestone(
            totalSeconds = 3L * 3600L,
            completedSeconds = 90L * 60L,
            ownedSkinIds = emptySet(),
        )
        assertNotNull(target)
        assertEquals(SkinIds.AMERICAN_SHORTHAIR, target.skinId, "3h 已达标，下一个目标是 10h")
        assertEquals(10L * 3600L - 3L * 3600L, target.remainingSeconds)
    }

    @Test
    fun d5_beyondEveryTarget_returnsNull() {
        assertNull(
            BeatEngine.nextMilestone(
                totalSeconds = 500L * 3600L,
                completedSeconds = 500L * 60L,
                ownedSkinIds = setOf(
                    SkinIds.ORANGE, SkinIds.AMERICAN_SHORTHAIR, SkinIds.CHINCHILLA,
                    SkinIds.DEEP_SEA, SkinIds.ANGEL,
                ),
            ),
            "全部到手就没有下一个目标，交回 tips",
        )
    }

    @Test
    fun d5_ignoresAlreadyOwnedTargets() {
        val target = BeatEngine.nextMilestone(
            totalSeconds = 3L * 3600L,
            completedSeconds = 90L * 60L,
            ownedSkinIds = setOf(SkinIds.ORANGE, SkinIds.AMERICAN_SHORTHAIR),
        )
        assertNotNull(target)
        assertEquals(SkinIds.CHINCHILLA, target.skinId)
    }

    // ---------------- D6 ----------------

    @Test
    fun d6_timelineKeepsOnlyTodayAndSortsByStart() {
        val dayStart = 1_000_000L
        val sessions = listOf(
            fact(20, 30, startedAt = dayStart + 7_200_000L),
            fact(9, 25, startedAt = dayStart + 1_800_000L),
            fact(23, 45, startedAt = dayStart - 1L),                 // 昨天
            fact(8, 15, startedAt = dayStart + DAY_MS),               // 明天
        )
        val beat = BeatEngine.decide(input(day = 6, sessions = sessions, dayStart = dayStart))
        assertTrue(beat is Beat.CatDayBeat)
        assertEquals(2, beat.entries.size)
        assertEquals(25L, beat.entries.first().minutes, "按开始时刻升序，最早的在前面")
        assertEquals(55L, beat.totalMinutes)
    }

    // ---------------- D7 ----------------

    @Test
    fun d7_needsNoHistoryBecauseItIsAnAppointment() {
        val beat = BeatEngine.decide(input(day = 7))
        assertNotNull(beat, "D7 是预约：哪怕这一周什么都没做，它也照常出现")
        assertEquals(BeatIds.D7_LETTER, beat.id)
    }

    @Test
    fun d7_stillFallsBackWhenAlreadyConsumed() {
        assertNull(BeatEngine.decide(input(day = 7, consumed = setOf(BeatIds.D7_LETTER))))
    }

    // ---------------- 状态存储 ----------------

    @Test
    fun beatStore_remembersConsumedIdsInPrefsFormat() {
        val store = InMemoryBeatStore()
        assertNull(store.firstDay())
        store.setFirstDay(42L)
        assertEquals(42L, store.firstDay())

        assertTrue(store.consumed().isEmpty())
        store.markConsumed(BeatIds.D2_RESUME)
        store.markConsumed(BeatIds.D5_MILESTONE)
        assertEquals(setOf(BeatIds.D2_RESUME, BeatIds.D5_MILESTONE), store.consumed())
    }
}
