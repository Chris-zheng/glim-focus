package com.chaozheng.glim.data

import androidx.sqlite.execSQL
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import com.chaozheng.glim.model.CatDiaryEntity
import com.chaozheng.glim.model.CatLetterEntity
import com.chaozheng.glim.model.CatProfileEntity
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.model.SkinOwnershipEntity

@Database(
    entities = [
        FocusSessionEntity::class,
        CatProfileEntity::class,
        SkinOwnershipEntity::class,
        CatDiaryEntity::class,
        CatLetterEntity::class,
    ],
    version = 9, // v9: cat_diary 新增 note（用户“给今天的话”）
    exportSchema = false,
)
@ConstructedBy(GlimDatabaseConstructor::class)
abstract class GlimDatabase : RoomDatabase() {
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun catProfileDao(): CatProfileDao
    abstract fun skinOwnershipDao(): SkinOwnershipDao
    abstract fun catDiaryDao(): CatDiaryDao
    abstract fun catLetterDao(): CatLetterDao

    companion object {
        /** v5 → v6：cat_profile 新增 namedAt 列（可空，旧数据为 NULL） */
        val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
            override fun migrate(connection: androidx.sqlite.SQLiteConnection) {
                connection.execSQL("ALTER TABLE cat_profile ADD COLUMN namedAt INTEGER")
            }
        }

        /** v6 → v7：新增 cat_diary 表（猫咪日记） */
        val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
            override fun migrate(connection: androidx.sqlite.SQLiteConnection) {
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `cat_diary` (" +
                        "`id` TEXT NOT NULL, " +
                        "`date` TEXT NOT NULL, " +
                        "`sentence` TEXT NOT NULL, " +
                        "`sessionId` TEXT, " +
                        "`updatedAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        /** v7 → v8：新增 cat_letter 表（灯下信） */
        val MIGRATION_7_8 = object : androidx.room.migration.Migration(7, 8) {
            override fun migrate(connection: androidx.sqlite.SQLiteConnection) {
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `cat_letter` (" +
                        "`id` TEXT NOT NULL, " +
                        "`weekStart` TEXT NOT NULL, " +
                        "`content` TEXT NOT NULL, " +
                        "`updatedAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        /** v8 → v9：cat_diary 新增 note 列（可空，旧数据为 NULL） */
        val MIGRATION_8_9 = object : androidx.room.migration.Migration(8, 9) {
            override fun migrate(connection: androidx.sqlite.SQLiteConnection) {
                connection.execSQL("ALTER TABLE cat_diary ADD COLUMN note TEXT")
            }
        }

        /**
         * 正式迁移注册中心（R-06）：
         * Release 构建禁止破坏性重建（fallback 仅 Debug 允许），任何 schema 变更必须在
         * 此追加 migration，否则 Release 升级会显式抛异常（宁可失败，不静默清用户数据）。
         */
        val MIGRATIONS: Array<androidx.room.migration.Migration> = arrayOf(
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
        )
    }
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
