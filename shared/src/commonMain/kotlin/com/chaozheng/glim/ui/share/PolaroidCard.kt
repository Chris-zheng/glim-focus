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
import com.chaozheng.glim.design.drawArtworkMultiply
import com.chaozheng.glim.design.drawPaperGrain
import com.chaozheng.glim.design.drawPawPrint
import com.chaozheng.glim.design.drawPhotoPaper
import com.chaozheng.glim.design.drawPressedFrame
import com.chaozheng.glim.design.drawStitchLine
import com.chaozheng.glim.design.drawWashiTape
import com.chaozheng.glim.design.rememberPaperGrain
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
    val grain = rememberPaperGrain()
    return remember(catImage, style, stamp, headlineStyle, markStyle, measurer, grain) {
        PolaroidCardRenderer { headline, footnote ->
            val bitmap = ImageBitmap(POLAROID_W, POLAROID_H)
            val canvas = Canvas(bitmap)
            CanvasDrawScope().draw(
                density = density,
                layoutDirection = layoutDirection,
                canvas = canvas,
                size = Size(POLAROID_W.toFloat(), POLAROID_H.toFloat()),
            ) {
                drawPolaroid(catImage, grain, style, stamp, headline, footnote, measurer, headlineStyle, markStyle)
            }
            bitmap
        }
    }
}

private fun DrawScope.drawPolaroid(
    catImage: ImageBitmap,
    grain: ImageBitmap,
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
    val print = parseCardColor(style.printHex)
    val ink = parseCardColor(style.inkHex)
    val subInk = parseCardColor(style.subInkHex)
    val darkPaper = paper.luminanceApprox() < 0.45f

    // ① 台纸（+ 纸纹；深色台纸不铺，见 drawPaperGrain 的说明）
    drawRect(paper)
    drawPaperGrain(grain, alpha = 0.55f, dark = darkPaper)

    // ② 相纸：照片自己的底。白底 artwork 必须落在浅色上叠底才成立。
    //    颗粒感铺在相纸上 —— 深色版式的纸质感全靠这一层
    val win = polaroidWindow(w)
    drawPhotoPaper(win, print)
    drawPaperGrain(grain, rect = win, alpha = 0.6f)

    // ③ 照片：正片叠底 —— 白底被相纸吃掉，水彩落在纸上，没有那块冷白方块
    drawArtworkMultiply(catImage, win)

    // ④ 压痕：不是边框，是相纸被压在台纸上的那道浅影
    drawPressedFrame(
        rect = win,
        color = if (darkPaper) Color(0x33FFFFFF) else Color(0x1A3A3630),
        inset = 5f,
        strokeWidth = 2f,
    )

    // ⑤ 胶片齿孔（film 专用）
    if (style.sprockets) {
        drawSprockets(w, h, ink.copy(alpha = 0.22f))
    }

    // ⑥ 和纸胶带：斜着压住上面两角，像真的把照片贴上去。
    //    每张卡最多两件装饰 —— 胶片版有齿孔，就不再贴胶带
    style.tapeAHex?.let {
        drawWashiTape(
            topLeft = Offset(POLAROID_PAD * 0.4f, POLAROID_PAD * 0.55f),
            width = w * 0.24f,
            height = h * 0.032f,
            degrees = -21f,
            color = parseCardColor(it),
        )
    }
    style.tapeBHex?.let {
        // 旋转是绕 topLeft 转的：靠右放要把宽度和旋转一起算进去，否则会甩出卡片外
        drawWashiTape(
            topLeft = Offset(w - POLAROID_PAD * 1.1f - w * 0.2f, POLAROID_PAD * 0.3f),
            width = w * 0.2f,
            height = h * 0.03f,
            degrees = 13f,
            color = parseCardColor(it),
        )
    }

    val captionTop = win.bottom
    val captionH = h - captionTop
    val maxTextW = (w - POLAROID_PAD * 2.4f).toInt()

    // ⑦ 车缝线：把照片区与手写区分开，代替一条冷冰冰的分隔线
    drawStitchLine(
        start = Offset(POLAROID_PAD * 1.2f, captionTop + captionH * 0.1f),
        length = w - POLAROID_PAD * 2.4f,
        color = subInk.copy(alpha = 0.45f),
        dash = 11f,
        gap = 11f,
        strokeWidth = 2.4f,
    )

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
        val top = captionTop + captionH * 0.26f
        drawText(head, topLeft = Offset((w - head.size.width) / 2f, top))

        if (!footnote.isNullOrBlank()) {
            val note = measurer.measure(
                text = footnote,
                style = markStyle.copy(fontSize = 30.sp, color = subInk, textAlign = TextAlign.Center),
                constraints = Constraints(maxWidth = maxTextW),
            )
            val noteTop = top + head.size.height + captionH * 0.07f
            drawText(note, topLeft = Offset((w - note.size.width) / 2f, noteTop))
        }
    }

    // ⑧ 落款印章：未购买时强制盖（免费版式的代价，也是获客回路本身）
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

/** 粗略亮度：只用来判断这张台纸是深是浅，不需要精确的感知亮度公式 */
private fun Color.luminanceApprox(): Float = red * 0.299f + green * 0.587f + blue * 0.114f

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
