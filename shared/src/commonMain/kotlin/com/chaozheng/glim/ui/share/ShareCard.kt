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

    // 1. 全局背景：燕麦暖米白棉纸质感
    drawRect(GlimColors.PaperLight)

    // 2. 拍立得相框 (Polaroid Frame)
    // 留出四周拍立得白边：左右各 64px，顶部 70px，底部留白更多作为手写手账区
    val framePaddingX = 64f
    val framePaddingTop = 72f
    val frameW = w - framePaddingX * 2
    val frameH = h - framePaddingTop - 64f

    // 拍立得内底白卡（烤奶白）+ 极细柔和边框
    drawRoundRect(
        color = GlimColors.CardWarm,
        topLeft = Offset(framePaddingX, framePaddingTop),
        size = Size(frameW, frameH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f),
    )
    drawRoundRect(
        color = GlimColors.CardBorderWarm,
        topLeft = Offset(framePaddingX, framePaddingTop),
        size = Size(frameW, frameH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f),
    )

    // 3. 拍立得照片视窗 (Photo Window)
    val photoMargin = 36f
    val photoX = framePaddingX + photoMargin
    val photoY = framePaddingTop + photoMargin
    val photoW = frameW - photoMargin * 2
    val photoH = h * 0.52f

    // 绘制水彩猫咪照片（内凹圆角裁切）
    val canvas = drawContext.canvas
    canvas.save()
    val photoPath = androidx.compose.ui.graphics.Path().apply {
        addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
                left = photoX,
                top = photoY,
                right = photoX + photoW,
                bottom = photoY + photoH,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
            )
        )
    }
    canvas.clipPath(photoPath)

    val scale = max(photoW / catImage.width, photoH / catImage.height)
    val dw = catImage.width * scale
    val dh = catImage.height * scale
    drawImage(
        image = catImage,
        dstOffset = androidx.compose.ui.unit.IntOffset(
            (photoX + (photoW - dw) / 2f).toInt(),
            (photoY + (photoH - dh) / 2f).toInt(),
        ),
        dstSize = androidx.compose.ui.unit.IntSize(dw.toInt(), dh.toInt()),
    )
    canvas.restore()

    // 照片微弱内框线
    drawRoundRect(
        color = GlimColors.Ink.copy(alpha = 0.06f),
        topLeft = Offset(photoX, photoY),
        size = Size(photoW, photoH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f),
    )

    // 4. 和纸胶带装饰（Washi Tape）贴在拍立得相框顶部正中央
    val tapeW = 180f
    val tapeH = 40f
    val tapeX = (w - tapeW) / 2f
    val tapeY = framePaddingTop - tapeH * 0.45f
    drawRoundRect(
        color = GlimColors.WashiOrange,
        topLeft = Offset(tapeX, tapeY),
        size = Size(tapeW, tapeH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f),
    )
    drawRoundRect(
        color = androidx.compose.ui.graphics.Color(0x33FFFFFF),
        topLeft = Offset(tapeX, tapeY),
        size = Size(tapeW, tapeH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f),
    )

    // 5. 拍立得下方手写文本区域 (Journal Area)
    val journalTop = photoY + photoH + 50f
    val pad = w * 0.12f
    val maxTextW = (w - pad * 2).toInt()

    val headSize = when {
        headline.length <= 20 -> 56f
        headline.length <= 40 -> 48f
        else -> 40f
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
    drawText(head, topLeft = Offset((w - head.size.width) / 2f, journalTop))

    var y = journalTop + head.size.height

    if (!footnote.isNullOrBlank()) {
        val note = measurer.measure(
            text = footnote,
            style = markStyle.copy(
                fontSize = 32.sp,
                color = GlimColors.InkSub,
                textAlign = TextAlign.Center,
            ),
            constraints = Constraints(maxWidth = maxTextW),
        )
        y += 28f
        drawText(note, topLeft = Offset((w - note.size.width) / 2f, y))
    }

    // 6. 专属落款印章：猫爪印 + Glim Focus 品牌标记
    val markText = measurer.measure(
        text = "Glim Focus",
        style = markStyle.copy(
            fontSize = 34.sp,
            color = GlimColors.CreamOrangeDark,
            letterSpacing = 1.2.sp,
        ),
    )
    val pawSize = w * 0.042f
    val gap = w * 0.020f
    val markW = pawSize + gap + markText.size.width
    val markY = framePaddingTop + frameH - 72f

    // 猫爪印（带描边质感）
    drawPawPrint(
        center = Offset((w - markW) / 2f + pawSize / 2f, markY + markText.size.height / 2f),
        sizePx = pawSize,
        color = GlimColors.PurrPink.copy(alpha = 0.5f),
        strokeColor = GlimColors.CreamOrangeDark,
        strokeRatio = 0.06f,
    )
    drawText(markText, topLeft = Offset((w - markW) / 2f + pawSize + gap, markY))
}

/** 供调用方判断卡片是否值得分享（空内容不生成图） */
fun isShareable(headline: String?): Boolean = !headline.isNullOrBlank()
