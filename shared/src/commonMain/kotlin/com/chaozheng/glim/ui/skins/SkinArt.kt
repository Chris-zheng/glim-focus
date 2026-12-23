package com.chaozheng.glim.ui.skins

import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.cat_eyes_closed
import com.chaozheng.glim.shared.generated.resources.cat_form_1
import com.chaozheng.glim.shared.generated.resources.cat_form_1_focus
import com.chaozheng.glim.shared.generated.resources.cat_form_2
import com.chaozheng.glim.shared.generated.resources.cat_form_2_focus
import com.chaozheng.glim.shared.generated.resources.cat_form_3
import com.chaozheng.glim.shared.generated.resources.cat_form_3_focus
import com.chaozheng.glim.shared.generated.resources.cat_form_4
import com.chaozheng.glim.shared.generated.resources.cat_form_4_focus
import com.chaozheng.glim.shared.generated.resources.cat_transition_1
import com.chaozheng.glim.shared.generated.resources.cat_transition_2
import com.chaozheng.glim.shared.generated.resources.cat_transition_3
import com.chaozheng.glim.shared.generated.resources.form_cat
import com.chaozheng.glim.shared.generated.resources.form_celestial
import com.chaozheng.glim.shared.generated.resources.form_kitten
import com.chaozheng.glim.shared.generated.resources.form_sage
import com.chaozheng.glim.shared.generated.resources.skin_american_shorthair
import com.chaozheng.glim.shared.generated.resources.skin_american_shorthair_focus
import com.chaozheng.glim.shared.generated.resources.skin_angel
import com.chaozheng.glim.shared.generated.resources.skin_angel_focus
import com.chaozheng.glim.shared.generated.resources.skin_bookish
import com.chaozheng.glim.shared.generated.resources.skin_bookish_focus
import com.chaozheng.glim.shared.generated.resources.skin_chinchilla
import com.chaozheng.glim.shared.generated.resources.skin_chinchilla_focus
import com.chaozheng.glim.shared.generated.resources.skin_coffee_master
import com.chaozheng.glim.shared.generated.resources.skin_coffee_master_focus
import com.chaozheng.glim.shared.generated.resources.skin_deep_sea
import com.chaozheng.glim.shared.generated.resources.skin_deep_sea_focus
import com.chaozheng.glim.shared.generated.resources.skin_focus_buddy
import com.chaozheng.glim.shared.generated.resources.skin_focus_buddy_focus
import com.chaozheng.glim.shared.generated.resources.skin_geek
import com.chaozheng.glim.shared.generated.resources.skin_geek_focus
import com.chaozheng.glim.shared.generated.resources.skin_lightning
import com.chaozheng.glim.shared.generated.resources.skin_lightning_focus
import com.chaozheng.glim.shared.generated.resources.skin_master
import com.chaozheng.glim.shared.generated.resources.skin_master_focus
import com.chaozheng.glim.shared.generated.resources.skin_misty_night
import com.chaozheng.glim.shared.generated.resources.skin_misty_night_focus
import com.chaozheng.glim.shared.generated.resources.skin_morning_glory
import com.chaozheng.glim.shared.generated.resources.skin_morning_glory_focus
import com.chaozheng.glim.shared.generated.resources.skin_muse
import com.chaozheng.glim.shared.generated.resources.skin_muse_focus
import com.chaozheng.glim.shared.generated.resources.skin_orange
import com.chaozheng.glim.shared.generated.resources.skin_orange_focus
import com.chaozheng.glim.shared.generated.resources.skin_orange_playing
import com.chaozheng.glim.shared.generated.resources.skin_phoenix
import com.chaozheng.glim.shared.generated.resources.skin_phoenix_focus
import com.chaozheng.glim.shared.generated.resources.skin_rhythm
import com.chaozheng.glim.shared.generated.resources.skin_rhythm_focus
import com.chaozheng.glim.shared.generated.resources.skin_scholar
import com.chaozheng.glim.shared.generated.resources.skin_scholar_focus
import com.chaozheng.glim.shared.generated.resources.skin_time_keeper
import com.chaozheng.glim.shared.generated.resources.skin_time_keeper_focus
import com.chaozheng.glim.shared.generated.resources.skin_zen
import com.chaozheng.glim.shared.generated.resources.skin_zen_focus
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource

/**
 * 形态对应的缅因猫 artwork。
 * 形态 1（幼猫）未睁眼时显示闭眼小猫；首次专注完成后睁眼。
 * 形态 4 复用成猫图 + 增强光效。
 */
@OptIn(ExperimentalResourceApi::class)
fun formImageRes(form: Int): DrawableResource = when {
    form >= 4 -> Res.drawable.cat_form_4
    form == 3 -> Res.drawable.cat_form_3
    form == 2 -> Res.drawable.cat_form_2
    else -> Res.drawable.cat_form_1
}

/** 形态对应的专注态（-focus）artwork：专注页整幅背景 */
@OptIn(ExperimentalResourceApi::class)
fun formFocusImageRes(form: Int): DrawableResource = when {
    form >= 4 -> Res.drawable.cat_form_4_focus
    form == 3 -> Res.drawable.cat_form_3_focus
    form == 2 -> Res.drawable.cat_form_2_focus
    else -> Res.drawable.cat_form_1_focus
}

/** 皮肤 → 常态图（未接入素材的皮肤返回 null，回退形态图） */
@OptIn(ExperimentalResourceApi::class)
fun skinImageRes(skinId: String): DrawableResource? = when (skinId) {
    SkinIds.ORANGE -> Res.drawable.skin_orange
    SkinIds.AMERICAN_SHORTHAIR -> Res.drawable.skin_american_shorthair
    SkinIds.CHINCHILLA -> Res.drawable.skin_chinchilla
    SkinIds.COFFEE_MASTER -> Res.drawable.skin_coffee_master
    SkinIds.FOCUS_BUDDY -> Res.drawable.skin_focus_buddy
    SkinIds.MISTY_NIGHT -> Res.drawable.skin_misty_night
    SkinIds.MORNING_GLORY -> Res.drawable.skin_morning_glory
    SkinIds.RHYTHM -> Res.drawable.skin_rhythm
    SkinIds.SCHOLAR -> Res.drawable.skin_scholar
    SkinIds.MASTER -> Res.drawable.skin_master
    SkinIds.BOOKISH -> Res.drawable.skin_bookish
    SkinIds.GEEK -> Res.drawable.skin_geek
    SkinIds.MUSE -> Res.drawable.skin_muse
    SkinIds.ZEN -> Res.drawable.skin_zen
    SkinIds.DEEP_SEA -> Res.drawable.skin_deep_sea
    SkinIds.LIGHTNING -> Res.drawable.skin_lightning
    SkinIds.TIME_KEEPER -> Res.drawable.skin_time_keeper
    SkinIds.ANGEL -> Res.drawable.skin_angel
    SkinIds.PHOENIX -> Res.drawable.skin_phoenix
    else -> null
}

/** 皮肤 → 专注态图（未接入返回 null，回退形态专注态） */
@OptIn(ExperimentalResourceApi::class)
fun skinFocusImageRes(skinId: String): DrawableResource? = when (skinId) {
    SkinIds.ORANGE -> Res.drawable.skin_orange_focus
    SkinIds.AMERICAN_SHORTHAIR -> Res.drawable.skin_american_shorthair_focus
    SkinIds.CHINCHILLA -> Res.drawable.skin_chinchilla_focus
    SkinIds.COFFEE_MASTER -> Res.drawable.skin_coffee_master_focus
    SkinIds.FOCUS_BUDDY -> Res.drawable.skin_focus_buddy_focus
    SkinIds.MISTY_NIGHT -> Res.drawable.skin_misty_night_focus
    SkinIds.MORNING_GLORY -> Res.drawable.skin_morning_glory_focus
    SkinIds.RHYTHM -> Res.drawable.skin_rhythm_focus
    SkinIds.SCHOLAR -> Res.drawable.skin_scholar_focus
    SkinIds.MASTER -> Res.drawable.skin_master_focus
    SkinIds.BOOKISH -> Res.drawable.skin_bookish_focus
    SkinIds.GEEK -> Res.drawable.skin_geek_focus
    SkinIds.MUSE -> Res.drawable.skin_muse_focus
    SkinIds.ZEN -> Res.drawable.skin_zen_focus
    SkinIds.DEEP_SEA -> Res.drawable.skin_deep_sea_focus
    SkinIds.LIGHTNING -> Res.drawable.skin_lightning_focus
    SkinIds.TIME_KEEPER -> Res.drawable.skin_time_keeper_focus
    SkinIds.ANGEL -> Res.drawable.skin_angel_focus
    SkinIds.PHOENIX -> Res.drawable.skin_phoenix_focus
    else -> null
}

/**
 * 展示用形态/皮肤图：
 * 已换装（skinId 非默认形态）→ 皮肤常态图；否则按形态（幼猫未睁眼 → 闭眼小猫）。
 */
@OptIn(ExperimentalResourceApi::class)
fun catDisplayImageRes(form: Int, awakened: Boolean, skinId: String = SkinIds.MAINE_COON): DrawableResource =
    skinImageRes(skinId) ?: when {
        form == 1 && !awakened -> Res.drawable.cat_eyes_closed
        else -> formImageRes(form)
    }

/**
 * [catDisplayImageRes] 的孪生函数：同一只猫，返回它在 composeResources 下的相对路径。
 *
 * 为什么非得有两份：`DrawableResource` 取不到自己的文件名（`items` 是 internal API），
 * 而把图写进小组件共享容器只能走 `Res.readBytes(path)`。两边漂移了不会编译失败，
 * 只会让桌面上的猫和应用里的那只对不上 —— 所以配了门禁 `tools/check_skin_art.py`
 * 逐条比对下面这三组 when 块与上面三组。**改一边，记得改另一边。**
 */
fun catDisplayImagePath(form: Int, awakened: Boolean, skinId: String = SkinIds.MAINE_COON): String =
    "drawable/" + catDisplayImageName(form, awakened, skinId) + ".jpg"

/**
 * 桌面小组件用的猫图：**同一只猫，但裁到主体、底透明**。
 *
 * 为什么不直接用 [catDisplayImagePath] 的整版 JPG：那是一张 9:16 的水彩画，
 * 猫只占中间一条，四周是纸（`cat_form_3` 整图 1143×2048，主体只有 696×880）。
 * 小组件卡片近乎正方，整版图填进去必须裁掉大半 —— 裁掉的不只是纸，
 * 尾巴尖和前爪也一起没了，两端都是这个毛病（iOS `scaledToFill`、
 * Android `centerCrop`）。
 *
 * 分层图恰好就是「猫的包围盒」（`tools/build_layered_assets.py` 按 alpha 裁的），
 * 所以改读它 + 两端改成等比**装下**，猫就完整了，而且比原先还大一点。
 * 透明底落在卡片纸色上（iOS `Paper.bg` / Android `widget_background`，同为 #FAFAFA），
 * 与整版图的纸是同一个值，看不出接缝。
 *
 * 名字沿用 [catDisplayImageName]，所以它和应用内那只猫**不可能漂移** ——
 * `tools/check_skin_art.py` 守的就是那张名字表，并会逐条确认 `layer_*.png` 真的在。
 */
fun catWidgetImagePath(form: Int, awakened: Boolean, skinId: String = SkinIds.MAINE_COON): String =
    "drawable/layer_" + catDisplayImageName(form, awakened, skinId) + ".png"

private fun catDisplayImageName(form: Int, awakened: Boolean, skinId: String): String =
    skinImageName(skinId) ?: when {
        form == 1 && !awakened -> "cat_eyes_closed"
        else -> formImageName(form)
    }

private fun formImageName(form: Int): String = when {
    form >= 4 -> "cat_form_4"
    form == 3 -> "cat_form_3"
    form == 2 -> "cat_form_2"
    else -> "cat_form_1"
}

private fun skinImageName(skinId: String): String? = when (skinId) {
    SkinIds.ORANGE -> "skin_orange"
    SkinIds.AMERICAN_SHORTHAIR -> "skin_american_shorthair"
    SkinIds.CHINCHILLA -> "skin_chinchilla"
    SkinIds.COFFEE_MASTER -> "skin_coffee_master"
    SkinIds.FOCUS_BUDDY -> "skin_focus_buddy"
    SkinIds.MISTY_NIGHT -> "skin_misty_night"
    SkinIds.MORNING_GLORY -> "skin_morning_glory"
    SkinIds.RHYTHM -> "skin_rhythm"
    SkinIds.SCHOLAR -> "skin_scholar"
    SkinIds.MASTER -> "skin_master"
    SkinIds.BOOKISH -> "skin_bookish"
    SkinIds.GEEK -> "skin_geek"
    SkinIds.MUSE -> "skin_muse"
    SkinIds.ZEN -> "skin_zen"
    SkinIds.DEEP_SEA -> "skin_deep_sea"
    SkinIds.LIGHTNING -> "skin_lightning"
    SkinIds.TIME_KEEPER -> "skin_time_keeper"
    SkinIds.ANGEL -> "skin_angel"
    SkinIds.PHOENIX -> "skin_phoenix"
    else -> null
}

/** 展示用专注态图：已换装 → 皮肤 -focus 图（缺则常态图）；否则按形态 */
@OptIn(ExperimentalResourceApi::class)
fun catDisplayFocusImageRes(form: Int, awakened: Boolean, skinId: String = SkinIds.MAINE_COON): DrawableResource =
    (skinFocusImageRes(skinId) ?: skinImageRes(skinId)) ?: when {
        form == 1 && !awakened -> Res.drawable.cat_eyes_closed
        else -> formFocusImageRes(form)
    }

/** 进化过渡图（漫画跳出）：升级进入新形态时展示对应 transition 帧 */
@OptIn(ExperimentalResourceApi::class)
fun formTransitionImageRes(newForm: Int): DrawableResource = when (newForm) {
    4 -> Res.drawable.cat_transition_3
    3 -> Res.drawable.cat_transition_2
    else -> Res.drawable.cat_transition_1
}

/** 形态显示名 */
fun formNameRes(form: Int): StringResource = when (form) {
    4 -> Res.string.form_celestial
    3 -> Res.string.form_sage
    2 -> Res.string.form_cat
    else -> Res.string.form_kitten
}

/**
 * 猫咪立绘的宽高比（宽 / 高）。**任何要把立绘放进固定尺寸画框的地方都该用它算高。**
 *
 * 全部立绘是 1143×2048（0.558）与 756×1344（0.562）两种，取更窄的 0.558。
 *
 * 这是两个 bug 的墓碑。它们是同一道算术，犯在两个文件里：
 *
 * | 处 | 画框 | 比 | 后果 |
 * | :--- | :--- | ---: | :--- |
 * | 解锁弹窗 | 220×300dp | 0.733 | 铺满 220dp 宽后高 394dp，纵向裁 94dp，**顶部少 47dp** |
 * | 成就页图鉴卡 | 64×88dp | 0.727 | 铺满 64dp 宽后高 115dp，纵向裁 27dp，**顶部少 13dp（卡高的 15%）** |
 *
 * 两处都配 `ContentScale.Crop`，于是**每一款皮肤都被削掉了耳朵** ——
 * 而耳朵恰恰是猫辨识度最高的部位。错得不响：画面仍然完整、构图仍然"正常"，
 * 只是猫没有头顶，没人会把它读成渲染故障。
 *
 * 所以画框高度一律由这个常量推出，不要再手写第二个数字。
 */
const val SKIN_ART_ASPECT = 0.558f

/** 给定画框宽度，返回不裁切所需的高度 */
fun skinArtHeightFor(widthDp: Float): Float = widthDp / SKIN_ART_ASPECT
