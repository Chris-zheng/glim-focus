package com.chaozheng.glim.util

/**
 * 区分「熄屏 / 锁屏」与「切到别的 app」。
 *
 * 两者在生命周期上一模一样（都是 ON_STOP），但产品口径不同：
 * 熄屏不算离开，倒计时照走；切到别的 app 才走 20 秒宽容。
 */

/** 专注中进入后台时调用：开始判断这次离开是不是熄屏 / 锁屏 */
expect fun beginLockWatch()

/** 回到前台时调用：返回离开期间是否熄屏 / 锁屏过，并清空状态 */
expect fun consumeLockedWhileAway(): Boolean

/**
 * 本设备能否可靠识别锁屏。
 * iOS 需要设置了锁屏密码；识别不了时专注期间保持常亮，避免自动锁屏被误判为离开。
 */
expect fun canDetectScreenLock(): Boolean
