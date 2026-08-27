package com.chaozheng.glim.util

/**
 * 专注期间显示模式（Eco Dim）：
 * - 保持屏幕常亮（不熄屏）
 * - 降低屏幕亮度省电
 * 退出专注后恢复系统默认。
 */
expect fun setFocusDisplayMode(active: Boolean)
