package com.chaozheng.glim

import com.chaozheng.glim.domain.dayCountOf
import com.chaozheng.glim.domain.gapDaysOf
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * 天数锚点的纯判定。
 *
 * 这些数字会直接变成猫说的话（「第 3 天」「你走了一周」），
 * 算错一天不会崩，只会让它说谎 —— 所以边界都钉在这里。
 */
class DayAnchorsTest {

    @Test
    fun 首启当天是第一天() {
        assertEquals(1, dayCountOf(anchor = 100L, today = 100L))
    }

    @Test
    fun 第二天是第二天() {
        assertEquals(2, dayCountOf(anchor = 100L, today = 101L))
        assertEquals(8, dayCountOf(anchor = 100L, today = 107L))
    }

    @Test
    fun 没有锚点时按昨天装的算() {
        assertEquals(2, dayCountOf(anchor = null, today = 100L))
    }

    @Test
    fun 天数永不小于一() {
        // 用户把系统时间调回过去：宁可停在"第 1 天"，也不能出现"第 -3 天"
        assertEquals(1, dayCountOf(anchor = 100L, today = 96L))
    }

    @Test
    fun 上次来是今天则间隔为零() {
        assertEquals(0, gapDaysOf(lastSeen = 100L, today = 100L))
    }

    @Test
    fun 间隔按天数差算() {
        assertEquals(1, gapDaysOf(lastSeen = 100L, today = 101L))
        assertEquals(13, gapDaysOf(lastSeen = 100L, today = 113L))
    }

    @Test
    fun 没记录过视为刚来不触发想念() {
        assertEquals(0, gapDaysOf(lastSeen = null, today = 100L))
    }

    @Test
    fun 间隔不为负() {
        assertEquals(0, gapDaysOf(lastSeen = 100L, today = 98L))
    }
}
