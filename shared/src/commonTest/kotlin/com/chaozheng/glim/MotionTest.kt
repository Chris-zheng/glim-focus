package com.chaozheng.glim

import com.chaozheng.glim.design.GlimEnter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 进场错开（D5）。
 *
 * 这条规则只有一个真正的风险：长列表里越靠后等得越久。
 * 日记攒上几十条之后，第 40 条如果按 index×30ms 算要等 1.2 秒 ——
 * 用户滑到那儿看到的是一片空白慢慢长出来，会被读成卡顿而不是动效。
 */
class MotionTest {

    @Test
    fun 前几项依次错开() {
        assertEquals(0L, GlimEnter.delayMsFor(0))
        assertEquals(30L, GlimEnter.delayMsFor(1))
        assertEquals(90L, GlimEnter.delayMsFor(3))
    }

    @Test
    fun 错开有上限不会越往后等越久() {
        val cap = GlimEnter.delayMsFor(GlimEnter.MaxStaggerItems)
        assertEquals(cap, GlimEnter.delayMsFor(40))
        assertEquals(cap, GlimEnter.delayMsFor(400))
    }

    @Test
    fun 最长等待不超过四分之一秒() {
        // 超过这个数，"出现"就会被感知成"等待"
        assertTrue(GlimEnter.delayMsFor(Int.MAX_VALUE) <= 250L)
    }

    @Test
    fun 负序号按第一项处理() {
        // 列表 index 理论上不会为负，但别让一个脏值把元素永远卡在不可见
        assertEquals(0L, GlimEnter.delayMsFor(-3))
    }

    @Test
    fun 单项时长短到读不出等待() {
        assertTrue(GlimEnter.DurationMs in 80..150)
    }

    @Test
    fun 下沉距离克制() {
        // 8dp 刚好能看见；再多就像在"掉"而不是"放下"
        assertTrue(GlimEnter.DropDp in 4f..12f)
    }
}
