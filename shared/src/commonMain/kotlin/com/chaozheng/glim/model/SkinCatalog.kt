package com.chaozheng.glim.model

object SkinIds {
    const val MAINE_COON = "maine_coon"            // 默认形态（非皮肤，完整 4 阶段成长图 01~05）
    const val ORANGE = "orange"                    // 橘猫（累计 3h）
    const val AMERICAN_SHORTHAIR = "american_shorthair" // 美短（累计 10h）
    const val CHINCHILLA = "chinchilla"            // 金吉拉（累计 30h）
    const val COFFEE_MASTER = "coffee_master"      // 咖啡大师（20 次深度工作）
    const val FOCUS_BUDDY = "focus_buddy"          // 专注伙伴（50 次会话）
    const val MISTY_NIGHT = "misty_night"          // 迷雾之夜（20h 夜间）
    const val MORNING_GLORY = "morning_glory"      // 朝颜晨光（15 天晨间）
    const val RHYTHM = "rhythm"                    // 律动（累计来过 7 天）
    const val SCHOLAR = "scholar"                  // 学霸猫（15 次学习）
    const val MASTER = "master"                    // 大师猫（30 次深度工作）
    const val BOOKISH = "bookish"                  // 书卷猫（15 次阅读）
    const val GEEK = "geek"                        // 极客猫（15 次编程）
    const val MUSE = "muse"                        // 灵感猫（15 次创作）
    const val ZEN = "zen"                          // 禅猫（15 次冥想）
    const val DEEP_SEA = "deep_sea"                // 深海守护（累计 100h）
    const val LIGHTNING = "lightning"              // 流光（7 天 35h）
    const val TIME_KEEPER = "time_keeper"          // 时之守护（累计来过 30 天）
    const val ANGEL = "angel"                      // 圣羽天使（累计 200h）
    const val PHOENIX = "phoenix"                  // 涅槃凤凰（集齐其余全部）
}

enum class Rarity { COMMON, RARE, LEGEND, ULTRA_LEGEND }

/** 皮肤规格（静态目录；解锁进度存 DB）。皮肤 = 独立外观层，形态用光效/粒子区分 */
data class SkinSpec(
    val id: String,
    val nameKey: String,
    val rarity: Rarity,
    val artworkPrefix: String,
    val isPro: Boolean = false,
    val unlockKey: String,
    val isDefaultForm: Boolean = false,
)

object SkinCatalog {
    val all: List<SkinSpec> = listOf(
        SkinSpec(SkinIds.MAINE_COON, "skin_maine_coon", Rarity.COMMON, "stage-01-04", unlockKey = "unlock_default", isDefaultForm = true),
        SkinSpec(SkinIds.ORANGE, "skin_orange", Rarity.COMMON, "10-orange-cat", unlockKey = "unlock_3h"),
        SkinSpec(SkinIds.AMERICAN_SHORTHAIR, "skin_american_shorthair", Rarity.COMMON, "11-meiduan", unlockKey = "unlock_10h"),
        SkinSpec(SkinIds.CHINCHILLA, "skin_chinchilla", Rarity.COMMON, "12-jinjila", unlockKey = "unlock_30h"),
        SkinSpec(SkinIds.COFFEE_MASTER, "skin_coffee_master", Rarity.RARE, "20-rare-coffee-master", unlockKey = "unlock_deep_work_20"),
        SkinSpec(SkinIds.FOCUS_BUDDY, "skin_focus_buddy", Rarity.RARE, "20-rare-focus-buddy", unlockKey = "unlock_sessions_50"),
        SkinSpec(SkinIds.MISTY_NIGHT, "skin_misty_night", Rarity.RARE, "20-rare-misty-night", unlockKey = "unlock_night_20h"),
        SkinSpec(SkinIds.MORNING_GLORY, "skin_morning_glory", Rarity.RARE, "20-rare-morning-glory", unlockKey = "unlock_morning_15d"),
        SkinSpec(SkinIds.RHYTHM, "skin_rhythm", Rarity.RARE, "20-rare-rhythm", unlockKey = "unlock_active_7d"),
        // 6 款意图成就皮肤（T12）：全部免费、只能靠对应意图的真实专注次数赚取
        SkinSpec(SkinIds.SCHOLAR, "skin_scholar", Rarity.RARE, "50-scholar", unlockKey = "unlock_study_15"),
        SkinSpec(SkinIds.MASTER, "skin_master", Rarity.RARE, "50-master", unlockKey = "unlock_deep_work_30"),
        SkinSpec(SkinIds.BOOKISH, "skin_bookish", Rarity.RARE, "50-bookish", unlockKey = "unlock_reading_15"),
        SkinSpec(SkinIds.GEEK, "skin_geek", Rarity.RARE, "50-geek", unlockKey = "unlock_coding_15"),
        SkinSpec(SkinIds.MUSE, "skin_muse", Rarity.RARE, "50-muse", unlockKey = "unlock_creative_15"),
        SkinSpec(SkinIds.ZEN, "skin_zen", Rarity.RARE, "50-zen", unlockKey = "unlock_meditation_15"),
        SkinSpec(SkinIds.DEEP_SEA, "skin_deep_sea", Rarity.LEGEND, "30-legend-deep-sea", unlockKey = "unlock_100h"),
        SkinSpec(SkinIds.LIGHTNING, "skin_lightning", Rarity.LEGEND, "30-legend-lighting", unlockKey = "unlock_35h_7d"),
        SkinSpec(SkinIds.TIME_KEEPER, "skin_time_keeper", Rarity.LEGEND, "30-legend-time", unlockKey = "unlock_active_30d"),
        // 天使与凤凰原本是纯付费解锁（unlock_pro / unlock_pro_all）。
        // 但商店描述里承诺了「不卖进度。成长与收集只能靠真实的专注时间换取」——
        // 卖皮肤就是卖收集，与那句话直接冲突。承诺保留，改为可赚取：
        // 变现另找不属于「进度」的东西（同步、备份这类有真实持续成本的）。
        SkinSpec(SkinIds.ANGEL, "skin_angel", Rarity.ULTRA_LEGEND, "40-ulegend-angel", unlockKey = "unlock_200h"),
        SkinSpec(SkinIds.PHOENIX, "skin_phoenix", Rarity.ULTRA_LEGEND, "40-ulegend-phoenix", unlockKey = "unlock_collection"),
    )

    fun byId(id: String): SkinSpec? = all.firstOrNull { it.id == id }

    /** 普通皮肤时长解锁阈值（秒）：橘猫 3h / 美短 10h / 金吉拉 30h */
    fun commonThresholdSeconds(skinId: String): Long? = when (skinId) {
        SkinIds.ORANGE -> 3L * 3600
        SkinIds.AMERICAN_SHORTHAIR -> 10L * 3600
        SkinIds.CHINCHILLA -> 30L * 3600
        else -> null
    }

    /** 形态档位（完成制：仅"跑满计划时长的完成会话"计入）：
     *  幼猫 Lv1 起步 → 成猫 ≥90 完成分钟（≈4 次完整 25min）→ 灵猫 ≥600 → 天界神猫 ≥1800 */
    fun formFromCompletedMinutes(completedMinutes: Long): Int = when {
        completedMinutes >= 1800 -> 4
        completedMinutes >= 600 -> 3
        completedMinutes >= 90 -> 2
        else -> 1
    }

    /** 成猫档位。皮肤收集从这里才开始 —— 见 [canUnlockSkins] */
    const val ADULT_FORM_LEVEL = 2

    /** 成年所需的完成分钟数，用于成就页展示「还差多少」 */
    const val ADULT_COMPLETED_MINUTES = 90L

    /**
     * 是否已经可以开始解锁皮肤。
     *
     * 皮肤是「养大了它，然后给它换装」，顺序反过来就没有意义了 ——
     * 幼猫阶段就攒到一堆皮肤，会把成长线和收集线搅在一起，
     * 用户既没体会到长大，也没体会到收集。
     *
     * 唯一的例外是缅因猫本体（isDefaultForm）：那不是收集品，
     * 是猫自己，锁掉它猫就没有外观了。
     */
    fun canUnlockSkins(completedMinutes: Long): Boolean =
        formFromCompletedMinutes(completedMinutes) >= ADULT_FORM_LEVEL
}
