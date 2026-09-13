package com.chaozheng.glim.util

import platform.UIKit.UIApplication

actual fun setFocusDisplayMode(active: Boolean) {
    // 允许自动锁屏：锁屏不算离开（见 ScreenLock）。
    // 例外：没有锁屏密码的设备识别不了锁屏，自动锁屏会被当成切走 → 这类设备专注期间仍保持常亮。
    // 亮度调节留给系统（iOS 不允许应用直接改亮度）
    UIApplication.sharedApplication.setIdleTimerDisabled(active && !canDetectScreenLock())
}
