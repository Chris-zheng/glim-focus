package com.chaozheng.glim.ui.skins

import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.skin_american_shorthair
import com.chaozheng.glim.shared.generated.resources.skin_angel
import com.chaozheng.glim.shared.generated.resources.skin_bookish
import com.chaozheng.glim.shared.generated.resources.skin_chinchilla
import com.chaozheng.glim.shared.generated.resources.skin_coffee_master
import com.chaozheng.glim.shared.generated.resources.skin_deep_sea
import com.chaozheng.glim.shared.generated.resources.skin_focus_buddy
import com.chaozheng.glim.shared.generated.resources.skin_geek
import com.chaozheng.glim.shared.generated.resources.skin_lightning
import com.chaozheng.glim.shared.generated.resources.skin_maine_coon
import com.chaozheng.glim.shared.generated.resources.skin_master
import com.chaozheng.glim.shared.generated.resources.skin_misty_night
import com.chaozheng.glim.shared.generated.resources.skin_morning_glory
import com.chaozheng.glim.shared.generated.resources.skin_muse
import com.chaozheng.glim.shared.generated.resources.skin_orange
import com.chaozheng.glim.shared.generated.resources.skin_phoenix
import com.chaozheng.glim.shared.generated.resources.skin_rhythm
import com.chaozheng.glim.shared.generated.resources.skin_scholar
import com.chaozheng.glim.shared.generated.resources.skin_time_keeper
import com.chaozheng.glim.shared.generated.resources.skin_zen
import org.jetbrains.compose.resources.StringResource

/** 皮肤显示名（全部 20 款） */
fun skinNameRes(skinId: String): StringResource = when (skinId) {
    SkinIds.MAINE_COON -> Res.string.skin_maine_coon
    SkinIds.ORANGE -> Res.string.skin_orange
    SkinIds.AMERICAN_SHORTHAIR -> Res.string.skin_american_shorthair
    SkinIds.CHINCHILLA -> Res.string.skin_chinchilla
    SkinIds.COFFEE_MASTER -> Res.string.skin_coffee_master
    SkinIds.FOCUS_BUDDY -> Res.string.skin_focus_buddy
    SkinIds.MISTY_NIGHT -> Res.string.skin_misty_night
    SkinIds.MORNING_GLORY -> Res.string.skin_morning_glory
    SkinIds.RHYTHM -> Res.string.skin_rhythm
    SkinIds.SCHOLAR -> Res.string.skin_scholar
    SkinIds.MASTER -> Res.string.skin_master
    SkinIds.BOOKISH -> Res.string.skin_bookish
    SkinIds.GEEK -> Res.string.skin_geek
    SkinIds.MUSE -> Res.string.skin_muse
    SkinIds.ZEN -> Res.string.skin_zen
    SkinIds.DEEP_SEA -> Res.string.skin_deep_sea
    SkinIds.LIGHTNING -> Res.string.skin_lightning
    SkinIds.TIME_KEEPER -> Res.string.skin_time_keeper
    SkinIds.ANGEL -> Res.string.skin_angel
    SkinIds.PHOENIX -> Res.string.skin_phoenix
    else -> Res.string.skin_maine_coon
}
