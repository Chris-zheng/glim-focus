package com.chaozheng.glim.util

/**
 * 系统「减弱动态效果」是否打开。
 *
 * 两端语义不同，这里统一成一个布尔：
 * - iOS：设置 → 辅助功能 → 动态效果 → 减弱动态效果（`UIAccessibilityIsReduceMotionEnabled`）
 * - Android：没有同名开关，业界公认的信号是开发者选项里的
 *   **动画时长缩放 = 0**（`Settings.Global.ANIMATOR_DURATION_SCALE`），
 *   前庭敏感用户与省电用户都会把它关到 0。
 *
 * 读不到就当作"没开"：宁可多动，也不要因为读系统设置失败而把整个 app 变成静止画。
 */
expect fun systemReduceMotionEnabled(): Boolean
