package com.chaozheng.glim.domain.pro

import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.util.isDebugBuild
import com.revenuecat.purchases.kmp.LogLevel
import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.PurchasesConfiguration
import com.revenuecat.purchases.kmp.PurchasesDelegate
import com.revenuecat.purchases.kmp.ktx.awaitCustomerInfo
import com.revenuecat.purchases.kmp.ktx.awaitOfferings
import com.revenuecat.purchases.kmp.ktx.awaitPurchase
import com.revenuecat.purchases.kmp.ktx.awaitRestore
import com.revenuecat.purchases.kmp.models.CustomerInfo
import com.revenuecat.purchases.kmp.models.Package
import com.revenuecat.purchases.kmp.models.PurchasesError
import com.revenuecat.purchases.kmp.models.PurchasesException
import com.revenuecat.purchases.kmp.models.PurchasesTransactionException
import com.revenuecat.purchases.kmp.models.StoreProduct
import com.revenuecat.purchases.kmp.models.StoreTransaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 购买通道（T2）。整个 app 里**唯一**认识 RevenueCat 的地方。
 *
 * 分工（A-5 §六·3 定的，别绕过）：
 * - **事实来源是 RevenueCat 的 `customerInfo`**，不是本地 Prefs。
 *   每次拿到 customerInfo 都写回 [Entitlements]，Prefs 只是离线镜像 ——
 *   这样退款、换机、重装都由服务端说话，本地不会留一个"买过"的幽灵。
 * - 付费墙不认识 RevenueCat：它只接 [state] 里的价格和这里的两个 suspend 函数
 *   （[purchase] / [restore]）。
 *
 * 两条刻意的保守选择：
 *
 * 1. **不传 appUserId** → 用 RevenueCat 的匿名 ID。匿名 ID 是**平台绑定**的，
 *    所以 iOS 买的在 Android 恢复不了 —— 这是买断制 + 无账号的固有限制，
 *    不是 bug（指南 §12）。接账号要到 v1.2，届时才 `logIn()`。
 * 2. **不用托管 Paywall**（`purchases-kmp-ui`）：文案与设计必须是 Glim 自己的。
 */
object ProService {

    /**
     * 付费墙要看的全部状态。
     *
     * @param ready 价格拿到了、可以发起购买
     * @param priceText 商店返回的本地化价格（如 "¥28"）。拿不到就是 null，
     *        付费墙会退成中性文案 —— **不编一个数字**
     * @param diagnosis 不 ready 时到底断在哪一环（给开发看，不给用户看）
     * @param busy 正在购买或恢复，按钮应禁用
     */
    data class StoreState(
        val ready: Boolean = false,
        val priceText: String? = null,
        val diagnosis: StoreDiagnosis = StoreDiagnosis.NOT_CONFIGURED,
        val busy: Boolean = false,
    )

    private val _state = MutableStateFlow(StoreState())
    val state: StateFlow<StoreState> = _state.asStateFlow()

    /** 拉到的买断 package，购买时用它（而不是单独 getProducts），这样归因能带上 offering。*/
    private var lifetimePackage: Package? = null

    private var configured = false

    /**
     * 配置 SDK。进程内只做一次，重复调用直接返回。
     *
     * 放在 App 启动而不是进付费墙时才配：offerings 的拉取与缓存是 configure
     * 之后自动开始的，等到用户点开付费墙才配，第一屏必然没有价格。
     */
    fun configureOnce() {
        // 开关关着就不碰商店。
        //
        // 不只是"省事"：configure 一次就会给这台设备建一个匿名 App User ID 并开始
        // 上报。在商品还没过审、付费墙还没露出来的版本里这么做，等于往 RevenueCat
        // 后台灌一批永远不会买的"客户"，之后看转化率全是噪声。
        // 打开 PRO_ENABLED 才是这条链路真正上线的时刻（沙盒验证时就是这么开的）。
        if (!FeatureFlags.PRO_ENABLED) {
            _state.value = StoreState(diagnosis = StoreDiagnosis.NOT_CONFIGURED)
            return
        }
        if (configured || Purchases.isConfigured) {
            configured = true
            return
        }
        val key = purchasesPublicKey()
        val prefix = if (purchasesPlatformName() == "Play") "goog_" else "appl_"
        if (!PurchasesConfig.looksValid(key, prefix)) {
            // key 不对就不要 configure：configure 一个坏 key 不会抛异常，
            // 只会让后面每次请求都静默失败 —— 那正是最难查的那种故障。
            _state.value = StoreState(diagnosis = StoreDiagnosis.NOT_CONFIGURED)
            return
        }
        Purchases.logLevel = if (isDebugBuild) LogLevel.DEBUG else LogLevel.WARN
        Purchases.configure(PurchasesConfiguration.Builder(apiKey = key).build())
        Purchases.sharedInstance.delegate = EntitlementDelegate
        configured = true
    }

    /**
     * 拉一次 offerings + customerInfo，刷新价格与权益。
     *
     * 付费墙打开时调一次、启动时调一次。失败不抛给调用方 —— 诊断结论写进 [state]，
     * 按钮据此置灰。
     */
    suspend fun refresh() {
        configureOnce()
        if (!configured) return

        // 先同步权益：价格拉不到也不该影响"买过的人还是 Pro"
        try {
            syncEntitlement(Purchases.sharedInstance.awaitCustomerInfo())
        } catch (e: PurchasesException) {
            // 权益拉不到就先沿用本地镜像，不要把人降级
        }

        val offerings = try {
            Purchases.sharedInstance.awaitOfferings()
        } catch (e: PurchasesException) {
            _state.value = _state.value.copy(ready = false, diagnosis = e.toDiagnosis())
            return
        }

        val target = offerings[BillingIds.OFFERING]
        val pkg = target?.getPackage(BillingIds.PACKAGE)
        val diagnosis = diagnoseOfferings(
            offeringIds = offerings.all.keys,
            packageIdsInTarget = target?.availablePackages?.map { it.identifier }?.toSet(),
            productIdInPackage = pkg?.storeProduct?.id,
        )

        lifetimePackage = pkg.takeIf { diagnosis == StoreDiagnosis.OK }
        _state.value = StoreState(
            ready = diagnosis == StoreDiagnosis.OK,
            priceText = lifetimePackage?.storeProduct?.price?.formatted,
            diagnosis = diagnosis,
        )
    }

    /**
     * 发起购买。
     *
     * 用户取消**不是失败** —— 它返回 [PurchaseOutcome.Cancelled]，调用方不该弹错误。
     * 这条在 iOS 上尤其重要：取消是正常的浏览行为，弹一个"购买失败"会被当成 bug。
     */
    suspend fun purchase(): PurchaseOutcome {
        configureOnce()
        val pkg = lifetimePackage ?: return PurchaseOutcome.Unavailable(_state.value.diagnosis)
        _state.value = _state.value.copy(busy = true)
        return try {
            val success = Purchases.sharedInstance.awaitPurchase(packageToPurchase = pkg)
            syncEntitlement(success.customerInfo)
            PurchaseOutcome.Success
        } catch (e: PurchasesTransactionException) {
            if (e.userCancelled) PurchaseOutcome.Cancelled
            else PurchaseOutcome.Failed(e.toDiagnosis(), e.message)
        } catch (e: PurchasesException) {
            PurchaseOutcome.Failed(e.toDiagnosis(), e.message)
        } finally {
            _state.value = _state.value.copy(busy = false)
        }
    }

    /**
     * 恢复购买。
     *
     * ⚠️ 匿名 ID 是平台绑定的：在**另一个平台**上买的恢复不回来，这不是故障。
     * 恢复不到时返回 [PurchaseOutcome.NothingToRestore]，由 UI 说一句人话。
     */
    suspend fun restore(): PurchaseOutcome {
        configureOnce()
        if (!configured) return PurchaseOutcome.Unavailable(_state.value.diagnosis)
        _state.value = _state.value.copy(busy = true)
        return try {
            val info = Purchases.sharedInstance.awaitRestore()
            syncEntitlement(info)
            if (isEntitled(info)) PurchaseOutcome.Success else PurchaseOutcome.NothingToRestore
        } catch (e: PurchasesException) {
            PurchaseOutcome.Failed(e.toDiagnosis(), e.message)
        } finally {
            _state.value = _state.value.copy(busy = false)
        }
    }

    /** customerInfo → 本地镜像。买断没有到期，所以只看 isActive。*/
    private fun syncEntitlement(info: CustomerInfo) {
        Entitlements.markPurchased(isEntitled(info))
    }

    private fun isEntitled(info: CustomerInfo): Boolean =
        info.entitlements[BillingIds.ENTITLEMENT]?.isActive == true

    private fun PurchasesException.toDiagnosis(): StoreDiagnosis = diagnoseErrorCode(code.code)

    /**
     * SDK 主动推送 customerInfo 变化时写回权益。
     *
     * 这是退款的唯一入口：平台退款后 RevenueCat 会把 entitlement 置为非活跃，
     * 经这里把本地镜像改回 false。没有这条，退了款的人会一直是 Pro。
     */
    private object EntitlementDelegate : PurchasesDelegate {
        override fun onCustomerInfoUpdated(customerInfo: CustomerInfo) {
            Entitlements.markPurchased(
                customerInfo.entitlements[BillingIds.ENTITLEMENT]?.isActive == true,
            )
        }

        /**
         * App Store 的推广内购（从商店页直接买）。Glim 没有配置推广内购，
         * 但协议要求实现 —— 直接放行，否则这种购买会被静默丢掉。
         */
        override fun onPurchasePromoProduct(
            product: StoreProduct,
            startPurchase: (
                onError: (error: PurchasesError, userCancelled: Boolean) -> Unit,
                onSuccess: (storeTransaction: StoreTransaction, customerInfo: CustomerInfo) -> Unit,
            ) -> Unit,
        ) {
            startPurchase(
                { _, _ -> },
                { _, customerInfo -> onCustomerInfoUpdated(customerInfo) },
            )
        }
    }
}

/** 购买/恢复的结果。**取消与失败是两件事**，不要合并。*/
sealed interface PurchaseOutcome {
    object Success : PurchaseOutcome

    /** 用户自己关掉了商店弹窗 —— 什么都不用说。*/
    object Cancelled : PurchaseOutcome

    /** 恢复成功但这个账号确实没买过（含「在另一个平台买的」）。*/
    object NothingToRestore : PurchaseOutcome

    /** 商店还没就绪，按钮本就不该可点 —— 走到这里说明状态判断漏了。*/
    data class Unavailable(val diagnosis: StoreDiagnosis) : PurchaseOutcome

    data class Failed(val diagnosis: StoreDiagnosis, val message: String?) : PurchaseOutcome
}
