package com.chaozheng.glim.domain.beat

import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.domain.focus.isCompletedSession
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.util.DAY_MS
import com.chaozheng.glim.util.localHourOf
import com.chaozheng.glim.util.startOfTodayMillis
import com.chaozheng.glim.util.todayEpochDay

/**
 * 节拍与现有数据/偏好之间的唯一胶水层。
 *
 * 分层理由：纯判定在 [BeatEngine]（可单测、无依赖），
 * 这里只做"取数据 → 调引擎 → 兑现 D7 的信 → 记消费"，任何一条数据拿不到都不抛异常，
 * 而是让引擎返回 null、主页回退到 tips。
 */
class BeatCoordinator(
    private val focusRepository: FocusRepository,
    private val skinRepository: SkinRepository,
    private val catRepository: CatRepository,
    /**
     * D7 的兑现：保证第七天打开时真的有一封信可看（见 FocusSessionManager.ensureFirstLetter）。
     * 返回 false（写不出信）时 D7 不显示、也不消费 —— 不能说"它给你写了信"而日记里是空的。
     */
    private val ensureFirstLetter: suspend () -> Boolean,
    private val store: BeatStore = PrefsBeatStore,
    private val enabledIds: Set<String> = enabledBeatIds(),
) {

    /**
     * 今天该显示的节拍；没有就返回 null（调用方回退到 tips 轮换）。
     *
     * 首次调用会写入"首次使用日"并返回 null —— 第 1 天本来就没有节拍
     * （D1 是既有的首轮体验），这样锚点也从第一次打开算起，不需要额外埋点。
     */
    suspend fun currentBeat(
        today: Long = todayEpochDay(),
        dayStart: Long = startOfTodayMillis(),
    ): Beat? {
        val firstDay = store.firstDay()
        if (firstDay == null) {
            store.setFirstDay(today)
            return null
        }

        // 今天没有节拍、没开、或已经说过 —— 这些不用查库就能判定，大多数打开都止步于此
        val todayId = BeatEngine.beatIdForDay(BeatEngine.dayNumber(firstDay, today)) ?: return null
        val consumed = store.consumed()
        if (todayId !in enabledIds || todayId in consumed) return null

        val input = BeatInput(
            firstDay = firstDay,
            today = today,
            consumed = consumed,
            enabledIds = enabledIds,
            sessions = focusRepository.allSessions().map { it.toFact() },
            ownedSkinIds = skinRepository.ownedIds().toSet(),
            totalSeconds = focusRepository.totalSeconds(),
            completedMinutes = catRepository.getOrCreate().completedMinutes.toLong(),
            dayStart = dayStart,
            dayEndExclusive = dayStart + DAY_MS,
        )
        val beat = BeatEngine.decide(input) ?: return null
        if (beat is Beat.FirstLetterBeat && !ensureFirstLetter()) return null
        return beat
    }

    /** 显示过即消费：节拍是一次性的，明天不会再出现 */
    fun markConsumed(beatId: String) = store.markConsumed(beatId)
}

private fun FocusSessionEntity.toFact(): SessionFact = SessionFact(
    startedAt = startedAt,
    hourOfDay = localHourOf(startedAt),
    plannedSeconds = plannedSeconds,
    actualSeconds = actualSeconds,
    intentId = intentId,
    completed = isCompletedSession(settleReason, plannedSeconds, actualSeconds),
)

/**
 * 逐个放量用的开关集合。
 *
 * 建议的上线顺序：先开 D2 / D5 / D7（回归摩擦、目标梯度、预约式承诺），
 * 其余按数据逐步开 —— 六个一起上就分不清是哪一个在起作用。
 */
fun enabledBeatIds(): Set<String> = buildSet {
    if (FeatureFlags.BEAT_D2_RESUME) add(BeatIds.D2_RESUME)
    if (FeatureFlags.BEAT_D3_FIRST) add(BeatIds.D3_FIRST)
    if (FeatureFlags.BEAT_D4_INSIGHT) add(BeatIds.D4_INSIGHT)
    if (FeatureFlags.BEAT_D5_MILESTONE) add(BeatIds.D5_MILESTONE)
    if (FeatureFlags.BEAT_D6_DAY) add(BeatIds.D6_DAY)
    if (FeatureFlags.BEAT_D7_LETTER) add(BeatIds.D7_LETTER)
}
