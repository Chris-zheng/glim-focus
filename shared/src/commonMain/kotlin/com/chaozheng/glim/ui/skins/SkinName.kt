package com.chaozheng.glim.ui.skins

import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.skin_american_shorthair
import com.chaozheng.glim.shared.generated.resources.skin_chinchilla
import com.chaozheng.glim.shared.generated.resources.skin_maine_coon
import com.chaozheng.glim.shared.generated.resources.skin_orange
import org.jetbrains.compose.resources.StringResource

/** 皮肤显示名（稀有/传说/超传说命名随图鉴 UI 在 Phase 2 接入） */
fun skinNameRes(skinId: String): StringResource = when (skinId) {
    SkinIds.MAINE_COON -> Res.string.skin_maine_coon
    SkinIds.ORANGE -> Res.string.skin_orange
    SkinIds.AMERICAN_SHORTHAIR -> Res.string.skin_american_shorthair
    SkinIds.CHINCHILLA -> Res.string.skin_chinchilla
    else -> Res.string.skin_maine_coon
}
