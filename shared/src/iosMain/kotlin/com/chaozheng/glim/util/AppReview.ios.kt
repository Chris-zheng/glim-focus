package com.chaozheng.glim.util

import platform.StoreKit.SKStoreReviewController

/**
 * iOS 评分：SKStoreReviewController。
 *
 * 系统自己决定要不要真的弹（一年最多 3 次，用户可在设置里全局关闭），
 * 所以调用方不能假设一定会出现，也没有回调可用。
 */
actual fun requestAppReview() {
    SKStoreReviewController.requestReview()
}
