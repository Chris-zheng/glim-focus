package com.chaozheng.glim

import com.chaozheng.glim.design.BreathScene
import com.chaozheng.glim.design.breathSpecFor
import com.chaozheng.glim.design.breathsPerMinute
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 呼吸节奏。
 *
 * 这些数字是会被用户**跟着呼吸**的（专注页用共振频率正是这个原因），
 * 所以不能按动效直觉随手调 —— 边界钉在这里。
 */
class CatBreathTest {

    @Test
    fun 所有场景都在人能跟上的频率区间() {
        // 成人静息 12–20 次/分，睡着的猫更慢。全部取慢档：5–12 次/分（口径＝完整呼吸）
        BreathScene.entries.forEach { scene ->
            val bpm = breathsPerMinute(breathSpecFor(scene))
            assertTrue(bpm in 5f..12f, "$scene 的 $bpm 次/分 超出区间")
        }
    }

    @Test
    fun 不采用外部建议的2400ms() {
        // 2400ms 一次呼吸 = 25 次/分，在一只趴着睡觉的猫身上是"喘"不是呼吸
        BreathScene.entries.forEach { scene ->
            assertTrue(
                breathSpecFor(scene).fullBreathMs >= 5_000L,
                "$scene 的一次呼吸 ${breathSpecFor(scene).fullBreathMs}ms 太快",
            )
        }
    }

    @Test
    fun 振幅不超过百分之五() {
        // 整图缩放超过约 5% 就不像呼吸，像镜头推拉
        BreathScene.entries.forEach { scene ->
            val a = breathSpecFor(scene).amplitude
            assertTrue(a > 0f && a <= 0.05f, "$scene 的振幅 $a 不合适")
        }
    }

    @Test
    fun 待机比专注更慢更轻() {
        val idle = breathSpecFor(BreathScene.HOME_IDLE)
        val rest = breathSpecFor(BreathScene.FOCUS_REST)
        assertTrue(idle.fullBreathMs > rest.fullBreathMs, "首页趴着的猫应该比专注时呼吸更慢")
        assertTrue(idle.amplitude < rest.amplitude, "首页的起伏应该更轻")
    }

    @Test
    fun 冥想最深最慢() {
        val med = breathSpecFor(BreathScene.FOCUS_MEDITATION)
        assertEquals(0.05f, med.amplitude)
        assertEquals(6f, breathsPerMinute(med), "冥想引导应是 6 次/分")
    }

    @Test
    fun 首次专注用共振呼吸频率() {
        // 5.5 次/分是共振呼吸（resonant breathing）的经典值
        val first = breathSpecFor(BreathScene.FOCUS_FIRST)
        assertTrue(breathsPerMinute(first) in 5.4f..5.6f, "实际 ${breathsPerMinute(first)}")
    }

    @Test
    fun 房间比首页略明显() {
        val home = breathSpecFor(BreathScene.HOME_IDLE)
        val room = breathSpecFor(BreathScene.ROOM_SETUP)
        assertTrue(room.amplitude > home.amplitude)
        assertTrue(room.fullBreathMs < home.fullBreathMs)
    }
}
