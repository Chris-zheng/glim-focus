package com.chaozheng.glim.domain.widget

import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.ui.skins.catDisplayImagePath
import com.chaozheng.glim.util.contentLanguage
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDefaults
import platform.Foundation.create
import platform.Foundation.writeToFile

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
        WidgetBridge.reloadTimelines?.invoke()
    } catch (_: Throwable) {
        // 静默容错
    }
}

/**
 * Swift 侧注入的小组件刷新钩子。
 *
 * 为什么要绕这一圈：`WidgetCenter` 是 Swift-only —— WidgetKit 的 ObjC 头文件
 * （`WidgetKit.h` / `WGWidgetDefines.h`）里没有它，Kotlin/Native 的 cinterop
 * 看不见，所以刷新只能由 Swift 发起。注入点在 `iOSApp.swift`。
 *
 * 在此之前 `GlimWidget.swift` 里那句「专注结算时通过 reloadAllTimelines 即刻刷新」
 * 是空头支票：全仓搜不到任何调用，iOS 小组件只靠自己 30 分钟的 timeline policy
 * 更新。Android 一侧一直是对的（`syncWidgetSnapshot` 发 ACTION_WIDGET_UPDATE 广播）。
 */
object WidgetBridge {
    var reloadTimelines: (() -> Unit)? = null
}

/** 小组件共享容器（App Group）。iOS 侧只有这一处定义。 */
internal const val WIDGET_GROUP = "group.com.chaozheng.glim"

/** 应用内选定语言在共享容器里的键。Swift 侧 `WidgetCopy` 读的是同一个键。 */
internal const val KEY_WIDGET_APP_LANG = "appLang"

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual suspend fun syncWidgetCatArt(snapshot: WidgetSnapshot) {
    try {
        val fm = NSFileManager.defaultManager
        val groupDefaults = NSUserDefaults(suiteName = WIDGET_GROUP) ?: return
        val dir = fm.containerURLForSecurityApplicationGroupIdentifier(WIDGET_GROUP)?.path ?: return
        val file = "$dir/$WIDGET_CAT_ART_FILE"

        // 未解锁时删掉，和 widgetSnapshotFor 清空数据是同一条理由：
        // 退款的人桌面上不该还留着他那只猫。
        if (!snapshot.unlocked) {
            fm.removeItemAtPath(file, null)
            groupDefaults.removeObjectForKey(KEY_WIDGET_CAT_ART)
            groupDefaults.synchronize()
            return
        }

        val path = catDisplayImagePath(snapshot.formLevel, snapshot.awakened, snapshot.skinId)
        // 还是同一只猫就什么都不做：这些图一张 300~450KB，每次结算都重写一遍
        // 既费电又无意义（文件内容是打包进去的，不会变）。
        if (groupDefaults.stringForKey(KEY_WIDGET_CAT_ART) == path && fm.fileExistsAtPath(file)) return

        val bytes = Res.readBytes(path)
        if (bytes.isEmpty()) return
        val written = bytes.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
                .writeToFile(file, atomically = true)
        }
        if (!written) return

        groupDefaults.setObject(path, forKey = KEY_WIDGET_CAT_ART)
        groupDefaults.synchronize()
        WidgetBridge.reloadTimelines?.invoke()
    } catch (_: Throwable) {
        // 静默容错：图没写成只是桌面上少一只猫，不该把专注结算带下水
    }
}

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
