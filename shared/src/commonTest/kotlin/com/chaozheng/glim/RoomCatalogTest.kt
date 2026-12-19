package com.chaozheng.glim

import com.chaozheng.glim.domain.ambience.AmbienceCatalog
import com.chaozheng.glim.domain.ambience.AmbienceIds
import com.chaozheng.glim.domain.ambience.AmbienceKind
import com.chaozheng.glim.domain.room.RoomCatalog
import com.chaozheng.glim.domain.room.RoomIds
import com.chaozheng.glim.domain.room.canSelectRoom
import com.chaozheng.glim.domain.room.resolveEffectiveWeather
import com.chaozheng.glim.domain.room.resolveRoomId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RoomCatalogTest {

    @Test
    fun freeUsersDefaultToSunlitStudyAndCanChoosePurePaper() {
        assertEquals(RoomIds.SUNLIT_STUDY, resolveRoomId(null, isPro = false))
        assertEquals(RoomIds.SUNLIT_STUDY, resolveRoomId("unknown_id", isPro = false))
        assertEquals(RoomIds.PURE_PAPER, resolveRoomId(RoomIds.PURE_PAPER, isPro = false))
        assertEquals(RoomIds.SUNLIT_STUDY, resolveRoomId(RoomIds.SUNLIT_STUDY, isPro = false))
    }

    @Test
    fun proRoomsDowngradeSafelyForNonProAndActivateForPro() {
        val proIds = listOf(
            RoomIds.RAINY_WINDOW,
            RoomIds.SNOWY_ATTIC,
            RoomIds.FIREFLY_COURTYARD,
            RoomIds.FIREPLACE_CABIN,
        )
        proIds.forEach { id ->
            val spec = RoomCatalog.byId(id)!!
            assertFalse(canSelectRoom(spec, isPro = false))
            assertTrue(canSelectRoom(spec, isPro = true))
            assertEquals(RoomIds.SUNLIT_STUDY, resolveRoomId(id, isPro = false))
            assertEquals(id, resolveRoomId(id, isPro = true))
        }
    }

    @Test
    fun effectiveWeatherFollowsRoomDefaultUnlessExplicitAmbienceChosen() {
        val rainy = RoomCatalog.byId(RoomIds.RAINY_WINDOW)!!
        val sunlit = RoomCatalog.byId(RoomIds.SUNLIT_STUDY)!!
        val nonePack = AmbienceCatalog.none
        val snowPack = AmbienceCatalog.byId(AmbienceIds.SNOW)!!

        // Rainy room defaults to rain when ambience is NONE
        assertEquals(AmbienceKind.RAIN, resolveEffectiveWeather(rainy, nonePack))
        // User can mix-and-match: sunlit study + snow outdoors!
        assertEquals(AmbienceKind.SNOW, resolveEffectiveWeather(sunlit, snowPack))
        // Pure paper follows ambience directly
        val purePaper = RoomCatalog.byId(RoomIds.PURE_PAPER)!!
        assertEquals(AmbienceKind.NONE, resolveEffectiveWeather(purePaper, nonePack))
        assertEquals(AmbienceKind.SNOW, resolveEffectiveWeather(purePaper, snowPack))
    }

    @Test
    fun indoorVsOutdoorWeatherBoundaryIsExplicit() {
        assertFalse(RoomCatalog.byId(RoomIds.SUNLIT_STUDY)!!.isOutdoor)
        assertFalse(RoomCatalog.byId(RoomIds.RAINY_WINDOW)!!.isOutdoor)
        assertFalse(RoomCatalog.byId(RoomIds.SNOWY_ATTIC)!!.isOutdoor)
        assertFalse(RoomCatalog.byId(RoomIds.FIREPLACE_CABIN)!!.isOutdoor)
        assertTrue(RoomCatalog.byId(RoomIds.FIREFLY_COURTYARD)!!.isOutdoor)
    }
}
