package com.chaozheng.glim

import com.chaozheng.glim.domain.pro.BillingIds
import com.chaozheng.glim.domain.pro.StoreDiagnosis
import com.chaozheng.glim.domain.pro.diagnoseErrorCode
import com.chaozheng.glim.domain.pro.diagnoseOfferings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 「付费墙上什么都没有」是接 RevenueCat 最常见的症状，而原因有五六种。
 * 这些测试把每一种原因钉在一个确定的结论上 —— 以后再出现空付费墙，
 * 看一眼 diagnosis 就知道该去后台哪一节，不用再逐项试。
 */
class StoreDiagnosisTest {

    private fun ok() = diagnoseOfferings(
        offeringIds = setOf(BillingIds.OFFERING),
        packageIdsInTarget = setOf(BillingIds.PACKAGE),
        productIdInPackage = BillingIds.PRODUCT_ID,
    )

    @Test
    fun 全部配对时为OK() {
        assertEquals(StoreDiagnosis.OK, ok())
        assertFalse(StoreDiagnosis.OK.isConfigIssue)
    }

    @Test
    fun 后台没有任何offering() {
        val d = diagnoseOfferings(emptySet(), null, null)
        assertEquals(StoreDiagnosis.NO_OFFERINGS, d)
        assertTrue(d.isConfigIssue)
    }

    @Test
    fun offering名字对不上() {
        // 后台建了 offering，但叫别的名字 —— SDK 不会报错，只会返回 null
        val d = diagnoseOfferings(setOf("premium"), null, null)
        assertEquals(StoreDiagnosis.OFFERING_MISSING, d)
    }

    @Test
    fun offering在但没挂package() {
        val d = diagnoseOfferings(setOf(BillingIds.OFFERING), emptySet(), null)
        assertEquals(StoreDiagnosis.PACKAGE_MISSING, d)
    }

    @Test
    fun package在但没挂商品() {
        val d = diagnoseOfferings(
            offeringIds = setOf(BillingIds.OFFERING),
            packageIdsInTarget = setOf(BillingIds.PACKAGE),
            productIdInPackage = null,
        )
        assertEquals(StoreDiagnosis.PACKAGE_MISSING, d)
    }

    @Test
    fun 商品ID与代码不一致() {
        // 两端商品必须同名；在后台把 package 挂到 entitlement 的名字上
        // （真实手滑过的那种）就会落到这里
        val d = diagnoseOfferings(
            offeringIds = setOf(BillingIds.OFFERING),
            packageIdsInTarget = setOf(BillingIds.PACKAGE),
            productIdInPackage = BillingIds.ENTITLEMENT,
        )
        assertEquals(StoreDiagnosis.PRODUCT_ID_MISMATCH, d)
        assertTrue(d.isConfigIssue)
    }

    @Test
    fun 错误码归类() {
        assertEquals(StoreDiagnosis.STORE_PROBLEM, diagnoseErrorCode(2))
        assertEquals(StoreDiagnosis.PRODUCT_UNAVAILABLE, diagnoseErrorCode(5))
        assertEquals(StoreDiagnosis.NETWORK, diagnoseErrorCode(10))
        assertEquals(StoreDiagnosis.CREDENTIALS, diagnoseErrorCode(11))
        assertEquals(StoreDiagnosis.NOT_CONFIGURED, diagnoseErrorCode(23))
        assertEquals(StoreDiagnosis.UNKNOWN, diagnoseErrorCode(999))
    }

    @Test
    fun 网络与商店问题不算配置问题() {
        // 这条决定了 UI 要不要提示"重试" —— 配置问题重试一万次也不会好
        assertFalse(StoreDiagnosis.NETWORK.isConfigIssue)
        assertFalse(StoreDiagnosis.STORE_PROBLEM.isConfigIssue)
        assertFalse(StoreDiagnosis.PRODUCT_UNAVAILABLE.isConfigIssue)
        assertTrue(StoreDiagnosis.CREDENTIALS.isConfigIssue)
    }
}
