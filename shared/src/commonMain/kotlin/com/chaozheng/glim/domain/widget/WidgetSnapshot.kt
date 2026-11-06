package com.chaozheng.glim.domain.widget

import com.chaozheng.glim.model.SkinIds

/**
 * 桌面小组件（WidgetKit / Android Glance / AppWidget）轻量级数据快照。
 * 由于桌面小组件运行在独立进程（iOS Widget Extension / Android AppWidget），
 * 无法也不应直接共享打开 Room 数据库连接。
 * 每次专注结算或应用前后台切换时，将最新状态写入平台共享存储（iOS: AppGroup UserDefaults, Android: Widget SharedPreferences），
 * 保持桌面小组件极致省电、零锁死、高频微更新。
 */
data class WidgetSnapshot(
    val todayMinutes: Int = 0,
    val formLevel: Int = 1,
    val catName: String = "",
    val awakened: Boolean = false,
    val todaySentence: String = "",
    /** 有专注记录的不同天数（累计，不要求连续） */
    val activeDays: Int = 0,
    val lastUpdatedMillis: Long = 0L,
    /** 快照所属的本地日期（epochDay）。Widget 用它判断是否跨天。 */
    val snapshotEpochDay: Long = 0L,
    /** 是否已解锁 Glim+。false 时小组件只显示一句说明，不显示任何真实数据 */
    val unlocked: Boolean = false,
    /**
     * 当前穿着的皮肤。小组件画哪只猫由 (formLevel, awakened, skinId) 三者共同决定，
     * 见 [com.chaozheng.glim.ui.skins.catDisplayImagePath] —— 前两个本来就在，
     * 少了这个的话换过装的用户在桌面上看到的会是默认缅因猫。
     */
    val skinId: String = SkinIds.MAINE_COON,
)

/**
 * 小组件是 Glim+ 内容（见《未来开发计划》§二·B：「看得见」那一档）。
 *
 * 未解锁时**不是把数据写进去再让小组件自己藏起来**，而是根本不写 ——
 * 共享容器（AppGroup / SharedPreferences）里留着上次的真实数据，
 * 退款或未购买的人把小组件拖上桌面就能看到，等于权益门形同虚设。
 * 所以这里把数据整个清空，只留一个 `unlocked = false` 的标记。
 *
 * 清空也顺带解决了"退款后桌面还停着上周数据"这种更尴尬的情况。
 */
fun widgetSnapshotFor(data: WidgetSnapshot, isPro: Boolean): WidgetSnapshot =
    if (isPro) data.copy(unlocked = true) else WidgetSnapshot(unlocked = false)

/** 平台实现：将快照同步至桌面小组件共享容器并触发刷新 */
expect fun syncWidgetSnapshot(snapshot: WidgetSnapshot)

/**
 * 平台实现：把当前这只猫的图写进共享容器（未解锁时改为删除）。
 *
 * 和 [syncWidgetSnapshot] 分开，是因为这一步要读资源字节、必须 suspend，而那几个
 * 数字键得在调用返回前落地。图慢一拍无妨：新图写进去之前小组件画的是上一张。
 *
 * 未解锁时删文件而不是留着，和 [widgetSnapshotFor] 清空数据是同一条理由 ——
 * 退款的人桌面上不该还留着他那只猫。
 */
expect suspend fun syncWidgetCatArt(snapshot: WidgetSnapshot)

/**
 * 猫图在共享存储里的固定文件名。固定而不带内容指纹，是为了不必做清理 ——
 * 换一次装就覆盖一次，两端都永远只有一张。
 *
 * 公开是因为 Android 的 `GlimAppWidgetProvider` 在另一个 Gradle 模块里，
 * 它读的就是这个文件 —— 这是应用与小组件之间的契约，不该各写一份字面量。
 */
const val WIDGET_CAT_ART_FILE = "widget-cat.jpg"

/** 当前写进去的是哪张图（composeResources 下的相对路径）。只给应用自己判断"要不要重写"。 */
internal const val KEY_WIDGET_CAT_ART = "catArt"

/**
 * 同步小组件的唯一入口：数字和图一起走。
 *
 * 之所以包一层，是因为分成两个函数后最容易出的错就是「只调了一个」——
 * 换装时只写了 skinId 没换图，桌面上名字变了猫没变，比不变更让人困惑。
 */
suspend fun syncWidget(snapshot: WidgetSnapshot) {
    syncWidgetSnapshot(snapshot)
    syncWidgetCatArt(snapshot)
}
