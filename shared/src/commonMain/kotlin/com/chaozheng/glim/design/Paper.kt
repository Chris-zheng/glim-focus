package com.chaozheng.glim.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas as GfxCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.sin

/**
 * 纸的地基（D0）。
 *
 * 解决的是一个有数值的问题，不是审美偏好：
 * 全部 41 张 artwork 是**白底 JPG**（四角采样 250–255 的中性冷白），
 * 而纸色是 (247,241,232) 的暖白。明度接近、色相不同，再配上 JPG 的硬直角边 ——
 * 任何一张图贴上去都会被读成「方方正正粘在纸上的一块」。
 *
 * 这里提供四件可复用的东西，全部由 Canvas 程序生成：
 * **零美术素材、零包体增加**（见《UI 观感改造方案》§三）。
 *
 *  1. [drawArtworkMultiply] —— 正片叠底贴图：白底被底色直接吃掉
 *  2. [rememberPaperGrain] / [paperGrain] —— 纸纹
 *  3. [PaperCard] —— 纸色分层卡片，替代"纯文字堆在底色上"
 *  4. [drawWashiTape] / [drawStitchLine] / [drawPressedFrame] —— 手账装饰
 */

// ---------------------------------------------------------------- 纸纹

/** 纸纹贴图的边长。64 足够细腻，又小到可以每帧被采样 */
private const val GRAIN_SIZE = 64

/**
 * 程序生成的噪点贴图。一次生成、全局复用。
 *
 * 以白为中心做极轻微的明暗扰动（±3.5%）——乘上去就是纸的颗粒感。
 * 用固定种子的线性同余，保证每次运行纹理一致（否则每次冷启动纸纹都不一样）。
 */
fun noisePaperBitmap(size: Int = GRAIN_SIZE): ImageBitmap {
    val bmp = ImageBitmap(size, size)
    val canvas = GfxCanvas(bmp)
    val paint = Paint()
    var seed = 20261010
    fun rnd(): Float {
        seed = seed * 1664525 + 1013904223
        return ((seed ushr 8) and 0xFFFF) / 65535f
    }
    for (y in 0 until size) {
        for (x in 0 until size) {
            val v = 0.965f + rnd() * 0.035f
            paint.color = Color(red = v, green = v, blue = v * 0.997f, alpha = 1f)
            canvas.drawRect(x.toFloat(), y.toFloat(), x + 1f, y + 1f, paint)
        }
    }
    return bmp
}

@Composable
fun rememberPaperGrain(): ImageBitmap = remember { noisePaperBitmap() }

/**
 * 给一屏铺纸纹。
 *
 * `ImageShader` 默认是 [TileMode.Clamp]，**必须显式传 [TileMode.Repeated]**，
 * 否则 64×64 会被拉满全屏糊成一片（尖峰里踩过）。
 * shader 建在 [drawWithCache] 里：尺寸不变就不重建，每帧只多画一个矩形。
 *
 * @param dark 深色纸：**不铺**。噪点图是以白为中心的，`Screen` 上去会把深色台纸整体洗成灰
 *   （第一版就是这样，夜灯版从墨色变成了中灰）；而 `Multiply` 在暗底上几乎看不见。
 *   深色版式的颗粒感交给它上面那张浅色相纸去表达。
 */
fun Modifier.paperGrain(grain: ImageBitmap, alpha: Float = 0.5f, dark: Boolean = false): Modifier =
    this.drawWithCache {
        val brush = ShaderBrush(ImageShader(grain, TileMode.Repeated, TileMode.Repeated))
        onDrawBehind {
            if (!dark) drawRect(brush = brush, alpha = alpha, blendMode = BlendMode.Multiply)
        }
    }

/** 同样的纸纹，用在自绘的 Canvas 里（出图、卡片内部） */
fun DrawScope.drawPaperGrain(
    grain: ImageBitmap,
    rect: Rect = Rect(Offset.Zero, size),
    alpha: Float = 0.5f,
    dark: Boolean = false,
) {
    if (dark) return
    drawRect(
        brush = ShaderBrush(ImageShader(grain, TileMode.Repeated, TileMode.Repeated)),
        topLeft = rect.topLeft,
        size = rect.size,
        alpha = alpha,
        blendMode = BlendMode.Multiply,
    )
}

// ---------------------------------------------------------------- 贴图

/**
 * 把白底 artwork 画进一个矩形里：等比裁切铺满 + **正片叠底**。
 *
 * 白 × 任何底色 = 底色本身，于是白底消失、水彩的深色部分自然落在纸上。
 * 这是「图片与背景格格不入」的根治，代价只有一个 blendMode 参数。
 *
 * ⚠️ 底色必须比 artwork 的白**暗**才有意义：深色纸上直接叠底会把整张图压黑，
 * 所以深色版式要先给窗口铺一层浅色"相纸"（见 [drawPhotoPaper]）。
 */
fun DrawScope.drawArtworkMultiply(image: ImageBitmap, rect: Rect) {
    val scale = max(rect.width / image.width, rect.height / image.height)
    val dw = image.width * scale
    val dh = image.height * scale
    val canvas = drawContext.canvas
    canvas.save()
    canvas.clipRect(rect)
    drawImage(
        image = image,
        dstOffset = IntOffset(
            (rect.left + (rect.width - dw) / 2f).toInt(),
            (rect.top + (rect.height - dh) / 2f).toInt(),
        ),
        dstSize = IntSize(dw.toInt(), dh.toInt()),
        blendMode = BlendMode.Multiply,
    )
    canvas.restore()
}

/** 相纸：照片窗口自己的底色。浅色版式下≈卡片纸色（无缝），深色版式下像一张贴上去的相片 */
fun DrawScope.drawPhotoPaper(rect: Rect, color: Color) {
    drawRect(color = color, topLeft = rect.topLeft, size = rect.size)
}

// ---------------------------------------------------------------- 手账装饰

/**
 * 和纸胶带：半透明色块 + 细竖纹 + 两端撕口。
 *
 * 为什么不是一个纯色矩形：纯色矩形看起来像一个 UI 色块；
 * 竖纹与撕口是"这是一段被撕下来的胶带"的全部信息量。
 */
fun DrawScope.drawWashiTape(
    topLeft: Offset,
    width: Float,
    height: Float,
    degrees: Float,
    color: Color,
) {
    val canvas = drawContext.canvas
    canvas.save()
    canvas.translate(topLeft.x, topLeft.y)
    canvas.rotate(degrees)
    drawRect(color = color.copy(alpha = 0.72f), size = Size(width, height))
    var x = 0f
    while (x < width) {
        drawLine(
            color = color.copy(alpha = 0.3f),
            start = Offset(x, 0f),
            end = Offset(x, height),
            strokeWidth = 1.5f,
        )
        x += height * 0.22f
    }
    // 两端撕口：正弦起伏，不是整齐的直边
    var y = 0f
    while (y < height) {
        val jag = sin(y * 0.55f) * height * 0.07f
        drawLine(color.copy(alpha = 0.72f), Offset(-jag, y), Offset(0f, y), strokeWidth = 1.6f)
        drawLine(color.copy(alpha = 0.72f), Offset(width, y), Offset(width + jag, y), strokeWidth = 1.6f)
        y += 2f
    }
    canvas.restore()
}

/** 车缝虚线：代替 1px 分隔线。短划 + 间隔，像手账贴纸的走线 */
fun DrawScope.drawStitchLine(
    start: Offset,
    length: Float,
    color: Color,
    dash: Float = 10f,
    gap: Float = 10f,
    strokeWidth: Float = 2.5f,
) {
    var x = start.x
    val end = start.x + length
    while (x < end) {
        drawLine(
            color = color,
            start = Offset(x, start.y),
            end = Offset(minOf(x + dash, end), start.y),
            strokeWidth = strokeWidth,
        )
        x += dash + gap
    }
}

/** 压痕：不是边框，是纸被压过一圈的那道浅影 */
fun DrawScope.drawPressedFrame(rect: Rect, color: Color, inset: Float = 4f, strokeWidth: Float = 2f) {
    drawRect(
        color = color,
        topLeft = Offset(rect.left - inset, rect.top - inset),
        size = Size(rect.width + inset * 2, rect.height + inset * 2),
        style = Stroke(width = strokeWidth),
    )
}

// ---------------------------------------------------------------- 容器

/**
 * 纸色分层卡片。
 *
 * 为什么要有它：主题里定义了 `surfaceContainer*` 三档容器色，而 UI 代码里**一次都没用过**；
 * 唯二两处"卡片底"用的是 `surfaceVariant.copy(alpha=0.3f)`，
 * 而 `surfaceVariant` 本身就是半透明的纸色 —— 纸色叠纸色，等于没画。
 *
 * 这里用比纸色亮一档的实色 + 向下的淡墨投影，而不是 M3 的 `elevation`：
 * M3 的阴影偏硬偏冷，在纸质风格里像塑料片。
 */
@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    corner: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val fill = GlimPaper.cardFill()
    val shadow = GlimPaper.cardShadow()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .drawBehind {
                val r = CornerRadius(corner.toPx())
                drawRoundRect(color = shadow, topLeft = Offset(0f, 6f), size = size, cornerRadius = r)
                drawRoundRect(color = fill, size = size, cornerRadius = r)
            }
            .padding(16.dp),
    ) {
        Column(content = content)
    }
}

/** 纸质层次用到的几个颜色，日/夜各一套 */
object GlimPaper {
    @Composable
    fun cardFill(): Color = if (isDarkPaper()) Color(0xFF2A2F3B) else Color(0xFFFFFBF4)

    @Composable
    fun cardShadow(): Color = if (isDarkPaper()) Color(0x33000000) else Color(0x14000000)

    /** 压痕/车缝用的淡墨 */
    @Composable
    fun hairline(): Color = if (isDarkPaper()) Color(0x33FFFFFF) else Color(0x1A3A3630)

    @Composable
    private fun isDarkPaper(): Boolean =
        androidx.compose.foundation.isSystemInDarkTheme()
}
