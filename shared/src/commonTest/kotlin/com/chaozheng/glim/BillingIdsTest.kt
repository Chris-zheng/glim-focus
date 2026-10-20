package com.chaozheng.glim

import com.chaozheng.glim.domain.pro.BillingIds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 购买标识符的形状约束。
 *
 * 这些值本身由 `tools/check_billing_ids.py` 跨「代码 / 文档」比对；
 * 这里钉的是**改动时最容易出的那几种错**：大小写、空格、两端不一致。
 */
class BillingIdsTest {

    @Test
    fun 四个值都不为空且无空白() {
        BillingIds.all.forEach { (name, value) ->
            assertTrue(value.isNotBlank(), "$name 为空")
            assertEquals(value.trim(), value, "$name 两端有空白：'$value'")
            assertFalse(value.contains(' '), "$name 含空格：'$value'")
        }
    }

    @Test
    fun 商品与权益用小写加下划线() {
        // 商店两端都对大小写敏感，RevenueCat 的 bundle id 大小写不符就会让 offerings 返空
        listOf(BillingIds.ENTITLEMENT, BillingIds.PRODUCT_ID).forEach {
            assertTrue(Regex("^[a-z0-9_]+$").matches(it), "应为小写字母数字下划线：'$it'")
        }
    }

    @Test
    fun 商品ID以权益名开头() {
        // 约定：商品属于哪个权益，看前缀就知道。将来加第二个商品时仍然成立
        assertTrue(
            BillingIds.PRODUCT_ID.startsWith(BillingIds.ENTITLEMENT),
            "商品 '${BillingIds.PRODUCT_ID}' 应以权益 '${BillingIds.ENTITLEMENT}' 开头",
        )
    }

    @Test
    fun 买断包用RevenueCat预置类型() {
        // 自定义 package key 也能跑，但预置的 $rc_lifetime 在仪表盘与报表里才会被识别为买断
        assertEquals("\$rc_lifetime", BillingIds.PACKAGE)
    }
}
