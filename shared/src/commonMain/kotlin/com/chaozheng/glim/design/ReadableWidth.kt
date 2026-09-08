package com.chaozheng.glim.design

import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * 控件层的可读宽度上限。
 *
 * 这一版的所有布局都是照手机画的，放到 iPad 上会整幅拉伸：
 * 实测结算页的主按钮宽到 966pt（屏宽 1032pt 的 94%），
 * 同一个按钮在 iPhone 上只有 354pt —— 一条横贯全屏的胶囊不像按钮，像色带。
 *
 * 限宽只加在**控件与文字**上，不加在插画上：
 * 猫的水彩图仍然满幅出血，那是这个 app 的主体，缩进去反而变成一张卡片。
 *
 * 560dp 的来历：比最宽的 iPhone（约 440dp）留出余量，
 * 又不至于宽到让一行正文超过舒适阅读长度。
 */
private val ReadableMax = 560.dp

/** 控件/文字容器限宽；配合 Alignment.Center 或 horizontalAlignment 居中使用 */
fun Modifier.readableWidth(): Modifier = this.widthIn(max = ReadableMax)
