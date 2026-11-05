package com.chaozheng.glim.data

import com.chaozheng.glim.util.dayBucketShiftMillis
import kotlinx.coroutines.flow.first
import com.chaozheng.glim.model.CatDiaryEntity
import com.chaozheng.glim.model.CatLetterEntity
import com.chaozheng.glim.model.CatProfileEntity
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.model.SkinOwnershipEntity
import com.chaozheng.glim.util.nowMillis
import kotlinx.coroutines.flow.Flow

class FocusRepository(private val dao: FocusSessionDao) {
    fun observeSessions(): Flow<List<FocusSessionEntity>> = dao.observeAll()

    suspend fun byId(id: String): FocusSessionEntity? = dao.byId(id)

    /** 一次性取全量（导出用；observeAll 已按 startedAt 倒序且排除 tombstone） */
    suspend fun allSessions(): List<FocusSessionEntity> = dao.observeAll().first()

    /** 最近一条有效会话的计划时长；null = 从没专注过（设置页据此区分新用户与老用户） */
    suspend fun lastPlannedSeconds(): Long? = dao.lastPlannedSeconds()

    /** 今日专注分钟（流式） */
    fun observeTodaySeconds(dayStart: Long): Flow<Long> = dao.observeTotalSecondsSince(dayStart)

    suspend fun todaySeconds(dayStart: Long): Long = dao.totalSecondsSince(dayStart)

    suspend fun totalSeconds(): Long = dao.totalSeconds()

    /** 有专注记录的不同天数（累计，不要求连续） */
    suspend fun activeDays(): Int = dao.activeDays(dayBucketShiftMillis())

    suspend fun countSessions(): Int = dao.count()

    suspend fun countInterruptedSince(dayStart: Long): Int = dao.countInterruptedSince(dayStart)

    /** 完成制秒数（形态升级依据） */
    suspend fun completedSeconds(): Long = dao.completedSeconds()

    /** 已完成会话数（首次完成判定） */
    suspend fun countCompleted(): Int = dao.countCompleted()

    /** 每日专注秒数（热力图） */
    /**
     * 每日专注秒数。时区偏移在此统一注入 —— 分天必须按本地日历，
     * 否则与 startOfTodayMillis() 的口径差一天（详见 CatDiaryDao 上方注释）。
     */
    suspend fun dailySecondsSince(since: Long): List<DailyFocusSeconds> =
        dao.dailySecondsSince(since, dayBucketShiftMillis())

    /** 某时段会话数（周总结） */
    suspend fun countSince(since: Long): Int = dao.countSince(since)

    /** 某时段最常用意图（周总结） */
    suspend fun topIntentSince(since: Long): TopIntentRow? = dao.topIntentSince(since)

    /** 完成制会话数（按意图） */
    suspend fun countCompletedByIntent(intentId: String): Int = dao.countCompletedByIntent(intentId)

    /** 历史单次最长会话（日记破纪录判定） */
    suspend fun maxSeconds(): Long = dao.maxSeconds()

    /** 猜你（E-03）：某时段最常见的 意图×时长 */
    suspend fun guessByHourRange(hMin: Int, hMax: Int): GuessRow? = dao.guessByHourRange(hMin, hMax)

    /** 夜间累计秒 */
    suspend fun nightSecondsSince(since: Long, nightStartHour: Int, nightEndHour: Int): Long =
        dao.nightSecondsSince(since, nightStartHour, nightEndHour)

    /** 晨间开始去重天数 */
    suspend fun morningDaysSince(since: Long, startHour: Int, endHour: Int): Int =
        dao.morningDaysSince(since, startHour, endHour)

    suspend fun recordSession(session: FocusSessionEntity) = dao.upsert(session)

    /** 补录幂等用：这条 startedAt 是否已经有会话落库 */
    suspend fun countByStartedAt(startedAtMillis: Long): Int = dao.countByStartedAt(startedAtMillis)

    suspend fun sessionsChangedSince(since: Long): List<FocusSessionEntity> = dao.changedSince(since)
}

class CatRepository(private val dao: CatProfileDao) {
    fun observeCat(): Flow<CatProfileEntity?> = dao.observe()

    /** 懒创建默认猫咪档案（缅因猫 · 幼猫形态） */
    suspend fun getOrCreate(): CatProfileEntity =
        dao.get() ?: CatProfileEntity(updatedAt = nowMillis()).also { dao.upsert(it) }

    suspend fun update(profile: CatProfileEntity) = dao.upsert(profile)
}

class SkinRepository(private val dao: SkinOwnershipDao) {
    fun observeOwned(): Flow<List<SkinOwnershipEntity>> = dao.observeAll()

    suspend fun isOwned(skinId: String): Boolean = dao.byId(skinId) != null

    suspend fun ownedIds(): List<String> = dao.ownedIds()

    suspend fun unlock(skinId: String) = dao.upsert(
        SkinOwnershipEntity(skinId = skinId, unlockedAt = nowMillis(), updatedAt = nowMillis())
    )
}

/** 猫咪日记仓库（E-01）：纯本地，按日期倒序 */
class DiaryRepository(private val dao: CatDiaryDao) {
    fun observeAll(): Flow<List<CatDiaryEntity>> = dao.observeAll()

    suspend fun upsert(entry: CatDiaryEntity) = dao.upsert(entry)

    suspend fun latestSentence(): String? = dao.latestSentence()

    suspend fun byDate(date: String): CatDiaryEntity? = dao.byDate(date)

    /** 只改“给今天的话”，不动猫写的那一句；空字符串等于清除 */
    suspend fun setNote(date: String, note: String?) {
        dao.updateNote(date, note?.trim()?.takeIf { it.isNotBlank() }, nowMillis())
    }

    /**
     * 某条会话被删除时，把它在日记里留下的痕迹清掉 —— 但不碰用户写的话。
     *
     * 分两句是因为这一行里混着两种东西：猫生成的 `sentence` 属于那条会话，
     * 用户写的 `note` 不属于。整行删掉省事，代价是用户纠正一个记错的时长就丢了
     * 自己写的那句话 —— 而删除确认只说了"由它生成的日记会一起修正"。
     * 所以：没留话的那天整行删掉，留过话的那天只解除关联。
     */
    suspend fun forgetSession(sessionId: String) {
        dao.detachSessionKeepingNote(sessionId, nowMillis())
        dao.deleteGeneratedBySessionId(sessionId)
    }
}

/** 灯下信仓库（E-04）：纯本地，按周倒序 */
class LetterRepository(private val dao: CatLetterDao) {
    fun observeAll(): Flow<List<CatLetterEntity>> = dao.observeAll()

    suspend fun upsert(letter: CatLetterEntity) = dao.upsert(letter)

    /** 某周的信是否已生成（weekStart 为该周周一的 yyyy-MM-dd） */
    suspend fun exists(weekStart: String): Boolean = dao.byWeekStart(weekStart) != null

    /** 是否已经有过任何一封信（D7「第一封信」的兑现判定） */
    suspend fun hasAny(): Boolean = dao.observeAll().first().isNotEmpty()
}

/** DEV 工具：清空全部本地进度（仅 Debug 构建暴露，Release 移除） */
class DevRepository(
    private val focusDao: FocusSessionDao,
    private val catDao: CatProfileDao,
    private val skinDao: SkinOwnershipDao,
) {
    suspend fun resetAll() {
        focusDao.clear()
        catDao.clear()
        skinDao.clear()
    }
}
