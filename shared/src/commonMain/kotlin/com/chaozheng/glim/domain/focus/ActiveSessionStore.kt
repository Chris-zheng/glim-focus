package com.chaozheng.glim.domain.focus

import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * 活跃专注会话轻量持久化。
 *
 * 为什么需要：
 * 专注会话在进行中时，如果用户熄屏或切到后台，系统可能因低内存杀掉应用进程。
 * 若只在结算时落库，被杀掉的会话数据将彻底丢失（无时长、无经验、无日记）。
 *
 * 做法：
 * - 点击开始专注时，立即向设备本地 Prefs 记录 {startedAtMillis, plannedSeconds, intentId}；
 * - 正常结算或放弃时清除该记录；
 * - 应用下次冷启动时，若检测到未完成的会话且已专注达到最低有效时长（>= 60s），自动安全结算入库。
 */
data class ActiveSession(
    val startedAtMillis: Long,
    val plannedSeconds: Long,
    val intentId: String?,
) {
    fun toPayload(): String = "$startedAtMillis,$plannedSeconds,${intentId ?: ""}"

    companion object {
        fun fromPayload(raw: String?): ActiveSession? {
            if (raw.isNullOrBlank()) return null
            val parts = raw.split(",")
            if (parts.size < 2) return null
            val started = parts[0].toLongOrNull() ?: return null
            val planned = parts[1].toLongOrNull() ?: return null
            val intent = parts.getOrNull(2)?.takeIf { it.isNotBlank() }
            return ActiveSession(started, planned, intent)
        }
    }
}

object ActiveSessionStore {
    private const val KEY_ACTIVE_SESSION = "active_focus_session_v1"

    fun save(startedAtMillis: Long, plannedSeconds: Long, intentId: String?) {
        val session = ActiveSession(startedAtMillis, plannedSeconds, intentId)
        prefsSetString(KEY_ACTIVE_SESSION, session.toPayload())
    }

    fun get(): ActiveSession? = ActiveSession.fromPayload(prefsGetString(KEY_ACTIVE_SESSION))

    fun clear() {
        prefsSetString(KEY_ACTIVE_SESSION, "")
    }
}
