package com.chaozheng.glim.util

import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.FileProvider
import com.chaozheng.glim.data.appContext
import java.io.File
import java.io.FileOutputStream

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

/** Android 分享图片：写 cache → FileProvider → 系统分享面板 */
actual fun shareImage(bitmap: ImageBitmap, caption: String) {
    val ctx = appContext
    val dir = File(ctx.cacheDir, "shared").apply { mkdirs() }
    val file = File(dir, "glim_fingerprint.png")
    FileOutputStream(file).use { out ->
        bitmap.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, caption)
        clipData = ClipData.newRawUri(null, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, null).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    ctx.startActivity(chooser)
}
