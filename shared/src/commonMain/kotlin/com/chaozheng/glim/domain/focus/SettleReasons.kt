package com.chaozheng.glim.domain.focus

/**
 * 结算原因。
 *
 * 库里是普通 TEXT 列（不是枚举、没有 CHECK 约束），所以**加一个取值不需要 schema 迁移**——
 * 但也因此任何拼写错误都不会在编译期或运行期报错，只能靠这里的常量把写入点收敛起来。
 *
 * - [COMPLETED]   跑满计划时长：倒计时自然到点，或熄屏/锁屏期间到点后回来补结算
 * - [INTERRUPTED] 切到别的应用超过宽容期，被见证的离开
 * - [ENDED_EARLY] 5 秒长按主动告别（没跑满计划时长）
 *
 * 为什么把「主动结束」从 COMPLETED 里拆出来：
 * 它此前写成 COMPLETED，靠 DAO 里"实际时长 ≥ 计划时长"这个附加条件才没被误算成完成——
 * 也就是说这个取值的字面语义与真实语义不一致，任何只看字符串的地方都会踩到。
 * 实际踩到的地方是 `BeatEngine.completedSeconds()`（只判断 `settleReason == "completed"`），
 * 它把提前结束的时长算进了里程碑进度，与 DAO 的完成制口径（[com.chaozheng.glim.data.FocusSessionDao.completedSeconds]）
 * 相互矛盾。拆开之后，「COMPLETED 即真的完成」成为一条可以单独依赖的事实。
 */
object SettleReasons {
    const val COMPLETED = "completed"
    const val INTERRUPTED = "interrupted"
    const val ENDED_EARLY = "ended_early"
}

/**
 * 结算语义判定。纯函数，与持久化、UI 无关，因此可以被单测穷举。
 *
 * 判定只看 [SettleReasons] + 时长，**不看 `settleReason` 的其它取值**：
 * 未知取值一律既不算完成也不算中断（安全默认，见 [isCompleted] 的实现）。
 */
object SettleRules {

    /**
     * 完成制：跑满计划时长才算"完成"。
     *
     * 自由正计时没有"跑满"的概念，改用最低时长门槛 —— 否则一次十几秒的会话
     * 也会被判为完成，进而永久消耗掉「睁眼时刻」这个一次性仪式（实测：19 秒会话
     * 即触发睁眼，而 completedMinutes 仍为 0，成长贡献为零）。
     */
    fun isCompleted(settleReason: String, actualSeconds: Long, plannedSeconds: Long): Boolean {
        if (settleReason != SettleReasons.COMPLETED) return false
        return if (plannedSeconds > 0L) {
            actualSeconds >= plannedSeconds
        } else {
            actualSeconds >= FREE_MODE_MIN_COMPLETE_SECONDS
        }
    }

    /** 被见证的中断：只有离开超时算，长按主动告别不算（那是用户自己选的结束）。 */
    fun isInterrupted(settleReason: String): Boolean = settleReason == SettleReasons.INTERRUPTED
}
