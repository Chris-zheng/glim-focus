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
    version = 2, // v2: cat_profile 新增 name（睁眼仪式命名）
    exportSchema = false,
)
abstract class GlimDatabase : RoomDatabase() {
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun catProfileDao(): CatProfileDao
    abstract fun skinOwnershipDao(): SkinOwnershipDao
}

/** 平台侧创建数据库（Android: framework SQLite；iOS: bundled driver） */
expect fun createGlimDatabase(): GlimDatabase
