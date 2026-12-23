package com.chaozheng.glim

import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.ui.skins.PROGRESSLESS_UNLOCK_KEYS
import com.chaozheng.glim.ui.skins.SkinProgressData
import com.chaozheng.glim.ui.skins.skinProgress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SkinWardrobeTest {

    private fun data(
        totalSeconds: Long = 0,
        deepWorkCount: Int = 0,
        completedCount: Int = 0,
        activeDays: Int = 0,
        nightSeconds: Long = 0,
        morningDays: Int = 0,
        weekSeconds: Long = 0,
    ) = SkinProgressData(
        totalSeconds, deepWorkCount, completedCount,
        activeDays, nightSeconds, morningDays, weekSeconds,
    )

    @Test
    fun `每个解锁条件要么能算进度_要么登记在豁免清单里`() {
        // 这条挡的是「新增一款皮肤，带来一个新 unlockKey，两边都没登记」——
        // 后果不是崩溃，是那款皮肤永远显示一条没有进度的条件，
        // 用户看不出自己离它还有多远，而且没人会发现。
        val zero = data()
        val full = data(
            totalSeconds = 1_000_000, deepWorkCount = 999, completedCount = 999,
            activeDays = 999, nightSeconds = 1_000_000, morningDays = 999,
            weekSeconds = 1_000_000,
        )
        val uncovered = SkinCatalog.all
            .map { it.unlockKey }
            .distinct()
            .filter { key ->
                val spec = SkinCatalog.all.first { it.unlockKey == key }
                skinProgress(spec, zero) == null && skinProgress(spec, full) == null
            }
            .toSet()

        assertEquals(
            PROGRESSLESS_UNLOCK_KEYS, uncovered,
            "算不出进度的 unlockKey 必须与豁免清单完全一致。" +
                "多出来的要么补进 skinProgress，要么补进清单并写明理由；" +
                "少掉的说明清单过期了。",
        )
    }

    @Test
    fun `能算进度的条件_没做时为0_做满时为1`() {
        val zero = data()
        val full = data(
            totalSeconds = 1_000_000, deepWorkCount = 999, completedCount = 999,
            activeDays = 999, nightSeconds = 1_000_000, morningDays = 999,
            weekSeconds = 1_000_000,
        )
        SkinCatalog.all
            .filter { it.unlockKey !in PROGRESSLESS_UNLOCK_KEYS }
            .forEach { spec ->
                assertEquals(0f, skinProgress(spec, zero), "${spec.id} 零进度时应为 0")
                assertEquals(1f, skinProgress(spec, full), "${spec.id} 做满时应为 1")
            }
    }

    @Test
    fun `进度永远夹在0到1之间_不会因为超额而溢出`() {
        // 超额完成很常见（累计 300 小时的人看 200 小时那款）。
        // 不夹的话进度条会画到控件外面去。
        val over = data(
            totalSeconds = Long.MAX_VALUE / 4, deepWorkCount = Int.MAX_VALUE / 2,
            completedCount = Int.MAX_VALUE / 2, activeDays = Int.MAX_VALUE / 2,
            nightSeconds = Long.MAX_VALUE / 4, morningDays = Int.MAX_VALUE / 2,
            weekSeconds = Long.MAX_VALUE / 4,
        )
        SkinCatalog.all.forEach { spec ->
            val p = skinProgress(spec, over) ?: return@forEach
            assertTrue(p in 0f..1f, "${spec.id} 超额时进度为 $p，越界了")
        }
    }

    @Test
    fun `两档深度工作都能算进度_30 档曾经被漏掉`() {
        // unlock_deep_work_20 一直有进度，unlock_deep_work_30 没有 ——
        // 同一个计数器、同一行代码旁边，纯属疏漏。拆分换装页时补上，这条钉住它。
        val specs20 = SkinCatalog.all.filter { it.unlockKey == "unlock_deep_work_20" }
        val specs30 = SkinCatalog.all.filter { it.unlockKey == "unlock_deep_work_30" }
        assertTrue(specs20.isNotEmpty() && specs30.isNotEmpty(), "两档条件都该存在于皮肤表")

        val d = data(deepWorkCount = 15)
        assertEquals(0.75f, skinProgress(specs20.first(), d), "15/20 应为 0.75")
        assertEquals(0.5f, skinProgress(specs30.first(), d), "15/30 应为 0.5")
    }

    @Test
    fun `进度满必定意味着条件达成_不会给出走不通的希望`() {
        // 进度条画满却仍未解锁，是最伤的一种 UI 谎言。
        // 这里验证的是「满 = 达到阈值」这一半，阈值本身与 FocusSessionManager 共用。
        val thresholds = mapOf(
            "unlock_3h" to data(totalSeconds = 3L * 3600),
            "unlock_10h" to data(totalSeconds = 10L * 3600),
            "unlock_30h" to data(totalSeconds = 30L * 3600),
            "unlock_100h" to data(totalSeconds = 100L * 3600),
            "unlock_200h" to data(totalSeconds = 200L * 3600),
            "unlock_deep_work_20" to data(deepWorkCount = 20),
            "unlock_deep_work_30" to data(deepWorkCount = 30),
            "unlock_sessions_50" to data(completedCount = 50),
            "unlock_night_20h" to data(nightSeconds = 20L * 3600),
            "unlock_morning_15d" to data(morningDays = 15),
            "unlock_active_7d" to data(activeDays = 7),
            "unlock_active_30d" to data(activeDays = 30),
            "unlock_35h_7d" to data(weekSeconds = 35L * 3600),
        )
        thresholds.forEach { (key, d) ->
            val spec = SkinCatalog.all.firstOrNull { it.unlockKey == key }
                ?: error("皮肤表里找不到 $key —— 条件被改名了？")
            assertEquals(1f, skinProgress(spec, d), "$key 刚好到阈值时进度应为 1")
        }
        // 覆盖面要跟得上：有进度的条件都该在上表里被验过阈值
        val withProgress = SkinCatalog.all.map { it.unlockKey }.distinct()
            .filter { it !in PROGRESSLESS_UNLOCK_KEYS }
        assertEquals(
            withProgress.toSet(), thresholds.keys,
            "有进度条的条件都要在本测试里验一次阈值",
        )
    }
}
