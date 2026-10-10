package com.chaozheng.glim.domain.pro

import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.util.prefsGetString
import com.chaozheng.glim.util.prefsSetString

/**
 * Pro 权益。**v1.1 的形态是买断：一次购买，永久有效，没有到期。**
 *
 * 为什么推翻原来的「安装起 7 天试用」：
 * 买断没有倒计时。而旧模型 `isPro() = purchased || trialDaysLeft() > 0` 会让新用户
 * 头 7 天看到完整权益、第 8 天突然失去 —— `FeatureFlags` 自己的注释里写明了这是
 * 「主动制造挫败」。买断制下这段逻辑不仅多余，而且有害。
 *
 * **权益不包含任何进度**：皮肤、形态、解锁条件永远只能靠专注时间赚取
 * （《未来开发计划》§二·B「卖环境，不卖猫」）。这里只负责回答「买没买」。
 */

/** 判定抽成纯函数：开关关着时，买没买都不算 Pro。*/
fun proUnlocked(flagEnabled: Boolean, purchased: Boolean): Boolean = flagEnabled && purchased

/**
 * 购买状态的存放处。
 *
 * 抽成接口有两个理由：
 * 1. 单测不能依赖设备 Prefs（Android 侧实现需要 `appContext`，宿主 JVM 上会崩）；
 * 2. T2 接 RevenueCat 后，真正的事实来源是**收据**，Prefs 只是本地镜像 ——
 *    换实现时只替换这一层，上面的判定与 UI 都不用动。
 */
interface EntitlementStore {
    fun isPurchased(): Boolean
    fun setPurchased(purchased: Boolean)
}

/** 生产实现：本地镜像。⚠️ 不是事实来源 —— 冷启动时应由 IAP 层用收据刷新它。*/
object PrefsEntitlementStore : EntitlementStore {
    private const val KEY = "pro_purchased_v1"
    override fun isPurchased(): Boolean = prefsGetString(KEY) == "1"
    override fun setPurchased(purchased: Boolean) = prefsSetString(KEY, if (purchased) "1" else "0")
}

/** 单测用。*/
class InMemoryEntitlementStore(private var purchased: Boolean = false) : EntitlementStore {
    override fun isPurchased(): Boolean = purchased
    override fun setPurchased(purchased: Boolean) {
        this.purchased = purchased
    }
}

object Entitlements {

    /** 可替换，便于单测与 T2 接入 RevenueCat。*/
    var store: EntitlementStore = PrefsEntitlementStore

    /** Pro 是否生效。买断 = 永久，不随时间变化。*/
    fun isPro(): Boolean = proUnlocked(FeatureFlags.PRO_ENABLED, store.isPurchased())

    /**
     * 记录购买成功。由 IAP 层在**购买完成**或**恢复购买**后调用。
     * 买断没有反向操作：退款由平台处理，届时同样经 IAP 层写回 false。
     */
    fun markPurchased(purchased: Boolean = true) = store.setPurchased(purchased)
}
