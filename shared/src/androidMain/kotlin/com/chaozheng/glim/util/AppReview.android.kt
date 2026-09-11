package com.chaozheng.glim.util

import com.chaozheng.glim.data.appContext
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * Android 评分：Play In-App Review。
 *
 * 两点与 iOS 不同，测试时容易误判为「坏了」：
 *  1. 只有从 Play 安装的版本才会真的弹窗，本地 debug 安装恒为静默无操作；
 *  2. Play 同样有自己的配额，短期内重复调用会被忽略。
 * 因此这里不做任何 UI 反馈 —— 弹不出来是正常路径，不是错误。
 */
actual fun requestAppReview() {
    val ctx = appContext
    val activity = ActivityHolder.current ?: return
    val manager = ReviewManagerFactory.create(ctx)
    manager.requestReviewFlow().addOnCompleteListener { task ->
        if (task.isSuccessful) {
            manager.launchReviewFlow(activity, task.result)
        }
    }
}
