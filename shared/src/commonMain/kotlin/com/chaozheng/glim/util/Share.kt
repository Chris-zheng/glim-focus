package com.chaozheng.glim.util

import androidx.compose.ui.graphics.ImageBitmap
import com.chaozheng.glim.analytics.AnalyticsEvents
import com.chaozheng.glim.analytics.analyticsTrack
import com.chaozheng.glim.domain.activation.ActivationStore

/** 系统分享（文本）——跨端 */
expect fun shareText(text: String)

/** 分享图片（E-05 专注指纹 / 结算分享卡）：Android FileProvider；iOS 临时文件 + UIActivityViewController */
expect fun shareImage(bitmap: ImageBitmap, caption: String)

/**
 * 分享入口（带埋点）。**所有面向传播的分享都必须走这里**，不要直接调 shareText/shareImage。
 *
 * 为什么：分享是这个 app 唯一的零成本获客回路。卡片做得再好，如果没人按那个按钮，
 * 整个增长假设就是空的 —— 而在此之前这条回路完全没有埋点，做了等于没做。
 *
 * 为什么只记「打开」不记「完成」：两个平台的系统分享面板都没有可靠的
 * 「用户真的选了一个目标发出去」回调（iOS 的 completion handler 在取消时也会回调，
 * Android 的 chooser 干脆没有回调）。与其造一个会骗人的 share_completed，
 * 不如老实记 SHARE_OPENED，再配一个 SHARE_FAILED 兜住出图异常。
 *
 * @param surface 从哪一屏分享出去的（settlement / fingerprint / week_card / …），
 *   用来回答「哪张卡片真的有人愿意发」
 * @param action 实际的分享动作（出图 + 调起面板）
 */
fun shareLogged(surface: String, action: () -> Unit) {
    val ok = runCatching(action).isSuccess
    val first = if (ok) ActivationStore.markFirstShareOpen() else false
    analyticsTrack(
        if (ok) AnalyticsEvents.SHARE_OPENED else AnalyticsEvents.SHARE_FAILED,
        mapOf("surface" to surface, "first" to first) + ActivationStore.commonProps(),
    )
    if (ok && first) {
        analyticsTrack(
            AnalyticsEvents.FIRST_SHARE_OPEN,
            mapOf("surface" to surface) + ActivationStore.commonProps(),
        )
    }
}
