package com.chaozheng.glim.domain.encounter

import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import com.chaozheng.glim.util.todayEpochDay

/**
 * 偶遇 v1：极低概率的良性变量奖励。
 *
 * 要解决的问题：打开一个"养猫"的 app，第 40 天看到的和第 3 天完全一样。
 * 节拍（D1–D7）管的是前七天，之后就只剩确定性 —— 而**确定性是无聊的另一个名字**。
 *
 * 但变量奖励很容易滑成老虎机，所以这一版把三件事写死：
 *
 * 1. **不发通知**。偶遇只在你自己打开 app 时可能发生，
 *    绝不用推送把人拉回来 —— 那是赌场的做法，不是猫的做法。
 * 2. **不给任何东西**。没有 EXP、没有皮肤、没有计数展示。
 *    偶遇只是"你刚好看见它做了件小事"，一旦能换成资源，用户就会开始刷它。
 * 3. **一天至多一次**。连着撞见两次就不叫偶遇了。
 *
 * 判定是纯函数（[rollEncounter] / [pickEncounterKind]），随机数由调用方传入，
 * 这样 2% 这种小概率也能在测试里钉死，而不是跑一万次碰运气。
 */

/** 触发点。概率逐个可配 —— 真要调，改 [EncounterConfig] 一处即可 */
enum class EncounterTrigger { APP_OPEN, SESSION_END, ROOM_ENTER }

enum class EncounterKind {
    /**
     * 玩耍：复用既有的互动姿态帧 `pose_squint`（幼猫·缅因猫才有，其余皮肤退回光尘）。
     *
     * 名字按**画面**取，不按文件名取：那张图画的是小猫在拨一颗线球，
     * 不是眯眼。文案必须和图上发生的事一致，否则用户第一眼就知道这是拼出来的。
     */
    PLAY,

    /** 光尘：复用既有 SparklesOverlay，对任何形态/皮肤都成立 */
    DUST,
}

object EncounterConfig {
    /**
     * 每个触发点的概率。2% 的依据：按日活一次计，大约每七周遇到一次 ——
     * 稀到值得说给朋友听，又不至于一辈子碰不上。
     * ROOM_ENTER 暂为 0：那是一屏过路界面，在那里"偶遇"只会打断起步。
     */
    val probabilities: Map<EncounterTrigger, Float> = mapOf(
        EncounterTrigger.APP_OPEN to 0.02f,
        EncounterTrigger.SESSION_END to 0.02f,
        EncounterTrigger.ROOM_ENTER to 0f,
    )

    fun probabilityOf(trigger: EncounterTrigger): Float = probabilities[trigger] ?: 0f
}

/**
 * 这次要不要发生偶遇。
 *
 * @param roll 0f..1f 的随机数（由调用方掷，便于测试）
 * @param lastDay 上次偶遇的 epochDay；null = 从未
 */
fun rollEncounter(
    roll: Float,
    probability: Float,
    lastDay: Long?,
    today: Long,
    enabled: Boolean = FeatureFlags.ENCOUNTER_V1,
): Boolean {
    if (!enabled || probability <= 0f) return false
    if (lastDay != null && lastDay >= today) return false // 一天至多一次
    return roll < probability
}

/** 玩耍帧只有幼猫·缅因猫有；其余一律光尘 —— 不能让换了皮肤的人遇到一只别的猫 */
fun pickEncounterKind(playFrameAvailable: Boolean, roll: Float): EncounterKind =
    if (playFrameAvailable && roll < 0.5f) EncounterKind.PLAY else EncounterKind.DUST

/** 偶遇的记录。只记"哪天遇到过"，不记次数 —— 次数一旦可见就会变成要刷的数字 */
object EncounterStore {
    private const val KEY_LAST_DAY = "encounter_last_day"

    fun lastDay(): Long? = prefsGetString(KEY_LAST_DAY)?.toLongOrNull()

    fun markSeen(today: Long = todayEpochDay()) = prefsSetString(KEY_LAST_DAY, today.toString())
}
