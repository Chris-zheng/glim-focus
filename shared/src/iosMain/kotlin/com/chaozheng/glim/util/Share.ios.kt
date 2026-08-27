package com.chaozheng.glim.util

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
