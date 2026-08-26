package com.chaozheng.glim.data

import android.content.Context
import androidx.room.Room

/** 由 GlimApplication.onCreate 注入 */
lateinit var appContext: Context

actual fun createGlimDatabase(): GlimDatabase =
    Room.databaseBuilder(appContext, GlimDatabase::class.java, "glim.db")
        .fallbackToDestructiveMigration()
        .build()
