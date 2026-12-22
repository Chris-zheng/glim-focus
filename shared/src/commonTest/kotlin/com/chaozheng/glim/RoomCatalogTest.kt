package com.chaozheng.glim

import com.chaozheng.glim.domain.ambience.AmbienceCatalog
import com.chaozheng.glim.domain.ambience.AmbienceIds
import com.chaozheng.glim.domain.ambience.AmbienceKind
import com.chaozheng.glim.domain.room.RoomCatalog
import com.chaozheng.glim.domain.room.RoomIds
import com.chaozheng.glim.domain.room.canSelectRoom
import com.chaozheng.glim.domain.room.resolveEffectiveWeather
import com.chaozheng.glim.domain.room.resolveRoomId
import com.chaozheng.glim.ui.room.roomBackgroundDrawable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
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

    /**
     * 钉住「纯纸房间没有背景图」。
     *
     * 背景（2026-12-21）：`roomBackgroundDrawable` 原本不可空，纯纸没有自己的分支，
     * 落进 `else ->` 拿到的是**阳光书房**的图。线上没出事只因为 5 个调用点都在外面
     * 用 `isPurePaper` 提前分流了 —— 正确性全靠调用方记得守，函数既不报错也不拦。
     * 现在纯纸显式返回 null，这条测试保证它不会哪天又被塞回某张图。
     */
    @Test
    fun 纯纸房间没有背景图而其余五间都有() {
        val purePaper = RoomCatalog.byId(RoomIds.PURE_PAPER)!!
        assertNull(roomBackgroundDrawable(purePaper, night = false))
        assertNull(roomBackgroundDrawable(purePaper, night = true))

        val withBackground = listOf(
            RoomIds.SUNLIT_STUDY,
            RoomIds.RAINY_WINDOW,
            RoomIds.SNOWY_ATTIC,
            RoomIds.FIREFLY_COURTYARD,
            RoomIds.FIREPLACE_CABIN,
        )
        assertEquals(RoomCatalog.all.size - 1, withBackground.size)
        for (id in withBackground) {
            val room = RoomCatalog.byId(id)!!
            assertNotNull(roomBackgroundDrawable(room, night = false), "$id 白天缺背景图")
            assertNotNull(roomBackgroundDrawable(room, night = true), "$id 夜间缺背景图")
        }
    }

    /** 阳光书房昼夜是两张不同的图；其余房间昼夜共用一张。 */
    @Test
    fun 只有阳光书房区分昼夜两张图() {
        val sunlit = RoomCatalog.byId(RoomIds.SUNLIT_STUDY)!!
        assertNotEquals(
            roomBackgroundDrawable(sunlit, night = false),
            roomBackgroundDrawable(sunlit, night = true),
        )
        for (id in listOf(RoomIds.RAINY_WINDOW, RoomIds.SNOWY_ATTIC, RoomIds.FIREFLY_COURTYARD, RoomIds.FIREPLACE_CABIN)) {
            val room = RoomCatalog.byId(id)!!
            assertEquals(
                roomBackgroundDrawable(room, night = false),
                roomBackgroundDrawable(room, night = true),
                "$id 不应区分昼夜",
            )
        }
    }

    /** 五间有背景图的房间不能共用同一张图（复制粘贴漏改会在这里挂）。 */
    @Test
    fun 五间房的背景图两两不同() {
        val backgrounds = listOf(
            RoomIds.SUNLIT_STUDY,
            RoomIds.RAINY_WINDOW,
            RoomIds.SNOWY_ATTIC,
            RoomIds.FIREFLY_COURTYARD,
            RoomIds.FIREPLACE_CABIN,
        ).map { roomBackgroundDrawable(RoomCatalog.byId(it)!!, night = false)!! }
        assertEquals(backgrounds.size, backgrounds.toSet().size, "有房间共用了同一张背景图")
    }
}
