package com.chaozheng.glim.util

/**
 * 应用内语言覆盖。
 *
 * 背景：Compose Multiplatform 1.11 没有公开的 locale 覆盖 API ——
 * `LocalComposeEnvironment` / `ComposeEnvironment` 与 `ResourceEnvironment`
 * 的构造函数全部是 internal（已实测确认）。因此无法在进程内直接切换
 * 资源解析所用的语言。
 *
 * 采用的方案是**平台层覆盖**：让系统在本 app 的作用域内报告目标语言，
 * CMP 的自动解析随之命中对应的 values-* 目录。
 *   - iOS：写入本 app 域的 AppleLanguages（实测有效，需重启进程生效）
 *   - Android：Per-app language（API 33+ LocaleManager / 以下走 AppCompat 委托）
 *
 * 此前这里是空的 —— 设置页的语言选择只把结果存进 prefs 从未使用，
 * 用户点选后重启仍是系统语言，是一个"界面在、行为不在"的坏开关。
 */

/** 语言取值：null 或 "system" 表示跟随系统 */
const val LANG_SYSTEM = "system"
const val LANG_ZH = "zh"
const val LANG_EN = "en"

/** 用户所选语言的存储键。生成端与界面端必须读同一个键，否则会各说各话。 */
const val KEY_APP_LANG = "app_lang"

/**
 * 生成内容（日记、灯下信）该用哪种语言。
 *
 * 必须走这里，不能直接用 [currentSystemLanguage] —— 那读的是**系统**语言，
 * 完全绕过了应用内的语言选择。用户在设置里选了中文、系统是英文时，
 * 界面是中文而日记是英文（实测确认）。
 *
 * 只支持中/英两套文案，其余语言一律落到英文。
 */
fun contentLanguage(): String {
    val chosen = prefsGetString(KEY_APP_LANG)
    val tag = if (chosen.isNullOrBlank() || chosen == LANG_SYSTEM) currentSystemLanguage() else chosen
    return normalizeContentLanguage(tag)
}

/**
 * 把任意语言标签（"zh-Hans" / "en-US" / [LANG_SYSTEM] …）归一为 "zh" / "en"。
 *
 * 单独抽出来，是为了让「还没写进 prefs 就要知道结果」的调用方也能用上同一条规则 ——
 * iOS 的 [applyAppLanguage] 要在这一刻把语言同步给小组件，不能依赖
 * 调用方是否已经先写过 prefs。
 */
internal fun normalizeContentLanguage(tag: String): String =
    if (tag.startsWith(LANG_ZH)) LANG_ZH else LANG_EN

/**
 * 应用语言覆盖。
 *
 * @param tag [LANG_SYSTEM] / [LANG_ZH] / [LANG_EN]
 * @return true 表示需要重启进程才能看到变化（iOS 恒为 true）
 */
expect fun applyAppLanguage(tag: String): Boolean

/** 把内部取值映射为平台可识别的 BCP-47 标签；跟随系统时返回 null */
internal fun bcp47Of(tag: String): String? = when (tag) {
    LANG_ZH -> "zh-Hans"
    LANG_EN -> "en"
    else -> null
}
