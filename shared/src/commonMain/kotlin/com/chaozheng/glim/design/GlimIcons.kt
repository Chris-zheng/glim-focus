package com.chaozheng.glim.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * 应用内自绘矢量图标（Material Symbols 标准 path，24dp viewport）。
 * 替代 emoji（🏆/⚙️）：emoji 在部分设备字体上渲染为灰度且不可着色，
 * 矢量图标颜色由 tint 完全控制 —— 用主题暖色/墨色着色，对比度清晰且不破坏整体配色。
 */
object GlimIcons {

    /** 奖杯（对应「成就」入口；Material EmojiEvents） */
    val Trophy: ImageVector by lazy {
        ImageVector.Builder(
            name = "Trophy",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = PathParser().parsePathString(
                    "M19,5h-2V3H7v2H5c-1.1,0-2,0.9-2,2v1c0,2.55 1.92,4.63 4.39,4.94" +
                        "c0.63,1.5 1.98,2.63 3.61,2.96V19H7v2h10v-2h-4v-3.1" +
                        "c1.63,-0.33 2.98,-1.46 3.61,-2.96C19.08,12.63 21,10.55 21,8V7" +
                        "c0,-1.1-0.9,-2-2,-2zM5,8V7h2v3.82C5.84,10.4 5,9.3 5,8zM19,8" +
                        "c0,1.3-0.84,2.4-2,2.82V7h2v1z",
                ).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /** 齿轮（对应「设置」入口；Material Settings） */
    val Settings: ImageVector by lazy {
        ImageVector.Builder(
            name = "Settings",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = PathParser().parsePathString(
                    "M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94c0,-0.32-0.02,-0.64-0.07,-0.94" +
                        "l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32" +
                        "c-0.12,-0.22-0.37,-0.29-0.59,-0.22l-2.39,0.96c-0.5,-0.38-1.03,-0.7-1.62,-0.94" +
                        "L14.4,2.81c-0.04,-0.24-0.24,-0.41-0.48,-0.41h-3.84c-0.24,0-0.43,0.17-0.47,0.41" +
                        "L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08-0.47,0-0.59,0.22" +
                        "L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12" +
                        "s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14-0.23,0.41-0.12,0.61l1.92,3.32" +
                        "c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94" +
                        "l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41" +
                        "l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22" +
                        "l1.92,-3.32c0.12,-0.22 0.07,-0.47-0.12,-0.61L19.14,12.94zM12,15.6" +
                        "c-1.98,0-3.6,-1.62-3.6,-3.6s1.62,-3.6 3.6,-3.6s3.6,1.62 3.6,3.6S13.98,15.6 12,15.6z",
                ).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /** 返回箭头（左上角返回入口；Material ArrowBack） */
    val Back: ImageVector by lazy {
        ImageVector.Builder(
            name = "Back",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = PathParser().parsePathString(
                    "M20,11H7.83l5.59,-5.59L12,4l-8,8l8,8l1.41,-1.41L7.83,13H20V11z",
                ).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /**
     * 结束专注（长按 5 秒结算胶囊上的图标；Material PowerSettingsNew）。
     * 之前用 Unicode 字符 "⏻"（U+23FB）——它在部分 Android 系统字体里缺失，
     * 渲染成豆腐块/怪异方块。矢量图标不依赖字体，任何平台着色一致。
     */
    val Power: ImageVector by lazy {
        ImageVector.Builder(
            name = "Power",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = PathParser().parsePathString(
                    "M13,3h-2v10h2V3zM17.83,5.17l-1.42,1.42C17.99,7.86 19,9.81 19,12c0,3.87-3.13,7-7,7" +
                        "s-7,-3.13-7,-7c0,-2.19 1.01,-4.14 2.58,-5.42L6.17,5.17C4.23,6.82 3,9.26 3,12" +
                        "c0,4.97 4.03,9 9,9s9,-4.03 9,-9C21,9.26 19.77,6.82 17.83,5.17z",
                ).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /** 分享（对应拍立得卡片一键分享；Material Share） */
    val Share: ImageVector by lazy {
        ImageVector.Builder(
            name = "Share",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = PathParser().parsePathString(
                    "M18,16.08c-0.76,0-1.44,0.3-1.96,0.77L8.91,12.7c0.05,-0.23 0.09,-0.46 0.09,-0.7" +
                        "s-0.04,-0.47-0.09,-0.7l7.05,-4.11c0.54,0.5 1.25,0.81 2.04,0.81" +
                        "c1.66,0 3,-1.34 3,-3s-1.34,-3-3,-3s-3,1.34-3,3" +
                        "c0,0.24 0.04,0.47 0.09,0.7L8.04,9.81C7.5,9.31 6.79,9 6,9" +
                        "c-1.66,0-3,1.34-3,3s1.34,3 3,3" +
                        "c0.79,0 1.5,-0.31 2.04,-0.81l7.12,4.16c-0.05,0.21-0.08,0.43-0.08,0.65" +
                        "c0,1.61 1.31,2.92 2.92,2.92s2.92,-1.31 2.92,-2.92" +
                        "c0,-1.61-1.31,-2.92-2.92,-2.92z",
                ).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /** 声音开启（专注页快捷静音胶囊；Material VolumeUp） */
    val VolumeUp: ImageVector by lazy {
        ImageVector.Builder(
            name = "VolumeUp",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = PathParser().parsePathString(
                    "M3,9v6h4l5,5V4L7,9H3zM16.5,12c0,-1.77-1.02,-3.29-2.5,-4.03v8.05" +
                        "c1.48,-0.73 2.5,-2.25 2.5,-4.02zM14,3.23v2.06" +
                        "c2.89,0.86 5,3.54 5,6.71s-2.11,5.85-5,6.71v2.06" +
                        "c4.01,-0.91 7,-4.49 7,-8.77s-2.99,-7.86-7,-8.77z",
                ).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /** 声音静音（专注页快捷静音胶囊；Material VolumeOff） */
    val VolumeOff: ImageVector by lazy {
        ImageVector.Builder(
            name = "VolumeOff",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = PathParser().parsePathString(
                    "M16.5,12c0,-1.77-1.02,-3.29-2.5,-4.03v2.21l2.45,2.45" +
                        "c0.03,-0.2 0.05,-0.41 0.05,-0.63zM19,12c0,0.94-0.2,1.82-0.54,2.64" +
                        "l1.51,1.51C20.63,14.91 21,13.5 21,12c0,-4.28-2.99,-7.86-7,-8.77v2.06" +
                        "c2.89,0.86 5,3.54 5,6.71zM4.27,3L3,4.27L7.73,9H3v6h4l5,5v-6.73" +
                        "l4.25,4.25c-0.67,0.52-1.42,0.93-2.25,1.18v2.06" +
                        "c1.38,-0.31 2.63,-0.95 3.69,-1.81L19.73,21L21,19.73l-9,-9L4.27,3z" +
                        "M12,4L9.91,6.09L12,8.18V4z",
                ).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }.build()
    }
}
