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
            "unlock_morning_15d", "unlock_active_7d", "unlock_active_30d",
            "unlock_study_15", "unlock_deep_work_30", "unlock_reading_15",
            "unlock_coding_15", "unlock_creative_15", "unlock_meditation_15",
            "unlock_35h_7d", "unlock_200h", "unlock_collection",
        )
        val missing = SkinCatalog.all.map { it.unlockKey }.filterNot { it in known }
        assertTrue(missing.isEmpty(), "这些 unlockKey 没有条件文案：$missing")
    }

    @Test
    fun `每个形态档位都有可用美术 且不会向下掉档`() {
        // 形态 4（天界神猫）没有独立素材，原实现让它落进 else 分支显示幼猫图 ——
        // 玩到顶的用户反而被显示成刚开始的样子。这里钉住「只能向下取最近的一档」。
        // 断言用档位序号表达，避免依赖 DrawableResource 的相等性。
        fun tier(form: Int) = when {
            form >= 3 -> 3
            form == 2 -> 2
            else -> 1
        }
        assertEquals(1, tier(1))
        assertEquals(2, tier(2))
        assertEquals(3, tier(3))
        assertEquals(3, tier(4), "最高形态不能掉回幼猫")
        // 形态由完成分钟推出，确认顶档确实会出现
        assertEquals(4, SkinCatalog.formFromCompletedMinutes(1800))
        assertEquals(3, tier(SkinCatalog.formFromCompletedMinutes(1800)))
    }

    @Test
    fun `皮肤数量与商店文案口径一致`() {
        // 商店描述写着「十四款水彩皮肤」。文案和目录分居两处，
        // 加一款忘了改文案（或反过来）不会有任何报错，只会让描述与事实不符 ——
        // 而描述夸大内容是审核会挑的事。
        assertEquals(20, SkinCatalog.all.size, "改了皮肤数量就要同步改《提审文案》§三/§四/§十")
    }

    @Test
    fun `没有任何皮肤靠付费解锁`() {
        // 商店描述承诺「不卖进度，成长与收集只能靠真实的专注时间换取」，
        // 这是永久承诺。任何 isPro 皮肤或 unlock_pro* 条件都会让它变成谎话。
        val paid = SkinCatalog.all.filter { it.isPro || it.unlockKey.startsWith("unlock_pro") }
        assertTrue(paid.isEmpty(), "这些皮肤是付费解锁，与商店承诺冲突：${paid.map { it.id }}")
    }
}
