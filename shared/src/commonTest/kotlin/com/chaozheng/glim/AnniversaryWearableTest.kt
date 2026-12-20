package com.chaozheng.glim

import com.chaozheng.glim.domain.wearable.BowtiePrefMode
import com.chaozheng.glim.domain.wearable.BowtieTier
import com.chaozheng.glim.domain.wearable.earnedBowtieTier
import com.chaozheng.glim.domain.wearable.resolveDisplayedBowtie
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AnniversaryWearableTest {

    @Test
    fun earns100And365DayBowtiesByInstallOrActiveDays() {
        assertNull(earnedBowtieTier(daysSinceInstall = 99, activeDays = 40))
        assertEquals(BowtieTier.DAY_100, earnedBowtieTier(daysSinceInstall = 100, activeDays = 20))
        assertEquals(BowtieTier.DAY_100, earnedBowtieTier(daysSinceInstall = 80, activeDays = 100))
        assertEquals(BowtieTier.DAY_365, earnedBowtieTier(daysSinceInstall = 365, activeDays = 50))
        assertEquals(BowtieTier.DAY_365, earnedBowtieTier(daysSinceInstall = 200, activeDays = 365))
    }

    @Test
    fun neckOccupiedSkinNeverClipsWithBowtie() {
        assertNull(
            resolveDisplayedBowtie(
                daysSinceInstall = 400,
                activeDays = 200,
                prefMode = BowtiePrefMode.AUTO,
                neckOccupied = true,
            ),
        )
    }

    @Test
    fun respectsUserToggleAndCannotWear365BeforeEarning() {
        assertNull(
            resolveDisplayedBowtie(400, 200, BowtiePrefMode.OFF, neckOccupied = false),
        )
        assertEquals(
            BowtieTier.DAY_100,
            resolveDisplayedBowtie(400, 200, BowtiePrefMode.FORCE_100, neckOccupied = false),
        )
        // Only earned 100-day tier -> requesting 365 gracefully falls back to 100
        assertEquals(
            BowtieTier.DAY_100,
            resolveDisplayedBowtie(120, 50, BowtiePrefMode.FORCE_365, neckOccupied = false),
        )
        assertEquals(
            BowtieTier.DAY_365,
            resolveDisplayedBowtie(365, 50, BowtiePrefMode.AUTO, neckOccupied = false),
        )
    }
}
