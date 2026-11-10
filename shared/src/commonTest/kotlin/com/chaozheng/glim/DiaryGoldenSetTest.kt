package com.chaozheng.glim

import com.chaozheng.glim.domain.diary.DiaryGenerator
import com.chaozheng.glim.domain.diary.RecentPicker
import kotlinx.datetime.TimeZone
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * 日记引擎的 golden set：固定输入、固定随机种子、固定 UTC 时区，
 * 把"某一次"完整输出钉死。模板被改动时这里会红 —— 这是有意的，
 * 文案变更必须同时更新 golden，而不是悄悄换掉用户已经读过的那句话。
 */
class DiaryGoldenSetTest {

    private data class Case(
        val id: String,
        val startedAt: Long,
        val endedAt: Long,
        val actualSeconds: Long = 1500,
        val intentId: String?,
        val completed: Boolean,
        val interrupted: Boolean,
        val isFirstIntent: Boolean,
        val isRecord: Boolean,
        val lang: String,
        val seed: Int,
        val expected: String = "",
    )

    private val cases = listOf(
        Case("zh-morning", 1792828800000, 1792830300000, intentId = null, completed = true, interrupted = false, isFirstIntent = false, isRecord = false, lang = "zh", seed = 11, expected = """第一缕阳光照在你杯子边缘的时候，我们已经偷偷往前跑了半个小时。今天的风是薄荷味的，伸个懒腰，出发吧。🐾"""),
        Case("zh-afternoon-coda", 1792850400000, 1792851900000, intentId = "reading", completed = true, interrupted = false, isFirstIntent = false, isRecord = false, lang = "zh", seed = 29, expected = """你阅读的时候，窗外有风，我听着。"""),
        Case("zh-record", 1792868400000, 1792869900000, actualSeconds = 3600, intentId = "deep_work", completed = true, interrupted = false, isFirstIntent = false, isRecord = true, lang = "zh", seed = 7, expected = """这次很久。久到光都换了个方向。"""),
        Case("zh-interrupted", 1792882800000, 1792884300000, intentId = null, completed = false, interrupted = true, isFirstIntent = false, isRecord = false, lang = "zh", seed = 3, expected = """你起来倒了水，回来的时候位置还热着。"""),
        Case("zh-incomplete", 1792828800000, 1792830300000, intentId = "coding", completed = false, interrupted = false, isFirstIntent = false, isRecord = false, lang = "zh", seed = 17, expected = """你来过。"""),
        Case("en-morning", 1792828800000, 1792830300000, intentId = null, completed = true, interrupted = false, isFirstIntent = false, isRecord = false, lang = "en", seed = 11, expected = """When the first ray of sunlight hit your mug, we had already quietly run for half an hour. The wind carries a scent of mint today. Stretch out and let's go. 🐾"""),
        Case("en-record", 1792882800000, 1792884300000, actualSeconds = 3600, intentId = "study", completed = true, interrupted = false, isFirstIntent = false, isRecord = true, lang = "en", seed = 7, expected = """This one was long. Long enough for the light to change direction."""),
        Case("en-first-coding", 1792850400000, 1792851900000, intentId = "coding", completed = true, interrupted = false, isFirstIntent = true, isRecord = false, lang = "en", seed = 5, expected = """First time watching you type — the cursor moved fast."""),
    )

    @Test
    fun `golden set 输出与固定快照一致`() {
        for (case in cases) {
            val out = DiaryGenerator.generate(
                startedAt = case.startedAt,
                endedAt = case.endedAt,
                actualSeconds = case.actualSeconds,
                intentId = case.intentId,
                completed = case.completed,
                interrupted = case.interrupted,
                isFirstIntent = case.isFirstIntent,
                isRecord = case.isRecord,
                lang = case.lang,
                random = Random(case.seed),
                timeZone = TimeZone.UTC,
                historyStore = RecentPicker.InMemory(),
            )
            assertEquals(case.expected, out, "${case.id} 的 golden 输出变了")
        }
    }
}
