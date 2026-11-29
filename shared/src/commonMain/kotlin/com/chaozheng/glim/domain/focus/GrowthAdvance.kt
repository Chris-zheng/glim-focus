package com.chaozheng.glim.domain.focus

import com.chaozheng.glim.model.SkinCatalog

/**
 * 「它这次长大了吗」—— 只由**完成分钟数的前后差值**判定，不看任何调用方记下的 UI 状态。
 *
 * 这个判定原来长在专注页里：
 * ```
 * var preForm by remember { mutableStateOf(1) }
 * // 开表时：preForm = cat?.formLevel ?: 1
 * // 结算时：formAdvanced = (cat?.formLevel ?: 1) > preForm
 * ```
 * 于是「长大」会变成**每次都有**，有两条互相独立的缝隙：
 *
 * 1. `preForm` 的初值是 1，而赋值只发生在真的开表那一刻。首页一键开始（`home_quick`）、
 *    首次引导、D2「和上次一样」都在**首帧**就把会话开起来 —— 此时 `cat` 还是
 *    `collectAsState(initial = null)` 的 null（Room 的 Flow 首次发射要等一次查询），
 *    于是 `preForm` 停在 1。只要猫已经过了成猫档，之后每次结算都是 `3 > 1`，
 *    全屏「它长大了」揭晓每次都盖在结算页前面。
 * 2. 形态档位本身也不是可靠的"之前/之后"锚点：换皮肤、编辑或删除历史记录
 *    （`FocusRecordEditor` 会重算 `formLevel`）都能让同一份完成分钟数算出别的档位。
 *
 * 完成分钟数是单调累加的，而且只有**判为完成**的会话才累加（见 `FocusSessionManager`），
 * 所以它才是"这次会话到底有没有把猫推过下一档"的唯一依据。判定放在结算里做，
 * 那一刻 before / after 都在手上，不经过 Compose 的重组时序。
 */
object GrowthAdvance {
    /**
     * @param beforeMinutes 本次落库前猫的完成分钟数
     * @param afterMinutes 本次落库后的完成分钟数
     * @return true 仅当这次把形态档位**推高了一档**；同一档内继续攒分钟为 false
     */
    fun advanced(beforeMinutes: Long, afterMinutes: Long): Boolean =
        SkinCatalog.formFromCompletedMinutes(afterMinutes) >
            SkinCatalog.formFromCompletedMinutes(beforeMinutes)
}
