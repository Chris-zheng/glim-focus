@file:OptIn(ExperimentalForeignApi::class)

package com.chaozheng.glim.util

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSLog
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthentication
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationProtectedDataWillBecomeUnavailable
import platform.UIKit.UIBackgroundTaskIdentifier
import platform.UIKit.UIBackgroundTaskInvalid
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.NSObjectProtocol
import platform.darwin.dispatch_after
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_time

/**
 * iOS 没有公开的锁屏事件，改用「受保护数据是否可用」间接判断：
 * 设置了锁屏密码的设备，锁屏约 10 秒后 protectedDataAvailable 变为 false。
 *
 * 做法：进入后台时申请一小段后台执行时间，监听 ProtectedDataWillBecomeUnavailable，
 * 并在第 [LOCK_CHECK_DELAY_SECONDS] 秒兜底查一次 —— 都落在 20 秒宽容期之内。
 * 没有锁屏密码的设备判断不了，由 [canDetectScreenLock] 返回 false，专注期间保持常亮。
 * **模拟器没有锁屏密码，因此在模拟器上锁屏一律按离开处理；锁屏识别只能真机验证（TC-61）。**
 *
 * 不用 `com.apple.springboard.lockcomplete` 一类私有通知：审核有被拒风险。
 *
 * 诊断：判定过程以 `[Glim] lock-watch` 前缀写入系统日志（Console.app 过滤即可），不含任何用户数据。
 */
private const val LOCK_CHECK_DELAY_SECONDS = 15L

private var lockedWhileAway = false
private var observer: NSObjectProtocol? = null
private var backgroundTask: UIBackgroundTaskIdentifier = UIBackgroundTaskInvalid
private var watchGeneration = 0

/**
 * 写系统日志。**不要给 NSLog 的可变参数传 Kotlin 值**：Kotlin/Native 不会把可变参数里的
 * Kotlin String 桥接成 NSString，`%@` 会把字符串字节当对象指针解引用 —— 进专注页即崩溃
 * （EXC_BAD_ACCESS，崩溃地址是 "false" 的 ASCII）。消息在 Kotlin 里拼好，`%` 转义后作格式串。
 * 回归测试见 iosTest/ScreenLockIosTest。
 */
private fun lockLog(message: String) {
    NSLog("[Glim] lock-watch: " + message.replace("%", "%%"))
}

actual fun beginLockWatch() {
    endLockWatch()
    lockedWhileAway = false
    val app = UIApplication.sharedApplication
    if (!app.protectedDataAvailable) {
        lockedWhileAway = true
        lockLog("protected data already unavailable at background -> locked")
        return
    }
    val generation = ++watchGeneration
    lockLog("started (passcode=${canDetectScreenLock()})")
    observer = NSNotificationCenter.defaultCenter.addObserverForName(
        name = UIApplicationProtectedDataWillBecomeUnavailable,
        `object` = null,
        queue = NSOperationQueue.mainQueue,
    ) { _ ->
        lockedWhileAway = true
        lockLog("ProtectedDataWillBecomeUnavailable -> locked")
        endLockWatch()
    }
    backgroundTask = app.beginBackgroundTaskWithExpirationHandler {
        lockLog("background task expired")
        endLockWatch()
    }
    dispatch_after(
        dispatch_time(DISPATCH_TIME_NOW, LOCK_CHECK_DELAY_SECONDS * 1_000_000_000L),
        dispatch_get_main_queue(),
    ) {
        if (generation != watchGeneration) return@dispatch_after
        val available = UIApplication.sharedApplication.protectedDataAvailable
        if (!available) lockedWhileAway = true
        lockLog("${LOCK_CHECK_DELAY_SECONDS}s check, protectedDataAvailable=$available")
        endLockWatch()
    }
}

actual fun consumeLockedWhileAway(): Boolean {
    watchGeneration++ // 作废尚未触发的兜底检查
    endLockWatch()
    val locked = lockedWhileAway
    lockedWhileAway = false
    lockLog("foreground, lockedWhileAway=$locked")
    return locked
}

/**
 * 非消费读取。
 *
 * **时序注意**：iOS 的判定是异步的（见 [beginLockWatch] 的 15 秒兜底），
 * 所以刚进后台时这里通常还是 false。若进程在判定完成前被杀，补录会按「切走」处理 ——
 * 保守方向（不白送时长），但会牺牲"熄屏到点算完成"这一点。
 * 这一点无法在不改动判定逻辑的前提下消除（判定结果要到后台才落地）。
 */
actual fun peekLockedWhileAway(): Boolean = lockedWhileAway

/** 设备是否设置了锁屏密码（不弹任何授权框） */
actual fun canDetectScreenLock(): Boolean =
    LAContext().canEvaluatePolicy(LAPolicyDeviceOwnerAuthentication, error = null)

private fun endLockWatch() {
    observer?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
    observer = null
    if (backgroundTask != UIBackgroundTaskInvalid) {
        UIApplication.sharedApplication.endBackgroundTask(backgroundTask)
        backgroundTask = UIBackgroundTaskInvalid
    }
}
