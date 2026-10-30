package com.chaozheng.glim

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.chaozheng.glim.data.GlimDatabase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 数据库迁移：在**真的 SQLite 上**跑一遍，不是断言 SQL 字符串。
 *
 * 为什么非这么做不可：迁移失败的后果不是编译错误，而是**老用户升级后日记没了**。
 * 而这类缺陷单测本来覆盖不到 —— 全新安装永远是最新 schema，跑一万次也碰不到迁移。
 * 字符串断言又抓不到「表名写错」「列类型不对」「列已存在」这些真实故障，
 * 只有让 SQLite 自己执行一遍才算数。
 *
 * **为什么在 `iosTest` 而不是 `commonTest`**：Android 宿主测试跑在普通 JVM 上，
 * `sqlite-bundled` 的 android 变体要按 Android 的方式加载 `.so`，宿主 JVM 上会
 * `ExceptionInInitializerError`（CI 上实测到的）。迁移 SQL 与平台无关，
 * 在 iOS 目标上验过就够 —— CI 的 `ios-build` 会跑 `iosSimulatorArm64Test`。
 *
 * 这里刻意**不用** Room 的 `MigrationTestHelper`：它要求 `exportSchema = true`
 * 并把 schema JSON 提交进仓库，而本库是 `exportSchema = false`。
 * 与其为测试改 schema 导出策略，不如手工建出旧版本的表再跑迁移 ——
 * 验的是同一段 SQL，代价小得多。
 */
class GlimMigrationTest {

    private fun openMemoryDb(): SQLiteConnection =
        BundledSQLiteDriver().open(":memory:")

    /** 建出 v8 时期的 `cat_diary`（即**没有** note 列的样子）。*/
    private fun createV8CatDiary(c: SQLiteConnection) {
        c.execSQL(
            "CREATE TABLE IF NOT EXISTS `cat_diary` (" +
                "`id` TEXT NOT NULL, " +
                "`dayEpoch` INTEGER NOT NULL, " +
                "`content` TEXT NOT NULL, " +
                "`updatedAt` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
    }

    private fun columnsOf(c: SQLiteConnection, table: String): List<String> {
        val cols = mutableListOf<String>()
        c.prepare("PRAGMA table_info(`$table`)").use { st ->
            while (st.step()) cols += st.getText(1) // 第 1 列是 name
        }
        return cols
    }

    @Test
    fun v8到v9给cat_diary加上note列() {
        openMemoryDb().use { c ->
            createV8CatDiary(c)
            assertTrue("note" !in columnsOf(c, "cat_diary"), "前置错了：v8 不该有 note")

            GlimDatabase.MIGRATION_8_9.migrate(c)

            assertTrue("note" in columnsOf(c, "cat_diary"), "迁移之后 note 列没出现")
        }
    }

    @Test
    fun 迁移不会动旧数据_老日记升级后还在() {
        // 这条才是真正要守的东西：用户升级之后，以前写的日记必须一个字都不少
        openMemoryDb().use { c ->
            createV8CatDiary(c)
            c.execSQL(
                "INSERT INTO `cat_diary` (`id`,`dayEpoch`,`content`,`updatedAt`) " +
                    "VALUES ('d1', 20000, '今天它趴在键盘上睡着了', 1700000000000)",
            )

            GlimDatabase.MIGRATION_8_9.migrate(c)

            c.prepare("SELECT `content`, `note` FROM `cat_diary` WHERE `id` = 'd1'").use { st ->
                assertTrue(st.step(), "迁移后旧行不见了")
                assertEquals("今天它趴在键盘上睡着了", st.getText(0))
                // 旧行的 note 必须是 NULL —— 不能被填上空串或默认值
                assertTrue(st.isNull(1), "旧数据的 note 应为 NULL，实际不是")
            }
        }
    }

    @Test
    fun note列可写可读() {
        openMemoryDb().use { c ->
            createV8CatDiary(c)
            GlimDatabase.MIGRATION_8_9.migrate(c)
            c.execSQL(
                "INSERT INTO `cat_diary` (`id`,`dayEpoch`,`content`,`updatedAt`,`note`) " +
                    "VALUES ('d2', 20001, '句子', 1700000000001, '给今天的话')",
            )
            c.prepare("SELECT `note` FROM `cat_diary` WHERE `id` = 'd2'").use { st ->
                assertTrue(st.step())
                assertEquals("给今天的话", st.getText(0))
            }
        }
    }

    @Test
    fun 迁移注册表与数据库版本对得上() {
        // 漏注册的症状是 Release 升级直接抛异常（见 GlimDatabase 的 R-06 注释），
        // 而 Debug 下 fallback 会把库重建、把问题藏起来 —— 所以要在这里钉死
        val migrations = GlimDatabase.MIGRATIONS
        val maxEnd = migrations.maxOf { it.endVersion }
        assertEquals(9, maxEnd, "数据库版本升到 9 了，但 MIGRATIONS 里最高只到 $maxEnd")

        // 迁移链必须连续：5→6→7→8→9，中间断一环，跨版本升级就会失败
        val sorted = migrations.sortedBy { it.startVersion }
        sorted.zipWithNext { a, b ->
            assertEquals(
                a.endVersion, b.startVersion,
                "迁移链断了：${a.startVersion}→${a.endVersion} 之后直接跳到 ${b.startVersion}",
            )
        }
    }
}
