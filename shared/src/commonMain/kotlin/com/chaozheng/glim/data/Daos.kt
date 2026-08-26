package com.chaozheng.glim.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.chaozheng.glim.model.CatProfileEntity
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.model.SkinOwnershipEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions WHERE id = :id LIMIT 1")
    suspend fun byId(id: String): FocusSessionEntity?

    @Query("SELECT * FROM focus_sessions WHERE tombstone = 0 ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    /** 某时刻以来的专注秒数（当日统计用 dayStart 参数） */
    @Query("SELECT COALESCE(SUM(actualSeconds), 0) FROM focus_sessions WHERE tombstone = 0 AND endedAt >= :dayStart")
    suspend fun totalSecondsSince(dayStart: Long): Long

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
}

@Dao
interface SkinOwnershipDao {
    @Query("SELECT * FROM skin_ownership WHERE tombstone = 0")
    fun observeAll(): Flow<List<SkinOwnershipEntity>>

    @Query("SELECT * FROM skin_ownership WHERE skinId = :skinId AND tombstone = 0 LIMIT 1")
    suspend fun byId(skinId: String): SkinOwnershipEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(skin: SkinOwnershipEntity)
}
