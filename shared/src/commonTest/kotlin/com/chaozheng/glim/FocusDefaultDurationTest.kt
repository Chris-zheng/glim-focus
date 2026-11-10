package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.FIRST_RUN_PLANNED_SECONDS
import com.chaozheng.glim.domain.focus.SELECTABLE_DURATION_MINUTES
import com.chaozheng.glim.domain.focus.defaultPlannedSeconds
import com.chaozheng.glim.domain.focus.durationOptionMinutes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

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

    @Test
    fun `档位表里一定有当前生效的时长_否则屏幕上没有一个被选中`() {
        // FocusDurations.kt 开头记着这个坑：生效的时长不在档位表里，
        // 五个胶囊一个都不亮，用户看不到真正会用的数字，点开始却按它走表。
        // 三条真实路径都会落到这里 —— 首轮（5 分钟）、跳过引导又没专注过（也是 5 分钟）、
        // 老版本留下的 30 分钟。
        for (seconds in listOf(FIRST_RUN_PLANNED_SECONDS, 30L * 60, 25L * 60, 90L * 60)) {
            assertTrue(
                seconds / 60 in durationOptionMinutes(seconds),
                "$seconds 秒不在档位表 ${durationOptionMinutes(seconds)} 里",
            )
        }
    }

    @Test
    fun `首轮的 5 分钟补在最前面_常规五档一个不少`() {
        val options = durationOptionMinutes(FIRST_RUN_PLANNED_SECONDS)
        assertEquals(listOf(5L) + SELECTABLE_DURATION_MINUTES, options)
    }

    @Test
    fun `老版本的 30 分钟补在 25 和 45 之间_不是甩到末尾`() {
        // 顺序乱了用户得满列表找，而档位行是横向滚动的，补在末尾等于看不见
        assertEquals(listOf(15L, 25L, 30L, 45L, 60L, 90L), durationOptionMinutes(30L * 60))
    }

    @Test
    fun `当前值本来就在五档里就不补_不出现重复胶囊`() {
        assertEquals(SELECTABLE_DURATION_MINUTES, durationOptionMinutes(25L * 60))
    }

    @Test
    fun `自由计时与脏数据不补档_它们标不出一个诚实的数字`() {
        // 自由计时在设置页有自己的"自由"胶囊
        assertEquals(SELECTABLE_DURATION_MINUTES, durationOptionMinutes(0L))
        assertEquals(SELECTABLE_DURATION_MINUTES, durationOptionMinutes(-60L))
        // 非整分钟：补出来的胶囊写不出一个对得上的数字
        assertEquals(SELECTABLE_DURATION_MINUTES, durationOptionMinutes(90L))
    }

    @Test
    fun `默认时长在任何入口下都是可选中的`() {
        // defaultPlannedSeconds 的每条分支都要能在设置页上被看见
        val cases = listOf(
            defaultPlannedSeconds(true, null, null, null),            // 首轮
            defaultPlannedSeconds(false, null, null, null),           // 跳过引导、没专注过
            defaultPlannedSeconds(false, null, null, 30L * 60),       // 老版本的 30 分钟
            defaultPlannedSeconds(false, null, 25L * 60, null),       // prefs 记着 25
        )
        for (planned in cases) {
            assertTrue(
                planned / 60 in durationOptionMinutes(planned),
                "默认时长 ${planned / 60} 分钟不在档位表 ${durationOptionMinutes(planned)} 里",
            )
        }
    }
}
