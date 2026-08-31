package com.chaozheng.glim.domain.diary

/**
 * 猫咪日记模板（《v1.0 粘性文案第一版》：7 类情境，中英各一组）。
 * 模板含槽位 {时段}{时长}{意图}{结束时刻}，由 [DiaryGenerator] 填充。
 * 防重复：生成时记录上次 key（"类别#索引"），下次避开同句。
 */
object DiaryTemplates {

    private val zh: Map<String, List<String>> = mapOf(
        "morning" to listOf(
            "今天你{时段}就开始了，我陪你到{结束时刻}。",
            "清晨的{意图}，我趴在旁边，看光慢慢亮起来。",
        ),
        "afternoon" to listOf(
            "午后你{意图}了{时长}，阳光正好落在我们中间。",
            "你{意图}的时候，窗外有风，我听着。",
        ),
        "evening" to listOf(
            "傍晚你回来坐了一会儿，{意图}到{结束时刻}。",
            "天色暗下来的时候，你还在。",
        ),
        "night" to listOf(
            "今天你在深夜{意图}，我陪你到{结束时刻}。",
            "深夜很安静，只有你的呼吸和我的。",
        ),
        "record_long" to listOf(
            "你{意图}了{时长}，是这个月最久的一次。我一直趴在旁边。",
        ),
        "interrupted" to listOf(
            "你中途站起来过一次，很快就回来了。",
            "你走开了一下，又回来了。我一直没动。",
            "中途你接了个电话，我等你。",
            "你离开了一会儿，位置我留着。",
        ),
        "incomplete" to listOf(
            "今天你来过，坐了一会儿就走了。我把位置留着。",
            "你今天只待了一会儿。没关系，窗台还是你的。",
            "你没坐满就走啦。它没问为什么。",
            "今天很短，但它记得你来过。",
        ),
        "first_study" to listOf("第一次见你翻开书，我安静地陪着。"),
        "first_deep_work" to listOf("第一次见你沉进去的样子，我连呼吸都放轻了。"),
        "first_reading" to listOf("第一次陪你读书，纸页的声音很好听。"),
        "first_coding" to listOf("第一次看你敲键盘，光标跳得真快。"),
        "first_creative" to listOf("第一次看你画画，颜料的味道我很喜欢。"),
        "first_meditation" to listOf("第一次陪你静下来，世界都安静了。"),
    )

    private val en: Map<String, List<String>> = mapOf(
        "morning" to listOf(
            "You started early today — I stayed until {endTime}.",
            "Morning {intent}: I lay beside you as the light came in.",
        ),
        "afternoon" to listOf(
            "Afternoon {intent}, {duration} long — the sun landed between us.",
            "While you did {intent}, the wind passed the window. I listened.",
        ),
        "evening" to listOf(
            "You came back in the evening and stayed with {intent} till {endTime}.",
            "When the sky darkened, you were still here.",
        ),
        "night" to listOf(
            "You worked deep into the night — I stayed till {endTime}.",
            "The night was still. Just your breathing, and mine.",
        ),
        "record_long" to listOf(
            "You spent {duration} on {intent} — the longest this month. I stayed right beside you.",
        ),
        "interrupted" to listOf(
            "You stood up once, and came right back.",
            "You stepped away, then returned. I hadn't moved.",
            "You took a call mid-way. I waited.",
            "You left for a moment. Your spot stayed warm.",
        ),
        "incomplete" to listOf(
            "You came today, sat a while, then left. I'm keeping your spot.",
            "You only stayed a little while today. It's okay — the sill is still yours.",
            "You didn't finish. It didn't ask why.",
            "Today was short, but it remembers you came.",
        ),
        "first_study" to listOf("The first time you opened a book, I stayed quiet beside you."),
        "first_deep_work" to listOf("The first time I saw you sink in, I barely breathed."),
        "first_reading" to listOf("First time reading with you — the pages sounded lovely."),
        "first_coding" to listOf("First time watching you type — the cursor moved fast."),
        "first_creative" to listOf("First time watching you paint — I like the smell of paint."),
        "first_meditation" to listOf("First time being still with you — the world went quiet."),
    )

    /**
     * 从指定类别选一句模板，避开上次用过的 key。
     * @return Pair(key, template)；无可用返回 null
     */
    fun pick(category: String, lang: String, excludeKey: String?): Pair<String, String>? {
        val pool = (if (lang == "zh") zh[category] else en[category]) ?: return null
        if (pool.isEmpty()) return null
        val candidates = pool.mapIndexed { i, s -> "$category#$i" to s }
            .filterNot { it.first == excludeKey }
        val list = candidates.ifEmpty { pool.mapIndexed { i, s -> "$category#$i" to s } }
        return list.random()
    }
}
