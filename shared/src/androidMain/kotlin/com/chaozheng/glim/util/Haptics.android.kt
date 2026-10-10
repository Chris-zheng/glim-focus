package com.chaozheng.glim.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.chaozheng.glim.data.appContext

private fun getVibrator(): Vibrator? {
    return runCatching {
        val ctx = appContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()
}

/**
 * 模拟猫咪打呼噜的 40Hz 肉感低频微震：
 * 避开老式马达猛烈震动的廉价感，采用波浪形微弱脉冲（40ms 微震 + 20ms 间歇）。
 */
actual fun playCatPurrHaptic() {
    val vibrator = getVibrator() ?: return
    if (!vibrator.hasVibrator()) return

    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // 40Hz 呼噜微震: 设定波形 timings = [0, 45, 25, 45, 25, 45]，amplitudes = [0, 40, 0, 40, 0, 40]
            val timings = longArrayOf(0, 45, 25, 45, 25, 45)
            val amplitudes = intArrayOf(0, 40, 0, 40, 0, 40)
            if (vibrator.hasAmplitudeControl()) {
                val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
                vibrator.vibrate(effect)
            } else {
                val effect = VibrationEffect.createWaveform(timings, -1)
                vibrator.vibrate(effect)
            }
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(longArrayOf(0, 45, 25, 45), -1)
        }
    }
}

/**
 * 软萌轻触反馈：
 * 极短（20ms）且振幅柔和的单次轻震，模拟肉垫轻触感。
 */
actual fun playSoftTapHaptic() {
    val vibrator = getVibrator() ?: return
    if (!vibrator.hasVibrator()) return

    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val effect = VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
            vibrator.vibrate(effect)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createOneShot(20, 50)
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(20)
        }
    }
}
