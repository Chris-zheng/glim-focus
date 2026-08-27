package com.chaozheng.glim.ui.skins

import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.cat_form_1
import com.chaozheng.glim.shared.generated.resources.cat_form_1_focus
import com.chaozheng.glim.shared.generated.resources.cat_form_2
import com.chaozheng.glim.shared.generated.resources.cat_form_2_focus
import com.chaozheng.glim.shared.generated.resources.cat_form_3
import com.chaozheng.glim.shared.generated.resources.cat_form_3_focus
import com.chaozheng.glim.shared.generated.resources.form_cat
import com.chaozheng.glim.shared.generated.resources.form_celestial
import com.chaozheng.glim.shared.generated.resources.form_kitten
import com.chaozheng.glim.shared.generated.resources.form_sage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource

/**
 * 形态对应的缅因猫 artwork（幼猫→成猫→灵猫→天界神猫复用成猫图 + 增强光效）。
 * 首页 / 专注设置页 / 结算仪式页共用。
 */
@OptIn(ExperimentalResourceApi::class)
fun formImageRes(form: Int): DrawableResource = when (form) {
    3 -> Res.drawable.cat_form_3
    2 -> Res.drawable.cat_form_2
    else -> Res.drawable.cat_form_1
}

/** 形态对应的专注态（-focus）artwork：专注页整幅背景 */
@OptIn(ExperimentalResourceApi::class)
fun formFocusImageRes(form: Int): DrawableResource = when (form) {
    3 -> Res.drawable.cat_form_3_focus
    2 -> Res.drawable.cat_form_2_focus
    else -> Res.drawable.cat_form_1_focus
}

/** 形态显示名 */
fun formNameRes(form: Int): StringResource = when (form) {
    4 -> Res.string.form_celestial
    3 -> Res.string.form_sage
    2 -> Res.string.form_cat
    else -> Res.string.form_kitten
}
