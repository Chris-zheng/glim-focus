package com.chaozheng.glim.ui.skins

import com.chaozheng.glim.model.SkinSpec
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.unlock_cond_100h
import com.chaozheng.glim.shared.generated.resources.unlock_cond_10h
import com.chaozheng.glim.shared.generated.resources.unlock_cond_30h
import com.chaozheng.glim.shared.generated.resources.unlock_cond_35h_7d
import com.chaozheng.glim.shared.generated.resources.unlock_cond_3h
import com.chaozheng.glim.shared.generated.resources.unlock_cond_deep_work_20
import com.chaozheng.glim.shared.generated.resources.unlock_cond_default
import com.chaozheng.glim.shared.generated.resources.unlock_cond_morning_15d
import com.chaozheng.glim.shared.generated.resources.unlock_cond_night_20h
import com.chaozheng.glim.shared.generated.resources.unlock_cond_200h
import com.chaozheng.glim.shared.generated.resources.unlock_cond_collection
import com.chaozheng.glim.shared.generated.resources.unlock_cond_sessions_50
import com.chaozheng.glim.shared.generated.resources.unlock_cond_active_30d
import com.chaozheng.glim.shared.generated.resources.unlock_cond_active_7d
import com.chaozheng.glim.shared.generated.resources.unlock_cond_coding_15
import com.chaozheng.glim.shared.generated.resources.unlock_cond_creative_15
import com.chaozheng.glim.shared.generated.resources.unlock_cond_deep_work_30
import com.chaozheng.glim.shared.generated.resources.unlock_cond_meditation_15
import com.chaozheng.glim.shared.generated.resources.unlock_cond_reading_15
import com.chaozheng.glim.shared.generated.resources.unlock_cond_study_15
import org.jetbrains.compose.resources.StringResource

/**
 * 皮肤解锁条件文案。
 *
 * 此前未解锁的皮肤只有一个剪影加一条没有刻度的进度条 —— 用户既不知道那是什么，
 * 也不知道要做什么才能拿到，进度条等于在说「你还差一点点，但我不告诉你差什么」。
 *
 * 条件文案按 [SkinSpec.unlockKey] 取，与 FocusSessionManager 的解锁判定同源：
 * 那边加了新皮肤而这里忘了配文案时，[forKey] 会返回 null，
 * 成就页退回旧的「进行中…」而不是显示一个错的条件。
 */
fun unlockConditionRes(spec: SkinSpec): StringResource? = forKey(spec.unlockKey)

private fun forKey(key: String): StringResource? = when (key) {
    "unlock_default" -> Res.string.unlock_cond_default
    "unlock_3h" -> Res.string.unlock_cond_3h
    "unlock_10h" -> Res.string.unlock_cond_10h
    "unlock_30h" -> Res.string.unlock_cond_30h
    "unlock_100h" -> Res.string.unlock_cond_100h
    "unlock_deep_work_20" -> Res.string.unlock_cond_deep_work_20
    "unlock_sessions_50" -> Res.string.unlock_cond_sessions_50
    "unlock_night_20h" -> Res.string.unlock_cond_night_20h
    "unlock_morning_15d" -> Res.string.unlock_cond_morning_15d
    "unlock_active_7d" -> Res.string.unlock_cond_active_7d
    "unlock_active_30d" -> Res.string.unlock_cond_active_30d
    "unlock_study_15" -> Res.string.unlock_cond_study_15
    "unlock_deep_work_30" -> Res.string.unlock_cond_deep_work_30
    "unlock_reading_15" -> Res.string.unlock_cond_reading_15
    "unlock_coding_15" -> Res.string.unlock_cond_coding_15
    "unlock_creative_15" -> Res.string.unlock_cond_creative_15
    "unlock_meditation_15" -> Res.string.unlock_cond_meditation_15
    "unlock_35h_7d" -> Res.string.unlock_cond_35h_7d
    "unlock_200h" -> Res.string.unlock_cond_200h
    "unlock_collection" -> Res.string.unlock_cond_collection
    else -> null
}
