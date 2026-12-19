package com.chaozheng.glim.util

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.chaozheng.glim.data.appContext
import java.io.File

/**
 * Android 前台双轨声景引擎：
 * 将 composeResources 字节一次落盘至 `cacheDir/glim_audio/` 后交由系统 [MediaPlayer] 硬件解码无缝循环，
 * 零第三方库依赖；任何音频异常均安全吞掉，绝不影响专注计时。
 */
actual object SoundEngine {
    private var ambientTrackId: String? = null
    private var ambientPlayer: MediaPlayer? = null
    private var bgmTrackId: String? = null
    private var bgmPlayer: MediaPlayer? = null
    private var sfxPlayer: MediaPlayer? = null

    private fun cachedFile(id: String, bytes: ByteArray): File {
        val dir = File(appContext.cacheDir, "glim_audio").apply { mkdirs() }
        val file = File(dir, "$id.m4a")
        if (!file.exists() || file.length() != bytes.size.toLong()) {
            file.writeBytes(bytes)
        }
        return file
    }

    private fun createPlayer(file: File, looping: Boolean, volume: Float): MediaPlayer =
        MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            setDataSource(file.absolutePath)
            isLooping = looping
            setVolume(volume, volume)
            prepare()
            start()
        }

    private fun releaseQuietly(player: MediaPlayer?) {
        runCatching {
            if (player?.isPlaying == true) player.stop()
            player?.release()
        }
    }

    actual fun setAmbientLoop(trackId: String?, audioBytes: ByteArray?, volume: Float) {
        val vol = volume.coerceIn(0f, 1f)
        if (trackId == null || audioBytes == null) {
            releaseQuietly(ambientPlayer)
            ambientPlayer = null
            ambientTrackId = null
            return
        }
        if (trackId == ambientTrackId && ambientPlayer != null) {
            runCatching {
                ambientPlayer?.setVolume(vol, vol)
                if (ambientPlayer?.isPlaying != true) ambientPlayer?.start()
            }
            return
        }
        runCatching {
            releaseQuietly(ambientPlayer)
            ambientPlayer = createPlayer(cachedFile(trackId, audioBytes), looping = true, volume = vol)
            ambientTrackId = trackId
        }
    }

    actual fun setAmbientVolume(volume: Float) {
        val vol = volume.coerceIn(0f, 1f)
        runCatching { ambientPlayer?.setVolume(vol, vol) }
    }

    actual fun setBgmLoop(trackId: String?, audioBytes: ByteArray?, volume: Float) {
        val vol = volume.coerceIn(0f, 1f)
        if (trackId == null || audioBytes == null) {
            releaseQuietly(bgmPlayer)
            bgmPlayer = null
            bgmTrackId = null
            return
        }
        if (trackId == bgmTrackId && bgmPlayer != null) {
            runCatching {
                bgmPlayer?.setVolume(vol, vol)
                if (bgmPlayer?.isPlaying != true) bgmPlayer?.start()
            }
            return
        }
        runCatching {
            releaseQuietly(bgmPlayer)
            bgmPlayer = createPlayer(cachedFile(trackId, audioBytes), looping = true, volume = vol)
            bgmTrackId = trackId
        }
    }

    actual fun setBgmVolume(volume: Float) {
        val vol = volume.coerceIn(0f, 1f)
        runCatching { bgmPlayer?.setVolume(vol, vol) }
    }

    actual fun playMicroSfx(sfxId: String, audioBytes: ByteArray, volume: Float) {
        val vol = volume.coerceIn(0f, 1f)
        if (vol <= 0.001f) return
        runCatching {
            releaseQuietly(sfxPlayer)
            sfxPlayer = createPlayer(cachedFile(sfxId, audioBytes), looping = false, volume = vol).apply {
                setOnCompletionListener { mp ->
                    releaseQuietly(mp)
                    if (sfxPlayer === mp) sfxPlayer = null
                }
            }
        }
    }

    actual fun stopAllLoops() {
        releaseQuietly(ambientPlayer)
        ambientPlayer = null
        ambientTrackId = null
        releaseQuietly(bgmPlayer)
        bgmPlayer = null
        bgmTrackId = null
    }
}
