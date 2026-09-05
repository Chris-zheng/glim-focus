package com.chaozheng.glim

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * 分天口径：SQL 与 Kotlin 必须落在同一天。
 *
 * 实测 bug（UTC+8）：SQL 用 `endedAt / 86400000` 得到 UTC 天号，
 * 而调用方用 startOfTodayMillis()/DAY 得到本地天号，两者差 1。
 * 后果不止 streak 显示为 0 —— 「韵律」(streak≥7) 与
 * 「时间守望者」(streak≥30) 两款皮肤在 UTC 以东时区可能永远无法解锁。
 *
 * 这里用纯算术复现该口径，不依赖系统时区，因此在任何 CI 环境下结果稳定。
 */
class DayBucketTest {

    private val DAY = 86_400_000L

    /** 与 dayBucketShiftMillis() 同一算法 */
    private fun shiftOf(startOfTodayMillis: Long) = startOfTodayMillis % DAY

    /** 与 DAO 中 `(endedAt - :dayShiftMs) / 86400000` 同一算法 */
    private fun bucket(endedAt: Long, shift: Long) = (endedAt - shift) / DAY

    @Test
    fun same_day_in_east_timezone() {
        // UTC+8：本地 2026-09-05 00:00 == UTC 2026-09-04 16:00
        val startOfToday = 1_788_537_600_000L
        val endedAt = 1_788_602_537_441L // 当天本地 18:02
        assertEquals(startOfToday / DAY, bucket(endedAt, shiftOf(startOfToday)))
    }

    @Test
    fun utc_timezone_is_unaffected() {
        // 偏移为 0 时行为与原实现一致
        val startOfToday = 20_700L * DAY
        val endedAt = startOfToday + 18 * 3_600_000L
        assertEquals(0L, shiftOf(startOfToday))
        assertEquals(startOfToday / DAY, bucket(endedAt, shiftOf(startOfToday)))
    }

    @Test
    fun previous_day_stays_previous() {
        val startOfToday = 1_788_537_600_000L
        val shift = shiftOf(startOfToday)
        val yesterdayEvening = startOfToday - 2 * 3_600_000L // 昨天 22:00 本地
        assertEquals(startOfToday / DAY - 1, bucket(yesterdayEvening, shift))
    }

    @Test
    fun just_after_local_midnight_counts_as_today() {
        // 最容易出错的边界：本地刚过零点
        val startOfToday = 1_788_537_600_000L
        val shift = shiftOf(startOfToday)
        assertEquals(startOfToday / DAY, bucket(startOfToday + 60_000L, shift))
    }
}
