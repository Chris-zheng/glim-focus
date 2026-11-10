package com.chaozheng.glim.domain.diary

import kotlin.random.Random
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * 猫咪日记生成引擎（E-01）：
 * 结算后按情境选模板 + 填槽（时段/时长/意图/结束时刻），猫的视角第一人称。
 * 情境优先级：首次某意图 > 未完成 > 中断 > 破纪录（最久）> 常规按时段。
 *
 * 防重复交给 [RecentPicker]：按类别独立记忆最近若干条。
 * 旧实现只记一个全局 key，两个毛病同时存在 ——
 * 类别内退化成 A/B 严格交替，跨类别又因为记录被覆盖而形同虚设。
 *
 * 随机只在这里掷一次，结果随日记落库；渲染路径绝不能重掷，
 * 否则用户翻回三天前会看到不一样的话，「它记得你」这个前提就塌了。
 */
object DiaryGenerator {

    /** 记录破纪录的最小时长（秒）：短会话不触发"最久一次" */
    private const val RECORD_MIN_SECONDS = 30L * 60

    /**
     * 追加补句的概率。定在三成左右：太低则长度几乎不变，
     * 太高则「两句」变成新的固定格式，等于换了个模子而已。
     */
    private const val CODA_CHANCE = 0.35f

    fun generate(
        startedAt: Long,
        endedAt: Long,
        actualSeconds: Long,
        intentId: String?,
        completed: Boolean,
        interrupted: Boolean,
        isFirstIntent: Boolean,
        isRecord: Boolean,
        lang: String,
        random: Random = Random.Default,
        // 测试用：固定时区与历史存储，才能把"某一次"输出钉成 golden。
        // 生产调用不传，行为与之前完全一致。
        timeZone: TimeZone = TimeZone.currentSystemDefault(),
        historyStore: RecentPicker.HistoryStore = RecentPicker.Prefs,
    ): String? {
        val category = when {
            isFirstIntent && intentId != null -> "first_$intentId"
            !completed && !interrupted -> "incomplete"
            interrupted -> "interrupted"
            isRecord && actualSeconds >= RECORD_MIN_SECONDS -> "record_long"
            else -> timeOfDayCategory(startedAt, timeZone)
        }
        val main = RecentPicker.pick(
            pool = DiaryTemplates.mainPool(category, lang),
            historyKey = "diary_main_$category",
            random = random,
            store = historyStore,
        ) ?: return null

        val codaPool = DiaryTemplates.codaPool(category, lang)
        val coda = if (codaPool.isNotEmpty() && random.nextFloat() < CODA_CHANCE) {
            RecentPicker.pick(codaPool, "diary_coda_$category", random, historyStore)
        } else null

        val text = compose(main, coda, lang == "zh")
        return fill(text, startedAt, endedAt, actualSeconds, intentId, lang, timeZone)
    }

    /**
     * 主句 + 可选补句。中文两句都自带句号，直接相接；英文需要一个空格。
     * 拆成纯函数是为了能单测长度分布，不必碰 prefs 和时间。
     */
    internal fun compose(main: String, coda: String?, zh: Boolean): String =
        if (coda.isNullOrBlank()) main else if (zh) main + coda else "$main $coda"


    /**
     * 填槽。
     *
     * 中英模板用了两套槽位名（{意图} 与 {intent}），这里必须都认 ——
     * 原先只替换中文槽位，于是英文日记直接把 "while you did {intent}"
     * 原样写进数据库给用户看（实测确认）。
     * 两套一起替换，不是按 lang 二选一：模板作者用哪套都不会漏。
     * [DiaryFillTest] 会遍历所有模板确认没有残留花括号。
     */
    internal fun fill(
        template: String,
        startedAt: Long,
        endedAt: Long,
        actualSeconds: Long,
        intentId: String?,
        lang: String,
        timeZone: TimeZone = TimeZone.currentSystemDefault(),
    ): String {
        val period = timeOfDayName(startedAt, lang, timeZone)
        val duration = durationText(actualSeconds, lang)
        val intent = intentName(intentId, lang)
        val endTime = endTimeText(endedAt, lang, timeZone)
        return template
            .replace("{时段}", period).replace("{period}", period)
            .replace("{时长}", duration).replace("{duration}", duration)
            .replace("{意图}", intent).replace("{intent}", intent)
            .replace("{结束时刻}", endTime).replace("{endTime}", endTime)
    }

    // ---------------- 槽位值 ----------------

    private fun timeOfDayCategory(startedAt: Long, timeZone: TimeZone): String {
        val h = hourOf(startedAt, timeZone)
        return when {
            h in 5..11 -> "morning"
            h in 12..16 -> "afternoon"
            h in 17..20 -> "evening"
            else -> "night"
        }
    }

    private fun timeOfDayName(startedAt: Long, lang: String, timeZone: TimeZone): String =
        when (timeOfDayCategory(startedAt, timeZone)) {
        "morning" -> if (lang == "zh") "清晨" else "in the morning"
        "afternoon" -> if (lang == "zh") "午后" else "in the afternoon"
        "evening" -> if (lang == "zh") "傍晚" else "in the evening"
        else -> if (lang == "zh") "深夜" else "late at night"
    }

    private fun durationText(actualSeconds: Long, lang: String): String {
        val minutes = (actualSeconds / 60).coerceAtLeast(1)
        return if (lang == "zh") "$minutes 分钟" else "$minutes minutes"
    }

    private fun intentName(intentId: String?, lang: String): String = when (intentId) {
        "study" -> if (lang == "zh") "学习" else "studying"
        "deep_work" -> if (lang == "zh") "深度工作" else "deep work"
        "reading" -> if (lang == "zh") "阅读" else "reading"
        "coding" -> if (lang == "zh") "编程" else "coding"
        "creative" -> if (lang == "zh") "创意" else "creating"
        "meditation" -> if (lang == "zh") "冥想" else "meditation"
        else -> if (lang == "zh") "专注" else "focusing"
    }

    /** 结束时刻：中文转"二十一点零七分"，英文 12 小时制 "9:07 PM" */
    private fun endTimeText(endedAt: Long, lang: String, timeZone: TimeZone): String {
        val dt = Instant.fromEpochMilliseconds(endedAt)
            .toLocalDateTime(timeZone)
        val h = dt.hour
        val m = dt.minute
        return if (lang == "zh") {
            "${cnNumber(h)}点${cnNumberPadded(m)}分"
        } else {
            val am = h < 12
            val h12 = when {
                h == 0 -> 12
                h > 12 -> h - 12
                else -> h
            }
            // String.format 是 JVM 专有，common 里不可用 —— 手动补零
            "$h12:${m.toString().padStart(2, '0')} ${if (am) "AM" else "PM"}"
        }
    }

    private fun cnNumber(n: Int): String {
        if (n == 0) return "零"
        val digits = listOf("零", "一", "二", "三", "四", "五", "六", "七", "八", "九")
        return when {
            n < 10 -> digits[n]
            n < 20 -> "十" + if (n % 10 == 0) "" else digits[n % 10]
            else -> {
                val tens = digits[n / 10] + "十"
                tens + if (n % 10 == 0) "" else digits[n % 10]
            }
        }
    }

    private fun cnNumberPadded(n: Int): String =
        if (n < 10) "零" + cnNumber(n) else cnNumber(n)

    private fun hourOf(epochMillis: Long, timeZone: TimeZone): Int =
        Instant.fromEpochMilliseconds(epochMillis)
            .toLocalDateTime(timeZone).hour
}
