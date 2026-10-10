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
    val currentStreakDays: Int = 0,
    val lastUpdatedMillis: Long = 0L,
)

/** 平台实现：将快照同步至桌面小组件共享容器并触发刷新 */
expect fun syncWidgetSnapshot(snapshot: WidgetSnapshot)
