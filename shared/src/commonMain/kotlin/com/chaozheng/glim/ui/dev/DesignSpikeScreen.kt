package com.chaozheng.glim.ui.dev

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as GfxCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.drawPawPrint
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.imageResource
import kotlin.math.max
import kotlin.math.sin

/**
 * 设计尖峰（仅 Debug，从设置页 DEV 区进入）。
 *
 * 回答一个具体问题：《UI 观感改造方案》里提的那几种手法，
 * **在 Compose Multiplatform 上到底能不能做、代价多大**。
 * 不是最终视觉稿，是技术可行性与成本的证据。
 *
 * 验证四项：
 * 1. 纸纹：程序生成一张 64×64 噪点图 → `ImageShader(TileMode.Repeated)` 平铺，
 *    零美术素材、零包体增加
 * 2. **正片叠底贴图**：猫图是白底 JPG，`BlendMode.Multiply` 让白直接被纸色吃掉 ——
 *    这一项是"图片与背景格格不入"的根治，改动只有一个参数
 * 3. 手账装饰：和纸胶带 / 车缝虚线 / 压痕窗口，全是 Canvas 画的，没有新素材
 * 4. 卡片容器：柔和投影 + 纸色分层，替代现在"纯文字堆在底色上"
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun DesignSpikeScreen(onBack: () -> Unit) {
    val cat = imageResource(catDisplayImageRes(1, false, SkinIds.MAINE_COON))
    val grain = remember { noiseBitmap(64) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlimColors.PaperLight)
            .paperGrain(grain)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        TextButton(onClick = onBack) { Text("← 返回") }
        Text("设计尖峰", style = MaterialTheme.typography.headlineSmall, color = GlimColors.Ink)
        Text(
            "纸纹 / 正片叠底 / 手账装饰 / 卡片容器 —— 四项手法的可行性验证",
            style = MaterialTheme.typography.bodySmall,
            color = GlimColors.InkSub,
        )

        Spacer(Modifier.height(16.dp))
        Label("① 贴图方式对照：左＝现状（白底直接贴），右＝正片叠底")
        Row(modifier = Modifier.fillMaxWidth().height(170.dp)) {
            Box(modifier = Modifier.weight(1f).fillMaxSize().clipToBounds()) {
                Canvas(Modifier.fillMaxSize()) { drawCatCover(cat, multiply = false) }
            }
            Spacer(Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f).fillMaxSize().clipToBounds()) {
                Canvas(Modifier.fillMaxSize()) { drawCatCover(cat, multiply = true) }
            }
        }

        Spacer(Modifier.height(20.dp))
        Label("② 日记卡：正片叠底 + 压痕窗口 + 和纸胶带 + 车缝线 + 爪印落款")
        Box(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .align(Alignment.CenterHorizontally)
                .aspectRatio(3f / 4f)
                .clipToBounds(),
        ) {
            Canvas(Modifier.fillMaxSize()) { drawJournalCard(cat, grain) }
        }

        Spacer(Modifier.height(20.dp))
        Label("③ 卡片容器：纸色分层 + 柔和投影（替代纯文字堆在底色上）")
        PaperCard {
            Text("今日专注 48 分钟", style = MaterialTheme.typography.titleMedium, color = GlimColors.Ink)
            Text("相伴 12 个晨昏", style = MaterialTheme.typography.bodySmall, color = GlimColors.InkSub)
        }
        Spacer(Modifier.height(10.dp))
        PaperCard {
            Text("它记得你来过", style = MaterialTheme.typography.titleMedium, color = GlimColors.Ink)
            Text("昨天 21:14 · 阅读 25 分钟", style = MaterialTheme.typography.bodySmall, color = GlimColors.InkSub)
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun Label(t: String) {
    Text(t, style = MaterialTheme.typography.bodySmall, color = GlimColors.CreamOrangeDark)
    Spacer(Modifier.height(6.dp))
}

/** 纸色分层卡片：比底色亮一点 + 一道极淡的投影，纸叠在纸上 */
@Composable
private fun PaperCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .drawBehind {
                // 投影：向下偏移的一层淡墨，不用 elevation（M3 的阴影在纸质风格里偏硬）
                drawRoundRect(
                    color = Color(0x14000000),
                    topLeft = Offset(0f, 6f),
                    size = size,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFFFFFBF4),
                    size = size,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()),
                )
            }
            .padding(16.dp),
    ) {
        Column { content() }
    }
}

/** 纸纹：一张 64×64 噪点图平铺全屏，叠在内容下面 */
private fun Modifier.paperGrain(grain: ImageBitmap): Modifier = this.drawWithCache {
    // shader 只建一次：建在 drawWithCache 里，尺寸不变就不重建
    val brush = ShaderBrush(ImageShader(grain, TileMode.Repeated, TileMode.Repeated))
    onDrawBehind {
        drawRect(brush = brush, alpha = 0.5f, blendMode = BlendMode.Multiply)
    }
}

/**
 * 程序生成噪点图：零素材、零包体。
 * 64×64 一次性生成，之后只是被平铺采样。
 */
private fun noiseBitmap(size: Int): ImageBitmap {
    val bmp = ImageBitmap(size, size)
    val canvas = GfxCanvas(bmp)
    val paint = Paint()
    var seed = 20261010
    fun rnd(): Float {
        seed = (seed * 1664525 + 1013904223)
        return ((seed ushr 8) and 0xFFFF) / 65535f
    }
    for (y in 0 until size) {
        for (x in 0 until size) {
            // 以白为中心的轻微明暗扰动；乘上去就是纸的颗粒
            val v = 0.965f + rnd() * 0.035f
            paint.color = Color(red = v, green = v, blue = v * 0.998f, alpha = 1f)
            canvas.drawRect(x.toFloat(), y.toFloat(), x + 1f, y + 1f, paint)
        }
    }
    return bmp
}

/** 等比裁切铺满；multiply = 白底被下层纸色吃掉 */
private fun DrawScope.drawCatCover(cat: ImageBitmap, multiply: Boolean) {
    if (!multiply) drawRect(GlimColors.PaperLight)
    val scale = max(size.width / cat.width, size.height / cat.height)
    val dw = cat.width * scale
    val dh = cat.height * scale
    drawImage(
        image = cat,
        dstOffset = IntOffset(((size.width - dw) / 2f).toInt(), ((size.height - dh) / 2f).toInt()),
        dstSize = IntSize(dw.toInt(), dh.toInt()),
        blendMode = if (multiply) BlendMode.Multiply else BlendMode.SrcOver,
    )
}

/** 日记卡：所有装饰都是 Canvas 画的，没有一张新素材 */
private fun DrawScope.drawJournalCard(cat: ImageBitmap, grain: ImageBitmap) {
    val w = size.width
    val h = size.height
    drawRect(GlimColors.PaperLight)
    drawRect(
        brush = ShaderBrush(ImageShader(grain, TileMode.Repeated, TileMode.Repeated)),
        alpha = 0.6f,
        blendMode = BlendMode.Multiply,
    )

    val pad = w * 0.075f
    val side = w - pad * 2
    val winTop = pad

    // 照片：正片叠底落在纸上，没有白方块
    val scale = max(side / cat.width, side / cat.height)
    val dw = cat.width * scale
    val dh = cat.height * scale
    drawContext.canvas.save()
    drawContext.canvas.clipRect(
        androidx.compose.ui.geometry.Rect(pad, winTop, pad + side, winTop + side),
    )
    drawImage(
        image = cat,
        dstOffset = IntOffset((pad + (side - dw) / 2f).toInt(), (winTop + (side - dh) / 2f).toInt()),
        dstSize = IntSize(dw.toInt(), dh.toInt()),
        blendMode = BlendMode.Multiply,
    )
    drawContext.canvas.restore()

    // 压痕窗口：不是硬边框，是纸被压过一圈
    drawRect(
        color = Color(0x1A3A3630),
        topLeft = Offset(pad - 4f, winTop - 4f),
        size = Size(side + 8f, side + 8f),
        style = Stroke(width = 2f),
    )

    // 车缝虚线
    val stitchY = winTop + side + h * 0.035f
    var x = pad
    while (x < w - pad) {
        drawLine(
            color = Color(0x553A3630),
            start = Offset(x, stitchY),
            end = Offset(x + 10f, stitchY),
            strokeWidth = 2.5f,
        )
        x += 20f
    }

    // 和纸胶带：两条，斜着压住上面两角
    drawWashiTape(Offset(pad - 18f, winTop - 14f), w * 0.26f, h * 0.035f, -0.36f, Color(0xFFF0CEAA))
    drawWashiTape(Offset(w - pad - w * 0.2f, winTop - 18f), w * 0.26f, h * 0.035f, 0.22f, Color(0xFFC6D8D6))

    // 爪印落款
    drawPawPrint(
        center = Offset(w - pad - 8f, h - pad * 0.7f),
        sizePx = w * 0.05f,
        color = GlimColors.CreamOrangeDark.copy(alpha = 0.9f),
    )
}

/** 和纸胶带：半透明色块 + 细竖纹 + 不规则边 */
private fun DrawScope.drawWashiTape(
    topLeft: Offset,
    tw: Float,
    th: Float,
    radians: Float,
    color: Color,
) {
    drawContext.canvas.save()
    drawContext.canvas.translate(topLeft.x, topLeft.y)
    drawContext.canvas.rotate(radians * 180f / 3.1415926f)
    drawRect(color = color.copy(alpha = 0.72f), size = Size(tw, th))
    var i = 0f
    while (i < tw) {
        drawLine(
            color = color.copy(alpha = 0.35f),
            start = Offset(i, 0f),
            end = Offset(i, th),
            strokeWidth = 1.5f,
        )
        i += 7f
    }
    // 两端撕口：用两段正弦起伏模拟
    var y = 0f
    while (y < th) {
        val jag = sin(y * 0.6f) * 2.5f
        drawLine(color = color.copy(alpha = 0.72f), start = Offset(-jag, y), end = Offset(0f, y), strokeWidth = 1.5f)
        drawLine(color = color.copy(alpha = 0.72f), start = Offset(tw, y), end = Offset(tw + jag, y), strokeWidth = 1.5f)
        y += 2f
    }
    drawContext.canvas.restore()
}

