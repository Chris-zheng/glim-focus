package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.ActiveSession
import com.chaozheng.glim.domain.focus.ActiveSessionStore
import com.chaozheng.glim.domain.focus.InMemoryActiveSessionStorage
import com.chaozheng.glim.domain.focus.LeftBy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 活跃会话的存取与载荷兼容。
 *
 * 存储是可注入的（[InMemoryActiveSessionStorage]）——默认实现走设备 Prefs，
 * 而 Android 那份需要 `appContext`，宿主 JVM 里没有，直接用会在测试里崩。
 */
class ActiveSessionStoreTest {

    private fun store() = ActiveSessionStore(InMemoryActiveSessionStorage())

    // ---------------- 载荷编解码 ----------------

    @Test
    fun round_trip_with_intent() {
        val original = ActiveSession(
            startedAtMillis = 1788537600000L,
            plannedSeconds = 1500L,
            intentId = "deep_work",
        )
        val payload = original.toPayload()
        val restored = ActiveSession.fromPayload(payload)
        assertEquals(original, restored)
    }

    @Test
    fun round_trip_without_intent() {
        val original = ActiveSession(
            startedAtMillis = 1788537600000L,
            plannedSeconds = 0L,
            intentId = null,
        )
        val payload = original.toPayload()
        val restored = ActiveSession.fromPayload(payload)
        assertEquals(original, restored)
    }

    @Test
    fun round_trip_with_leave_info() {
        val original = ActiveSession(
            startedAtMillis = 1788537600000L,
            plannedSeconds = 1500L,
            intentId = "reading",
            leftAtMillis = 1788537900000L,
            leftBy = LeftBy.SCREEN_OFF,
        )
        val restored = ActiveSession.fromPayload(original.toPayload())
        assertEquals(original, restored)
    }

    @Test
    fun empty_or_corrupt_payload_returns_null() {
        assertNull(ActiveSession.fromPayload(null))
        assertNull(ActiveSession.fromPayload(""))
        assertNull(ActiveSession.fromPayload("   "))
        assertNull(ActiveSession.fromPayload("invalid"))
        assertNull(ActiveSession.fromPayload("12345"))
        assertNull(ActiveSession.fromPayload("abc,def"))
    }

    @Test
    fun legacy_payload_without_leave_fields_still_parses() {
        // 升级瞬间用户手机上就躺着一条这种记录：解析不了就连那一段专注一起丢
        val legacy = ActiveSession.fromPayload("1788537600000,1500,deep_work")
        assertNotNull(legacy)
        assertEquals(1788537600000L, legacy.startedAtMillis)
        assertEquals(1500L, legacy.plannedSeconds)
        assertEquals("deep_work", legacy.intentId)
        assertNull(legacy.leftAtMillis, "旧格式没有离开时刻")
        assertEquals(LeftBy.UNKNOWN, legacy.leftBy, "旧格式不知道离开方式")
    }

    @Test
    fun garbage_leave_fields_degrade_to_unknown() {
        val s = ActiveSession.fromPayload("1788537600000,1500,,,not_a_real_code")
        assertNotNull(s)
        assertNull(s.leftAtMillis)
        assertEquals(LeftBy.UNKNOWN, s.leftBy)

        val withTime = ActiveSession.fromPayload("1788537600000,1500,,1788537900000,not_a_real_code")
        assertNotNull(withTime)
        assertEquals(1788537900000L, withTime.leftAtMillis)
        assertEquals(LeftBy.UNKNOWN, withTime.leftBy)
    }

    // ---------------- save / 顶掉的旧记录（H1 兜底的依据）----------------

    @Test
    fun save_returns_displaced_record_so_caller_can_recover_it() {
        val store = store()
        store.save(startedAtMillis = 1000L, plannedSeconds = 1500L, intentId = "study")

        // 第二次 save 会把第一条顶掉——它必须被交还回来，否则那一段专注永久丢失
        val displaced = store.save(startedAtMillis = 2000L, plannedSeconds = 1500L, intentId = "reading")
        assertNotNull(displaced)
        assertEquals(1000L, displaced.startedAtMillis)

        // store 里现在是新的那条
        assertEquals(2000L, store.get()?.startedAtMillis)
    }

    @Test
    fun save_returns_null_when_nothing_was_pending() {
        val store = store()
        assertNull(store.save(1000L, 1500L, "study"))
    }

    // ---------------- 离开方式 ----------------

    @Test
    fun mark_left_records_screen_off() {
        val store = store()
        store.save(1000L, 1500L, "study")
        val updated = store.markLeft(leftAtMillis = 5000L, screenOff = true)
        assertNotNull(updated)
        assertEquals(5000L, updated.leftAtMillis)
        assertEquals(LeftBy.SCREEN_OFF, updated.leftBy)
        // 落盘后读回来一致
        assertEquals(updated, store.get())
    }

    @Test
    fun mark_left_records_app_switch() {
        val store = store()
        store.save(1000L, 1500L, "study")
        val updated = store.markLeft(leftAtMillis = 5000L, screenOff = false)
        assertEquals(LeftBy.APP_SWITCH, updated?.leftBy)
    }

    @Test
    fun mark_left_without_active_session_is_noop() {
        val store = store()
        assertNull(store.markLeft(5000L, screenOff = true))
        assertNull(store.get())
    }

    // ---------------- 幂等清除 ----------------

    @Test
    fun clear_if_matches_only_clears_the_same_record() {
        val store = store()
        val first = store.save(1000L, 1500L, "study") // 返回 null（此前无记录）
        assertNull(first)
        val pending = store.get()
        assertNotNull(pending)

        // 此刻用户已经开始新的一轮：store 里是另一条记录
        store.save(2000L, 1500L, "reading")

        // 补录旧记录后想清掉它 —— 不能把新会话的记录一起抹掉
        assertFalse(store.clearIfMatches(pending), "记录已不是它，不该清除")
        assertEquals(2000L, store.get()?.startedAtMillis, "新会话的记录必须还在")

        // 等它确实还是当前记录时才清
        val current = store.get()
        assertNotNull(current)
        assertTrue(store.clearIfMatches(current))
        assertNull(store.get())
    }
}
