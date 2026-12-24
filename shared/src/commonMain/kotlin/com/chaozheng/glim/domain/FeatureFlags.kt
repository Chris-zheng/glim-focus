package com.chaozheng.glim.domain

/**
 * 范围开关（v1.0 立，v1.1 延用）。
 *
 * 两个开关关掉的是同一类问题：**界面已经存在，但背后没有能工作的东西**。
 * 这种"半成品表面"既是主动制造挫败，也落在 Apple Guideline 2.1（功能不完整）
 * 的打回范围内 —— 审核人员一定会点那个按钮。
 *
 * 打开任一开关前，请确认对应的后端/服务真的可用。
 */
object FeatureFlags {

    /**
     * Pro 付费体系。false 时：不展示 Pro 卡片、不展示超传说皮肤、不展示 PRO 徽章。
     *
     * v1.1 的形态是**买断**（一次购买、永久有效，无试用期）：
     * 购买状态由 [com.chaozheng.glim.domain.pro.Entitlements] 持有，
     * 本开关只决定"Pro 表面要不要露出来"，两者是 and 关系 ——
     * 打开本开关**不等于**用户已购买，它只是让入口和数据露出来；
     * 真正的权益永远以 RevenueCat 的 CustomerInfo 为准。
     *
     * 2026-10-21 打开：RevenueCat 已接入（purchases-kmp 3.14.0，双端 public key 已填，
     * 见 domain/pro/PurchasesConfig.kt），买断商品 lifetime 双端已建
     * （[com.chaozheng.glim.domain.pro.BillingIds.PRODUCT_ID] = glim_plus_lifetime）。
     * 打开后的用途是**双端沙盒购买/恢复验收**与 TestFlight、内测分发。
     *
     * 正式上架前必须回来确认两件事，否则关闭本开关：
     * 1. 双端沙盒购买、恢复购买、退款后权益下掉都已实测通过；
     * 2. 商店的中文 localization 与截图已提交，且价格文案与 store 配置一致。
     *
     * 关闭方式：改回 false 即可，购买状态仍保留在 RevenueCat 与本机
     * （[com.chaozheng.glim.domain.pro.EntitlementsStore]），不会丢。
     */
    const val PRO_ENABLED = true

    /**
     * 设置页 Glim+ 卡下方那行商店诊断（`OK · 商店就绪` / `NO_OFFERINGS · …`）。
     *
     * 它是为**沙盒验收**存在的：真机上没有日志可看，这行是唯一能分辨
     * 「后台没配对」和「代码有 bug」的东西 ——
     * 《[v1.1 沙盒验收清单](../../../../../../../docs/04-发布与运维/v1.1-沙盒验收清单.md)》§1
     * 与《双端测试包发布步骤》§5 第 1 条认的都是这行。
     *
     * **正式上架前置回 false**：给普通用户看一行「OK · 商店就绪」是噪声。
     * 时机就是 [PRO_ENABLED] 注释里那次「回来确认两件事」——两个开关一起过一遍。
     *
     * 为 false 时仍会在**商店真的没就绪**时显示（那时它是在解释价格为什么是空的），
     * 以及调试包里始终显示。
     */
    const val STORE_DIAGNOSIS_ROW = false

    /**
     * 账号与跨端同步。false 时：不展示登录入口与同步状态，设置页其余功能不受影响。
     *
     * 排期：订阅与同步一起推到 v1.2（买断先上，不做"同步靠订阅"的倒挂）。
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

    /**
     * 偶遇 v1（domain/encounter）：极低概率的良性变量奖励。
     *
     * 关掉时产品行为与之前完全一致。开着也**不会发任何通知、不给任何资源** ——
     * 偶遇只改变你这一次打开时看到的画面（见 Encounters.kt 的三条约束）。
     */
    const val ENCOUNTER_V1 = true
}
