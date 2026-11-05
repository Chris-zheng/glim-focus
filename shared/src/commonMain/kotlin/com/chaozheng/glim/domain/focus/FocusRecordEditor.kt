package com.chaozheng.glim.domain.focus

import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.DiaryRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.domain.widget.WidgetSnapshot
import com.chaozheng.glim.domain.widget.syncWidget
import com.chaozheng.glim.domain.widget.widgetSnapshotFor
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.util.nowMillis
import com.chaozheng.glim.util.startOfTodayMillis
import com.chaozheng.glim.util.todayEpochDay

/**
 * 误记会话的编辑 / 删除。
 *
 * 关键不是改那一条 `focus_sessions`，而是**把猫的派生量从剩余会话重算**：
 * EXP、完成分钟、形态都必须在同一个事务性流程里跟着变，否则用户修完数字，
 * 猫还停在错误的成长值上。
 *
 * 不撤销已解锁皮肤（那是已经发生的里程碑）；`awakened` 一旦为 true 也不回退
 * （睁眼/命名是单向仪式）。形态可以按真实分钟回退 —— 这正是“纠正误记”的含义。
 */
class FocusRecordEditor(
    private val focusRepository: FocusRepository,
    private val catRepository: CatRepository,
    private val diaryRepository: DiaryRepository,
    private val isPro: () -> Boolean = { Entitlements.isPro() },
) {

    /** @return false 表示记录不存在（可能已被另一次操作删除） */
    suspend fun updateSession(id: String, requestedSeconds: Long): Boolean {
        val original = focusRepository.byId(id) ?: return false
        val actual = SessionEditRules.sanitizedActualSeconds(original.plannedSeconds, requestedSeconds)
        val endedAt = original.startedAt + actual * 1000L
        focusRepository.recordSession(
            original.copy(
                actualSeconds = actual,
                endedAt = endedAt,
                // 时长变了，EXP 必须按新时长重算；不能沿用旧值
                expEarned = ExpRules.expFor(actual),
                updatedAt = nowMillis(),
            )
        )
        recomputeDerivedState()
        return true
    }

    /**
     * 软删除：保留 tombstone 供未来同步使用。
     *
     * 日记只清掉由这条会话生成的那一句；用户自己写的话留着
     * （见 [com.chaozheng.glim.data.DiaryRepository.forgetSession]）。
     */
    suspend fun deleteSession(id: String): Boolean {
        val original = focusRepository.byId(id) ?: return false
        focusRepository.recordSession(
            original.copy(
                tombstone = true,
                updatedAt = nowMillis(),
            )
        )
        diaryRepository.forgetSession(id)
        recomputeDerivedState()
        return true
    }

    private suspend fun recomputeDerivedState() {
        val sessions = focusRepository.allSessions()
        val cat = catRepository.getOrCreate()

        val completedMinutes = SessionEditRules.completedMinutesOf(sessions)
        val hasCompleted = sessions.any {
            isCompletedSession(it.settleReason, it.plannedSeconds, it.actualSeconds)
        }
        val updated = cat.copy(
            exp = SessionEditRules.expOf(sessions),
            completedMinutes = completedMinutes,
            formLevel = SkinCatalog.formFromCompletedMinutes(completedMinutes),
            // 睁眼/命名是不可逆的仪式；只允许从未睁眼 -> 睁眼，不回退
            awakened = cat.awakened || hasCompleted,
            lastIntentId = SessionEditRules.latestIntentOf(sessions),
            updatedAt = nowMillis(),
        )
        catRepository.update(updated)

        // 小组件可能正显示“今天的分钟数/形态”，改删后必须同步，否则桌面比 App 慢一拍
        val now = nowMillis()
        syncWidget(
            widgetSnapshotFor(
                WidgetSnapshot(
                    todayMinutes = (focusRepository.todaySeconds(startOfTodayMillis()) / 60).toInt(),
                    formLevel = updated.formLevel,
                    catName = updated.name.orEmpty(),
                    awakened = updated.awakened,
                    todaySentence = diaryRepository.latestSentence().orEmpty(),
                    activeDays = focusRepository.activeDays(),
                    lastUpdatedMillis = now,
                    snapshotEpochDay = todayEpochDay(),
                    skinId = updated.currentSkinId,
                ),
                isPro = isPro(),
            )
        )
    }
}
