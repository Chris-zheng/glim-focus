package com.chaozheng.glim.domain.diary

import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * 灯下信（E-04）：每周日生成，猫写的一封信。结构：招呼 + 事实 1–2 句 + 缺席句 + 收束 + 落款。
 * 模板按《v1.0 粘性文案第一版》；首版实现可靠的槽位（次数/时长/缺席天数）。
 */
object LetterGenerator {

    private const val KEY_LAST_GREETING = "last_letter_greeting"
    private const val KEY_LAST_CLOSE = "last_letter_close"

    private val zhGreeting = listOf("你好呀，", "最近好吗？", "嗨，")
    private val enGreeting = listOf("Hello,", "How have you been?", "Hi,")
    private val zhFactCount = "这周你来了{次数}次。"
    private val enFactCount = "You came by {count} times this week."
    private val zhFactLong = "这周最久的一次专注，你坐了{时长}。我一直趴在旁边。"
    private val enFactLong = "Your longest session this week — {duration}. I stayed right beside you."
    private val zhAbsent = "这周有{缺席}天你没来。没关系的。"
    private val enAbsent = "You didn't come on {absent} day(s) this week. It's okay."
    private val zhClose = listOf("下周见。", "照顾好自己。", "我在这儿。")
    private val enClose = listOf("See you next week.", "Take care of yourself.", "I'll be here.")

    fun generate(
        count: Int,
        maxSeconds: Long,
        absentDays: Int,
        catName: String?,
        lang: String,
    ): String {
        val zh = lang == "zh"
        val greetingPool = if (zh) zhGreeting else enGreeting
        val closePool = if (zh) zhClose else enClose
        val greeting = pickUnique(greetingPool, KEY_LAST_GREETING)
        val close = pickUnique(closePool, KEY_LAST_CLOSE)

        val sb = StringBuilder()
        sb.append(greeting).append('\n').append('\n')
        sb.append(
            (if (zh) zhFactCount else enFactCount)
                .replace("{次数}", count.toString())
                .replace("{count}", count.toString())
        ).append('\n')
        if (maxSeconds >= 30L * 60) {
            val dur = if (zh) "${maxSeconds / 60} 分钟" else "${maxSeconds / 60} minutes"
            sb.append(
                (if (zh) zhFactLong else enFactLong)
                    .replace("{时长}", dur)
                    .replace("{duration}", dur)
            ).append('\n')
        }
        if (absentDays > 0) {
            sb.append(
                (if (zh) zhAbsent else enAbsent)
                    .replace("{缺席}", absentDays.toString())
                    .replace("{absent}", absentDays.toString())
            ).append('\n')
        }
        sb.append('\n').append(close)
        sb.append('\n').append("—— ").append(catName?.takeIf { it.isNotBlank() } ?: if (zh) "它" else "me")
        return sb.toString()
    }

    /** 从列表随机取一句，避开上次（同一列表 ≥2 时） */
    private fun pickUnique(pool: List<String>, key: String): String {
        if (pool.size <= 1) return pool.first()
        val last = prefsGetString(key)
        val candidates = pool.filterNot { it == last }
        val chosen = (candidates.ifEmpty { pool }).random()
        prefsSetString(key, chosen)
        return chosen
    }
}
