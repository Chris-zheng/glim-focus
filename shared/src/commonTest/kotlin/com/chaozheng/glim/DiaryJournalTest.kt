package com.chaozheng.glim

import com.chaozheng.glim.design.diaryShowsPhoto
import com.chaozheng.glim.design.diaryStampLabels
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 日记页的两条纯判定（D2）。
 *
 * 日记是用户攒了几十天的东西，一条脏数据不能让整页崩 —— 下面一半的用例在验这个。
 */
class DiaryJournalTest {

    @Test
    fun 中文邮戳是月与两位日() {
        assertEquals("10 月" to "09", diaryStampLabels("2026-10-09", chinese = true))
        assertEquals("1 月" to "01", diaryStampLabels("2026-01-01", chinese = true))
    }

    @Test
    fun 英文邮戳是三字母月份() {
        assertEquals("OCT" to "09", diaryStampLabels("2026-10-09", chinese = false))
        assertEquals("DEC" to "31", diaryStampLabels("2026-12-31", chinese = false))
    }

    @Test
    fun 日期补零对齐() {
        // 邮戳是圆的，个位数日期不补零会在视觉上偏left
        assertEquals("05", diaryStampLabels("2026-03-05", chinese = true).second)
    }

    @Test
    fun 认不出的日期原样返回而不是崩() {
        assertEquals("yesterday" to "", diaryStampLabels("yesterday", chinese = true))
        assertEquals("" to "", diaryStampLabels("", chinese = false))
        assertEquals("2026-10" to "", diaryStampLabels("2026-10", chinese = true))
    }

    @Test
    fun 越界的月日按脏数据处理() {
        assertEquals("2026-13-01" to "", diaryStampLabels("2026-13-01", chinese = true))
        assertEquals("2026-10-40" to "", diaryStampLabels("2026-10-40", chinese = false))
    }

    @Test
    fun 最新那条一定贴照片() {
        // 打开日记页第一眼要有东西看
        assertTrue(diaryShowsPhoto(0))
    }

    @Test
    fun 之后每五条一张() {
        assertFalse(diaryShowsPhoto(1))
        assertFalse(diaryShowsPhoto(4))
        assertTrue(diaryShowsPhoto(5))
        assertFalse(diaryShowsPhoto(6))
        assertTrue(diaryShowsPhoto(10))
    }

    @Test
    fun 照片不会多到变成图册() {
        // 100 条日记里最多 21 张照片 —— "偶尔"的定义
        val photos = (0 until 100).count { diaryShowsPhoto(it) }
        assertTrue(photos in 15..25, "100 条里贴了 $photos 张，太多或太少")
    }
}
