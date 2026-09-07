package com.chaozheng.glim.ui.skins

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.SparklesOverlay
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.unlock_dialog_go
import com.chaozheng.glim.shared.generated.resources.unlock_dialog_ok
import com.chaozheng.glim.shared.generated.resources.unlock_dialog_title
import com.chaozheng.glim.shared.generated.resources.unlock_dialog_where
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 解锁新皮肤的庆祝层。
 *
 * 此前解锁只在结算页多出一行金色小字，两秒后随页面一起消失 ——
 * 用户拿到了东西却没看见它长什么样，更不知道能拿它做什么，
 * 于是「解锁」这件事既没有兑现感，也没有下一步。
 *
 * 这里补上三件：把皮肤大图摆出来（让奖励可见）、
 * 说清楚在哪儿换装（给出下一步）、留一个直达按钮（把路缩到一步）。
 */
@Composable
fun SkinUnlockDialog(
    skinId: String,
    onDismiss: () -> Unit,
    onGoToSkins: (() -> Unit)? = null,
) {
    val enter = remember { Animatable(0f) }
    LaunchedEffect(skinId) {
        enter.snapTo(0f)
        enter.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            // 遮罩必须不透明。结算页那个亮橘色的「完成」按钮正好落在
            // 「去哪儿换装」那行字后面，80%/90%/97% 逐档试过都还能看见鬼影 ——
            // 亮度差摆在那里，加不透明度只是把问题缩小，不是解决。
            // 改为跟随入场动画淡到全不透明：既不留鬼影，又不会硬切。
            .background(Color(0xFF181310).copy(alpha = enter.value))
            // 点背景关闭；不加涟漪，庆祝层上不该有按压反馈
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        SparklesOverlay(color = GlimColors.SceneTextGold, modifier = Modifier.fillMaxSize())

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .scale(0.88f + 0.12f * enter.value)
                .alpha(enter.value),
        ) {
            Text(
                text = stringResource(Res.string.unlock_dialog_title),
                style = MaterialTheme.typography.labelLarge,
                color = GlimColors.SceneTextGold,
            )
            Spacer(Modifier.height(14.dp))

            skinImageRes(skinId)?.let { art ->
                Image(
                    painter = painterResource(art),
                    contentDescription = stringResource(skinNameRes(skinId)),
                    modifier = Modifier
                        .width(220.dp)
                        .height(300.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.height(16.dp))
            }

            Text(
                text = stringResource(skinNameRes(skinId)),
                style = MaterialTheme.typography.headlineSmall,
                color = GlimColors.SceneTextGold,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.unlock_dialog_where),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
