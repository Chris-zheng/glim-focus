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
}
