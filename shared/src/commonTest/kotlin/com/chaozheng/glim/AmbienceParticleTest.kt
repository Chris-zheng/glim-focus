package com.chaozheng.glim

import com.chaozheng.glim.design.hash01
import com.chaozheng.glim.design.particleSpeedSteps
import com.chaozheng.glim.design.particleTravel
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 氛围粒子的**回绕连续性**。
 *
 * 这组测试钉住的是一个真实出现过的缺陷（2026-10-25）：
 * 驱动相位是 `0 → 1` 的 `RepeatMode.Restart`，而粒子位置是
 * `(phase * speed + offset) % 1`。speed 不是整数时，相位回绕那一帧
 * **整层粒子会瞬间位移** —— 雨的周期当时是 1.4 秒，于是每 1.4 秒跳一次，
 * 表现为"说不出哪里不对但很廉价"。
 *
 * 所以速度只能取整数，纵深感改由长度/透明度/线宽/斜率承担。
 * 这一条光看代码很难想起来，必须有测试守着。
 */
class AmbienceParticleTest {

    @Test
    fun 相位回绕时位置连续() {
        // 对每颗粒子：phase=1 的位置必须等于 phase=0 的位置，否则就是一次肉眼可见的跳
        for (i in 0 until 200) {
            val offset = hash01(i, 19)
            for (steps in 1..4) {
                val atStart = particleTravel(0f, steps, offset)
                val atEnd = particleTravel(1f, steps, offset)
                assertTrue(
                    abs(atEnd - atStart) < 1e-4f,
                    "粒子 $i（speed=$steps）回绕处跳了：$atStart → $atEnd",
                )
            }
        }
    }

    @Test
    fun 非整数倍速会跳_这就是当初的bug() {
        // 反向证明：旧实现用 1 + layer * 0.35（中景 1.35、远景 1.70）
        fun old(phase: Float, speed: Float, offset: Float): Float {
            val raw = phase * speed + offset
            return raw - kotlin.math.floor(raw)
        }
        // 位置是环形的（0 和 1 是同一处），所以跳的幅度要按环形距离算
        fun gap(a: Float, b: Float): Float {
            val d = abs(a - b)
            return minOf(d, 1f - d)
        }
        val off = 0.3f
        // 近景（×1.0）当年是连续的，所以问题只出在中景和远景
        assertTrue(gap(old(1f, 1.0f, off), old(0f, 1.0f, off)) < 1e-4f)
        // 中景 ×1.35 → 跳 0.35；远景 ×1.70 → 环形距离 0.30（即 1 - 0.70）
        assertTrue(gap(old(1f, 1.35f, off), old(0f, 1.35f, off)) > 0.25f)
        assertTrue(gap(old(1f, 1.70f, off), old(0f, 1.70f, off)) > 0.25f)
        // 对照：改成整数就不跳了
        assertTrue(gap(old(1f, 2.0f, off), old(0f, 2.0f, off)) < 1e-4f)
    }

    @Test
    fun 速度总是落在1到max之间的整数() {
        for (i in 0 until 500) {
            val s = particleSpeedSteps(i, 2, 3)
            assertTrue(s in 1..3, "粒子 $i 的速度越界：$s")
        }
        // maxSteps = 1 时只能是 1（别除出 0 来）
        for (i in 0 until 50) {
            assertEquals(1, particleSpeedSteps(i, 7, 1))
        }
    }

    @Test
    fun 速度分布不是只有一个值() {
        // 全都挤在同一档等于没有纵深 —— 那是另一种"假"
        val seen = (0 until 200).map { particleSpeedSteps(it, 2, 3) }.toSet()
        assertEquals(setOf(1, 2, 3), seen)
    }

    @Test
    fun 行程始终在0到1内() {
        for (i in 0 until 100) {
            val off = hash01(i, 19)
            var ph = 0f
            while (ph <= 1f) {
                val t = particleTravel(ph, particleSpeedSteps(i, 2, 3), off)
                assertTrue(t >= 0f && t < 1f, "行程越界：$t")
                ph += 0.037f
            }
        }
    }
}
