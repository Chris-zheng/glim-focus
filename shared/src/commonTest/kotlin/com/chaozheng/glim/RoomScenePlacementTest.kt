package com.chaozheng.glim

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.CatPoseFamily
import com.chaozheng.glim.design.PropSafeSide
import com.chaozheng.glim.design.RoomPropLayer
import com.chaozheng.glim.design.RoomPropSlot
import com.chaozheng.glim.design.StageSpriteSpec
import com.chaozheng.glim.design.catStageWidthFraction
import com.chaozheng.glim.design.computeStageSpriteRect
import com.chaozheng.glim.design.resolveHarmoniousProps
import com.chaozheng.glim.design.roomBlurRadiusFor
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.logo
import org.jetbrains.compose.resources.ExperimentalResourceApi
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RoomScenePlacementTest {

    @Test
    fun zeroContainerOrSpriteReturnsZeroRect() {
        val spec = StageSpriteSpec(widthFraction = 0.62f, stageX = 0.5f, stageY = 0.74f)
        assertEquals(Rect.Zero, computeStageSpriteRect(0f, 1920f, 800f, 1000f, spec))
        assertEquals(Rect.Zero, computeStageSpriteRect(1080f, 0f, 800f, 1000f, spec))
        assertEquals(Rect.Zero, computeStageSpriteRect(1080f, 1920f, 0f, 1000f, spec))
    }

    @Test
    fun spriteFootAnchorLandsExactlyOnStageFloor() {
        val spec = StageSpriteSpec(
            widthFraction = 0.62f,
            stageX = 0.50f,
            stageY = 0.74f,
            spriteAnchorX = 0.48f,
            spriteAnchorY = 0.85f,
        )
        val rect = computeStageSpriteRect(
            containerWidth = 1080f,
            containerHeight = 1920f,
            spriteWidth = 900f,
            spriteHeight = 1100f,
            spec = spec,
        )
        val actualAnchorX = rect.left + rect.width * spec.spriteAnchorX
        val actualAnchorY = rect.top + rect.height * spec.spriteAnchorY
        assertTrue(abs(actualAnchorX - 1080f * 0.50f) < 0.01f)
        assertTrue(abs(actualAnchorY - 1920f * 0.74f) < 0.01f)
    }

    @Test
    fun wideTabletDoesNotOverstretchCatBeyond9By16Stage() {
        val spec = StageSpriteSpec(widthFraction = 0.62f, stageX = 0.50f, stageY = 0.74f)
        val rect = computeStageSpriteRect(
            containerWidth = 1600f,
            containerHeight = 1000f,
            spriteWidth = 800f,
            spriteHeight = 800f,
            spec = spec,
        )
        val expectedWidth = (1000f * (9f / 16f)) * 0.62f
        assertTrue(abs(rect.width - expectedWidth) < 0.1f)
        assertTrue(abs(rect.height - expectedWidth) < 0.1f)
    }

    @Test
    fun growthLadderMakesKittenVisiblySmallerThanTeenAndAdult() {
        val kitten = catStageWidthFraction(1, CatPoseFamily.FLOOR_PLAYING)
        val teen = catStageWidthFraction(2, CatPoseFamily.FLOOR_PLAYING)
        val adult = catStageWidthFraction(3, CatPoseFamily.FLOOR_WALKING)
        assertTrue(kitten < teen, "Kitten ($kitten) must be smaller than teen ($teen)")
        assertTrue(teen < adult, "Teen ($teen) must be smaller than adult ($adult)")
    }

    @OptIn(ExperimentalResourceApi::class)
    @Test
    fun tracePropAutomaticallyMovesToSafeSideAndHidesWhenNone() {
        val rug = RoomPropLayer(
            id = "rug",
            slot = RoomPropSlot.FLOOR_RUG,
            drawable = Res.drawable.logo,
            placement = StageSpriteSpec(0.68f, 0.50f, 0.76f),
            depth = 0.48f,
        )
        val trace = RoomPropLayer(
            id = "trace_book",
            slot = RoomPropSlot.TRACE_FOREGROUND,
            drawable = Res.drawable.logo,
            placement = StageSpriteSpec(0.24f, 0.79f, 0.80f),
            depth = 0.66f,
            behindCat = false,
        )

        // Kitten has yarn ball on right -> trace moves to LEFT
        val forKitten = resolveHarmoniousProps(listOf(rug, trace), CatPoseFamily.FLOOR_PLAYING, PropSafeSide.LEFT)
        assertEquals(2, forKitten.size)
        assertTrue(forKitten.first { it.id == "trace_book" }.placement.stageX < 0.30f)

        // Adult has feathers on left -> trace moves to RIGHT
        val forAdult = resolveHarmoniousProps(listOf(rug, trace), CatPoseFamily.FLOOR_WALKING, PropSafeSide.RIGHT)
        assertTrue(forAdult.first { it.id == "trace_book" }.placement.stageX > 0.70f)

        // Legend with bottom castle -> trace hides cleanly, rug stays
        val forAngel = resolveHarmoniousProps(listOf(rug, trace), CatPoseFamily.MAJESTIC_SEATED, PropSafeSide.NONE)
        assertEquals(listOf("rug"), forAngel.map { it.id })

        // Self-contained focus bed -> hides all floor props to prevent double-cushion/perspective clash
        val forBed = resolveHarmoniousProps(listOf(rug, trace), CatPoseFamily.SELF_CONTAINED_BED, PropSafeSide.BOTH)
        assertTrue(forBed.isEmpty())

        // 整版自带场景铺满整屏，配饰全被盖住 —— 还画就是白费一次绘制
        val forPlate = resolveHarmoniousProps(listOf(rug, trace), CatPoseFamily.SELF_CONTAINED_PLATE, PropSafeSide.BOTH)
        assertTrue(forPlate.isEmpty())
    }

    @Test
    fun roomBlurAppliesOnlyToSelfContainedBedFamily() {
        assertTrue(roomBlurRadiusFor(CatPoseFamily.SELF_CONTAINED_BED) > 0.dp)
        assertEquals(0.dp, roomBlurRadiusFor(CatPoseFamily.FLOOR_WALKING))
        assertEquals(0.dp, roomBlurRadiusFor(CatPoseFamily.FLOOR_PLAYING))
        assertEquals(0.dp, roomBlurRadiusFor(CatPoseFamily.MAJESTIC_SEATED))
        assertEquals(0.dp, roomBlurRadiusFor(CatPoseFamily.FULL_BLEED_IMMERSIVE))
        // 满幅族整屏盖住底景，虚化它既看不见也白烧一遍 GPU
        assertEquals(0.dp, roomBlurRadiusFor(CatPoseFamily.SELF_CONTAINED_PLATE))
    }
}
