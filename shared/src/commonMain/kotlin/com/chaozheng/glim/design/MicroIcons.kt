package com.chaozheng.glim.design

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 微图标库（Canvas 矢量绘制，零素材依赖）：
 * 爪印 / 开端徽章 / 猫头剪影 / 留痕小物件 / 星尘光点。
 * 全部由程序生成，颜色随调用方暖色体系传入，保证与整体配色一致。
 */

/**
 * 猫爪印几何（唯一定义）。图标与专注页边缘进度光共用这一份 ——
 * 同一个形状在两处各画一遍，迟早会漂移。
 *
 * 两种趾型不是随手加的开关，而是尺寸决定的：
 *  - [PAW_TOES_ICON]（中趾 + 两对外趾）用于成就页等静态图标，尺寸足够看清细节；
 *  - [PAW_TOES_TRAIL]（两对，真实猫爪落地印的形态）用于边缘光，
 *    那里爪印只有几十 pt 且透明度极低，第五颗趾垫会退化成噪点。
 *
 * @param center 爪印视觉重心（趾型 4 已做过重心补偿，直接对齐给定点）
 * @param sizePx 爪印外接尺寸
 * @param rotationDeg 顺时针旋转，0 = 趾尖朝上；沿路径行走时传行进方向角
 */
fun DrawScope.drawPawPrint(
    center: Offset,
    sizePx: Float,
    color: Color,
    toes: Int = PAW_TOES_ICON,
    rotationDeg: Float = 0f,
    blendMode: BlendMode = DrawScope.DefaultBlendMode,
    /** 描边色；给了就在填充之外再勾一圈边（空心+描边的观感） */
    strokeColor: Color? = null,
    /** 描边宽度占爪印外接尺寸的比例 */
    strokeRatio: Float = 0.055f,
) {
    rotate(degrees = rotationDeg, pivot = center) {
        val s = sizePx
        val cx = center.x
        val stroke = strokeColor?.let { Stroke(width = s * strokeRatio) }
        fun pad(radius: Float, at: Offset) {
            drawCircle(color, radius, at, blendMode = blendMode)
            if (stroke != null) drawCircle(strokeColor, radius, at, style = stroke, blendMode = blendMode)
        }
        if (toes >= PAW_TOES_ICON) {
            val cy = center.y
            // 掌垫（下方大圆）
            pad(s * 0.30f, Offset(cx, cy + s * 0.18f))
            // 趾垫（上方 5 小圆）
            val toeR = s * 0.12f
            val toeY = cy - s * 0.16f
            pad(toeR, Offset(cx, toeY))
            pad(toeR, Offset(cx - s * 0.22f, toeY + s * 0.04f))
            pad(toeR, Offset(cx + s * 0.22f, toeY + s * 0.04f))
            pad(toeR * 0.9f, Offset(cx - s * 0.38f, toeY + s * 0.22f))
            pad(toeR * 0.9f, Offset(cx + s * 0.38f, toeY + s * 0.22f))
        } else {
            // 四趾：趾垫沿掌垫上方一段圆弧排开。
            // 趾垫与掌垫刻意取「相切」而非留空：真机实测留空后，低透明度下
            // 每个垫各自成为一团柔光，看上去是一堆散圆点而不是一只爪子。
            // 相切既保住了整体轮廓，又不至于相交（相交处会叠成一道深色月牙）。
            // 趾垫彼此之间仍留空 —— 脚趾本来就该是分开的。
            //
            // 几何跨度 y ∈ [-0.370s, +0.430s]，重心偏下 0.030s，
            // 这里先上移补偿，让调用方传入的 center 就是看上去的中心。
            val cy = center.y - s * 0.030f

            // 掌垫：**宽扁椭圆 + 下缘三瓣**，不是正圆。
            //
            // 原先这里是 `pad(s * 0.30f, …)` —— 一个半径 0.30s 的正圆。
            // 真猫的掌垫横向明显更宽，下缘还有三个浅瓣；画成正圆，低透明度下
            // 看过去就是一颗球，整只爪子因此像卡通贴纸而不是落在地上的脚印
            // （2026-12-23 用户反馈「脚掌心太过于圆」）。
            //
            // 只改这条四趾分支。五趾那条是静态图标用的，分享卡与成就页都在用，
            // 而且只有它会被传 strokeColor —— 椭圆与三瓣相交处会露出内部描边线。
            val padCx = cx
            val padCy = cy + s * 0.165f
            val padRx = s * 0.345f
            val padRy = s * 0.215f
            val lobeR = s * 0.115f
            val lobeY = padCy + s * 0.150f

            // **一条路径，一次填充 —— 不是四个形状叠加。**
            //
            // 椭圆 + 三个瓣如果各画各的，半透明下重叠处 alpha 翻倍，
            // 画出来是「一个椭圆 + 三个更深的圆」，比正圆还难看 ——
            // 这正是上面那条「相交处会叠成一道深色月牙」说的事。
            //
            // 解法不需要布尔运算：四个椭圆加进**同一条** Path，按 NonZero 缠绕规则
            // 一次填充，重叠区域的缠绕数仍 ≥ 1，填一遍就是并集，内部零接缝。
            // 比 Path.op(Union) 省两个 Path 分配，也绕开了 Android 侧 op 可能失败
            // 返回空路径（桌面上那只猫会只剩脚趾）的风险。
            val metacarpal = Path().apply {
                addOval(Rect(padCx - padRx, padCy - padRy, padCx + padRx, padCy + padRy))
                for (dx in listOf(-s * 0.175f, 0f, s * 0.175f)) {
                    addOval(Rect(padCx + dx - lobeR, lobeY - lobeR, padCx + dx + lobeR, lobeY + lobeR))
                }
            }
            drawPath(metacarpal, color, blendMode = blendMode)
            if (stroke != null) {
                drawPath(metacarpal, strokeColor, style = stroke, blendMode = blendMode)
            }

            val inner = s * 0.125f
            val outer = s * 0.105f
            pad(inner, Offset(cx - s * 0.172f, cy - s * 0.245f))
            pad(inner, Offset(cx + s * 0.172f, cy - s * 0.245f))
            pad(outer, Offset(cx - s * 0.336f, cy - s * 0.055f))
            pad(outer, Offset(cx + s * 0.336f, cy - s * 0.055f))
        }
    }
}

/** 静态图标用趾型：中趾 + 两对外趾 */
const val PAW_TOES_ICON = 5

/** 行进爪印用趾型：两对，猫爪落地实际留下的形态 */
const val PAW_TOES_TRAIL = 4

/** 猫爪印图标：1 掌垫 + 5 趾垫 */
@Composable
fun PawPrintIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawPawPrint(
            center = Offset(size.width / 2f, size.height / 2f),
            sizePx = size.minDimension,
            color = color,
        )
    }
}

/**
 * 描边款猫爪印：淡色填充 + 金边。
 *
 * 实心单色版在首页那个小圆底上只剩一团色块，看不出是爪子 ——
 * 20dp 见方里，五个实心圆糊成一片，轮廓全靠留白，而留白在小尺寸下最先消失。
 * 描边把每个垫的边界重新画出来，形状才立得住。
 */
@Composable
fun PawPrintOutlineIcon(
    fillColor: Color,
    strokeColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawPawPrint(
            center = Offset(size.width / 2f, size.height / 2f),
            sizePx = size.minDimension,
            color = fillColor,
            strokeColor = strokeColor,
        )
    }
}

/** 开端徽章：圆形奖章 + 缎带（首次专注纪念） */
@Composable
fun BadgeFirstIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        // 缎带（左下/右下三角）
        val ribbon = Path().apply {
            moveTo(cx - s * 0.28f, cy + s * 0.30f)
            lineTo(cx - s * 0.28f, cy + s * 0.46f)
            lineTo(cx - s * 0.10f, cy + s * 0.36f)
            lineTo(cx - s * 0.10f, cy + s * 0.28f)
            close()
        }
        drawPath(ribbon, color.copy(alpha = 0.8f))
        val ribbon2 = Path().apply {
            moveTo(cx + s * 0.28f, cy + s * 0.30f)
            lineTo(cx + s * 0.28f, cy + s * 0.46f)
            lineTo(cx + s * 0.10f, cy + s * 0.36f)
            lineTo(cx + s * 0.10f, cy + s * 0.28f)
            close()
        }
        drawPath(ribbon2, color.copy(alpha = 0.8f))
        // 奖章圆环
        drawCircle(color = color, radius = s * 0.34f, center = Offset(cx, cy))
        drawCircle(
            color = GlimColors.PaperLight,
            radius = s * 0.26f,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = color,
            radius = s * 0.12f,
            center = Offset(cx, cy),
        )
    }
}

/** 猫头剪影（图鉴未解锁皮肤占位） */
@Composable
fun CatSilhouetteIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f + s * 0.06f
        val path = Path().apply {
            // 耳朵
            moveTo(cx - s * 0.42f, cy - s * 0.30f)
            lineTo(cx - s * 0.26f, cy - s * 0.42f)
            lineTo(cx - s * 0.12f, cy - s * 0.16f)
            moveTo(cx + s * 0.42f, cy - s * 0.30f)
            lineTo(cx + s * 0.26f, cy - s * 0.42f)
            lineTo(cx + s * 0.12f, cy - s * 0.16f)
            // 脸
            moveTo(cx - s * 0.42f, cy - s * 0.24f)
            arcTo(Rect(cx - s * 0.42f, cy - s * 0.42f, cx + s * 0.42f, cy + s * 0.16f), 180f, 180f, false)
            arcTo(Rect(cx - s * 0.42f, cy - s * 0.16f, cx + s * 0.42f, cy + s * 0.42f), 0f, 180f, false)
            close()
        }
        drawPath(path, color)
    }
}

/** 首日留痕小物件：按意图绘制（书/咖啡/睡垫/画笔/沙漏/星） */
@Composable
fun TracePropIcon(intentId: String?, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (intentId) {
            "coding", "deep_work" -> {
                // 咖啡杯：杯身 + 杯柄 + 热气
                drawRoundRect(
                    color = color,
                    topLeft = Offset(cx - s * 0.22f, cy - s * 0.18f),
                    size = Size(s * 0.44f, s * 0.36f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.06f),
                )
                drawArc(
                    color = color,
                    startAngle = -30f, sweepAngle = 60f, useCenter = false,
                    topLeft = Offset(cx + s * 0.20f, cy - s * 0.10f),
                    size = Size(s * 0.20f, s * 0.24f),
                    style = Stroke(width = s * 0.05f),
                )
            }
            "meditation" -> {
                // 睡垫：圆角矩形 + 内圈
                drawRoundRect(
                    color = color,
                    topLeft = Offset(cx - s * 0.34f, cy - s * 0.16f),
                    size = Size(s * 0.68f, s * 0.32f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.16f),
                )
                drawRoundRect(
                    color = GlimColors.PaperLight.copy(alpha = 0.7f),
                    topLeft = Offset(cx - s * 0.22f, cy - s * 0.08f),
                    size = Size(s * 0.44f, s * 0.16f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.08f),
                )
            }
            "creative" -> {
                // 画笔：斜笔杆 + 笔尖
                drawLine(
                    color = color,
                    start = Offset(cx - s * 0.30f, cy + s * 0.26f),
                    end = Offset(cx + s * 0.26f, cy - s * 0.30f),
                    strokeWidth = s * 0.10f,
                )
                drawCircle(color, s * 0.10f, Offset(cx + s * 0.32f, cy - s * 0.36f))
            }
            "reading", "study" -> {
                // 摊开的书：两页
                drawRoundRect(
                    color = color,
                    topLeft = Offset(cx - s * 0.30f, cy - s * 0.16f),
                    size = Size(s * 0.28f, s * 0.34f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.04f),
                )
                drawRoundRect(
                    color = color.copy(alpha = 0.75f),
                    topLeft = Offset(cx + s * 0.02f, cy - s * 0.16f),
                    size = Size(s * 0.28f, s * 0.34f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.04f),
                )
                drawLine(
                    color = GlimColors.PaperLight,
                    start = Offset(cx, cy - s * 0.14f),
                    end = Offset(cx, cy + s * 0.16f),
                    strokeWidth = s * 0.03f,
                )
            }
            else -> {
                // 星光
                for (i in 0 until 4) {
                    val a = (i * 90 + 45) * PI.toFloat() / 180f
                    drawCircle(
                        color = color,
                        radius = s * 0.08f,
                        center = Offset(cx + cos(a) * s * 0.22f, cy + sin(a) * s * 0.22f),
                    )
                }
                drawCircle(color, s * 0.12f, Offset(cx, cy))
            }
        }
    }
}

/** 星尘光点（Pro 皮肤动态特效：随机闪烁微光） */
@Composable
fun SparklesOverlay(color: Color, modifier: Modifier = Modifier) {
    val reduceMotion = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "sparkles")
    val alpha by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sparkleAlpha",
    )
    val drift by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sparkleDrift",
    )
    // 减弱动态效果：星点停在中间亮度、不再漂移（仍然看得见，只是不动）
    val a = MotionPolicy.pulseAlpha(0.15f, 0.55f, reduceMotion, alpha)
    val d = if (reduceMotion) 0f else drift
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // 少量固定星点 + 漂移
        val stars = listOf(
            0.18f to 0.24f, 0.32f to 0.70f, 0.55f to 0.14f,
            0.66f to 0.52f, 0.82f to 0.30f, 0.74f to 0.82f,
            0.45f to 0.86f, 0.12f to 0.60f, 0.90f to 0.66f,
        )
        stars.forEachIndexed { i, (fx, fy) ->
            val r = (0.006f + (i % 3) * 0.003f) * w
            val offsetX = (if (i % 2 == 0) d else -d) * w * 0.01f
            drawCircle(
                color = color.copy(alpha = a * (0.7f + (i % 4) * 0.1f)),
                radius = r,
                center = Offset(w * fx + offsetX, h * fy),
            )
        }
    }
}
