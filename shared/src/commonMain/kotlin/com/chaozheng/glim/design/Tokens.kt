package com.chaozheng.glim.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.lxgw_wenkai_regular
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.Font

/**
 * 品牌色板 v3 —— 日间「纸雕陪伴 / A」× 夜间「窗边纸剧场 / C」
 *
 * 两个方向共用一套语义角色，只换取值：
 *
 * | 角色 | 日间 A（纸雕陪伴） | 夜间 C（纸剧场） |
 * | :--- | :--- | :--- |
 * | paper | #F2EADF 燕麦纸 | #171A23 夜窗蓝黑 |
 * | card | #FFFDF8 烤奶白 | #252635 夜色卡片 |
 * | ink | #2D2725 茶褐墨 | #F5ECDF 暖米白 |
 * | accent | #D9955F 奶油橘 | #D8A35D 暖金 |
 * | accentInk | #6F4424 烤栗棕 | #F0D6A8 淡金 |
 * | 圆角 | 18dp | 22dp |
 *
 * 猫的美工**不动**：全部 41 张 9:16 水彩仍是白底 JPG。
 * 日间靠正片叠底让白底化进纸里（见 [drawArtworkMultiply]），
 * 夜间把它们当作一扇被暖光照亮的窗（相纸 + 暗调 + 金边），而不是把整幅画面压黑。
 *
 * 实现说明：这里的颜色属性是**主题态**（GlimTheme 在组合前写入当前调色板），
 * 因此全 app 既有的 `GlimColors.Ink` 这类调用点不必逐个改签名就能昼夜切换。
 * 单进程只有一个 GlimTheme，不做多主题并存的预览隔离。
 */
@Immutable
data class GlimPalette(
    val isNight: Boolean,
    val paper: Color,
    val paperDeep: Color,
    val card: Color,
    val cardAlt: Color,
    val ink: Color,
    val inkSub: Color,
    val inkMuted: Color,
    val accent: Color,
    val accentDeep: Color,
    val accentInk: Color,
    val onAccent: Color,
    val border: Color,
    val line: Color,
    val shadow: Color,
    val washi: Color,
    val washiAlt: Color,
    val secondary: Color,
    val glow: Color,
    val glowAlpha: Float,
    val photoPaper: Color,
    val purr: Color,
) {
    /**
     * 分享卡 / 日记照片的“相纸”色。
     *
     * 日间用接近页面纸的 CardAlt，而不是纯白 —— 白底水彩贴上去就不再是一块白色方块；
     * 夜间用暖灰褐，既能把猫从深色背景里托起来，又不会在深色卡上撕开一块白。
     */
    val photoSurface: Color
        get() = if (isNight) Color(0xFFB89A79) else cardAlt
}

/** 方向 A · 纸雕陪伴：暖纸、奶油橘、茶褐墨、18dp 圆角 */
val DayPaperCut = GlimPalette(
    isNight = false,
    paper = Color(0xFFF2EADF),
    paperDeep = Color(0xFFE8DDCD),
    card = Color(0xFFFFFDF8),
    cardAlt = Color(0xFFF7EFE4),
    ink = Color(0xFF2D2725),
    inkSub = Color(0xFF756A63),
    inkMuted = Color(0xFF7B6F65),
    accent = Color(0xFFD9955F),
    accentDeep = Color(0xFFC98B3F),
    accentInk = Color(0xFF6F4424),
    onAccent = Color(0xFF201A16),
    border = Color(0x33756A63),
    line = Color(0x33756A63),
    shadow = Color(0x1756381C),
    washi = Color(0x59D9955F),
    washiAlt = Color(0x4D9CB89D),
    secondary = Color(0xFF9FB3C8),
    glow = Color(0xFFFFC978),
    glowAlpha = 0.18f,
    photoPaper = Color(0xFFFFFBF3),
    purr = Color(0xFFF2A6B4),
)

/** 方向 C · 窗边的纸剧场：夜窗蓝黑、暖金、暖米白、22dp 圆角 */
val NightPaperTheatre = GlimPalette(
    isNight = true,
    paper = Color(0xFF171A23),
    paperDeep = Color(0xFF10131A),
    card = Color(0xFF252635),
    cardAlt = Color(0xFF1E2130),
    ink = Color(0xFFF5ECDF),
    inkSub = Color(0xFFC9C0B5),
    inkMuted = Color(0xFFA8A6B0),
    accent = Color(0xFFD8A35D),
    accentDeep = Color(0xFFE6BC80),
    accentInk = Color(0xFFF0D6A8),
    onAccent = Color(0xFF201A16),
    border = Color(0x2EF5ECDF),
    line = Color(0x2EF5ECDF),
    shadow = Color(0x4D000000),
    washi = Color(0x59D8A35D),
    washiAlt = Color(0x4D8FA6A0),
    secondary = Color(0xFF6E86A8),
    glow = Color(0xFFFFC978),
    glowAlpha = 0.22f,
    photoPaper = Color(0xFFEBD9BC),
    purr = Color(0xFFF0A8B2),
)

object GlimColors {
    private var current by mutableStateOf(DayPaperCut)

    /** 当前主题调色板（只读；由 GlimTheme 写入） */
    val palette: GlimPalette get() = current
    val isNight: Boolean get() = current.isNight

    /** 由 [GlimTheme] 在组合前同步写入；同一进程只服务一个主题。 */
    internal fun install(night: Boolean) {
        current = if (night) NightPaperTheatre else DayPaperCut
    }

    // —— 基底 Paper ——
    val PaperLight: Color get() = current.paper
    val PaperDark: Color get() = NightPaperTheatre.paper

    // —— 卡片 ——
    val CardWarm: Color get() = current.card
    val CardWarmDark: Color get() = NightPaperTheatre.card
    val CardBorderWarm: Color get() = current.border
    val CardBorderDark: Color get() = NightPaperTheatre.border
    val CardAlt: Color get() = current.cardAlt

    // —— 暖调漫反射阴影 ——
    val ShadowWarm: Color get() = current.shadow
    val ShadowWarmDark: Color get() = NightPaperTheatre.shadow

    // —— 和纸胶带 ——
    val WashiOrange: Color get() = current.washi
    val WashiGreen: Color get() = current.washiAlt

    // —— 主色 ——
    val CreamOrange: Color get() = current.accent
    val CreamOrangeDark: Color get() = current.accentDeep
    val AccentInk: Color get() = current.accentInk
    val OnAccent: Color get() = current.onAccent

    // —— 墨色 ——
    val Ink: Color get() = current.ink
    val InkSub: Color get() = current.inkSub
    val InkMuted: Color get() = current.inkMuted

    // 深底上的固定浅色（场景、深色弹窗用；不随主题翻转）
    val InkDark: Color get() = NightPaperTheatre.ink
    val InkSubDark: Color get() = NightPaperTheatre.inkSub

    // 浅色 artwork 上的固定深墨（不随夜间主题变浅，否则会深底压浅字）
    val InkOnLight: Color get() = DayPaperCut.ink
    val DayInkSub: Color get() = DayPaperCut.inkSub

    // —— 次要信息 / 氛围点缀 ——
    val GreyBlue: Color get() = current.secondary
    val GreyBlueDark: Color get() = NightPaperTheatre.secondary

    // —— 暖金光 ——
    val GlowLight: Color get() = current.glow
    val GlowDark: Color get() = NightPaperTheatre.glow
    val GlowLightAlpha: Float get() = current.glowAlpha
    const val GlowDarkAlpha = 0.22f

    // —— 氛围层（四大氛围光效，本身是固定色）——
    val AmbienceAmber = Color(0xFFE8B46A)
    val AmbienceSunset = Color(0xFFE08E6A)
    val AmbienceMidnight = Color(0xFF2E3A55)
    val AmbienceCandle = Color(0xFFF2C78F)

    // —— 情感点缀 ——
    val PurrPink: Color get() = current.purr

    // —— 分享卡 / 日记照片的相纸（见 GlimPalette.photoSurface）——
    val PhotoSurface: Color get() = current.photoSurface

    // —— 场景文字（浮在 artwork 之上，固定暖米白）——
    val SceneText = Color(0xFFFFF6E9)
    val SceneTextSoft = Color(0xCCFFF6E9)
    val SceneTextGold = Color(0xFFFFD9A0)

    // —— 夜间窗景专用 ——
    val NightWindowScrim = Color(0x780E1118)
    val NightSky = Color(0xFF10131A)
}

/** 间距刻度（4 的倍数）：日间 A 与夜间 C 共用一套节奏。 */
object GlimSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val huge = 40.dp

    /** 页面左右留白 */
    val gutter = 24.dp

    /** 卡片内边距 */
    val cardPadding = 20.dp
}

/** 圆角与描边：日间纸雕 18dp、夜间纸剧场 22dp（跟着主题走）。 */
object GlimShape {
    val card get() = if (GlimColors.isNight) 22.dp else 18.dp
    val cardLarge get() = if (GlimColors.isNight) 26.dp else 24.dp
    val sheet get() = if (GlimColors.isNight) 28.dp else 24.dp
    val small = 12.dp
    val pill = 50.dp
    val hairline = 0.8.dp
}

/** 动效参数（与 v1.2 文档一致） */
object GlimMotion {
    const val BreathMinMs = 1200L          // 呼吸光晕最小周期（首页等轻量场景）
    const val BreathMaxMs = 1800L          // 呼吸光晕最大周期（首页等轻量场景）

    // —— 专注中的呼吸节奏 ——
    // 专注页此前存在两套速率：猫缩放 3s、光晕 1.8s，相差近两倍，
    // 视觉上互相打拍，是"看久了觉得死板/烦躁"的来源之一。
    // 现统一由调用方传入同一周期，下列为可选档位。
    // 下列是**一次完整呼吸**（一吸一呼）的时长。动画要的半程时长由
    // design/CatBreath.kt 的 BreathSpec.halfCycleMs 算出 ——
    // 此前这两个值被直接喂给 tween() + Reverse，实际速率只有标称的一半。
    const val BreathCalmMs = 10_900L       // 5.5 次/分 —— 共振呼吸频率，首次专注
    const val BreathRestMs = 5_500L        // 11 次/分 —— 常规专注的静息节奏
    const val PurrMs = 600L                // 呼噜动画
    const val HoldToExitMs = 5000L         // 5 秒长按安全结算
    const val GracePeriodMs = 20_000L      // 20 秒宽容保护
}

/** 文艺排版基准：正文样式取自默认 Typography（保持可读性） */
private val Base = Typography()

/**
 * 排版 v3：标题/数字用「霞鹜文楷」，正文用系统无衬线。
 *
 * 方向 A 的排版是**编辑式**的：标题克制、正文行距 1.6+、弱标签用字距拉开，
 * 而不是 M3 默认的大字号层级。夜间 C 沿用同一套字号，只换颜色 ——
 * 两个方向共用同一副骨架，切换主题时版式不会跳。
 *
 * 字体已子集化（2026-08-28）：原 24.4MB → **3.22MB**，
 *  按 GB2312 常用字集(6763 字) + 拉丁 + 标点，GB2312 之外走系统字体 fallback。
 *  保留全字集而不是只保留代码中出现的字符 —— 猫咪名字由用户输入。
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
private fun glimTypography(): Typography {
    val wenkai = FontFamily(Font(Res.font.lxgw_wenkai_regular, FontWeight.Normal))
    return Typography(
        displayLarge = Base.displayLarge.copy(
            fontFamily = wenkai, fontSize = 50.sp, lineHeight = 56.sp, letterSpacing = 0.8.sp,
        ),
        displayMedium = Base.displayMedium.copy(
            fontFamily = wenkai, fontSize = 40.sp, lineHeight = 46.sp, letterSpacing = 0.8.sp,
        ),
        displaySmall = Base.displaySmall.copy(
            fontFamily = wenkai, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = 0.6.sp,
        ),
        headlineLarge = Base.headlineLarge.copy(
            fontFamily = wenkai, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 0.5.sp,
        ),
        headlineMedium = Base.headlineMedium.copy(
            fontFamily = wenkai, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.5.sp,
        ),
        headlineSmall = Base.headlineSmall.copy(
            fontFamily = wenkai, fontSize = 21.sp, lineHeight = 29.sp, letterSpacing = 0.4.sp,
        ),
        titleLarge = Base.titleLarge.copy(
            fontFamily = wenkai, fontSize = 19.sp, lineHeight = 26.sp, letterSpacing = 0.3.sp,
        ),
        titleMedium = Base.titleMedium.copy(
            fontFamily = wenkai, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.3.sp,
        ),
        titleSmall = Base.titleSmall.copy(
            fontFamily = wenkai, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.3.sp,
        ),
        bodyLarge = Base.bodyLarge.copy(fontSize = 16.sp, lineHeight = 27.sp, letterSpacing = 0.2.sp),
        bodyMedium = Base.bodyMedium.copy(fontSize = 14.sp, lineHeight = 23.sp, letterSpacing = 0.2.sp),
        bodySmall = Base.bodySmall.copy(fontSize = 12.sp, lineHeight = 19.sp, letterSpacing = 0.2.sp),
        labelLarge = Base.labelLarge.copy(fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.4.sp),
        labelMedium = Base.labelMedium.copy(fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.6.sp),
        labelSmall = Base.labelSmall.copy(fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 1.2.sp),
    )
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun GlimTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    // 在构建 ColorScheme 之前写入调色板，保证首帧就是正确主题。
    GlimColors.install(darkTheme)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = GlimColors.CreamOrange,
            onPrimary = GlimColors.OnAccent,
            secondary = GlimColors.GreyBlue,
            // 暖色 tonal/container 系（覆盖 M3 默认紫，供 FilledTonalButton/输入框等使用）
            secondaryContainer = GlimColors.CreamOrange.copy(alpha = 0.28f),
            onSecondaryContainer = GlimColors.Ink,
            background = GlimColors.PaperLight,
            onBackground = GlimColors.Ink,
            surface = GlimColors.PaperLight,
            onSurface = GlimColors.Ink,
            surfaceVariant = GlimColors.CardAlt,
            onSurfaceVariant = GlimColors.InkSub,
            // surfaceContainer* 未定义时会回落 M3 基线紫。
            // Switch 的未选中轨道走 surfaceContainerHighest —— 提醒开关曾因此显紫。
            surfaceContainer = GlimColors.CardAlt,
            surfaceContainerHigh = GlimColors.CardWarm,
            surfaceContainerHighest = GlimColors.CardWarm.copy(alpha = 0.92f),
            outline = GlimColors.InkSub.copy(alpha = 0.5f),
            // M3 ColorScheme 有近 30 个槽位，未显式赋值的会回落到基线配色（紫）。
            // 这里一次性填满，杜绝下一个用到 tertiary/error/inverse 的组件再翻车。
            primaryContainer = GlimColors.CreamOrange.copy(alpha = 0.32f),
            onPrimaryContainer = GlimColors.Ink,
            onSecondary = GlimColors.PaperLight,
            tertiary = GlimColors.AmbienceCandle,
            onTertiary = GlimColors.PaperLight,
            tertiaryContainer = GlimColors.AmbienceCandle.copy(alpha = 0.24f),
            onTertiaryContainer = GlimColors.Ink,
            error = Color(0xFFE08A7E),
            onError = GlimColors.PaperLight,
            errorContainer = Color(0xFF5A2E2A),
            onErrorContainer = Color(0xFFFFD9D3),
            outlineVariant = GlimColors.InkSub.copy(alpha = 0.24f),
            surfaceContainerLowest = GlimColors.PaperLight.copy(alpha = 0.55f),
            surfaceContainerLow = GlimColors.PaperLight.copy(alpha = 0.62f),
            surfaceBright = GlimColors.CardWarm,
            surfaceDim = GlimColors.PaperLight,
            inverseSurface = GlimColors.Ink,
            inverseOnSurface = GlimColors.PaperLight,
            inversePrimary = GlimColors.CreamOrangeDark,
            surfaceTint = GlimColors.CreamOrange,
            scrim = Color(0xCC000000),
        )
    } else {
        lightColorScheme(
            primary = GlimColors.CreamOrange,
            // 奶油橘底配深墨字（原米白 1.65:1 → 深墨 10.7:1，且更文艺）
            onPrimary = GlimColors.OnAccent,
            secondary = GlimColors.GreyBlue,
            secondaryContainer = GlimColors.CreamOrange.copy(alpha = 0.24f),
            onSecondaryContainer = GlimColors.Ink,
            background = GlimColors.PaperLight,
            onBackground = GlimColors.Ink,
            surface = GlimColors.PaperLight,
            onSurface = GlimColors.Ink,
            surfaceVariant = GlimColors.CardAlt,
            onSurfaceVariant = GlimColors.InkSub,
            surfaceContainer = GlimColors.CardAlt,
            surfaceContainerHigh = Color(0xFFEDE3D4),
            surfaceContainerHighest = Color(0xFFE7DBC9),
            outline = GlimColors.InkSub.copy(alpha = 0.5f),
            primaryContainer = GlimColors.CreamOrange.copy(alpha = 0.30f),
            onPrimaryContainer = GlimColors.Ink,
            onSecondary = GlimColors.PaperLight,
            tertiary = GlimColors.AmbienceSunset,
            onTertiary = GlimColors.PaperLight,
            tertiaryContainer = GlimColors.AmbienceSunset.copy(alpha = 0.20f),
            onTertiaryContainer = GlimColors.Ink,
            error = Color(0xFFA8443A),
            onError = GlimColors.PaperLight,
            errorContainer = Color(0xFFF7DED9),
            onErrorContainer = Color(0xFF5A1F18),
            outlineVariant = GlimColors.InkSub.copy(alpha = 0.22f),
            surfaceContainerLowest = Color(0xFFFDFAF5),
            surfaceContainerLow = Color(0xFFF8F2E9),
            surfaceBright = Color(0xFFFDFAF5),
            surfaceDim = Color(0xFFE7DBC9),
            inverseSurface = GlimColors.Ink,
            inverseOnSurface = GlimColors.PaperLight,
            inversePrimary = GlimColors.CreamOrangeDark,
            surfaceTint = GlimColors.CreamOrange,
            scrim = Color(0x99000000),
        )
    }
    MaterialTheme(colorScheme = colorScheme, typography = glimTypography(), content = content)
}
