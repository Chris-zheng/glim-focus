package com.chaozheng.glim.util

import android.os.Build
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

/** Play 商店自身的包名 —— 它出现在这里就说明这次安装来自 Play */
private const val PLAY_STORE_PACKAGE = "com.android.vending"

/**
 * 只有「安装来源是 Play」才值得消耗那一次机会。
 *
 * 侧载包（adb install、本地打包给测试机）调用 requestReviewFlow 一定静默无操作，
 * 但标记已经打上了 —— 之后从 Play 装上正式版，评分弹窗再也不会出现，
 * 而且没有任何日志或 UI 能看出原因。这是本项目测试期最容易踩的坑：
 * 我们自己正是用 adb 装的包在跑 TC 用例。
 *
 * 查询失败一律当作「不弹」：宁可这次不要，也不要把它永久烧掉。
 */
actual fun appReviewPossible(): Boolean {
    val ctx = appContext
    val installer = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            ctx.packageManager.getInstallSourceInfo(ctx.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            ctx.packageManager.getInstallerPackageName(ctx.packageName)
        }
    }.getOrNull()
    return installer == PLAY_STORE_PACKAGE
}
