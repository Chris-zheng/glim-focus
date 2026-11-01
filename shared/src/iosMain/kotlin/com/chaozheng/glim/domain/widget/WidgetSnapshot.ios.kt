package com.chaozheng.glim.domain.widget

import com.chaozheng.glim.util.contentLanguage
import platform.Foundation.NSUserDefaults

actual fun syncWidgetSnapshot(snapshot: WidgetSnapshot) {
    try {
        val groupDefaults = NSUserDefaults(suiteName = WIDGET_GROUP) ?: NSUserDefaults.standardUserDefaults
        groupDefaults.setInteger(snapshot.todayMinutes.toLong(), forKey = "todayMinutes")
        groupDefaults.setInteger(snapshot.formLevel.toLong(), forKey = "formLevel")
        groupDefaults.setObject(snapshot.catName, forKey = "catName")
        groupDefaults.setBool(snapshot.awakened, forKey = "awakened")
        groupDefaults.setObject(snapshot.todaySentence, forKey = "todaySentence")
        groupDefaults.setInteger(snapshot.activeDays.toLong(), forKey = "activeDays")
        groupDefaults.setDouble(snapshot.lastUpdatedMillis.toDouble(), forKey = "lastUpdatedMillis")
        groupDefaults.setInteger(snapshot.snapshotEpochDay, forKey = "snapshotEpochDay")
        groupDefaults.setBool(snapshot.unlocked, forKey = "unlocked")
        // 语言跟着每次快照再写一遍，是为了自愈：老用户升级上来时
        // 共享容器里还没有这个键，不必等他们再去设置页点一次语言。
        groupDefaults.setObject(contentLanguage(), forKey = KEY_WIDGET_APP_LANG)
        groupDefaults.synchronize()
    } catch (_: Throwable) {
        // 静默容错
    }
}

/** 小组件共享容器（App Group）。iOS 侧只有这一处定义。 */
internal const val WIDGET_GROUP = "group.com.chaozheng.glim"

/** 应用内选定语言在共享容器里的键。Swift 侧 `WidgetCopy` 读的是同一个键。 */
internal const val KEY_WIDGET_APP_LANG = "appLang"

/**
 * 把「应用内选定的语言」写进 App Group，供小组件取用。
 *
 * 为什么非写不可：应用内语言覆盖是往 **app 自己**的 defaults 域写 AppleLanguages
 * （见 [com.chaozheng.glim.util.applyAppLanguage]）。小组件扩展是另一个 bundle、
 * 另一个 defaults 域，读不到那个覆盖 —— 它只能看见系统语言。于是用户在设置里
 * 选了中文、系统是英文时，app 是中文而桌面上的小组件是英文。
 *
 * @param lang 已归一的内容语言（"zh" / "en"），与 [contentLanguage] 同一口径 ——
 *   小组件上的文案与猫写的那句日记不会各说各话。
 */
internal fun syncWidgetAppLanguage(lang: String) {
    try {
        val groupDefaults = NSUserDefaults(suiteName = WIDGET_GROUP) ?: return
        groupDefaults.setObject(lang, forKey = KEY_WIDGET_APP_LANG)
        groupDefaults.synchronize()
    } catch (_: Throwable) {
        // 静默容错：语言写不进去只会让小组件回落到系统语言，不该连带影响设置页
    }
}
