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

/**
 * iOS 没有可查询的等价状态：弹不弹、弹过几次、用户是否在设置里关掉，
 * 全在系统手里，app 侧既查不到也影响不了。所以这里恒为 true，
 * 由上面的「一生一次」开关负责别烦到人。
 *
 * （Android 需要这个判断是因为侧载包一定弹不出来，见 AppReview.android.kt。）
 */
actual fun appReviewPossible(): Boolean = true
