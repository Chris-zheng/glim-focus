package com.chaozheng.glim.data

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import com.chaozheng.glim.model.CatProfileEntity
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.model.SkinOwnershipEntity

@Database(
    entities = [
        FocusSessionEntity::class,
        CatProfileEntity::class,
        SkinOwnershipEntity::class,
    ],
    version = 5, // v5: cat_profile 新增 lastIntentId（意图记忆）
    exportSchema = false,
)
@ConstructedBy(GlimDatabaseConstructor::class)
abstract class GlimDatabase : RoomDatabase() {
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun catProfileDao(): CatProfileDao
    abstract fun skinOwnershipDao(): SkinOwnershipDao
}

/**
 * Room KMP 要求：非 Android 目标（Kotlin/Native）无法反射构造数据库实现，
 * 必须提供该 expect object，actual 由 Room 的 KSP 处理器逐目标生成。
 * 因此这里没有手写的 actual —— NO_ACTUAL_FOR_EXPECT 是预期的。（关闭 KNW-06）
 */
@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object GlimDatabaseConstructor : RoomDatabaseConstructor<GlimDatabase> {
    override fun initialize(): GlimDatabase
}

/** 平台侧创建数据库（Android: framework SQLite；iOS: bundled driver + 沙盒 Documents 路径） */
expect fun createGlimDatabase(): GlimDatabase
