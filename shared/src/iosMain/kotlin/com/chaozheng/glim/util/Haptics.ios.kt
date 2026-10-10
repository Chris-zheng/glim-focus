package com.chaozheng.glim.util

import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle

/**
 * iOS 模拟猫咪打呼噜微震：
 * 使用 UIImpactFeedbackStyleSoft 产生最柔软、肉感的触觉冲击。
 * 触发轻触并准备下一次，营造低频轻柔呼噜脉冲。
 */
actual fun playCatPurrHaptic() {
    runCatching {
        val generator = UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleSoft)
        generator.prepare()
        generator.impactOccurredWithIntensity(0.5)
    }
}

/**
 * iOS 软萌轻触按压反馈：
 * 采用 UIImpactFeedbackStyleLight / Soft，极轻微触碰感。
 */
actual fun playSoftTapHaptic() {
    runCatching {
        val generator = UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight)
        generator.prepare()
        generator.impactOccurredWithIntensity(0.4)
    }
}
