package com.chaozheng.glim.domain.room

import com.chaozheng.glim.domain.ambience.AmbienceKind
import com.chaozheng.glim.domain.ambience.AmbiencePack
import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * 房间主题与模块化配饰目录（严格遵守「卖环境，不卖猫」总则）。
 *
 * - 免费默认：**暖阳窗边书房**（+「纯纸手账」极简开关，零风险兼容原版 UI v3）
 * - Glim+ 买断：**雨天窗台 / 雪夜阁楼 / 夏夜萤火庭院 / 壁炉木屋**（支持免费试看预览，不买也能正常专注）
 * - 偏好全部落盘 `PlatformPrefs`，不触发 Room 数据库迁移，安全降级永不阻塞主流程。
 */
object RoomIds {
    /** 极简纯纸手账模式（沿用旧版 UI v3 白底水彩正片叠底风格） */
    const val PURE_PAPER = "pure_paper"

    /** 默认免费房间：暖阳窗边书房（窗玻璃镂空，支持昼夜与窗外天气） */
    const val SUNLIT_STUDY = "sunlit_study"

    /** Glim+ 房间：雨天窗台（青灰柔光 + 窗外细雨 + 窗玻璃水痕） */
    const val RAINY_WINDOW = "rainy_window"

    /** Glim+ 房间：雪夜阁楼（清冷冬窗 + 窗外慢雪 + 室内暖灯对比） */
    const val SNOWY_ATTIC = "snowy_attic"

    /** Glim+ 房间：夏夜萤火庭院（柔和夏夜光 + 前景萤火微光） */
    const val FIREFLY_COURTYARD = "firefly_courtyard"

    /** Glim+ 房间：壁炉暖冬木屋（暖橙摇曳炉火 + 上升微光灰烬） */
    const val FIREPLACE_CABIN = "fireplace_cabin"
}

/** 房间级光照与窗外天色规格，让同一只透明猫自然“染上”当前房间的色温与氛围。 */
data class RoomLightingSpec(
    /** 窗外天色（L0，日间上→下） */
    val skyDayTopHex: Long,
    val skyDayBottomHex: Long,
    /** 窗外天色（L0，夜间上→下） */
    val skyNightTopHex: Long,
    val skyNightBottomHex: Long,
    /** 室内空气色罩（极轻柔，用来区分不同房间的季节与天气光色） */
    val roomTintDayHex: Long,
    val roomTintDayAlpha: Float,
    val roomTintNightHex: Long,
    val roomTintNightAlpha: Float,
    /** 猫咪主体色温同步乘子（RGB，日间） */
    val catDayR: Float = 1f,
    val catDayG: Float = 1f,
    val catDayB: Float = 1f,
    /** 猫咪主体色温同步乘子（RGB，夜间） */
    val catNightR: Float = 0.84f,
    val catNightG: Float = 0.85f,
    val catNightB: Float = 0.93f,
    /** 室内斜射光柱颜色（日/夜） */
    val beamDayHex: Long = 0x24FFF2CC,
    val beamNightHex: Long = 0x1EC8D8FF,
)

data class RoomSpec(
    val id: String,
    val isPro: Boolean,
    val isPurePaper: Boolean = false,
    /** true = 开放式庭院/廊台（萤火/花瓣飘进猫咪身边 L4）；false = 室内房（雨雪留在窗外 L0） */
    val isOutdoor: Boolean = false,
    /** 选择此房间时默认联动的窗外/室内天气形态 */
    val defaultWeather: AmbienceKind = AmbienceKind.NONE,
    /** 是否展示窗内暖阳浮尘（晴天微尘） */
    val hasSunMotes: Boolean = false,
    val lighting: RoomLightingSpec,
)

object RoomCatalog {
    val all: List<RoomSpec> = listOf(
        RoomSpec(
            id = RoomIds.SUNLIT_STUDY,
            isPro = false,
            isOutdoor = false,
            defaultWeather = AmbienceKind.NONE,
            hasSunMotes = true,
            lighting = RoomLightingSpec(
                skyDayTopHex = 0xFFBBD6EA,
                skyDayBottomHex = 0xFFF5EBD8,
                skyNightTopHex = 0xFF151E34,
                skyNightBottomHex = 0xFF283654,
                roomTintDayHex = 0xFFFFF4DC,
                roomTintDayAlpha = 0.04f,
                roomTintNightHex = 0xFF1A2236,
                roomTintNightAlpha = 0.06f,
                catDayR = 1.00f, catDayG = 0.99f, catDayB = 0.97f,
                catNightR = 0.84f, catNightG = 0.85f, catNightB = 0.93f,
            ),
        ),
        RoomSpec(
            id = RoomIds.PURE_PAPER,
            isPro = false,
            isPurePaper = true,
            lighting = RoomLightingSpec(
                skyDayTopHex = 0xFFF2EADF,
                skyDayBottomHex = 0xFFF2EADF,
                skyNightTopHex = 0xFF171A23,
                skyNightBottomHex = 0xFF171A23,
                roomTintDayHex = 0x00000000,
                roomTintDayAlpha = 0f,
                roomTintNightHex = 0x00000000,
                roomTintNightAlpha = 0f,
            ),
        ),
        RoomSpec(
            id = RoomIds.RAINY_WINDOW,
            isPro = true,
            isOutdoor = false,
            defaultWeather = AmbienceKind.RAIN,
            lighting = RoomLightingSpec(
                skyDayTopHex = 0xFF7D8FA4,
                skyDayBottomHex = 0xFFB4C0CC,
                skyNightTopHex = 0xFF131A26,
                skyNightBottomHex = 0xFF222E40,
                roomTintDayHex = 0xFF6B7F99,
                roomTintDayAlpha = 0.14f,
                roomTintNightHex = 0xFF1B283C,
                roomTintNightAlpha = 0.20f,
                catDayR = 0.95f, catDayG = 0.97f, catDayB = 1.01f,
                catNightR = 0.80f, catNightG = 0.84f, catNightB = 0.94f,
                beamDayHex = 0x1CCAD8E8,
                beamNightHex = 0x1A9CB4D4,
            ),
        ),
        RoomSpec(
            id = RoomIds.SNOWY_ATTIC,
            isPro = true,
            isOutdoor = false,
            defaultWeather = AmbienceKind.SNOW,
            lighting = RoomLightingSpec(
                skyDayTopHex = 0xFFAEC0D4,
                skyDayBottomHex = 0xFFE6EEF6,
                skyNightTopHex = 0xFF162033,
                skyNightBottomHex = 0xFF2A3A54,
                roomTintDayHex = 0xFFC5D8EC,
                roomTintDayAlpha = 0.12f,
                roomTintNightHex = 0xFF1C2840,
                roomTintNightAlpha = 0.18f,
                catDayR = 0.97f, catDayG = 0.99f, catDayB = 1.02f,
                catNightR = 0.84f, catNightG = 0.88f, catNightB = 0.96f,
                beamDayHex = 0x22E8F2FF,
                beamNightHex = 0x20D0E2FF,
            ),
        ),
        RoomSpec(
            id = RoomIds.FIREFLY_COURTYARD,
            isPro = true,
            isOutdoor = true,
            defaultWeather = AmbienceKind.FIREFLIES,
            lighting = RoomLightingSpec(
                skyDayTopHex = 0xFF9AC2B0,
                skyDayBottomHex = 0xFFE8EED8,
                skyNightTopHex = 0xFF112224,
                skyNightBottomHex = 0xFF213A38,
                roomTintDayHex = 0xFF8CB496,
                roomTintDayAlpha = 0.10f,
                roomTintNightHex = 0xFF16322E,
                roomTintNightAlpha = 0.22f,
                catDayR = 0.98f, catDayG = 1.01f, catDayB = 0.96f,
                catNightR = 0.82f, catNightG = 0.90f, catNightB = 0.86f,
                beamDayHex = 0x20E5F5C8,
                beamNightHex = 0x1EBADAA0,
            ),
        ),
        RoomSpec(
            id = RoomIds.FIREPLACE_CABIN,
            isPro = true,
            isOutdoor = false,
            defaultWeather = AmbienceKind.FIREPLACE,
            lighting = RoomLightingSpec(
                skyDayTopHex = 0xFFD0A682,
                skyDayBottomHex = 0xFFF2DEC2,
                skyNightTopHex = 0xFF1F1618,
                skyNightBottomHex = 0xFF36221C,
                roomTintDayHex = 0xFFE09E5A,
                roomTintDayAlpha = 0.12f,
                roomTintNightHex = 0xFF5A2C12,
                roomTintNightAlpha = 0.22f,
                catDayR = 1.03f, catDayG = 0.98f, catDayB = 0.92f,
                catNightR = 0.94f, catNightG = 0.84f, catNightB = 0.76f,
                beamDayHex = 0x26FFCF8C,
                beamNightHex = 0x28FFB066,
            ),
        ),
    )

    val defaultRoom: RoomSpec = all.first { it.id == RoomIds.SUNLIT_STUDY }

    fun byId(id: String?): RoomSpec? = all.firstOrNull { it.id == id }
}

/** 房间配饰槽选项 ID */
object RoomPropIds {
    const val NONE = "none"
    const val WALL_HANGING_PLANT = "wall_hanging_plant"
    const val CORNER_PLANT_LAMP = "corner_plant_lamp"
    const val FLOOR_FLAT_RUG = "floor_flat_rug"
    const val FLOOR_CUSHION_CREAM = "floor_cushion_cream"
    const val TRACE_BOOK_TEA = "trace_book_tea"
}

/** 用户当前保存的房间装饰槽位选择。 */
data class RoomDecorConfig(
    val wallPropId: String = RoomPropIds.WALL_HANGING_PLANT,
    val cornerPropId: String = RoomPropIds.CORNER_PLANT_LAMP,
    val floorPropId: String = RoomPropIds.FLOOR_FLAT_RUG,
    val showTraceProp: Boolean = true,
)

/** 纯函数：根据购买状态安全解析当前生效房间 ID。 */
fun resolveRoomId(savedId: String?, isPro: Boolean): String {
    val spec = RoomCatalog.byId(savedId) ?: return RoomIds.SUNLIT_STUDY
    if (spec.isPro && !isPro) return RoomIds.SUNLIT_STUDY
    return spec.id
}

fun canSelectRoom(room: RoomSpec, isPro: Boolean): Boolean = !room.isPro || isPro

/**
 * 纯函数：计算当前房间实际生效的天气特效。
 * 若用户显式选择了某个非 NONE 氛围包（天气混搭），优先使用它；否则跟随当前房间的默认天气。
 */
fun resolveEffectiveWeather(room: RoomSpec, activeAmbience: AmbiencePack): AmbienceKind {
    if (room.isPurePaper) return activeAmbience.kind
    return if (activeAmbience.kind != AmbienceKind.NONE) activeAmbience.kind else room.defaultWeather
}

object RoomStore {
    private const val KEY_ROOM = "room_theme_v1"
    private const val KEY_WALL = "room_prop_wall_v1"
    private const val KEY_CORNER = "room_prop_corner_v1"
    private const val KEY_FLOOR = "room_prop_floor_v1"
    private const val KEY_TRACE = "room_prop_trace_v1"

    fun savedRoomId(): String? = prefsGetString(KEY_ROOM)

    fun activeRoomId(isPro: Boolean = Entitlements.isPro()): String = resolveRoomId(savedRoomId(), isPro)

    fun activeRoom(isPro: Boolean = Entitlements.isPro()): RoomSpec =
        RoomCatalog.byId(activeRoomId(isPro)) ?: RoomCatalog.defaultRoom

    fun selectRoom(id: String) = prefsSetString(KEY_ROOM, id)

    fun decorConfig(isPro: Boolean = Entitlements.isPro()): RoomDecorConfig {
        val rawFloor = prefsGetString(KEY_FLOOR) ?: RoomPropIds.FLOOR_FLAT_RUG
        val effectiveFloor = if (rawFloor == RoomPropIds.FLOOR_CUSHION_CREAM && !isPro) {
            RoomPropIds.FLOOR_FLAT_RUG
        } else {
            rawFloor
        }
        return RoomDecorConfig(
            wallPropId = prefsGetString(KEY_WALL) ?: RoomPropIds.WALL_HANGING_PLANT,
            cornerPropId = prefsGetString(KEY_CORNER) ?: RoomPropIds.CORNER_PLANT_LAMP,
            floorPropId = effectiveFloor,
            showTraceProp = prefsGetString(KEY_TRACE) != "0",
        )
    }

    fun setWallProp(id: String) = prefsSetString(KEY_WALL, id)
    fun setCornerProp(id: String) = prefsSetString(KEY_CORNER, id)
    fun setFloorProp(id: String) = prefsSetString(KEY_FLOOR, id)
    fun setShowTraceProp(show: Boolean) = prefsSetString(KEY_TRACE, if (show) "1" else "0")
}
