package com.chaozheng.glim

import com.chaozheng.glim.domain.diary.DiaryGenerator
import com.chaozheng.glim.domain.diary.DiaryTemplates
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * 遍历每一条模板，确认填完槽位后不留花括号。
 *
 * 值得这么钉：漏填槽位不会崩、不会报错，只会把 "while you did {intent}"
 * 原样写进数据库、显示在「它记得」窗口里 —— 而日记一旦生成就落库，
 * 用户翻回去看到的永远是那句坏文案，改了代码也修不回来。
 */
class DiaryFillTest {

    private val started = 1_757_000_000_000L   // 任意固定时刻，避开随机
    private val ended = started + 25 * 60 * 1000L

    @Test
    fun `所有模板填完槽位后不留花括号`() {
        val leftovers = mutableListOf<String>()
        for (lang in listOf("zh", "en")) {
            for (category in DiaryTemplates.categories(lang)) {
                val pools = DiaryTemplates.mainPool(category, lang) +
                    DiaryTemplates.codaPool(category, lang)
                for (template in pools) {
                    // intentId 取 null 与具体值都要过：null 走「专注 / focusing」兜底
                    for (intent in listOf(null, "deep_work", "reading")) {
                        val out = DiaryGenerator.fill(template, started, ended, 1500, intent, lang)
                        if (out.contains('{') || out.contains('}')) {
                            leftovers += "[$lang/$category] $out"
                        }
                    }
                }
            }
        }
        assertTrue(leftovers.isEmpty(), "有模板残留未替换的槽位：\n" + leftovers.joinToString("\n"))
    }

    @Test
    fun `中英两套槽位名都认`() {
        val zhOut = DiaryGenerator.fill("你{意图}了{时长}。", started, ended, 1500, "reading", "zh")
        val enOut = DiaryGenerator.fill("You did {intent} for {duration}.", started, ended, 1500, "reading", "en")
        assertTrue(zhOut.contains("阅读") && zhOut.contains("25 分钟"), "中文槽位没填上：$zhOut")
        assertTrue(enOut.contains("reading") && enOut.contains("25 minutes"), "英文槽位没填上：$enOut")
    }

    @Test
    fun `中英模板数量一致 免得一边加了另一边忘了`() {
        val zhCats = DiaryTemplates.categories("zh")
        val enCats = DiaryTemplates.categories("en")
        assertTrue(zhCats == enCats, "中英类别不一致：仅中 ${zhCats - enCats}，仅英 ${enCats - zhCats}")
        for (c in zhCats) {
            val z = DiaryTemplates.mainPool(c, "zh").size
            val e = DiaryTemplates.mainPool(c, "en").size
            assertTrue(z == e, "类别 $c 中文 $z 条、英文 $e 条")
        }
    }

    /**
     * 池子容量下限。
     *
     * 变化感的下限由「多久见到重复」决定，而这个数字只能靠条数撑起来 ——
     * 算法再聪明也变不出没写过的句子。钉在这里是为了防止以后有人
     * 「精简」文案时把池子删回去，那种改动看起来无害，几周后才显出来。
     */
    @Test
    fun `各池子不低于目标条数`() {
        val minimum = mapOf(
            "morning" to 8, "afternoon" to 8, "evening" to 8, "night" to 8,
            "record_long" to 6, "interrupted" to 8, "incomplete" to 8,
        )
        val short = mutableListOf<String>()
        for (lang in listOf("zh", "en")) {
            for ((category, min) in minimum) {
                val n = DiaryTemplates.mainPool(category, lang).size
                if (n < min) short += "[$lang] $category 只有 $n 条，应 ≥ $min"
                val coda = DiaryTemplates.codaPool(category, lang)
                // 时段类需要补句来制造长度参差；其余类别可以没有
                if (category in listOf("morning", "afternoon", "evening", "night") && coda.size < 6) {
                    short += "[$lang] $category 补句只有 ${coda.size} 条，应 ≥ 6"
                }
            }
        }
        assertTrue(short.isEmpty(), "文案池被削减了：\n" + short.joinToString("\n"))
    }
}
