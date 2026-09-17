package com.chaozheng.glim.util

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.writeToURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController

private fun topViewController(): UIViewController? {
    val app = UIApplication.sharedApplication
    val window = app.keyWindow ?: (app.windows.firstOrNull() as? platform.UIKit.UIWindow)
    var top: UIViewController? = window?.rootViewController ?: return null
    while (top?.presentedViewController != null) {
        top = top.presentedViewController
    }
    return top
}

private fun presentShareController(controller: UIActivityViewController) {
    val top = topViewController() ?: return
    // iPadOS 必须配置 popoverPresentationController，否则抛出致命异常导致崩溃
    controller.popoverPresentationController?.let { popover ->
        popover.sourceView = top.view
        popover.sourceRect = top.view.bounds
        popover.permittedArrowDirections = 0u
    }
    top.presentViewController(controller, animated = true, completion = null)
}

/** iOS 分享：UIActivityViewController（文本） */
actual fun shareText(text: String) {
    val controller = UIActivityViewController(
        activityItems = listOf(text),
        applicationActivities = null,
    )
    presentShareController(controller)
}

/**
 * iOS 分享图片：ImageBitmap → Skia 编码 PNG → 临时文件 → UIActivityViewController。
 *
 * 走临时文件而不是直接塞 UIImage：分享到「文件」「隔空投送」这类目标时，
 * 文件 URL 会带上文件名，UIImage 则是匿名的。
 *
 * 编码失败时降级为纯文本分享 —— 分享不出图也不该让用户点了没反应。
 */
@OptIn(ExperimentalForeignApi::class)
actual fun shareImage(bitmap: ImageBitmap, caption: String) {
    val png = bitmap.asSkiaBitmap().let(Image::makeFromBitmap)
        .encodeToData(EncodedImageFormat.PNG)
        ?.bytes
    if (png == null || png.isEmpty()) {
        shareText(caption)
        return
    }
    val data = png.usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = png.size.toULong())
    }
    val dir = NSTemporaryDirectory()
    val url = NSURL.fileURLWithPath(dir + "glim-share.png")
    if (!data.writeToURL(url, atomically = true)) {
        shareText(caption)
        return
    }
    val controller = UIActivityViewController(
        activityItems = listOf(url, caption),
        applicationActivities = null,
    )
    presentShareController(controller)
}
