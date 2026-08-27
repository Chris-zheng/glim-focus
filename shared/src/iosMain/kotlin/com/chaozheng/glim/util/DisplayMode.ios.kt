package com.chaozheng.glim.util

import platform.UIKit.UIApplication

actual fun setFocusDisplayMode(active: Boolean) {
    // 常亮（禁用自动锁屏）；亮度调节留给系统（iOS 不允许应用直接改亮度）
    UIApplication.sharedApplication.setIdleTimerDisabled(active)
}
