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
