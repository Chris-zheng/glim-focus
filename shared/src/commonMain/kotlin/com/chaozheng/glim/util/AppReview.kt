package com.chaozheng.glim.util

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

private const val KEY_REVIEW_ASKED = "review_asked"

/** 是否还没请求过 */
fun reviewNotAskedYet(): Boolean = prefsGetString(KEY_REVIEW_ASKED) != "1"

/**
 * 在合适的时机请求一次评分。已请求过则什么都不做。
 * @param eligible 调用方给出的时机判断（例如「刚收到第一封信」）
 */
fun maybeRequestAppReview(eligible: Boolean) {
    if (!eligible || !reviewNotAskedYet()) return
    prefsSetString(KEY_REVIEW_ASKED, "1")
    requestAppReview()
}
