package com.chaozheng.glim.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.lxgw_wenkai_regular
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.Font

/**
 * 品牌色板 v2（《UI 视觉设计规范与仪式感设计 v1》§三）
 * 文艺暖色五色系：暖米白 × 奶油橘 × 暖棕墨 × 蓝灰 × 暖金光
 * 日景/夜景双值，光感统一右上光源
 */
object GlimColors {
    // —— 基底 Paper（页面底色）——
    val PaperLight = Color(0xFFF7F1E8)   // 暖米白（日景）
    val PaperDark = Color(0xFF20242E)    // 墨蓝夜（夜景）

    // —— 主色 Cream-Orange（主按钮 / 光晕 / 强调）——
    val CreamOrange = Color(0xFFF0B27A)      // 奶油橘（日）
    val CreamOrangeDark = Color(0xFFC98B3F)  // 暖金（夜）

    // —— 墨色 Ink（正文 / 图标，暖棕非纯黑）——
    val Ink = Color(0xFF3A3630)
    val InkDark = Color(0xFFEFEAE0)

    // —— 次墨 InkSub（次级文字）——
    val InkSub = Color(0xFF6E6659)
    val InkSubDark = Color(0xFFC3C8D2)

    // —— 冷静蓝 Grey-Blue（次要信息 / 氛围点缀）——
    val GreyBlue = Color(0xFF9FB3C8)
    val GreyBlueDark = Color(0xFF6E86A8)

    // —— 暖金光 Glow（呼吸光晕 / 氛围光）——
    val GlowLight = Color(0xFFFFC978)
    val GlowDark = Color(0xFFFFC478)
    const val GlowLightAlpha = 0.22f
    const val GlowDarkAlpha = 0.16f

    // —— 氛围层（四大氛围光效）——
    val AmbienceAmber = Color(0xFFE8B46A)     // 晨曦暖阳
    val AmbienceSunset = Color(0xFFE08E6A)    // 暮色晚霞
    val AmbienceMidnight = Color(0xFF2E3A55)  // 静谧深蓝
    val AmbienceCandle = Color(0xFFF2C78F)    // 烛光柔和

    // —— 情感点缀 ——
    val PurrPink = Color(0xFFF2A6B4)          // 爱心 / 呼噜

    // —— 场景文字（浮在 artwork 之上，暖米白保证可读）——
    val SceneText = Color(0xFFFFF6E9)
    val SceneTextSoft = Color(0xCCFFF6E9)
    val SceneTextGold = Color(0xFFFFD9A0)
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
 * 文艺排版（《UI 视觉设计规范》§四）：
 * 标题/数字用「霞鹜文楷」手写楷体（OFL 开源可商用 v1.522），正文保留系统无衬线。
 */
// 字体已子集化（2026-08-28）：原 24.4MB → **3.22MB**，
//  按 GB2312 常用字集(6763 字) + 拉丁 + 标点，GB2312 之外走系统字体 fallback。
//  保留全字集而不是只保留代码中出现的字符 —— 猫咪名字由用户输入。
//
//  ⚠️ 这条注释曾长期停留在「待做」状态，导致 2026-09-12 的上架前审查
//  把字体误判为 24MB、占包体 86%，据此提出了一条并不存在的优化项。
//  改动做完就更新注释，否则它会以事实的身份误导后来的人。
@OptIn(ExperimentalResourceApi::class)
@Composable
private fun glimTypography(): Typography {
    val wenkai = FontFamily(Font(Res.font.lxgw_wenkai_regular, FontWeight.Normal))
    return Typography(
        displayLarge = Base.displayLarge.copy(fontFamily = wenkai),
        displayMedium = Base.displayMedium.copy(fontFamily = wenkai),
        displaySmall = Base.displaySmall.copy(fontFamily = wenkai),
        headlineLarge = Base.headlineLarge.copy(fontFamily = wenkai),
        headlineMedium = Base.headlineMedium.copy(fontFamily = wenkai),
        headlineSmall = Base.headlineSmall.copy(fontFamily = wenkai),
        titleLarge = Base.titleLarge.copy(fontFamily = wenkai),
        // titleMedium(16sp) / titleSmall(14sp) 刻意保留系统无衬线：
        // 文楷是细笔画手写体，这两档字号下笔锋收尖会被抗锯齿抹掉，小屏尤其糊；
        // 且当前只打包 Regular 一个字重，加粗会走合成加粗，进一步糊成一团。
        // 文艺感由 titleLarge 及以上（大标题 / 计时数字 / 仪式文案）承载。
    )
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun GlimTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = GlimColors.CreamOrangeDark,
            onPrimary = GlimColors.PaperDark,
            secondary = GlimColors.GreyBlueDark,
            // 暖色 tonal/container 系（覆盖 M3 默认紫，供 FilledTonalButton/输入框等使用）
            secondaryContainer = GlimColors.CreamOrangeDark.copy(alpha = 0.28f),
            onSecondaryContainer = GlimColors.InkDark,
            background = GlimColors.PaperDark,
            onBackground = GlimColors.InkDark,
            surface = GlimColors.PaperDark,
            onSurface = GlimColors.InkDark,
            surfaceVariant = GlimColors.PaperDark.copy(alpha = 0.55f),
            onSurfaceVariant = GlimColors.InkSubDark,
            // surfaceContainer* 未定义时会回落 M3 基线紫。
            // Switch 的未选中轨道走 surfaceContainerHighest —— 提醒开关曾因此显紫。
            surfaceContainer = GlimColors.PaperDark.copy(alpha = 0.70f),
            surfaceContainerHigh = GlimColors.PaperDark.copy(alpha = 0.80f),
            surfaceContainerHighest = GlimColors.PaperDark.copy(alpha = 0.92f),
            outline = GlimColors.InkSubDark.copy(alpha = 0.5f),
            // —— 以下为补齐项 ——
            // M3 ColorScheme 有近 30 个槽位，未显式赋值的会回落到基线配色（紫）。
            // 此前是"哪个组件显紫就补哪个槽"，因此修了三轮仍有残留
            // （Chip 选中态 → 进度环/结算弹窗 → Switch 未选中轨道）。
            // 这里一次性填满，杜绝下一个用到 tertiary/error/inverse 的组件再翻车。
            primaryContainer = GlimColors.CreamOrangeDark.copy(alpha = 0.32f),
            onPrimaryContainer = GlimColors.InkDark,
            onSecondary = GlimColors.PaperDark,
            tertiary = GlimColors.AmbienceCandle,
            onTertiary = GlimColors.PaperDark,
            tertiaryContainer = GlimColors.AmbienceCandle.copy(alpha = 0.24f),
            onTertiaryContainer = GlimColors.InkDark,
            error = Color(0xFFE08A7E),
            onError = GlimColors.PaperDark,
            errorContainer = Color(0xFF5A2E2A),
            onErrorContainer = Color(0xFFFFD9D3),
            outlineVariant = GlimColors.InkSubDark.copy(alpha = 0.24f),
            surfaceContainerLowest = GlimColors.PaperDark.copy(alpha = 0.55f),
            surfaceContainerLow = GlimColors.PaperDark.copy(alpha = 0.62f),
            surfaceBright = GlimColors.PaperDark.copy(alpha = 0.96f),
            surfaceDim = GlimColors.PaperDark,
            inverseSurface = GlimColors.InkDark,
            inverseOnSurface = GlimColors.PaperDark,
            inversePrimary = GlimColors.CreamOrange,
            surfaceTint = GlimColors.CreamOrangeDark,
            scrim = Color(0xCC000000),
        )
    } else {
        lightColorScheme(
            primary = GlimColors.CreamOrange,
            // R-08 对比度修复：奶油橘底配深墨字（原米白 1.65:1 → 深墨 10.7:1，且更文艺）
            onPrimary = GlimColors.Ink,
            secondary = GlimColors.GreyBlue,
            secondaryContainer = GlimColors.CreamOrange.copy(alpha = 0.24f),
            onSecondaryContainer = GlimColors.Ink,
            background = GlimColors.PaperLight,
            onBackground = GlimColors.Ink,
            surface = GlimColors.PaperLight,
            onSurface = GlimColors.Ink,
            surfaceVariant = GlimColors.PaperLight.copy(alpha = 0.6f),
            onSurfaceVariant = GlimColors.InkSub,
            // 同上：补齐 surfaceContainer* 以覆盖 M3 基线紫
            surfaceContainer = Color(0xFFF2EADE),
            surfaceContainerHigh = Color(0xFFEDE3D4),
            surfaceContainerHighest = Color(0xFFE7DBC9),
            outline = GlimColors.InkSub.copy(alpha = 0.5f),
            // —— 以下为补齐项（同上，见 darkColorScheme 处说明）——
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
