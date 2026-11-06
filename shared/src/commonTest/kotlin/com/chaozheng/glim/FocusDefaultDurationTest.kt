package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.FIRST_RUN_PLANNED_SECONDS
import com.chaozheng.glim.domain.focus.defaultPlannedSeconds
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * 设置页默认时长。
 *
 * 这里真正要守住的是一条升级行为：`last_planned_seconds` 这个 prefs 键是 1.1 才加的，
 * 老用户升级后一律读到 null。曾经把 null 当成"没专注过"直接给 5 分钟 ——
 * 结果一个练了半年 25 分钟的人升级后，首页一键开始（跳过设置页）直接从 5:00 走表，
 * 他连那个数字都看不见。所以 null 的时候必须看库里的最后一条会话。
 */
class FocusDefaultDurationTest {

    private val twentyFive = 25L * 60
    private val fortyFive = 45L * 60

    @Test
    fun `首轮一律 5 分钟_不看 prefs 也不看历史会话`() {
        assertEquals(
            FIRST_RUN_PLANNED_SECONDS,
            defaultPlannedSeconds(
                firstRun = true,
                prefillSeconds = fortyFive,
                prefSeconds = twentyFive,
                lastSessionSeconds = twentyFive,
            ),
        )
    }

    @Test
    fun `D2 预填优先于 prefs 与历史会话`() {
        assertEquals(
            fortyFive,
            defaultPlannedSeconds(
                firstRun = false,
                prefillSeconds = fortyFive,
                prefSeconds = twentyFive,
                lastSessionSeconds = twentyFive,
            ),
        )
        // 自由计时（0）也是合法预填，不能被当成"没有预填"而退回默认值
        assertEquals(
            0L,
            defaultPlannedSeconds(
                firstRun = false,
                prefillSeconds = 0L,
                prefSeconds = twentyFive,
                lastSessionSeconds = twentyFive,
            ),
        )
    }

    @Test
    fun `prefs 有记录就用它`() {
        assertEquals(
            twentyFive,
            defaultPlannedSeconds(
                firstRun = false,
                prefillSeconds = null,
                prefSeconds = twentyFive,
                lastSessionSeconds = fortyFive,
            ),
        )
        // prefs 里记着自由计时
        assertEquals(
            0L,
            defaultPlannedSeconds(
                firstRun = false,
                prefillSeconds = null,
                prefSeconds = 0L,
                lastSessionSeconds = fortyFive,
            ),
        )
    }

    @Test
    fun `老用户升级_prefs 为空时用库里最后一条会话而不是 5 分钟`() {
        // 这条就是那个回归：prefs 为空 ≠ 没专注过
        assertEquals(
            twentyFive,
            defaultPlannedSeconds(
                firstRun = false,
                prefillSeconds = null,
                prefSeconds = null,
                lastSessionSeconds = twentyFive,
            ),
        )
    }

    @Test
    fun `真的没专注过才给 5 分钟`() {
        // prefs 空 + 一条会话都没有（例如跳过了引导）
        assertEquals(
            FIRST_RUN_PLANNED_SECONDS,
            defaultPlannedSeconds(
                firstRun = false,
                prefillSeconds = null,
                prefSeconds = null,
                lastSessionSeconds = null,
            ),
        )
    }

    @Test
    fun `prefs 里的脏数据被忽略_继续看历史会话`() {
        // 负数只可能来自写坏的 prefs；不能当成一个时长用
        assertEquals(
            twentyFive,
            defaultPlannedSeconds(
                firstRun = false,
                prefillSeconds = null,
                prefSeconds = -1L,
                lastSessionSeconds = twentyFive,
            ),
        )
        assertEquals(
            FIRST_RUN_PLANNED_SECONDS,
            defaultPlannedSeconds(
                firstRun = false,
                prefillSeconds = null,
                prefSeconds = -1L,
                lastSessionSeconds = -1L,
            ),
        )
    }
}
