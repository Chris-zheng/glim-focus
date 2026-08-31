package com.chaozheng.glim.util

import androidx.compose.ui.graphics.ImageBitmap

/** 系统分享（文本）——跨端 */
expect fun shareText(text: String)

/** 分享图片（E-05 专注指纹/未来分享卡）：Android FileProvider；iOS 待 Mac 验证 */
expect fun shareImage(bitmap: ImageBitmap, caption: String)
