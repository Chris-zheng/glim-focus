package com.chaozheng.glim.data

import android.content.Context
import androidx.room.Room
import com.chaozheng.glim.util.isDebugBuild

/** 由 GlimApplication.onCreate 注入 */
lateinit var appContext: Context

actual fun createGlimDatabase(): GlimDatabase =
    Room.databaseBuilder(appContext, GlimDatabase::class.java, "glim.db")
        .addMigrations(*GlimDatabase.MIGRATIONS)
        // Debug：版本迭代直接重建（无真实用户数据）；Release：禁 fallback，schema 变更必须走 MIGRATIONS
        .apply { if (isDebugBuild) fallbackToDestructiveMigration(true) }
        .build()
