package com.chaozheng.glim.domain.diary

/**
 * 猫咪日记模板（《v1.0 粘性文案第一版》：7 类情境，中英各一组）。
 * 模板含槽位 {时段}{时长}{意图}{结束时刻}，由 [DiaryGenerator] 填充。
 *
 * 两级结构：
 *  - [main] 主句，每篇必有；
 *  - [coda] 补句，按概率追加。它的作用不是补充信息，而是让**句子长度参差** ——
 *    长短不一是「像人写的」最强信号，比换词有用得多。
 *
 * 防重复交给 [RecentPicker]（按类别独立记忆最近若干条）。
 * 原先的「排除上一条」在池子只有 2 句时会退化成严格交替，见那里的说明。
 */
object DiaryTemplates {

    // ——— 主句 ———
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

    // ——— 补句 ———
    // 只写与主句不重复的观察，不是把主句换个说法。近义改写凑出来的池子
    // 看着大，读起来还是同一句，用户分辨得出来。
    // TODO(文案): 待《文案扩充草案》定稿后填充；空池时不追加补句，行为与旧版一致。
    private val zhCoda: Map<String, List<String>> = emptyMap()
    private val enCoda: Map<String, List<String>> = emptyMap()

    /** 全部情境类别，供测试遍历 —— 漏填槽位这类错不会报错，只会写进数据库给用户看 */
    fun categories(lang: String): Set<String> = (if (lang == "zh") zh else en).keys

    /** 主句池；类别不存在返回空表 */
    fun mainPool(category: String, lang: String): List<String> =
        (if (lang == "zh") zh[category] else en[category]).orEmpty()

    /** 补句池；可能为空，为空则本篇只有主句 */
    fun codaPool(category: String, lang: String): List<String> =
        (if (lang == "zh") zhCoda[category] else enCoda[category]).orEmpty()
}
