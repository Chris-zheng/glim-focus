package com.chaozheng.glim.domain.beat

import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * 节拍的"已消费"状态。
 *
 * 为什么放 prefs 而不是数据库：发布手册把 DB 迁移列为最危险的一项，
 * 而这里要存的只是"这个一次性内容说过没有"——设备级、可丢、不需要同步。
 * 为一个开关加一张表/一列，等于给每次发版增加一次迁移窗口的风险。
 *
 * 也刻意不存"今天是第几天"之外的任何东西：节拍不记录用户行为，
 * 只记录自己说过什么。
 */
const val KEY_BEATS_CONSUMED = "beats_consumed"

/** 首次使用的 epochDay（节拍天数的锚点） */
const val KEY_BEAT_FIRST_DAY = "beat_first_day"

interface BeatStore {
    /** 已消费的 beat id 列表，形如 "d2_resume,d3_first" */
    fun consumed(): Set<String>
    fun markConsumed(id: String)

    /** 首次使用的 epochDay；没记录过返回 null（由调用方写入今天） */
    fun firstDay(): Long?
    fun setFirstDay(day: Long)
}

object PrefsBeatStore : BeatStore {
    override fun consumed(): Set<String> =
        prefsGetString(KEY_BEATS_CONSUMED)
            ?.split(',')
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            ?: emptySet()

    override fun markConsumed(id: String) {
        val next = consumed() + id
        prefsSetString(KEY_BEATS_CONSUMED, next.joinToString(","))
    }

    override fun firstDay(): Long? = prefsGetString(KEY_BEAT_FIRST_DAY)?.toLongOrNull()

    override fun setFirstDay(day: Long) = prefsSetString(KEY_BEAT_FIRST_DAY, day.toString())
}

/** 单测用：不落真机 prefs */
class InMemoryBeatStore(
    private var first: Long? = null,
    private val consumedIds: MutableSet<String> = mutableSetOf(),
) : BeatStore {
    override fun consumed(): Set<String> = consumedIds.toSet()
    override fun markConsumed(id: String) {
        consumedIds += id
    }

    override fun firstDay(): Long? = first
    override fun setFirstDay(day: Long) {
        first = day
    }
}
