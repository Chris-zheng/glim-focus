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

actual fun beginLockWatch() {
    endLockWatch()
    lockedWhileAway = false
    val app = UIApplication.sharedApplication
    if (!app.protectedDataAvailable) {
        lockedWhileAway = true
        NSLog("[Glim] lock-watch: protected data already unavailable at background -> locked")
        return
    }
    val generation = ++watchGeneration
    NSLog("[Glim] lock-watch: started (passcode=%@)", canDetectScreenLock().toString())
    observer = NSNotificationCenter.defaultCenter.addObserverForName(
        name = UIApplicationProtectedDataWillBecomeUnavailable,
        `object` = null,
        queue = NSOperationQueue.mainQueue,
    ) { _ ->
        lockedWhileAway = true
        NSLog("[Glim] lock-watch: ProtectedDataWillBecomeUnavailable -> locked")
        endLockWatch()
    }
    backgroundTask = app.beginBackgroundTaskWithExpirationHandler {
        NSLog("[Glim] lock-watch: background task expired")
        endLockWatch()
    }
    dispatch_after(
        dispatch_time(DISPATCH_TIME_NOW, LOCK_CHECK_DELAY_SECONDS * 1_000_000_000L),
        dispatch_get_main_queue(),
    ) {
        if (generation != watchGeneration) return@dispatch_after
        val available = UIApplication.sharedApplication.protectedDataAvailable
        if (!available) lockedWhileAway = true
        NSLog("[Glim] lock-watch: %lds check, protectedDataAvailable=%@", LOCK_CHECK_DELAY_SECONDS, available.toString())
        endLockWatch()
    }
}

actual fun consumeLockedWhileAway(): Boolean {
    watchGeneration++ // 作废尚未触发的兜底检查
    endLockWatch()
    val locked = lockedWhileAway
    lockedWhileAway = false
    NSLog("[Glim] lock-watch: foreground, lockedWhileAway=%@", locked.toString())
    return locked
}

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
