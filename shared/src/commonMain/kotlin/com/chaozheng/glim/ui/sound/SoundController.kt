package com.chaozheng.glim.ui.sound

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import com.chaozheng.glim.domain.sound.BgmIds
import com.chaozheng.glim.domain.sound.MicroSfxIds
import com.chaozheng.glim.domain.sound.SoundCatalog
import com.chaozheng.glim.domain.sound.SoundStore
import com.chaozheng.glim.domain.sound.SoundscapeIds
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.util.SoundEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * 内存缓存的 composeResources 音频字节加载器 + Compose 生命周期绑定桥。
 * 保证每条 M4A 最多读取一次，离开界面或关闭开关时干净停音。
 */
@OptIn(ExperimentalResourceApi::class)
object SoundAssets {
    private val cache = mutableMapOf<String, ByteArray>()

    suspend fun loadBytes(resourcePath: String): ByteArray? =
        cache[resourcePath] ?: runCatching {
            Res.readBytes(resourcePath).also { cache[resourcePath] = it }
        }.getOrNull()

    fun playCatPurr(scope: CoroutineScope) {
        if (!SoundStore.sfxEnabled()) return
        val path = SoundCatalog.microSfxPath(MicroSfxIds.CAT_PURR) ?: return
        scope.launch {
            loadBytes(path)?.let { SoundEngine.playMicroSfx(MicroSfxIds.CAT_PURR, it, volume = 0.55f) }
        }
    }

    fun playSettleChime(scope: CoroutineScope) {
        if (!SoundStore.sfxEnabled()) return
        val path = SoundCatalog.microSfxPath(MicroSfxIds.SETTLE_CHIME) ?: return
        scope.launch {
            loadBytes(path)?.let { SoundEngine.playMicroSfx(MicroSfxIds.SETTLE_CHIME, it, volume = 0.50f) }
        }
    }
}

/**
 * 在 Composable 存活期间同步双轨声景（环境白噪音 + 轻音乐），离屏时自动停音。
 */
@Composable
fun SyncDualTrackSoundscape(
    enabled: Boolean,
    soundscapeId: String,
    ambienceVolume: Float,
    bgmId: String,
    bgmVolume: Float,
) {
    LaunchedEffect(enabled, soundscapeId) {
        if (!enabled || soundscapeId == SoundscapeIds.OFF) {
            SoundEngine.setAmbientLoop(null, null, 0f)
        } else {
            val path = SoundCatalog.soundscapeById(soundscapeId)?.resourcePath
            val bytes = path?.let { SoundAssets.loadBytes(it) }
            SoundEngine.setAmbientLoop(
                trackId = if (bytes != null) soundscapeId else null,
                audioBytes = bytes,
                volume = ambienceVolume,
            )
        }
    }
    LaunchedEffect(enabled, ambienceVolume) {
        if (enabled) SoundEngine.setAmbientVolume(ambienceVolume)
    }

    LaunchedEffect(enabled, bgmId) {
        if (!enabled || bgmId == BgmIds.OFF) {
            SoundEngine.setBgmLoop(null, null, 0f)
        } else {
            val path = SoundCatalog.bgmById(bgmId)?.resourcePath
            val bytes = path?.let { SoundAssets.loadBytes(it) }
            SoundEngine.setBgmLoop(
                trackId = if (bytes != null) bgmId else null,
                audioBytes = bytes,
                volume = bgmVolume,
            )
        }
    }
    LaunchedEffect(enabled, bgmVolume) {
        if (enabled) SoundEngine.setBgmVolume(bgmVolume)
    }

    DisposableEffect(Unit) {
        onDispose { SoundEngine.stopAllLoops() }
    }
}
