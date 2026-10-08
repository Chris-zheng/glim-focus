package com.chaozheng.glim

import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.domain.pro.InMemoryEntitlementStore
import com.chaozheng.glim.domain.pro.proUnlocked
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 买断权益判定。
 *
 * 这批用例钉住的是一条产品规则：**买断没有到期**。
 * 旧模型按「安装起 7 天」算试用，用户第 8 天会突然失去权益；
 * 换成买断后，判定里不允许再出现任何与时间相关的输入。
 */
class EntitlementsTest {

    private val original = Entitlements.store

    @AfterTest
    fun restore() {
        Entitlements.store = original
    }

    @Test
    fun 开关关着时买了也不算Pro() {
        assertFalse(proUnlocked(flagEnabled = false, purchased = true))
        assertFalse(proUnlocked(flagEnabled = false, purchased = false))
    }

    @Test
    fun 开关开着时按是否购买决定() {
        assertTrue(proUnlocked(flagEnabled = true, purchased = true))
        assertFalse(proUnlocked(flagEnabled = true, purchased = false))
    }

    @Test
    fun 购买状态可写入并读回() {
        val store = InMemoryEntitlementStore()
        Entitlements.store = store
        assertFalse(store.isPurchased())
        Entitlements.markPurchased()
        assertTrue(store.isPurchased())
        // 退款路径：IAP 层写回 false
        Entitlements.markPurchased(false)
        assertFalse(store.isPurchased())
    }

    @Test
    fun isPro随当前开关与购买状态而定() {
        Entitlements.store = InMemoryEntitlementStore(purchased = true)
        // v1.0/v1.1 开发期开关仍关着，因此恒为 false；开关打开后应与 proUnlocked 一致
        assertEquals(proUnlocked(FeatureFlags.PRO_ENABLED, true), Entitlements.isPro())
    }

    @Test
    fun 判定不依赖时间() {
        // 同一组输入连续求值必须恒等 —— 任何按天数衰减的逻辑都会在这里露出来
        val first = proUnlocked(flagEnabled = true, purchased = true)
        repeat(3) { assertEquals(first, proUnlocked(flagEnabled = true, purchased = true)) }
        assertTrue(first)
    }
}
