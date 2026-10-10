package com.chaozheng.glim.ui.card

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.GlimPaper
import com.chaozheng.glim.design.paperDrop
import com.chaozheng.glim.design.cozy.squishyClick
import com.chaozheng.glim.domain.card.CardStyle
import com.chaozheng.glim.domain.card.CardStyleCatalog
import com.chaozheng.glim.domain.card.CardStyleIds
import com.chaozheng.glim.domain.card.CardStyleStore
import com.chaozheng.glim.domain.card.canSelectCardStyle
import com.chaozheng.glim.domain.card.showStamp
import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.account_back
import com.chaozheng.glim.shared.generated.resources.ambience_locked
import com.chaozheng.glim.shared.generated.resources.card_stamp_locked
import com.chaozheng.glim.shared.generated.resources.card_stamp_toggle
import com.chaozheng.glim.shared.generated.resources.card_style_classic
import com.chaozheng.glim.shared.generated.resources.card_style_classic_sub
import com.chaozheng.glim.shared.generated.resources.card_style_film
import com.chaozheng.glim.shared.generated.resources.card_style_film_sub
import com.chaozheng.glim.shared.generated.resources.card_style_kraft
import com.chaozheng.glim.shared.generated.resources.card_style_kraft_sub
import com.chaozheng.glim.shared.generated.resources.card_style_locked_hint
import com.chaozheng.glim.shared.generated.resources.card_style_night
import com.chaozheng.glim.shared.generated.resources.card_style_night_sub
import com.chaozheng.glim.shared.generated.resources.card_style_sub
import com.chaozheng.glim.shared.generated.resources.card_style_title
import com.chaozheng.glim.shared.generated.resources.settlement_words
import com.chaozheng.glim.ui.share.parseCardColor
import com.chaozheng.glim.ui.share.rememberPolaroidCardRenderer
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource

/**
 * 日记卡版式选择页。
 *
 * 预览用的是**真正的出图函数**，不是另画一遍的近似图 ——
 * 否则"预览好看、分享出去不一样"会立刻变成差评。
 * 锁着的版式也能预览（只看不生效），理由同氛围包：看得见才知道买的是什么。
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun CardStyleScreen(
    form: Int,
    awakened: Boolean,
    skinId: String,
    onBack: () -> Unit,
) {
    val isPro = remember { Entitlements.isPro() }
    var selected by remember { mutableStateOf(CardStyleStore.activeId(isPro)) }
    var previewing by remember { mutableStateOf(selected) }
    var wantStamp by remember { mutableStateOf(CardStyleStore.wantStamp()) }

    val previewStyle = CardStyleCatalog.byId(previewing) ?: CardStyleCatalog.classic
    val catImage = imageResource(catDisplayImageRes(form, awakened, skinId))
    val renderer = rememberPolaroidCardRenderer(
        catImage = catImage,
        style = previewStyle,
        stamp = showStamp(isPro, wantStamp),
        headlineStyle = MaterialTheme.typography.titleLarge,
        markStyle = MaterialTheme.typography.bodyMedium,
    )
    val sampleLine = stringResource(Res.string.settlement_words)
    val preview = remember(renderer, sampleLine) { renderer.render(sampleLine, null) }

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
            text = stringResource(Res.string.card_style_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.card_style_sub),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )

        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.62f)
                .align(Alignment.CenterHorizontally)
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
        ) {
            Image(
                bitmap = preview,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }

        Spacer(Modifier.height(16.dp))
        CardStyleCatalog.all.forEachIndexed { index, style ->
            CardStyleRow(
                index = index,
                style = style,
                unlocked = canSelectCardStyle(style, isPro),
                isSelected = style.id == selected,
                isPreviewing = style.id == previewing,
                onClick = {
                    previewing = style.id
                    if (canSelectCardStyle(style, isPro)) {
                        selected = style.id
                        CardStyleStore.select(style.id)
                    }
                },
            )
            Spacer(Modifier.height(8.dp))
        }

        // 印章开关：未购买时锁住并强制开 —— 免费版式的代价写在明面上，不藏
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.width(240.dp)) {
                Text(
                    text = stringResource(Res.string.card_stamp_toggle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (!isPro) {
                    Text(
                        text = stringResource(Res.string.card_stamp_locked),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    )
                }
            }
            Switch(
                checked = showStamp(isPro, wantStamp),
                enabled = isPro,
                onCheckedChange = {
                    wantStamp = it
                    CardStyleStore.setWantStamp(it)
                },
            )
        }

        if (!isPro) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(Res.string.card_style_locked_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun CardStyleRow(
    index: Int,
    style: CardStyle,
    unlocked: Boolean,
    isSelected: Boolean,
    isPreviewing: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .paperDrop(index)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isPreviewing) 1.5.dp else 0.dp,
                color = if (isPreviewing) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else Color.Transparent,
                shape = RoundedCornerShape(16.dp),
            )
            // 同 AmbienceScreen：原来的 surfaceVariant 是半透明纸色，画不出任何东西（D0）
            .background(GlimPaper.cardFill())
            .squishyClick(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 相纸色点：比文字更快说明这一版式长什么样
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(parseCardColor(style.paperHex)),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(nameOf(style.id)),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(subOf(style.id)),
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
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
    }
}

private fun nameOf(id: String): StringResource = when (id) {
    CardStyleIds.NIGHT -> Res.string.card_style_night
    CardStyleIds.KRAFT -> Res.string.card_style_kraft
    CardStyleIds.FILM -> Res.string.card_style_film
    else -> Res.string.card_style_classic
}

private fun subOf(id: String): StringResource = when (id) {
    CardStyleIds.NIGHT -> Res.string.card_style_night_sub
    CardStyleIds.KRAFT -> Res.string.card_style_kraft_sub
    CardStyleIds.FILM -> Res.string.card_style_film_sub
    else -> Res.string.card_style_classic_sub
}
