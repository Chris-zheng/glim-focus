package com.chaozheng.glim.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.chaozheng.glim.util.isDebugBuild
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

/**
 * iOS 数据库工厂。
 *
 * 必须传绝对路径：相对路径在 iOS 上会解析到进程工作目录（已签名的 app bundle），
 * 那里不可写，数据库将无法创建。数据库落在沙盒 Documents 目录下。
 */
actual fun createGlimDatabase(): GlimDatabase =
    Room.databaseBuilder<GlimDatabase>(name = "${documentsDirectoryPath()}/$DATABASE_NAME")
        .setDriver(BundledSQLiteDriver())
        .addMigrations(*GlimDatabase.MIGRATIONS)
        // Debug：发布前版本迭代直接重建（无真实用户数据）；Release：禁 fallback，走 MIGRATIONS
        .apply { if (isDebugBuild) fallbackToDestructiveMigration(true) }
        .build()

private const val DATABASE_NAME = "glim.db"

@OptIn(ExperimentalForeignApi::class)
private fun documentsDirectoryPath(): String {
    val documentsUrl: NSURL? = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    return requireNotNull(documentsUrl?.path) { "无法解析 iOS Documents 目录" }
}
