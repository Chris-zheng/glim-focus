package com.chaozheng.glim.ui.skins

import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.cat_form_1
import com.chaozheng.glim.shared.generated.resources.cat_form_2
import com.chaozheng.glim.shared.generated.resources.cat_form_3
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * 形态对应的缅因猫 artwork（幼猫→成猫→灵猫→天界神猫复用成猫图 + 增强光效）。
 * 首页 / 专注设置页共用。
 */
@OptIn(ExperimentalResourceApi::class)
fun formImageRes(form: Int): DrawableResource = when (form) {
    3 -> Res.drawable.cat_form_3
    2 -> Res.drawable.cat_form_2
    else -> Res.drawable.cat_form_1
}
