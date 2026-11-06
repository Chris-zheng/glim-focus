package com.chaozheng.glim.util

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

/** 统一时钟：跨端使用 kotlinx-datetime，避免平台差异 */
fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

/**
 * 一天的毫秒数。
 *
 * 全工程只允许这一处定义：此前 4 个文件各写一遍 `86_400_000L`，
 * 任何一处写错（少一个 0）都只在跨天时才暴露，而跨天 bug 最难复现。
 */
const val DAY_MS = 86_400_000L

/** 本地时区今日 00:00 的 epoch 毫秒（统计用） */
fun startOfTodayMillis(): Long = startOfDayMillis(Clock.System.now().toEpochMilliseconds())

/** 指定时刻所在本地日历日的 00:00；补录历史会话时不能误用“今天”。 */
fun startOfDayMillis(epochMillis: Long): Long {
    val zone = TimeZone.currentSystemDefault()
    val date = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone).date
    return date.atStartOfDayIn(zone).toEpochMilliseconds()
}

/** 今日日期字符串（yyyy-MM-dd，猫咪日记主键用） */
fun todayDateString(): String {
    val zone = TimeZone.currentSystemDefault()
    return Clock.System.now().toLocalDateTime(zone).date.toString()
}

/** 去年今天（yyyy-MM-dd）；闰日按 2 月 28 日处理 */
fun dateOneYearAgoString(): String {
    val zone = TimeZone.currentSystemDefault()
    val today = Clock.System.now().toLocalDateTime(zone).date
    val y = today.year - 1
    val m = today.monthNumber
    val leap = (y % 4 == 0 && y % 100 != 0) || y % 400 == 0
    val maxDay = when (m) {
        2 -> if (leap) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
    return kotlinx.datetime.LocalDate(y, m, minOf(today.dayOfMonth, maxDay)).toString()
}

/**
 * 本地日历的 epochDay（按天分档 / 每日节拍的天数都用它）。
 * 与 [startOfTodayMillis] 同一口径：先取本地日期再取当天零点，
 * 所以跨时区、跨夏令时都不会和"今天"错开一天。
 */
fun todayEpochDay(): Long = startOfTodayMillis() / DAY_MS

/** 指定时刻所在本地日历日的 epochDay，用于跨天判断。 */
fun epochDayOf(epochMillis: Long): Long = startOfDayMillis(epochMillis) / DAY_MS

/**
 * 某个时刻在本地时区的小时（0–23）。
 *
 * 每日节拍的纯逻辑需要"这次专注发生在几点"，但纯函数不能读系统时钟 ——
 * 于是钟点统一在这里换算好、以参数注入引擎（见 domain/beat）。
 */
fun localHourOf(millis: Long): Int =
    Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.currentSystemDefault()).hour

/** 本地时区的 "HH:mm"。每日节拍的"猫的一天"时间线用它显示每条的开始时刻。 */
fun localTimeLabel(millis: Long): String {
    val dt = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.currentSystemDefault())
    return dt.hour.toString().padStart(2, '0') + ":" + dt.minute.toString().padStart(2, '0')
}

/**
 * 当前时区相对 UTC 的偏移（毫秒）。
 * 供 SQL 按本地日历分天使用 —— 直接 `endedAt / 86400000` 得到的是 UTC 天，
 * 与 [startOfTodayMillis] 的本地口径不一致。
 */
fun dayBucketShiftMillis(): Long {
    // SQL 里 `(endedAt - shift) / 86400000` 要得到与 startOfTodayMillis()/DAY
    // 相同的天号，shift 就是「本地零点落在 UTC 日内的位置」。
    //
    // 例（UTC+8）：本地零点 = 该 UTC 日的 16:00 → shift = 16h。
    //   endedAt 本地 18:02 → UTC 10:02 → 减 16h 落回前一个 UTC 日 → 天号与本地一致。
    //
    // 不用 TimeZone.offsetAt：当前 kotlinx-datetime 版本未提供该 API。
    return startOfTodayMillis() % DAY_MS
}
