package com.chaozheng.glim.domain.widget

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
