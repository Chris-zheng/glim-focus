package com.chaozheng.glim.domain.focus

import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.model.Rarity
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.util.nowMillis
import com.chaozheng.glim.util.startOfTodayMillis
import kotlin.uuid.Uuid

/** 一次专注的结果（用于结算 UI） */
data class FocusResult(
    val actualSeconds: Long,
    val expEarned: Int,
    val unlockedSkinId: String?,
    val isFirstFocus: Boolean = false,   // 首次专注完成 → 触发睁眼时刻
    val interrupted: Boolean = false,    // 被见证：离开超时结算
    val interruptedToday: Int = 0,       // 当日中断次数（≥3 → 蹭手）
)

/** 经验规则：1 EXP / 分钟，向下取整，至少 1 */
object ExpRules {
    fun expFor(actualSeconds: Long): Int = (actualSeconds / 60).toInt().coerceAtLeast(1)
}

/**
 * 专注会话管理：结算 → 落库 → 猫咪 EXP → 皮肤解锁
 * 会话幂等键：UUID（同步地基：跨端不重不漏）
 */
class FocusSessionManager(
    private val focusRepository: FocusRepository,
    private val catRepository: CatRepository,
    private val skinRepository: SkinRepository,
) {
    suspend fun settleAndRecord(
        startedAtMillis: Long,
        plannedSeconds: Long,
        intentId: String?,
        settleReason: String = "completed",
    ): FocusResult {
        val isFirstFocus = focusRepository.countSessions() == 0
        val interrupted = settleReason == "interrupted"
        val interruptedToday = if (interrupted) {
            focusRepository.countInterruptedSince(startOfTodayMillis())
        } else {
            0
        }
        val endedAt = nowMillis()
        val actualSeconds = ((endedAt - startedAtMillis) / 1000).coerceAtLeast(1)
        val exp = ExpRules.expFor(actualSeconds)

        focusRepository.recordSession(
            FocusSessionEntity(
                id = Uuid.random().toString(),
                startedAt = startedAtMillis,
                endedAt = endedAt,
                plannedSeconds = plannedSeconds,
                actualSeconds = actualSeconds,
                intentId = intentId,
                expEarned = exp,
                updatedAt = endedAt,
                settleReason = settleReason,
            )
        )

        // 猫咪 EXP 与形态
        val cat = catRepository.getOrCreate()
        val newExp = cat.exp + exp
        catRepository.update(
            cat.copy(
                exp = newExp,
                formLevel = SkinCatalog.formFromLevel(newExp.toInt()),
                updatedAt = endedAt,
            )
        )

        // 普通皮肤解锁（3h / 10h / 30h）
        val unlocked = unlockCommonSkins()

        return FocusResult(
            actualSeconds = actualSeconds,
            expEarned = exp,
            unlockedSkinId = unlocked,
            isFirstFocus = isFirstFocus,
            interrupted = interrupted,
            interruptedToday = interruptedToday,
        )
    }

    private suspend fun unlockCommonSkins(): String? {
        val owned = skinRepository.ownedIds()
        if (SkinIds.MAINE_COON !in owned) {
            skinRepository.unlock(SkinIds.MAINE_COON) // 默认形态永久拥有
        }
        val totalSeconds = focusRepository.totalSeconds()
        for (spec in SkinCatalog.all) {
            if (spec.isDefaultForm || spec.isPro || spec.rarity != Rarity.COMMON) continue
            val threshold = SkinCatalog.commonThresholdSeconds(spec.id) ?: continue
            if (totalSeconds >= threshold && spec.id !in owned) {
                skinRepository.unlock(spec.id)
                return spec.id
            }
        }
        return null
    }
}
