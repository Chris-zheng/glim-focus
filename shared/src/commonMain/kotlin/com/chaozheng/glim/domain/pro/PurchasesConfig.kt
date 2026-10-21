package com.chaozheng.glim.domain.pro

/**
 * RevenueCat 的客户端配置。
 *
 * 这里放的是 **public SDK key** —— 它天生就要打进 app 分发给所有人，
 * 不是机密（机密是 secret key，那个永远不进客户端、也不进仓库）。
 * 集中放一处而不是散在两端初始化代码里：换 key 时只改这个文件，
 * 也便于一眼看出两端配的是不是同一个项目。
 *
 * 项目：Glim Focus（`proj5ef4e298`）
 * - iOS  app `appdf7614978d`（bundle `com.chaozheng.glim`）
 * - Play app `app40ff978dfe`（包名 `com.chaozheng.glim`）
 *
 * 标识符（entitlement / 商品 / offering / package）见 [BillingIds]。
 */
object PurchasesConfig {

    /** App Store 侧的 public SDK key */
    const val IOS_PUBLIC_KEY = "appl_JMylOizHkAnEfPTlyFPxjbcgWgH"

    /** Play 侧的 public SDK key */
    const val ANDROID_PUBLIC_KEY = "goog_rocjrRdEoHHEdeCeINJyCUpDnqd"

    /**
     * 这两个 key 是否看起来是对的前缀。
     *
     * 不是为了防伪造，而是防手滑 —— 两端的 key 长得很像，粘反了的症状是
     * 「SDK 初始化没报错，但 offerings 永远为空」，很难查。
     */
    fun looksValid(key: String, expectedPrefix: String): Boolean =
        key.startsWith(expectedPrefix) && key.length > expectedPrefix.length + 20
}
