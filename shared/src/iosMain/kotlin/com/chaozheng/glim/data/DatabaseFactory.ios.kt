package com.chaozheng.glim.data

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

actual fun createGlimDatabase(): GlimDatabase =
    RoomDatabase.Builder<GlimDatabase>(name = "glim.db")
        .setDriver(BundledSQLiteDriver())
        .fallbackToDestructiveMigration(true)
        .build()
