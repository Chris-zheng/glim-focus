package com.chaozheng.glim.util

import android.content.Intent
import com.chaozheng.glim.data.appContext

/** Android 分享：系统分享面板（文本） */
actual fun shareText(text: String) {
    val ctx = appContext
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(intent, null).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    ctx.startActivity(chooser)
}
