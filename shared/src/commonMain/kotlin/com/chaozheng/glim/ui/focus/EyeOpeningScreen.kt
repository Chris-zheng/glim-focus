package com.chaozheng.glim.ui.focus

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.cat_eyes_closed
import com.chaozheng.glim.shared.generated.resources.eyeopening_caption
import com.chaozheng.glim.shared.generated.resources.eyeopening_praise
import com.chaozheng.glim.shared.generated.resources.naming_ask
import com.chaozheng.glim.shared.generated.resources.naming_confirm
import com.chaozheng.glim.shared.generated.resources.naming_hint
import com.chaozheng.glim.shared.generated.resources.naming_skip
import com.chaozheng.glim.ui.skins.formImageRes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 睁眼时刻（《UI 视觉设计规范》C4 / 旧版"全产品最重要的 3 秒"）：
 * 首次专注完成后触发——闭眼幼猫停留 → 睁眼渐变（1.8s）+ 暖光渐亮 → 字幕"它睁开了眼"→ 命名框"它等你起名"。
 * 全程无 UI 覆盖，只保留场景本身。
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun EyeOpeningScreen(
    catRepository: CatRepository,
    onFinish: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val darkTheme = isSystemInDarkTheme()

    var phase by remember { mutableStateOf(0) }          // 0 = 闭眼, 1 = 睁眼
    var showNaming by remember { mutableStateOf(false) } // 动画结束后弹命名框
    var name by remember { mutableStateOf("") }

    // 睁眼时刻：闭眼 1.2s → 睁眼渐变 1.8s → 字幕定格 → 命名框
    LaunchedEffect(Unit) {
        delay(1200)
        phase = 1
        delay(2000)
        showNaming = true
    }

    val openAlpha by animateFloatAsState(
        targetValue = if (phase == 1) 1f else 0f,
        animationSpec = tween(durationMillis = 1800),
        label = "openAlpha",
    )
    val glowBoost by animateFloatAsState(
        targetValue = if (phase == 1) 1f else 0.35f,
        animationSpec = tween(durationMillis = 1800),
        label = "glowBoost",
    )

    val finishNaming: () -> Unit = {
        scope.launch {
            val cat = catRepository.getOrCreate()
            if (name.isNotBlank()) {
                // 命名时刻（namedAt）：首次命名记录，纪念日 100/365 天依赖
                catRepository.update(
                    cat.copy(name = name.trim(), namedAt = cat.namedAt ?: com.chaozheng.glim.util.nowMillis())
                )
            }
            onFinish()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 闭眼幼猫 → 睁眼幼猫（渐显）
        Image(
            painter = painterResource(Res.drawable.cat_eyes_closed),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Image(
            painter = painterResource(formImageRes(1)),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = openAlpha,
        )
        BreathingGlow(
            intensity = glowBoost,
            glowColor = GlimAmbience.glow(darkTheme),
            modifier = Modifier.fillMaxSize(),
        )

        // 字幕：它睁开了眼
        if (phase == 1 && !showNaming) {
            Text(
                text = stringResource(Res.string.eyeopening_caption),
                style = MaterialTheme.typography.headlineSmall,
                color = GlimColors.SceneText,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp),
            )
        }

        // 命名框：它等你起名
        if (showNaming) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(Res.string.eyeopening_praise),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(Res.string.naming_ask),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(Res.string.naming_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = finishNaming,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Text(stringResource(Res.string.naming_confirm), style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = finishNaming) {
                    Text(
                        text = stringResource(Res.string.naming_skip),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    )
                }
            }
        }
    }
}
