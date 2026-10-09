package com.chaozheng.glim.domain.card

import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * 拍立得日记卡的版式。
 *
 * **基础版式永远免费**，这是产品里一条写死的红线（见《v1.1 版本清单》）：
 * 分享卡是这个 app 唯一的零成本获客回路，把它锁起来等于把自己的获客关掉。
 * Pro 卖的是**另外几种版式**与**去掉落款印章**，不是"能不能分享"。
 *
 * 和氛围包一样，所有降级路径都落回 [CardStyleIds.CLASSIC]：
 * 没买、id 认不出、prefs 被清空 —— 都还能照常出图。
 */

object CardStyleIds {
    /** 经典拍立得：暖白相纸 + 墨字（免费，且永远是兜底） */
    const val CLASSIC = "classic"
    const val NIGHT = "night"
    const val KRAFT = "kraft"
    const val FILM = "film"
}

/**
 * @param paperHex 相纸（边框）颜色
 * @param inkHex 主句颜色
 * @param subInkHex 小字颜色
 * @param sprockets 是否画胶片齿孔（film 版式专用）
 */
data class CardStyle(
    val id: String,
    val isPro: Boolean,
    val paperHex: String,
    val inkHex: String,
    val subInkHex: String,
    val sprockets: Boolean = false,
)

object CardStyleCatalog {
    val all: List<CardStyle> = listOf(
        CardStyle(CardStyleIds.CLASSIC, isPro = false, paperHex = "#F7F1E8", inkHex = "#3A3630", subInkHex = "#6E6659"),
        // 夜灯：深墨相纸 + 奶油字，和夜景皮肤/烛光氛围同一家族
        CardStyle(CardStyleIds.NIGHT, isPro = true, paperHex = "#24222B", inkHex = "#FFF6E9", subInkHex = "#C3C8D2"),
        // 牛皮纸：手账风，最适合配手写体那句日记
        CardStyle(CardStyleIds.KRAFT, isPro = true, paperHex = "#C8A87C", inkHex = "#3A2E20", subInkHex = "#5E4C38"),
        // 胶片：深灰相纸 + 两侧齿孔
        CardStyle(CardStyleIds.FILM, isPro = true, paperHex = "#1B1B1D", inkHex = "#F2EDE4", subInkHex = "#9B968C", sprockets = true),
    )

    fun byId(id: String?): CardStyle? = all.firstOrNull { it.id == id }

    /** 兜底版式：永远免费、永远存在 */
    val classic: CardStyle = all.first { it.id == CardStyleIds.CLASSIC }
}

/** 实际生效的版式 id。四条降级路径：没选过 / 认不出 / 没买 / 正常命中 */
fun resolveCardStyleId(savedId: String?, isPro: Boolean): String {
    val style = CardStyleCatalog.byId(savedId) ?: return CardStyleIds.CLASSIC
    if (style.isPro && !isPro) return CardStyleIds.CLASSIC
    return style.id
}

/** 这一版式现在能不能选 */
fun canSelectCardStyle(style: CardStyle, isPro: Boolean): Boolean = !style.isPro || isPro

/**
 * 卡片右下角要不要盖「Glim」落款印章。
 *
 * 未购买时**强制盖**——这是免费版式的代价，也是获客回路本身（别人看到才知道这是什么）。
 * 购买后默认仍然盖（用户多半愿意署名），但可以关掉，这正是"Pro 版式与无印章"里的那半句。
 */
fun showStamp(isPro: Boolean, wantStamp: Boolean): Boolean = !isPro || wantStamp

/** 版式与印章偏好的落盘 */
object CardStyleStore {
    private const val KEY_STYLE = "card_style_v1"
    private const val KEY_STAMP = "card_stamp_v1"

    fun savedId(): String? = prefsGetString(KEY_STYLE)

    fun activeId(isPro: Boolean = Entitlements.isPro()): String = resolveCardStyleId(savedId(), isPro)

    fun activeStyle(isPro: Boolean = Entitlements.isPro()): CardStyle =
        CardStyleCatalog.byId(activeId(isPro)) ?: CardStyleCatalog.classic

    fun select(id: String) = prefsSetString(KEY_STYLE, id)

    /** 用户是否想要印章（默认 true；未购买时这个值不起作用） */
    fun wantStamp(): Boolean = prefsGetString(KEY_STAMP) != "0"

    fun setWantStamp(want: Boolean) = prefsSetString(KEY_STAMP, if (want) "1" else "0")

    fun stampVisible(isPro: Boolean = Entitlements.isPro()): Boolean = showStamp(isPro, wantStamp())
}
