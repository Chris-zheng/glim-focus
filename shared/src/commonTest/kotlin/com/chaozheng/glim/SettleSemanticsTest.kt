package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.FREE_MODE_MIN_COMPLETE_SECONDS
import com.chaozheng.glim.domain.focus.SettleReasons
import com.chaozheng.glim.domain.focus.SettleRules
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 结算语义：三个 settleReason 各自的含义，重点是「提前结束既不是完成、也不是中断」。
 *
 * 这组断言的来历：5 秒长按主动结束此前把 settleReason 写成 `completed`，
 * 靠 DAO 里「实际时长 ≥ 计划时长」这个附加条件才没被误算成完成 —— 而
 * `BeatEngine.completedSeconds()` 只判断字符串，于是把提前结束的时长算进了里程碑进度。
 * 拆出 `ended_early` 之后，这条语义才第一次可以被单独断言。
 */
class SettleSemanticsTest {

    @Test
    fun `长按提前结束：既不是完成，也不是中断`() {
        val reason = SettleReasons.ENDED_EARLY
        // 实测现场：计划 900s，长按结束在 93s
        assertFalse(SettleRules.isCompleted(reason, actualSeconds = 93, plannedSeconds = 900))
        assertFalse(SettleRules.isInterrupted(reason))
        // 刚好卡在边界上也不算 —— 主动结束就是没走完流程
        assertFalse(SettleRules.isCompleted(reason, actualSeconds = 900, plannedSeconds = 900))
        assertFalse(SettleRules.isCompleted(reason, actualSeconds = 5000, plannedSeconds = 900))
    }

    @Test
    fun `倒计时跑到计划时长：算完成`() {
        assertTrue(SettleRules.isCompleted(SettleReasons.COMPLETED, actualSeconds = 900, plannedSeconds = 900))
        // 熄屏期间到点、回来补结算：endedAt 被 cappedEndedAt 截到计划终点，于是 actual == planned
        assertTrue(SettleRules.isCompleted(SettleReasons.COMPLETED, actualSeconds = 1500, plannedSeconds = 1500))
        // 差一秒不算
        assertFalse(SettleRules.isCompleted(SettleReasons.COMPLETED, actualSeconds = 899, plannedSeconds = 900))
    }

    @Test
    fun `自由正计时按最低时长门槛判完成`() {
        assertFalse(
            SettleRules.isCompleted(
                SettleReasons.COMPLETED,
                actualSeconds = FREE_MODE_MIN_COMPLETE_SECONDS - 1,
                plannedSeconds = 0,
            ),
        )
        assertTrue(
            SettleRules.isCompleted(
                SettleReasons.COMPLETED,
                actualSeconds = FREE_MODE_MIN_COMPLETE_SECONDS,
                plannedSeconds = 0,
            ),
        )
    }

    @Test
    fun `离开超时：算中断，且任何时长都不算完成`() {
        assertTrue(SettleRules.isInterrupted(SettleReasons.INTERRUPTED))
        assertFalse(SettleRules.isCompleted(SettleReasons.INTERRUPTED, actualSeconds = 900, plannedSeconds = 900))
        // 中断即使实际时长超过计划也不算完成 —— 它没走完流程
        assertFalse(SettleRules.isCompleted(SettleReasons.INTERRUPTED, actualSeconds = 1200, plannedSeconds = 900))
    }

    @Test
    fun `三个取值互不重叠；未知取值一律不算完成也不算中断`() {
        val all = listOf(SettleReasons.COMPLETED, SettleReasons.INTERRUPTED, SettleReasons.ENDED_EARLY)
        assertEquals(3, all.toSet().size, "三个结算原因必须是三个不同的字符串：$all")

        for (reason in all) {
            assertFalse(
                SettleRules.isCompleted(reason, 900, 900) && SettleRules.isInterrupted(reason),
                "$reason 不能同时是完成与中断",
            )
        }

        // 安全默认：写错或将来新增的取值既不算完成也不算中断（宁可少算，不可错算成长）
        for (unknown in listOf("", "completed ", "COMPLETED", "something_else")) {
            assertFalse(SettleRules.isCompleted(unknown, 900, 900), "未知取值不该算完成：$unknown")
            assertFalse(SettleRules.isInterrupted(unknown), "未知取值不该算中断：$unknown")
        }
    }
}
