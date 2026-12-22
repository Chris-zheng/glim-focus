package com.chaozheng.glim.design

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.domain.ambience.AmbienceCatalog
import com.chaozheng.glim.domain.ambience.AmbienceIds
import com.chaozheng.glim.domain.ambience.AmbienceKind
import com.chaozheng.glim.domain.room.RoomCatalog
import com.chaozheng.glim.domain.room.RoomIds
import com.chaozheng.glim.domain.room.RoomLightingSpec
import com.chaozheng.glim.domain.room.RoomSpec
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 6 层 2.5D 水彩纸剧场场景引擎（窗玻璃镂空 + 窗外物理天气 + 全局房间光照同步）。
 *
 * 物理分层结构：
 * - **L0 窗外世界层（depth 0.06）**：四时段/房间窗外天色渐变 + 室外雨丝/慢雪（绝不淋进室内！）
 * - **L1 室内房间层（depth 0.18）**：窗玻璃半透明镂空的水彩房间 + 房间空气氛围微染
 * - **L1.5 窗玻璃微交互层（depth 0.21）**：仅裁切在窗格内的雨滴慢滑水痕 / 冬窗角落轻霜
 * - **L2a 墙面/角落/扁平地毯层（depth 0.28–0.48）**：按姿态族和谐过滤，绝不垫厚圆枕给走动猫
 * - **L3 猫咪主体 + 随身配件（depth 0.54）**：透明水彩猫 + 房间色温同步滤镜 + 脚底锚点呼吸 + 轻触回弹
 * - **L2b 智能避让留痕小物（depth 0.66）**：按 [PropSafeSide] 自动避开原画自带玩具
 * - **L4 室内前景光影层（depth 0.82）**：斜射窗光束 + 晴天光柱浮尘 / 壁炉暖焰 / 庭院萤火
 */

/** 猫咪美术姿态族：决定地面承托、房间景深、微动效与配饰避让规则。 */
enum class CatPoseFamily {
    FLOOR_WALKING,
    FLOOR_PLAYING,
    MAJESTIC_SEATED,
    SELF_CONTAINED_BED,

    /**
     * **整版自带场景**：画里连地面、天光、花田、云、五线谱一起画死，没有可抠的轮廓。
     *
     * 这一族不是「一只猫」，是「一整幅画」。当精灵贴在舞台上会露出纸的毛边与抠像碎屑
     * （`skin_morning_glory_focus` 的 alpha 里有 800 块互不相连的孤立小岛，占 4.13% 不透明像素；
     * `skin_focus_buddy_focus` 下边 98% 实心 —— 它就是个矩形）。首页之所以没事，
     * 是因为首页用的是另一套干净抠像；专注页把房间虚化 12dp 又盖了层米纸 veil，
     * 底一平，纸边和碎屑就全浮出来了。
     *
     * 所以这一族**满幅铺满**（用不透明原版图，不用抠像图），但仍然套房间的色温与天气 ——
     * 家具不在猫背后糊着了，房间的「气」还在。与 [FULL_BLEED_IMMERSIVE] 的区别就在这里：
     * 后者是传说皮肤的自成一宇宙，深海猫头上不该下房间的雪。
     */
    SELF_CONTAINED_PLATE,
    FULL_BLEED_IMMERSIVE,
    ;

    /** 这一族是否铺满整屏 —— 铺满就没有舞台锚点、没有配饰、也不需要底景虚化。 */
    val isFullBleed: Boolean
        get() = this == SELF_CONTAINED_PLATE || this == FULL_BLEED_IMMERSIVE
}

/** 猫图底部哪一侧干净、适合摆放昨日留痕小物。 */
enum class PropSafeSide {
    LEFT,
    RIGHT,
    BOTH,
    NONE,
}

/** 房间配饰所属空间槽位。 */
enum class RoomPropSlot {
    WALL_HANGING,
    BACK_CORNER,
    FLOOR_RUG,
    TRACE_FOREGROUND,
}

/** 透明图层在房间舞台上的归一化锚点定位规格。 */
data class StageSpriteSpec(
    val widthFraction: Float,
    val stageX: Float,
    val stageY: Float,
    val spriteAnchorX: Float = 0.5f,
    val spriteAnchorY: Float = 0.88f,
)

/** 单张猫咪图层的空间元数据规格。 */
data class CatStageProfile(
    val poseFamily: CatPoseFamily,
    val safeSide: PropSafeSide,
    val placement: StageSpriteSpec,
    val neckAnchorX: Float? = null,
    val neckAnchorY: Float? = null,
)

/** 可插拔房间配饰层定义。 */
data class RoomPropLayer(
    val id: String,
    val slot: RoomPropSlot,
    val drawable: DrawableResource,
    val placement: StageSpriteSpec,
    val depth: Float,
    val behindCat: Boolean = true,
    val emissiveAtNight: Boolean = false,
)

/** 成长体型阶梯（宽度占比）：幼猫 → 少年猫 → 成猫，确保与书架/窗户/台灯尺度协调。 */
fun catStageWidthFraction(formLevel: Int, poseFamily: CatPoseFamily): Float = when (poseFamily) {
    CatPoseFamily.SELF_CONTAINED_BED -> 0.72f
    CatPoseFamily.SELF_CONTAINED_PLATE -> 1.0f
    CatPoseFamily.FULL_BLEED_IMMERSIVE -> 1.0f
    CatPoseFamily.MAJESTIC_SEATED -> 0.58f
    CatPoseFamily.FLOOR_PLAYING -> when {
        formLevel <= 1 -> 0.49f
        formLevel == 2 -> 0.56f
        else -> 0.62f
    }
    CatPoseFamily.FLOOR_WALKING -> 0.62f
}

/** 按当前猫咪的 [CatPoseFamily] 与 [PropSafeSide] 过滤并智能重定位房间配饰。 */
fun resolveHarmoniousProps(
    props: List<RoomPropLayer>,
    poseFamily: CatPoseFamily,
    safeSide: PropSafeSide,
): List<RoomPropLayer> {
    // 满幅族把配饰整个盖住，自带卧具族脚下已有软垫 —— 两者都不该再摆地面小物
    if (poseFamily.isFullBleed) return emptyList()
    if (poseFamily == CatPoseFamily.SELF_CONTAINED_BED) return emptyList()
    return props.mapNotNull { prop ->
        when (prop.slot) {
            RoomPropSlot.TRACE_FOREGROUND -> when (safeSide) {
                PropSafeSide.NONE -> null
                PropSafeSide.LEFT -> prop.copy(
                    placement = prop.placement.copy(stageX = 0.21f, stageY = 0.795f),
                )
                PropSafeSide.RIGHT, PropSafeSide.BOTH -> prop.copy(
                    placement = prop.placement.copy(stageX = 0.79f, stageY = 0.795f),
                )
            }
            else -> prop
        }
    }
}

/** 房间底景在当前姿态族下是否开启景深虚化（解决俯视/自带床 `-focus` 图的透视冲突）。 */
fun roomBlurRadiusFor(poseFamily: CatPoseFamily): Dp = when (poseFamily) {
    CatPoseFamily.SELF_CONTAINED_BED -> 12.dp
    else -> 0.dp
}

/** 计算透明图层在容器像素尺寸下的绘制矩形（以 9:16 舞台基准宽度等比缩放）。 */
fun computeStageSpriteRect(
    containerWidth: Float,
    containerHeight: Float,
    spriteWidth: Float,
    spriteHeight: Float,
    spec: StageSpriteSpec,
): Rect {
    if (containerWidth <= 0f || containerHeight <= 0f || spriteWidth <= 0f || spriteHeight <= 0f) {
        return Rect.Zero
    }
    val stageBaseW = minOf(containerWidth, containerHeight * (9f / 16f))
    val drawW = stageBaseW * spec.widthFraction
    val drawH = drawW * (spriteHeight / spriteWidth)
    val anchorPxX = containerWidth * spec.stageX
    val anchorPxY = containerHeight * spec.stageY
    val left = anchorPxX - drawW * spec.spriteAnchorX
    val top = anchorPxY - drawH * spec.spriteAnchorY
    return Rect(left, top, left + drawW, top + drawH)
}

/** 按房间光照规格生成猫咪的色温同步滤镜（日/夜分别同步当前房间光色）。 */
fun roomCatColorFilter(lighting: RoomLightingSpec, night: Boolean): ColorFilter {
    val r = if (night) lighting.catNightR else lighting.catDayR
    val g = if (night) lighting.catNightG else lighting.catDayG
    val b = if (night) lighting.catNightB else lighting.catDayB
    val offR = if (night) -4f else 0f
    val offG = if (night) -2f else 0f
    val offB = if (night) 4f else 0f
    return ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                r, 0f, 0f, 0f, offR,
                0f, g, 0f, 0f, offG,
                0f, 0f, b, 0f, offB,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )
}

/** 夜间默认猫咪环境和谐滤镜（兼容未传 RoomSpec 场景）。 */
fun nightHarmonyColorFilter(): ColorFilter =
    roomCatColorFilter(RoomCatalog.defaultRoom.lighting, night = true)

/** 夜间配饰环境滤镜（台灯类暖光源保留明亮暖色）。 */
fun nightPropColorFilter(emissive: Boolean = false): ColorFilter =
    if (emissive) {
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.02f, 0f, 0f, 0f, 4f,
                    0f, 0.96f, 0f, 0f, 0f,
                    0f, 0f, 0.88f, 0f, -4f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            ),
        )
    } else {
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.76f, 0f, 0f, 0f, -6f,
                    0f, 0.78f, 0f, 0f, -4f,
                    0f, 0f, 0.88f, 0f, 2f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            ),
        )
    }

@OptIn(ExperimentalResourceApi::class)
@Composable
fun RoomScene(
    roomBackground: DrawableResource,
    catLayer: DrawableResource,
    catProfile: CatStageProfile,
    props: List<RoomPropLayer>,
    night: Boolean,
    roomSpec: RoomSpec = RoomCatalog.defaultRoom,
    weather: AmbienceKind = roomSpec.defaultWeather,
    weatherIntensity: Float = 1f,
    wearableOverlay: DrawableResource? = null,
    breathScene: BreathScene = BreathScene.HOME_IDLE,
    /** 轻触猫咪时的柔和弹跳缩放（1f = 无弹跳） */
    tapScaleMultiplier: Float = 1f,
    parallaxEnabled: Boolean = true,
    maxShift: Dp = 10.dp,
    modifier: Modifier = Modifier,
    foregroundOverlay: @Composable BoxScope.() -> Unit = {},
) {
    // 满幅两族：都不叠房间家具，区别在要不要让房间的光与天气打到画上。
    //
    // - E 族传说意境（[CatPoseFamily.FULL_BLEED_IMMERSIVE]）自成一宇宙：深海猫头上不该下房间的雪，
    //   所以不套色温、不叠天气，和它上线时一模一样。
    // - 整版自带场景（[CatPoseFamily.SELF_CONTAINED_PLATE]）是「猫把自己的那幅画带进了你的房间」：
    //   家具被画盖住了，但房间的光（色温矩阵）、天气（雨/雪/萤火/壁炉）与斜射窗光还在，
    //   所以同一张美短在阳光书房、雨天窗台、壁炉木屋下是三种光。房间的钱没有白花。
    if (catProfile.poseFamily.isFullBleed) {
        val plate = catProfile.poseFamily == CatPoseFamily.SELF_CONTAINED_PLATE
        Box(modifier = modifier) {
            Image(
                painter = painterResource(catLayer),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = if (plate) roomCatColorFilter(roomSpec.lighting, night) else null,
                modifier = Modifier.fillMaxSize().catBreath(breathScene),
            )
            if (plate) {
                // L4 斜射窗光：满幅画也该被房间的光扫过，否则画和房间各说各话
                val plateBeam = Color(
                    if (night) roomSpec.lighting.beamNightHex else roomSpec.lighting.beamDayHex,
                )
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, plateBeam, Color.Transparent),
                            start = Offset(size.width * 0.85f, size.height * 0.10f),
                            end = Offset(size.width * 0.12f, size.height * 0.88f),
                        ),
                    )
                }
                if (weatherIntensity > 0f) {
                    packForKind(weather)?.let { pack ->
                        AmbiencePackLayer(
                            pack = pack,
                            intensity = weatherIntensity,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
            foregroundOverlay()
        }
        return
    }

    val reduceMotion = LocalReduceMotion.current
    val catScale = rememberCatBreathScale(breathScene) * tapScaleMultiplier
    val catBitmap = imageResource(catLayer)
    val wearableBitmap = wearableOverlay?.let { imageResource(it) }
    val catFilter = roomCatColorFilter(roomSpec.lighting, night)
    val bgBlur = roomBlurRadiusFor(catProfile.poseFamily)

    val activeProps = resolveHarmoniousProps(props, catProfile.poseFamily, catProfile.safeSide)
    val backProps = activeProps.filter { it.behindCat }.sortedBy { it.depth }
    val frontProps = activeProps.filter { !it.behindCat }.sortedBy { it.depth }

    // 物理天气分层判定：
    // 室内房的雨/雪（以及室内视角的萤火）落在 L0 窗外；室外庭院萤火与壁炉暖焰留在 L4 室内/近景。
    val weatherOutsideWindow = !roomSpec.isOutdoor &&
        (weather == AmbienceKind.RAIN || weather == AmbienceKind.SNOW || weather == AmbienceKind.FIREFLIES)
    val weatherInForeground = weather == AmbienceKind.FIREPLACE ||
        (roomSpec.isOutdoor && weather != AmbienceKind.NONE)

    val skyTop = Color(if (night) roomSpec.lighting.skyNightTopHex else roomSpec.lighting.skyDayTopHex)
    val skyBottom = Color(if (night) roomSpec.lighting.skyNightBottomHex else roomSpec.lighting.skyDayBottomHex)
    val roomTint = Color(if (night) roomSpec.lighting.roomTintNightHex else roomSpec.lighting.roomTintDayHex)
        .copy(alpha = if (night) roomSpec.lighting.roomTintNightAlpha else roomSpec.lighting.roomTintDayAlpha)
    val beamColor = Color(if (night) roomSpec.lighting.beamNightHex else roomSpec.lighting.beamDayHex)

    // 驱动光柱浮尘与窗玻璃慢水痕的统一低频相位
    val animated = MotionPolicy.particlesAnimated(reduceMotion)
    val ambientTransition = rememberInfiniteTransition(label = "roomMotes")
    val slowPhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(16_000, easing = LinearEasing), RepeatMode.Restart),
        label = "roomSlowPhase",
    )
    val motePhase = if (animated) slowPhase else MotionPolicy.FROZEN_PHASE

    val layers = buildList {
        // L0：窗外世界（天色渐变 + 窗外雨/雪/萤火，物理上在窗框木棂之外！）
        add(
            ParallaxLayer(depth = 0.06f) { m ->
                Box(m) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawRect(Brush.verticalGradient(listOf(skyTop, skyBottom)))
                    }
                    if (weatherOutsideWindow && weatherIntensity > 0f) {
                        val pack = packForKind(weather)
                        if (pack != null) {
                            AmbiencePackLayer(
                                pack = pack,
                                intensity = weatherIntensity,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            },
        )

        // L1：窗玻璃半透明镂空的水彩室内房间 + 专属房间夜间色温压暗滤镜 + D 族景深虚化
        val roomNightFilter = if (night && roomSpec.id != RoomIds.SUNLIT_STUDY) {
            when (roomSpec.id) {
                RoomIds.FIREPLACE_CABIN -> ColorFilter.colorMatrix(
                    ColorMatrix(
                        floatArrayOf(
                            0.74f, 0f, 0f, 0f, 6f,
                            0f, 0.62f, 0f, 0f, 0f,
                            0f, 0f, 0.56f, 0f, 0f,
                            0f, 0f, 0f, 1f, 0f,
                        ),
                    ),
                )
                RoomIds.FIREFLY_COURTYARD -> ColorFilter.colorMatrix(
                    ColorMatrix(
                        floatArrayOf(
                            0.58f, 0f, 0f, 0f, 0f,
                            0f, 0.66f, 0f, 0f, 4f,
                            0f, 0f, 0.72f, 0f, 8f,
                            0f, 0f, 0f, 1f, 0f,
                        ),
                    ),
                )
                else -> ColorFilter.colorMatrix(
                    ColorMatrix(
                        floatArrayOf(
                            0.60f, 0f, 0f, 0f, 0f,
                            0f, 0.64f, 0f, 0f, 2f,
                            0f, 0f, 0.76f, 0f, 10f,
                            0f, 0f, 0f, 1f, 0f,
                        ),
                    ),
                )
            }
        } else {
            null
        }
        add(
            ParallaxLayer(depth = 0.18f) { m ->
                Box(m) {
                    Image(
                        painter = painterResource(roomBackground),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        colorFilter = roomNightFilter,
                        modifier = if (bgBlur > 0.dp) Modifier.fillMaxSize().blur(bgBlur) else Modifier.fillMaxSize(),
                    )
                    if (roomTint.alpha > 0.005f) {
                        Canvas(Modifier.fillMaxSize()) { drawRect(roomTint) }
                    }
                    if (bgBlur > 0.dp) {
                        Canvas(Modifier.fillMaxSize()) {
                            val veil = if (night) Color(0x66121520) else Color(0x40F2EADF)
                            drawRect(veil)
                            drawRect(
                                Brush.radialGradient(
                                    colors = listOf(Color.Transparent, veil.copy(alpha = 0.65f)),
                                    center = Offset(size.width * 0.5f, size.height * 0.52f),
                                    radius = size.maxDimension * 0.58f,
                                ),
                            )
                        }
                    }
                }
            },
        )

        // L1.5：仅裁切在窗玻璃区域内的细微水痕/冬霜（物理贴合玻璃，绝不浮在墙面上）
        if (weatherOutsideWindow && bgBlur == 0.dp && (weather == AmbienceKind.RAIN || weather == AmbienceKind.SNOW)) {
            add(
                ParallaxLayer(depth = 0.21f) { m ->
                    Canvas(m) {
                        val winLeft = size.width * 0.53f
                        val winTop = size.height * 0.265f
                        val winRight = size.width * 0.79f
                        val winBottom = size.height * 0.525f
                        clipRect(winLeft, winTop, winRight, winBottom) {
                            if (weather == AmbienceKind.RAIN) {
                                drawWindowRainStreaks(motePhase, winLeft, winTop, winRight - winLeft, winBottom - winTop, weatherIntensity)
                            } else {
                                drawWindowCornerFrost(winLeft, winTop, winRight - winLeft, winBottom - winTop, weatherIntensity)
                            }
                        }
                    }
                },
            )
        }

        // L2a：猫咪身后的墙面/角落/扁平地毯层
        backProps.forEach { prop ->
            val propBmp = imageResource(prop.drawable)
            val propFilter = if (night) nightPropColorFilter(emissive = prop.emissiveAtNight) else null
            add(
                ParallaxLayer(depth = prop.depth) { m ->
                    Canvas(m) {
                        drawStageSprite(propBmp, prop.placement, colorFilter = propFilter)
                    }
                },
            )
        }

        // L3：透明底猫咪主体层 + 随身佩戴饰品（同步房间色温 + 脚底锚点呼吸）
        add(
            ParallaxLayer(depth = 0.54f) { m ->
                Canvas(m) {
                    val rect = computeStageSpriteRect(
                        containerWidth = size.width,
                        containerHeight = size.height,
                        spriteWidth = catBitmap.width.toFloat(),
                        spriteHeight = catBitmap.height.toFloat(),
                        spec = catProfile.placement,
                    )
                    if (rect != Rect.Zero) {
                        val isBed = catProfile.poseFamily == CatPoseFamily.SELF_CONTAINED_BED
                        val pivot = Offset(
                            x = rect.left + rect.width * catProfile.placement.spriteAnchorX,
                            y = if (isBed) rect.center.y else rect.top + rect.height * catProfile.placement.spriteAnchorY,
                        )
                        val delta = catScale - 1f
                        val xFactor = if (isBed) 0.85f else 0.55f
                        scale(
                            scaleX = 1f + delta * xFactor,
                            scaleY = catScale,
                            pivot = pivot,
                        ) {
                            drawImage(
                                image = catBitmap,
                                dstOffset = IntOffset(rect.left.roundToInt(), rect.top.roundToInt()),
                                dstSize = IntSize(
                                    max(1, rect.width.roundToInt()),
                                    max(1, rect.height.roundToInt()),
                                ),
                                colorFilter = catFilter,
                                blendMode = BlendMode.SrcOver,
                            )
                            if (wearableBitmap != null && catProfile.neckAnchorX != null && catProfile.neckAnchorY != null) {
                                val wDraw = rect.width * 0.24f
                                val hDraw = wDraw * (wearableBitmap.height.toFloat() / wearableBitmap.width.toFloat())
                                val cx = rect.left + rect.width * catProfile.neckAnchorX
                                val cy = rect.top + rect.height * catProfile.neckAnchorY
                                drawImage(
                                    image = wearableBitmap,
                                    dstOffset = IntOffset((cx - wDraw / 2f).roundToInt(), (cy - hDraw / 2f).roundToInt()),
                                    dstSize = IntSize(max(1, wDraw.roundToInt()), max(1, hDraw.roundToInt())),
                                    colorFilter = catFilter,
                                    blendMode = BlendMode.SrcOver,
                                )
                            }
                        }
                    }
                }
            },
        )

        // L2b：猫咪身前智能避让的留痕小物层
        frontProps.forEach { prop ->
            val propBmp = imageResource(prop.drawable)
            val propFilter = if (night) nightPropColorFilter(emissive = prop.emissiveAtNight) else null
            add(
                ParallaxLayer(depth = prop.depth) { m ->
                    Canvas(m) {
                        drawStageSprite(propBmp, prop.placement, colorFilter = propFilter)
                    }
                },
            )
        }

        // L4：前景斜射窗光 + 晴天光柱微尘 + 壁炉暖焰 / 开放庭院萤火
        add(
            ParallaxLayer(depth = 0.82f) { m ->
                Box(m) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.Transparent, beamColor, Color.Transparent),
                                start = Offset(size.width * 0.85f, size.height * 0.10f),
                                end = Offset(size.width * 0.12f, size.height * 0.88f),
                            ),
                        )
                        if (roomSpec.hasSunMotes && weather == AmbienceKind.NONE) {
                            drawSunbeamMotes(motePhase, night)
                        }
                    }
                    if (weatherInForeground && weatherIntensity > 0f) {
                        val pack = packForKind(weather)
                        if (pack != null) {
                            AmbiencePackLayer(
                                pack = pack,
                                intensity = weatherIntensity,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            },
        )
    }

    if (parallaxEnabled && !reduceMotion) {
        ParallaxScene(
            layers = layers,
            maxShift = maxShift,
            autoDrift = true,
            modifier = modifier,
            content = foregroundOverlay,
        )
    } else {
        Box(modifier = modifier) {
            layers.forEach { layer -> layer.content(Modifier.fillMaxSize()) }
            foregroundOverlay()
        }
    }
}

private fun packForKind(kind: AmbienceKind) = when (kind) {
    AmbienceKind.RAIN -> AmbienceCatalog.byId(AmbienceIds.RAIN)
    AmbienceKind.SNOW -> AmbienceCatalog.byId(AmbienceIds.SNOW)
    AmbienceKind.FIREFLIES -> AmbienceCatalog.byId(AmbienceIds.FIREFLIES)
    AmbienceKind.FIREPLACE -> AmbienceCatalog.byId(AmbienceIds.FIREPLACE)
    AmbienceKind.NONE -> null
}

/** L1.5 窗玻璃上缓慢滑落的雨痕（仅画在窗格内部）。 */
private fun DrawScope.drawWindowRainStreaks(
    phase: Float,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    intensity: Float,
) {
    val dropColor = Color(0xFFDCEAFF)
    for (i in 0 until 7) {
        val travel = (phase + hash01(i, 41)) % 1f
        val x = left + (0.10f + hash01(i, 42) * 0.80f) * width
        val wobble = sin((travel * 2f * PI * 2).toDouble()).toFloat() * 2.dp.toPx()
        val len = (18.dp.toPx() + hash01(i, 43) * 26.dp.toPx())
        val y1 = top + travel * (height + len)
        val y0 = y1 - len
        drawLine(
            brush = Brush.linearGradient(
                0f to Color.Transparent,
                0.7f to dropColor.copy(alpha = 0.22f * intensity),
                1f to dropColor.copy(alpha = 0.42f * intensity),
                start = Offset(x + wobble, y0),
                end = Offset(x, y1),
            ),
            start = Offset(x + wobble, y0),
            end = Offset(x, y1),
            strokeWidth = 1.6.dp.toPx(),
        )
    }
}

/** L1.5 冬雪天气窗框四角的柔和霜雾。 */
private fun DrawScope.drawWindowCornerFrost(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    intensity: Float,
) {
    val frost = Color(0xFFEAF4FF).copy(alpha = 0.24f * intensity)
    val r = max(width, height) * 0.36f
    drawCircle(Brush.radialGradient(listOf(frost, Color.Transparent), Offset(left, top + height), r), r, Offset(left, top + height))
    drawCircle(Brush.radialGradient(listOf(frost, Color.Transparent), Offset(left + width, top + height), r), r, Offset(left + width, top + height))
}

/** L4 暖阳书房光柱内的微尘（只在右上→左下光带里缓慢漂浮）。 */
private fun DrawScope.drawSunbeamMotes(phase: Float, night: Boolean) {
    val moteColor = if (night) Color(0xFFDCE6FF) else Color(0xFFFFF0C4)
    val baseAlpha = if (night) 0.26f else 0.42f
    for (i in 0 until 16) {
        val u = hash01(i, 61) // 沿光柱进度
        val spread = (hash01(i, 62) - 0.5f) * 0.26f
        val driftX = sin(((phase + hash01(i, 63)) * 2f * PI).toDouble()).toFloat() * 8.dp.toPx()
        val driftY = sin(((phase * 0.5f + hash01(i, 64)) * 2f * PI).toDouble()).toFloat() * 6.dp.toPx()
        val cx = size.width * (0.82f - u * 0.62f + spread) + driftX
        val cy = size.height * (0.20f + u * 0.55f) + driftY
        val pulse = 0.45f + 0.55f * sin(((phase + hash01(i, 65)) * 2f * PI).toDouble()).toFloat().coerceAtLeast(0f)
        val radius = (1.3f + hash01(i, 66) * 1.6f).dp.toPx()
        drawCircle(
            color = moteColor.copy(alpha = baseAlpha * pulse),
            radius = radius,
            center = Offset(cx, cy),
        )
    }
}

private fun DrawScope.drawStageSprite(
    bitmap: ImageBitmap,
    spec: StageSpriteSpec,
    colorFilter: ColorFilter? = null,
) {
    val rect = computeStageSpriteRect(
        containerWidth = size.width,
        containerHeight = size.height,
        spriteWidth = bitmap.width.toFloat(),
        spriteHeight = bitmap.height.toFloat(),
        spec = spec,
    )
    if (rect == Rect.Zero) return
    drawImage(
        image = bitmap,
        dstOffset = IntOffset(rect.left.roundToInt(), rect.top.roundToInt()),
        dstSize = IntSize(max(1, rect.width.roundToInt()), max(1, rect.height.roundToInt())),
        colorFilter = colorFilter,
        blendMode = BlendMode.SrcOver,
    )
}
