package com.chaozheng.glim

import com.chaozheng.glim.domain.encounter.EncounterConfig
import com.chaozheng.glim.domain.encounter.EncounterKind
import com.chaozheng.glim.domain.encounter.EncounterTrigger
import com.chaozheng.glim.domain.encounter.pickEncounterKind
import com.chaozheng.glim.domain.encounter.rollEncounter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 偶遇判定。
 *
 * 2% 这种概率靠跑一万次是测不准的，所以随机数由外部掷、判定是纯函数 ——
 * 下面每一条都是确定性的。
 */
class EncounterTest {

    private val p = 0.02f

    @Test
    fun 掷到概率之内就发生() {
        assertTrue(rollEncounter(roll = 0.001f, probability = p, lastDay = null, today = 100L, enabled = true))
    }

    @Test
    fun 掷到概率之外不发生() {
        assertFalse(rollEncounter(roll = 0.02f, probability = p, lastDay = null, today = 100L, enabled = true))
        assertFalse(rollEncounter(roll = 0.9f, probability = p, lastDay = null, today = 100L, enabled = true))
    }

    @Test
    fun 一天至多一次() {
        // 今天已经遇到过：再怎么走运也不再发生 —— 连着撞见两次就不叫偶遇
        assertFalse(rollEncounter(roll = 0f, probability = p, lastDay = 100L, today = 100L, enabled = true))
    }

    @Test
    fun 隔天可以再遇到() {
        assertTrue(rollEncounter(roll = 0f, probability = p, lastDay = 100L, today = 101L, enabled = true))
    }

    @Test
    fun 系统时间调回过去也不刷() {
        // lastDay 在"今天"之后（用户改了时区/时间）：按已遇到处理，不给刷的口子
        assertFalse(rollEncounter(roll = 0f, probability = p, lastDay = 105L, today = 100L, enabled = true))
    }

    @Test
    fun 开关关掉就完全不发生() {
        assertFalse(rollEncounter(roll = 0f, probability = p, lastDay = null, today = 100L, enabled = false))
    }

    @Test
    fun 概率为零的触发点永不发生() {
        // 过路界面（房间）配的就是 0
        assertFalse(rollEncounter(roll = 0f, probability = 0f, lastDay = null, today = 100L, enabled = true))
        assertEquals(0f, EncounterConfig.probabilityOf(EncounterTrigger.ROOM_ENTER))
    }

    @Test
    fun 两个真实触发点都是百分之二() {
        assertEquals(0.02f, EncounterConfig.probabilityOf(EncounterTrigger.APP_OPEN))
        assertEquals(0.02f, EncounterConfig.probabilityOf(EncounterTrigger.SESSION_END))
    }

    @Test
    fun 没有玩耍帧时一律光尘() {
        // 换了皮肤/长大了的猫没有这张帧 —— 不能让人遇到一只别的猫
        assertEquals(EncounterKind.DUST, pickEncounterKind(playFrameAvailable = false, roll = 0f))
        assertEquals(EncounterKind.DUST, pickEncounterKind(playFrameAvailable = false, roll = 0.99f))
    }

    @Test
    fun 有玩耍帧时两种各一半() {
        assertEquals(EncounterKind.PLAY, pickEncounterKind(playFrameAvailable = true, roll = 0.1f))
        assertEquals(EncounterKind.DUST, pickEncounterKind(playFrameAvailable = true, roll = 0.7f))
    }
}
