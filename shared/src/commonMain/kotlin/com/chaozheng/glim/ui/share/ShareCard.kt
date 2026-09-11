package com.chaozheng.glim.ui.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.drawPawPrint
import kotlin.math.max

/**
 * 可分享的卡片。
 *
 * 为什么要有它：此前所有分享发出去的都是**一行纯文本**
 * （"Glim Focus 🐾 It sat with me while the time passed"）。
 * 看到的人不会因此去下载 —— 这个 app 唯一的零成本获客回路是断的。
 *
 * 一张带猫、带那句日记、带署名的图才有传播价值：
 * 它同时展示了美术、文案和产品名，而这三样正是 Glim 抄不走的部分。
 *
 * 尺寸取 1080×1350（4:5）—— 小红书与 Instagram 的最佳比例，
 * 竖屏信息流里占版面最大。
 */
const val SHARE_CARD_W = 1080
const val SHARE_CARD_H = 1350

/** 渲染器：在 composition 里拿到字体与度量，在 composition 外才能画 */
fun interface ShareCardRenderer {
    /**
     * @param headline 主句（日记那一行，或本次专注的总结）
     * @param footnote 落款下方的小字（日期、时长等），可为空
     */
    fun render(headline: String, footnote: String?): ImageBitmap
}

@Composable
fun rememberShareCardRenderer(
    catImage: ImageBitmap,
    headlineStyle: TextStyle,
    markStyle: TextStyle,
): ShareCardRenderer {
    val layoutDirection = LocalLayoutDirection.current
    val resolver = LocalFontFamilyResolver.current
    // 密度固定为 1：画布是固定的 1080×1350 位图，不是屏幕。
    //
    // 关键在于 measurer 也必须用这个密度。rememberTextMeasurer() 捕获的是
    // 屏幕密度，文字在**测量**阶段就被放大了（3x 设备上 54.sp → 162px，
    // 一行只塞得下三个词，实测过）——只改 CanvasDrawScope 的密度没有用，
    // 因为那时排版已经定死。
    val density = Density(1f)
    val measurer = remember(resolver, layoutDirection) {
        TextMeasurer(
            defaultFontFamilyResolver = resolver,
            defaultDensity = density,
            defaultLayoutDirection = layoutDirection,
        )
    }
    return remember(catImage, headlineStyle, markStyle, measurer) {
        ShareCardRenderer { headline, footnote ->
            val bitmap = ImageBitmap(SHARE_CARD_W, SHARE_CARD_H)
            val canvas = Canvas(bitmap)
            CanvasDrawScope().draw(
                density = density,
                layoutDirection = layoutDirection,
                canvas = canvas,
                size = Size(SHARE_CARD_W.toFloat(), SHARE_CARD_H.toFloat()),
            ) {
                drawShareCard(catImage, headline, footnote, measurer, headlineStyle, markStyle)
            }
            bitmap
        }
    }
}

private fun DrawScope.drawShareCard(
    catImage: ImageBitmap,
    headline: String,
    footnote: String?,
    measurer: TextMeasurer,
    headlineStyle: TextStyle,
    markStyle: TextStyle,
) {
    val w = size.width
    val h = size.height

    // 宣纸底
    drawRect(GlimColors.PaperLight)

    // 猫：等比裁切填满上方区域，不拉伸 —— 水彩被压扁一眼就看得出来
    val artH = h * 0.60f
    val scale = max(w / catImage.width, artH / catImage.height)
    val dw = catImage.width * scale
    val dh = catImage.height * scale
    val canvas = drawContext.canvas
    canvas.save()
    canvas.clipRect(Rect(0f, 0f, w, artH))
    drawImage(
        image = catImage,
        dstOffset = androidx.compose.ui.unit.IntOffset(((w - dw) / 2f).toInt(), ((artH - dh) / 2f).toInt()),
        dstSize = androidx.compose.ui.unit.IntSize(dw.toInt(), dh.toInt()),
    )
    canvas.restore()

    // 图与文字之间一道极淡的分隔，避免水彩边缘直接顶到字
    drawRect(
        color = GlimColors.PaperLight.copy(alpha = 0.0f),
        topLeft = Offset(0f, artH),
        size = Size(w, h - artH),
    )

    val pad = w * 0.10f
    val maxTextW = (w - pad * 2).toInt()

    // 主句：字号按长度退让，长句不至于溢出卡片
    // 画布宽 1080，可用宽度约 864。按字数退让，长句也不至于溢出。
    val headSize = when {
        headline.length <= 20 -> 64f
        headline.length <= 40 -> 54f
        else -> 46f
    }
    val head: TextLayoutResult = measurer.measure(
        text = headline,
        style = headlineStyle.copy(
            fontSize = headSize.sp,
            lineHeight = (headSize * 1.55f).sp,
            color = GlimColors.Ink,
            textAlign = TextAlign.Center,
        ),
        constraints = Constraints(maxWidth = maxTextW),
    )
    val headTop = artH + (h - artH) * 0.16f
    drawText(head, topLeft = Offset((w - head.size.width) / 2f, headTop))

    var y = headTop + head.size.height

    if (!footnote.isNullOrBlank()) {
        val note = measurer.measure(
            text = footnote,
            style = markStyle.copy(
                fontSize = 34.sp,
                color = GlimColors.InkSub,
                textAlign = TextAlign.Center,
            ),
            constraints = Constraints(maxWidth = maxTextW),
        )
        y += h * 0.035f
        drawText(note, topLeft = Offset((w - note.size.width) / 2f, y))
        y += note.size.height
    }

    // 署名：爪印 + Glim Focus。这是整张图里唯一的品牌信息，
    // 放在底部固定位置，不随文字长度浮动。
    val markText = measurer.measure(
        text = "Glim Focus",
        style = markStyle.copy(fontSize = 36.sp, color = GlimColors.CreamOrangeDark),
    )
    val pawSize = w * 0.045f
    val gap = w * 0.022f
    val markW = pawSize + gap + markText.size.width
    val markY = h - h * 0.075f
    drawPawPrint(
        center = Offset((w - markW) / 2f + pawSize / 2f, markY + markText.size.height / 2f),
        sizePx = pawSize,
        color = GlimColors.CreamOrangeDark,
    )
    drawText(markText, topLeft = Offset((w - markW) / 2f + pawSize + gap, markY))
}

/** 供调用方判断卡片是否值得分享（空内容不生成图） */
fun isShareable(headline: String?): Boolean = !headline.isNullOrBlank()
