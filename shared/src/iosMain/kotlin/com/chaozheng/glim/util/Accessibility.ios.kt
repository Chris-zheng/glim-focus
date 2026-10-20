package com.chaozheng.glim.util

import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

actual fun systemReduceMotionEnabled(): Boolean =
    runCatching { UIAccessibilityIsReduceMotionEnabled() }.getOrDefault(false)
