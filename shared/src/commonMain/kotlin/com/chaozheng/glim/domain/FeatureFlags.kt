package com.chaozheng.glim.domain

/**
 * v1.0 范围开关。
 *
 * 两个开关关掉的是同一类问题：**界面已经存在，但背后没有能工作的东西**。
 * 这种"半成品表面"既是主动制造挫败，也落在 Apple Guideline 2.1（功能不完整）
 * 的打回范围内 —— 审核人员一定会点那个按钮。
 *
 * 打开任一开关前，请确认对应的后端/服务真的可用。
 */
object FeatureFlags {

    /**
     * Pro 付费体系。false 时：不展示试用倒计时、不展示超传说皮肤、不展示 PRO 徽章。
     *
     * 关闭原因：IAP 未接入，app 内没有任何购买入口。若展示 7 天试用，
     * 用户会在第 8 天失去权益且无处挽回。
     * 打开条件：RevenueCat 接入完成（StoreKit2 + Play Billing + 服务端校验 + 恢复购买）。
     */
    const val PRO_ENABLED = false

    /**
     * 账号与跨端同步。false 时：不展示登录入口与同步状态，设置页其余功能不受影响。
     *
     * 关闭原因：Supabase 后端尚未建表，REST 端点实测返回 401，
     * 登录必然失败。落地页也因此无法宣称"完全离线"。
     * 打开条件：schema_v1.sql 已执行、六张表 RLS 均已启用、Auth 提供商配置完成。
     */
    const val ACCOUNTS_ENABLED = false

    // ---------------- D1–D7 每日节拍（domain/beat） ----------------
    //
    // 每个节拍一个独立开关：这样可以不发新代码逐个放量，也能在某个节拍
    // 文案/时机出问题时只关掉它，而不是回滚整条链路。
    //
    // 放量状态（2026-09-14）：**先开 D2 / D5 / D7** —— 分别对应
    // "降低回归摩擦""目标梯度""被预告过的约会"，是最直接作用于
    // D2 / D5 / D7 留存的三个。D3 / D4 / D6 暂缓：六个一起上就分不清
    // 是哪一个在起作用，先让这三个跑一轮数据再决定下一个开哪个。
    //
    // 全部关闭时产品行为与现在完全一致（主页回退到 tips 轮换）。

    /** D2：打开时的记忆回声 + 一键「和上次一样」 */
    const val BEAT_D2_RESUME = true

    /** D3：今天它学会了一件小事 + 第一小时进度 */
    const val BEAT_D3_FIRST = false

    /** D4：个性化洞察（时段分布） */
    const val BEAT_D4_INSIGHT = false

    /** D5：下一个目标 + 还差多少 */
    const val BEAT_D5_MILESTONE = true

    /** D6：猫的一天（今天的时间线） */
    const val BEAT_D6_DAY = false

    /** D7：第一封灯下信（预约） */
    const val BEAT_D7_LETTER = true
}
