package com.chaozheng.glim.ui.focus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.domain.focus.defaultPlannedSeconds
import com.chaozheng.glim.util.prefsGetString

/** 上次用的计划时长；首页一键开始会跳过设置页，所以它必须持久化。 */
internal const val KEY_LAST_PLANNED_SECONDS = "last_planned_seconds"

/**
 * 「现在开始专注会用多少时长」—— 首页主按钮与专注设置页**共用**的解析。
 *
 * 为什么要做成一个挂件、而不是两处各写一遍：这个答案得分两步拿。
 * `last_planned_seconds` 这个 prefs 键是 1.1 才加的，老用户升级后一律读到 null，
 * 这时候必须回头问库里的最后一条会话（规则在 [defaultPlannedSeconds]），而问库是
 * suspend 的，给不出同步答案。两处各写一遍，迟早有一处忘了问库 ——
 * 那时首页按钮上印着「5 分钟」，点进去表却从 25:00 开始走，
 * 而按钮本来就是为了让用户**事先看见这个数字**才加的。
 *
 * @param prefillSeconds D2「和上次一样」带来的预填；首页没有预填，传 null
 * @return null = 还没解析完（只在 prefs 为空、正在问库的那一小会儿）。
 *   调用方自己决定这一会儿怎么办：首页按钮先不印数字，设置页先不许自动开表。
 */
@Composable
internal fun rememberPlannedSeconds(
    focusRepository: FocusRepository,
    firstRun: Boolean,
    prefillSeconds: Long? = null,
): Long? {
    val prefSeconds = prefsGetString(KEY_LAST_PLANNED_SECONDS)?.toLongOrNull()
    // 不必问库就能回答的三种：首轮、D2 预填、prefs 里有记录
    val withoutDb = remember(firstRun, prefillSeconds, prefSeconds) {
        if (firstRun || prefillSeconds != null || prefSeconds != null) {
            defaultPlannedSeconds(
                firstRun = firstRun,
                prefillSeconds = prefillSeconds,
                prefSeconds = prefSeconds,
                lastSessionSeconds = null,
            )
        } else {
            null
        }
    }
    var fromDb by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(withoutDb) {
        if (withoutDb == null && fromDb == null) {
            fromDb = defaultPlannedSeconds(
                firstRun = false,
                prefillSeconds = null,
                prefSeconds = null,
                lastSessionSeconds = focusRepository.lastPlannedSeconds(),
            )
        }
    }
    return withoutDb ?: fromDb
}
