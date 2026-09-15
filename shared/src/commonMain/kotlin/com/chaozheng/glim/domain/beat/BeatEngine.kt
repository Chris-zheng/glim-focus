package com.chaozheng.glim.domain.beat

import com.chaozheng.glim.domain.focus.isSelectableDuration
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.model.SkinIds

/**
 * 节拍引擎 —— **全部是纯函数**。
 *
 * 两条纪律：
 * 1. 不读系统时间。所有"今天 / 第几天 / 几点"都由 [BeatInput] 注入，
 *    所以每个分支都能在 commonTest 里被确定性地构造与断言。
 * 2. 不做 i18n。引擎只回答"是哪一天的哪个节拍、带什么数据"，
 *    文案由 UI 层映射到字符串资源（避免领域层依赖 Compose resources）。
 */
object BeatEngine {

    /** 第几天：首次使用当天 = 第 1 天 */
    fun dayNumber(firstDay: Long, today: Long): Long = today - firstDay + 1L

    /** 第几天对应哪个节拍。D1 与 D8+ 返回 null（交回 tips 轮换）。 */
    fun beatIdForDay(day: Long): String? = when (day) {
        2L -> BeatIds.D2_RESUME
        3L -> BeatIds.D3_FIRST
        4L -> BeatIds.D4_INSIGHT
        5L -> BeatIds.D5_MILESTONE
        6L -> BeatIds.D6_DAY
        7L -> BeatIds.D7_LETTER
        else -> null
    }

    /**
     * 今天该出哪个节拍。**最多一个**，且任何一环不成立就返回 null。
     *
     * 返回 null 时调用方回退到主页现有的 tips 轮换 —— 节拍是叠加，
     * 不是替换：关掉所有开关、或过了第 7 天，产品行为与现在完全一致。
     */
    fun decide(input: BeatInput): Beat? {
        val id = beatIdForDay(dayNumber(input.firstDay, input.today)) ?: return null
        if (id !in input.enabledIds) return null
        if (id in input.consumed) return null

        return when (id) {
            // D2 需要一次真实发生过的上次专注；没有就交回 tips
            BeatIds.D2_RESUME ->
                resumeCandidate(input.sessions)?.let { Beat.ResumeLastBeat(it) }

            BeatIds.D3_FIRST ->
                Beat.FirstSmallThing(totalMinutes = input.totalSeconds / 60L)

            BeatIds.D4_INSIGHT ->
                pickInsight(input.sessions)?.let { Beat.InsightBeat(it) }

            BeatIds.D5_MILESTONE ->
                nextMilestone(
                    totalSeconds = input.totalSeconds,
                    completedMinutes = input.completedMinutes,
                    ownedSkinIds = input.ownedSkinIds,
                )?.let { Beat.MilestoneBeat(it) }

            BeatIds.D6_DAY -> {
                val entries = dayTimeline(input.sessions, input.dayStart, input.dayEndExclusive)
                if (entries.isEmpty()) null else Beat.CatDayBeat(entries)
            }

            // D7 说的是"它给你写了第一封信"。信要有话可写 —— 一次专注都没有就没有信，
            // 这时不说。有专注时仍需协调器确认信真的写出来了（BeatCoordinator）。
            BeatIds.D7_LETTER ->
                if (input.sessions.isEmpty()) null else Beat.FirstLetterBeat

            else -> null
        }
    }

    /**
     * D2：上一次专注。短于 [minActualSeconds] 的尝试不算"上次"。
     *
     * 回声用它的**实际时长**；只有计划时长是设置页里选得到的一档时才可一键复刻 ——
     * 第 2 天的"上次"往往就是首轮的 5 分钟，而之后的设置页没有 5 分钟这一档。
     */
    fun resumeCandidate(sessions: List<SessionFact>, minActualSeconds: Long = 60L): ResumeLast? {
        val last = sessions
            .filter { it.actualSeconds >= minActualSeconds }
            .maxByOrNull { it.startedAt }
            ?: return null
        return ResumeLast(
            intentId = last.intentId,
            plannedSeconds = last.plannedSeconds,
            actualSeconds = last.actualSeconds,
            canResume = isSelectableDuration(last.plannedSeconds),
        )
    }

    /** 本地小时 → 时段。边界写死在这里，UI 只负责把枚举翻成文案。 */
    fun partOf(hourOfDay: Int): DayPart = when (hourOfDay) {
        in 5..11 -> DayPart.MORNING
        in 12..17 -> DayPart.AFTERNOON
        in 18..23 -> DayPart.EVENING
        else -> DayPart.NIGHT   // 0–4
    }

    /**
     * D4：从历史会话的小时分布推个性化洞察。
     *
     * 两条闸门都是为了"不撒谎"：
     * - 样本少于 [minSessions] 条不给洞察 —— 两次深夜专注推不出"你是夜猫子"。
     * - 占比不到 [minShareBp]（万分比，默认 40%）不给洞察 —— 四个时段平均分布时，
     *   说"你更喜欢晚上"只是把噪声说成了规律。
     */
    fun pickInsight(
        sessions: List<SessionFact>,
        minSessions: Int = 5,
        minShareBp: Int = 4000,
        minActualSeconds: Long = 60L,
    ): Insight? {
        val usable = sessions.filter { it.actualSeconds >= minActualSeconds }
        if (usable.size < minSessions) return null

        val byPart = mutableMapOf<DayPart, Long>()
        val countByPart = mutableMapOf<DayPart, Int>()
        for (s in usable) {
            val part = partOf(s.hourOfDay)
            byPart[part] = (byPart[part] ?: 0L) + s.actualSeconds
            countByPart[part] = (countByPart[part] ?: 0) + 1
        }
        val total = byPart.values.sum()
        if (total <= 0L) return null

        val winner = byPart.entries.maxByOrNull { it.value } ?: return null
        val shareBp = winner.value * 10_000L / total
        if (shareBp < minShareBp) return null

        return Insight(
            part = winner.key,
            minutes = winner.value / 60L,
            sessions = countByPart[winner.key] ?: 0,
        )
    }

    /**
     * 时长型皮肤的阈值。
     *
     * 前三个直接取自 [SkinCatalog.commonThresholdSeconds]（不复制），
     * 后两个传奇款只在成就页里出现过，这里按同样的数值声明，
     * 改动时对着 `AchievementScreen.skinProgress` 的 target 核对 ——
     * 这是刻意的重复：去抽公共表就要动现有解锁逻辑，而那条线这次不碰。
     */
    private val TIME_TARGETS: List<Pair<String, Long>> = listOf(
        SkinIds.ORANGE to (SkinCatalog.commonThresholdSeconds(SkinIds.ORANGE) ?: 3L * 3600),
        SkinIds.AMERICAN_SHORTHAIR to (SkinCatalog.commonThresholdSeconds(SkinIds.AMERICAN_SHORTHAIR) ?: 10L * 3600),
        SkinIds.CHINCHILLA to (SkinCatalog.commonThresholdSeconds(SkinIds.CHINCHILLA) ?: 30L * 3600),
        SkinIds.DEEP_SEA to 100L * 3600,
        SkinIds.ANGEL to 200L * 3600,
    )

    /**
     * D5：下一个目标。
     *
     * 一个刻意的偏向：**还没"养大"之前，下一个目标不是皮肤，而是长大**
     * （成猫需要 90 完成分钟）。第 5 天的新用户累计专注往往还不到 1 小时，
     * 此时告诉他"再专注 175 分钟可解锁橘猫"是个到不了的目标 ——
     * 目标梯度的要点是"跳一跳够得着"，不是把最远的那面旗指给他。
     *
     * "养大"用猫咪档案里的 [completedMinutes]，与成长判定同源；
     * 不从会话记录重算 —— 长按提前结束的会话也记为 "completed"，重算会少报还差的分钟。
     */
    fun nextMilestone(
        totalSeconds: Long,
        completedMinutes: Long,
        ownedSkinIds: Set<String>,
    ): MilestoneTarget? {
        if (!SkinCatalog.canUnlockSkins(completedMinutes)) {
            return MilestoneTarget(
                skinId = "",
                unlockKey = UNLOCK_ADULT,
                targetSeconds = SkinCatalog.ADULT_COMPLETED_MINUTES * 60L,
                currentSeconds = completedMinutes * 60L,
            )
        }

        val pending = TIME_TARGETS
            .filter { (skinId, _) -> skinId !in ownedSkinIds }
            .sortedBy { (_, target) -> target }
        if (pending.isEmpty()) return null

        val (skinId, target) = pending.firstOrNull { (_, t) -> totalSeconds < t } ?: pending.first()
        return MilestoneTarget(
            skinId = skinId,
            unlockKey = SkinCatalog.byId(skinId)?.unlockKey ?: "",
            targetSeconds = target,
            currentSeconds = totalSeconds,
        )
    }

    /** "养大"这一档在皮肤目录里没有对应 unlockKey，单独给一个 UI 分支用 */
    const val UNLOCK_ADULT = "unlock_adult"

    /** D6：今天的时间线（按开始时刻升序） */
    fun dayTimeline(
        sessions: List<SessionFact>,
        dayStart: Long,
        dayEndExclusive: Long,
    ): List<TimelineEntry> = sessions
        .filter { it.startedAt >= dayStart && it.startedAt < dayEndExclusive && it.actualSeconds > 0L }
        .sortedBy { it.startedAt }
        .map { TimelineEntry(startedAt = it.startedAt, minutes = it.actualSeconds / 60L, intentId = it.intentId) }
}
