package com.chaozheng.glim.ui.stats

import androidx.compose.ui.text.style.TextAlign
import com.chaozheng.glim.shared.generated.resources.fingerprint_pending
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.PaperCard
import com.chaozheng.glim.design.drawUndevelopedStamp
import com.chaozheng.glim.model.FocusSessionEntity
import com.chaozheng.glim.model.FocusIntents
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.fingerprint_share
import com.chaozheng.glim.shared.generated.resources.fingerprint_title
import com.chaozheng.glim.util.shareImage
import com.chaozheng.glim.util.shareLogged
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 专注指纹（E-05）：每次会话一笔 —— 角度=时段(24h→360°)、长度=时长、颜色=意图。
 * 每个人都不一样且无法伪造，天然的分享物。
 */
/**
 * 指纹成形所需的最少会话数。
 *
 * 少于此数时不画图形 —— 一两条线的"指纹"看起来像渲染故障，
 * 而旁边挂个分享按钮更荒谬（没人想分享一个空圆）。
 *
 * 但也不整块隐藏：新用户的成就页本就稀疏（空热力图、0 streak），
 * 再砍一块只会更空，而且用户将永远不知道有这个功能。
 * 改为显示一句引导语 —— 把空状态变成一个具体的期待。
 * 与"深海守护假进度条"不同，这个承诺是确定能兑现的。
 */
private const val MIN_SESSIONS_FOR_FINGERPRINT = 5

@Composable
fun FingerprintCard(sessions: List<FocusSessionEntity>) {
    val ready = sessions.size >= MIN_SESSIONS_FOR_FINGERPRINT
    val shareCaption = stringResource(Res.string.fingerprint_share)
    // 此前这里的底是 PaperLight.copy(alpha=0.5f) —— 半透明纸色叠在纸色上，等于没画（D0）
    PaperCard(modifier = Modifier.fillMaxWidth(), corner = 20.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(Res.string.fingerprint_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(14.dp))
        // 实时预览
        Box(
            modifier = Modifier.size(180.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (ready) {
                Canvas(Modifier.size(160.dp)) {
                    drawFingerprint(sessions, size.width / 2f)
                }
            } else {
                // 尚未显影的邮戳：轮廓已经在那儿了，只差被填满
                Canvas(Modifier.size(170.dp)) { drawUndevelopedStamp(GlimColors.CreamOrangeDark) }
                Text(
                    text = pluralStringResource(
                        Res.plurals.fingerprint_pending,
                        // 第二个参数是 quantity（选 one/other），第三个才是格式参数，
                        // 少写一个 %1$d 就不会被替换
                        MIN_SESSIONS_FOR_FINGERPRINT - sessions.size,
                        MIN_SESSIONS_FOR_FINGERPRINT - sessions.size,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 28.dp),
                )
            }
        }
        // 分享按钮仅在指纹成形后出现 —— 空圆没有分享价值
        if (ready) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
                shareLogged("fingerprint") {
                    shareImage(
                        renderFingerprint(sessions, 1080, 1080),
                        shareCaption,
                    )
                }
            }) {
                Text(shareCaption)
            }
        }
        }
    }
}

/** 在 DrawScope 内绘制指纹（预览用） */
private fun DrawScope.drawFingerprint(sessions: List<FocusSessionEntity>, radius: Float) {
    val center = Offset(size.width / 2f, size.height / 2f)
    if (sessions.isEmpty()) {
        drawCircle(GlimColors.CreamOrange.copy(alpha = 0.3f), radius * 0.4f, center)
        return
    }
    val recent = sessions.takeLast(200)
    recent.forEach { s ->
        val h = Instant.fromEpochMilliseconds(s.startedAt)
            .toLocalDateTime(TimeZone.currentSystemDefault()).hour
        val angleRad = (h / 24f) * 2f * PI.toFloat() - (PI / 2f).toFloat()
        val lenRatio = (s.actualSeconds / (90f * 60f)).coerceIn(0.08f, 1f)
        val len = radius * 0.85f * lenRatio
        drawLine(
            color = intentColor(s.intentId),
            start = center,
            end = Offset(center.x + cos(angleRad) * len, center.y + sin(angleRad) * len),
            strokeWidth = 3f,
        )
    }
    drawCircle(GlimColors.CreamOrange.copy(alpha = 0.7f), radius * 0.03f, center)
}

/** 渲染成 ImageBitmap（分享用，1080×1080）：Canvas + Paint 直接绘制 */
private fun renderFingerprint(sessions: List<FocusSessionEntity>, w: Int, h: Int): ImageBitmap {
    val bitmap = ImageBitmap(w, h)
    val canvas = androidx.compose.ui.graphics.Canvas(bitmap)
    val paint = androidx.compose.ui.graphics.Paint().apply {
        isAntiAlias = true
    }
    // 背景
    paint.color = GlimColors.PaperLight
    canvas.drawRect(
        androidx.compose.ui.geometry.Rect(0f, 0f, w.toFloat(), h.toFloat()),
        paint,
    )
    val center = Offset(w / 2f, h / 2f)
    val radius = min(w, h) / 2f
    if (sessions.isEmpty()) {
        paint.color = GlimColors.CreamOrange.copy(alpha = 0.3f)
        canvas.drawCircle(center, radius * 0.4f, paint)
        return bitmap
    }
    sessions.takeLast(200).forEach { s ->
        val hh = Instant.fromEpochMilliseconds(s.startedAt)
            .toLocalDateTime(TimeZone.currentSystemDefault()).hour
        val angleRad = (hh / 24f) * 2f * PI.toFloat() - (PI / 2f).toFloat()
        val lenRatio = (s.actualSeconds / (90f * 60f)).coerceIn(0.08f, 1f)
        val len = radius * 0.85f * lenRatio
        paint.color = intentColor(s.intentId)
        canvas.drawLine(
            center,
            Offset(center.x + cos(angleRad) * len, center.y + sin(angleRad) * len),
            paint,
        )
    }
    paint.color = GlimColors.CreamOrange.copy(alpha = 0.7f)
    canvas.drawCircle(center, radius * 0.03f, paint)
    return bitmap
}

/** 意图 → 颜色（沿用 FocusIntents 色板） */
private fun intentColor(intentId: String?): Color {
    val hex = FocusIntents.byId(intentId)?.colorHex ?: "#A3CB38"
    val v = hex.removePrefix("#").toLong(16)
    // 注意：Color(ULong) 在 CMP 会把高位字节当 colorSpace 索引（0xFF→34 → 越界崩溃），
    // 必须用分量构造而非整型打包构造。
    return Color(
        red = ((v shr 16) and 0xFF) / 255f,
        green = ((v shr 8) and 0xFF) / 255f,
        blue = (v and 0xFF) / 255f,
        alpha = 1f,
    )
}

private const val PI = kotlin.math.PI
