package com.chaozheng.glim.domain.beat

/**
 * D1–D7 每日节拍 · 数据模型。
 *
 * 这个包只做一件事：**在第 2–7 天里，每天给用户一个"只有今天才有"的东西**。
 *
 * 为什么需要它：D1 有一次性的情感峰值（睁眼时刻 + 命名），D2 之后什么都没有了，
 * 而习惯类产品的流失恰好集中在"第一次体验结束后的那个空档"。existing 的
 * 主页 tips 轮换是**内容变化**（五句话轮着说），读两遍就免疫；节拍是**机制**：
 * 每天都有一件只发生一次的事。
 *
 * 设计约束（来自发布纪律）：
 * - 不碰 Room schema。已消费状态存 prefs（见 [BeatStore]）。
 * - 判定逻辑必须是纯函数（见 [BeatEngine]），时间由调用方注入。
 * - 某一天只返回**一个** beat；已消费或超出 D7 一律返回 null，
 *   调用方（主页）回退到现有的 tips 轮换 —— 不推翻既有行为。
 */

/** 节拍 id：既进 prefs 的已消费列表，也是埋点事件名的中段（beat_<id>_shown） */
object BeatIds {
    const val D2_RESUME = "d2_resume"
    const val D3_FIRST = "d3_first"
    const val D4_INSIGHT = "d4_insight"
    const val D5_MILESTONE = "d5_milestone"
    const val D6_DAY = "d6_day"
    const val D7_LETTER = "d7_letter"
}

/** D1 是既有的首轮体验（睁眼 + 命名），节拍从第 2 天开始；第 8 天起交回 tips */
const val BEAT_FIRST_DAY = 2L
const val BEAT_LAST_DAY = 7L

const val DAY_MS = 86_400_000L

/** 一次专注的只读快照。引擎不碰 Entity，也不碰系统时间。 */
data class SessionFact(
    /** 开始时刻（毫秒）。仅用于展示与排序 */
    val startedAt: Long,
    /** 开始时在本地时区的小时（0–23），由调用方用 Clock 注入 —— 引擎不做时区换算 */
    val hourOfDay: Int,
    val plannedSeconds: Long,
    val actualSeconds: Long,
    val intentId: String?,
    /** 是否"完成"。与结算同一口径（isCompletedSession）：长按提前结束不算完成 */
    val completed: Boolean,
)

/** 一天里的时段。文案由 UI 层映射到字符串资源，引擎不持有任何 i18n。 */
enum class DayPart { MORNING, AFTERNOON, EVENING, NIGHT }

/** D4：从历史会话的小时分布推出来的洞察 */
data class Insight(val part: DayPart, val minutes: Long, val sessions: Int)

/** D5：下一个可解锁的"时长型"皮肤。只做展示，不改任何解锁逻辑。 */
data class MilestoneTarget(
    val skinId: String,
    val unlockKey: String,
    val targetSeconds: Long,
    val currentSeconds: Long,
) {
    val remainingSeconds: Long get() = (targetSeconds - currentSeconds).coerceAtLeast(0L)
    val reached: Boolean get() = currentSeconds >= targetSeconds
}

/** D6：猫的一天里的一条 */
data class TimelineEntry(val startedAt: Long, val minutes: Long, val intentId: String?)

/** D2：上一次专注 */
data class ResumeLast(
    val intentId: String?,
    val plannedSeconds: Long,
    /** 实际坐了多久 —— 回声只说这个（被中断的会话、自由计时都按实际时长） */
    val actualSeconds: Long,
    /**
     * 能否一键复刻：计划时长必须是设置页里选得到的一档（isSelectableDuration）。
     * 首轮的 5 分钟、自由计时都选不到 —— 这时只显示回声，不给「和上次一样」。
     */
    val canResume: Boolean,
)

/** 节拍引擎的输出。sealed + 每个分支带 id，保证"一天只有一个"可被断言。 */
sealed interface Beat {
    val id: String

    /** D2：打开时的记忆回声 + 一键「和上次一样」（仅当 [ResumeLast.canResume]） */
    data class ResumeLastBeat(val last: ResumeLast) : Beat {
        override val id: String get() = BeatIds.D2_RESUME
    }

    /** D3：今天它学会了一件小事 + 第一小时的进度（展示口径，不含任何新解锁） */
    data class FirstSmallThing(val totalMinutes: Long, val firstHourMinutes: Long = 60L) : Beat {
        override val id: String get() = BeatIds.D3_FIRST
        val reachedFirstHour: Boolean get() = totalMinutes >= firstHourMinutes
        val minutesToFirstHour: Long get() = (firstHourMinutes - totalMinutes).coerceAtLeast(0L)
    }

    /** D4：个性化洞察（"你在晚上更容易专注"） */
    data class InsightBeat(val insight: Insight) : Beat {
        override val id: String get() = BeatIds.D4_INSIGHT
    }

    /** D5：目标梯度 —— 下一个可解锁皮肤 + 还差多少 */
    data class MilestoneBeat(val target: MilestoneTarget) : Beat {
        override val id: String get() = BeatIds.D5_MILESTONE
    }

    /** D6：猫的一天（今天的时间线） */
    data class CatDayBeat(val entries: List<TimelineEntry>) : Beat {
        override val id: String get() = BeatIds.D6_DAY
        val totalMinutes: Long get() = entries.sumOf { it.minutes }
    }

    /**
     * D7：第一封灯下信 —— 一件被预告过的约会。
     * 引擎只在至少有一次专注时给出它；真正显示前还要由协调器确认信确实写出来了。
     */
    data object FirstLetterBeat : Beat {
        override val id: String get() = BeatIds.D7_LETTER
    }
}

/**
 * 一键「和上次一样」要预填什么。
 *
 * 只带"选择"，不带"开始"：真正开始专注仍然走主页既有的
 * `onStartFocus → FocusScreen` 路径，节拍不碰计时与结算。
 */
data class FocusPrefill(
    val intentId: String?,
    val plannedSeconds: Long,
)

/** 引擎的全部输入。显式列出，方便单测构造。 */
data class BeatInput(
    /** 首次使用的 epochDay（本地日历） */
    val firstDay: Long,
    /** 今天的 epochDay */
    val today: Long,
    /** 已消费过的 beat id */
    val consumed: Set<String>,
    /** 当前打开的 beat id（FeatureFlags 逐个放量） */
    val enabledIds: Set<String>,
    /** 全部会话（顺序不限，引擎自己排） */
    val sessions: List<SessionFact>,
    val ownedSkinIds: Set<String>,
    /** 累计专注秒数（皮肤时长门槛用的是这个口径，与成就页一致） */
    val totalSeconds: Long,
    /**
     * 猫咪档案里的完成分钟（CatProfileEntity.completedMinutes）——
     * 形态与"养大"的唯一口径。不从会话记录重新推算：那样容易和结算时的累计口径分叉。
     */
    val completedMinutes: Long,
    /** 今天的起止（本地日历），D6 用 */
    val dayStart: Long,
    val dayEndExclusive: Long,
)
