package com.chaozheng.glim.util

/**
 * 跨平台触觉反馈（Haptics API）：
 * 1. playCatPurrHaptic(): 模拟猫咪打呼噜的 40Hz 肉感低频微震。
 * 2. playSoftTapHaptic(): 软萌轻触按压反馈，消除生硬数码感。
 */
expect fun playCatPurrHaptic()

expect fun playSoftTapHaptic()
