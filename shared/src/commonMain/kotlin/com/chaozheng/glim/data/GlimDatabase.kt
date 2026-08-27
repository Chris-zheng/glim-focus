package com.chaozheng.glim.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.chaozheng.glim.model.CatProfileEntity
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.model.SkinOwnershipEntity

@Database(
    entities = [
        FocusSessionEntity::class,
        CatProfileEntity::class,
        SkinOwnershipEntity::class,
    ],
    version = 4, // v4: cat_profile 新增 awakened + completedMinutes（完成制成长）
    exportSchema = false,
)
abstract class GlimDatabase : RoomDatabase() {
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun catProfileDao(): CatProfileDao
    abstract fun skinOwnershipDao(): SkinOwnershipDao
}

/**
 * 平台侧创建数据库（Android: framework SQLite；iOS: bundled driver）。
 * 注：iOS 目标需 @ConstructedBy + expect object（Room KMP 要求），已在 Mac 构建时处理（KNW-06）。
 */
expect fun createGlimDatabase(): GlimDatabase
