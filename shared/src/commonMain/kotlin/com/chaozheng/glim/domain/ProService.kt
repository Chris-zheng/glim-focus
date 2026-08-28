package com.chaozheng.glim.domain

import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * Pro 订阅状态（v1.0：试用期真实化）。
 * - 安装起 7 天为 Pro 试用（本地计算，双端一致；跨端订阅后续经账号同步）
 * - 试用结束后 isPro = false（除非 IAP 接入后置为 true）
 * TODO(IAP)：接入 StoreKit2 / Play Billing + 服务端校验后，改为真实订阅状态并随账号同步。
 */
object ProService {
    /**
     * v1.0 不含任何付费功能，因此不展示 Pro 表面。
     *
     * 原因：IAP 尚未接入，app 内没有任何购买入口。若照常展示 7 天试用倒计时，
     * 用户会在第 8 天失去权益且无处挽回 —— 这既是主动制造挫败，
     * 也有被 Apple 按"功能不完整"(Guideline 2.1) 打回的实际风险。
     *
     * v1.1 接入 RevenueCat（StoreKit2 + Play Billing + 服务端校验 + 恢复购买）后置为 true。
     * 届时需同步恢复：AccountScreen 的 Pro 卡片、AchievementScreen 的超传说皮肤展示。
     */
    const val PRO_ENABLED = false

    private const val KEY_FIRST_LAUNCH_DAY = "first_launch_day"
    const val TRIAL_DAYS = 7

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

    /** 试用剩余天数（0 = 已结束） */
    fun trialDaysLeft(): Int = (TRIAL_DAYS - dayCount() + 1).coerceAtLeast(0)

    /** Pro 是否生效。v1.0 恒为 false（见 PRO_ENABLED） */
    var purchased: Boolean = false
    fun isPro(): Boolean = PRO_ENABLED && (purchased || trialDaysLeft() > 0)

    private fun todayEpochDay(): Long = com.chaozheng.glim.util.startOfTodayMillis() / 86_400_000L
}
