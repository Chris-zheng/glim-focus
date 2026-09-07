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

    private val zhGreeting = listOf("你好呀，", "最近好吗？", "嗨，")
    private val enGreeting = listOf("Hello,", "How have you been?", "Hi,")
    private val zhClose = listOf("下周见。", "照顾好自己。", "我在这儿。")
    private val enClose = listOf("See you next week.", "Take care of yourself.", "I'll be here.")

    private const val zhFactCount = "这周你来了{次数}次。"
    private const val enFactCount = "You came by {count} times this week."
    private const val zhFactLong = "这周最久的一次专注，你坐了{时长}。我一直趴在旁边。"
    private const val enFactLong = "Your longest session this week — {duration}. I stayed right beside you."
    private const val zhAbsent = "这周有{缺席}天你没来。没关系的。"
    private const val enAbsent = "You didn't come on {absent} day(s) this week. It's okay."

    // 闲笔：与专注数据无关的日常。TODO(文案): 待《文案扩充草案》定稿后补足到 12 条上下。
    private val zhIdle: List<String> = emptyList()
    private val enIdle: List<String> = emptyList()

    /** 各条出现的概率。次数最高但也不是必然 —— 允许某周的信里一个数字都没有。 */
    private const val P_COUNT = 0.80f
    private const val P_LONG = 0.70f
    private const val P_ABSENT = 0.75f
    private const val P_IDLE = 0.65f

    /** 记录破纪录/长会话的门槛，与日记一致 */
    private const val LONG_MIN_SECONDS = 30L * 60

    fun generate(
        count: Int,
        maxSeconds: Long,
        absentDays: Int,
        catName: String?,
        lang: String,
        random: Random = Random.Default,
    ): String {
        val zh = lang == "zh"
        val greeting = RecentPicker.pick(
            if (zh) zhGreeting else enGreeting, "letter_greeting_$lang", random,
        ) ?: ""
        val close = RecentPicker.pick(
            if (zh) zhClose else enClose, "letter_close_$lang", random,
        ) ?: ""

        val facts = mutableListOf<String>()
        if (random.nextFloat() < P_COUNT) {
            facts += (if (zh) zhFactCount else enFactCount)
                .replace("{次数}", count.toString())
                .replace("{count}", count.toString())
        }
        if (maxSeconds >= LONG_MIN_SECONDS && random.nextFloat() < P_LONG) {
            val dur = if (zh) "${maxSeconds / 60} 分钟" else "${maxSeconds / 60} minutes"
            facts += (if (zh) zhFactLong else enFactLong)
                .replace("{时长}", dur)
                .replace("{duration}", dur)
        }
        if (absentDays > 0 && random.nextFloat() < P_ABSENT) {
            facts += (if (zh) zhAbsent else enAbsent)
                .replace("{缺席}", absentDays.toString())
                .replace("{absent}", absentDays.toString())
        }
        facts.shuffle(random)

        // 兜底：全都没掷中就写次数，否则会出现一封只有招呼和落款的空信
        if (facts.isEmpty()) {
            facts += (if (zh) zhFactCount else enFactCount)
                .replace("{次数}", count.toString())
                .replace("{count}", count.toString())
        }

        val idlePool = if (zh) zhIdle else enIdle
        val idle = if (idlePool.isNotEmpty() && random.nextFloat() < P_IDLE) {
            RecentPicker.pick(idlePool, "letter_idle_$lang", random)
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
