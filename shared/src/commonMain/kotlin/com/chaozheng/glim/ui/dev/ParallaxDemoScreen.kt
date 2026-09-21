package com.chaozheng.glim.ui.dev

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.ParallaxLayer
import com.chaozheng.glim.design.ParallaxScene
import com.chaozheng.glim.ui.skins.formImageRes
import org.jetbrains.compose.resources.painterResource
import kotlin.math.sin

/**
 * 2.5D 视差 Demo（仅 Debug 构建可见，从设置页 DEV 区进入）。
 *
 * **验证目标是机制与性能，不是最终观感。**
 * 当前素材是「猫 + 背景」烘焙在一张图里的整图，没有分层，
 * 所以这里用「真实水彩整图（远景）+ 程序生成的中景/近景」来演示景深：
 * 远景几乎不动、中景中等、近景跟手最明显。
 * 真正落地需要美术按层出图（猫 / 软垫 / 家具 / 窗 / 光），届时只需替换三层的 content。
 *
 * 评估与选型理由见《未来版本展望》§九。
 */
@Composable
fun ParallaxDemoScreen(onBack: () -> Unit) {
    var fps by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        var frames = 0
        var elapsed = 0L
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            elapsed += now - last
            last = now
            frames++
            if (elapsed >= 1_000_000_000L) {
                fps = frames
                frames = 0
                elapsed = 0
            }
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ParallaxScene(
            modifier = Modifier.fillMaxSize(),
            layers = listOf(
                // 远景：真实水彩整图，几乎不动
                ParallaxLayer(depth = 0.12f) { m ->
                    Image(
                        painter = painterResource(formImageRes(1)),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = m,
                    )
                },
                // 中景：程序生成的窗光斜柱（占位，将来换成美术的「家具/窗」层）
                ParallaxLayer(depth = 0.45f) { m ->
                    Box(
                        m.drawBehind {
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0x00FFFFFF),
                                        Color(0x33FFF0C8),
                                        Color(0x00FFFFFF),
                                    ),
                                    start = Offset(size.width * 0.15f, 0f),
                                    end = Offset(size.width * 0.75f, size.height),
                                ),
                            )
                        },
                    )
                },
                // 近景：浮尘 + 暗角，跟手最明显
                ParallaxLayer(depth = 0.95f) { m ->
                    Box(
                        m.drawBehind {
                            repeat(26) { i ->
                                val x = (sin(i * 12.9898f) * 0.5f + 0.5f) * size.width
                                val y = (sin(i * 78.233f) * 0.5f + 0.5f) * size.height
                                val r = 2.4f + (i % 3) * 2.0f
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.34f + (i % 4) * 0.08f),
                                    radius = r,
                                    center = Offset(x, y),
                                )
                            }
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color.Transparent, Color(0x33000000)),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.maxDimension * 0.62f,
                                ),
                            )
                        },
                    )
                },
            ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TextButton(onClick = onBack) { Text("← 返回") }
            Text(
                text = "视差 Demo · ${fps} fps",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "拖动屏幕看景深；松手弹回，静置时缓慢漂移。\n" +
                    "远景=真实水彩整图，中/近景为程序占位——美术分层出图后替换即可。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            )
        }
    }
}
