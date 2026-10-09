package com.chaozheng.glim.ui.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.chaozheng.glim.design.drawPawPrint
import com.chaozheng.glim.domain.card.CardStyle
import com.chaozheng.glim.domain.card.CardStyleCatalog
import kotlin.math.max

/**
 * 拍立得日记卡（3:4）。
 *
 * 与已有的 4:5 [ShareCardRenderer] 并存，分工不同：
 *  - 4:5 是"信息流里占版面最大"的通用卡（成就页周卡仍用它）；
 *  - 3:4 拍立得是**日记那一句**的载体 —— 相纸、窗口、下方留白写字，
 *    形状本身就在说"这是一张被留下来的照片"，而不是一张海报。
 *
 * **基础版式永远免费**（见 `domain/card/CardStyles.kt` 的说明）。
 * 版式与印章由调用方传进来，渲染层不自己查权益 —— 这样出图是纯函数，可预览、可测。
 */
const val POLAROID_W = 1080
const val POLAROID_H = 1440

/** 相纸四边留白（左右上相等，下方更宽 —— 拍立得的比例特征就在这条宽边） */
internal const val POLAROID_PAD = 72f

/** 照片窗口（正方形，贴着左右上留白） */
internal fun polaroidWindow(w: Float = POLAROID_W.toFloat()): Rect {
    val side = w - POLAROID_PAD * 2
    return Rect(POLAROID_PAD, POLAROID_PAD, POLAROID_PAD + side, POLAROID_PAD + side)
}

/**
 * 主句字号按长度退让。
 *
 * 下方留白只有约 430px 高，还要放小字与印章；
 * 日记句子中英文长度差一倍，固定字号必然有一端溢出。
 */
internal fun polaroidHeadlineSize(length: Int): Float = when {
    length <= 16 -> 62f
    length <= 32 -> 52f
    length <= 56 -> 44f
    else -> 38f
}

fun interface PolaroidCardRenderer {
    /**
     * @param headline 日记那一句（空字符串时只出图不写字）
     * @param footnote 下方小字（日期 · 时长），可为空
     */
    fun render(headline: String, footnote: String?): ImageBitmap
}

@Composable
fun rememberPolaroidCardRenderer(
    catImage: ImageBitmap,
    style: CardStyle = CardStyleCatalog.classic,
    stamp: Boolean = true,
    headlineStyle: TextStyle,
    markStyle: TextStyle,
): PolaroidCardRenderer {
    val layoutDirection = LocalLayoutDirection.current
    val resolver = LocalFontFamilyResolver.current
    // 密度固定为 1，且 measurer 必须用同一个密度。
    // 用 rememberTextMeasurer() 会捕获屏幕密度，文字在**测量**阶段就被放大
    // （3x 设备上 54.sp → 162px，一行塞不下几个字），只改 CanvasDrawScope 的密度救不回来。
    // 这个坑 ShareCard 已经踩过一次，这里照抄结论。
    val density = Density(1f)
    val measurer = remember(resolver, layoutDirection) {
        TextMeasurer(
            defaultFontFamilyResolver = resolver,
            defaultDensity = density,
            defaultLayoutDirection = layoutDirection,
        )
    }
    return remember(catImage, style, stamp, headlineStyle, markStyle, measurer) {
        PolaroidCardRenderer { headline, footnote ->
            val bitmap = ImageBitmap(POLAROID_W, POLAROID_H)
            val canvas = Canvas(bitmap)
            CanvasDrawScope().draw(
                density = density,
                layoutDirection = layoutDirection,
                canvas = canvas,
                size = Size(POLAROID_W.toFloat(), POLAROID_H.toFloat()),
            ) {
                drawPolaroid(catImage, style, stamp, headline, footnote, measurer, headlineStyle, markStyle)
            }
            bitmap
        }
    }
}

private fun DrawScope.drawPolaroid(
    catImage: ImageBitmap,
    style: CardStyle,
    stamp: Boolean,
    headline: String,
    footnote: String?,
    measurer: TextMeasurer,
    headlineStyle: TextStyle,
    markStyle: TextStyle,
) {
    val w = size.width
    val h = size.height
    val paper = parseCardColor(style.paperHex)
    val ink = parseCardColor(style.inkHex)
    val subInk = parseCardColor(style.subInkHex)

    drawRect(paper)

    // 照片窗口：等比裁切填满，不拉伸 —— 水彩被压扁一眼就看得出来
    val win = polaroidWindow(w)
    val scale = max(win.width / catImage.width, win.height / catImage.height)
    val dw = catImage.width * scale
    val dh = catImage.height * scale
    val canvas = drawContext.canvas
    canvas.save()
    canvas.clipRect(win)
    drawImage(
        image = catImage,
        dstOffset = IntOffset(
            (win.left + (win.width - dw) / 2f).toInt(),
            (win.top + (win.height - dh) / 2f).toInt(),
        ),
        dstSize = IntSize(dw.toInt(), dh.toInt()),
    )
    canvas.restore()

    // 窗口内一圈极淡的暗边：相纸是压在照片上的，没有这道边会像直接印上去
    drawRect(
        color = Color(0x1A000000),
        topLeft = Offset(win.left, win.top),
        size = Size(win.width, win.height),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f),
    )

    // 胶片齿孔（film 版式）：画在左右两条留白上
    if (style.sprockets) {
        drawSprockets(w, h, ink.copy(alpha = 0.22f))
    }

    val captionTop = win.bottom
    val captionH = h - captionTop
    val maxTextW = (w - POLAROID_PAD * 2.4f).toInt()

    if (headline.isNotBlank()) {
        val size = polaroidHeadlineSize(headline.length)
        val head = measurer.measure(
            text = headline,
            style = headlineStyle.copy(
                fontSize = size.sp,
                lineHeight = (size * 1.45f).sp,
                color = ink,
                textAlign = TextAlign.Center,
            ),
            constraints = Constraints(maxWidth = maxTextW),
        )
        val top = captionTop + captionH * 0.22f
        drawText(head, topLeft = Offset((w - head.size.width) / 2f, top))

        if (!footnote.isNullOrBlank()) {
            val note = measurer.measure(
                text = footnote,
                style = markStyle.copy(fontSize = 30.sp, color = subInk, textAlign = TextAlign.Center),
                constraints = Constraints(maxWidth = maxTextW),
            )
            val noteTop = top + head.size.height + captionH * 0.08f
            drawText(note, topLeft = Offset((w - note.size.width) / 2f, noteTop))
        }
    }

    // 落款印章：未购买时强制盖（这就是免费版式的代价，也是获客回路本身）。
    // 位置固定在右下角，不随文字长度浮动。
    if (stamp) {
        val markText = measurer.measure(
            text = "Glim",
            style = markStyle.copy(fontSize = 28.sp, color = subInk),
        )
        val pawSize = 34f
        val gap = 12f
        val right = w - POLAROID_PAD
        val baseY = h - POLAROID_PAD * 0.62f - markText.size.height
        drawPawPrint(
            center = Offset(right - markText.size.width - gap - pawSize / 2f, baseY + markText.size.height / 2f),
            sizePx = pawSize,
            color = subInk,
        )
        drawText(markText, topLeft = Offset(right - markText.size.width, baseY))
    }
}

/** 胶片齿孔：左右各一列圆角小格 */
private fun DrawScope.drawSprockets(w: Float, h: Float, color: Color) {
    val holeW = POLAROID_PAD * 0.46f
    val holeH = holeW * 0.72f
    val step = holeH * 2.1f
    var y = POLAROID_PAD * 0.5f
    while (y < h - holeH) {
        listOf(POLAROID_PAD * 0.27f - holeW / 2f, w - POLAROID_PAD * 0.27f - holeW / 2f).forEach { x ->
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(holeW, holeH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(holeH * 0.3f),
            )
        }
        y += step
    }
}

/** "#RRGGBB" → Color。认不出就给相纸白：出图永远不能因为一个色值而失败 */
internal fun parseCardColor(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    if (cleaned.length != 6) return Color(0xFFF7F1E8)
    val v = cleaned.toLongOrNull(16) ?: return Color(0xFFF7F1E8)
    return Color(
        red = ((v shr 16) and 0xFF) / 255f,
        green = ((v shr 8) and 0xFF) / 255f,
        blue = (v and 0xFF) / 255f,
        alpha = 1f,
    )
}
