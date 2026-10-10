package com.chaozheng.glim.domain.ambience

import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * 氛围包：买断版卖的是**环境**，不是猫。
 *
 * 这条线必须一直守住（见《v1.1 版本清单》「卖环境，不卖猫」）：
 * 氛围包只改房间里的天气与光，不改猫、不改进度、不改任何判定。
 * 所以这里只有"画什么"的参数，没有一个字段能影响专注会话的结算。
 *
 * 另一条红线是**降级必须安全**：未购买、id 认不出、prefs 被清空，
 * 一律落回 [AmbienceIds.NONE]（跟随昼夜的原有氛围），
 * 绝不能出现"因为没买而进不去专注"的情况 —— 判定见 [resolveAmbienceId]。
 */

object AmbienceIds {
    /** 不叠加任何天气：原有的昼夜氛围光（免费，且永远是兜底） */
    const val NONE = "none"
    const val RAIN = "rain"
    const val SNOW = "snow"
    const val FIREFLIES = "fireflies"
    const val FIREPLACE = "fireplace"
}

/** 粒子形态。渲染层按它分支（见 design/AmbiencePackLayer.kt） */
enum class AmbienceKind { NONE, RAIN, SNOW, FIREFLIES, FIREPLACE }

/**
 * @param tintHex 叠加在昼夜光之上的环境色；null = 完全跟随昼夜
 * @param density 粒子密度（0–1），渲染层据此换算条数
 */
data class AmbiencePack(
    val id: String,
    val kind: AmbienceKind,
    val isPro: Boolean,
    val tintHex: String?,
    val density: Float,
)

object AmbienceCatalog {
    val all: List<AmbiencePack> = listOf(
        AmbiencePack(AmbienceIds.NONE, AmbienceKind.NONE, isPro = false, tintHex = null, density = 0f),
        // 雨：冷蓝灰，密而细 —— 雨声是最常被当作专注白噪音的声音，视觉上也最"安静"
        AmbiencePack(AmbienceIds.RAIN, AmbienceKind.RAIN, isPro = true, tintHex = "#7E8CA6", density = 0.75f),
        // 雪：偏白的冷调，慢而稀 —— 落雪的速度本身就是一种"慢下来"的暗示
        AmbiencePack(AmbienceIds.SNOW, AmbienceKind.SNOW, isPro = true, tintHex = "#C9D6E4", density = 0.45f),
        // 萤火：暖绿，极稀 —— 唯一会"亮灭"的一包，给长会话一点变化但不抢注意
        AmbiencePack(AmbienceIds.FIREFLIES, AmbienceKind.FIREFLIES, isPro = true, tintHex = "#A8D08D", density = 0.3f),
        // 壁炉：暖橙，底部火光 + 上升的灰烬 —— 和夜景烛光同一家族，深色主题下最好看
        AmbiencePack(AmbienceIds.FIREPLACE, AmbienceKind.FIREPLACE, isPro = true, tintHex = "#E2A05A", density = 0.4f),
    )

    fun byId(id: String?): AmbiencePack? = all.firstOrNull { it.id == id }

    /** 兜底包：永远免费、永远存在 */
    val none: AmbiencePack = all.first { it.id == AmbienceIds.NONE }
}

/**
 * 当前该生效的氛围 id。纯函数，便于把下面四种降级路径都钉在测试里：
 * 未选过 / id 认不出 / 选的是 Pro 包但没买 / 正常命中。
 */
fun resolveAmbienceId(savedId: String?, isPro: Boolean): String {
    val pack = AmbienceCatalog.byId(savedId) ?: return AmbienceIds.NONE
    if (pack.isPro && !isPro) return AmbienceIds.NONE
    return pack.id
}

/** 这一包现在能不能选（锁着的包仍然要显示，只是不能选 —— 看得见才知道买了有什么） */
fun canSelectAmbience(pack: AmbiencePack, isPro: Boolean): Boolean = !pack.isPro || isPro

/** 选中状态的落盘。prefs 而非 DB：设备级偏好，可丢、不需要同步、不值得一次迁移窗口 */
object AmbienceStore {
    private const val KEY = "ambience_pack_v1"

    /** 存的原始 id（可能是没买的包：用户买回来后不该丢掉之前的选择） */
    fun savedId(): String? = prefsGetString(KEY)

    /** 实际生效的 id（已过降级判定） */
    fun activeId(isPro: Boolean = Entitlements.isPro()): String = resolveAmbienceId(savedId(), isPro)

    /** 实际生效的包 */
    fun activePack(isPro: Boolean = Entitlements.isPro()): AmbiencePack =
        AmbienceCatalog.byId(activeId(isPro)) ?: AmbienceCatalog.none

    fun select(id: String) = prefsSetString(KEY, id)
}
