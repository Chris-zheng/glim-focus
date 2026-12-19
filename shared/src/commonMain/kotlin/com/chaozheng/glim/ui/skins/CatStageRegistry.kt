package com.chaozheng.glim.ui.skins

import com.chaozheng.glim.design.CatPoseFamily
import com.chaozheng.glim.design.CatStageProfile
import com.chaozheng.glim.design.PropSafeSide
import com.chaozheng.glim.design.StageSpriteSpec
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.layer_cat_eyes_closed
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_1
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_1_focus
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_2
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_2_focus
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_3
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_3_focus
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_4
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_4_focus
import com.chaozheng.glim.shared.generated.resources.layer_pose_back
import com.chaozheng.glim.shared.generated.resources.layer_pose_back_rear
import com.chaozheng.glim.shared.generated.resources.layer_pose_squint
import com.chaozheng.glim.shared.generated.resources.layer_skin_american_shorthair
import com.chaozheng.glim.shared.generated.resources.layer_skin_american_shorthair_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_angel
import com.chaozheng.glim.shared.generated.resources.layer_skin_angel_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_bookish
import com.chaozheng.glim.shared.generated.resources.layer_skin_bookish_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_chinchilla
import com.chaozheng.glim.shared.generated.resources.layer_skin_chinchilla_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_coffee_master
import com.chaozheng.glim.shared.generated.resources.layer_skin_coffee_master_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_deep_sea
import com.chaozheng.glim.shared.generated.resources.layer_skin_focus_buddy
import com.chaozheng.glim.shared.generated.resources.layer_skin_focus_buddy_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_geek
import com.chaozheng.glim.shared.generated.resources.layer_skin_geek_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_lightning
import com.chaozheng.glim.shared.generated.resources.layer_skin_master
import com.chaozheng.glim.shared.generated.resources.layer_skin_master_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_misty_night
import com.chaozheng.glim.shared.generated.resources.layer_skin_misty_night_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_morning_glory
import com.chaozheng.glim.shared.generated.resources.layer_skin_morning_glory_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_muse
import com.chaozheng.glim.shared.generated.resources.layer_skin_muse_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_orange
import com.chaozheng.glim.shared.generated.resources.layer_skin_orange_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_orange_playing
import com.chaozheng.glim.shared.generated.resources.layer_skin_phoenix
import com.chaozheng.glim.shared.generated.resources.layer_skin_rhythm
import com.chaozheng.glim.shared.generated.resources.layer_skin_rhythm_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_scholar
import com.chaozheng.glim.shared.generated.resources.layer_skin_scholar_focus
import com.chaozheng.glim.shared.generated.resources.layer_skin_time_keeper
import com.chaozheng.glim.shared.generated.resources.layer_skin_zen
import com.chaozheng.glim.shared.generated.resources.layer_skin_zen_focus
import com.chaozheng.glim.shared.generated.resources.skin_deep_sea_focus
import com.chaozheng.glim.shared.generated.resources.skin_lightning_focus
import com.chaozheng.glim.shared.generated.resources.skin_phoenix_focus
import com.chaozheng.glim.shared.generated.resources.skin_time_keeper_focus
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi

/** 透明分层猫咪资产与舞台锚点元数据（全量 20 款皮肤 + 4 成长形态）。 */
data class LayeredCatAsset(
    val drawable: DrawableResource,
    val profile: CatStageProfile,
    /** 颈部是否已被皮肤自带厚重领饰/披风占据（true 时佩戴领结自动防穿模互斥） */
    val neckOccupied: Boolean,
)

@OptIn(ExperimentalResourceApi::class)
fun layeredCatAssetForHome(
    form: Int,
    awakened: Boolean,
    skinId: String = SkinIds.MAINE_COON,
    poseOverride: String? = null,
): LayeredCatAsset {
    val key = when {
        poseOverride != null && poseOverride in registry -> poseOverride
        skinId != SkinIds.MAINE_COON -> skinLayerKey(skinId, focus = false) ?: formLayerKey(form, awakened, focus = false)
        else -> formLayerKey(form, awakened, focus = false)
    }
    return registry[key] ?: registry.getValue("cat_form_1")
}

@OptIn(ExperimentalResourceApi::class)
fun layeredCatAssetForFocus(
    form: Int,
    awakened: Boolean,
    skinId: String = SkinIds.MAINE_COON,
): LayeredCatAsset {
    val key = when {
        skinId != SkinIds.MAINE_COON -> skinLayerKey(skinId, focus = true) ?: formLayerKey(form, awakened, focus = true)
        else -> formLayerKey(form, awakened, focus = true)
    }
    return registry[key] ?: registry.getValue("cat_form_1_focus")
}

private fun formLayerKey(form: Int, awakened: Boolean, focus: Boolean): String = when {
    form == 1 && !awakened -> "cat_eyes_closed"
    form >= 4 -> if (focus) "cat_form_4_focus" else "cat_form_4"
    form == 3 -> if (focus) "cat_form_3_focus" else "cat_form_3"
    form == 2 -> if (focus) "cat_form_2_focus" else "cat_form_2"
    else -> if (focus) "cat_form_1_focus" else "cat_form_1"
}

private fun skinLayerKey(skinId: String, focus: Boolean): String? = when (skinId) {
    SkinIds.ORANGE -> if (focus) "skin_orange_focus" else "skin_orange"
    SkinIds.AMERICAN_SHORTHAIR -> if (focus) "skin_american_shorthair_focus" else "skin_american_shorthair"
    SkinIds.CHINCHILLA -> if (focus) "skin_chinchilla_focus" else "skin_chinchilla"
    SkinIds.COFFEE_MASTER -> if (focus) "skin_coffee_master_focus" else "skin_coffee_master"
    SkinIds.FOCUS_BUDDY -> if (focus) "skin_focus_buddy_focus" else "skin_focus_buddy"
    SkinIds.MISTY_NIGHT -> if (focus) "skin_misty_night_focus" else "skin_misty_night"
    SkinIds.MORNING_GLORY -> if (focus) "skin_morning_glory_focus" else "skin_morning_glory"
    SkinIds.RHYTHM -> if (focus) "skin_rhythm_focus" else "skin_rhythm"
    SkinIds.SCHOLAR -> if (focus) "skin_scholar_focus" else "skin_scholar"
    SkinIds.MASTER -> if (focus) "skin_master_focus" else "skin_master"
    SkinIds.BOOKISH -> if (focus) "skin_bookish_focus" else "skin_bookish"
    SkinIds.GEEK -> if (focus) "skin_geek_focus" else "skin_geek"
    SkinIds.MUSE -> if (focus) "skin_muse_focus" else "skin_muse"
    SkinIds.ZEN -> if (focus) "skin_zen_focus" else "skin_zen"
    SkinIds.DEEP_SEA -> if (focus) "skin_deep_sea_focus" else "skin_deep_sea"
    SkinIds.LIGHTNING -> if (focus) "skin_lightning_focus" else "skin_lightning"
    SkinIds.TIME_KEEPER -> if (focus) "skin_time_keeper_focus" else "skin_time_keeper"
    SkinIds.ANGEL -> if (focus) "skin_angel_focus" else "skin_angel"
    SkinIds.PHOENIX -> if (focus) "skin_phoenix_focus" else "skin_phoenix"
    else -> null
}

@OptIn(ExperimentalResourceApi::class)
private val registry: Map<String, LayeredCatAsset> = mapOf(
    "cat_eyes_closed" to LayeredCatAsset(drawable = Res.drawable.layer_cat_eyes_closed, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.72f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.4704f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "cat_form_1" to LayeredCatAsset(drawable = Res.drawable.layer_cat_form_1, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_PLAYING, safeSide = PropSafeSide.LEFT, placement = StageSpriteSpec(widthFraction = 0.49f, stageX = 0.53f, stageY = 0.742f, spriteAnchorX = 0.4673f, spriteAnchorY = 0.9046f), neckAnchorX = 0.4673f, neckAnchorY = 0.4884f), neckOccupied = false),
    "cat_form_1_focus" to LayeredCatAsset(drawable = Res.drawable.layer_cat_form_1_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.7f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.5144f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "cat_form_2" to LayeredCatAsset(drawable = Res.drawable.layer_cat_form_2, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_PLAYING, safeSide = PropSafeSide.LEFT, placement = StageSpriteSpec(widthFraction = 0.56f, stageX = 0.53f, stageY = 0.742f, spriteAnchorX = 0.6228f, spriteAnchorY = 0.9528f), neckAnchorX = 0.6228f, neckAnchorY = 0.5366f), neckOccupied = false),
    "cat_form_2_focus" to LayeredCatAsset(drawable = Res.drawable.layer_cat_form_2_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.72f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.5025f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "cat_form_3" to LayeredCatAsset(drawable = Res.drawable.layer_cat_form_3, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_WALKING, safeSide = PropSafeSide.RIGHT, placement = StageSpriteSpec(widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f, spriteAnchorX = 0.5229f, spriteAnchorY = 0.8409f), neckAnchorX = 0.5229f, neckAnchorY = 0.3405f), neckOccupied = false),
    "cat_form_3_focus" to LayeredCatAsset(drawable = Res.drawable.layer_cat_form_3_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.78f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.5155f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "pose_back" to LayeredCatAsset(drawable = Res.drawable.layer_pose_back, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_PLAYING, safeSide = PropSafeSide.LEFT, placement = StageSpriteSpec(widthFraction = 0.49f, stageX = 0.53f, stageY = 0.742f, spriteAnchorX = 0.4285f, spriteAnchorY = 0.9253f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "pose_back_rear" to LayeredCatAsset(drawable = Res.drawable.layer_pose_back_rear, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_PLAYING, safeSide = PropSafeSide.LEFT, placement = StageSpriteSpec(widthFraction = 0.49f, stageX = 0.53f, stageY = 0.742f, spriteAnchorX = 0.4271f, spriteAnchorY = 0.9327f), neckAnchorX = 0.4271f, neckAnchorY = 0.4582f), neckOccupied = false),
    "pose_squint" to LayeredCatAsset(drawable = Res.drawable.layer_pose_squint, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_PLAYING, safeSide = PropSafeSide.LEFT, placement = StageSpriteSpec(widthFraction = 0.49f, stageX = 0.53f, stageY = 0.742f, spriteAnchorX = 0.4471f, spriteAnchorY = 0.9128f), neckAnchorX = 0.4471f, neckAnchorY = 0.4537f), neckOccupied = false),
    "skin_orange" to LayeredCatAsset(drawable = Res.drawable.layer_skin_orange, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_WALKING, safeSide = PropSafeSide.RIGHT, placement = StageSpriteSpec(widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f, spriteAnchorX = 0.5299f, spriteAnchorY = 0.8598f), neckAnchorX = 0.5299f, neckAnchorY = 0.3917f), neckOccupied = false),
    "skin_orange_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_orange_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.76f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.6124f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_orange_playing" to LayeredCatAsset(drawable = Res.drawable.layer_skin_orange_playing, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_PLAYING, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.58f, stageX = 0.5f, stageY = 0.742f, spriteAnchorX = 0.5466f, spriteAnchorY = 0.8753f), neckAnchorX = 0.5466f, neckAnchorY = 0.4285f), neckOccupied = false),
    "skin_american_shorthair" to LayeredCatAsset(drawable = Res.drawable.layer_skin_american_shorthair, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_WALKING, safeSide = PropSafeSide.RIGHT, placement = StageSpriteSpec(widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f, spriteAnchorX = 0.5254f, spriteAnchorY = 0.9318f), neckAnchorX = 0.5254f, neckAnchorY = 0.4159f), neckOccupied = false),
    "skin_american_shorthair_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_american_shorthair_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.74f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.5198f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_chinchilla" to LayeredCatAsset(drawable = Res.drawable.layer_skin_chinchilla, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_WALKING, safeSide = PropSafeSide.RIGHT, placement = StageSpriteSpec(widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f, spriteAnchorX = 0.4875f, spriteAnchorY = 0.9049f), neckAnchorX = 0.4875f, neckAnchorY = 0.4086f), neckOccupied = false),
    "skin_chinchilla_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_chinchilla_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.76f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.5678f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_coffee_master" to LayeredCatAsset(drawable = Res.drawable.layer_skin_coffee_master, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_WALKING, safeSide = PropSafeSide.RIGHT, placement = StageSpriteSpec(widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f, spriteAnchorX = 0.5191f, spriteAnchorY = 0.8588f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_coffee_master_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_coffee_master_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.74f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.5255f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_focus_buddy" to LayeredCatAsset(drawable = Res.drawable.layer_skin_focus_buddy, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_WALKING, safeSide = PropSafeSide.RIGHT, placement = StageSpriteSpec(widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f, spriteAnchorX = 0.5123f, spriteAnchorY = 0.8625f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_focus_buddy_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_focus_buddy_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.78f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.5076f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_misty_night" to LayeredCatAsset(drawable = Res.drawable.layer_skin_misty_night, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_WALKING, safeSide = PropSafeSide.RIGHT, placement = StageSpriteSpec(widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f, spriteAnchorX = 0.5178f, spriteAnchorY = 0.8994f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_misty_night_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_misty_night_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.74f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.4987f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_morning_glory" to LayeredCatAsset(drawable = Res.drawable.layer_skin_morning_glory, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_WALKING, safeSide = PropSafeSide.RIGHT, placement = StageSpriteSpec(widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f, spriteAnchorX = 0.5226f, spriteAnchorY = 0.8253f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_morning_glory_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_morning_glory_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.74f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.4987f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_rhythm" to LayeredCatAsset(drawable = Res.drawable.layer_skin_rhythm, profile = CatStageProfile(poseFamily = CatPoseFamily.FLOOR_WALKING, safeSide = PropSafeSide.RIGHT, placement = StageSpriteSpec(widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f, spriteAnchorX = 0.5031f, spriteAnchorY = 0.8883f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_rhythm_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_rhythm_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.74f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.5047f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_deep_sea" to LayeredCatAsset(drawable = Res.drawable.layer_skin_deep_sea, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.56f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4618f, spriteAnchorY = 0.924f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_lightning" to LayeredCatAsset(drawable = Res.drawable.layer_skin_lightning, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.56f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4799f, spriteAnchorY = 0.8909f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_time_keeper" to LayeredCatAsset(drawable = Res.drawable.layer_skin_time_keeper, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.56f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4894f, spriteAnchorY = 0.9618f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_angel" to LayeredCatAsset(drawable = Res.drawable.layer_skin_angel, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.58f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4971f, spriteAnchorY = 0.9369f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_angel_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_angel_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.76f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.4791f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_phoenix" to LayeredCatAsset(drawable = Res.drawable.layer_skin_phoenix, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.58f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.5093f, spriteAnchorY = 0.9254f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "cat_form_4" to LayeredCatAsset(drawable = Res.drawable.layer_cat_form_4, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.54f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4605f, spriteAnchorY = 0.9289f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "cat_form_4_focus" to LayeredCatAsset(drawable = Res.drawable.layer_cat_form_4_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.SELF_CONTAINED_BED, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 0.76f, stageX = 0.5f, stageY = 0.56f, spriteAnchorX = 0.4783f, spriteAnchorY = 0.5f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_scholar" to LayeredCatAsset(drawable = Res.drawable.layer_skin_scholar, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.463f, spriteAnchorY = 0.9301f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_scholar_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_scholar_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.52f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4678f, spriteAnchorY = 0.9015f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_master" to LayeredCatAsset(drawable = Res.drawable.layer_skin_master, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4649f, spriteAnchorY = 0.929f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_master_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_master_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.52f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.467f, spriteAnchorY = 0.8878f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_bookish" to LayeredCatAsset(drawable = Res.drawable.layer_skin_bookish, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4603f, spriteAnchorY = 0.9289f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_bookish_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_bookish_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.52f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4689f, spriteAnchorY = 0.8845f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_geek" to LayeredCatAsset(drawable = Res.drawable.layer_skin_geek, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.465f, spriteAnchorY = 0.929f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_geek_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_geek_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.52f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4706f, spriteAnchorY = 0.897f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_muse" to LayeredCatAsset(drawable = Res.drawable.layer_skin_muse, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4627f, spriteAnchorY = 0.9256f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_muse_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_muse_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.52f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4668f, spriteAnchorY = 0.8766f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_zen" to LayeredCatAsset(drawable = Res.drawable.layer_skin_zen, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4602f, spriteAnchorY = 0.9289f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_zen_focus" to LayeredCatAsset(drawable = Res.drawable.layer_skin_zen_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.MAJESTIC_SEATED, safeSide = PropSafeSide.BOTH, placement = StageSpriteSpec(widthFraction = 0.52f, stageX = 0.5f, stageY = 0.75f, spriteAnchorX = 0.4664f, spriteAnchorY = 0.9006f), neckAnchorX = null, neckAnchorY = null), neckOccupied = true),
    "skin_deep_sea_focus" to LayeredCatAsset(drawable = Res.drawable.skin_deep_sea_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.FULL_BLEED_IMMERSIVE, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 1f, stageX = 0.5f, stageY = 0.5f, spriteAnchorX = 0.5f, spriteAnchorY = 0.5f)), neckOccupied = true),
    "skin_lightning_focus" to LayeredCatAsset(drawable = Res.drawable.skin_lightning_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.FULL_BLEED_IMMERSIVE, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 1f, stageX = 0.5f, stageY = 0.5f, spriteAnchorX = 0.5f, spriteAnchorY = 0.5f)), neckOccupied = true),
    "skin_phoenix_focus" to LayeredCatAsset(drawable = Res.drawable.skin_phoenix_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.FULL_BLEED_IMMERSIVE, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 1f, stageX = 0.5f, stageY = 0.5f, spriteAnchorX = 0.5f, spriteAnchorY = 0.5f)), neckOccupied = true),
    "skin_time_keeper_focus" to LayeredCatAsset(drawable = Res.drawable.skin_time_keeper_focus, profile = CatStageProfile(poseFamily = CatPoseFamily.FULL_BLEED_IMMERSIVE, safeSide = PropSafeSide.NONE, placement = StageSpriteSpec(widthFraction = 1f, stageX = 0.5f, stageY = 0.5f, spriteAnchorX = 0.5f, spriteAnchorY = 0.5f)), neckOccupied = true),
)
