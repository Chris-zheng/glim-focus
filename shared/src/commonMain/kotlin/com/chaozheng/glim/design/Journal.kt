package com.chaozheng.glim.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.diary_stamp_locale
import org.jetbrains.compose.resources.stringResource

/**
 * 手账零件（D2）。
 *
 * 日记页是「它记得」的承载屏，却是全 app 最空的一屏 —— 一条日记只有一行日期一行字。
 * 这里把它变成一页手账：**日期是盖上去的邮戳，句子是写上去的，照片是贴上去的**。
 *
 * 和 [GlimPaper] 一样，全部 Canvas 生成，不加任何美术素材。
 */

/**
 * 邮戳上的两行字。date 形如 `2026-10-09`；认不出就原样返回，不让日记页因为一条脏数据而崩。
 *
 * [chinese] 由调用方从**字符串资源**取（`diary_stamp_locale`），而不是读 `contentLanguage()`：
 * 后者读的是偏好设置，与资源实际命中的语言可能不一致
 * （实测：系统英文 + app 域 AppleLanguages 覆盖成中文时，界面是中文而邮戳是 OCT）。
 */
fun diaryStampLabels(date: String, chinese: Boolean): Pair<String, String> {
    val parts = date.split('-')
    val month = parts.getOrNull(1)?.toIntOrNull()
    val day = parts.getOrNull(2)?.toIntOrNull()
    if (month == null || day == null || month !in 1..12 || day !in 1..31) {
        return date to ""
    }
    val monthLabel = if (chinese) "$month 月" else MONTHS_EN[month - 1]
    return monthLabel to day.toString().padStart(2, '0')
}

private val MONTHS_EN = listOf(
    "JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC",
)

/**
 * 哪几条日记贴照片。
 *
 * 每条都贴就不是「偶尔」了，整页会变成图册；一条不贴又回到纯文字。
 * 规则：最新那条一定贴（打开日记页第一眼有东西看），之后每五条一张。
 */
fun diaryShowsPhoto(index: Int): Boolean = index == 0 || index % 5 == 0

/**
 * 日期邮戳：双层圆环 + 虚线内圈 + 月/日两行。
 *
 * 为什么是邮戳而不是一行小字：日记是「寄给你的」，邮戳让日期从元数据变成内容的一部分，
 * 同时给每条日记一个视觉锚点 —— 现在整页没有任何图形，眼睛没有落点。
 */
@Composable
fun DateStamp(
    date: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    color: Color = GlimColors.CreamOrangeDark,
) {
    val (monthLabel, dayLabel) = diaryStampLabels(
        date = date,
        chinese = stringResource(Res.string.diary_stamp_locale) == "zh",
    )
    // 邮戳是个圆：字号无限放大会把圆撑破或把日期裁掉。
    // 所以圆随字号放大、但到 1.3 倍封顶，圆内文字用同一倍率 ——
    // 代价是超大字号下日期不再继续变大，因此**必须补 VoiceOver 读法**（见下），
    // 读不清的人仍然拿得到完整日期。
    val density = LocalDensity.current
    val clamped = clampGraphicFontScale(density.fontScale)
    Box(
        modifier = modifier
            .size(size * clamped)
            .semantics { contentDescription = date },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) { drawStampRings(color) }
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, clamped),
        ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = monthLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = color.copy(alpha = 0.85f),
            )
            if (dayLabel.isNotEmpty()) {
                Text(
                    text = dayLabel,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = color,
                )
            }
        }
        }
    }
}

private fun DrawScope.drawStampRings(color: Color) {
    val r = size.minDimension / 2f
    val c = Offset(size.width / 2f, size.height / 2f)
    drawCircle(color = color.copy(alpha = 0.10f), radius = r, center = c)
    drawCircle(color = color.copy(alpha = 0.55f), radius = r - 1f, center = c, style = Stroke(width = 2f))
    drawCircle(
        color = color.copy(alpha = 0.40f),
        radius = r * 0.78f,
        center = c,
        style = Stroke(
            width = 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)),
        ),
    )
}

/**
 * 贴上去的照片：相纸 + 正片叠底的 artwork + 压痕 + 一条胶带。
 *
 * 和日记卡同一套手法（`design/Paper.kt`），所以页面里的照片与分享出去的卡片长得像同一件东西。
 */
@Composable
fun PastedPhoto(
    image: ImageBitmap,
    modifier: Modifier = Modifier,
    tapeColor: Color = GlimColors.CreamOrange,
) {
    val grain = rememberPaperGrain()
    Canvas(modifier = modifier) {
        val pad = size.minDimension * 0.06f
        val rect = Rect(pad, pad, size.width - pad, size.height - pad)
        drawPhotoPaper(rect, GlimColors.PhotoSurface)
        drawPaperGrain(grain, rect = rect, alpha = 0.6f)
        drawArtworkMultiply(image, rect)
        drawPressedFrame(rect, Color(0x1A3A3630), inset = 2f, strokeWidth = 1.5f)
        drawWashiTape(
            topLeft = Offset(rect.left - pad * 0.6f, rect.top - pad * 0.2f),
            width = size.width * 0.3f,
            height = size.height * 0.07f,
            degrees = -16f,
            color = tapeColor,
        )
    }
}

/**
 * 空状态：一本摊开的空白日记本。
 *
 * 新用户在空状态停留的时间最长，而这一屏此前只有一句灰字 ——
 * 「还没有日记」说的是事实，但一张什么都没有的屏说的是「这里没东西」。
 * 画一本摊开等着被写的本子，意思就变成「第一页在等你」。
 */
fun DrawScope.drawOpenNotebook(
    ink: Color,
    accent: Color,
    page: Color = Color(0xFFFFFBF4),
) {
    val w = size.width
    val h = size.height
    val pageH = h * 0.78f
    val top = (h - pageH) / 2f
    val half = w / 2f

    // 书底的影子：没有影子的本子是一个灰方块，不是一本摊开的书
    drawRoundRect(
        color = ink.copy(alpha = 0.10f),
        topLeft = Offset(w * 0.04f, top + 10f),
        size = Size(w * 0.92f, pageH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f),
    )
    // 两页：**比底色亮**（此前用 ink.alpha 画，结果比纸还暗，像个灰盒子）
    drawRect(color = page, topLeft = Offset(0f, top), size = Size(w, pageH))

    // 中缝：两侧各一道渐深，中间最暗 —— 纸是向内弯的
    val foldW = w * 0.06f
    drawRect(
        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
            colors = listOf(Color.Transparent, ink.copy(alpha = 0.16f), Color.Transparent),
            startX = half - foldW,
            endX = half + foldW,
        ),
        topLeft = Offset(half - foldW, top),
        size = Size(foldW * 2, pageH),
    )

    // 横格线：左页画满、右页只画几条 —— "写了一半"比"全空"更像一本在用的本子
    val lineGap = pageH / 8.5f
    var y = top + lineGap
    var i = 0
    while (y < top + pageH - lineGap * 0.4f) {
        drawLine(ink.copy(alpha = 0.13f), Offset(w * 0.07f, y), Offset(half - foldW, y), strokeWidth = 1.5f)
        if (i < 3) {
            drawLine(ink.copy(alpha = 0.10f), Offset(half + foldW, y), Offset(w * 0.93f, y), strokeWidth = 1.5f)
        }
        y += lineGap
        i++
    }

    // 左页顶端一个空邮戳：位置已经留好了，只差第一次专注
    val stampR = w * 0.055f
    val stampC = Offset(w * 0.17f, top + lineGap * 0.45f)
    drawCircle(accent.copy(alpha = 0.45f), stampR, stampC, style = Stroke(width = 2f))
    drawCircle(
        accent.copy(alpha = 0.3f),
        stampR * 0.7f,
        stampC,
        style = Stroke(width = 1.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 3f))),
    )

    // 右下角一枚淡爪印：它已经来过了，只是还没开始写
    drawPawPrint(
        center = Offset(w * 0.84f, top + pageH * 0.78f),
        sizePx = w * 0.07f,
        color = accent.copy(alpha = 0.22f),
    )

    // 书页外框最后压一道，盖住渐变溢出
    drawRect(
        color = ink.copy(alpha = 0.16f),
        topLeft = Offset(0f, top),
        size = Size(w, pageH),
        style = Stroke(width = 2f),
    )
}

/**
 * 热力图的"盖章"浓度分档（D3）。
 *
 * 为什么是爪印不是方格：方格热力图是 GitHub 的语言，它说的是"产出"；
 * 这个 app 要说的是"它来过"。同一份数据，换一个符号，含义就从考核变成陪伴。
 *
 * @return 0 = 没来过（只留一个空印），1–4 依次加深
 */
fun pawStampLevel(minutes: Int): Int = when {
    minutes <= 0 -> 0
    minutes < 30 -> 1
    minutes < 60 -> 2
    minutes < 120 -> 3
    else -> 4
}

/** 分档对应的墨色浓度。0 档只画一个极淡的轮廓，表示"这天空着"，而不是消失 */
fun pawStampAlpha(level: Int): Float = when (level) {
    0 -> 0.10f
    1 -> 0.30f
    2 -> 0.52f
    3 -> 0.76f
    else -> 1f
}

/**
 * 近 N 天按周分行的排布：**每行七天、周一到周日**。
 *
 * 旧实现是 7 行 × 5 列、按 `col * 7 + row` 填格，列是周、行是星期几 ——
 * 转置之后既看不出"周"，也对不上日历的读法。
 */
fun stampGridDays(todayEpochDay: Long, days: Int): List<List<Long>> {
    val first = todayEpochDay - (days - 1)
    return (0 until days).map { first + it }.chunked(7)
}

/**
 * 「尚未显影」的空印记（D3）。
 *
 * 指纹没成形时原来是一个纯灰圆 + 一句话 —— 灰圆读起来像渲染失败。
 * 改成一枚还没盖实的邮戳：虚线外圈 + 几道放射状的浅痕，
 * 轮廓已经在那儿了，只差被填满。空状态要说的是「还差一点」，不是「没有」。
 */
fun DrawScope.drawUndevelopedStamp(color: Color) {
    val r = size.minDimension / 2f
    val c = Offset(size.width / 2f, size.height / 2f)
    drawCircle(
        color = color.copy(alpha = 0.22f),
        radius = r * 0.94f,
        center = c,
        style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 7f))),
    )
    drawCircle(color = color.copy(alpha = 0.12f), radius = r * 0.78f, center = c, style = Stroke(width = 1.2f))
    // 放射状浅痕：指纹将来就长在这些方向上
    val spokes = 12
    repeat(spokes) { i ->
        val a = i * (2f * kotlin.math.PI.toFloat() / spokes)
        val inner = r * 0.2f
        val outer = r * (0.38f + 0.22f * ((i % 3) / 2f))
        drawLine(
            color = color.copy(alpha = 0.10f),
            start = Offset(c.x + kotlin.math.cos(a) * inner, c.y + kotlin.math.sin(a) * inner),
            end = Offset(c.x + kotlin.math.cos(a) * outer, c.y + kotlin.math.sin(a) * outer),
            strokeWidth = 2.5f,
        )
    }
}
