package com.chaozheng.glim.ui.ambience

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.AmbiencePackLayer
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.GlimPaper
import com.chaozheng.glim.design.paperDrop
import com.chaozheng.glim.design.cozy.squishyClick
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.parseAmbienceColor
import com.chaozheng.glim.domain.ambience.AmbienceCatalog
import com.chaozheng.glim.domain.ambience.AmbienceIds
import com.chaozheng.glim.domain.ambience.AmbiencePack
import com.chaozheng.glim.domain.ambience.AmbienceStore
import com.chaozheng.glim.domain.ambience.canSelectAmbience
import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.account_back
import com.chaozheng.glim.shared.generated.resources.ambience_current
import com.chaozheng.glim.shared.generated.resources.ambience_fireflies
import com.chaozheng.glim.shared.generated.resources.ambience_fireflies_sub
import com.chaozheng.glim.shared.generated.resources.ambience_fireplace
import com.chaozheng.glim.shared.generated.resources.ambience_fireplace_sub
import com.chaozheng.glim.shared.generated.resources.ambience_locked
import com.chaozheng.glim.shared.generated.resources.ambience_locked_hint
import com.chaozheng.glim.shared.generated.resources.ambience_none
import com.chaozheng.glim.shared.generated.resources.ambience_none_sub
import com.chaozheng.glim.shared.generated.resources.ambience_rain
import com.chaozheng.glim.shared.generated.resources.ambience_rain_sub
import com.chaozheng.glim.shared.generated.resources.ambience_snow
import com.chaozheng.glim.shared.generated.resources.ambience_snow_sub
import com.chaozheng.glim.shared.generated.resources.ambience_sub
import com.chaozheng.glim.shared.generated.resources.ambience_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * 氛围包选择页。
 *
 * 两个刻意的决定：
 *
 * 1. **锁着的包也要能看、能预览**。只给一行"升级解锁"的字，用户不知道自己错过了什么；
 *    这里点锁着的包会立刻在上方预览里下起雨来，只是不落盘、不生效。
 *    看得见才知道买的是什么 —— 这也是唯一不必"先买后知"的卖法。
 * 2. **没解锁时一切照旧**。本页任何状态都不影响专注：
 *    未购买时生效的永远是"跟随昼夜"（降级判定在 `resolveAmbienceId`）。
 */
@Composable
fun AmbienceScreen(onBack: () -> Unit) {
    val isPro = remember { Entitlements.isPro() }
    var selected by remember { mutableStateOf(AmbienceStore.activeId(isPro)) }
    // 预览中的包：可以是锁着的（试看），与真正生效的 [selected] 分开
    var previewing by remember { mutableStateOf(selected) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        TextButton(onClick = onBack) { Text(stringResource(Res.string.account_back)) }
        Text(
            text = stringResource(Res.string.ambience_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.ambience_sub),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )

        Spacer(Modifier.height(16.dp))
        AmbiencePreview(packId = previewing)

        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.ambience_current, stringResource(nameOf(selected))),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
        )

        Spacer(Modifier.height(12.dp))
        AmbienceCatalog.all.forEachIndexed { index, pack ->
            AmbienceRow(
                index = index,
                pack = pack,
                unlocked = canSelectAmbience(pack, isPro),
                isSelected = pack.id == selected,
                isPreviewing = pack.id == previewing,
                onClick = {
                    previewing = pack.id
                    if (canSelectAmbience(pack, isPro)) {
                        selected = pack.id
                        AmbienceStore.select(pack.id)
                    }
                },
            )
            Spacer(Modifier.height(8.dp))
        }

        if (!isPro) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.ambience_locked_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}

/** 预览窗：一块夜色背景 + 呼吸光 + 氛围层。不放猫 —— 卖的是环境 */
@Composable
private fun AmbiencePreview(packId: String) {
    val pack = AmbienceCatalog.byId(packId) ?: AmbienceCatalog.none
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2B2A33), Color(0xFF14131A)),
                ),
            ),
    ) {
        BreathingGlow(
            intensity = 0.4f,
            glowColor = pack.tintHex?.let { parseAmbienceColor(it) } ?: GlimAmbience.glow(true),
            modifier = Modifier.fillMaxSize(),
        )
        AmbiencePackLayer(pack = pack, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun AmbienceRow(
    index: Int,
    pack: AmbiencePack,
    unlocked: Boolean,
    isSelected: Boolean,
    isPreviewing: Boolean,
    onClick: () -> Unit,
) {
    val border = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isPreviewing -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        else -> Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .paperDrop(index)
            .clip(RoundedCornerShape(16.dp))
            // 此前这里是 surfaceVariant.copy(alpha=0.35f)，而 surfaceVariant 本身就是
            // 半透明的纸色 —— 纸色叠纸色，等于没画，行看起来像浮空文字（D0）
            .background(GlimPaper.cardFill())
            .squishyClick(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 色点：这一包的环境色，比文字更快说明它长什么样
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(pack.tintHex?.let { parseAmbienceColor(it) } ?: GlimAmbience.glow(false)),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(nameOf(pack.id)),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(subOf(pack.id)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            )
        }
        if (!unlocked) {
            Text(
                text = stringResource(Res.string.ambience_locked),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
            )
        } else if (isSelected) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(border),
            )
        }
    }
}

private fun nameOf(id: String): StringResource = when (id) {
    AmbienceIds.RAIN -> Res.string.ambience_rain
    AmbienceIds.SNOW -> Res.string.ambience_snow
    AmbienceIds.FIREFLIES -> Res.string.ambience_fireflies
    AmbienceIds.FIREPLACE -> Res.string.ambience_fireplace
    else -> Res.string.ambience_none
}

private fun subOf(id: String): StringResource = when (id) {
    AmbienceIds.RAIN -> Res.string.ambience_rain_sub
    AmbienceIds.SNOW -> Res.string.ambience_snow_sub
    AmbienceIds.FIREFLIES -> Res.string.ambience_fireflies_sub
    AmbienceIds.FIREPLACE -> Res.string.ambience_fireplace_sub
    else -> Res.string.ambience_none_sub
}
