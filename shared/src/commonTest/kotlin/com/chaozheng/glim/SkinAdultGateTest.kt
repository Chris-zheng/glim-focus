package com.chaozheng.glim

import com.chaozheng.glim.model.SkinCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 皮肤收集必须在成年之后才开始。
 *
 * 钉住这条是因为它是个「安静的」规则：写错了不会崩，只会让幼猫阶段
 * 提前掉出一堆皮肤，把成长线和收集线搅在一起 —— 而这种问题要等到
 * 有人完整养一只猫才会发现。
 */
class SkinAdultGateTest {

    @Test
    fun `成年门槛与形态档位一致`() {
        // 门槛值和 formFromCompletedMinutes 的分档必须是同一个数，
        // 否则会出现「已经是成猫但还不能解锁」这种自相矛盾的状态
        assertEquals(
            SkinCatalog.ADULT_FORM_LEVEL,
            SkinCatalog.formFromCompletedMinutes(SkinCatalog.ADULT_COMPLETED_MINUTES),
        )
    }

    @Test
    fun `幼猫阶段一律不能解锁`() {
        for (m in 0 until SkinCatalog.ADULT_COMPLETED_MINUTES) {
            assertFalse(SkinCatalog.canUnlockSkins(m), "完成 $m 分钟时不该开放皮肤解锁")
        }
    }

    @Test
    fun `到达成猫即可开始解锁 且此后一直可以`() {
        assertTrue(SkinCatalog.canUnlockSkins(SkinCatalog.ADULT_COMPLETED_MINUTES))
        for (m in listOf(90L, 200L, 600L, 1800L, 100_000L)) {
            assertTrue(SkinCatalog.canUnlockSkins(m), "完成 $m 分钟时应可解锁")
        }
    }

    @Test
    fun `除本体外每个皮肤都配了解锁条件文案`() {
        // 解锁判定与条件文案分居两处，加了皮肤只改一处是最容易犯的错。
        // 这里只检查 unlockKey 有对应分支——文案本身由 SkinUnlockText 负责。
        val known = setOf(
            "unlock_default", "unlock_3h", "unlock_10h", "unlock_30h", "unlock_100h",
            "unlock_deep_work_20", "unlock_sessions_50", "unlock_night_20h",
            "unlock_morning_15d", "unlock_streak_7d", "unlock_streak_30d",
            "unlock_35h_7d", "unlock_pro", "unlock_pro_all",
        )
        val missing = SkinCatalog.all.map { it.unlockKey }.filterNot { it in known }
        assertTrue(missing.isEmpty(), "这些 unlockKey 没有条件文案：$missing")
    }
}
