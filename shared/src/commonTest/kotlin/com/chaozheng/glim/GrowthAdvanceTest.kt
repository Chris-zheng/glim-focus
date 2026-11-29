package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.GrowthAdvance
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 「它长大了」的判定口径。
 *
 * 这个判定曾经是专注页里的一句 `(cat?.formLevel ?: 1) > preForm`，而 `preForm`
 * 只在真的开表那一刻赋值、初值是 1。首页一键开始的路径在**首帧**就开表，
 * 那时 Room 的 cat Flow 还没发出第一份数据，于是 `preForm` 恒为 1 —— 只要猫
 * 过了成猫档，**每次**结算都会弹出全屏「它长大了」，把结算页整个盖住。
 *
 * 现在判定只看完成分钟数有没有跨过档位。下面钉住的正是当年出问题的那几种输入。
 */
class GrowthAdvanceTest {

    @Test
    fun same_bucket_never_advances() {
        // 25 → 50 分钟：还在幼猫档，没有任何进化揭晓（用户看到的就是普通结算页）
        assertFalse(GrowthAdvance.advanced(beforeMinutes = 25, afterMinutes = 50))
    }

    @Test
    fun interrupted_session_never_advances() {
        // 中断 / 未完成的会话不累加完成分钟数：绝不能因为"结算了一次"就判长大
        assertFalse(GrowthAdvance.advanced(beforeMinutes = 150, afterMinutes = 150))
    }

    @Test
    fun returning_user_does_not_re_celebrate_every_session() {
        // 当年现场的回归钉：猫已在成猫档（2），而一键开始记住的 preForm 停在 1，
        // 于是 "2 > 1" 每次结算都成立、全屏揭晓每次都盖住结算页。
        // 现在 150 → 175 明确为 false：同档内继续攒分钟不揭晓。
        assertFalse(GrowthAdvance.advanced(beforeMinutes = 150, afterMinutes = 175))
    }

    @Test
    fun crossing_kitten_to_adult_advances() {
        // 89 → 90：幼猫 → 成猫，阈值含端点
        assertTrue(GrowthAdvance.advanced(beforeMinutes = 89, afterMinutes = 90))
    }

    @Test
    fun crossing_adult_to_spirit_advances() {
        assertTrue(GrowthAdvance.advanced(beforeMinutes = 599, afterMinutes = 600))
    }

    @Test
    fun crossing_spirit_to_celestial_advances() {
        assertTrue(GrowthAdvance.advanced(beforeMinutes = 1799, afterMinutes = 1800))
    }

    @Test
    fun staying_inside_a_high_bucket_never_advances() {
        // 已经是灵猫（3）再攒 25 分钟：仍然是 3，不弹揭晓
        assertFalse(GrowthAdvance.advanced(beforeMinutes = 600, afterMinutes = 625))
        // 天界神猫之后无限累加也不重复揭晓
        assertFalse(GrowthAdvance.advanced(beforeMinutes = 1800, afterMinutes = 1900))
    }

    @Test
    fun one_huge_session_can_advance_across_buckets() {
        // 单次极端长会话直接跨档：只揭晓一次（结算页只播一遍），仍判为 true
        assertTrue(GrowthAdvance.advanced(beforeMinutes = 0, afterMinutes = 1800))
    }

    @Test
    fun never_advances_backwards() {
        // 防御：完成后被编辑/删除而回退时，不能把"长大"当成庆祝播出来
        assertFalse(GrowthAdvance.advanced(beforeMinutes = 100, afterMinutes = 89))
    }
}
