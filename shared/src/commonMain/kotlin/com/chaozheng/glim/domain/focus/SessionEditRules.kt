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

    /**
     * 一次会话的时长硬上限（24 小时）。
     *
     * 自由正计时没有计划终点，但也不可能真跑一天。不封顶的代价很具体：
     * 编辑框收 5 位数，多打一个零就能一次记进 99999 分钟 ——
     * 形态直接顶格、皮肤成批解锁，而睁眼与已解锁皮肤按设计都不回退，
     * 一个手误就把整条成长线与收集线跳过去了。
     */
    const val MAX_SESSION_SECONDS: Long = 24L * 60 * 60

    /**
     * 编辑后的实际秒数：至少 1 秒；有计划时长时不允许超过计划终点（与计时口径一致），
     * 自由计时则退到 [MAX_SESSION_SECONDS]。
     */
    fun sanitizedActualSeconds(plannedSeconds: Long, requestedSeconds: Long): Long {
        val cap = if (plannedSeconds > 0) {
            minOf(plannedSeconds, MAX_SESSION_SECONDS)
        } else {
            MAX_SESSION_SECONDS
        }
        return requestedSeconds.coerceIn(1L, cap)
    }

    /**
     * 这次编辑会不会把一条"算完成"的会话变成"不算完成"。
     *
     * 界面必须提前说出来。完成制只认跑满计划的会话，所以一条跑满 60 分钟的记录
     * 往下改一秒就整条掉出完成集合 —— 减掉的是 60 分钟，不是那一秒。
     * 这是规则的应有之义（live 路径上长按提前结束同样记 0，不然"设长了再改短"
     * 就成了刷成长的口子），但用户改完看到猫变小，只会以为是 App 出了 bug。
     */
    fun losesCompletion(session: FocusSessionEntity, requestedSeconds: Long): Boolean {
        val wasCompleted =
            isCompletedSession(session.settleReason, session.plannedSeconds, session.actualSeconds)
        if (!wasCompleted) return false
        val actual = sanitizedActualSeconds(session.plannedSeconds, requestedSeconds)
        return !isCompletedSession(session.settleReason, session.plannedSeconds, actual)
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
