package com.chaozheng.glim.domain.activation

import com.chaozheng.glim.domain.InstallDay
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * 激活漏斗的一次性状态（本地，不上报内容）。
 *
 * 只回答一个问题：**这个用户有没有真的走完“第一次专注 → 第一次读到猫的话 →
 * 第一次读信 → 第一次分享”**。PostHog 也能按用户算 first，但客户端明确发出
 * `first_*` 事件，漏斗看板不需要再做去重与回填，也方便和付费/留存交叉。
 *
 * 所有方法都是同步的 prefs 读写；只存 "1"，不存时间戳 —— 时间由事件本身的
 * `timestamp` 和 `days_since_install` 提供。
 */
object ActivationStore {
    private const val KEY_FIRST_FOCUS_START = "activation_first_focus_start"
    private const val KEY_FIRST_FOCUS_COMPLETE = "activation_first_focus_complete"
    private const val KEY_FIRST_MEMORY_SEEN = "activation_first_memory_seen"
    private const val KEY_FIRST_DIARY_VIEW = "activation_first_diary_view"
    private const val KEY_FIRST_LETTER_OPEN = "activation_first_letter_open"
    private const val KEY_FIRST_SHARE_OPEN = "activation_first_share_open"
    private const val KEY_FIRST_PAYWALL_VIEW = "activation_first_paywall_view"

    fun markFirstFocusStart(): Boolean = markOnce(KEY_FIRST_FOCUS_START)
    fun markFirstFocusComplete(): Boolean = markOnce(KEY_FIRST_FOCUS_COMPLETE)
    fun markFirstMemorySeen(): Boolean = markOnce(KEY_FIRST_MEMORY_SEEN)
    fun markFirstDiaryView(): Boolean = markOnce(KEY_FIRST_DIARY_VIEW)
    fun markFirstLetterOpen(): Boolean = markOnce(KEY_FIRST_LETTER_OPEN)
    fun markFirstShareOpen(): Boolean = markOnce(KEY_FIRST_SHARE_OPEN)
    fun markFirstPaywallView(): Boolean = markOnce(KEY_FIRST_PAYWALL_VIEW)

    /** 所有激活事件共用的属性：安装第几天。 */
    fun commonProps(): Map<String, Any?> = mapOf(
        "days_since_install" to InstallDay.dayCount(),
    )

    private fun markOnce(key: String): Boolean {
        if (prefsGetString(key) != null) return false
        prefsSetString(key, "1")
        return true
    }
}
