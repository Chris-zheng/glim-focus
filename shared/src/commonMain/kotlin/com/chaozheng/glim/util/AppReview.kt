package com.chaozheng.glim.util

import com.chaozheng.glim.analytics.AnalyticsEvents
import com.chaozheng.glim.analytics.analyticsTrack

/**
 * 应用内评分引导。
 *
 * 为什么需要：评分数是 App Store / Play 搜索结果里直接显示的星级，
 * 既影响转化，也是排名输入之一。此前 app 里**完全没有**任何引导。
 *
 * 时机选在「第一封灯下信送达」而不是专注结束时：
 *  - 专注刚结束是仪式的收尾，弹窗会把它打断，而那正是这个 app 最不愿破坏的时刻；
 *  - 灯下信是好感最高的一刻，而且一周只会遇到一次，不会反复打扰。
 *
 * 平台弹窗都有自己的频次限制（iOS 一年最多 3 次，且用户可全局关闭），
 * 这里再加一层「一生只请求一次」的本地开关 —— 宁可少要，不要烦人。
 */
expect fun requestAppReview()

/**
 * 这次安装有没有可能真的弹出评分弹窗。
 *
 * Android 的坑：只有从 Play 装的应用才会弹，侧载（adb install / 本地打包）
 * 恒为静默无操作。而「一生一次」的开关是在**调用前**就打上的 ——
 * 于是侧载测试一次就把它烧掉了，等真的从 Play 装上正式版反而再也看不到，
 * 现象和「功能坏了」一模一样（实测确认，见 AppReview.android.kt 的说明）。
 * 所以先问一句「有可能弹吗」，不可能就不消耗这次机会。
 *
 * iOS 恒为 true：SKStoreReviewController 的频次与开关都由系统掌握，
 * app 侧没有可查询的等价状态。
 */
expect fun appReviewPossible(): Boolean

private const val KEY_REVIEW_ASKED = "review_asked"

/** 是否还没请求过 */
fun reviewNotAskedYet(): Boolean = prefsGetString(KEY_REVIEW_ASKED) != "1"

/**
 * 在合适的时机请求一次评分。已请求过、或这次安装根本弹不出时，什么都不做。
 *
 * 时机怎么算由调用方给出（见 `domain/review/ReviewTrigger.kt`）：
 * 那里管「配不配问」，这里只管「问过没有」。
 */
fun maybeRequestAppReview(eligible: Boolean) {
    if (!eligible || !reviewNotAskedYet() || !appReviewPossible()) return
    prefsSetString(KEY_REVIEW_ASKED, "1")
    // 埋点记在标记之后、请求之前：平台多半不会真的弹（配额 / 侧载 / 用户关掉了），
    // 我们量的是「有多少人走到了这一步」，不是「弹出来几次」——后一个数字拿不到。
    analyticsTrack(AnalyticsEvents.REVIEW_REQUESTED)
    requestAppReview()
}
