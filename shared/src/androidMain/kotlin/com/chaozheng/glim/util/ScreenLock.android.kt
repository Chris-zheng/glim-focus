package com.chaozheng.glim.util

import android.app.KeyguardManager
import android.content.Context
import android.os.PowerManager
import com.chaozheng.glim.data.appContext

private var lockedWhileAway = false

/**
 * Android：ON_STOP 发生时屏幕已经进入非交互状态（熄屏在前、Activity 停止在后），
 * 所以此刻读 isInteractive 即可区分。切到别的 app 时屏幕是亮的、键盘锁未上。
 */
actual fun beginLockWatch() {
    val pm = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
    val km = appContext.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
    lockedWhileAway = !pm.isInteractive || km.isKeyguardLocked
}

actual fun consumeLockedWhileAway(): Boolean {
    val locked = lockedWhileAway
    lockedWhileAway = false
    return locked
}

actual fun canDetectScreenLock(): Boolean = true
