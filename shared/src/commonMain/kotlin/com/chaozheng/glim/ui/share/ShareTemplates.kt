package com.chaozheng.glim.ui.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.chaozheng.glim.design.DayPaperCut
import com.chaozheng.glim.design.GlimPalette
import com.chaozheng.glim.design.NightPaperTheatre
import com.chaozheng.glim.design.drawArtworkContain
import com.chaozheng.glim.design.drawPaperGrain
import com.chaozheng.glim.design.drawPawPrint
import com.chaozheng.glim.design.drawStitchLine
import com.chaozheng.glim.design.rememberPaperGrain

/**
 * 分享模板 v1：日签 / 周手账 / 里程碑。
 *
 * 设计约束：
 *  - 颜色由 [ShareTheme] 显式传入，不读全局 GlimColors —— 同一份数据可以出日/夜两张；
 *  - 尺寸由 [ShareFormat] 显式传入，4:5 与 9:16 各一套排版；
 *  - 文字用调用方给的 TextStyle（标题=文楷，正文=无衬线），与 App 内一致；
 *  - 白底水彩用“纸色映射”而不是 BlendMode.Multiply，避免 iOS 离屏层把白底留下。
 */
enum class ShareTheme { DAY, NIGHT }

val ShareTheme.palette: GlimPalette
    get() = if (this == ShareTheme.NIGHT) NightPaperTheatre else DayPaperCut

enum class ShareFormat(val width: Int, val height: Int) {
    PORTRAIT_4_5(1080, 1350),
    STORY_9_16(1080, 1920),
}

data class DailyShareData(
    val kicker: String,
    val sentence: String,
    val date: String,
    val catName: String? = null,
)

data class WeeklyShareData(
    val kicker: String,
    val title: String,
    val letter: String?,
    /** 已本地化的一行统计：例如“128 分钟 · 6 次 · 4 天” */
    val stats: String,
    /** 7 个，从最早到最近（今天）；true = 那天来过 */
    val dayMarks: List<Boolean>,
    val catName: String? = null,
)

data class WallpaperShareData(
    val date: String,
    val catName: String? = null,
)

data class WeeklyRecapLine(val date: String, val text: String)

data class WeeklyRecapData(
    val kicker: String,
    val title: String,
    val lines: List<WeeklyRecapLine>,
    val catName: String? = null,
)

data class MilestoneShareData(
    val kicker: String,
    /** 大数字，例如“46” */
    val value: String,
    /** 大数字下的单位，例如“个晨昏” */
    val unit: String,
    /** 已本地化的一行说明 */
    val stats: String,
    val catName: String? = null,
)

fun interface DailyShareRenderer {
    fun render(data: DailyShareData, theme: ShareTheme, format: ShareFormat): ImageBitmap
}

fun interface WeeklyShareRenderer {
    fun render(data: WeeklyShareData, theme: ShareTheme, format: ShareFormat): ImageBitmap
}

fun interface MilestoneShareRenderer {
    fun render(data: MilestoneShareData, theme: ShareTheme, format: ShareFormat): ImageBitmap
}

fun interface WallpaperShareRenderer {
    fun render(data: WallpaperShareData, theme: ShareTheme, format: ShareFormat): ImageBitmap
}

fun interface WeeklyRecapRenderer {
    fun render(data: WeeklyRecapData, theme: ShareTheme, format: ShareFormat): ImageBitmap
}

@Composable
fun rememberDailyShareRenderer(
    catImage: ImageBitmap,
    titleStyle: TextStyle,
    bodyStyle: TextStyle,
): DailyShareRenderer {
    val tools = rememberShareRenderTools(titleStyle, bodyStyle)
    return remember(catImage, tools) {
        DailyShareRenderer { data, theme, format ->
            tools.render(format) { drawDaily(catImage, tools, data, theme.palette, format) }
        }
    }
}

@Composable
fun rememberWeeklyShareRenderer(
    catImage: ImageBitmap,
    titleStyle: TextStyle,
    bodyStyle: TextStyle,
): WeeklyShareRenderer {
    val tools = rememberShareRenderTools(titleStyle, bodyStyle)
    return remember(catImage, tools) {
        WeeklyShareRenderer { data, theme, format ->
            tools.render(format) { drawWeekly(catImage, tools, data, theme.palette, format) }
        }
    }
}

@Composable
fun rememberMilestoneShareRenderer(
    catImage: ImageBitmap,
    titleStyle: TextStyle,
    bodyStyle: TextStyle,
): MilestoneShareRenderer {
    val tools = rememberShareRenderTools(titleStyle, bodyStyle)
    return remember(catImage, tools) {
        MilestoneShareRenderer { data, theme, format ->
            tools.render(format) { drawMilestone(catImage, tools, data, theme.palette, format) }
        }
    }
}

@Composable
fun rememberWallpaperShareRenderer(
    catImage: ImageBitmap,
    titleStyle: TextStyle,
    bodyStyle: TextStyle,
): WallpaperShareRenderer {
    val tools = rememberShareRenderTools(titleStyle, bodyStyle)
    return remember(catImage, tools) {
        WallpaperShareRenderer { data, theme, format ->
            tools.render(format) { drawWallpaper(catImage, tools, data, theme.palette, format) }
        }
    }
}

@Composable
fun rememberWeeklyRecapRenderer(
    catImage: ImageBitmap,
    titleStyle: TextStyle,
    bodyStyle: TextStyle,
): WeeklyRecapRenderer {
    val tools = rememberShareRenderTools(titleStyle, bodyStyle)
    return remember(catImage, tools) {
        WeeklyRecapRenderer { data, theme, format ->
            tools.render(format) { drawWeeklyRecap(catImage, tools, data, theme.palette, format) }
        }
    }
}

@Composable
private fun rememberShareRenderTools(titleStyle: TextStyle, bodyStyle: TextStyle): ShareRenderTools {
    val resolver = LocalFontFamilyResolver.current
    val layoutDirection = LocalLayoutDirection.current
    val density = Density(1f)
    val measurer = remember(resolver, layoutDirection) {
        TextMeasurer(
            defaultFontFamilyResolver = resolver,
            defaultDensity = density,
            defaultLayoutDirection = layoutDirection,
        )
    }
    val grain = rememberPaperGrain()
    return remember(measurer, grain, titleStyle, bodyStyle, layoutDirection) {
        ShareRenderTools(measurer, grain, layoutDirection, titleStyle, bodyStyle)
    }
}

private class ShareRenderTools(
    private val measurer: TextMeasurer,
    val grain: ImageBitmap,
    private val layoutDirection: LayoutDirection,
    val titleStyle: TextStyle,
    val bodyStyle: TextStyle,
) {
    private val density = Density(1f)

    fun render(format: ShareFormat, block: DrawScope.() -> Unit): ImageBitmap {
        val bitmap = ImageBitmap(format.width, format.height)
        val canvas = Canvas(bitmap)
        CanvasDrawScope().draw(
            density = density,
            layoutDirection = layoutDirection,
            canvas = canvas,
            size = Size(format.width.toFloat(), format.height.toFloat()),
            block = block,
        )
        return bitmap
    }

    fun text(
        text: String,
        style: TextStyle,
        maxWidth: Int,
        maxLines: Int = Int.MAX_VALUE,
    ): TextLayoutResult = measurer.measure(
        text = text,
        style = style,
        overflow = TextOverflow.Ellipsis,
        maxLines = maxLines,
        constraints = Constraints(maxWidth = maxWidth),
    )
}

// ---------------------------------------------------------------- 日签

private fun DrawScope.drawDaily(
    catImage: ImageBitmap,
    tools: ShareRenderTools,
    data: DailyShareData,
    palette: GlimPalette,
    format: ShareFormat,
) {
    val w = size.width
    val h = size.height
    drawShareBase(tools, palette)

    val pad = w * 0.082f
    val headerY = h * (if (format == ShareFormat.STORY_9_16) 0.05f else 0.055f)
    val kicker = tools.text(
        data.kicker,
        tools.bodyStyle.copy(fontSize = 24.sp, letterSpacing = 3.sp, color = palette.accentInk),
        (w - pad * 2).toInt(),
    )
    drawText(kicker, topLeft = Offset(pad, headerY))
    val date = tools.text(
        data.date,
        tools.bodyStyle.copy(fontSize = 24.sp, color = palette.inkMuted),
        (w - pad * 2).toInt(),
    )
    drawText(date, topLeft = Offset(w - pad - date.size.width, headerY))

    val winW = w * if (format == ShareFormat.STORY_9_16) 0.56f else 0.52f
    val winH = h * (if (format == ShareFormat.STORY_9_16) 0.38f else 0.46f)
    val winTop = h * (if (format == ShareFormat.STORY_9_16) 0.13f else 0.12f)
    val win = Rect(
        left = (w - winW) / 2f,
        top = winTop,
        right = (w + winW) / 2f,
        bottom = winTop + winH,
    )
    drawCatBlended(win, catImage, palette)

    val quoteTop = win.bottom + h * 0.055f
    val maxTextW = (w - pad * 2).toInt()
    val headSize = when {
        data.sentence.length <= 24 -> 72f
        data.sentence.length <= 48 -> 62f
        data.sentence.length <= 80 -> 52f
        else -> 40f
    }
    val quote = tools.text(
        data.sentence,
        tools.titleStyle.copy(
            fontSize = headSize.sp,
            lineHeight = (headSize * 1.55f).sp,
            color = palette.ink,
            textAlign = TextAlign.Center,
        ),
        maxTextW,
        maxLines = 5,
    )
    drawText(quote, topLeft = Offset((w - quote.size.width) / 2f, quoteTop))

    drawShareFooter(tools, palette, w, h, data.catName)
}

// ---------------------------------------------------------------- 周手账

private fun DrawScope.drawWeekly(
    catImage: ImageBitmap,
    tools: ShareRenderTools,
    data: WeeklyShareData,
    palette: GlimPalette,
    format: ShareFormat,
) {
    val w = size.width
    val h = size.height
    val story = format == ShareFormat.STORY_9_16
    drawShareBase(tools, palette)

    val pad = w * 0.075f
    val kicker = tools.text(
        data.kicker,
        tools.bodyStyle.copy(fontSize = 24.sp, letterSpacing = 3.sp, color = palette.accentInk),
        (w - pad * 2).toInt(),
    )
    drawText(kicker, topLeft = Offset(pad, h * 0.045f))

    val title = tools.text(
        data.title,
        tools.titleStyle.copy(
            fontSize = if (story) 44.sp else 38.sp,
            lineHeight = if (story) 58.sp else 50.sp,
            color = palette.ink,
        ),
        (w - pad * 2).toInt(),
        maxLines = 2,
    )
    val titleTop = h * 0.075f
    drawText(title, topLeft = Offset(pad, titleTop))

    val topStart = maxOf(h * 0.16f, titleTop + title.size.height + h * 0.025f)
    val split = h * (if (story) 0.64f else 0.60f)

    val letter = data.letter?.takeIf { it.isNotBlank() }
    if (letter != null) {
        val letterSize = when {
            letter.length <= 60 -> if (story) 58f else 50f
            letter.length <= 120 -> 42f
            letter.length <= 200 -> 34f
            else -> 30f
        }
        val letterLayout = tools.text(
            letter,
            tools.titleStyle.copy(
                fontSize = letterSize.sp,
                lineHeight = (letterSize * 1.6f).sp,
                color = palette.ink,
                textAlign = TextAlign.Center,
                letterSpacing = 0.4.sp,
            ),
            (w - pad * 2).toInt(),
            maxLines = if (story) 8 else 6,
        )
        val available = split - topStart - h * 0.02f
        val letterTop = topStart + ((available - letterLayout.size.height) / 2f).coerceAtLeast(0f)
        drawText(letterLayout, topLeft = Offset((w - letterLayout.size.width) / 2f, letterTop))
    }

    drawStitchLine(
        start = Offset(pad, split),
        length = w - pad * 2,
        color = palette.border,
        dash = 12f,
        gap = 12f,
        strokeWidth = 2f,
    )

    val bottomTop = split + h * 0.045f
    val winW = w * 0.46f
    val winH = h * (if (story) 0.25f else 0.27f)
    val win = Rect(pad, bottomTop, pad + winW, bottomTop + winH)
    drawCatWindow(win, catImage, tools, palette)

    val statsLeft = pad + winW + w * 0.05f
    val statsWidth = (w - pad - statsLeft).toInt()
    val stats = tools.text(
        data.stats,
        tools.bodyStyle.copy(
            fontSize = if (story) 30.sp else 28.sp,
            lineHeight = if (story) 46.sp else 42.sp,
            color = palette.ink,
        ),
        statsWidth,
        maxLines = 3,
    )
    drawText(stats, topLeft = Offset(statsLeft, bottomTop + winH * 0.18f))

    drawPawMarks(
        marks = data.dayMarks,
        left = statsLeft,
        y = bottomTop + winH * 0.82f,
        width = statsWidth.toFloat(),
        palette = palette,
    )

    drawShareFooter(tools, palette, w, h, null)
}

// ---------------------------------------------------------------- 里程碑

private fun DrawScope.drawMilestone(
    catImage: ImageBitmap,
    tools: ShareRenderTools,
    data: MilestoneShareData,
    palette: GlimPalette,
    format: ShareFormat,
) {
    val w = size.width
    val h = size.height
    val story = format == ShareFormat.STORY_9_16
    drawShareBase(tools, palette)

    val pad = w * 0.082f
    val kicker = tools.text(
        data.kicker,
        tools.bodyStyle.copy(fontSize = 24.sp, letterSpacing = 3.sp, color = palette.accentInk),
        (w - pad * 2).toInt(),
    )
    drawText(kicker, topLeft = Offset(pad, h * 0.055f))

    val number = tools.text(
        data.value,
        tools.titleStyle.copy(
            fontSize = if (story) 240.sp else 200.sp,
            lineHeight = if (story) 260.sp else 220.sp,
            color = palette.ink,
            textAlign = TextAlign.Center,
            letterSpacing = 2.sp,
        ),
        (w - pad * 2).toInt(),
    )
    drawText(number, topLeft = Offset((w - number.size.width) / 2f, h * (if (story) 0.17f else 0.20f)))

    val unit = tools.text(
        data.unit,
        tools.titleStyle.copy(
            fontSize = if (story) 46.sp else 42.sp,
            color = palette.accentInk,
            textAlign = TextAlign.Center,
        ),
        (w - pad * 2).toInt(),
    )
    drawText(unit, topLeft = Offset((w - unit.size.width) / 2f, h * (if (story) 0.35f else 0.38f)))

    val winW = w * 0.52f
    val winH = h * (if (story) 0.28f else 0.26f)
    val winTop = h * (if (story) 0.45f else 0.48f)
    val win = Rect((w - winW) / 2f, winTop, (w + winW) / 2f, winTop + winH)
    drawCatWindow(win, catImage, tools, palette)

    val stats = tools.text(
        data.stats,
        tools.bodyStyle.copy(fontSize = 30.sp, lineHeight = 44.sp, color = palette.inkSub, textAlign = TextAlign.Center),
        (w - pad * 2).toInt(),
        maxLines = 2,
    )
    drawText(stats, topLeft = Offset((w - stats.size.width) / 2f, win.bottom + h * 0.06f))

    drawShareFooter(tools, palette, w, h, data.catName)
}

// ---------------------------------------------------------------- 壁纸

private fun DrawScope.drawWallpaper(
    catImage: ImageBitmap,
    tools: ShareRenderTools,
    data: WallpaperShareData,
    palette: GlimPalette,
    format: ShareFormat,
) {
    val w = size.width
    val h = size.height
    drawShareBase(tools, palette)

    val pad = w * 0.075f
    val date = tools.text(
        data.date,
        tools.bodyStyle.copy(fontSize = 24.sp, letterSpacing = 2.sp, color = palette.accentInk),
        (w - pad * 2).toInt(),
    )
    drawText(date, topLeft = Offset(pad, h * 0.055f))

    val winW = w * 0.82f
    val winH = h * 0.64f
    val winTop = h * 0.15f
    val win = Rect((w - winW) / 2f, winTop, (w + winW) / 2f, winTop + winH)
    drawCatWindow(win, catImage, tools, palette)

    if (!data.catName.isNullOrBlank()) {
        val name = tools.text(
            data.catName,
            tools.bodyStyle.copy(fontSize = 26.sp, color = palette.inkSub),
            (w - pad * 2).toInt(),
        )
        drawText(name, topLeft = Offset((w - name.size.width) / 2f, win.bottom + h * 0.035f))
    }
    drawShareFooter(tools, palette, w, h, null)
}

// ---------------------------------------------------------------- 最近七天回顾

private fun DrawScope.drawWeeklyRecap(
    catImage: ImageBitmap,
    tools: ShareRenderTools,
    data: WeeklyRecapData,
    palette: GlimPalette,
    format: ShareFormat,
) {
    val w = size.width
    val h = size.height
    val story = format == ShareFormat.STORY_9_16
    drawShareBase(tools, palette)

    val pad = w * 0.075f
    val kicker = tools.text(
        data.kicker,
        tools.bodyStyle.copy(fontSize = 24.sp, letterSpacing = 3.sp, color = palette.accentInk),
        (w - pad * 2).toInt(),
    )
    drawText(kicker, topLeft = Offset(pad, h * 0.045f))

    val title = tools.text(
        data.title,
        tools.titleStyle.copy(
            fontSize = if (story) 50.sp else 44.sp,
            lineHeight = if (story) 62.sp else 56.sp,
            color = palette.ink,
        ),
        (w - pad * 2).toInt(),
        maxLines = 2,
    )
    drawText(title, topLeft = Offset(pad, h * 0.085f))

    // 右上角一张小猫窗：它在这七天里一直看着
    val winW = w * 0.24f
    val winH = h * 0.15f
    val win = Rect(w - pad - winW, h * 0.085f, w - pad, h * 0.085f + winH)
    drawCatWindow(win, catImage, tools, palette)

    val listTop = h * (if (story) 0.27f else 0.30f)
    val step = h * (if (story) 0.075f else 0.082f)
    data.lines.take(7).forEachIndexed { index, line ->
        val y = listTop + step * index
        val date = tools.text(
            line.date,
            tools.bodyStyle.copy(fontSize = 20.sp, color = palette.accentInk),
            (w * 0.16f).toInt(),
        )
        drawText(date, topLeft = Offset(pad, y))
        val text = tools.text(
            line.text,
            tools.bodyStyle.copy(
                fontSize = if (story) 26.sp else 24.sp,
                lineHeight = if (story) 34.sp else 32.sp,
                color = palette.ink,
            ),
            (w - pad * 2 - w * 0.18f).toInt(),
            maxLines = 1,
        )
        drawText(text, topLeft = Offset(pad + w * 0.18f, y))
        drawStitchLine(
            start = Offset(pad, y + step * 0.72f),
            length = w - pad * 2,
            color = palette.border.copy(alpha = 0.6f),
            dash = 8f,
            gap = 8f,
            strokeWidth = 1.4f,
        )
    }

    drawShareFooter(tools, palette, w, h, data.catName)
}

// ---------------------------------------------------------------- 基础件

private fun DrawScope.drawShareBase(tools: ShareRenderTools, palette: GlimPalette) {
    drawRect(palette.paper)
    if (!palette.isNight) {
        drawPaperGrain(tools.grain, alpha = 0.38f)
    }
    drawRect(
        Brush.radialGradient(
            colors = listOf(palette.accent.copy(alpha = if (palette.isNight) 0.16f else 0.10f), Color.Transparent),
            center = Offset(size.width * 0.20f, size.height * 0.04f),
            radius = size.width * 1.0f,
        )
    )
}

private fun DrawScope.drawCatWindow(
    rect: Rect,
    catImage: ImageBitmap,
    tools: ShareRenderTools,
    palette: GlimPalette,
) {
    val radius = CornerRadius(46f, 46f)
    val surface = palette.photoSurface
    drawRoundRect(
        color = surface,
        topLeft = rect.topLeft,
        size = rect.size,
        cornerRadius = radius,
    )
    clipPath(
        Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = rect.left,
                    top = rect.top,
                    right = rect.right,
                    bottom = rect.bottom,
                    cornerRadius = radius,
                )
            )
        }
    ) {
        // contain：猫必须完整，不能为了填满窗口把头和尾巴裁掉
        drawArtworkContain(catImage, rect, surface)
        // 边缘向卡纸色渐隐：不再是一块硬边白色相纸
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Transparent, palette.paper.copy(alpha = 0.9f)),
                center = rect.center,
                radius = maxOf(rect.width, rect.height) * 0.62f,
            )
        )
    }
    drawRoundRect(
        color = palette.border.copy(alpha = 0.55f),
        topLeft = rect.topLeft,
        size = rect.size,
        cornerRadius = radius,
        style = Stroke(width = 1.5f),
    )
}

/**
 * 日签的猫：用“正片叠底”把猫直接放进卡纸。
 *
 * 水彩原图是不透明白底。Multiply 下白 × 背景 = 背景，所以图片的矩形边界
 * 会自己消失；猫和月亮的颜色只是与背景相乘，不会被扣掉。
 */
private fun DrawScope.drawCatBlended(
    rect: Rect,
    catImage: ImageBitmap,
    palette: GlimPalette,
) {
    // 白天用卡纸本身做底：白 × 卡纸 = 卡纸，图片矩形完全消失。
    // 夜间需要一团暖光把猫从深底里托起来，白 × 暖光 = 暖光，同样没有矩形边。
    val surface = if (palette.isNight) palette.photoSurface else palette.paper
    // 夜里才铺暖光：白天卡纸本身够亮，铺光反而会盖掉纸纹，让图片矩形显形。
    if (palette.isNight) {
        val glowTop = rect.top - rect.height * 0.18f
        val glowBottom = rect.bottom + rect.height * 0.18f
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    surface,
                    surface.copy(alpha = 0.72f),
                    surface.copy(alpha = 0.22f),
                    Color.Transparent,
                ),
                center = rect.center,
                radius = rect.width * 1.05f,
            ),
            topLeft = Offset(0f, glowTop),
            size = Size(size.width, glowBottom - glowTop),
        )
    }
    val scale = minOf(rect.width / catImage.width, rect.height / catImage.height)
    val dw = catImage.width * scale
    val dh = catImage.height * scale
    drawImage(
        image = catImage,
        dstOffset = IntOffset(
            (rect.left + (rect.width - dw) / 2f).toInt(),
            (rect.top + (rect.height - dh) / 2f).toInt(),
        ),
        dstSize = IntSize(dw.toInt(), dh.toInt()),
        // 水彩纸白是 250 左右，不是纯白；乘 1.02 把纸白补到 255，
        // 这样 Multiply 后白底正好等于下面的卡纸/暖光，矩形不会因为 2% 的差而显形。
        colorFilter = ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.02f, 0f, 0f, 0f, 0f,
                    0f, 1.02f, 0f, 0f, 0f,
                    0f, 0f, 1.02f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f,
                )
            )
        ),
        blendMode = BlendMode.Multiply,
    )
}

private fun DrawScope.drawShareFooter(
    tools: ShareRenderTools,
    palette: GlimPalette,
    w: Float,
    h: Float,
    catName: String?,
) {
    val mark = tools.text(
        "Glim",
        tools.bodyStyle.copy(fontSize = 24.sp, letterSpacing = 2.sp, color = palette.accentDeep),
        w.toInt(),
    )
    val pawSize = 28f
    val gap = 10f
    val total = pawSize + gap + mark.size.width
    val y = h * 0.935f
    if (!catName.isNullOrBlank()) {
        val name = tools.text(
            catName,
            tools.bodyStyle.copy(fontSize = 22.sp, color = palette.inkMuted),
            w.toInt(),
        )
        drawText(name, topLeft = Offset((w - name.size.width) / 2f, y - 34f))
    }
    drawPawPrint(
        center = Offset((w - total) / 2f + pawSize / 2f, y + mark.size.height / 2f),
        sizePx = pawSize,
        color = palette.accentDeep.copy(alpha = 0.7f),
    )
    drawText(mark, topLeft = Offset((w - total) / 2f + pawSize + gap, y))
}

private fun DrawScope.drawPawMarks(
    marks: List<Boolean>,
    left: Float,
    y: Float,
    width: Float,
    palette: GlimPalette,
) {
    val cells = 7
    val gap = width / cells
    for (i in 0 until cells) {
        val active = marks.getOrNull(i) == true
        drawPawPrint(
            center = Offset(left + gap * i + gap / 2f, y),
            sizePx = gap * 0.58f,
            color = if (active) palette.accentDeep else palette.inkMuted.copy(alpha = 0.18f),
        )
    }
}
