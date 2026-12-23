package com.chaozheng.glim.domain.focus

import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.domain.diary.DiaryGenerator
import com.chaozheng.glim.domain.diary.LetterGenerator
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.model.Rarity
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.util.DAY_MS
import com.chaozheng.glim.util.contentLanguage
import com.chaozheng.glim.util.epochDayOf
import com.chaozheng.glim.util.nowMillis
import com.chaozheng.glim.util.startOfDayMillis
import com.chaozheng.glim.util.startOfTodayMillis
import com.chaozheng.glim.util.todayDateString
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.uuid.Uuid

/** 一次专注的结果（用于结算 UI） */
data class FocusResult(
    val actualSeconds: Long,
    val expEarned: Int,
    val unlockedSkinId: String?,
    val completed: Boolean = false,      // 是否判为"完成"（决定成长/仪式，也决定结算文案口径）
    val isFirstFocus: Boolean = false,   // 首次专注完成 → 触发睁眼时刻
    val interrupted: Boolean = false,    // 被见证：离开超时结算
    val interruptedToday: Int = 0,       // 当日中断次数（≥3 → 蹭手）
    /**
     * 本次是否把猫推过了形态档位 —— 结算页的全屏「它长大了」揭晓只认它。
     *
     * 必须由结算自己算（那时 before/after 完成分钟数都在手上），不能在 UI 侧
     * 用「开表时记下的档位」跟「现在的档位」比：一键开始的路径上，开表发生在
     * cat 的 Flow 首次发射之前，记下的那个值恒为 1，于是每次结算都判成长大了。
     * 见 [GrowthAdvance]。
     */
    val formAdvanced: Boolean = false,
    /** 结算后的形态档位。结算场景与过渡图用它，避免 UI 侧 cat 尚未刷新时画成上一档 */
    val formLevel: Int = 1,
    /**
     * 结算后猫的外观 —— 当前皮肤与是否已睁眼。
     *
     * 和 [formLevel] 同一个理由，而且是同一个坑的另外一半（2026-12-22 补）：
     * 结算页画哪只猫由 (formLevel, awakened, skinId) 三者共同决定，此前只有
     * formLevel 走结算结果，另外两个在 UI 侧读 `catRepository.observeCat()`。
     * 那个 Flow 的类型是 `Flow<CatProfileEntity?>` —— 档案行还没建、或首次发射
     * 尚未到达时它给的就是 null，于是 UI 侧 `cat?.currentSkinId ?: MAINE_COON`
     * 与 `cat?.awakened ?: false` **一起**退回默认值。
     *
     * 后果：用户明明穿着某款皮肤，结算页却画出月亮上那只闭眼小猫
     * （`skinId` 认不出 → 回落形态图，`awakened` 又是 false → `cat_eyes_closed`），
     * 而首页因为是另一处独立收集、早就发射过了，显示完全正常。
     *
     * 三个值必须同源。结算时 `catRepository.getOrCreate()` 手上就是权威的那一份，
     * 在这里带出去，UI 侧不再有机会猜。
     */
    val skinId: String = SkinIds.MAINE_COON,
    val awakened: Boolean = false,
    /** 本次猫写下的那句话（已落进日记）；结算页与分享卡用它，而不是通用标语 */
    val sentence: String? = null,
    /** 这句话对应的日记日期（yyyy-MM-dd）；用户给今天留言时用它定位 */
    val diaryDate: String? = null,
)

/** 自由正计时判定为"完成"的最低时长（秒）。调整此值即可整体收紧/放宽成长与仪式门槛。 */
const val FREE_MODE_MIN_COMPLETE_SECONDS = 5L * 60

/** 经验规则：1 EXP / 分钟，向下取整，至少 1 */
object ExpRules {
    fun expFor(actualSeconds: Long): Int = (actualSeconds / 60).toInt().coerceAtLeast(1)
}

/**
 * 专注会话管理：结算 → 落库 → 猫咪 EXP → 皮肤解锁
 * 会话幂等键：UUID（同步地基：跨端不重不漏）
 */
class FocusSessionManager(
    private val focusRepository: FocusRepository,
    private val catRepository: CatRepository,
    private val skinRepository: SkinRepository,
    private val diaryRepository: com.chaozheng.glim.data.DiaryRepository,
    private val letterRepository: com.chaozheng.glim.data.LetterRepository,
) {
    suspend fun settleAndRecord(
        startedAtMillis: Long,
        plannedSeconds: Long,
        intentId: String?,
        settleReason: String = SettleReasons.COMPLETED,
        endedAtMillis: Long = nowMillis(),
    ): FocusResult {
        // 倒计时最多计到计划终点：25 分钟的会话熄屏 40 分钟才回来，仍记 25 分钟
        val endedAt = FocusTimer.cappedEndedAt(startedAtMillis, plannedSeconds, endedAtMillis)
        val actualSeconds = ((endedAt - startedAtMillis) / 1000).coerceAtLeast(1)

        // 完成制判定抽到 SettleRules（纯函数，便于单测穷举各分支）。
        // 注意：长按主动结束的 settleReason 是 ENDED_EARLY，因此 completed 必然为 false。
        val completed = SettleRules.isCompleted(settleReason, actualSeconds, plannedSeconds)

        val interrupted = SettleRules.isInterrupted(settleReason)
        val interruptedToday = if (interrupted) {
            // countInterruptedSince 统计的是本次写入前的历史；当前这次也要算进“第 N 次”。
            focusRepository.countInterruptedSince(startOfTodayMillis()) + 1
        } else {
            0
        }
        // 首次完成（睁眼时刻 / 登录提醒触发点）
        val isFirstFocus = completed && focusRepository.countCompleted() == 0

        // 日记判定（E-01）：本次前是否首次使用该意图 / 是否破最长纪录
        val isFirstIntent = completed && intentId != null &&
            focusRepository.countCompletedByIntent(intentId) == 0
        val maxBefore = focusRepository.maxSeconds()
        val isRecord = completed && actualSeconds > maxBefore

        val exp = ExpRules.expFor(actualSeconds)
        val sessionId = Uuid.random().toString()

        focusRepository.recordSession(
            FocusSessionEntity(
                id = sessionId,
                startedAt = startedAtMillis,
                endedAt = endedAt,
                plannedSeconds = plannedSeconds,
                actualSeconds = actualSeconds,
                intentId = intentId,
                expEarned = exp,
                updatedAt = endedAt,
                settleReason = settleReason,
            )
        )

        // 猫咪日记（E-01）：结算后生成当日记录（含中断/未完成——它是"记得"而非"评判"）
        // 必须是应用内所选语言，不是系统语言 —— 见 contentLanguage() 的说明
        val lang = contentLanguage()
        val sentence = DiaryGenerator.generate(
            startedAt = startedAtMillis,
            endedAt = endedAt,
            actualSeconds = actualSeconds,
            intentId = intentId,
            completed = completed,
            interrupted = interrupted,
            isFirstIntent = isFirstIntent,
            isRecord = isRecord,
            lang = lang,
        )
        val diaryDate = todayDateString()
        if (sentence != null) {
            // 同一天第二次专注会覆盖 sentence，但必须保留用户自己写的 note ——
            // 用户的那句话不能被猫的下一句话冲掉。
            val existingNote = diaryRepository.byDate(diaryDate)?.note
            diaryRepository.upsert(
                com.chaozheng.glim.model.CatDiaryEntity(
                    id = diaryDate,
                    date = diaryDate,
                    sentence = sentence,
                    sessionId = sessionId,
                    updatedAt = endedAt,
                    note = existingNote,
                )
            )
        }

        // 灯下信（E-04）：周日结算后生成本周信。
        // 另有启动补生成兜底 —— 见 ensureLetterFor()。
        if (isSunday(endedAt)) {
            writeLetterFor(endedAt, lang)
        }

        // 猫咪：EXP（累计）+ 完成制成长（仅完成会话计入形态升级）+ 睁眼
        val cat = catRepository.getOrCreate()
        val newExp = cat.exp + exp
        val newCompletedMinutes = if (completed) {
            cat.completedMinutes + actualSeconds / 60
        } else {
            cat.completedMinutes
        }
        val newFormLevel = SkinCatalog.formFromCompletedMinutes(newCompletedMinutes)
        // 「它长大了吗」在此判定：before / after 完成分钟数都在手上，不经过 Compose 时序。
        val formAdvanced = GrowthAdvance.advanced(cat.completedMinutes, newCompletedMinutes)
        // 结算后的外观，和 formLevel 同源带给 UI —— 理由见 FocusResult.skinId
        val newAwakened = cat.awakened || completed
        catRepository.update(
            cat.copy(
                exp = newExp,
                completedMinutes = newCompletedMinutes,
                formLevel = newFormLevel,
                awakened = newAwakened,  // 首次完成 → 睁眼
                lastIntentId = intentId, // 记忆上次意图
                updatedAt = endedAt,
            )
        )

        // 皮肤解锁：先普通（时长），再稀有/传说（行为成就）；Pro 皮肤由 FeatureFlags 控制展示。
        // 成年（成猫）之前一律不解锁 —— 先把它养大，再谈给它换装；
        // 顺序反过来会把成长线和收集线搅在一起，两头都体会不到。
        val adult = SkinCatalog.canUnlockSkins(newCompletedMinutes)
        val unlocked = if (adult) unlockCommonSkins() ?: unlockRareAndLegend() else null
        if (!adult) ensureDefaultFormOwned()

        // 桌面小组件轻量快照同步（WidgetKit / Android Glance / AppWidget）。
        // 小组件属于 Glim+：未解锁时 widgetSnapshotFor 会把数据整个清空，
        // 共享容器里不留任何真实数字（否则退款的人桌面上还停着上周的记录）。
        com.chaozheng.glim.domain.widget.syncWidget(
            com.chaozheng.glim.domain.widget.widgetSnapshotFor(
                data = com.chaozheng.glim.domain.widget.WidgetSnapshot(
                    todayMinutes = (focusRepository.todaySeconds(startOfDayMillis(endedAt)) / 60).toInt(),
                    formLevel = newFormLevel,
                    catName = cat.name.orEmpty(),
                    awakened = newAwakened,
                    todaySentence = sentence.orEmpty(),
                    activeDays = focusRepository.activeDays(),
                    lastUpdatedMillis = endedAt,
                    snapshotEpochDay = epochDayOf(endedAt),
                    skinId = cat.currentSkinId,
                ),
                isPro = com.chaozheng.glim.domain.pro.Entitlements.isPro(),
            )
        )

        return FocusResult(
            actualSeconds = actualSeconds,
            expEarned = exp,
            completed = completed,
            unlockedSkinId = unlocked,
            isFirstFocus = isFirstFocus,
            interrupted = interrupted,
            interruptedToday = interruptedToday,
            formAdvanced = formAdvanced,
            formLevel = newFormLevel,
            skinId = cat.currentSkinId,
            awakened = newAwakened,
            sentence = sentence,
            diaryDate = if (sentence != null) diaryDate else null,
        )
    }

    /** 缅因猫本体不是收集品，是猫自己 —— 任何阶段都得拥有，否则没有外观可显示 */
    private suspend fun ensureDefaultFormOwned() {
        if (SkinIds.MAINE_COON !in skinRepository.ownedIds()) {
            skinRepository.unlock(SkinIds.MAINE_COON)
        }
    }

    private suspend fun unlockCommonSkins(): String? {
        ensureDefaultFormOwned()
        val owned = skinRepository.ownedIds()
        val totalSeconds = focusRepository.totalSeconds()
        for (spec in SkinCatalog.all) {
            if (spec.isDefaultForm || spec.isPro || spec.rarity != Rarity.COMMON) continue
            val threshold = SkinCatalog.commonThresholdSeconds(spec.id) ?: continue
            if (totalSeconds >= threshold && spec.id !in owned) {
                skinRepository.unlock(spec.id)
                return spec.id
            }
        }
        return null
    }

    /**
     * 稀有/传说皮肤解锁（《皮肤图鉴》§三）：行为习惯成就 + 高阶里程碑。
     * 条件与成就页进度条共用 SkinCatalog 数据源，保证"进度满必解锁"。
     */
    private suspend fun unlockRareAndLegend(): String? {
        val owned = skinRepository.ownedIds()
        val activeDays = focusRepository.activeDays()
        val now = nowMillis()
        for (spec in SkinCatalog.all) {
            if (spec.isDefaultForm || spec.isPro || spec.rarity == Rarity.COMMON) continue
            if (spec.id in owned) continue
            val met = when (spec.id) {
                SkinIds.COFFEE_MASTER -> focusRepository.countCompletedByIntent("deep_work") >= 20
                SkinIds.FOCUS_BUDDY -> focusRepository.countCompleted() >= 50
                SkinIds.MISTY_NIGHT -> focusRepository.nightSecondsSince(0L, 20, 6) >= 20 * 3600
                SkinIds.MORNING_GLORY -> focusRepository.morningDaysSince(0L, 6, 9) >= 15
                SkinIds.RHYTHM -> activeDays >= 7
                SkinIds.SCHOLAR -> focusRepository.countCompletedByIntent("study") >= 15
                SkinIds.MASTER -> focusRepository.countCompletedByIntent("deep_work") >= 30
                SkinIds.BOOKISH -> focusRepository.countCompletedByIntent("reading") >= 15
                SkinIds.GEEK -> focusRepository.countCompletedByIntent("coding") >= 15
                SkinIds.MUSE -> focusRepository.countCompletedByIntent("creative") >= 15
                SkinIds.ZEN -> focusRepository.countCompletedByIntent("meditation") >= 15
                SkinIds.DEEP_SEA -> focusRepository.totalSeconds() >= 100 * 3600
                SkinIds.LIGHTNING -> focusRepository.todaySeconds(now - 7L * DAY_MS) >= 35 * 3600
                SkinIds.TIME_KEEPER -> activeDays >= 30
                SkinIds.ANGEL -> focusRepository.totalSeconds() >= 200 * 3600
                // 收藏家封顶：除本体与它自己之外全部到手
                SkinIds.PHOENIX -> SkinCatalog.all
                    .filterNot { it.isDefaultForm || it.id == SkinIds.PHOENIX }
                    .all { it.id in owned }
                else -> false
            }
            if (met) {
                skinRepository.unlock(spec.id)
                return spec.id
            }
        }
        return null
    }

    /**
     * 生成并写入 [anyMillisInWeek] 所在那一周的信。
     * 结算与启动补生成共用，避免两处逻辑漂移。
     */
    private suspend fun writeLetterFor(anyMillisInWeek: Long, lang: String) {
        val catNow = catRepository.getOrCreate()
        val weekStartMs = weekStartMillis(anyMillisInWeek)
        val weekCount = focusRepository.countSince(weekStartMs)
        val activeDays = focusRepository.dailySecondsSince(weekStartMs).size
        val absentDays = (7 - activeDays).coerceAtLeast(0)
        val content = LetterGenerator.generate(
            count = weekCount,
            maxSeconds = focusRepository.maxSeconds(),
            absentDays = absentDays,
            catName = catNow.name,
            lang = lang,
        )
        letterRepository.upsert(
            com.chaozheng.glim.model.CatLetterEntity(
                id = weekStartDateString(anyMillisInWeek),
                weekStart = weekStartDateString(anyMillisInWeek),
                content = content,
                updatedAt = anyMillisInWeek,
            )
        )
    }

    /**
     * 启动时补生成"上一周"的信（若尚未生成且那周确实有专注记录）。
     *
     * 此前灯下信只在"周日完成一次专注"时生成，但信的内容恰恰是写给
     * 那周很少来的人的（"周五你没来，我猜你很忙"）——
     * 而这些人最不可能在周日专注，**最需要这封信的人反而收不到**。
     * 周日本身也是很多人不工作的日子，这个前提本就偏。
     *
     * 补生成放在启动而非定时任务：灯下信的定位是"打开时发现有封信"，
     * 不是即时通知，无需平台调度。
     */
    suspend fun ensureLastWeekLetter(lang: String) {
        val lastWeekMs = nowMillis() - 7L * DAY_MS
        val weekStart = weekStartDateString(lastWeekMs)
        if (letterRepository.exists(weekStart)) return
        // 那周没有任何专注记录就不写信 —— 无话可说时不硬凑
        val weekStartMs = weekStartMillis(lastWeekMs)
        if (focusRepository.countSince(weekStartMs) == 0) return
        writeLetterFor(lastWeekMs, lang)
    }

    /**
     * D7「第一封信」的兑现：第七天打开主页时调用，保证至少有一封信可看。
     *
     * 为什么需要：引导里预告了"第七天，它会写给你第一封信"，但信原本按自然周生成
     * （周日结算时写本周、启动时补上一周）。周一开始用的人，第七天正是同一周的周日，
     * 那一刻还没有任何一封信 —— 主页说"它给你写了第一封信"，日记里却是空的。
     *
     * 顺序：先走与启动相同的"补上一周"（同一入口；与启动时的调用竞速也只是同 id 覆盖）；
     * 仍然没有信、而本周有专注记录，就把本周的信提前写出来。
     * 周日结算时会按同一个 id 重写，内容随本周后续专注更新，不会出现两封。
     *
     * @return 调用后是否有信可看。本周与上周都没有专注时返回 false（无话可说时不硬凑）。
     */
    suspend fun ensureFirstLetter(lang: String): Boolean {
        ensureLastWeekLetter(lang)
        if (letterRepository.hasAny()) return true
        val now = nowMillis()
        if (focusRepository.countSince(weekStartMillis(now)) == 0) return false
        writeLetterFor(now, lang)
        return true
    }

    /**
     * 补录一条未结算的活跃会话（进程被系统杀掉后）。
     *
     * 判定本身在 [SessionRecovery.decide]（纯函数，可穷举单测）；这里只负责
     * **幂等**与落库：同一条记录可能被启动补录与"保存前兜底"先后碰到，
     * 而 `settleAndRecord` 每次都会生成新的 sessionId，所以用 startedAt 查重。
     *
     * @return 已落库的结算结果；未达补录门槛、或这条已经落过库时返回 null。
     */
    suspend fun recoverActiveSession(active: ActiveSession, nowMillis: Long): FocusResult? {
        val decision = SessionRecovery.decide(active, nowMillis) ?: return null
        if (focusRepository.countByStartedAt(active.startedAtMillis) > 0) return null
        return settleAndRecord(
            startedAtMillis = active.startedAtMillis,
            plannedSeconds = active.plannedSeconds,
            intentId = active.intentId,
            settleReason = decision.settleReason,
            endedAtMillis = decision.endedAtMillis,
        )
    }

}

/** 是否周日（灯下信生成日） */
private fun isSunday(epochMillis: Long): Boolean =
    Instant.fromEpochMilliseconds(epochMillis)
        .toLocalDateTime(TimeZone.currentSystemDefault()).dayOfWeek == DayOfWeek.SUNDAY

/** 本周一 00:00 的 epoch 毫秒 */
private fun weekStartMillis(epochMillis: Long): Long {
    val zone = TimeZone.currentSystemDefault()
    val dt = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone)
    val monday = dt.date.minus((dt.dayOfWeek.isoDayNumber - 1).toLong(), DateTimeUnit.DAY)
    return monday.atStartOfDayIn(zone).toEpochMilliseconds()
}

/** 本周一日期字符串（yyyy-MM-dd，灯下信主键） */
private fun weekStartDateString(epochMillis: Long): String {
    val zone = TimeZone.currentSystemDefault()
    val dt = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone)
    return dt.date.minus((dt.dayOfWeek.isoDayNumber - 1).toLong(), DateTimeUnit.DAY).toString()
}
