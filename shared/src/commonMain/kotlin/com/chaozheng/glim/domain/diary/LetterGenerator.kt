package com.chaozheng.glim.domain.diary

import kotlin.random.Random

/**
 * 灯下信（E-04）：每周日生成，猫写的一封信。
 *
 * 旧版的结构是固定的五段：招呼 → 次数 → 最久 → 缺席 → 收束，顺序不变、每句都在。
 * 一年 52 封长得一模一样，第三封用户就摸清了骨架；更糟的是通篇都在**汇报统计数字**，
 * 读起来像周报而不像信。这是机器味最重的来源，比用词生硬严重得多。
 *
 * 现在做三件事：
 *  1. 每条事实按概率出现，不是「有数据就一定写」——这周不提时长也没关系；
 *  2. 事实之间顺序打乱；
 *  3. 加一句[闲笔][idlePool]：与统计毫无关系的日常。真信里都有废话，
 *     正是这一句把「统计汇报」变回「猫在跟你说话」。
 *
 * 随机只在生成时掷一次，结果随信落库（见 FocusSessionManager.ensureLastWeekLetter）。
 */
object LetterGenerator {

    private val zhGreeting = listOf(
        "你好呀，", "最近好吗？", "嗨，", "又到周日了。",
        "写点什么给你。", "这周过得怎么样？", "我在窗台上，天还没黑。", "好久没写了。",
    )
    private val enGreeting = listOf(
        "Hello,", "How have you been?", "Hi,", "It's Sunday again.",
        "Writing you a little something.", "How was your week?",
        "I'm on the sill. It's not dark yet.", "It's been a while since I wrote.",
    )
    private val zhClose = listOf(
        "下周见。", "照顾好自己。", "我在这儿。", "不用回信。",
        "天要黑了，就写到这。", "你慢慢来。", "记得吃饭。", "我先去睡了。",
    )
    private val enClose = listOf(
        "See you next week.", "Take care of yourself.", "I'll be here.", "No need to write back.",
        "It's getting dark. I'll stop here.", "Take your time.",
        "Remember to eat.", "I'm going to sleep now.",
    )

    private const val zhFactCount = "这周你来了{次数}次。"
    // 英文单复数分写：中文无复数变化，直译会写出 "You came by 1 times"
    private const val enFactCountOne = "You came by once this week."
    private const val enFactCount = "You came by {count} times this week."
    private const val zhFactLong = "这周最久的一次专注，你坐了{时长}。我一直趴在旁边。"
    private const val enFactLong = "Your longest session this week — {duration}. I stayed right beside you."
    private const val zhAbsent = "这周有{缺席}天你没来。没关系的。"
    private const val enAbsentOne = "There was one day you didn't come. It's okay."
    private const val enAbsent = "You didn't come on {absent} days this week. It's okay."

    // 闲笔：与专注数据无关的日常。判据是「删掉它，信里的信息量一点不少」——
    // 能被概括成数据的就还不是闲笔。正是这一句把周报变回信。
    private val zhIdle = listOf(
        "纸箱我睡塌了一块，还挺舒服的。",
        "昨天有只鸟停在窗外，我看了很久，它飞走了。",
        "这周下过一场雨，声音很大。",
        "你放在桌角那个东西，我碰掉过一次，又推回去了。",
        "我最近喜欢趴在你椅子上，那里有味道。",
        "隔壁的猫又来了，我们隔着窗看了一会儿。",
        "我把毛蹭到你衣服上了。",
        "阳光这周挪了位置，我也跟着挪了。",
        "有一天半夜我在屋里跑了几圈，你没醒。",
        "你的水杯我闻过了，没什么味道。",
        "这周风大，窗户响了好几次。",
        "我数过窗台的格子，一共九块。",
    )
    private val enIdle = listOf(
        "I flattened one side of the cardboard box. It's comfortable now.",
        "A bird landed outside yesterday. I watched for a long time. Then it left.",
        "It rained once this week. Loud.",
        "That thing on the corner of your desk — I knocked it off once, then pushed it back.",
        "I've been lying on your chair lately. It smells like you.",
        "The neighbor's cat came by again. We looked at each other through the glass.",
        "I got fur on your clothes.",
        "The sun moved this week. I moved with it.",
        "One night I ran laps around the room. You didn't wake up.",
        "I sniffed your cup. It didn't smell like much.",
        "Windy week. The window rattled a few times.",
        "I counted the tiles on the sill. Nine.",
    )

    /** 各条出现的概率。次数最高但也不是必然 —— 允许某周的信里一个数字都没有。 */
    private const val P_COUNT = 0.80f
    private const val P_LONG = 0.70f
    private const val P_ABSENT = 0.75f
    private const val P_IDLE = 0.65f

    /** 记录破纪录/长会话的门槛，与日记一致 */
    private const val LONG_MIN_SECONDS = 30L * 60

    /** 次数行。英文 n=1 时换单数句，避免 "1 times" 这种一眼机翻的错。 */
    private fun countLine(zh: Boolean, count: Int): String = when {
        zh -> zhFactCount.replace("{次数}", count.toString())
        count == 1 -> enFactCountOne
        else -> enFactCount.replace("{count}", count.toString())
    }

    fun generate(
        count: Int,
        maxSeconds: Long,
        absentDays: Int,
        catName: String?,
        lang: String,
        random: Random = Random.Default,
        // 历史存储由调用方注入：默认走 prefs（真机行为不变），测试传 InMemory。
        // 不开口子的话，测试只能落到默认的 Prefs 上，而它在 Android 上需要 Context ——
        // 宿主 JVM 里拿不到，测试直接崩。iOS 走 NSUserDefaults 不需要 Context，
        // 所以这个缺陷在 iOS 上一直不可见，直到启用 Android 宿主测试才暴露。
        store: RecentPicker.HistoryStore = RecentPicker.Prefs,
    ): String {
        val zh = lang == "zh"
        val greeting = RecentPicker.pick(
            if (zh) zhGreeting else enGreeting, "letter_greeting_$lang", random, store,
        ) ?: ""
        val close = RecentPicker.pick(
            if (zh) zhClose else enClose, "letter_close_$lang", random, store,
        ) ?: ""

        val facts = mutableListOf<String>()
        if (random.nextFloat() < P_COUNT) {
            facts += countLine(zh, count)
        }
        if (maxSeconds >= LONG_MIN_SECONDS && random.nextFloat() < P_LONG) {
            val dur = if (zh) "${maxSeconds / 60} 分钟" else "${maxSeconds / 60} minutes"
            facts += (if (zh) zhFactLong else enFactLong)
                .replace("{时长}", dur)
                .replace("{duration}", dur)
        }
        if (absentDays > 0 && random.nextFloat() < P_ABSENT) {
            facts += if (zh) {
                zhAbsent.replace("{缺席}", absentDays.toString())
            } else if (absentDays == 1) {
                enAbsentOne
            } else {
                enAbsent.replace("{absent}", absentDays.toString())
            }
        }
        facts.shuffle(random)

        // 兜底：全都没掷中就写次数，否则会出现一封只有招呼和落款的空信
        if (facts.isEmpty()) {
            facts += countLine(zh, count)
        }

        val idlePool = if (zh) zhIdle else enIdle
        val idle = if (idlePool.isNotEmpty() && random.nextFloat() < P_IDLE) {
            RecentPicker.pick(idlePool, "letter_idle_$lang", random, store)
        } else null

        val body = facts.toMutableList()
        // 闲笔放最前或最后 —— 夹在两条统计中间会显得像插话
        if (idle != null) {
            if (random.nextBoolean()) body.add(0, idle) else body.add(idle)
        }

        val signature = catName?.takeIf { it.isNotBlank() } ?: if (zh) "它" else "me"
        return buildString {
            append(greeting).append('\n').append('\n')
            body.forEach { append(it).append('\n') }
            append('\n').append(close)
            append('\n').append("—— ").append(signature)
        }
    }
}
