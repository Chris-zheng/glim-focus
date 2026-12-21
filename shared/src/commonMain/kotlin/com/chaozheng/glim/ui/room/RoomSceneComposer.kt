package com.chaozheng.glim.ui.room

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.BreathScene
import com.chaozheng.glim.design.CatPoseFamily
import com.chaozheng.glim.design.RoomPropLayer
import com.chaozheng.glim.design.RoomPropSlot
import com.chaozheng.glim.design.RoomScene
import com.chaozheng.glim.design.StageSpriteSpec
import com.chaozheng.glim.domain.ambience.AmbienceKind
import com.chaozheng.glim.domain.room.RoomDecorConfig
import com.chaozheng.glim.domain.room.RoomIds
import com.chaozheng.glim.domain.room.RoomPropIds
import com.chaozheng.glim.domain.room.RoomSpec
import com.chaozheng.glim.domain.wearable.BowtieTier
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.bowtie_100
import com.chaozheng.glim.shared.generated.resources.bowtie_365
import com.chaozheng.glim.shared.generated.resources.prop_cushion_cream
import com.chaozheng.glim.shared.generated.resources.prop_flat_rug_woven
import com.chaozheng.glim.shared.generated.resources.prop_plant_lamp
import com.chaozheng.glim.shared.generated.resources.prop_trace_book_tea
import com.chaozheng.glim.shared.generated.resources.prop_trace_coding
import com.chaozheng.glim.shared.generated.resources.prop_trace_creative
import com.chaozheng.glim.shared.generated.resources.prop_trace_deep_work
import com.chaozheng.glim.shared.generated.resources.prop_trace_meditation
import com.chaozheng.glim.shared.generated.resources.prop_trace_study
import com.chaozheng.glim.shared.generated.resources.prop_wall_hanging_plant
import com.chaozheng.glim.shared.generated.resources.room_firefly_courtyard
import com.chaozheng.glim.shared.generated.resources.room_fireplace_cabin
import com.chaozheng.glim.shared.generated.resources.room_rainy_window
import com.chaozheng.glim.shared.generated.resources.room_snowy_attic
import com.chaozheng.glim.shared.generated.resources.room_sunlit_day
import com.chaozheng.glim.shared.generated.resources.room_sunlit_night
import com.chaozheng.glim.ui.skins.LayeredCatAsset
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * 把 [RoomSpec] + [RoomDecorConfig] + [LayeredCatAsset] 拼装成完整的 6 层水彩房间舞台。
 *
 * 首页、专注页、房间装扮预览页与图鉴预览共用此唯一入口，保证全 App 空间尺度、光影与配饰规则完全一致。
 */
@OptIn(ExperimentalResourceApi::class)
fun tracePropDrawable(intentId: String?): DrawableResource = when (intentId) {
    "study" -> Res.drawable.prop_trace_study
    "deep_work" -> Res.drawable.prop_trace_deep_work
    "coding" -> Res.drawable.prop_trace_coding
    "creative" -> Res.drawable.prop_trace_creative
    "meditation" -> Res.drawable.prop_trace_meditation
    else -> Res.drawable.prop_trace_book_tea
}

@OptIn(ExperimentalResourceApi::class)
fun buildRoomPropLayers(
    decor: RoomDecorConfig,
    poseFamily: CatPoseFamily,
    showTrace: Boolean,
    traceIntentId: String? = null,
): List<RoomPropLayer> = buildList {
    // 槽位 1：窗沿/墙面垂吊绿植（零冲突黄金区）
    if (decor.wallPropId == RoomPropIds.WALL_HANGING_PLANT) {
        add(
            RoomPropLayer(
                id = RoomPropIds.WALL_HANGING_PLANT,
                slot = RoomPropSlot.WALL_HANGING,
                drawable = Res.drawable.prop_wall_hanging_plant,
                placement = StageSpriteSpec(
                    widthFraction = 0.21f,
                    stageX = 0.81f,
                    stageY = 0.44f,
                    spriteAnchorX = 0.50f,
                    spriteAnchorY = 0.82f,
                ),
                depth = 0.28f,
                behindCat = true,
            ),
        )
    }

    // 槽位 2：左后角落复古暖台灯 + 小盆栽（夜间自发光）
    if (decor.cornerPropId == RoomPropIds.CORNER_PLANT_LAMP) {
        add(
            RoomPropLayer(
                id = RoomPropIds.CORNER_PLANT_LAMP,
                slot = RoomPropSlot.BACK_CORNER,
                drawable = Res.drawable.prop_plant_lamp,
                placement = StageSpriteSpec(
                    widthFraction = 0.21f,
                    stageX = 0.21f,
                    stageY = 0.67f,
                    spriteAnchorX = 0.50f,
                    spriteAnchorY = 0.89f,
                ),
                depth = 0.36f,
                behindCat = true,
                emissiveAtNight = true,
            ),
        )
    }

    // 槽位 3：地面承托（扁平圆毯适配全姿态；厚圆软垫仅在 C 族端坐猫下生效，走动/玩耍猫自动降级为扁平圆毯，绝不穿帮！）
    val effectiveFloorId = when {
        decor.floorPropId == RoomPropIds.NONE -> RoomPropIds.NONE
        decor.floorPropId == RoomPropIds.FLOOR_CUSHION_CREAM && poseFamily == CatPoseFamily.MAJESTIC_SEATED ->
            RoomPropIds.FLOOR_CUSHION_CREAM
        else -> RoomPropIds.FLOOR_FLAT_RUG
    }
    when (effectiveFloorId) {
        RoomPropIds.FLOOR_FLAT_RUG -> add(
            RoomPropLayer(
                id = RoomPropIds.FLOOR_FLAT_RUG,
                slot = RoomPropSlot.FLOOR_RUG,
                drawable = Res.drawable.prop_flat_rug_woven,
                placement = StageSpriteSpec(
                    widthFraction = 0.72f,
                    stageX = 0.50f,
                    stageY = 0.765f,
                    spriteAnchorX = 0.50f,
                    spriteAnchorY = 0.78f,
                ),
                depth = 0.48f,
                behindCat = true,
            ),
        )

        RoomPropIds.FLOOR_CUSHION_CREAM -> add(
            RoomPropLayer(
                id = RoomPropIds.FLOOR_CUSHION_CREAM,
                slot = RoomPropSlot.FLOOR_RUG,
                drawable = Res.drawable.prop_cushion_cream,
                placement = StageSpriteSpec(
                    widthFraction = 0.64f,
                    stageX = 0.50f,
                    stageY = 0.760f,
                    spriteAnchorX = 0.50f,
                    spriteAnchorY = 0.84f,
                ),
                depth = 0.48f,
                behindCat = true,
            ),
        )
    }

    // 槽位 4：昨日留痕小物（按 6 种专注意图对应专属手绘小物 —— 具体放左还是放右由 RoomScene 自动避让）
    if (decor.showTraceProp && showTrace) {
        add(
            RoomPropLayer(
                id = RoomPropIds.TRACE_BOOK_TEA,
                slot = RoomPropSlot.TRACE_FOREGROUND,
                drawable = tracePropDrawable(traceIntentId),
                placement = StageSpriteSpec(
                    widthFraction = 0.23f,
                    stageX = 0.79f,
                    stageY = 0.795f,
                    spriteAnchorX = 0.50f,
                    spriteAnchorY = 0.87f,
                ),
                depth = 0.66f,
                behindCat = false,
            ),
        )
    }
}

/**
 * 房间背景图。**纯纸房间返回 null** —— 它没有背景图，画的是调用方自己的纸底。
 *
 * 返回值可空是有意的：这个函数曾经不可空，纯纸落进 `else ->` 拿到阳光书房的图。
 * 当时没出事，只因为 5 个调用点都在外面用 `isPurePaper` 提前分流了 —— 也就是说
 * 正确性全靠调用方记得守，函数本身既不报错也不拦，谁哪天直接调用就会拿到错图。
 * 改成可空后，这个约束落到类型上，编译器会逼调用方处理。
 */
@OptIn(ExperimentalResourceApi::class)
fun roomBackgroundDrawable(roomSpec: RoomSpec, night: Boolean): DrawableResource? = when (roomSpec.id) {
    RoomIds.PURE_PAPER -> null
    RoomIds.RAINY_WINDOW -> Res.drawable.room_rainy_window
    RoomIds.SNOWY_ATTIC -> Res.drawable.room_snowy_attic
    RoomIds.FIREFLY_COURTYARD -> Res.drawable.room_firefly_courtyard
    RoomIds.FIREPLACE_CABIN -> Res.drawable.room_fireplace_cabin
    RoomIds.SUNLIT_STUDY -> if (night) Res.drawable.room_sunlit_night else Res.drawable.room_sunlit_day
    // 未知 id：回落阳光书房，与 resolveRoomId 的回落保持一致
    else -> if (night) Res.drawable.room_sunlit_night else Res.drawable.room_sunlit_day
}

@OptIn(ExperimentalResourceApi::class)
fun bowtieDrawable(tier: BowtieTier?): DrawableResource? = when (tier) {
    BowtieTier.DAY_100 -> Res.drawable.bowtie_100
    BowtieTier.DAY_365 -> Res.drawable.bowtie_365
    null -> null
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun GlimRoomBackdrop(
    roomSpec: RoomSpec,
    decor: RoomDecorConfig,
    catAsset: LayeredCatAsset,
    night: Boolean,
    weather: AmbienceKind,
    wearableBowtie: BowtieTier? = null,
    showTraceProp: Boolean = true,
    traceIntentId: String? = null,
    weatherIntensity: Float = 1f,
    breathScene: BreathScene = BreathScene.HOME_IDLE,
    tapScaleMultiplier: Float = 1f,
    parallaxEnabled: Boolean = true,
    maxShift: Dp = 10.dp,
    modifier: Modifier = Modifier,
    foregroundOverlay: @Composable BoxScope.() -> Unit = {},
) {
    // 纯纸没有背景图：此时整个房间场景都不该画，纸底由调用方铺。
    val roomBackground = roomBackgroundDrawable(roomSpec, night) ?: return
    RoomScene(
        roomBackground = roomBackground,
        catLayer = catAsset.drawable,
        catProfile = catAsset.profile,
        props = buildRoomPropLayers(decor, catAsset.profile.poseFamily, showTraceProp, traceIntentId),
        night = night,
        roomSpec = roomSpec,
        weather = weather,
        weatherIntensity = weatherIntensity,
        wearableOverlay = if (catAsset.neckOccupied) null else bowtieDrawable(wearableBowtie),
        breathScene = breathScene,
        tapScaleMultiplier = tapScaleMultiplier,
        parallaxEnabled = parallaxEnabled,
        maxShift = maxShift,
        modifier = modifier,
        foregroundOverlay = foregroundOverlay,
    )
}
