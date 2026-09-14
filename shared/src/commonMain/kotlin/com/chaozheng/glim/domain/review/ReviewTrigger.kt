package com.chaozheng.glim.domain.review

/**
 * 什么时候才配得上问一次评分。
 *
 * 为什么不是「越早越好」：评分弹窗是我们主动打断用户的一次行为，
 * 与「不打扰」的产品立场冲突。所以这个判断必须同时满足两件事 ——
 * 用户已经真的得到过价值（完成了几次专注、用了不止一天），
 * 以及这一天不是他刚被打断的那一天。
 *
 * 为什么也不能像原来那样等到第一封灯下信（**次周**才生成）：
 * 评分数既是商店排名的输入，也是商店页转化率的输入，而一个零评分的新 app
 * 转化明显更差 —— 等到第 7 天，很可能第一个月连一条评分都攒不到。
 * 灯下信仍然是触发条件之一（那时好感最高），只是不再是唯一的那一个。
 */
const val REVIEW_MIN_COMPLETED = 3

/**
 * 至少跨 2 天。三次专注挤在一个下午不等于「他喜欢这个 app」，
 * 只等于他今天有空。
 */
const val REVIEW_MIN_ACTIVE_DAYS = 2

/**
 * @param completedCount 历史完成制会话数（`countCompleted()`：`settleReason == "completed"`
 *                       且实际时长达到计划时长；长按提前结束是 `ended_early`，不计入）
 * @param activeDays 有专注记录的天数
 * @param hasLetter 是否已经收到过灯下信（最强的那个时机）
 */
fun reviewEligible(completedCount: Int, activeDays: Int, hasLetter: Boolean): Boolean =
    hasLetter || (completedCount >= REVIEW_MIN_COMPLETED && activeDays >= REVIEW_MIN_ACTIVE_DAYS)
