package com.chaozheng.glim.domain.diary

import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * 猫咪日记生成引擎（E-01）：
 * 结算后按情境选模板 + 填槽（时段/时长/意图/结束时刻），猫的视角第一人称。
 * 情境优先级：首次某意图 > 未完成 > 中断 > 破纪录（最久）> 常规按时段。
 * 防重复：记录上次模板 key（prefs），下次避开同句。
 */
object DiaryGenerator {

    private const val KEY_LAST_TEMPLATE = "last_diary_template"

    /** 记录破纪录的最小时长（秒）：短会话不触发"最久一次" */
    private const val RECORD_MIN_SECONDS = 30L * 60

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
    ): String? {
        val category = when {
            isFirstIntent && intentId != null -> "first_$intentId"
            !completed && !interrupted -> "incomplete"
            interrupted -> "interrupted"
            isRecord && actualSeconds >= RECORD_MIN_SECONDS -> "record_long"
            else -> timeOfDayCategory(startedAt)
        }
        val lastKey = prefsGetString(KEY_LAST_TEMPLATE)
        val picked = DiaryTemplates.pick(category, lang, lastKey) ?: return null
        prefsSetString(KEY_LAST_TEMPLATE, picked.first)
        return fill(picked.second, startedAt, endedAt, actualSeconds, intentId, lang)
    }

    private fun fill(
        template: String,
        startedAt: Long,
        endedAt: Long,
        actualSeconds: Long,
        intentId: String?,
        lang: String,
    ): String = template
        .replace("{时段}", timeOfDayName(startedAt, lang))
        .replace("{时长}", durationText(actualSeconds, lang))
        .replace("{意图}", intentName(intentId, lang))
        .replace("{结束时刻}", endTimeText(endedAt, lang))

    // ---------------- 槽位值 ----------------

    private fun timeOfDayCategory(startedAt: Long): String {
        val h = hourOf(startedAt)
        return when {
            h in 5..11 -> "morning"
            h in 12..16 -> "afternoon"
            h in 17..20 -> "evening"
            else -> "night"
        }
    }

    private fun timeOfDayName(startedAt: Long, lang: String): String = when (timeOfDayCategory(startedAt)) {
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
    private fun endTimeText(endedAt: Long, lang: String): String {
        val dt = Instant.fromEpochMilliseconds(endedAt)
            .toLocalDateTime(TimeZone.currentSystemDefault())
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

    private fun hourOf(epochMillis: Long): Int =
        Instant.fromEpochMilliseconds(epochMillis)
            .toLocalDateTime(TimeZone.currentSystemDefault()).hour
}
