package com.chaozheng.glim.domain

import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import com.chaozheng.glim.util.todayEpochDay

/**
 * 两个"天数锚点"的唯一归属地。
 *
 * 为什么要收口：此前「装了第几天」被写在 `ProService`、节拍的锚点被写在 `BeatStore`、
 * 「上次来是哪天」的 key 在 `App.kt` 和 `HomeScreen.kt` 各写一遍字符串。
 * 这类重复不会报错，只会在某处改了另一处没改时，让猫说出和事实不符的话
 * （"第 3 天"和"你走了 3 天"同时出现在一屏上）。
 *
 * 判定逻辑都是纯函数（[dayCountOf] / [gapDaysOf]），prefs 读写只是薄壳，
 * 这样跨天/跨时区的边界能在 commonTest 里直接验。
 */

/** 安装第几天（1 起）。`anchor == null`（没记录过）时按"昨天装的"算，与历史行为一致。 */
fun dayCountOf(anchor: Long?, today: Long): Int {
    val first = anchor ?: (today - 1)
    return (today - first + 1).toInt().coerceAtLeast(1)
}

/** 距上次打开隔了几天。没记录过 → 0（当作今天刚来，不触发"想念"文案）。 */
fun gapDaysOf(lastSeen: Long?, today: Long): Int {
    if (lastSeen == null) return 0
    return (today - lastSeen).toInt().coerceAtLeast(0)
}

/**
 * 首次启动日（epochDay）。既是启动即景的「第 X 天」，也是 D1–D7 节拍的锚点。
 */
object InstallDay {
    private const val KEY = "first_launch_day"

    /** 记录首次启动日，返回"是否首次"。已记录过则原值不动。 */
    fun ensure(today: Long = todayEpochDay()): Boolean {
        if (prefsGetString(KEY) != null) return false
        prefsSetString(KEY, today.toString())
        return true
    }

    /** 锚点；没记录过返回 null（由调用方决定怎么兜底）。 */
    fun anchorOrNull(): Long? = prefsGetString(KEY)?.toLongOrNull()

    /** 已使用天数（1 起） */
    fun dayCount(today: Long = todayEpochDay()): Int = dayCountOf(anchorOrNull(), today)
}

/**
 * 上次打开的那天（epochDay）。首页按间隔挑"想念"文案。
 */
object LastSeenDay {
    private const val KEY = "last_seen_day"

    /** 距上次打开的天数差 */
    fun gapDays(today: Long = todayEpochDay()): Int =
        gapDaysOf(prefsGetString(KEY)?.toLongOrNull(), today)

    /** 把"上次来过"刷成今天 */
    fun touch(today: Long = todayEpochDay()) = prefsSetString(KEY, today.toString())
}
