package com.chaozheng.glim.ui.paywall

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.chaozheng.glim.domain.pro.ProService
import com.chaozheng.glim.domain.pro.PurchaseOutcome
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.paywall_notice_failed
import com.chaozheng.glim.shared.generated.resources.paywall_notice_nothing_to_restore
import com.chaozheng.glim.shared.generated.resources.paywall_notice_restored
import com.chaozheng.glim.shared.generated.resources.paywall_notice_store_unavailable
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * 把 [PaywallScreen] 接到真实商店上（T2）。
 *
 * 为什么单独一层：付费墙本身刻意不认识 RevenueCat（见 PaywallScreen 的第 4 条约束），
 * 而两个入口（结算页、设置页）都需要同一套「拉价格 / 买 / 恢复 / 回执」逻辑。
 * 写两遍一定会写歪一遍。
 *
 * 商店没就绪时 [PaywallScreen.onPurchase] 传 null，按钮自然置灰 ——
 * 仍然是「一扇明显关着的门」，不是「推不开的门」。
 */
@Composable
fun PaywallHost(
    form: Int,
    awakened: Boolean,
    skinId: String,
    surface: String,
    onClose: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val store by ProService.state.collectAsState()
    var notice by remember { mutableStateOf<String?>(null) }

    // 每次打开付费墙都刷一次：商品可能刚过审，也可能用户刚换了地区
    LaunchedEffect(Unit) { ProService.refresh() }

    val restored = stringResource(Res.string.paywall_notice_restored)
    val nothingToRestore = stringResource(Res.string.paywall_notice_nothing_to_restore)
    val failed = stringResource(Res.string.paywall_notice_failed)
    val unavailable = stringResource(Res.string.paywall_notice_store_unavailable)

    PaywallScreen(
        form = form,
        awakened = awakened,
        skinId = skinId,
        surface = surface,
        priceText = store.priceText,
        notice = notice,
        onPurchase = if (store.ready && !store.busy) {
            {
                notice = null
                scope.launch {
                    when (ProService.purchase()) {
                        // 买成功就直接离开：权益已经生效，让用户看见变化本身
                        PurchaseOutcome.Success -> onClose()
                        // 用户自己关掉了商店弹窗 —— 什么都不该说
                        PurchaseOutcome.Cancelled -> Unit
                        PurchaseOutcome.NothingToRestore -> Unit
                        is PurchaseOutcome.Unavailable -> notice = unavailable
                        is PurchaseOutcome.Failed -> notice = failed
                    }
                }
            }
        } else {
            null
        },
        // 恢复购买必须常驻可点（Guideline 3.1.1）：哪怕价格没拉到，
        // 买过的人也得有办法把权益找回来
        onRestore = if (!store.busy) {
            {
                notice = null
                scope.launch {
                    notice = when (ProService.restore()) {
                        PurchaseOutcome.Success -> restored
                        PurchaseOutcome.NothingToRestore -> nothingToRestore
                        PurchaseOutcome.Cancelled -> null
                        is PurchaseOutcome.Unavailable -> unavailable
                        is PurchaseOutcome.Failed -> failed
                    }
                }
            }
        } else {
            null
        },
        onClose = onClose,
    )
}
