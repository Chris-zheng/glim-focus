package com.chaozheng.glim

import com.chaozheng.glim.ui.focus.tapOutcome
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 专注页三条手势的判定。这段逻辑只在真机上看得见效果，而它们互相耦合在
 * 「双击 = 先切一次模式再切回来」这个配对技巧上 —— 所以在这里把每种组合断言掉。
 *
 * 修复的现场：界面静置 10 秒自动淡出后，用户点一下想唤醒，
 * 结果把 `Countdown 14:52` 变成了 `Stopwatch 01:24`（正计时没有终点，永远等不到到点）。
 */
class FocusTapGestureTest {

    @Test
    fun `界面正常显示时的单击仍然切换模式`() {
        val o = tapOutcome(wokeFromDim = false, pairedWithPreviousTap = false, previousTapToggledMode = false)
        assertTrue(o.toggleMode, "正常单击必须切模式（原设计）")
        assertFalse(o.toggleHidden)
        assertTrue(o.rememberAsLastTap, "要计入配对窗口，否则双击失效")
        assertTrue(o.lastTapToggledMode, "要记住它切过，双击才能撤销")
    }

    @Test
    fun `自动淡出后的第一次点击只唤回界面，不切模式`() {
        val o = tapOutcome(wokeFromDim = true, pairedWithPreviousTap = false, previousTapToggledMode = false)
        assertFalse(o.toggleMode, "这是本次修复的核心：唤醒不该顺手改模式")
        assertFalse(o.toggleHidden)
        assertTrue(o.rememberAsLastTap, "仍要计入配对窗口，使「隐去下双击」还能切隐形微光")
        assertFalse(o.lastTapToggledMode)
    }

    @Test
    fun `正常显示时的双击：净效果只有切换隐形微光`() {
        // 第一下：正常单击 → 切模式
        val first = tapOutcome(wokeFromDim = false, pairedWithPreviousTap = false, previousTapToggledMode = false)
        assertTrue(first.toggleMode)
        // 第二下：落在双击窗口内 → 撤销刚才那次切换 + 切隐形
        val second = tapOutcome(
            wokeFromDim = false,
            pairedWithPreviousTap = true,
            previousTapToggledMode = first.lastTapToggledMode,
        )
        assertTrue(second.toggleMode, "要撤销第一下的切换")
        assertTrue(second.toggleHidden)
        assertFalse(second.rememberAsLastTap, "双击后清空配对窗口，避免第三下被误配")
        assertFalse(second.lastTapToggledMode)
    }

    @Test
    fun `隐去状态下双击：仍然是「只切隐形微光」`() {
        // 第一下：隐去 → 只唤回，不切模式
        val first = tapOutcome(wokeFromDim = true, pairedWithPreviousTap = false, previousTapToggledMode = false)
        assertFalse(first.toggleMode)
        assertTrue(first.rememberAsLastTap)
        // 第二下：与改动前同样的净效果 —— 不切模式（没有可撤销的切换），只切隐形
        val second = tapOutcome(
            wokeFromDim = true,
            pairedWithPreviousTap = true,
            previousTapToggledMode = first.lastTapToggledMode,
        )
        assertFalse(second.toggleMode, "第一下没切过，第二下就不该切")
        assertTrue(second.toggleHidden, "双击手势本身必须完好")
    }

    @Test
    fun `隐形微光状态的单击只唤回，不切模式`() {
        // timer.isHidden 为真时，wokeFromDim 也为真（uiVisible 仍可能是 true）
        val o = tapOutcome(wokeFromDim = true, pairedWithPreviousTap = false, previousTapToggledMode = false)
        assertFalse(o.toggleMode, "粘性隐形状态下的单击同样不该悄悄改模式")
        assertFalse(o.toggleHidden, "单击不负责退出隐形，退出仍是双击的职责")
    }

    @Test
    fun `配对窗口清空后，下一次点击重新按单击处理`() {
        // lastTapAt == 0 时 nowT - lastTapAt 必然大于窗口，调用方传 false
        val o = tapOutcome(wokeFromDim = false, pairedWithPreviousTap = false, previousTapToggledMode = true)
        assertTrue(o.toggleMode)
        assertTrue(o.lastTapToggledMode)
    }
}
