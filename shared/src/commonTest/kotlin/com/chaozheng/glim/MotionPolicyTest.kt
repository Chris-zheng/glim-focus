package com.chaozheng.glim

import com.chaozheng.glim.design.FIXED_GRAPHIC_MAX_FONT_SCALE
import com.chaozheng.glim.design.MotionPolicy
import com.chaozheng.glim.design.clampGraphicFontScale
import com.chaozheng.glim.design.stackCardsAtFontScale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 「减弱动态效果」下的退让策略（P1-5）。
 *
 * 这里的分歧点不是"要不要关动画"，而是**哪些能关、哪些不能**：
 * 呼吸关了猫就像死了，氛围包关了等于让付过钱的人因为开无障碍而少拿东西。
 */
class MotionPolicyTest {

    @Test
    fun 纯装饰的进场动画直接关掉() {
        assertTrue(MotionPolicy.enterEnabled(reduceMotion = false))
        assertFalse(MotionPolicy.enterEnabled(reduceMotion = true))
    }

    @Test
    fun 呼吸降幅但绝不归零() {
        // 彻底静止的猫看起来是死的 —— 呼吸是"它还活着"的唯一信号
        val reduced = MotionPolicy.breathAmplitude(base = 0.025f, reduceMotion = true)
        assertTrue(reduced > 0f, "呼吸振幅不能为 0")
        assertTrue(reduced < 0.01f, "降幅要足够明显：实际 $reduced")
    }

    @Test
    fun 呼吸在未开启时保持原值() {
        assertEquals(0.025f, MotionPolicy.breathAmplitude(0.025f, reduceMotion = false))
        assertEquals(0.05f, MotionPolicy.breathAmplitude(0.05f, reduceMotion = false))
    }

    @Test
    fun 按压只关形变() {
        assertEquals(1f, MotionPolicy.pressScale(0.94f, reduceMotion = true))
        assertEquals(0.94f, MotionPolicy.pressScale(0.94f, reduceMotion = false))
    }

    @Test
    fun 氛围粒子是冻结不是不画() {
        // 买来的内容不能因为开了无障碍就消失
        assertFalse(MotionPolicy.particlesAnimated(reduceMotion = true))
        assertTrue(MotionPolicy.FROZEN_PHASE > 0f && MotionPolicy.FROZEN_PHASE < 1f)
    }

    @Test
    fun 冻结相位不取零() {
        // phase = 0 那一帧雨丝都在顶端、萤火全灭，看起来像没画出来
        assertTrue(MotionPolicy.FROZEN_PHASE >= 0.2f, "实际 ${MotionPolicy.FROZEN_PHASE}")
    }

    @Test
    fun 脉动透明度冻结成中间值() {
        val frozen = MotionPolicy.pulseAlpha(min = 0.16f, max = 0.42f, reduceMotion = true, animated = 0.16f)
        assertEquals(0.29f, frozen, absoluteTolerance = 0.001f)
        // 未开启时用实时动画值，不做任何干预
        assertEquals(0.4f, MotionPolicy.pulseAlpha(0.16f, 0.42f, reduceMotion = false, animated = 0.4f))
    }
}

/**
 * 超大字号下的版式退让（P1-7）。
 *
 * 实测门槛：accessibility 档位下「This week」在三等分宽度里折行，
 * 三张卡高度参差、数字被挤到卡片下沿。
 */
class LargeTextPolicyTest {

    @Test
    fun 常规字号保持横排() {
        assertFalse(stackCardsAtFontScale(1.0f))
        assertFalse(stackCardsAtFontScale(1.35f))
    }

    @Test
    fun 超大字号改竖排() {
        assertTrue(stackCardsAtFontScale(1.7f))
        assertTrue(stackCardsAtFontScale(3.1f)) // iOS accessibility 最大档
    }

    @Test
    fun 固定比例图形里的字号有上限() {
        // 邮戳是个圆，字号无限放大会把圆撑破
        assertEquals(1f, clampGraphicFontScale(0.8f))
        assertEquals(1.2f, clampGraphicFontScale(1.2f))
        assertEquals(FIXED_GRAPHIC_MAX_FONT_SCALE, clampGraphicFontScale(3.1f))
    }

    @Test
    fun 封顶不能太狠() {
        // 完全不放大等于对低视力用户无动于衷；1.3 是"圆还撑得住"的上限
        assertTrue(FIXED_GRAPHIC_MAX_FONT_SCALE >= 1.2f)
    }
}
