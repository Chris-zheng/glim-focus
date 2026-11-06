package com.chaozheng.glim.data

import com.chaozheng.glim.domain.focus.FREE_MODE_MIN_COMPLETE_SECONDS
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.chaozheng.glim.model.CatDiaryEntity
import com.chaozheng.glim.model.CatLetterEntity
import com.chaozheng.glim.model.CatProfileEntity
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.model.SkinOwnershipEntity
import kotlinx.coroutines.flow.Flow

/** 每日专注秒数（热力图用） */
data class DailyFocusSeconds(val day: Long, val seconds: Long)

/** 某时段最常用意图 */
data class TopIntentRow(val intentId: String, val cnt: Int)

/** 猜你（E-03）：某时段最常见的 意图×时长 组合 */
data class GuessRow(val intentId: String, val plannedSeconds: Long, val cnt: Int)


/**
 * "完成"的 SQL 口径，必须与 FocusSessionManager 中的 Kotlin 判定保持一致：
 *   - 有计划时长：跑满才算
 *   - 自由正计时：达到 FREE_MODE_MIN_COMPLETE_SECONDS 才算
 *
 * 曾经这里写死为 `plannedSeconds = 0 OR ...`（自由模式无条件完成），
 * 与 Kotlin 侧新增的 5 分钟门槛不一致 —— 后果是刷 50 次十几秒的自由会话
 * 即可解锁"专注搭子"，而猫咪的 completedMinutes 纹丝不动。
 * 用常量拼接而非硬编码数字，使两处不可能再各自漂移。
 */
private const val COMPLETED_SQL =
    "((plannedSeconds > 0 AND actualSeconds >= plannedSeconds) " +
        "OR (plannedSeconds = 0 AND actualSeconds >= $FREE_MODE_MIN_COMPLETE_SECONDS))"

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions WHERE id = :id LIMIT 1")
    suspend fun byId(id: String): FocusSessionEntity?

    @Query("SELECT * FROM focus_sessions WHERE tombstone = 0 ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    /**
     * 最近一条有效会话的计划时长。设置页用它恢复"上次用的时长"。
     *
     * 存在是因为 prefs 里的那份记录只对本版本之后开始的会话有效 ——
     * 老用户升级后 prefs 为空，但库里的会话一直都在。null 才是真的没专注过。
     */
    @Query("SELECT plannedSeconds FROM focus_sessions WHERE tombstone = 0 ORDER BY startedAt DESC LIMIT 1")
    suspend fun lastPlannedSeconds(): Long?

    /** 某时刻以来的专注秒数（当日统计用 dayStart 参数） */
    @Query("SELECT COALESCE(SUM(actualSeconds), 0) FROM focus_sessions WHERE tombstone = 0 AND endedAt >= :dayStart")
    suspend fun totalSecondsSince(dayStart: Long): Long

    /** 当日专注秒数（流式，会话写入后自动刷新） */
    @Query("SELECT COALESCE(SUM(actualSeconds), 0) FROM focus_sessions WHERE tombstone = 0 AND endedAt >= :dayStart")
    fun observeTotalSecondsSince(dayStart: Long): Flow<Long>

    /** 全部有效会话总秒数（皮肤时长解锁用） */
    @Query("SELECT COALESCE(SUM(actualSeconds), 0) FROM focus_sessions WHERE tombstone = 0")
    suspend fun totalSeconds(): Long

    /**
     * 有专注记录的不同天数（累计陪伴天数，不要求连续）。
     *
     * 皮肤「韵律」「时之守护」与成就页都使用累计口径：
     * 断一天不会把已经来过的日子清零。dayShiftMs 的口径与
     * [dailySecondsSince] 相同，避免 UTC / 本地时区换日错位。
     */
    @Query("SELECT COUNT(DISTINCT ((endedAt - :dayShiftMs) / 86400000)) FROM focus_sessions WHERE tombstone = 0")
    suspend fun activeDays(dayShiftMs: Long): Int

    /** 会话总数（睁眼时刻判定：首次专注完成） */
    @Query("SELECT COUNT(*) FROM focus_sessions")
    suspend fun count(): Int

    /**
     * 以「开始时刻」为身份查重。
     *
     * 补录路径需要幂等：同一条活跃会话可能被启动补录与保存前兜底各碰到一次，
     * 而 sessionId 是在结算时才生成的、没法用来查重，所以用 startedAt 当身份。
     * 两次专注不可能有完全相同的 startedAt 毫秒值。
     */
    @Query("SELECT COUNT(*) FROM focus_sessions WHERE startedAt = :startedAtMillis")
    suspend fun countByStartedAt(startedAtMillis: Long): Int

    /** 当日中断次数（被见证信号：当天第 3 次中断 → 蹭手） */
    @Query("SELECT COUNT(*) FROM focus_sessions WHERE tombstone = 0 AND endedAt >= :dayStart AND settleReason = 'interrupted'")
    suspend fun countInterruptedSince(dayStart: Long): Int

    /** 完成制秒数：仅"跑满计划时长"的会话（natural 结束或提前结束但达标；自由正计时视为完成） */
    @Query("SELECT COALESCE(SUM(actualSeconds), 0) FROM focus_sessions WHERE tombstone = 0 AND settleReason = 'completed' AND " + COMPLETED_SQL + "")
    suspend fun completedSeconds(): Long

    /** 已完成会话数（睁眼/升级判定：首次完成） */
    @Query("SELECT COUNT(*) FROM focus_sessions WHERE tombstone = 0 AND settleReason = 'completed' AND " + COMPLETED_SQL + "")
    suspend fun countCompleted(): Int

    @Query("DELETE FROM focus_sessions")
    suspend fun clear()

    /**
     * 每日专注秒数（热力图与 streak：按天分组）。
     *
     * 必须传入 [dayShiftMs] —— 本地零点落在 UTC 日内的位置（见 dayBucketShiftMillis）。
     * 此前直接用 `endedAt / 86400000` 按 UTC 分天，而调用方用
     * startOfTodayMillis()（本地零点）作为今天的键，两者在非 UTC 时区下差一天：
     * 实测 UTC+8 环境中当天完成一次专注后 streak 仍显示 0。
     *
     * 影响不止显示 —— FocusSessionManager.activeDays() 用同一数据，
     * 而它决定「韵律」(streak≥7) 与「时间守望者」(streak≥30) 两款皮肤的解锁，
     * 在 UTC 以东的时区这两款可能永远无法解锁。
     */
    @Query("SELECT ((endedAt - :dayShiftMs) / 86400000) AS day, COALESCE(SUM(actualSeconds), 0) AS seconds FROM focus_sessions WHERE tombstone = 0 AND endedAt >= :since GROUP BY day ORDER BY day")
    suspend fun dailySecondsSince(since: Long, dayShiftMs: Long): List<DailyFocusSeconds>

    /** 某时段会话数（周总结） */
    @Query("SELECT COUNT(*) FROM focus_sessions WHERE tombstone = 0 AND endedAt >= :since")
    suspend fun countSince(since: Long): Int

    /** 某时段最常用意图（周总结） */
    @Query("SELECT intentId, COUNT(*) AS cnt FROM focus_sessions WHERE tombstone = 0 AND endedAt >= :since AND intentId IS NOT NULL GROUP BY intentId ORDER BY cnt DESC LIMIT 1")
    suspend fun topIntentSince(since: Long): TopIntentRow?

    /** 完成制会话数（按意图，RARE 皮肤"咖啡大师 20 次深度工作"用） */
    @Query("SELECT COUNT(*) FROM focus_sessions WHERE tombstone = 0 AND settleReason = 'completed' AND " + COMPLETED_SQL + " AND intentId = :intentId")
    suspend fun countCompletedByIntent(intentId: String): Int

    /** 历史单次最长会话（猫咪日记"最久一次"破纪录判定） */
    @Query("SELECT COALESCE(MAX(actualSeconds), 0) FROM focus_sessions WHERE tombstone = 0")
    suspend fun maxSeconds(): Long

    /** 猜你（E-03）：某时段（小时区间）最常见的 意图×时长 组合 */
    @Query("SELECT intentId, plannedSeconds, COUNT(*) AS cnt FROM focus_sessions WHERE tombstone = 0 AND intentId IS NOT NULL AND CAST(strftime('%H', startedAt / 1000.0, 'unixepoch', 'localtime') AS INTEGER) BETWEEN :hMin AND :hMax GROUP BY intentId, plannedSeconds ORDER BY cnt DESC LIMIT 1")
    suspend fun guessByHourRange(hMin: Int, hMax: Int): GuessRow?

    /** 夜间（startedAt 本地小时 ∈ [nightStartHour, 24) ∪ [0, nightEndHour)）累计秒（"迷雾之夜 20h 夜间"用） */
    @Query("SELECT COALESCE(SUM(actualSeconds), 0) FROM focus_sessions WHERE tombstone = 0 AND startedAt >= :since AND (CAST(strftime('%H', startedAt / 1000.0, 'unixepoch', 'localtime') AS INTEGER) >= :nightStartHour OR CAST(strftime('%H', startedAt / 1000.0, 'unixepoch', 'localtime') AS INTEGER) < :nightEndHour)")
    suspend fun nightSecondsSince(since: Long, nightStartHour: Int, nightEndHour: Int): Long

    /** 晨间开始（startedAt 本地小时 ∈ [startHour, endHour)）的去重天数（"朝颜晨光 15 天晨间"用） */
    @Query("SELECT COUNT(DISTINCT CAST(strftime('%Y%m%d', startedAt / 1000.0, 'unixepoch', 'localtime') AS INTEGER)) FROM focus_sessions WHERE tombstone = 0 AND startedAt >= :since AND CAST(strftime('%H', startedAt / 1000.0, 'unixepoch', 'localtime') AS INTEGER) >= :startHour AND CAST(strftime('%H', startedAt / 1000.0, 'unixepoch', 'localtime') AS INTEGER) < :endHour")
    suspend fun morningDaysSince(since: Long, startHour: Int, endHour: Int): Int

    /** 增量同步用（M1 同步引擎） */
    @Query("SELECT * FROM focus_sessions WHERE updatedAt > :since")
    suspend fun changedSince(since: Long): List<FocusSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: FocusSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(sessions: List<FocusSessionEntity>)
}

@Dao
interface CatProfileDao {
    @Query("SELECT * FROM cat_profile WHERE id = 'default' LIMIT 1")
    suspend fun get(): CatProfileEntity?

    @Query("SELECT * FROM cat_profile WHERE id = 'default' LIMIT 1")
    fun observe(): Flow<CatProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: CatProfileEntity)

    @Query("DELETE FROM cat_profile")
    suspend fun clear()
}

/** 猫咪日记 DAO（E-01）：每天一条，按日期倒序 */
@Dao
interface CatDiaryDao {
    @Query("SELECT * FROM cat_diary ORDER BY date DESC")
    fun observeAll(): Flow<List<CatDiaryEntity>>

    @Query("SELECT * FROM cat_diary ORDER BY date DESC LIMIT 1")
    suspend fun latest(): CatDiaryEntity?

    @Query("SELECT sentence FROM cat_diary ORDER BY date DESC LIMIT 1")
    suspend fun latestSentence(): String?

    @Query("SELECT * FROM cat_diary WHERE date = :date LIMIT 1")
    suspend fun byDate(date: String): CatDiaryEntity?

    @Query("UPDATE cat_diary SET note = :note, updatedAt = :updatedAt WHERE id = :date")
    suspend fun updateNote(date: String, note: String?, updatedAt: Long)

    /**
     * 删掉由某条会话生成的日记 —— 但只删**纯粹是它生成的**那一行。
     *
     * `note` 是用户自己写下的话，不是这条会话生成的内容。连 note 一起删，
     * 等于用户纠正一个记错的时长，代价是丢掉自己写的东西 ——
     * 而 upsert 那条路径（见 FocusSessionManager）专门绕开了这件事。
     * 日记句可以被下一次专注重新生成，用户写的那句话丢了就没了。
     */
    @Query("DELETE FROM cat_diary WHERE sessionId = :sessionId AND (note IS NULL OR note = '')")
    suspend fun deleteGeneratedBySessionId(sessionId: String)

    /**
     * 用户留过话的那一天：只解除与会话的关联，note 与日记句都留着。
     *
     * 与 [deleteGeneratedBySessionId] 的条件互斥，两句一起调用才覆盖全部情况。
     * 解除关联是为了别再让一条已删除的会话"拥有"这一天 ——
     * 下一次专注照常覆盖日记句。
     */
    @Query(
        "UPDATE cat_diary SET sessionId = NULL, updatedAt = :updatedAt " +
            "WHERE sessionId = :sessionId AND note IS NOT NULL AND note != ''"
    )
    suspend fun detachSessionKeepingNote(sessionId: String, updatedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: CatDiaryEntity)

    @Query("DELETE FROM cat_diary")
    suspend fun clear()
}

/** 灯下信 DAO（E-04）：每周一封，按周倒序 */
@Dao
interface CatLetterDao {
    @Query("SELECT * FROM cat_letter WHERE weekStart = :weekStart LIMIT 1")
    suspend fun byWeekStart(weekStart: String): CatLetterEntity?

    @Query("SELECT * FROM cat_letter ORDER BY weekStart DESC")
    fun observeAll(): Flow<List<CatLetterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(letter: CatLetterEntity)

    @Query("DELETE FROM cat_letter")
    suspend fun clear()
}

@Dao
interface SkinOwnershipDao {
    @Query("SELECT * FROM skin_ownership WHERE tombstone = 0")
    fun observeAll(): Flow<List<SkinOwnershipEntity>>

    @Query("SELECT * FROM skin_ownership WHERE skinId = :skinId AND tombstone = 0 LIMIT 1")
    suspend fun byId(skinId: String): SkinOwnershipEntity?

    @Query("SELECT skinId FROM skin_ownership WHERE tombstone = 0")
    suspend fun ownedIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(skin: SkinOwnershipEntity)

    @Query("DELETE FROM skin_ownership")
    suspend fun clear()
}
