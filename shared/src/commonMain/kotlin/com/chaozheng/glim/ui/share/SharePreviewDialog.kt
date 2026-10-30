package com.chaozheng.glim.ui.share

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.cozy.CozyCard
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.share_action
import com.chaozheng.glim.shared.generated.resources.share_cancel
import com.chaozheng.glim.shared.generated.resources.share_format_portrait
import com.chaozheng.glim.shared.generated.resources.share_format_story
import com.chaozheng.glim.shared.generated.resources.share_preview_title
import com.chaozheng.glim.shared.generated.resources.share_theme_day
import com.chaozheng.glim.shared.generated.resources.share_theme_night
import org.jetbrains.compose.resources.stringResource

/**
 * 分享前的预览：能选日/夜、4:5/9:16，看到的就是发出去的。
 *
 * 为什么不让用户直接点“分享”：卡片是产品最重要的传播物，
 * 换了配色和比例却看不见结果，用户不会知道夜间版长什么样。
 */
@Composable
fun SharePreviewDialog(
    render: (ShareTheme, ShareFormat) -> ImageBitmap,
    onShare: (ShareTheme, ShareFormat) -> Unit,
    onDismiss: () -> Unit,
    title: String? = null,
    initialTheme: ShareTheme = if (GlimColors.isNight) ShareTheme.NIGHT else ShareTheme.DAY,
    initialFormat: ShareFormat = ShareFormat.PORTRAIT_4_5,
) {
    var theme by remember { mutableStateOf(initialTheme) }
    var format by remember { mutableStateOf(initialFormat) }
    val preview: ImageBitmap = remember(theme, format) { render(theme, format) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(20.dp).imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            CozyCard(
                modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
                cornerRadius = 24.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = title ?: stringResource(Res.string.share_preview_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = GlimColors.Ink,
                        )
                        TextButton(onClick = onDismiss) {
                            Text(stringResource(Res.string.share_cancel), color = GlimColors.InkSub)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Image(
                        bitmap = preview,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChip(
                            label = stringResource(Res.string.share_theme_day),
                            selected = theme == ShareTheme.DAY,
                            onClick = { theme = ShareTheme.DAY },
                        )
                        OptionChip(
                            label = stringResource(Res.string.share_theme_night),
                            selected = theme == ShareTheme.NIGHT,
                            onClick = { theme = ShareTheme.NIGHT },
                        )
                        Spacer(Modifier.weight(1f))
                        OptionChip(
                            label = stringResource(Res.string.share_format_portrait),
                            selected = format == ShareFormat.PORTRAIT_4_5,
                            onClick = { format = ShareFormat.PORTRAIT_4_5 },
                        )
                        OptionChip(
                            label = stringResource(Res.string.share_format_story),
                            selected = format == ShareFormat.STORY_9_16,
                            onClick = { format = ShareFormat.STORY_9_16 },
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { onShare(theme, format) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                    ) {
                        Text(stringResource(Res.string.share_action))
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) GlimColors.CreamOrange else GlimColors.CardAlt)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) GlimColors.OnAccent else GlimColors.InkSub,
        )
    }
}
