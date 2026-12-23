package com.chaozheng.glim.ui.skins

import com.chaozheng.glim.design.CatPoseFamily
import com.chaozheng.glim.design.CatStageProfile
import com.chaozheng.glim.design.PropSafeSide
import com.chaozheng.glim.design.StageSpriteSpec
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.layer_cat_eyes_closed
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_1
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_2
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_3
import com.chaozheng.glim.shared.generated.resources.layer_cat_form_4
import com.chaozheng.glim.shared.generated.resources.layer_pose_back
import com.chaozheng.glim.shared.generated.resources.layer_pose_back_rear
import com.chaozheng.glim.shared.generated.resources.layer_pose_squint
import com.chaozheng.glim.shared.generated.resources.layer_skin_american_shorthair
import com.chaozheng.glim.shared.generated.resources.layer_skin_angel
import com.chaozheng.glim.shared.generated.resources.layer_skin_bookish
import com.chaozheng.glim.shared.generated.resources.layer_skin_chinchilla
import com.chaozheng.glim.shared.generated.resources.layer_skin_coffee_master
import com.chaozheng.glim.shared.generated.resources.layer_skin_deep_sea
import com.chaozheng.glim.shared.generated.resources.layer_skin_focus_buddy
import com.chaozheng.glim.shared.generated.resources.layer_skin_geek
import com.chaozheng.glim.shared.generated.resources.layer_skin_lightning
import com.chaozheng.glim.shared.generated.resources.layer_skin_master
import com.chaozheng.glim.shared.generated.resources.layer_skin_misty_night
import com.chaozheng.glim.shared.generated.resources.layer_skin_morning_glory
import com.chaozheng.glim.shared.generated.resources.layer_skin_muse
import com.chaozheng.glim.shared.generated.resources.layer_skin_orange
import com.chaozheng.glim.shared.generated.resources.layer_skin_orange_playing
import com.chaozheng.glim.shared.generated.resources.layer_skin_phoenix
import com.chaozheng.glim.shared.generated.resources.layer_skin_rhythm
import com.chaozheng.glim.shared.generated.resources.layer_skin_scholar
import com.chaozheng.glim.shared.generated.resources.layer_skin_time_keeper
import com.chaozheng.glim.shared.generated.resources.layer_skin_zen
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi

/** 透明分层猫咪资产与舞台锚点元数据（全量 20 款皮肤 + 4 成长形态）。 */
data class LayeredCatAsset(
    val drawable: DrawableResource,
    val profile: CatStageProfile,
) {
    /**
     * 颈部是否已被皮肤自带的厚重领饰/披风占据 —— true 时不佩戴纪念日领结（防穿模）。
     *
     * **由领口锚点推导，不再手写。** 这两件事本来就是同一件：没有领口锚点就无处可挂领结。
     * 原先 51 条数据各带一个手写的 `neckOccupied`，一旦和锚点写拧了，
     * 要么领结挂在披风上，要么该戴的猫戴不上，而且编译器不会吭声。
     * （2026-12-21 改之前逐条核过：51 条全部满足 `neckOccupied == (neckAnchorX == null)`。）
     */
    val neckOccupied: Boolean get() = profile.neckAnchorX == null
}

/**
 * 建一条猫咪图层记录。把 [CatStageProfile] 与 [StageSpriteSpec] 的嵌套摊平，
 * 这样 registry 里一条就是「一张图 + 它站在哪」，加一款皮肤只用抄一段八行的块。
 */
private fun catAsset(
    drawable: DrawableResource,
    poseFamily: CatPoseFamily,
    safeSide: PropSafeSide,
    widthFraction: Float,
    stageX: Float,
    stageY: Float,
    spriteAnchorX: Float,
    spriteAnchorY: Float,
    neckAnchorX: Float? = null,
    neckAnchorY: Float? = null,
): LayeredCatAsset = LayeredCatAsset(
    drawable = drawable,
    profile = CatStageProfile(
        poseFamily = poseFamily,
        safeSide = safeSide,
        placement = StageSpriteSpec(
            widthFraction = widthFraction,
            stageX = stageX,
            stageY = stageY,
            spriteAnchorX = spriteAnchorX,
            spriteAnchorY = spriteAnchorY,
        ),
        neckAnchorX = neckAnchorX,
        neckAnchorY = neckAnchorY,
    ),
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
        skinId != SkinIds.MAINE_COON ->
            skinLayerKey(skinId).takeIf { it in registry }
                ?: formLayerKey(form, awakened)
        else -> formLayerKey(form, awakened)
    }
    return registry[key] ?: registry.getValue("cat_form_1")
}

private fun formLayerKey(form: Int, awakened: Boolean): String = when {
    form == 1 && !awakened -> "cat_eyes_closed"
    form >= 4 -> "cat_form_4"
    form == 3 -> "cat_form_3"
    form == 2 -> "cat_form_2"
    else -> "cat_form_1"
}

/**
 * 皮肤 id → registry 的 key。
 *
 * 命名是约定好的：`SkinIds.X` 的值就是 key 里 `skin_` 后面那一段。
 * 这里原本是 19 条 `SkinIds.X -> "skin_x"` 的分支 ——
 * 2026-12-21 逐条验过**全部符合这条规律、无一例外**，于是直接推导。
 *
 * 少掉的不只是 34 行：以前加一款皮肤要动三处（这里一条分支、两条 import、registry 一条），
 * 现在只动 registry 一条。查不到的 key 由调用方的 `?:` 回落到成长形态，
 * 所以推错也不会崩 —— [CatStageRegistryTest] 会先把它拦住。
 *
 * 原先还有个 `focus: Boolean` 参数（true 时加 `_focus` 后缀）。2026-12-23 去掉了：
 * 专注页不再用分层图，registry 里也不再有 `*_focus` 条目 —— 见 `FocusScreen` 背景那段。
 */
internal fun skinLayerKey(skinId: String): String = "skin_" + skinId

@OptIn(ExperimentalResourceApi::class)
internal val registry: Map<String, LayeredCatAsset> = mapOf(
    "cat_eyes_closed" to catAsset(
        drawable = Res.drawable.layer_cat_eyes_closed,
        poseFamily = CatPoseFamily.SELF_CONTAINED_BED,
        safeSide = PropSafeSide.NONE,
        widthFraction = 0.72f, stageX = 0.5f, stageY = 0.56f,
        spriteAnchorX = 0.4704f, spriteAnchorY = 0.5f,
    ),
    "cat_form_1" to catAsset(
        drawable = Res.drawable.layer_cat_form_1,
        poseFamily = CatPoseFamily.FLOOR_PLAYING,
        safeSide = PropSafeSide.LEFT,
        widthFraction = 0.49f, stageX = 0.53f, stageY = 0.742f,
        spriteAnchorX = 0.4673f, spriteAnchorY = 0.9046f,
        neckAnchorX = 0.4673f, neckAnchorY = 0.4884f,
    ),
    "cat_form_2" to catAsset(
        drawable = Res.drawable.layer_cat_form_2,
        poseFamily = CatPoseFamily.FLOOR_PLAYING,
        safeSide = PropSafeSide.LEFT,
        widthFraction = 0.56f, stageX = 0.53f, stageY = 0.742f,
        spriteAnchorX = 0.6228f, spriteAnchorY = 0.9528f,
        neckAnchorX = 0.6228f, neckAnchorY = 0.5366f,
    ),
    "cat_form_3" to catAsset(
        drawable = Res.drawable.layer_cat_form_3,
        poseFamily = CatPoseFamily.FLOOR_WALKING,
        safeSide = PropSafeSide.RIGHT,
        widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f,
        spriteAnchorX = 0.5229f, spriteAnchorY = 0.8409f,
        neckAnchorX = 0.5229f, neckAnchorY = 0.3405f,
    ),
    "pose_back" to catAsset(
        drawable = Res.drawable.layer_pose_back,
        poseFamily = CatPoseFamily.FLOOR_PLAYING,
        safeSide = PropSafeSide.LEFT,
        widthFraction = 0.49f, stageX = 0.53f, stageY = 0.742f,
        spriteAnchorX = 0.4285f, spriteAnchorY = 0.9253f,
    ),
    "pose_back_rear" to catAsset(
        drawable = Res.drawable.layer_pose_back_rear,
        poseFamily = CatPoseFamily.FLOOR_PLAYING,
        safeSide = PropSafeSide.LEFT,
        widthFraction = 0.49f, stageX = 0.53f, stageY = 0.742f,
        spriteAnchorX = 0.4271f, spriteAnchorY = 0.9327f,
        neckAnchorX = 0.4271f, neckAnchorY = 0.4582f,
    ),
    "pose_squint" to catAsset(
        drawable = Res.drawable.layer_pose_squint,
        poseFamily = CatPoseFamily.FLOOR_PLAYING,
        safeSide = PropSafeSide.LEFT,
        widthFraction = 0.49f, stageX = 0.53f, stageY = 0.742f,
        spriteAnchorX = 0.4471f, spriteAnchorY = 0.9128f,
        neckAnchorX = 0.4471f, neckAnchorY = 0.4537f,
    ),
    "skin_orange" to catAsset(
        drawable = Res.drawable.layer_skin_orange,
        poseFamily = CatPoseFamily.FLOOR_WALKING,
        safeSide = PropSafeSide.RIGHT,
        widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f,
        spriteAnchorX = 0.5299f, spriteAnchorY = 0.8598f,
        neckAnchorX = 0.5299f, neckAnchorY = 0.3917f,
    ),
    "skin_orange_playing" to catAsset(
        drawable = Res.drawable.layer_skin_orange_playing,
        poseFamily = CatPoseFamily.FLOOR_PLAYING,
        safeSide = PropSafeSide.BOTH,
        widthFraction = 0.58f, stageX = 0.5f, stageY = 0.742f,
        spriteAnchorX = 0.5466f, spriteAnchorY = 0.8753f,
        neckAnchorX = 0.5466f, neckAnchorY = 0.4285f,
    ),
    "skin_american_shorthair" to catAsset(
        drawable = Res.drawable.layer_skin_american_shorthair,
        poseFamily = CatPoseFamily.FLOOR_WALKING,
        safeSide = PropSafeSide.RIGHT,
        widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f,
        spriteAnchorX = 0.5254f, spriteAnchorY = 0.9318f,
        neckAnchorX = 0.5254f, neckAnchorY = 0.4159f,
    ),
    "skin_chinchilla" to catAsset(
        drawable = Res.drawable.layer_skin_chinchilla,
        poseFamily = CatPoseFamily.FLOOR_WALKING,
        safeSide = PropSafeSide.RIGHT,
        widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f,
        spriteAnchorX = 0.4875f, spriteAnchorY = 0.9049f,
        neckAnchorX = 0.4875f, neckAnchorY = 0.4086f,
    ),
    "skin_coffee_master" to catAsset(
        drawable = Res.drawable.layer_skin_coffee_master,
        poseFamily = CatPoseFamily.FLOOR_WALKING,
        safeSide = PropSafeSide.RIGHT,
        widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f,
        spriteAnchorX = 0.5191f, spriteAnchorY = 0.8588f,
    ),
    "skin_focus_buddy" to catAsset(
        drawable = Res.drawable.layer_skin_focus_buddy,
        poseFamily = CatPoseFamily.FLOOR_WALKING,
        safeSide = PropSafeSide.RIGHT,
        widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f,
        spriteAnchorX = 0.5123f, spriteAnchorY = 0.8625f,
    ),
    "skin_misty_night" to catAsset(
        drawable = Res.drawable.layer_skin_misty_night,
        poseFamily = CatPoseFamily.FLOOR_WALKING,
        safeSide = PropSafeSide.RIGHT,
        widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f,
        spriteAnchorX = 0.5178f, spriteAnchorY = 0.8994f,
    ),
    "skin_morning_glory" to catAsset(
        drawable = Res.drawable.layer_skin_morning_glory,
        poseFamily = CatPoseFamily.FLOOR_WALKING,
        safeSide = PropSafeSide.RIGHT,
        widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f,
        spriteAnchorX = 0.5226f, spriteAnchorY = 0.8253f,
    ),
    "skin_rhythm" to catAsset(
        drawable = Res.drawable.layer_skin_rhythm,
        poseFamily = CatPoseFamily.FLOOR_WALKING,
        safeSide = PropSafeSide.RIGHT,
        widthFraction = 0.62f, stageX = 0.5f, stageY = 0.752f,
        spriteAnchorX = 0.5031f, spriteAnchorY = 0.8883f,
    ),
    "skin_deep_sea" to catAsset(
        drawable = Res.drawable.layer_skin_deep_sea,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.NONE,
        widthFraction = 0.56f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.4618f, spriteAnchorY = 0.924f,
    ),
    "skin_lightning" to catAsset(
        drawable = Res.drawable.layer_skin_lightning,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.NONE,
        widthFraction = 0.56f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.4799f, spriteAnchorY = 0.8909f,
    ),
    "skin_time_keeper" to catAsset(
        drawable = Res.drawable.layer_skin_time_keeper,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.NONE,
        widthFraction = 0.56f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.4894f, spriteAnchorY = 0.9618f,
    ),
    "skin_angel" to catAsset(
        drawable = Res.drawable.layer_skin_angel,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.NONE,
        widthFraction = 0.58f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.4971f, spriteAnchorY = 0.9369f,
    ),
    "skin_phoenix" to catAsset(
        drawable = Res.drawable.layer_skin_phoenix,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.NONE,
        widthFraction = 0.58f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.5093f, spriteAnchorY = 0.9254f,
    ),
    "cat_form_4" to catAsset(
        drawable = Res.drawable.layer_cat_form_4,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.BOTH,
        widthFraction = 0.54f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.4605f, spriteAnchorY = 0.9289f,
    ),
    "skin_scholar" to catAsset(
        drawable = Res.drawable.layer_skin_scholar,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.BOTH,
        widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.463f, spriteAnchorY = 0.9301f,
    ),
    "skin_master" to catAsset(
        drawable = Res.drawable.layer_skin_master,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.BOTH,
        widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.4649f, spriteAnchorY = 0.929f,
    ),
    "skin_bookish" to catAsset(
        drawable = Res.drawable.layer_skin_bookish,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.BOTH,
        widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.4603f, spriteAnchorY = 0.9289f,
    ),
    "skin_geek" to catAsset(
        drawable = Res.drawable.layer_skin_geek,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.BOTH,
        widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.465f, spriteAnchorY = 0.929f,
    ),
    "skin_muse" to catAsset(
        drawable = Res.drawable.layer_skin_muse,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.BOTH,
        widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.4627f, spriteAnchorY = 0.9256f,
    ),
    "skin_zen" to catAsset(
        drawable = Res.drawable.layer_skin_zen,
        poseFamily = CatPoseFamily.MAJESTIC_SEATED,
        safeSide = PropSafeSide.BOTH,
        widthFraction = 0.5f, stageX = 0.5f, stageY = 0.75f,
        spriteAnchorX = 0.4602f, spriteAnchorY = 0.9289f,
    ),
)
