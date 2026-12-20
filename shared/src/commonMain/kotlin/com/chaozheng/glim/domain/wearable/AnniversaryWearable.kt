package com.chaozheng.glim.domain.wearable

import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * 纪念日领结（T10，100% 免费、由陪伴天数赚取）。
 *
 * 产品边界：
 * - 100 天（装机满 100 天或累计来过 100 天）：淡陶红棉布领结
 * - 365 天（装机满 365 天或累计来过 365 天）：做旧暖核桃亚麻领结（带旧铜扣，更软更沉）
 * - 防穿模铁律：当当前猫皮肤自带厚重领饰/披风（[neckOccupied] == true）时，
 *   自动不叠加领结，绝不把两个领饰叠成一团。
 */
enum class BowtieTier {
    DAY_100,
    DAY_365,
}

object BowtiePrefMode {
    const val AUTO = "auto"
    const val OFF = "off"
    const val FORCE_100 = "day_100"
    const val FORCE_365 = "day_365"
}

/** 纯函数：计算用户当前已获得的最高领结档位（null = 尚未满 100 天）。 */
fun earnedBowtieTier(daysSinceInstall: Long, activeDays: Int): BowtieTier? = when {
    daysSinceInstall >= 365L || activeDays >= 365 -> BowtieTier.DAY_365
    daysSinceInstall >= 100L || activeDays >= 100 -> BowtieTier.DAY_100
    else -> null
}

/**
 * 纯函数：结合赚取资格、用户偏好与当前皮肤防穿模状态，决定实际渲染哪枚领结。
 */
fun resolveDisplayedBowtie(
    daysSinceInstall: Long,
    activeDays: Int,
    prefMode: String,
    neckOccupied: Boolean,
): BowtieTier? {
    if (neckOccupied) return null
    val earned = earnedBowtieTier(daysSinceInstall, activeDays) ?: return null
    return when (prefMode) {
        BowtiePrefMode.OFF -> null
        BowtiePrefMode.FORCE_100 -> BowtieTier.DAY_100
        BowtiePrefMode.FORCE_365 -> if (earned == BowtieTier.DAY_365) BowtieTier.DAY_365 else BowtieTier.DAY_100
        else -> earned
    }
}

object AnniversaryWearableStore {
    private const val KEY = "anniversary_bowtie_mode_v1"

    fun mode(): String = prefsGetString(KEY) ?: BowtiePrefMode.AUTO

    fun setMode(mode: String) = prefsSetString(KEY, mode)
}
