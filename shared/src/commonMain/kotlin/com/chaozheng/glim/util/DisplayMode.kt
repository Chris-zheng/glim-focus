package com.chaozheng.glim.util

/**
 * 专注期间显示模式（Eco Dim）：
 * - 允许系统按用户设置自动熄屏（2026-09-13 起）：熄屏 / 锁屏不算离开，计时照走
 *   —— 照顾有屏幕使用时间或电量顾虑的用户。识别不了锁屏的设备（iOS 未设锁屏密码）仍保持常亮
 * - 降低屏幕亮度省电（仅 Android，iOS 不允许应用改亮度）
 * 退出专注后恢复系统默认。
 */
expect fun setFocusDisplayMode(active: Boolean)
