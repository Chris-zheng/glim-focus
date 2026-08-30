package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.FocusTimer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * 计时器的宽容窗口。
 *
 * 局限（有意为之）：onForegrounded() 直接调用全局 nowMillis()，没有可注入的时钟，
 * 因此"离开 19 秒不结算 / 21 秒结算"这类时间分支无法在此覆盖。
 * 发布前不为可测性重构计时核心 —— 那是专注体验最敏感的一段代码。
 * v1.1 若引入 Clock 注入，应补齐这两个分支。
 */
class FocusTimerTest {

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
        assertFalse(timer.onForegrounded(), "未曾后台化不应判为离开")
    }

    @Test
    fun repeated_foregrounding_does_not_double_fire() {
        // 消费一次后台标记后应清空，避免同一次离开被判定两次
        val timer = FocusTimer(CoroutineScope(Dispatchers.Default))
        timer.onForegrounded()
        assertFalse(timer.onForegrounded())
    }
}
