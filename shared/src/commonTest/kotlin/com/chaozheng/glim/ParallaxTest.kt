package com.chaozheng.glim

import com.chaozheng.glim.design.parallaxCoverScale
import com.chaozheng.glim.design.parallaxShiftPx
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** 2.5D 视差的位移与缩放判定（纯函数，真机上才肉眼可见，必须靠单测钉住） */
class ParallaxTest {

    @Test
    fun 越近的层位移越大() {
        val far = parallaxShiftPx(1f, depth = 0.2f, maxShiftPx = 100f)
        val near = parallaxShiftPx(1f, depth = 0.9f, maxShiftPx = 100f)
        assertTrue(near > far, "近景位移应大于远景：near=$near far=$far")
        assertEquals(20f, far)
        assertEquals(90f, near)
    }

    @Test
    fun 输入与深度都被钳位() {
        assertEquals(100f, parallaxShiftPx(5f, depth = 2f, maxShiftPx = 100f))
        assertEquals(-100f, parallaxShiftPx(-5f, depth = 2f, maxShiftPx = 100f))
        assertEquals(0f, parallaxShiftPx(1f, depth = -1f, maxShiftPx = 100f))
    }

    @Test
    fun 居中输入不产生位移() {
        assertEquals(0f, parallaxShiftPx(0f, depth = 1f, maxShiftPx = 100f))
    }

    @Test
    fun 放大倍数刚好盖住位移量() {
        // 容器 1000px、最大位移 50px、depth=1 → 两侧各需 50px，故放大 1.1 倍
        assertEquals(1.1f, parallaxCoverScale(depth = 1f, maxShiftPx = 50f, sizePx = 1000f))
        // depth 越小需要的放大越少
        assertTrue(parallaxCoverScale(0.2f, 50f, 1000f) < parallaxCoverScale(0.8f, 50f, 1000f))
    }

    @Test
    fun 尺寸未测量时不放大() {
        assertEquals(1f, parallaxCoverScale(depth = 1f, maxShiftPx = 50f, sizePx = 0f))
        assertEquals(1f, parallaxCoverScale(depth = 1f, maxShiftPx = 50f, sizePx = -10f))
    }
}
