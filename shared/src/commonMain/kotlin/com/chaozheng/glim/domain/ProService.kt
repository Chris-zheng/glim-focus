package com.chaozheng.glim.domain

/**
 * Pro 订阅状态占位。
 * TODO: IAP 接入后改为真实订阅状态（StoreKit2 / Play Billing + 服务端校验）；
 * 当前开发期默认开启以便测试 Pro 功能。Release 前必须改为真实订阅。
 */
object ProService {
    var isPro: Boolean = true
}
