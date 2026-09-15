package com.chaozheng.glim

import com.chaozheng.glim.domain.beat.Beat
import com.chaozheng.glim.domain.beat.BeatEngine
import com.chaozheng.glim.domain.beat.BeatIds
import com.chaozheng.glim.domain.beat.BeatInput
import com.chaozheng.glim.domain.beat.DAY_MS
import com.chaozheng.glim.domain.beat.DayPart
import com.chaozheng.glim.domain.beat.InMemoryBeatStore
import com.chaozheng.glim.domain.beat.SessionFact
import com.chaozheng.glim.domain.focus.SELECTABLE_DURATION_MINUTES
import com.chaozheng.glim.domain.focus.isCompletedSession
import com.chaozheng.glim.domain.focus.isSelectableDuration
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
 * - D2 的回声按实际时长；只复刻设置页选得到的时长
 * - D5 的"养大"只看猫咪档案的完成分钟
 * - D7 一次专注都没有时不承诺那封信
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
        completedMinutes: Long = 0L,
        dayStart: Long = 0L,
    ) = BeatInput(
        firstDay = firstDay,
        today = firstDay + day - 1,
        consumed = consumed,
        enabledIds = enabled,
        sessions = sessions,
        ownedSkinIds = owned,
        totalSeconds = totalSeconds,
        completedMinutes = completedMinutes,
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
        val someSession = listOf(fact(20, 30))
        assertEquals(BeatIds.D2_RESUME, BeatEngine.decide(input(day = 2, sessions = someSession))?.id)
        assertEquals(BeatIds.D3_FIRST, BeatEngine.decide(input(day = 3))?.id)
        assertEquals(BeatIds.D7_LETTER, BeatEngine.decide(input(day = 7, sessions = someSession))?.id)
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
        assertNull(BeatEngine.decide(input(day = 7, enabled = setOf(BeatIds.D2_RESUME), sessions = listOf(fact(20, 30)))))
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
        assertTrue(beat.last.canResume, "45 分钟是设置页里的一档，可以复刻")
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

    @Test
    fun d2_firstRunFiveMinutes_echoesButCannotResume() {
        // 回归：第 2 天的"上次"通常是首轮 5 分钟，而之后的设置页没有 5 分钟 ——
        // 预填它会出现"没有被选中、点开始却用它"的时长
        val beat = BeatEngine.decide(input(day = 2, sessions = listOf(fact(20, 5))))
        assertTrue(beat is Beat.ResumeLastBeat, "仍然显示回声")
        assertEquals(5L * 60L, beat.last.actualSeconds)
        assertFalse(beat.last.canResume, "5 分钟不在设置页选项里，不给一键复刻")
    }

    @Test
    fun d2_freeModeSession_cannotResumeButEchoesActualMinutes() {
        // 回归：自由计时的计划时长是 0，回声曾显示"坐满了 0 分钟"
        val free = fact(20, 0).copy(plannedSeconds = 0L, actualSeconds = 40L * 60L)
        val last = BeatEngine.resumeCandidate(listOf(free))
        assertNotNull(last)
        assertEquals(40L * 60L, last.actualSeconds, "回声说的是实际坐了 40 分钟")
        assertFalse(last.canResume, "自由计时没有可复刻的固定时长")
    }

    @Test
    fun d2_interruptedSession_keepsActualDurationForTheEcho() {
        // 回归：45 分钟的会话第 10 分钟被中断，回声曾说"坐满了 45 分钟"
        val interrupted = fact(20, 45, completed = false).copy(actualSeconds = 10L * 60L)
        val last = BeatEngine.resumeCandidate(listOf(interrupted))
        assertNotNull(last)
        assertEquals(10L * 60L, last.actualSeconds)
        assertTrue(last.canResume, "计划时长 45 分钟仍是可选的一档，复刻按原计划")
    }

    @Test
    fun selectableDurations_matchTheSetupScreen() {
        assertEquals(listOf(15L, 25L, 45L, 60L, 90L), SELECTABLE_DURATION_MINUTES)
        SELECTABLE_DURATION_MINUTES.forEach { assertTrue(isSelectableDuration(it * 60L), "$it 分钟应可选") }
        assertFalse(isSelectableDuration(5L * 60L), "首轮 5 分钟不在设置页里")
        assertFalse(isSelectableDuration(0L), "自由计时")
        assertFalse(isSelectableDuration(25L * 60L + 30L), "非整分钟")
    }

    // ---------------- 完成口径 ----------------

    @Test
    fun completedSession_requiresRunningTheFullPlan() {
        assertTrue(isCompletedSession("completed", 25L * 60L, 25L * 60L))
        assertFalse(
            isCompletedSession("completed", 25L * 60L, 10L * 60L),
            "5 秒长按提前结束也记为 completed，但没跑满不算完成",
        )
        assertFalse(isCompletedSession("interrupted", 25L * 60L, 25L * 60L))
    }

    @Test
    fun completedSession_freeModeUsesTheMinimumThreshold() {
        assertTrue(isCompletedSession("completed", 0L, 5L * 60L))
        assertFalse(isCompletedSession("completed", 0L, 5L * 60L - 1L))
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
        val target = BeatEngine.nextMilestone(totalSeconds = 0L, completedMinutes = 0L, ownedSkinIds = emptySet())
        assertNotNull(target)
        assertEquals(BeatEngine.UNLOCK_ADULT, target.unlockKey)
        assertEquals(90L * 60L, target.targetSeconds, "成猫门槛 90 完成分钟")
        assertEquals(90L * 60L, target.remainingSeconds)
        assertFalse(target.reached)
    }

    @Test
    fun d5_growingUp_usesCatProfileMinutesNotSessionReasons() {
        // 回归：D5 曾按会话的 settleReason 累加"完成秒数"，把长按提前结束也算进去，少报还差的分钟。
        // 现在只看猫咪档案里的 completedMinutes：会话记录里再多"completed"，档案说 60 就是 60。
        val earlyEnded = List(6) { fact(20, 45, completed = true).copy(actualSeconds = 20L * 60L) }
        val beat = BeatEngine.decide(
            input(day = 5, sessions = earlyEnded, totalSeconds = 120L * 60L, completedMinutes = 60L),
        )
        assertTrue(beat is Beat.MilestoneBeat)
        assertEquals(BeatEngine.UNLOCK_ADULT, beat.target.unlockKey)
        assertEquals(30L * 60L, beat.target.remainingSeconds, "90 − 60 = 还差 30 分钟")
    }

    @Test
    fun d5_justBelowTheTarget_showsOneMinuteLeft() {
        val target = BeatEngine.nextMilestone(
            totalSeconds = 3L * 3600L - 60L,
            completedMinutes = 90L,      // 已成年，皮肤线开启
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
            completedMinutes = 90L,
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
                completedMinutes = 500L,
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
            completedMinutes = 90L,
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
    fun d7_withAnySession_isShown() {
        val beat = BeatEngine.decide(input(day = 7, sessions = listOf(fact(20, 25))))
        assertNotNull(beat, "有专注就有信可写：第七天照常出现")
        assertEquals(BeatIds.D7_LETTER, beat.id)
    }

    @Test
    fun d7_withoutAnySession_doesNotPromiseALetter() {
        // 回归：D7 曾在一次专注都没有时也显示"它给你写了第一封信"，而信只在有记录时才会写 ——
        // 点「去看看」进日记是空的
        assertNull(BeatEngine.decide(input(day = 7)))
    }

    @Test
    fun d7_stillFallsBackWhenAlreadyConsumed() {
        assertNull(
            BeatEngine.decide(input(day = 7, consumed = setOf(BeatIds.D7_LETTER), sessions = listOf(fact(20, 25)))),
        )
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
