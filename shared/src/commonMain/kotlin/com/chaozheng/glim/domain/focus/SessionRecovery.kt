package com.chaozheng.glim.domain.focus

/** 补录判定的结果：[settleReason] 用 [SettleReasons] 的三个常量，[endedAtMillis] 是应计入的结束时刻。 */
data class RecoveryDecision(
    val settleReason: String,
    val endedAtMillis: Long,
)

/**
 * 进程被杀之后，把一条未结算的活跃会话补录成正式记录时的判定。**纯函数**，可穷举单测。
 *
 * 与进程活着时的 [FocusTimer.decideReturn] 保持同一套语义，只是把它的 `Continue`
 * （会话继续）翻译成补录语境下的「中断，时长计到离开那一刻」——进程已经死了，没有"继续"这个选项。
 *
 * 一句话概括这套判定：**只有「熄屏且已过计划终点」才可能记满时长；切走一律按中断，
 * 时长只记到离开那一刻。** 否则「起 90 分钟倒计时，然后切走让系统把进程杀掉」
 * 就成了白拿时长的漏洞。
 *
 * | 离开方式 | 条件 | 结果 |
 * | :-- | :-- | :-- |
 * | 熄屏 / 锁屏 | `now >= 计划终点` | completed，计到计划终点（熄屏到点 = 完成） |
 * | 熄屏 / 锁屏 | `now < 计划终点` | interrupted，计到离开时刻 |
 * | 切走 app | `计划终点 <= min(now, 离开时刻 + 20s 宽容)` | completed，计到计划终点 |
 * | 切走 app | 其余 | interrupted，计到离开时刻 |
 * | 自由正计时 · 熄屏 | `now - 离开时刻 > 90min` | completed，计到「离开时刻 + 90min」 |
 * | 自由正计时 · 熄屏 | 其余 | interrupted，计到离开时刻 |
 * | 自由正计时 · 切走 | 一律 | interrupted，计到离开时刻 |
 *
 * 旧格式载荷（没有离开方式）按**切走**处理：不知道就别白送时长，代价方向是安全的。
 */
object SessionRecovery {

    /**
     * 低于这个时长不补录。保持既有门槛：刚点开始就退出不该产生一条碎片记录。
     * 注意它衡量的是「重开时刻 − 开始时刻」，不是结算时长。
     */
    const val MIN_RECOVER_ELAPSED_MS = 60_000L

    fun decide(
        session: ActiveSession,
        nowMillis: Long,
        gracePeriodMs: Long = FocusTimer.GRACE_PERIOD_MS,
    ): RecoveryDecision? {
        // 过短会话丢弃（既有门槛，语义未改）
        if (nowMillis - session.startedAtMillis < MIN_RECOVER_ELAPSED_MS) return null

        val leftAt = session.leftAtMillis
        val started = session.startedAtMillis

        // ---- 自由正计时：没有计划终点 ----
        if (session.plannedSeconds <= 0L) {
            val lockedLongEnough = session.leftBy == LeftBy.SCREEN_OFF &&
                leftAt != null &&
                nowMillis - leftAt > FocusTimer.FREE_MODE_LOCKED_MAX_MS
            if (lockedLongEnough) {
                // 与 decideReturn 一致：自由计时熄屏最多计入 90 分钟，否则锁屏一夜会记成十几个小时
                return RecoveryDecision(
                    SettleReasons.COMPLETED,
                    leftAt!! + FocusTimer.FREE_MODE_LOCKED_MAX_MS,
                )
            }
            return RecoveryDecision(SettleReasons.INTERRUPTED, leftAt ?: nowMillis)
        }

        // ---- 倒计时 ----
        val plannedEnd = started + session.plannedSeconds * 1000L

        // 旧格式载荷：不知道是怎么离开的，也就无从判断"熄屏到点"
        if (leftAt == null) {
            return if (nowMillis >= plannedEnd) {
                RecoveryDecision(SettleReasons.COMPLETED, plannedEnd)
            } else {
                RecoveryDecision(SettleReasons.INTERRUPTED, nowMillis)
            }
        }

        return when (session.leftBy) {
            LeftBy.SCREEN_OFF ->
                if (nowMillis >= plannedEnd) {
                    RecoveryDecision(SettleReasons.COMPLETED, plannedEnd)
                } else {
                    RecoveryDecision(SettleReasons.INTERRUPTED, leftAt)
                }

            // 切走（含未知）：宽容期内到点才算完成，否则中断并只计到离开那一刻
            LeftBy.APP_SWITCH, LeftBy.UNKNOWN ->
                if (plannedEnd <= minOf(nowMillis, leftAt + gracePeriodMs)) {
                    RecoveryDecision(SettleReasons.COMPLETED, plannedEnd)
                } else {
                    RecoveryDecision(SettleReasons.INTERRUPTED, leftAt)
                }
        }
    }
}
