package com.chaozheng.glim.domain.focus

/**
 * 活跃专注会话轻量持久化。
 *
 * 为什么需要：
 * 专注会话在进行中时，如果用户熄屏或切到后台，系统可能因低内存杀掉应用进程。
 * 若只在结算时落库，被杀掉的会话数据将彻底丢失（无时长、无经验、无日记）。
 *
 * 做法：
 * - 点击开始专注时，立即向设备本地 Prefs 记录本次会话；
 * - 进入后台（ON_STOP）时补记「**怎么离开的**」（[markLeft]），供进程被杀后的补录判定；
 * - 正常结算或放弃时清除该记录；
 * - 应用下次冷启动时，若检测到未结算的会话，交由 [SessionRecovery.decide] 判定后补录入库。
 *
 * **为什么把「离开方式」也存下来**：进程被杀之后，`ScreenLock` 那个内存里的判断已经没了，
 * 补录时只能靠持久化的信息。没有它就无法区分「熄屏到点（该记满）」与「切走让系统杀进程
 * （不该记满）」——前者是产品承诺，后者是可以被利用的漏洞。
 */

/** 离开方式。UNKNOWN 用于旧格式载荷（那一版没有记录离开方式）与无法判断的情形。 */
enum class LeftBy(val code: String) {
    /** 熄屏 / 锁屏：产品语义上「不算离开」 */
    SCREEN_OFF("screen_off"),

    /** 切到别的 app：走 20 秒宽容 */
    APP_SWITCH("app_switch"),

    /** 不知道（旧格式载荷）。按最保守的方向处理，见 SessionRecovery.decide */
    UNKNOWN(""),
    ;

    companion object {
        fun from(code: String?): LeftBy = entries.firstOrNull { it.code == code } ?: UNKNOWN
    }
}

data class ActiveSession(
    val startedAtMillis: Long,
    val plannedSeconds: Long,
    val intentId: String?,
    /** 进入后台的时刻；进程活着时不用它，只有补录路径读 */
    val leftAtMillis: Long? = null,
    /** 离开方式；与 [leftAtMillis] 同时写入 */
    val leftBy: LeftBy = LeftBy.UNKNOWN,
) {
    /**
     * 载荷格式：`startedAtMillis,plannedSeconds,intentId,leftAtMillis,leftBy`
     *
     * 前三个字段是 v1 就有的；后两个字段是本轮新增。
     * 旧载荷（只有前三个）必须仍能解析出来——升级瞬间用户手机上就躺着一条这样的记录，
     * 解析不了就会连同那一段专注一起丢掉。
     */
    fun toPayload(): String =
        "$startedAtMillis,$plannedSeconds,${intentId ?: ""},${leftAtMillis ?: ""},${leftBy.code}"

    companion object {
        fun fromPayload(raw: String?): ActiveSession? {
            if (raw.isNullOrBlank()) return null
            val parts = raw.split(",")
            if (parts.size < 2) return null
            val started = parts[0].toLongOrNull() ?: return null
            val planned = parts[1].toLongOrNull() ?: return null
            val intent = parts.getOrNull(2)?.takeIf { it.isNotBlank() }
            // 旧格式没有后两个字段：leftAt = null、leftBy = UNKNOWN
            val leftAt = parts.getOrNull(3)?.takeIf { it.isNotBlank() }?.toLongOrNull()
            val leftBy = LeftBy.from(parts.getOrNull(4))
            return ActiveSession(started, planned, intent, leftAt, leftBy)
        }
    }
}

/**
 * 键值存储抽象。
 *
 * 抽出来是为了能在 Windows 宿主 JVM 上单测：默认实现走 `prefsGetString/prefsSetString`，
 * 而 Android 侧那个实现需要 `appContext`（`lateinit`），宿主 JVM 里没有 —— 直接崩。
 * 这与 `RecentPicker.HistoryStore` 是同一套写法。
 */
interface ActiveSessionStorage {
    fun read(): String?
    fun write(raw: String)
}

object PrefsActiveSessionStorage : ActiveSessionStorage {
    private const val KEY_ACTIVE_SESSION = "active_focus_session_v1"
    override fun read(): String? = com.chaozheng.glim.util.prefsGetString(KEY_ACTIVE_SESSION)
    override fun write(raw: String) = com.chaozheng.glim.util.prefsSetString(KEY_ACTIVE_SESSION, raw)
}

class InMemoryActiveSessionStorage(private var value: String? = null) : ActiveSessionStorage {
    override fun read(): String? = value
    override fun write(raw: String) {
        value = raw
    }
}

class ActiveSessionStore(private val storage: ActiveSessionStorage) {

    /**
     * 写入一条新的活跃会话，并**把被它顶掉的旧记录交还给调用方**。
     *
     * 返回非 null 表示：此前还有一条未结算的会话，它正要被这次写入覆盖掉。
     * 调用方必须把它补录进库，否则那一段专注就永久丢了。
     * 之所以把"交还"做进这个方法，而不是让调用方先 `get()` 再 `save()`：
     * 那样两步之间就存在一个「读了但还没写」的窗口，而这里读与写是同一次调用。
     */
    fun save(startedAtMillis: Long, plannedSeconds: Long, intentId: String?): ActiveSession? {
        val displaced = get()
        val session = ActiveSession(startedAtMillis, plannedSeconds, intentId)
        storage.write(session.toPayload())
        return displaced
    }

    fun get(): ActiveSession? = ActiveSession.fromPayload(storage.read())

    /** 进入后台时补记离开方式；没有活跃会话时什么也不做。 */
    fun markLeft(leftAtMillis: Long, screenOff: Boolean): ActiveSession? {
        val current = get() ?: return null
        val updated = current.copy(
            leftAtMillis = leftAtMillis,
            leftBy = if (screenOff) LeftBy.SCREEN_OFF else LeftBy.APP_SWITCH,
        )
        storage.write(updated.toPayload())
        return updated
    }

    fun clear() {
        storage.write("")
    }

    /**
     * 仅当当前记录仍是 [session] 时才清除。
     *
     * 补录是异步的（要先落库再清），而这段时间里用户可能已经开始了一段新的专注——
     * 无脑 `clear()` 会把**新会话**的记录一起抹掉。比对后再清，才是幂等的。
     *
     * @return 是否真的清掉了
     */
    fun clearIfMatches(session: ActiveSession): Boolean {
        val current = get() ?: return false
        if (current != session) return false
        clear()
        return true
    }

    companion object {
        /** 生产用实例（走设备 Prefs） */
        val shared: ActiveSessionStore = ActiveSessionStore(PrefsActiveSessionStorage)
    }
}
