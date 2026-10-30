package com.chaozheng.glim.domain.focus

import com.chaozheng.glim.model.FocusSessionEntity

/**
 * 误记会话修正的纯规则。
 *
 * 抽出纯函数是因为这里有一个很容易出错的约束：**猫的派生量（EXP / 完成分钟 / 形态）
 * 不能只改会话那一行**。改/删一条会话后，必须从剩下的会话重算，
 * 否则用户改完数字，猫的成长还停在旧的错误值上。
 */
object SessionEditRules {

    /** 编辑后的实际秒数：至少 1 秒；有计划时长时不允许超过计划终点（与计时口径一致）。 */
    fun sanitizedActualSeconds(plannedSeconds: Long, requestedSeconds: Long): Long {
        val min = 1L
        val max = if (plannedSeconds > 0) plannedSeconds else Long.MAX_VALUE
        return requestedSeconds.coerceIn(min, max)
    }

    /** 所有仍有效会话的 EXP 总和（会话上的 expEarned 已按各自时长算好）。 */
    fun expOf(sessions: List<FocusSessionEntity>): Long =
        sessions.sumOf { it.expEarned.toLong() }

    /**
     * 完成制分钟数：只算“跑满计划”的会话，与 FocusSessionManager 的判定同一口径。
     * 自由计时按 SettleRules 的 5 分钟门槛。
     */
    fun completedMinutesOf(sessions: List<FocusSessionEntity>): Long =
        sessions
            .filter { isCompletedSession(it.settleReason, it.plannedSeconds, it.actualSeconds) }
            .sumOf { it.actualSeconds / 60 }

    /** 最近一条会话的意图（用于恢复“上次意图”预选）；没有会话就清空。 */
    fun latestIntentOf(sessions: List<FocusSessionEntity>): String? =
        sessions.maxByOrNull { it.startedAt }?.intentId
}
