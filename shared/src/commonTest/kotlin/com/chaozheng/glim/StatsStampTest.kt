package com.chaozheng.glim

import com.chaozheng.glim.design.pawStampAlpha
import com.chaozheng.glim.design.pawStampLevel
import com.chaozheng.glim.design.stampGridDays
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 印章格（D3）：把 GitHub 式的方格热力图换成「每天一枚爪印」。
 *
 * 同一份数据换一个符号，含义从"产出考核"变成"它来过" —— 但分档与排布得对，
 * 否则一眼看不出哪天陪得久。
 */
class StatsStampTest {

    @Test
    fun 没来过的那天是零档() {
        assertEquals(0, pawStampLevel(0))
        assertEquals(0, pawStampLevel(-5)) // 脏数据按没来过算，不能跑出负档
    }

    @Test
    fun 分档随时长单调不降() {
        val minutes = listOf(0, 1, 29, 30, 59, 60, 119, 120, 600)
        val levels = minutes.map { pawStampLevel(it) }
        levels.zipWithNext().forEach { (a, b) -> assertTrue(b >= a, "分档倒退了：$levels") }
        assertEquals(4, pawStampLevel(600))
    }

    @Test
    fun 五档各不相同且逐档加深() {
        val alphas = (0..4).map { pawStampAlpha(it) }
        assertEquals(5, alphas.toSet().size)
        alphas.zipWithNext().forEach { (a, b) -> assertTrue(b > a, "浓度没有逐档加深：$alphas") }
    }

    @Test
    fun 空着的那天仍留一个淡印而不是消失() {
        // 整块空白会让人以为是渲染坏了；留一个极淡的印才是"这天空着"
        assertTrue(pawStampAlpha(0) > 0f)
        assertTrue(pawStampAlpha(0) < 0.2f)
    }

    @Test
    fun 一行七天且最后一格是今天() {
        val grid = stampGridDays(todayEpochDay = 20_000L, days = 35)
        assertEquals(5, grid.size)
        grid.forEach { assertEquals(7, it.size) }
        assertEquals(20_000L, grid.last().last())
        assertEquals(20_000L - 34, grid.first().first())
    }

    @Test
    fun 日期连续不跳天() {
        val flat = stampGridDays(20_000L, 35).flatten()
        flat.zipWithNext().forEach { (a, b) -> assertEquals(a + 1, b) }
    }
}
