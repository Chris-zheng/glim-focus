package com.chaozheng.glim.domain.diary

import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString
import kotlin.random.Random

/**
 * 「最近说过的话先别再说」——日记与灯下信共用的选句器。
 *
 * 为什么不能只记住上一条：
 * 时段类模板每档只有 2 句时，「排除上一条」会让候选只剩 1 条，
 * 于是序列退化成 A、B、A、B 的严格交替。交替比随机**更容易被察觉** ——
 * 人对节奏比对重复更敏感，第三次就能预判下一句是什么。
 * 所以要记住最近若干条，并尽量让剩余候选保持在 2 条以上。
 *
 * 池子实在太小（1~2 条）时无法避免重复，此时退回「最久没用过的那条」，
 * 而不是全池随机 —— 后者有一半概率立刻重复刚说过的话。
 */
object RecentPicker {

    /** 历史最多存这么多条，防止 prefs 里的字符串无限增长 */
    private const val MAX_HISTORY = 8

    /**
     * 记忆深度：池子越大记得越久，但始终给随机留出至少一半的余地，且上限 4。
     *
     * 池 2 → 1（剩 1，无解，靠 LRU 兜底）
     * 池 4 → 1（剩 3）
     * 池 8 → 3（剩 5）
     * 池 12 → 4（剩 8）
     */
    fun recentLimit(poolSize: Int): Int = ((poolSize - 1) / 2).coerceIn(1, 4)

    /** 历史读写。默认走 prefs；测试注入内存实现，避免落到真机 UserDefaults 上串味。 */
    interface HistoryStore {
        fun read(key: String): List<Int>
        fun write(key: String, value: List<Int>)
    }

    object Prefs : HistoryStore {
        override fun read(key: String): List<Int> =
            prefsGetString(key)?.split(',')?.mapNotNull { it.trim().toIntOrNull() } ?: emptyList()

        override fun write(key: String, value: List<Int>) =
            prefsSetString(key, value.joinToString(","))
    }

    class InMemory(private val map: MutableMap<String, List<Int>> = mutableMapOf()) : HistoryStore {
        override fun read(key: String): List<Int> = map[key] ?: emptyList()
        override fun write(key: String, value: List<Int>) { map[key] = value }
    }

    /**
     * 从 [pool] 里挑一条，避开 [historyKey] 记下的最近若干条。
     * 历史按「最近在前」保存，key 按类别分开 —— 全局共用一个 key 的话，
     * 早上→下午→早上时，早上的记录已被下午覆盖，守卫等于失效。
     */
    fun <T> pick(
        pool: List<T>,
        historyKey: String,
        random: Random = Random.Default,
        store: HistoryStore = Prefs,
    ): T? {
        if (pool.isEmpty()) return null
        val history = store.read(historyKey).filter { it in pool.indices }
        val avoid = history.take(recentLimit(pool.size)).toSet()
        val fresh = pool.indices.filterNot { it in avoid }
        val idx = when {
            fresh.isNotEmpty() -> fresh.random(random)
            // 全都刚说过：挑最久没说的那条
            history.isNotEmpty() -> history.last()
            else -> pool.indices.random(random)
        }
        store.write(historyKey, (listOf(idx) + history).distinct().take(MAX_HISTORY))
        return pool[idx]
    }
}
