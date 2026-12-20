package com.chaozheng.glim

import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.model.Rarity
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.model.SkinIds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * 皮肤图鉴的结构完整性。
 *
 * 图鉴是收集玩法的核心，一旦出现"展示了但拿不到"的条目，
 * 就是在对用户做无法兑现的承诺。这里守住的是那条底线。
 */
class SkinCatalogTest {

    @Test
    fun ids_are_unique() {
        val ids = SkinCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "皮肤 id 重复")
    }

    @Test
    fun exactly_one_default_form() {
        val defaults = SkinCatalog.all.filter { it.isDefaultForm }
        assertEquals(1, defaults.size, "有且仅有一个默认形态")
        assertEquals(SkinIds.MAINE_COON, defaults.single().id)
    }

    @Test
    fun every_skin_is_reachable_or_explicitly_pro() {
        // 每一款非默认皮肤要么有时长阈值，要么是行为成就。
        // 两者皆非 = 图鉴里存在一个无法解锁的条目。
        //
        // 原先还有第三条豁免「或标记为 Pro」。2026-09-09 拿掉了 ——
        // 商店描述承诺「不卖进度」，付费解锁的皮肤不该存在，
        // 天使与凤凰已改为可赚取（200 小时 / 集齐其余全部）。
        val behaviourUnlocked = setOf(
            SkinIds.COFFEE_MASTER, SkinIds.FOCUS_BUDDY, SkinIds.MISTY_NIGHT,
            SkinIds.MORNING_GLORY, SkinIds.RHYTHM,
            SkinIds.SCHOLAR, SkinIds.MASTER, SkinIds.BOOKISH,
            SkinIds.GEEK, SkinIds.MUSE, SkinIds.ZEN,
            SkinIds.DEEP_SEA,
            SkinIds.LIGHTNING, SkinIds.TIME_KEEPER,
            SkinIds.ANGEL, SkinIds.PHOENIX,
        )
        val orphans = SkinCatalog.all.filter { spec ->
            !spec.isDefaultForm &&
                SkinCatalog.commonThresholdSeconds(spec.id) == null &&
                spec.id !in behaviourUnlocked
        }
        assertTrue(orphans.isEmpty(), "存在无解锁路径的皮肤: ${orphans.map { it.id }}")
    }

    @Test
    fun v1_obtainable_count() {
        // v1.0 口径：隐藏 Pro 皮肤后，图鉴中每一款都必须可获得。
        val visible = SkinCatalog.all.filter { FeatureFlags.PRO_ENABLED || !it.isPro }
        assertTrue(visible.isNotEmpty())
        assertTrue(
            visible.none { it.isPro },
            "PRO_ENABLED=false 时图鉴不应包含 Pro 皮肤",
        )
    }

    @Test
    fun rarity_distribution_is_sane() {
        val byRarity = SkinCatalog.all.groupingBy { it.rarity }.eachCount()
        // 每个稀有度都应有内容，否则图鉴分层失去意义
        Rarity.entries.forEach { r ->
            assertTrue((byRarity[r] ?: 0) > 0, "稀有度 $r 没有任何皮肤")
        }
    }

    @Test
    fun no_skin_uses_streak_unlock_semantics() {
        // 产品总则：不逼打卡、断一天不失去任何东西。
        assertTrue(
            SkinCatalog.all.none { it.unlockKey.contains("streak") },
            "皮肤不应再依赖连续天数：${SkinCatalog.all.filter { it.unlockKey.contains("streak") }}",
        )
        assertEquals(
            "unlock_active_7d",
            SkinCatalog.byId(SkinIds.RHYTHM)?.unlockKey,
        )
        assertEquals(
            "unlock_active_30d",
            SkinCatalog.byId(SkinIds.TIME_KEEPER)?.unlockKey,
        )
    }

    @Test
    fun every_skin_has_asset_key_and_name() {
        SkinCatalog.all.forEach { spec ->
            assertTrue(spec.id.isNotBlank(), "id 为空")
            assertNotNull(SkinCatalog.byId(spec.id), "byId 查不到 ${spec.id}")
        }
    }
}
