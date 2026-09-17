package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.ActiveSession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ActiveSessionStoreTest {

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
    fun empty_or_corrupt_payload_returns_null() {
        assertNull(ActiveSession.fromPayload(null))
        assertNull(ActiveSession.fromPayload(""))
        assertNull(ActiveSession.fromPayload("   "))
        assertNull(ActiveSession.fromPayload("invalid"))
        assertNull(ActiveSession.fromPayload("12345"))
        assertNull(ActiveSession.fromPayload("abc,def"))
    }
}
