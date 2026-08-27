package com.chaozheng.glim.data

import android.content.Context
import androidx.room.Room

/** 由 GlimApplication.onCreate 注入 */
lateinit var appContext: Context

actual fun createGlimDatabase(): GlimDatabase =
    Room.databaseBuilder(appContext, GlimDatabase::class.java, "glim.db")
        // 发布前版本迭代直接重建（无真实用户数据）；正式版引入 migration
        .fallbackToDestructiveMigration(true)
        .build()
