package com.chaozheng.glim.ui.paywall

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.analytics.AnalyticsEvents
import com.chaozheng.glim.analytics.analyticsTrack
import com.chaozheng.glim.design.BreathScene
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.domain.activation.ActivationStore
import com.chaozheng.glim.design.drawArtworkMultiply
import com.chaozheng.glim.design.cozy.CozyCard
import com.chaozheng.glim.design.paperDrop
import com.chaozheng.glim.design.drawPawPrint
import org.jetbrains.compose.resources.imageResource
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_ambience
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_ambience_sub
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_card
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_card_sub
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_room
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_room_sub
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_sound
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_sound_sub
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_stamp
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_stamp_sub
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_widget
import com.chaozheng.glim.shared.generated.resources.paywall_benefit_widget_sub
import com.chaozheng.glim.shared.generated.resources.paywall_buy
import com.chaozheng.glim.shared.generated.resources.paywall_close
import com.chaozheng.glim.shared.generated.resources.paywall_floor
import com.chaozheng.glim.shared.generated.resources.paywall_footnote
import com.chaozheng.glim.shared.generated.resources.paywall_promise
import com.chaozheng.glim.shared.generated.resources.paywall_restore
import com.chaozheng.glim.shared.generated.resources.paywall_title
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Glim+ 付费墙（T3）。
 *
 * 文案一个字都不是在这里编的 —— 全部来自定稿
 * 《docs/04-发布与运维/Glim+商店与付费墙文案.md》§三。改文案改那份，别改这里。
 *
 * 四条来自拍板、落在代码里的约束：
 *
 * 1. **不写「解锁全部功能」**：那会把免费版说成残缺品，与整个产品定位相反。
 *    这里只列 Glim+ 真有的三样，不暗示免费版缺了什么。
 * 2. **底线那句必须在**（「不含任何皮肤与成长内容」）：它既是对用户的承诺，
 *    也是对竞品的壁垒 —— 想抄这句就得放弃自己的收入。
 * 3. **价格不写死**：由 [priceText] 从商店/RevenueCat 取本地化价格传进来。
 *    地区价不同、早鸟会结束，写死必然过期。取不到价时按钮退为中性文案，不编一个数字。
 * 4. **购买动作是传进来的**：本屏不认识 RevenueCat。T2 已接好，真实实现由
 *    [com.chaozheng.glim.ui.paywall.PaywallHost] 传进来；商店没就绪时 [onPurchase]
 *    仍为 null，按钮不可点 —— 不做一扇推不开的门。
 */
@Composable
fun PaywallScreen(
    form: Int,
    awakened: Boolean,
    skinId: String,
    /** 从哪一屏来的，进埋点：settlement / settings / … */
    surface: String,
    /** 商店返回的本地化价格，如 "¥28"。取不到就传 null */
    priceText: String? = null,
    /** 购买/恢复的回执，显示在按钮下方。没有要说的就传 null */
    notice: String? = null,
    /** 商店没就绪时为 null：按钮置灰，不可点 */
    onPurchase: (() -> Unit)? = null,
    onRestore: (() -> Unit)? = null,
    onClose: () -> Unit,
) {
    LaunchedEffect(surface) {
        val first = ActivationStore.markFirstPaywallView()
        analyticsTrack(
            AnalyticsEvents.PAYWALL_VIEW,
            mapOf("surface" to surface, "first" to first) + ActivationStore.commonProps(),
        )
        if (first) {
            analyticsTrack(
                AnalyticsEvents.FIRST_PAYWALL_VIEW,
                mapOf("surface" to surface) + ActivationStore.commonProps(),
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(GlimColors.PaperLight)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 顶部整幅猫图：付费墙上也要有猫在呼吸 —— 卖的是这份陪伴的环境，不是一张功能清单。
            // 用相纸 + 正片叠底把白底化掉；夜间主题则是一张被暖光照亮的照片，而不是整块白。
            val heroArt = imageResource(catDisplayImageRes(form, awakened, skinId))
            Box(modifier = Modifier.fillMaxWidth().height(260.dp)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
                ) {
                    drawRect(GlimColors.palette.photoPaper)
                    drawArtworkMultiply(
                        image = heroArt,
                        rect = Rect(0f, 0f, size.width, size.height),
                        // 从上方裁：竖图的中部多半是身体，脸在上三分之一。
                        // 居中裁出来是一截身子 —— 而这是付费墙，它得先看见那张脸。
                        alignTop = true,
                    )
                }
                // 底部渐隐到纸色，图与文字之间不留硬边
                // 羽化：两段渐变而不是一刀切 —— 单段渐变在 0.55 处有明显的起始线（D4）
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0.40f to Color.Transparent,
                            0.78f to GlimColors.PaperLight.copy(alpha = 0.72f),
                            1f to GlimColors.PaperLight,
                        ),
                    ),
                )
            }

            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp)) {
                Text(
                    text = stringResource(Res.string.paywall_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = GlimColors.Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(24.dp))
                // 权益收进一张纸卡（D4）：此前是几组浮在底色上的文字，
                // 看不出它们属于同一件商品。
                // 六条与商店描述「我们不做的事」第一条列的是同一批东西（《v1.1 提交素材包》§2 / §3）；
                // 这里按「环境（氛围·房间·声景）→ 日记卡（版式·落款）→ 桌面」分组排
                CozyCard(modifier = Modifier.fillMaxWidth().paperDrop(0), cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                BenefitRow(
                    title = stringResource(Res.string.paywall_benefit_ambience),
                    sub = stringResource(Res.string.paywall_benefit_ambience_sub),
                )
                // 房间与声景是 #115（Phase 2A/2B）加的，门禁在 RoomCatalog / SoundCatalog 里，
                // 但付费墙文案当时没跟上 —— 买家看不到这两样，而房间是 v1.1 最直观的卖点
                BenefitRow(
                    title = stringResource(Res.string.paywall_benefit_room),
                    sub = stringResource(Res.string.paywall_benefit_room_sub),
                )
                BenefitRow(
                    title = stringResource(Res.string.paywall_benefit_sound),
                    sub = stringResource(Res.string.paywall_benefit_sound_sub),
                )
                BenefitRow(
                    title = stringResource(Res.string.paywall_benefit_card),
                    sub = stringResource(Res.string.paywall_benefit_card_sub),
                )
                BenefitRow(
                    title = stringResource(Res.string.paywall_benefit_stamp),
                    sub = stringResource(Res.string.paywall_benefit_stamp_sub),
                )
                // 小组件在 v1.1 就有了（远端那条线做的），并且已经加上权益门，
                // 所以它现在是可以写进付费墙的真实权益，不再是"未发布功能"
                BenefitRow(
                    title = stringResource(Res.string.paywall_benefit_widget),
                    sub = stringResource(Res.string.paywall_benefit_widget_sub),
                )
                }
                }

                Spacer(Modifier.height(20.dp))
                Text(
                    text = stringResource(Res.string.paywall_promise),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlimColors.CreamOrangeDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.paywall_floor),
                    style = MaterialTheme.typography.bodySmall,
                    color = GlimColors.InkSub,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(28.dp))
                Button(
                    modifier = Modifier.fillMaxWidth().height(54.dp).paperDrop(1),
                    onClick = {
                        analyticsTrack(
                            AnalyticsEvents.PAYWALL_PURCHASE_TAP,
                            mapOf("surface" to surface),
                        )
                        onPurchase?.invoke()
                    },
                    enabled = onPurchase != null,
                ) {
                    // 价格由商店给；取不到就只说动作，绝不编一个数字
                    Text(
                        text = priceText?.let { "${stringResource(Res.string.paywall_buy)} · $it" }
                            ?: stringResource(Res.string.paywall_buy),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                TextButton(
                    onClick = {
                        analyticsTrack(
                            AnalyticsEvents.PAYWALL_RESTORE_TAP,
                            mapOf("surface" to surface),
                        )
                        onRestore?.invoke()
                    },
                    enabled = onRestore != null,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // 恢复购买必须常驻可见：Guideline 3.1.1 的硬要求，不是可选项
                    Text(
                        text = stringResource(Res.string.paywall_restore),
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlimColors.InkSub,
                    )
                }
                // 回执：买成功会直接关掉本屏，所以这里只会出现"恢复到了"
                // 与各类没成功的情况
                notice?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlimColors.CreamOrangeDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.paywall_footnote),
                    style = MaterialTheme.typography.bodySmall,
                    color = GlimColors.InkSub.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(28.dp))
            }
        }

        // 关闭：左上角，始终可达 —— 付费墙必须能一键离开。
        // 半透明圆底 + 深墨字：顶部是整幅水彩，浅色文字在上面会糊掉（第一版就看不见）
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(12.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(GlimColors.CardWarm.copy(alpha = 0.96f))
                .border(0.8.dp, GlimColors.CardBorderWarm, RoundedCornerShape(18.dp)),
        ) {
            TextButton(onClick = onClose) {
                Text(
                    text = stringResource(Res.string.paywall_close),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlimColors.Ink,
                )
            }
        }
    }
}

/** 一条权益：爪印 + 名称 + 一句说明 */
@Composable
private fun BenefitRow(title: String, sub: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(GlimColors.CreamOrangeDark.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.Canvas(Modifier.size(16.dp)) {
                drawPawPrint(
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f),
                    sizePx = size.minDimension,
                    color = GlimColors.CreamOrangeDark,
                )
            }
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = GlimColors.Ink,
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = GlimColors.InkSub,
            )
        }
    }
}

/** 付费墙的圆角容器（从底部抬起时用）——目前两个入口都是全屏，先留一个统一的形状常量 */
internal val PaywallCorner = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
