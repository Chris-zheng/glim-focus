package com.chaozheng.glim.data

import com.chaozheng.glim.model.CatProfileEntity
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.model.SkinOwnershipEntity
import com.chaozheng.glim.util.nowMillis
import kotlinx.coroutines.flow.Flow

class FocusRepository(private val dao: FocusSessionDao) {
    fun observeSessions(): Flow<List<FocusSessionEntity>> = dao.observeAll()

    /** 今日专注分钟（流式） */
    fun observeTodaySeconds(dayStart: Long): Flow<Long> = dao.observeTotalSecondsSince(dayStart)

    suspend fun todaySeconds(dayStart: Long): Long = dao.totalSecondsSince(dayStart)

    suspend fun totalSeconds(): Long = dao.totalSeconds()

    suspend fun countSessions(): Int = dao.count()

    suspend fun countInterruptedSince(dayStart: Long): Int = dao.countInterruptedSince(dayStart)

    suspend fun recordSession(session: FocusSessionEntity) = dao.upsert(session)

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
