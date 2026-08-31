package com.chaozheng.glim.util

import androidx.compose.ui.graphics.ImageBitmap
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController

private fun topViewController(): UIViewController? {
    val root = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return null
    var top: UIViewController? = root
    while (top?.presentedViewController != null) {
        top = top.presentedViewController
    }
    return top
}

/** iOS 分享：UIActivityViewController（文本） */
actual fun shareText(text: String) {
    val controller = UIActivityViewController(
        activityItems = listOf(text),
        applicationActivities = null,
    )
    topViewController()?.presentViewController(controller, animated = true, completion = null)
}

/**
 * iOS 分享图片：ImageBitmap → PNG → 临时文件 → UIActivityViewController。
 * TODO(Mac 验证)：ImageBitmap 转 PNG 数据需 Skia 桥（toSkiaImage → UIImage）。
 * 首版指纹分享在 iOS 暂降级为文本分享；Mac 构建时补图。
 */
actual fun shareImage(bitmap: ImageBitmap, caption: String) {
    shareText(caption) // 占位：iOS 图片分享待 Mac 验证后替换
}
