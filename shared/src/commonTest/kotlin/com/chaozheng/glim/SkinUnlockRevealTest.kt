package com.chaozheng.glim

import com.chaozheng.glim.ui.skins.SKIN_ART_ASPECT
import com.chaozheng.glim.ui.skins.skinArtHeightFor
import com.chaozheng.glim.ui.skins.UNLOCK_ART_WIDTH_DP
import com.chaozheng.glim.ui.skins.UnlockReveal
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SkinUnlockRevealTest {

    @Test
    fun `揭晓是有先后的_光晕先于画心_画心先于名字`() {
        // 「仪式感」在动效上就是顺序。这条断言钉死的是顺序本身 ——
        // 有人把某一拍的 startMs 调到和别人一样，就等于回到旧版那个
        // 「全部同时 fade 进来」的无差别揭晓，而那正是要修的问题。
        assertTrue(
            UnlockReveal.Glow.startMs < UnlockReveal.Art.startMs,
            "光晕必须先于画心起：先有光，才有「有东西要来了」",
        )
        assertTrue(
            UnlockReveal.Art.startMs < UnlockReveal.Name.startMs,
            "画心必须先于名字：先认出猫，再知道它叫什么",
        )
        assertTrue(
            UnlockReveal.Name.startMs < UnlockReveal.Tail.startMs,
            "名字必须先于说明与按钮",
        )
        assertTrue(
            UnlockReveal.Card.startMs < UnlockReveal.Art.startMs,
            "画框必须先于画心落位，否则画心会悬在空处",
        )
    }

    @Test
    fun `遮罩最先压实_否则结算页的亮橘按钮会透过光晕`() {
        // 遮罩拖到光晕之后才不透明，亮橘色的「完成」按钮会在金色光里显出鬼影。
        assertTrue(
            UnlockReveal.Scrim.endMs <= UnlockReveal.Glow.startMs,
            "遮罩必须在光晕起之前就压到不透明（实测 80/90/97% 都能看见鬼影）",
        )
    }

    @Test
    fun `每一拍都在总时长之内_且总时长没有长到让人等`() {
        // 这条抓到过真东西：第一版 TotalMs 写的是 Tail.endMs(1080)，
        // 而最晚结束的其实是 Burst(1220) —— 驱动时钟会停在 1080，
        // Burst 进度永远是 0.844，十四颗星尘冻在屏幕上不散。
        UnlockReveal.All.forEach { b ->
            assertTrue(b.startMs >= 0, "起点不能为负：$b")
            assertTrue(b.durationMs > 0, "时长必须为正：$b")
            assertTrue(
                b.endMs <= UnlockReveal.TotalMs,
                "$b 结束于 ${b.endMs}，超出总时长 ${UnlockReveal.TotalMs} —— 这一拍会被冻在半路",
            )
        }
        assertEquals(
            UnlockReveal.All.maxOf { it.endMs }, UnlockReveal.TotalMs,
            "总时长必须等于最晚那一拍的终点",
        )
        // 这层是插在结算页之后的，前面已经等了 1.2s（UNLOCK_DIALOG_DELAY_MS）。
        // 再花 1.5s 以上揭晓就从「仪式」变成「卡住了」。
        assertTrue(
            UnlockReveal.TotalMs in 700..1500,
            "总时长 ${UnlockReveal.TotalMs}ms 应落在 700..1500：短了没有仪式，长了像卡住",
        )
    }

    @Test
    fun `进度函数在边界上干净_未开始为0_已结束为1`() {
        val b = UnlockReveal.Art
        assertEquals(0f, UnlockReveal.progress(b, 0))
        assertEquals(0f, UnlockReveal.progress(b, b.startMs))
        assertEquals(1f, UnlockReveal.progress(b, b.endMs))
        assertEquals(1f, UnlockReveal.progress(b, b.endMs + 5000), "超出之后必须停在 1，不能继续涨")
        val mid = UnlockReveal.progress(b, b.startMs + b.durationMs / 2)
        assertTrue(abs(mid - 0.5f) < 0.02f, "中点应约为 0.5，实际 $mid")
    }

    @Test
    fun `光晕是涨起来再退下去_两端为0_中间有峰`() {
        val b = UnlockReveal.Glow
        assertEquals(0f, UnlockReveal.arc(b, b.startMs))
        val end = UnlockReveal.arc(b, b.endMs)
        assertTrue(abs(end) < 0.01f, "退场必须回到 0，实际 $end")
        val peak = UnlockReveal.arc(b, b.startMs + (b.durationMs * 0.35f).toInt())
        assertTrue(peak > 0.95f, "峰值应接近 1，实际 $peak")
        // 退得比涨得慢：画心显形时还应留着余光
        val quarterIn = UnlockReveal.arc(b, b.startMs + b.durationMs / 4)
        val quarterOut = UnlockReveal.arc(b, b.endMs - b.durationMs / 4)
        assertTrue(quarterOut > 0.2f, "退场四分之一处仍应有余光，实际 $quarterOut")
        assertTrue(quarterIn > 0f)
    }

    @Test
    fun `画心显形时光晕还没退完_两拍必须叠着`() {
        // 叠着才是一个连续动作；错开就成了「先闪一下，再放图」两件事。
        assertTrue(
            UnlockReveal.Art.startMs < UnlockReveal.Glow.endMs,
            "画心起点 ${UnlockReveal.Art.startMs} 必须早于光晕终点 ${UnlockReveal.Glow.endMs}",
        )
        val glowAtArtStart = UnlockReveal.arc(UnlockReveal.Glow, UnlockReveal.Art.startMs)
        assertTrue(glowAtArtStart > 0.1f, "画心起步时光晕应仍可见，实际 $glowAtArtStart")
    }

    /** 全部猫咪立绘只有这两种尺寸，宽高比 0.558 / 0.562 */
    private val artAspects = listOf(1143f / 2048f, 756f / 1344f)

    @Test
    fun `共享的立绘比例不宽于任何一张原画`() {
        // 比例一旦取宽了，所有用它算高的画框都会重新开始裁顶部。
        artAspects.forEach { a ->
            assertTrue(
                SKIN_ART_ASPECT <= a + 0.0005f,
                "SKIN_ART_ASPECT=$SKIN_ART_ASPECT 必须不宽于原画 $a",
            )
        }
    }

    @Test
    fun `按共享比例推出的画框_对任何一张原画都不裁切`() {
        listOf(64f, 96f, 208f, 320f).forEach { w ->
            val h = skinArtHeightFor(w)
            artAspects.forEach { a ->
                val needed = w / a
                assertTrue(
                    needed <= h + 0.5f,
                    "宽 ${w}dp 的画框高 ${h}dp，放原画 $a 需要 ${needed}dp —— 放不下就会裁",
                )
            }
        }
    }

    @Test
    fun `反证_两个旧画框确实都在削耳朵`() {
        // 这条不是测当前代码，是把 bug 本身钉在这里：同一道算术犯在两个文件，
        // 写出来才知道「看起来只是构图紧」的东西其实吃掉了多少。
        fun topCropDp(w: Float, h: Float): Float {
            val scaled = w / artAspects.min()   // Crop 铺满宽度后的实际高度
            return (scaled - h) / 2f            // 居中裁，顶部占一半
        }

        val dialogTopCrop = topCropDp(220f, 300f)   // 旧解锁弹窗
        val chipTopCrop = topCropDp(64f, 88f)       // 旧成就页图鉴卡
        assertTrue(dialogTopCrop > 45f, "旧弹窗顶部裁掉 ${dialogTopCrop}dp")
        assertTrue(chipTopCrop > 12f, "旧图鉴卡顶部裁掉 ${chipTopCrop}dp")
        assertTrue(
            chipTopCrop / 88f > 0.14f,
            "旧图鉴卡顶部裁掉了卡高的 ${chipTopCrop / 88f}，超过 14%",
        )

        // 现在两处都按共享比例推高度，顶部裁切量为 0
        assertEquals(0f, topCropDp(220f, skinArtHeightFor(220f)).coerceAtLeast(0f))
        assertEquals(0f, topCropDp(64f, skinArtHeightFor(64f)).coerceAtLeast(0f))
    }

    @Test
    fun `解锁画框高度在小屏上也放得下`() {
        // iPhone SE（第二代）667pt 是支持的最小高度（MinimumOSVersion 15.3）。
        // 画框之外还有标题、名字、说明、按钮与上下留白，粗估 190dp。
        val h = skinArtHeightFor(UNLOCK_ART_WIDTH_DP)
        val chrome = 190f
        assertTrue(h + chrome < 667f, "画框 ${h}dp + 其余 ${chrome}dp 必须塞进 667pt 的小屏")
    }
}
