package com.chaozheng.glim

import com.chaozheng.glim.domain.diary.DiaryGenerator
import com.chaozheng.glim.domain.diary.LetterGenerator
import com.chaozheng.glim.domain.diary.RecentPicker
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 文案的「不要太快重复」是可以量化的，所以就该钉住：
 * 这类退化（比如退回严格交替）不会让任何东西报错，只会让用户慢慢觉得腻，
 * 而那时候已经很难归因了。
 */
class CopyVarietyTest {

    private fun store() = RecentPicker.InMemory()

    @Test
    fun `记忆深度始终给随机留出余地`() {
        // 不能记太多，否则候选被掏空，退化成 LRU 死序列
        for (n in 1..20) {
            val k = RecentPicker.recentLimit(n)
            assertTrue(k >= 1, "池 $n 的记忆深度不能为 0")
            assertTrue(k <= 4, "池 $n 记得过久（$k）")
            if (n >= 3) assertTrue(n - k >= 2, "池 $n 排除 $k 条后只剩 ${n - k} 条候选")
        }
    }

    @Test
    fun `八条的池子里 连续二十次没有四次内重复`() {
        val pool = (0 until 8).map { "s$it" }
        val s = store()
        val rnd = Random(20260907)
        val seen = mutableListOf<String>()
        repeat(20) {
            seen += RecentPicker.pick(pool, "k", rnd, s)!!
        }
        for (i in seen.indices) {
            val window = seen.subList(maxOf(0, i - 3), i)
            assertTrue(seen[i] !in window, "第 $i 条 ${seen[i]} 在最近 3 条内重复了：$window")
        }
    }

    @Test
    fun `四条的池子不会退化成固定循环`() {
        // 这是旧实现的病：排除上一条后候选只剩一条，序列变成 A B A B。
        // 池子只有 2 时无法根治（数学上就没有第三种选择），
        // 但至少不能因为算法而变成完全可预测的节拍器 ——
        // 这里确认的是「池子小是文案问题，不是算法问题」：
        // 一旦扩到 4 条，交替立刻消失。
        val pool = listOf("A", "B", "C", "D")
        val s = store()
        val rnd = Random(7)
        val seq = (0 until 24).map { RecentPicker.pick(pool, "k", rnd, s)!! }
        val alternating = (2 until seq.size).all { seq[it] == seq[it - 2] }
        assertTrue(!alternating, "四条池子仍然表现为固定循环：$seq")
    }

    @Test
    fun `池子只有一条时不会崩 也不会返回空`() {
        val s = store()
        repeat(5) {
            assertEquals("only", RecentPicker.pick(listOf("only"), "k", Random(it), s))
        }
        assertEquals(null, RecentPicker.pick(emptyList<String>(), "k", Random(1), s))
    }

    @Test
    fun `补句拼接 中文不加空格 英文加`() {
        assertEquals("主句。补句。", DiaryGenerator.compose("主句。", "补句。", zh = true))
        assertEquals("Main. Coda.", DiaryGenerator.compose("Main.", "Coda.", zh = false))
        // 无补句时原样返回，长度分布里的「短」那一档
        assertEquals("主句。", DiaryGenerator.compose("主句。", null, zh = true))
        assertEquals("主句。", DiaryGenerator.compose("主句。", "  ", zh = true))
    }

    @Test
    fun `灯下信不会退化成一封只有招呼和落款的空信`() {
        // 每条事实都是概率出现的，全都没掷中时必须有兜底
        repeat(200) { seed ->
            val letter = LetterGenerator.generate(
                count = 3, maxSeconds = 40 * 60, absentDays = 2,
                catName = "Pepper", lang = "zh", random = Random(seed), store = store(),
            )
            assertTrue(letter.contains("你") || letter.contains("这周"), "第 $seed 封信没有正文：\n$letter")
            assertTrue(letter.trimEnd().endsWith("Pepper"), "第 $seed 封信落款丢了")
        }
    }

    @Test
    fun `灯下信的骨架不是每周都一样`() {
        // 顺序打乱 + 概率出现，200 周里应当出现多种结构
        val shapes = (0 until 200).map { seed ->
            LetterGenerator.generate(
                count = 4, maxSeconds = 45 * 60, absentDays = 1,
                catName = null, lang = "zh", random = Random(seed), store = store(),
            ).lines().filter { it.isNotBlank() }.size
        }.toSet()
        assertTrue(shapes.size >= 3, "信的段数只有 ${shapes.size} 种：$shapes")
    }
}
