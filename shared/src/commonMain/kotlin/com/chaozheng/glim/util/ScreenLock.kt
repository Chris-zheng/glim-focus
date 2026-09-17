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
 * 非消费地读取「本次离开是否熄屏 / 锁屏」——**不改变状态**，[consumeLockedWhileAway] 随后照常工作。
 *
 * 只用于一件事：进入后台时把离开方式**持久化**（见 `ActiveSessionStore.markLeft`），
 * 供进程被杀后的补录判定使用。内存里的判断会随进程消失，而补录时又必须区分
 * 「熄屏到点（该记满）」与「切走让系统杀进程（不该记满）」。
 *
 * 注意 iOS 的时序：那里的判断是异步的（监听 protectedDataWillBecomeUnavailable，
 * 最长 15 秒兜底），所以刚进后台时这个值通常还是 false。也就是说 iOS 上
 * **进程若在判定完成前就被杀，会按「切走」补录** —— 保守方向，不会白送时长。
 */
expect fun peekLockedWhileAway(): Boolean

/**
 * 本设备能否可靠识别锁屏。
 * iOS 需要设置了锁屏密码；识别不了时专注期间保持常亮，避免自动锁屏被误判为离开。
 */
expect fun canDetectScreenLock(): Boolean
