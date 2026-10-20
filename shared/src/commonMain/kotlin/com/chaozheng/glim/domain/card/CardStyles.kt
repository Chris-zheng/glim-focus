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
 * @param paperHex 卡片（台纸）颜色
 * @param printHex **照片自己的相纸色**。白底 artwork 要先落在它上面再叠底 ——
 *   深色台纸直接叠底会把整张图压成黑块（见 `design/Paper.kt` 的说明）。
 *   浅色版式下它≈台纸色，于是照片与卡片之间没有缝；深色版式下它像一张贴上去的相片。
 * @param inkHex 主句颜色
 * @param subInkHex 小字颜色
 * @param tapeAHex 左上角和纸胶带
 * @param tapeBHex 右上角和纸胶带；为 null 表示这一版式不贴胶带（胶片版用齿孔，不再加胶带：
 *   每张卡最多两件装饰，否则就"花"了）
 * @param sprockets 是否画胶片齿孔（film 版式专用）
 */
data class CardStyle(
    val id: String,
    val isPro: Boolean,
    val paperHex: String,
    val printHex: String,
    val inkHex: String,
    val subInkHex: String,
    val tapeAHex: String? = null,
    val tapeBHex: String? = null,
    val sprockets: Boolean = false,
)

object CardStyleCatalog {
    val all: List<CardStyle> = listOf(
        // 经典：台纸与相纸几乎同色 —— 照片像直接显影在这页纸上，没有缝
        CardStyle(
            CardStyleIds.CLASSIC, isPro = false,
            paperHex = "#F7F1E8", printHex = "#FBF7F0",
            inkHex = "#3A3630", subInkHex = "#6E6659",
            tapeAHex = "#F0CEAA", tapeBHex = "#C6D8D6",
        ),
        // 夜灯：深墨台纸 + 奶油相纸，和夜景皮肤/烛光氛围同一家族
        CardStyle(
            CardStyleIds.NIGHT, isPro = true,
            paperHex = "#24222B", printHex = "#EFE7DA",
            inkHex = "#FFF6E9", subInkHex = "#C3C8D2",
            tapeAHex = "#46506B", tapeBHex = "#7E6A86",
        ),
        // 牛皮纸：手账风，最适合配手写体那句日记
        CardStyle(
            CardStyleIds.KRAFT, isPro = true,
            paperHex = "#C8A87C", printHex = "#F6EFE2",
            inkHex = "#3A2E20", subInkHex = "#5E4C38",
            tapeAHex = "#E8D9BF", tapeBHex = "#9FB3A8",
        ),
        // 胶片：深灰台纸 + 两侧齿孔。齿孔已经是一件装饰，就不再贴胶带
        CardStyle(
            CardStyleIds.FILM, isPro = true,
            paperHex = "#1B1B1D", printHex = "#EDEAE3",
            inkHex = "#F2EDE4", subInkHex = "#9B968C",
            tapeAHex = null, tapeBHex = null, sprockets = true,
        ),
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
