package com.chaozheng.glim.domain.sound

import com.chaozheng.glim.domain.ambience.AmbienceKind
import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.domain.room.RoomSpec
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * 房间声景与舒缓背景音乐目录（Phase 2B 前台双轨混音）。
 *
 * 产品边界与合规原则：
 * - **默认静音**：首次安装 `soundEnabled = false`，绝不突兀出声打扰用户；
 * - **免费完整**：2 款基础白噪音（隔窗细雨、书房静谧）+ 轻触呼噜/结算风铃微音效永久免费；
 * - **Glim+ 扩展**：雪夜微风、夏夜庭院、壁炉柴火 + 舒缓毛毡钢琴 BGM 归 Glim+（装扮页可免费试听）；
 * - **iOS 审核零风险**：仅前台 `.ambient` 会话播放，尊重静音键、与用户音乐共存、不声明后台音频权限。
 */
object SoundscapeIds {
    const val OFF = "off"
    const val AUTO = "auto"
    const val RAIN_WINDOW = "rain_window"
    const val STUDY_QUIET = "study_quiet"
    const val SNOW_WIND = "snow_wind"
    const val NIGHT_COURTYARD = "night_courtyard"
    const val FIREPLACE = "fireplace"
}

object BgmIds {
    const val OFF = "off"
    const val FELT_PIANO = "felt_piano"
}

object MicroSfxIds {
    const val CAT_PURR = "cat_purr"
    const val SETTLE_CHIME = "settle_chime"
}

data class SoundscapeSpec(
    val id: String,
    val isPro: Boolean,
    /** composeResources/files/... 下的相对路径；OFF / AUTO 为 null */
    val resourcePath: String?,
)

data class BgmSpec(
    val id: String,
    val isPro: Boolean,
    val resourcePath: String?,
)

object SoundCatalog {
    val soundscapes: List<SoundscapeSpec> = listOf(
        SoundscapeSpec(SoundscapeIds.AUTO, isPro = false, resourcePath = null),
        SoundscapeSpec(SoundscapeIds.RAIN_WINDOW, isPro = false, resourcePath = "files/audio/sfx_rain_window.m4a"),
        SoundscapeSpec(SoundscapeIds.STUDY_QUIET, isPro = false, resourcePath = "files/audio/sfx_study_quiet.m4a"),
        SoundscapeSpec(SoundscapeIds.SNOW_WIND, isPro = true, resourcePath = "files/audio/sfx_snow_wind.m4a"),
        SoundscapeSpec(SoundscapeIds.NIGHT_COURTYARD, isPro = true, resourcePath = "files/audio/sfx_night_courtyard.m4a"),
        SoundscapeSpec(SoundscapeIds.FIREPLACE, isPro = true, resourcePath = "files/audio/sfx_fireplace.m4a"),
    )

    val bgms: List<BgmSpec> = listOf(
        BgmSpec(BgmIds.OFF, isPro = false, resourcePath = null),
        BgmSpec(BgmIds.FELT_PIANO, isPro = true, resourcePath = "files/audio/bgm_felt_piano.m4a"),
    )

    fun soundscapeById(id: String?): SoundscapeSpec? = soundscapes.firstOrNull { it.id == id }
    fun bgmById(id: String?): BgmSpec? = bgms.firstOrNull { it.id == id }

    fun microSfxPath(sfxId: String): String? = when (sfxId) {
        MicroSfxIds.CAT_PURR -> "files/audio/sfx_cat_purr.m4a"
        MicroSfxIds.SETTLE_CHIME -> "files/audio/sfx_settle_chime.m4a"
        else -> null
    }
}

fun canSelectSoundscape(spec: SoundscapeSpec, isPro: Boolean): Boolean = !spec.isPro || isPro

fun canSelectBgm(spec: BgmSpec, isPro: Boolean): Boolean = !spec.isPro || isPro

fun clampVolume(value: Float): Float = value.coerceIn(0f, 1f)

/**
 * 纯函数：根据总开关、用户偏好、当前房间与天气，以及 Glim+ 权益，解析实际应播放的环境声景 ID。
 * 未开启总开关时一律返回 [SoundscapeIds.OFF]。
 */
fun resolveSoundscapeId(
    enabled: Boolean,
    savedId: String?,
    room: RoomSpec,
    weather: AmbienceKind,
    isPro: Boolean,
): String {
    if (!enabled) return SoundscapeIds.OFF
    val choice = savedId ?: SoundscapeIds.AUTO
    if (choice == SoundscapeIds.OFF) return SoundscapeIds.OFF

    val targetId = if (choice == SoundscapeIds.AUTO) {
        when (weather) {
            AmbienceKind.RAIN -> SoundscapeIds.RAIN_WINDOW
            AmbienceKind.SNOW -> SoundscapeIds.SNOW_WIND
            AmbienceKind.FIREFLIES -> SoundscapeIds.NIGHT_COURTYARD
            AmbienceKind.FIREPLACE -> SoundscapeIds.FIREPLACE
            AmbienceKind.NONE -> SoundscapeIds.STUDY_QUIET
        }
    } else {
        choice
    }

    val spec = SoundCatalog.soundscapeById(targetId) ?: return SoundscapeIds.STUDY_QUIET
    return if (spec.isPro && !isPro) SoundscapeIds.STUDY_QUIET else spec.id
}

/** 纯函数：解析实际应播放的背景音乐 ID（未开启总开关或未解锁时安全降级为 OFF）。 */
fun resolveBgmId(enabled: Boolean, savedId: String?, isPro: Boolean): String {
    if (!enabled) return BgmIds.OFF
    val spec = SoundCatalog.bgmById(savedId) ?: return BgmIds.OFF
    return if (spec.isPro && !isPro) BgmIds.OFF else spec.id
}

data class SoundPreferences(
    /** 专注/房间声景总开关（默认关闭，绝不突兀出声） */
    val enabled: Boolean = false,
    val soundscapeId: String = SoundscapeIds.AUTO,
    val ambienceVolume: Float = 0.65f,
    val bgmId: String = BgmIds.OFF,
    val bgmVolume: Float = 0.35f,
    /** 轻触猫咪呼噜与结算风铃微音效（默认开启，遵循系统静音键） */
    val sfxEnabled: Boolean = true,
)

object SoundStore {
    private const val KEY_ENABLED = "sound_enabled_v1"
    private const val KEY_AMBIENCE_ID = "sound_ambience_id_v1"
    private const val KEY_AMBIENCE_VOL = "sound_ambience_vol_v1"
    private const val KEY_BGM_ID = "sound_bgm_id_v1"
    private const val KEY_BGM_VOL = "sound_bgm_vol_v1"
    private const val KEY_SFX = "sound_sfx_enabled_v1"

    fun load(): SoundPreferences = SoundPreferences(
        enabled = prefsGetString(KEY_ENABLED) == "1",
        soundscapeId = prefsGetString(KEY_AMBIENCE_ID) ?: SoundscapeIds.AUTO,
        ambienceVolume = clampVolume(prefsGetString(KEY_AMBIENCE_VOL)?.toFloatOrNull() ?: 0.65f),
        bgmId = prefsGetString(KEY_BGM_ID) ?: BgmIds.OFF,
        bgmVolume = clampVolume(prefsGetString(KEY_BGM_VOL)?.toFloatOrNull() ?: 0.35f),
        sfxEnabled = prefsGetString(KEY_SFX) != "0",
    )

    fun setEnabled(enabled: Boolean) = prefsSetString(KEY_ENABLED, if (enabled) "1" else "0")
    fun setSoundscapeId(id: String) = prefsSetString(KEY_AMBIENCE_ID, id)
    fun setAmbienceVolume(vol: Float) = prefsSetString(KEY_AMBIENCE_VOL, clampVolume(vol).toString())
    fun setBgmId(id: String) = prefsSetString(KEY_BGM_ID, id)
    fun setBgmVolume(vol: Float) = prefsSetString(KEY_BGM_VOL, clampVolume(vol).toString())
    fun setSfxEnabled(enabled: Boolean) = prefsSetString(KEY_SFX, if (enabled) "1" else "0")

    fun sfxEnabled(): Boolean = prefsGetString(KEY_SFX) != "0"

    fun effectiveAmbienceSpec(room: RoomSpec, weather: AmbienceKind, isPro: Boolean = Entitlements.isPro()): SoundscapeSpec? {
        val p = load()
        val id = resolveSoundscapeId(p.enabled, p.soundscapeId, room, weather, isPro)
        return SoundCatalog.soundscapeById(id)?.takeIf { it.resourcePath != null }
    }

    fun effectiveBgmSpec(isPro: Boolean = Entitlements.isPro()): BgmSpec? {
        val p = load()
        val id = resolveBgmId(p.enabled, p.bgmId, isPro)
        return SoundCatalog.bgmById(id)?.takeIf { it.resourcePath != null }
    }
}
