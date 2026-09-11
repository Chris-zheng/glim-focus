package com.chaozheng.glim

import com.chaozheng.glim.domain.review.REVIEW_MIN_ACTIVE_DAYS
import com.chaozheng.glim.domain.review.REVIEW_MIN_COMPLETED
import com.chaozheng.glim.domain.review.reviewEligible
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 评分时机。
 *
 * 钉住的是两条容易被「顺手放宽」的边界：
 *  - 三次专注挤在一天里不算数（那只是他今天有空）；
 *  - 灯下信一到就直接算数（那是好感最高的时刻，不必再凑次数）。
 * 放宽任何一条都会让弹窗变早，而这是 app 里唯一一次主动打断用户的行为。
 */
class ReviewTriggerTest {

    @Test
    fun `灯下信到手即可问`() {
        assertTrue(reviewEligible(completedCount = 0, activeDays = 0, hasLetter = true))
    }

    @Test
    fun `三次专注且跨两天才问`() {
        assertTrue(reviewEligible(REVIEW_MIN_COMPLETED, REVIEW_MIN_ACTIVE_DAYS, hasLetter = false))
    }

    @Test
    fun `次数不够不问`() {
        assertFalse(reviewEligible(REVIEW_MIN_COMPLETED - 1, activeDays = 5, hasLetter = false))
        assertFalse(reviewEligible(completedCount = 0, activeDays = 0, hasLetter = false))
    }

    @Test
    fun `同一天刷满次数也不问`() {
        assertFalse(reviewEligible(completedCount = 20, activeDays = 1, hasLetter = false))
    }
}
