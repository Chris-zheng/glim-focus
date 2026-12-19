@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package com.chaozheng.glim.util

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.AVFAudio.setActive
import platform.Foundation.NSData
import platform.Foundation.dataWithBytes

/**
 * iOS 前台双轨声景引擎：
 * 严格使用 `AVAudioSessionCategoryAmbient`：
 * 1. 自动尊重 iPhone 物理静音拨片；
 * 2. 与用户正在播放的 Apple Music / Spotify / 播客和平共存，不抢占音频焦点；
 * 3. 纯前台播放，无需申请 `UIBackgroundModes: audio`，零 App Store 审核风险。
 */
actual object SoundEngine {
    private var sessionConfigured = false
    private var ambientTrackId: String? = null
    private var ambientPlayer: AVAudioPlayer? = null
    private var bgmTrackId: String? = null
    private var bgmPlayer: AVAudioPlayer? = null
    private var sfxPlayer: AVAudioPlayer? = null

    private fun ensureSession() {
        if (sessionConfigured) return
        runCatching {
            val session = AVAudioSession.sharedInstance()
            session.setCategory(AVAudioSessionCategoryAmbient, error = null)
            session.setActive(true, error = null)
            sessionConfigured = true
        }
    }

    private fun ByteArray.toNSData(): NSData = usePinned { pinned ->
        NSData.dataWithBytes(pinned.addressOf(0), size.toULong())
    }

    actual fun setAmbientLoop(trackId: String?, audioBytes: ByteArray?, volume: Float) {
        val vol = volume.coerceIn(0f, 1f)
        if (trackId == null || audioBytes == null) {
            ambientPlayer?.stop()
            ambientPlayer = null
            ambientTrackId = null
            return
        }
        if (trackId == ambientTrackId && ambientPlayer != null) {
            ambientPlayer?.setVolume(vol, fadeDuration = 0.4)
            if (ambientPlayer?.isPlaying() != true) ambientPlayer?.play()
            return
        }
        runCatching {
            ensureSession()
            ambientPlayer?.stop()
            val player = AVAudioPlayer(data = audioBytes.toNSData(), error = null)
            player.numberOfLoops = -1
            player.volume = 0f
            player.prepareToPlay()
            player.play()
            player.setVolume(vol, fadeDuration = 0.7)
            ambientPlayer = player
            ambientTrackId = trackId
        }
    }

    actual fun setAmbientVolume(volume: Float) {
        ambientPlayer?.setVolume(volume.coerceIn(0f, 1f), fadeDuration = 0.15)
    }

    actual fun setBgmLoop(trackId: String?, audioBytes: ByteArray?, volume: Float) {
        val vol = volume.coerceIn(0f, 1f)
        if (trackId == null || audioBytes == null) {
            bgmPlayer?.stop()
            bgmPlayer = null
            bgmTrackId = null
            return
        }
        if (trackId == bgmTrackId && bgmPlayer != null) {
            bgmPlayer?.setVolume(vol, fadeDuration = 0.4)
            if (bgmPlayer?.isPlaying() != true) bgmPlayer?.play()
            return
        }
        runCatching {
            ensureSession()
            bgmPlayer?.stop()
            val player = AVAudioPlayer(data = audioBytes.toNSData(), error = null)
            player.numberOfLoops = -1
            player.volume = 0f
            player.prepareToPlay()
            player.play()
            player.setVolume(vol, fadeDuration = 0.9)
            bgmPlayer = player
            bgmTrackId = trackId
        }
    }

    actual fun setBgmVolume(volume: Float) {
        bgmPlayer?.setVolume(volume.coerceIn(0f, 1f), fadeDuration = 0.15)
    }

    actual fun playMicroSfx(sfxId: String, audioBytes: ByteArray, volume: Float) {
        val vol = volume.coerceIn(0f, 1f)
        if (vol <= 0.001f) return
        runCatching {
            ensureSession()
            sfxPlayer?.stop()
            val player = AVAudioPlayer(data = audioBytes.toNSData(), error = null)
            player.numberOfLoops = 0
            player.volume = vol
            player.prepareToPlay()
            player.play()
            sfxPlayer = player
        }
    }

    actual fun stopAllLoops() {
        runCatching {
            ambientPlayer?.stop()
            ambientPlayer = null
            ambientTrackId = null
            bgmPlayer?.stop()
            bgmPlayer = null
            bgmTrackId = null
        }
    }
}
