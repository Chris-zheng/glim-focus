package com.chaozheng.glim.ui.skins

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing

/**
 * 解锁揭晓的时间表（纯数据 + 纯函数，不依赖 Compose 运行时，可单测）。
 *
 * 分出这个文件的原因：原先的揭晓是**一个** 420ms 的 fade + scale，
 * 标题、大图、名字、说明、按钮同时出现 —— 没有先后，就没有期待，
 * 拿到稀有皮肤和拿到第二只缅因猫的观感完全一样。
 *
 * 「仪式感」在动效上就是**顺序**：先有光，再有画，最后才念出名字。
 * 把每一拍的起止毫秒写成常量而不是散落在各处的 `delay()`，
 * 是为了让这张表可以被一眼读完、被测试断言，也便于整体调快调慢。
 */
internal object UnlockReveal {

    /** 每一拍：起始毫秒 + 时长毫秒 */
    internal data class Beat(val startMs: Int, val durationMs: Int) {
        val endMs: Int get() = startMs + durationMs
    }

    /** 遮罩压到不透明。必须最快完成，否则后面的光晕会透出结算页的亮橘色按钮 */
    val Scrim = Beat(0, 200)

    /** 画框落位：scale 0.86 → 1，带一点点回弹 */
    val Card = Beat(120, 460)

    /** 金色光晕从画框后面涨开再退去 —— 「有东西要来了」的那一拍 */
    val Glow = Beat(240, 760)

    /** 画心显形：alpha 0 → 1，自下而上 18dp，scale 1.05 → 1 */
    val Art = Beat(320, 480)

    /** 星尘爆发，与画心显形同起，比它晚收 */
    val Burst = Beat(320, 900)

    /** 名字。刻意等画看清了再出现 —— 先认出猫，再知道它叫什么 */
    val Name = Beat(660, 260)

    /** 说明文字与按钮，最后一拍 */
    val Tail = Beat(800, 280)

    /** 所有拍子，顺序无关紧要，只用来求总时长与给测试遍历 */
    val All: List<Beat> = listOf(Scrim, Card, Glow, Art, Burst, Name, Tail)

    /**
     * 整段时长 = **最晚那一拍的终点**，到这里之后进入呼吸待机。
     *
     * 刻意算出来而不是写 `Tail.endMs`：时间表上最后**开始**的是 Tail(800+280=1080)，
     * 但最晚**结束**的是 Burst(320+900=1220)。写成 Tail.endMs 会让驱动时钟
     * 停在 1080，Burst 的进度永远停在 0.844 —— 十四颗星尘冻在屏幕上不散。
     * （这不是假想：第一版就是这么写的，被 SkinUnlockRevealTest 挡下来了。）
     */
    val TotalMs: Int = All.maxOf { it.endMs }

    /** 画框回弹：末段轻微过冲，落定时像纸片放到桌上，而不是生硬停住 */
    val CardEasing: Easing = CubicBezierEasing(0.18f, 0.9f, 0.22f, 1.06f)
    val ArtEasing: Easing = LinearOutSlowInEasing
    val GlowEasing: Easing = FastOutSlowInEasing

    /**
     * 某一拍在 [elapsedMs] 时刻的进度，已 clamp 到 0..1。
     *
     * 未开始返回 0，已结束返回 1 —— 调用方可以无脑乘，不必自己判边界。
     */
    fun progress(beat: Beat, elapsedMs: Int): Float = when {
        elapsedMs <= beat.startMs -> 0f
        elapsedMs >= beat.endMs -> 1f
        else -> (elapsedMs - beat.startMs).toFloat() / beat.durationMs
    }

    /**
     * 光晕这类「涨起来再退下去」的拍子：0 → 1 → 0。
     *
     * 峰值定在 [peakAt]（占整拍的比例）。涨得快、退得慢：
     * 退场慢一点，余光才会在画心显形时还留着一些。
     */
    fun arc(beat: Beat, elapsedMs: Int, peakAt: Float = 0.35f): Float {
        val p = progress(beat, elapsedMs)
        return if (p <= peakAt) p / peakAt else 1f - (p - peakAt) / (1f - peakAt)
    }
}

/**
 * 解锁大图的画框宽高比 —— 直接取 [SKIN_ART_ASPECT]，不另立一份。
 *
 * 配 `ContentScale.Fit` 使用：Fit 在宽高比对不上时留边，Crop 在对不上时**吃掉画面**。
 * 以后有人加一张比例不同的原画，留边会被看见并修掉，削头不会 ——
 * 它看起来只是「构图紧」。留边落在画框自带的卡纸上，读起来是裱画，不是窟窿。
 */
internal const val UNLOCK_ART_ASPECT = SKIN_ART_ASPECT

/** 画框宽度。高度由 [skinArtHeightFor] 推出，不再手写第二个数 */
internal const val UNLOCK_ART_WIDTH_DP = 208f

internal const val UNLOCK_BREATH_AMPLITUDE = 0.012f
