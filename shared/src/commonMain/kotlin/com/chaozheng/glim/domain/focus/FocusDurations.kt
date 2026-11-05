package com.chaozheng.glim.domain.focus

/**
 * 专注设置页可选的固定时长（分钟）。"自由"= 0 → 正计时，不在此列。
 *
 * 首轮的 5 分钟**不在其中**：首轮不展示时长选项，之后的设置页只有这五档。
 * 任何要"预填一个时长"的地方（例如 D2 一键「和上次一样」）都必须落在这张表里，
 * 否则设置页会出现一个没有被选中的时长 —— 屏幕上看不到，点开始却会用它。
 */
val SELECTABLE_DURATION_MINUTES: List<Long> = listOf(15L, 25L, 45L, 60L, 90L)

/** 首轮与"真的没专注过"时给的时长（"陪它坐五分钟"）。刻意不在 [SELECTABLE_DURATION_MINUTES] 里。 */
const val FIRST_RUN_PLANNED_SECONDS: Long = 5L * 60

/**
 * 设置页进页时的默认计划时长。
 *
 * 抽成纯函数是因为这里最容易出的错不是算术，而是**把"prefs 里没有"当成"没专注过"**：
 * `last_planned_seconds` 这个键是 1.1 才加的，所有老用户升级后都读到 null。
 * 当成新用户给 5 分钟，等于把一个练了半年 25 分钟的人悄悄改掉 ——
 * 而首页一键开始还会跳过设置页，他连那个数字都看不见。
 * 所以 prefs 为空时要看库里的最后一条会话，只有连会话都没有才是新用户。
 *
 * @param prefSeconds     prefs 里记的上次时长；null = 这个版本之后还没开始过
 * @param lastSessionSeconds 库里最后一条有效会话的计划时长；null = 真的从没专注过
 */
fun defaultPlannedSeconds(
    firstRun: Boolean,
    prefillSeconds: Long?,
    prefSeconds: Long?,
    lastSessionSeconds: Long?,
): Long = when {
    firstRun -> FIRST_RUN_PLANNED_SECONDS
    prefillSeconds != null -> prefillSeconds              // D2：和上次一样（含自由计时 0）
    prefSeconds != null && prefSeconds >= 0 -> prefSeconds
    lastSessionSeconds != null && lastSessionSeconds >= 0 -> lastSessionSeconds
    else -> FIRST_RUN_PLANNED_SECONDS
}

/** 这个计划时长能否在设置页里被选中（整分钟且在 [SELECTABLE_DURATION_MINUTES] 内） */
fun isSelectableDuration(plannedSeconds: Long): Boolean =
    plannedSeconds > 0L &&
        plannedSeconds % 60L == 0L &&
        (plannedSeconds / 60L) in SELECTABLE_DURATION_MINUTES

/**
 * 一次会话是否算"完成" —— **结算与每日节拍共用的唯一口径**。
 *
 * 规则本身在 [SettleRules.isCompleted]（结算直接调用它）；这里只是参数顺序不同的入口，
 * 供每日节拍使用。两处不各写一份，避免漂移。
 *
 * - 倒计时：跑满计划时长才算。5 秒长按提前结束记为 [SettleReasons.ENDED_EARLY]，不算完成；
 *   该取值出现之前的历史记录仍是 "completed"，靠时长条件排除。
 * - 自由正计时：没有"跑满"，以 [FREE_MODE_MIN_COMPLETE_SECONDS] 为门槛。
 * - 中断（离开超时）一律不算。
 */
fun isCompletedSession(settleReason: String, plannedSeconds: Long, actualSeconds: Long): Boolean =
    SettleRules.isCompleted(settleReason, actualSeconds, plannedSeconds)
