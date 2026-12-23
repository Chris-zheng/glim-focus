package com.chaozheng.glim.ui.skins

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.LocalReduceMotion
import com.chaozheng.glim.design.SparklesOverlay
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.unlock_dialog_go
import com.chaozheng.glim.shared.generated.resources.unlock_dialog_ok
import com.chaozheng.glim.shared.generated.resources.unlock_dialog_title
import com.chaozheng.glim.shared.generated.resources.unlock_dialog_where
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 解锁新皮肤的庆祝层。
 *
 * 此前解锁只在结算页多出一行金色小字，两秒后随页面一起消失 ——
 * 用户拿到了东西却没看见它长什么样，更不知道能拿它做什么，
 * 于是「解锁」这件事既没有兑现感，也没有下一步。
 * 这里补上三件：把皮肤大图摆出来（让奖励可见）、
 * 说清楚在哪儿换装（给出下一步）、留一个直达按钮（把路缩到一步）。
 *
 * **2026-12-23 重做揭晓**。上一版这三件都在，但它们**同时**出现在一个
 * 420ms 的 fade 里，所以拿到稀有皮肤和拿到第二只缅因猫的观感完全一样 ——
 * 东西给到了，仪式没有。现在按 [UnlockReveal] 的时间表分拍揭晓：
 * 先起光晕，再落画框，然后画心自下而上显形并迸出星尘，最后才念出名字。
 * 落定后画心保持极轻微的呼吸，让它是活的。
 *
 * 同时修掉了削掉猫耳朵的画框比例，见 [UNLOCK_ART_ASPECT]。
 */
@Composable
fun SkinUnlockDialog(
    skinId: String,
    onDismiss: () -> Unit,
    onGoToSkins: (() -> Unit)? = null,
) {
    val reduceMotion = LocalReduceMotion.current

    // 揭晓用「经过的毫秒」而不是 0..1 的进度驱动：时间表上写的就是毫秒，
    // 中间少一层换算，读代码时能直接和 UnlockReveal 的常量对上。
    var elapsedMs by remember(skinId) { mutableIntStateOf(0) }
    LaunchedEffect(skinId, reduceMotion) {
        if (reduceMotion) {
            // 减弱动态效果：直接到终态。不是「快进」，是根本不播。
            elapsedMs = UnlockReveal.TotalMs
            return@LaunchedEffect
        }
        elapsedMs = 0
        val clock = Animatable(0f)
        clock.animateTo(
            targetValue = UnlockReveal.TotalMs.toFloat(),
            animationSpec = tween(UnlockReveal.TotalMs, easing = { it }),
        ) { elapsedMs = value.toInt() }
        elapsedMs = UnlockReveal.TotalMs
    }

    val done = elapsedMs >= UnlockReveal.TotalMs
    val scrim = UnlockReveal.progress(UnlockReveal.Scrim, elapsedMs)
    val card = UnlockReveal.CardEasing.transform(UnlockReveal.progress(UnlockReveal.Card, elapsedMs))
    val art = UnlockReveal.ArtEasing.transform(UnlockReveal.progress(UnlockReveal.Art, elapsedMs))
    val glow = UnlockReveal.GlowEasing.transform(UnlockReveal.arc(UnlockReveal.Glow, elapsedMs))
    val burst = UnlockReveal.progress(UnlockReveal.Burst, elapsedMs)
    val name = UnlockReveal.progress(UnlockReveal.Name, elapsedMs)
    val tail = UnlockReveal.progress(UnlockReveal.Tail, elapsedMs)

    // 落定后的呼吸。只在揭晓结束后才起，否则会和入场的 scale 打架。
    val breath = rememberInfiniteTransition(label = "unlockBreath")
    val breathPhase by breath.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "unlockBreathPhase",
    )
    val breathScale = if (done && !reduceMotion) {
        1f + UNLOCK_BREATH_AMPLITUDE * breathPhase
    } else {
        1f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            // 遮罩必须不透明。结算页那个亮橘色的「完成」按钮正好落在
            // 「去哪儿换装」那行字后面，80%/90%/97% 逐档试过都还能看见鬼影 ——
            // 亮度差摆在那里，加不透明度只是把问题缩小，不是解决。
            .background(Color(0xFF181310).copy(alpha = scrim))
            // 点背景：揭晓过程中先跳到终态（别让急性子的人错过画面），
            // 已经揭晓完了才是关闭。不加涟漪，庆祝层上不该有按压反馈。
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (done) onDismiss() else elapsedMs = UnlockReveal.TotalMs },
            ),
        contentAlignment = Alignment.Center,
    ) {
        SparklesOverlay(color = GlimColors.SceneTextGold, modifier = Modifier.fillMaxSize())

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            Text(
                text = stringResource(Res.string.unlock_dialog_title),
                style = MaterialTheme.typography.labelLarge,
                color = GlimColors.SceneTextGold,
                modifier = Modifier.alpha(card),
            )
            Spacer(Modifier.height(14.dp))

            skinImageRes(skinId)?.let { art0 ->
                Box(contentAlignment = Alignment.Center) {
                    UnlockGlow(intensity = glow, widthDp = UNLOCK_ART_WIDTH_DP)
                    UnlockPortrait(
                        skinId = skinId,
                        cardProgress = card,
                        artProgress = art,
                        breathScale = breathScale,
                        artRes = art0,
                    )
                    UnlockSparkBurst(progress = burst, widthDp = UNLOCK_ART_WIDTH_DP)
                }
                Spacer(Modifier.height(16.dp))
            }

            Text(
                text = stringResource(skinNameRes(skinId)),
                style = MaterialTheme.typography.headlineSmall,
                color = GlimColors.SceneTextGold,
                modifier = Modifier
                    .alpha(name)
                    .graphicsLayer { translationY = (1f - name) * 10.dp.toPx() },
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.unlock_dialog_where),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().alpha(tail),
            )
            Spacer(Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.alpha(tail),
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(Res.string.unlock_dialog_ok),
                        color = Color.White.copy(alpha = 0.72f),
                    )
                }
                if (onGoToSkins != null) {
                    TextButton(onClick = onGoToSkins) {
                        Text(
                            text = stringResource(Res.string.unlock_dialog_go),
                            color = GlimColors.SceneTextGold,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 裱起来的画心。
 *
 * 画框比例取自原画（[UNLOCK_ART_ASPECT]）而不是随手定的 220×300，
 * 并且用 `ContentScale.Fit` —— 理由写在 [UNLOCK_ART_ASPECT] 上：
 * 比例对不上时，Fit 留边会被看见并修掉，Crop 吃掉画面不会。
 * 纸底与金色细边把可能的留边收成「卡纸」，而不是窟窿。
 */
@Composable
private fun UnlockPortrait(
    skinId: String,
    cardProgress: Float,
    artProgress: Float,
    breathScale: Float,
    artRes: org.jetbrains.compose.resources.DrawableResource,
) {
    val w = UNLOCK_ART_WIDTH_DP.dp
    val h = skinArtHeightFor(UNLOCK_ART_WIDTH_DP).dp
    Box(
        modifier = Modifier
            .width(w)
            .height(h)
            .graphicsLayer {
                val s = 0.86f + 0.14f * cardProgress
                scaleX = s
                scaleY = s
                alpha = cardProgress
            }
            .clip(RoundedCornerShape(20.dp))
            .background(UNLOCK_MAT)
            .border(1.dp, GlimColors.SceneTextGold.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(artRes),
            contentDescription = stringResource(skinNameRes(skinId)),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = artProgress
                    val s = (1.05f - 0.05f * artProgress) * breathScale
                    scaleX = s
                    scaleY = s
                    translationY = (1f - artProgress) * 18.dp.toPx()
                },
            contentScale = ContentScale.Fit,
        )
    }
}

/** 画框背后涨开又退去的金色光晕 —— 「有东西要来了」的那一拍 */
@Composable
private fun UnlockGlow(intensity: Float, widthDp: Float) {
    if (intensity <= 0.001f) return
    val side = (widthDp * 2.1f).dp
    Canvas(modifier = Modifier.size(side)) {
        val r = size.minDimension / 2f * (0.55f + 0.45f * intensity)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GlimColors.SceneTextGold.copy(alpha = 0.42f * intensity),
                    GlimColors.SceneTextGold.copy(alpha = 0.10f * intensity),
                    Color.Transparent,
                ),
                center = center,
                radius = r,
            ),
            radius = r,
            center = center,
        )
    }
}

/**
 * 画心显形那一刻从中心迸出的星尘，边飞边暗边缩。
 *
 * 和常驻的 [SparklesOverlay] 分开写：那个是环境光，一直在呼吸；
 * 这个是事件，只发生一次。把两者混进一个组件，结果一定是
 * 「要么庆祝层平时就在放烟花，要么解锁时什么都没多」。
 */
@Composable
private fun UnlockSparkBurst(progress: Float, widthDp: Float) {
    if (progress <= 0.001f || progress >= 1f) return
    val reduceMotion = LocalReduceMotion.current
    if (reduceMotion) return
    val density = LocalDensity.current
    // 星尘半径必须按 dp 换算成 px 再交给 drawCircle —— 它收的是**像素**。
    // 第一版直接写了 `3.2f`，在 3× 屏上只有约 1dp，录屏放大 2.6 倍才勉强看见
    // 几粒灰，等于没画。
    val r0 = with(density) { SPARK_RADIUS_DP.dp.toPx() }
    Canvas(modifier = Modifier.size((widthDp * 2.4f).dp)) {
        // 飞行距离取自画布自身而不是写死的 dp：外层 Column 有 32dp 边距，
        // 画布实际会被压窄到屏宽以内，用常量算就会让横向的几颗飞出画布被裁掉。
        val maxR = size.minDimension / 2f * 0.92f
        val eased = 1f - (1f - progress) * (1f - progress)  // 出得快，尾巴慢
        val fade = 1f - progress
        repeat(SPARK_COUNT) { i ->
            // 角度不均匀：均匀分布看起来像一个齿轮，刻意错开才像迸溅
            val a = (i * 2.0 * PI / SPARK_COUNT) + (i % 3) * 0.17
            val reach = maxR * (0.55f + 0.45f * ((i % 4) / 3f)) * eased
            val r = r0 * (1f - 0.5f * progress) * (0.7f + (i % 3) * 0.25f)
            drawCircle(
                color = GlimColors.SceneTextGold.copy(alpha = fade * 0.9f),
                radius = r,
                center = center + Offset(
                    (cos(a) * reach).toFloat(),
                    (sin(a) * reach).toFloat(),
                ),
            )
        }
    }
}

private const val SPARK_COUNT = 14

/** 星尘初始半径（dp）。换算成 px 再画，理由见 [UnlockSparkBurst] */
private const val SPARK_RADIUS_DP = 3.5f

/**
 * 画框卡纸色。
 *
 * 不能用 `GlimColors.PaperDark`（= `NightPaperTheatre.paper` = `0xFF171A23`）——
 * 那是**冷蓝灰**，压在 `0xFF181310` 这块暖近黑的遮罩上，空画框看起来像一个
 * 发青的窟窿，而不是一张等着被填上的卡纸。这里取遮罩同色系、亮度略提一档。
 */
private val UNLOCK_MAT = Color(0xFF241C15)
