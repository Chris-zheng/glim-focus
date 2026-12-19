package com.chaozheng.glim

import com.chaozheng.glim.domain.ambience.AmbienceKind
import com.chaozheng.glim.domain.room.RoomCatalog
import com.chaozheng.glim.domain.room.RoomIds
import com.chaozheng.glim.domain.sound.BgmIds
import com.chaozheng.glim.domain.sound.SoundCatalog
import com.chaozheng.glim.domain.sound.SoundscapeIds
import com.chaozheng.glim.domain.sound.clampVolume
import com.chaozheng.glim.domain.sound.resolveBgmId
import com.chaozheng.glim.domain.sound.resolveSoundscapeId
import kotlin.test.Test
import kotlin.test.assertEquals

class SoundCatalogTest {

    @Test
    fun disabledMasterSwitchAlwaysResolvesToOff() {
        val room = RoomCatalog.byId(RoomIds.RAINY_WINDOW)!!
        assertEquals(
            SoundscapeIds.OFF,
            resolveSoundscapeId(enabled = false, savedId = SoundscapeIds.RAIN_WINDOW, room = room, weather = AmbienceKind.RAIN, isPro = true),
        )
        assertEquals(
            BgmIds.OFF,
            resolveBgmId(enabled = false, savedId = BgmIds.FELT_PIANO, isPro = true),
        )
    }

    @Test
    fun autoModeFollowsWeatherAndDowngradesSafelyForFreeUsers() {
        val sunlit = RoomCatalog.byId(RoomIds.SUNLIT_STUDY)!!
        // Free rain works directly
        assertEquals(
            SoundscapeIds.RAIN_WINDOW,
            resolveSoundscapeId(true, SoundscapeIds.AUTO, sunlit, AmbienceKind.RAIN, isPro = false),
        )
        // Pro fireplace downgrades safely to free study quiet when not Pro
        assertEquals(
            SoundscapeIds.STUDY_QUIET,
            resolveSoundscapeId(true, SoundscapeIds.AUTO, sunlit, AmbienceKind.FIREPLACE, isPro = false),
        )
        // Pro fireplace plays directly when Pro
        assertEquals(
            SoundscapeIds.FIREPLACE,
            resolveSoundscapeId(true, SoundscapeIds.AUTO, sunlit, AmbienceKind.FIREPLACE, isPro = true),
        )
        assertEquals(
            SoundscapeIds.SNOW_WIND,
            resolveSoundscapeId(true, SoundscapeIds.AUTO, sunlit, AmbienceKind.SNOW, isPro = true),
        )
        assertEquals(
            SoundscapeIds.NIGHT_COURTYARD,
            resolveSoundscapeId(true, SoundscapeIds.AUTO, sunlit, AmbienceKind.FIREFLIES, isPro = true),
        )
    }

    @Test
    fun bgmRequiresProAndClampsVolume() {
        assertEquals(BgmIds.OFF, resolveBgmId(true, BgmIds.FELT_PIANO, isPro = false))
        assertEquals(BgmIds.FELT_PIANO, resolveBgmId(true, BgmIds.FELT_PIANO, isPro = true))
        assertEquals(0f, clampVolume(-0.4f))
        assertEquals(1f, clampVolume(1.8f))
        assertEquals(0.5f, clampVolume(0.5f))
    }

    @Test
    fun everyPlayableTrackHasNonBlankResourcePath() {
        SoundCatalog.soundscapes.filter { it.id != SoundscapeIds.AUTO }.forEach {
            assertEquals(true, it.resourcePath?.endsWith(".m4a"))
        }
        SoundCatalog.bgms.filter { it.id != BgmIds.OFF }.forEach {
            assertEquals(true, it.resourcePath?.endsWith(".m4a"))
        }
    }
}
