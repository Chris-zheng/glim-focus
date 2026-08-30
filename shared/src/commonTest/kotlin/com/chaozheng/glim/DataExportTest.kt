package com.chaozheng.glim

import com.chaozheng.glim.domain.export.DataExport
import com.chaozheng.glim.model.CatProfileEntity
import com.chaozheng.glim.model.FocusSessionEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 导出格式的正确性。
 *
 * 导出是无账号版本里用户保住数据的唯一途径，格式一旦损坏（未转义的引号、
 * 错位的列）用户拿到的就是一份无法恢复的垃圾，而且他往往在换机之后才发现。
 */
class DataExportTest {

    private fun session(
        id: String = "s1",
        started: Long = 1_000L,
        ended: Long = 2_500L,
        planned: Long = 1500,
        actual: Long = 1500,
        intent: String? = "deep_work",
        reason: String = "completed",
        exp: Int = 25,
    ) = FocusSessionEntity(
        id = id, startedAt = started, endedAt = ended,
        plannedSeconds = planned, actualSeconds = actual,
        intentId = intent, expEarned = exp, updatedAt = ended, settleReason = reason,
    )

    @Test
    fun csv_header_present_even_when_empty() {
        val csv = DataExport.toCsv(emptyList())
        assertEquals(
            "id,startedAt,endedAt,plannedSeconds,actualSeconds,intentId,settleReason,expEarned",
            csv,
        )
    }

    @Test
    fun csv_row_count_matches_sessions() {
        val csv = DataExport.toCsv(listOf(session("a"), session("b"), session("c")))
        assertEquals(4, csv.lines().size, "1 行表头 + 3 行数据")
    }

    @Test
    fun csv_is_sorted_chronologically() {
        val csv = DataExport.toCsv(
            listOf(session("late", started = 300), session("early", started = 100)),
        )
        val rows = csv.lines().drop(1)
        assertTrue(rows[0].startsWith("early"), "应按 startedAt 升序")
    }

    @Test
    fun csv_escapes_separators_and_quotes() {
        // 意图 id 目前不含逗号，但导出是通用工具，不该假设输入干净
        val csv = DataExport.toCsv(listOf(session(id = "a,b"), session(id = "with\"quote")))
        assertTrue(csv.contains("\"a,b\""), "含逗号应加引号")
        assertTrue(csv.contains("\"with\"\"quote\""), "内部引号应双写")
    }

    @Test
    fun csv_handles_null_intent() {
        val csv = DataExport.toCsv(listOf(session(intent = null)))
        assertTrue(csv.lines()[1].contains(",,"), "空意图应导出为空字段而非 null 字面量")
    }

    @Test
    fun json_contains_summary_and_sessions() {
        val json = DataExport.toJson(
            sessions = listOf(session(actual = 600), session(id = "s2", actual = 900)),
            cat = CatProfileEntity(name = "煤球", exp = 42, formLevel = 2, completedMinutes = 90, awakened = true),
            exportedAtMillis = 777L,
            appVersion = "1.0",
        )
        assertTrue(json.contains("\"sessionCount\": 2"))
        assertTrue(json.contains("\"totalSeconds\": 1500"))
        assertTrue(json.contains("\"exportedAt\": 777"))
        assertTrue(json.contains("煤球"), "猫咪名字应保留（含非 ASCII）")
    }

    @Test
    fun json_escapes_user_supplied_name() {
        // 猫咪名字是用户自由输入 —— 引号或反斜杠会直接破坏 JSON
        val json = DataExport.toJson(
            sessions = emptyList(),
            cat = CatProfileEntity(name = "he said \"hi\"\\"),
            exportedAtMillis = 0L, appVersion = "1.0",
        )
        assertTrue(json.contains("""\"hi\""""), "引号应转义")
        assertTrue(json.contains("""\\"""), "反斜杠应转义")
    }

    @Test
    fun json_null_cat_is_valid() {
        val json = DataExport.toJson(emptyList(), null, 0L, "1.0")
        assertTrue(json.contains("\"cat\": null"))
        assertTrue(json.contains("\"sessions\": []"))
    }
}
