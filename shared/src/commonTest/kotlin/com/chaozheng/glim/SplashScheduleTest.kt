package com.chaozheng.glim

import com.chaozheng.glim.ui.home.shouldShowSplash
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SplashScheduleTest {

    @Test
    fun 首次安装显示() {
        assertTrue(shouldShowSplash(isFirstLaunch = true, gapDays = 0, lastSplashDay = 100L, today = 100L))
    }

    @Test
    fun 同一天第二次打开不显示() {
        assertFalse(shouldShowSplash(isFirstLaunch = false, gapDays = 0, lastSplashDay = 100L, today = 100L))
    }

    @Test
    fun 新的一天第一次打开显示() {
        assertTrue(shouldShowSplash(isFirstLaunch = false, gapDays = 1, lastSplashDay = 100L, today = 101L))
    }

    @Test
    fun 久别回来即使今天看过也显示() {
        assertTrue(shouldShowSplash(isFirstLaunch = false, gapDays = 4, lastSplashDay = 100L, today = 100L))
    }

    @Test
    fun 没有展示记录时显示() {
        assertTrue(shouldShowSplash(isFirstLaunch = false, gapDays = 0, lastSplashDay = null, today = 100L))
    }
}
