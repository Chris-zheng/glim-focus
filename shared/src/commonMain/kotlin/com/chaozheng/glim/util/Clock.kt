package com.chaozheng.glim.util

import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

/** 统一时钟：跨端使用 kotlinx-datetime，避免平台差异 */
fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

/** 本地时区今日 00:00 的 epoch 毫秒（统计/Streak 用） */
fun startOfTodayMillis(): Long {
    val zone = TimeZone.currentSystemDefault()
    val today = Clock.System.now().toLocalDateTime(zone).date
    return today.atStartOfDayIn(zone).toEpochMilliseconds()
}

/** 今日日期字符串（yyyy-MM-dd，猫咪日记主键用） */
fun todayDateString(): String {
    val zone = TimeZone.currentSystemDefault()
    return Clock.System.now().toLocalDateTime(zone).date.toString()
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
    return startOfTodayMillis() % 86_400_000L
}
