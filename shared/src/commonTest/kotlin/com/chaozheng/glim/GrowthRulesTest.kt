package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.FREE_MODE_MIN_COMPLETE_SECONDS
import com.chaozheng.glim.domain.focus.ExpRules
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.model.SkinIds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 成长与解锁规则的边界测试。
 *
 * 这些数值是产品口径而非实现细节 —— 改动它们会直接改变用户的成长速度与
 * 收集节奏，因此值得用测试钉住：任何调整都必须是"有意修改测试"，
 * 而不是"顺手改了常量没人发现"。
 */
class GrowthRulesTest {

    // ── 形态阈值：幼猫 → 成猫 90 / 灵猫 600 / 天界神猫 1800（完成分钟）──

    @Test
    fun form_starts_at_kitten() {
        assertEquals(1, SkinCatalog.formFromCompletedMinutes(0))
        assertEquals(1, SkinCatalog.formFromCompletedMinutes(89))
    }

    @Test
    fun form_boundaries_are_inclusive() {
        // 边界必须"达到即升"，而不是"超过才升" —— 差一分钟的体感差异很大
        assertEquals(2, SkinCatalog.formFromCompletedMinutes(90))
        assertEquals(3, SkinCatalog.formFromCompletedMinutes(600))
        assertEquals(4, SkinCatalog.formFromCompletedMinutes(1800))
    }

    @Test
    fun form_does_not_regress_or_overflow() {
        assertEquals(2, SkinCatalog.formFromCompletedMinutes(599))
        assertEquals(3, SkinCatalog.formFromCompletedMinutes(1799))
        // 超出最高档仍停在 4，不应出现第 5 形态
        assertEquals(4, SkinCatalog.formFromCompletedMinutes(100_000))
    }

    // ── EXP：1 点/分钟，向下取整，至少 1 ──

    @Test
    fun exp_is_one_per_minute_floored() {
        assertEquals(25, ExpRules.expFor(25 * 60))
        assertEquals(25, ExpRules.expFor(25 * 60 + 59)) // 不足一分钟不进位
    }

    @Test
    fun exp_never_below_one() {
        // 极短会话也给 1 点：EXP 是"来过"的记录，与"完成"判定相互独立
        assertEquals(1, ExpRules.expFor(0))
        assertEquals(1, ExpRules.expFor(1))
        assertEquals(1, ExpRules.expFor(59))
    }

    // ── 自由模式完成门槛 ──

    @Test
    fun free_mode_threshold_is_five_minutes() {
        // 实测教训：无门槛时 19 秒会话即触发一次性的"睁眼时刻"，
        // 而 completedMinutes 仍为 0 —— 成长贡献为零却烧掉了仪式。
        assertEquals(5L * 60, FREE_MODE_MIN_COMPLETE_SECONDS)
    }

    @Test
    fun free_mode_threshold_excludes_trivial_sessions() {
        assertTrue(19L < FREE_MODE_MIN_COMPLETE_SECONDS, "19 秒会话不应算完成")
        assertTrue(299L < FREE_MODE_MIN_COMPLETE_SECONDS, "4分59秒不应算完成")
        assertTrue(300L >= FREE_MODE_MIN_COMPLETE_SECONDS, "整 5 分钟应算完成")
    }

    // ── 时长类皮肤阈值 ──

    @Test
    fun common_skin_thresholds() {
        assertEquals(3L * 3600, SkinCatalog.commonThresholdSeconds(SkinIds.ORANGE))
        assertEquals(10L * 3600, SkinCatalog.commonThresholdSeconds(SkinIds.AMERICAN_SHORTHAIR))
        assertEquals(30L * 3600, SkinCatalog.commonThresholdSeconds(SkinIds.CHINCHILLA))
    }

    @Test
    fun non_duration_skins_have_no_duration_threshold() {
        // 回归防护：深海守护曾被硬编码 100h 阈值，导致成就页显示一条
        // 能走满 100% 却永远不会解锁的进度条。行为成就类皮肤不得出现在这里。
        assertNull(SkinCatalog.commonThresholdSeconds(SkinIds.DEEP_SEA))
        assertNull(SkinCatalog.commonThresholdSeconds(SkinIds.TIME_KEEPER))
        assertNull(SkinCatalog.commonThresholdSeconds(SkinIds.RHYTHM))
        assertNull(SkinCatalog.commonThresholdSeconds(SkinIds.MAINE_COON))
    }
}
