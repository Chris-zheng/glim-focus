package com.chaozheng.glim.domain

import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * 安装天数与首次启动标记（「第 X 天，它又在等你」用）。
 *
 * **这里不再有 Pro 相关逻辑**：v1.1 的权益形态是买断（一次购买、永久有效），
 * 与「安装第几天」无关。购买状态见 [com.chaozheng.glim.domain.pro.Entitlements]。
 */
object ProService {
    /** 是否展示 Pro 表面，见 [FeatureFlags.PRO_ENABLED] */
    val PRO_ENABLED: Boolean get() = FeatureFlags.PRO_ENABLED

    private const val KEY_FIRST_LAUNCH_DAY = "first_launch_day"

    /** 记录首次启动日（epoch 天数），返回是否首次 */
    fun ensureFirstLaunch(): Boolean {
        val existing = prefsGetString(KEY_FIRST_LAUNCH_DAY)
        if (existing != null) return false
        prefsSetString(KEY_FIRST_LAUNCH_DAY, todayEpochDay().toString())
        return true
    }

    /** 已使用天数（1 起） */
    fun dayCount(): Int {
        val first = prefsGetString(KEY_FIRST_LAUNCH_DAY)?.toLongOrNull()
            ?: (todayEpochDay() - 1) // 未记录时视为昨天装
        val days = (todayEpochDay() - first + 1).toInt()
        return days.coerceAtLeast(1)
    }

    private fun todayEpochDay(): Long = com.chaozheng.glim.util.startOfTodayMillis() / 86_400_000L
}
