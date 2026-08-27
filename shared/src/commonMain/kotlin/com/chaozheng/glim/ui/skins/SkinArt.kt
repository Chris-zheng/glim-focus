package com.chaozheng.glim.ui.skins

import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.cat_eyes_closed
import com.chaozheng.glim.shared.generated.resources.cat_form_1
import com.chaozheng.glim.shared.generated.resources.cat_form_1_focus
import com.chaozheng.glim.shared.generated.resources.cat_form_2
import com.chaozheng.glim.shared.generated.resources.cat_form_2_focus
import com.chaozheng.glim.shared.generated.resources.cat_form_3
import com.chaozheng.glim.shared.generated.resources.cat_form_3_focus
import com.chaozheng.glim.shared.generated.resources.cat_transition_1
import com.chaozheng.glim.shared.generated.resources.cat_transition_2
import com.chaozheng.glim.shared.generated.resources.cat_transition_3
import com.chaozheng.glim.shared.generated.resources.form_cat
import com.chaozheng.glim.shared.generated.resources.form_celestial
import com.chaozheng.glim.shared.generated.resources.form_kitten
import com.chaozheng.glim.shared.generated.resources.form_sage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource

/**
 * 形态对应的缅因猫 artwork。
 * 形态 1（幼猫）未睁眼时显示闭眼小猫；首次专注完成后睁眼。
 * 形态 4 复用成猫图 + 增强光效。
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

/** 展示用形态图：幼猫未睁眼 → 闭眼小猫，否则按形态 */
@OptIn(ExperimentalResourceApi::class)
fun catDisplayImageRes(form: Int, awakened: Boolean): DrawableResource = when {
    form == 1 && !awakened -> Res.drawable.cat_eyes_closed
    else -> formImageRes(form)
}

/** 展示用专注态图：幼猫未睁眼 → 闭眼小猫，否则按形态 -focus */
@OptIn(ExperimentalResourceApi::class)
fun catDisplayFocusImageRes(form: Int, awakened: Boolean): DrawableResource = when {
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
