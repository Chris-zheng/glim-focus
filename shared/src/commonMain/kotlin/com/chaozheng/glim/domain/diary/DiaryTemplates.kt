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
            "你今天来得比太阳还早。",
            "早上你倒了杯水就坐下了，那杯水后来凉了。",
            "窗户开着，早上的风有点凉，你没关。",
            "你{意图}的时候打了两个哈欠，我也想睡。",
            "今天开始得很轻。",
            "楼下有人在扫地，你好像没听见。",
            "第一缕阳光照在你杯子边缘的时候，我们已经偷偷往前跑了半个小时。今天的风是薄荷味的，伸个懒腰，出发吧。🐾",
        ),
        "afternoon" to listOf(
            "午后你{意图}了{时长}，阳光正好落在我们中间。",
            "你{意图}的时候，窗外有风，我听着。",
            "下午的光挪得很慢，挪到你手边的时候你还在。",
            "你{意图}了{时长}。中间我睡着了一次。",
            "今天下午很热，你把袖子卷起来了。",
            "你坐的位置有点晒，你没挪。",
            "下午过得很快。",
            "你翻东西的声音，一下一下的。",
        ),
        "evening" to listOf(
            "傍晚你回来坐了一会儿，{意图}到{结束时刻}。",
            "天色暗下来的时候，你还在。",
            "你回来的时候带着外面的味道。",
            "灯是你进门以后才开的，开得有点晚。",
            "傍晚你{意图}了{时长}，没开音乐。",
            "今天的傍晚很长。",
            "外面有人在喊孩子回家吃饭。",
            "你坐下之前站了一会儿，我不知道你在想什么。",
        ),
        "night" to listOf(
            "今天你在深夜{意图}，我陪你到{结束时刻}。",
            "深夜很安静，只有你的呼吸和我的。",
            "这么晚了。我没催你。",
            "你{意图}到{结束时刻}。楼里只剩你这一盏灯。",
            "夜里你揉了三次眼睛。",
            "深夜的{意图}，{时长}。我一直没睡。",
            "很晚了，风停了。",
            "你今天没有开大灯。",
            "窗外的风把树叶吹得沙沙响，全世界好像只剩我们了。你写完了这一行，我也刚好抓到梦里那只蓝色的飞蛾。累了就闭眼，月亮我替你看着。🐾",
        ),
        "record_long" to listOf(
            "你{意图}了{时长}，比你从前任何一次都久。我一直趴在旁边。",
            "{时长}。这是我陪你坐过最久的一次。",
            "今天你没停。{时长}，我数着的。",
            "{时长}，比以前都久。我腿都麻了。",
            "你{意图}了{时长}。中间我走了一圈又回来，你还在。",
            "这次很久。久到光都换了个方向。",
            "你保持这个姿势很久了，背挺直一下。我刚刚换了三个睡姿，顺便帮你数了数，秒针走了三千下。你很认真，但水必须去喝一口了。🐾",
        ),
        "interrupted" to listOf(
            "你中途站起来过一次，很快就回来了。",
            "你走开了一下，又回来了。我一直没动。",
            "中途你接了个电话，我等你。",
            "你离开了一会儿，位置我留着。",
            "你起来倒了水，回来的时候位置还热着。",
            "有人敲门，你去了一趟。我在原地。",
            "你走开的时候忘了合上东西，我看了两眼。",
            "你起身时碰了一下杯子，我听见了。",
        ),
        "incomplete" to listOf(
            "今天你来过，坐了一会儿就走了。我把位置留着。",
            "你今天只待了一会儿。没关系，窗台还是你的。",
            "你没坐满就走啦。我没问为什么。",
            "今天很短，但我记得你来过。",
            "你来过。",
            "今天只坐了一小会儿。窗台没变。",
            "你走的时候把椅子推回去了。",
            "短短的一次。我记着了。",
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
            "You got here before the sun did.",
            "You poured a glass of water and sat down. It went cold.",
            "The window was open. The morning air was cool. You left it.",
            "You yawned twice this morning. It made me sleepy too.",
            "Today started quietly.",
            "Someone was sweeping downstairs. You didn't seem to notice.",
            "When the first ray of sunlight hit your mug, we had already quietly run for half an hour. The wind carries a scent of mint today. Stretch out and let's go. 🐾",
        ),
        "afternoon" to listOf(
            "Afternoon {intent}, {duration} long — the sun fell between us.",
            "The wind passed the window while you sat there. I listened.",
            "The afternoon light moved slowly. It reached your hand and you were still there.",
            "{duration} of {intent}. I fell asleep once in the middle.",
            "It was warm this afternoon. You rolled up your sleeves.",
            "Your spot was in the sun. You didn't move.",
            "The afternoon went fast.",
            "The sound of you turning pages, one after another.",
        ),
        "evening" to listOf(
            "You came back in the evening and stayed until {endTime}.",
            "When the sky darkened, you were still here.",
            "You came back smelling like outside.",
            "You turned the light on after you sat down. A little late.",
            "{duration} of {intent} this evening. No music.",
            "The evening was long today.",
            "Someone outside was calling a kid home for dinner.",
            "You stood a moment before sitting down. I don't know what you were thinking.",
        ),
        "night" to listOf(
            "You worked deep into the night — I stayed till {endTime}.",
            "The night was still. Just your breathing, and mine.",
            "It's late. I didn't say anything.",
            "{intent} until {endTime}. Yours was the last light in the building.",
            "You rubbed your eyes three times tonight.",
            "{duration} of {intent}, late at night. I stayed awake.",
            "Late. The wind had stopped.",
            "You didn't turn on the overhead light tonight.",
            "The wind rustled the leaves outside; it felt like only the two of us were left. You finished this line, and I just caught that blue moth in my dream. Rest your eyes if you're tired; I'll watch the moon for you. 🐾",
        ),
        "record_long" to listOf(
            "You spent {duration} on {intent} — longer than ever before. I stayed right beside you.",
            "{duration}. The longest I've sat with you.",
            "You didn't stop today. {duration} — I was counting.",
            "{duration}, longer than ever. My legs went numb.",
            "{duration} of {intent}. I walked a lap and came back. You were still there.",
            "This one was long. Long enough for the light to change direction.",
            "You've held this posture for so long — straighten your back a bit. I changed my sleeping pose three times and counted three thousand ticks for you. You did great, but go drink some water now. 🐾",
        ),
        "interrupted" to listOf(
            "You stood up once, and came right back.",
            "You stepped away, then returned. I hadn't moved.",
            "You took a call mid-way. I waited.",
            "You left for a moment. Your spot stayed warm.",
            "You got up for water. Your spot was still warm when you came back.",
            "Someone knocked. You went. I stayed.",
            "You left it open when you stepped away. I had a look.",
            "You knocked your cup when you stood up. I heard it.",
        ),
        "incomplete" to listOf(
            "You came today, sat a while, then left. I'm keeping your spot.",
            "You only stayed a little while today. It's okay — the sill is still yours.",
            "You didn't finish. I didn't ask why.",
            "Today was short, but I remember you came.",
            "You came by.",
            "Just a little while today. The sill hasn't changed.",
            "You pushed the chair back in when you left.",
            "A short one. I've noted it down.",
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
    private val zhCoda: Map<String, List<String>> = mapOf(
        "morning" to listOf(
            "我打了个哈欠。", "杯子还在原来的位置。", "窗台上有一小块光。",
            "我没动。", "外面开始有人声了。", "你的手机扣着放。",
        ),
        "afternoon" to listOf(
            "光慢慢挪走了。", "我翻了个身。", "有只虫子撞了两次窗。",
            "风把纸吹起来一角。", "我一直听着。", "你没喝水。",
        ),
        "evening" to listOf(
            "灯亮着。", "我蹲在你影子里。", "外面的天全黑了。",
            "我没看别处。", "楼下有车经过。", "你的椅子响了一声。",
        ),
        "night" to listOf(
            "我在你脚边。", "窗外没有声音了。", "灯很暗。",
            "我眯着眼。", "你打了个哈欠。", "很安静。",
        ),
    )

    private val enCoda: Map<String, List<String>> = mapOf(
        "morning" to listOf(
            "I yawned.", "The cup hadn't moved.", "A patch of light on the sill.",
            "I stayed put.", "Voices started outside.", "Your phone lay face down.",
        ),
        "afternoon" to listOf(
            "The light drifted off.", "I rolled over.", "A bug hit the window twice.",
            "The wind lifted a corner of the paper.", "I kept listening.", "You didn't drink your water.",
        ),
        "evening" to listOf(
            "The lamp stayed on.", "I sat in your shadow.", "It went fully dark outside.",
            "I didn't look away.", "A car passed below.", "Your chair creaked once.",
        ),
        "night" to listOf(
            "I was by your feet.", "No more sound outside.", "The lamp was dim.",
            "I kept my eyes half closed.", "You yawned.", "It was quiet.",
        ),
    )

    /** 全部情境类别，供测试遍历 —— 漏填槽位这类错不会报错，只会写进数据库给用户看 */
    fun categories(lang: String): Set<String> = (if (lang == "zh") zh else en).keys

    /** 主句池；类别不存在返回空表 */
    fun mainPool(category: String, lang: String): List<String> =
        (if (lang == "zh") zh[category] else en[category]).orEmpty()

    /** 补句池；可能为空，为空则本篇只有主句 */
    fun codaPool(category: String, lang: String): List<String> =
        (if (lang == "zh") zhCoda[category] else enCoda[category]).orEmpty()
}
