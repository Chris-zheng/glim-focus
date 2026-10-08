package com.chaozheng.glim

import com.chaozheng.glim.analytics.buildCaptureBody
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 手写 JSON 的转义：写错不会有编译错误，只会让事件静默丢失。
 * 这批用例就是为了让它出声。
 */
class CaptureBodyTest {

    private fun body(props: Map<String, Any?> = emptyMap(), event: String = "focus_complete") =
        buildCaptureBody("phc_key", event, "abc-123", props, "2026-10-08T12:00:00Z")

    @Test
    fun 基本结构齐全() {
        val s = body()
        assertTrue(s.startsWith("{") && s.endsWith("}"))
        assertTrue(s.contains("\"api_key\":\"phc_key\""))
        assertTrue(s.contains("\"event\":\"focus_complete\""))
        assertTrue(s.contains("\"distinct_id\":\"abc-123\""))
        assertTrue(s.contains("\"timestamp\":\"2026-10-08T12:00:00Z\""))
        assertTrue(s.contains("\"properties\":{}"))
    }

    @Test
    fun 引号与反斜杠被转义() {
        val s = body(mapOf("note" to """he said "hi" \ there"""))
        assertTrue(s.contains("""\"hi\""""), "引号未转义：$s")
        assertTrue(s.contains("""\\"""), "反斜杠未转义：$s")
    }

    @Test
    fun 换行与制表符被转义() {
        val s = body(mapOf("note" to "a\nb\tc"))
        assertTrue(s.contains("a\\nb\\tc"), s)
        assertFalse(s.contains("\n"), "请求体里不该有真实换行")
    }

    @Test
    fun 中文原样发出() {
        val s = body(mapOf("intent" to "深度工作"))
        assertTrue(s.contains("\"intent\":\"深度工作\""), s)
    }

    @Test
    fun 数值与布尔不加引号() {
        val s = body(mapOf("seconds" to 1500L, "completed" to true, "ratio" to 0.5))
        assertTrue(s.contains("\"seconds\":1500"), s)
        assertTrue(s.contains("\"completed\":true"), s)
        assertTrue(s.contains("\"ratio\":0.5"), s)
    }

    @Test
    fun 空值与非法浮点都写成空() {
        val s = body(mapOf("intent" to null, "bad" to Double.NaN, "inf" to Double.POSITIVE_INFINITY))
        assertTrue(s.contains("\"intent\":null"), s)
        assertTrue(s.contains("\"bad\":null"), s)
        assertTrue(s.contains("\"inf\":null"), s)
    }

    @Test
    fun 控制字符转成转义序列() {
        val s = body(mapOf("ctl" to "a\u0001b"))
        assertTrue(s.contains("a\\u0001b"), s)
    }

    @Test
    fun 事件名本身也会被转义() {
        val s = body(event = """weird"name""")
        assertTrue(s.contains("""\"name"""), s)
    }

    @Test
    fun 多个属性以逗号分隔且无尾逗号() {
        val s = body(mapOf("a" to 1, "b" to 2))
        assertTrue(s.contains("\"a\":1,\"b\":2"), s)
        assertFalse(s.contains(",}"), "出现了尾随逗号：$s")
    }

    @Test
    fun 空事件名不会破坏结构() {
        assertEquals(true, body(event = "").contains("\"event\":\"\""))
    }
}
