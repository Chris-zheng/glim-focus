package com.chaozheng.glim.domain.pro

/**
 * 购买相关的标识符 —— **全工程唯一真源**。
 *
 * 为什么要有这个文件：这四个字符串同时存在于五个地方 ——
 * RevenueCat 后台、App Store Connect、Play Console、这份代码、配置文档。
 * 任何一处拼错或改名，症状都不是编译失败，而是**线上「买了没反应」或「看不到商品」**：
 *
 * - entitlement 对不上 → 买成功但 `isPro()` 永远 false
 * - 商品 ID 对不上 → Offerings 拉不到这个商品
 * - offering / package 对不上 → 付费墙拿到空列表
 *
 * 所以：**代码里任何地方都不许再出现这些字面量**，一律引用这里。
 * `tools/check_billing_ids.py` 会在 CI 上拦住违例（包括文档与代码不一致）。
 */
object BillingIds {

    /** RevenueCat entitlement 的 lookup key。`customerInfo.entitlements[ENTITLEMENT]?.isActive` 认的就是它 */
    const val ENTITLEMENT = "glim_plus"

    /** 两端同名的商品 ID：iOS 非消耗型 / Android 一次性商品 */
    const val PRODUCT_ID = "glim_plus_lifetime"

    /** 默认 offering 的 lookup key */
    const val OFFERING = "default"

    /** 买断包的 package 标识（RevenueCat 预置的 Lifetime 类型） */
    const val PACKAGE = "\$rc_lifetime"

    /** 全部四个值，给自检页与测试遍历用 */
    val all: Map<String, String> = mapOf(
        "entitlement" to ENTITLEMENT,
        "product" to PRODUCT_ID,
        "offering" to OFFERING,
        "package" to PACKAGE,
    )
}
