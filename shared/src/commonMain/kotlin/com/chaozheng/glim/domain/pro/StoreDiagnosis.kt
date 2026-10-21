package com.chaozheng.glim.domain.pro

/**
 * 商店连接的**体检结论**。
 *
 * 为什么要专门有这么一层：接 RevenueCat 最常见的故障不是崩溃，而是
 * **「什么都没发生」** —— 付费墙上拿不到价格、按钮永远置灰，而日志里一行错误也没有。
 * 过去几次卡住都是这一类，原因每次都在后台配置里，但症状完全一样，
 * 只能一个个试。
 *
 * 所以这里把「空」拆开：到底是 key 没配、offering 名字不对、package 里没挂商品，
 * 还是商店那边商品还没过审。每个结论都指向《[RevenueCat 配置指南](../../../../../../../docs/06-规划与路线/A-3-RevenueCat配置操作指引.md)》
 * 的某一节 —— 把「不知道为什么是空的」变成「去 §7 把 package 挂上」。
 *
 * 判定全是纯函数，不碰 SDK 类型：这样它能在宿主 JVM 的单测里跑，
 * 不必起一个真的商店。
 */
enum class StoreDiagnosis {

    /** 一切就绪：offering、package、商品都在，价格拿到了 */
    OK,

    /** SDK 还没 configure 成功（key 为空/前缀不对）→ 指南 §11 */
    NOT_CONFIGURED,

    /** 连上了，但一个 offering 都没有 → 后台没建 offering，指南 §7 */
    NO_OFFERINGS,

    /** 有别的 offering，但没有我们要的那个 `default` → 名字对不上，指南 §7 */
    OFFERING_MISSING,

    /** offering 在，但里面没有 `$rc_lifetime` 这个 package → package 没建或没挂商品，指南 §7 */
    PACKAGE_MISSING,

    /**
     * package 在，但商品 ID 与代码里的不是同一个 → 两端商品名字不一致，指南 §2
     */
    PRODUCT_ID_MISMATCH,

    /** 商店侧还查不到这个商品（最常见：ASC 内购还没过审 / Play 商品没 Active）→ 指南 §4、§6 */
    PRODUCT_UNAVAILABLE,

    /** 网络问题，与配置无关 —— 重试即可 */
    NETWORK,

    /** 商店本身的问题（沙盒抽风、Play 服务异常），与配置无关 */
    STORE_PROBLEM,

    /** 凭据问题：Play 服务账号没满 36 小时，或 ASC 内购密钥没传 → 指南 §3、§5 */
    CREDENTIALS,

    /** 没归类的错误 */
    UNKNOWN,
    ;

    /**
     * 设备上能读到的短标识。
     *
     * 内测时是**唯一**能在真机上看出商店断在哪的东西 —— 没有它只能看到
     * 「价格是空的」。《[双端测试包发布步骤](../../../../../../../docs/04-发布与运维/双端测试包发布步骤.md)》§5
     * 与《v1.1 沙盒验收清单》§1 认的就是这个值。
     *
     * 刻意用枚举名而不是翻译过的文案：它要被抄进 issue 和对照表，译了就对不上。
     */
    fun label(): String = name

    /** 是不是「我们自己后台没配对」那一类 —— 这类重试一万次也不会好。 */
    val isConfigIssue: Boolean
        get() = this in setOf(
            NOT_CONFIGURED, NO_OFFERINGS, OFFERING_MISSING,
            PACKAGE_MISSING, PRODUCT_ID_MISMATCH, CREDENTIALS,
        )
}

/**
 * 看 offerings 的结构，判断哪一环断了。
 *
 * @param offeringIds 后台返回的全部 offering 标识
 * @param packageIdsInTarget 目标 offering（[BillingIds.OFFERING]）里的 package 标识；
 *        目标 offering 不存在时传 null
 * @param productIdInPackage 目标 package 里挂着的商品 ID；没挂时传 null
 */
fun diagnoseOfferings(
    offeringIds: Set<String>,
    packageIdsInTarget: Set<String>?,
    productIdInPackage: String?,
): StoreDiagnosis = when {
    offeringIds.isEmpty() -> StoreDiagnosis.NO_OFFERINGS
    packageIdsInTarget == null -> StoreDiagnosis.OFFERING_MISSING
    BillingIds.PACKAGE !in packageIdsInTarget -> StoreDiagnosis.PACKAGE_MISSING
    productIdInPackage == null -> StoreDiagnosis.PACKAGE_MISSING
    productIdInPackage != BillingIds.PRODUCT_ID -> StoreDiagnosis.PRODUCT_ID_MISMATCH
    else -> StoreDiagnosis.OK
}

/**
 * 把 RevenueCat 的错误码归类。
 *
 * 取 `PurchasesErrorCode.code`（Int）而不是枚举本身，为的是让这个函数留在纯层 ——
 * 码值是 RevenueCat 跨端统一的常量，不会随 SDK 小版本变。
 * 对照表：<https://www.revenuecat.com/docs/test-and-launch/errors>
 */
fun diagnoseErrorCode(code: Int): StoreDiagnosis = when (code) {
    2 -> StoreDiagnosis.STORE_PROBLEM            // StoreProblemError
    5 -> StoreDiagnosis.PRODUCT_UNAVAILABLE      // ProductNotAvailableForPurchaseError
    10 -> StoreDiagnosis.NETWORK                 // NetworkError
    11 -> StoreDiagnosis.CREDENTIALS             // InvalidCredentialsError
    23 -> StoreDiagnosis.NOT_CONFIGURED          // ConfigurationError
    else -> StoreDiagnosis.UNKNOWN
}

/**
 * 给**开发者**看的一行诊断（不是给用户的文案）。
 * 用途：自检页、日志、提审前核对。用户侧只会看到按钮能不能点。
 */
fun StoreDiagnosis.developerHint(): String = when (this) {
    StoreDiagnosis.OK -> "商店就绪"
    StoreDiagnosis.NOT_CONFIGURED ->
        "SDK 未配置成功：检查 PurchasesConfig 里两端 public key 是否粘反（指南 §11）"
    StoreDiagnosis.NO_OFFERINGS ->
        "后台没有任何 offering：去 RevenueCat 建 `${BillingIds.OFFERING}`（指南 §7）"
    StoreDiagnosis.OFFERING_MISSING ->
        "没有名为 `${BillingIds.OFFERING}` 的 offering：名字对不上（指南 §7）"
    StoreDiagnosis.PACKAGE_MISSING ->
        "offering 里没有 `${BillingIds.PACKAGE}` package，或 package 没挂商品（指南 §7）"
    StoreDiagnosis.PRODUCT_ID_MISMATCH ->
        "package 挂的商品不是 `${BillingIds.PRODUCT_ID}`：两端商品 ID 必须同名（指南 §2）"
    StoreDiagnosis.PRODUCT_UNAVAILABLE ->
        "商店查不到商品：ASC 内购是否已过审、Play 商品是否 Active（指南 §4、§6）"
    StoreDiagnosis.NETWORK -> "网络错误，与配置无关，重试即可"
    StoreDiagnosis.STORE_PROBLEM -> "商店侧异常（沙盒/Play 服务），与配置无关"
    StoreDiagnosis.CREDENTIALS ->
        "凭据未生效：Play 服务账号是否满 36 小时、ASC 内购密钥是否已上传（指南 §3、§5）"
    StoreDiagnosis.UNKNOWN -> "未归类的错误，看 underlyingErrorMessage"
}
