package com.chaozheng.glim

import com.chaozheng.glim.design.PAW_CORNER
import com.chaozheng.glim.design.PAW_SLOTS
import com.chaozheng.glim.design.pawHeadingDeg
import com.chaozheng.glim.design.pawSide
import com.chaozheng.glim.design.pawStepTarget
import com.chaozheng.glim.design.perimeterPoint
import com.chaozheng.glim.design.perimeterTangentDeg
import com.chaozheng.glim.design.wrap01
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 边缘爪印进度的几何。
 *
 * 值得单测的理由：这段几何错了不会崩，只会让进度整体偏移或爪印朝向反了 ——
 * 而「亮点比真实进度早了 1/4 圈」这种错，在真机上盯着看半天也未必看得出来。
 */
class PawTrailGeometryTest {

    private val w = 400f
    private val h = 600f
    private val perim = 2 * (w + h)   // 2000

    private fun assertNear(expected: Float, actual: Float, tol: Float = 0.01f) {
        assertTrue(abs(expected - actual) <= tol, "expected≈$expected but was $actual")
    }

    @Test
    fun `起点在顶边中央`() {
        val p = perimeterPoint(w, h, 0f)
        assertNear(w / 2f, p.x)
        assertNear(0f, p.y)
    }

    @Test
    fun `顺时针经过四个角`() {
        // 顶边中央 → 右上角 走了 w/2，占周长 0.1
        perimeterPoint(w, h, 0.1f).let { assertNear(w, it.x); assertNear(0f, it.y) }
        // 再向下走 h，累计 (w/2 + h) / perim = 0.4
        perimeterPoint(w, h, 0.4f).let { assertNear(w, it.x); assertNear(h, it.y) }
        // 再向左走 w，累计 0.6
        perimeterPoint(w, h, 0.6f).let { assertNear(0f, it.x); assertNear(h, it.y) }
        // 再向上走 h，累计 0.9
        perimeterPoint(w, h, 0.9f).let { assertNear(0f, it.x); assertNear(0f, it.y) }
    }

    @Test
    fun `走满一圈回到原点`() {
        val a = perimeterPoint(w, h, 0f)
        val b = perimeterPoint(w, h, 1f)
        assertNear(a.x, b.x)
        assertNear(a.y, b.y)
        assertEquals(0f, wrap01(1f))
        assertNear(0.25f, wrap01(-0.75f))
    }

    @Test
    fun `路径连续无跳变`() {
        // 每一小步的位移都应约等于 周长 x 步长；一旦分支写错就会出现整段跃迁
        val steps = 500
        val expected = perim / steps
        var prev = perimeterPoint(w, h, 0f)
        for (i in 1..steps) {
            val cur = perimeterPoint(w, h, i.toFloat() / steps)
            val d = abs(cur.x - prev.x) + abs(cur.y - prev.y)  // 直角路径，曼哈顿距离即弧长
            assertTrue(abs(d - expected) < 0.5f, "step $i moved $d, expected ≈$expected")
            prev = cur
        }
    }

    @Test
    fun `爪印朝向行进方向`() {
        // 0° = 趾尖朝上；顶边向右走应转 90°，右边向下 180°，底边向左 270°，左边向上 0°
        val eps = 0.01f
        assertNear(90f, perimeterTangentDeg(w, h, 0.05f, eps))
        assertNear(180f, perimeterTangentDeg(w, h, 0.25f, eps))
        assertNear(270f, perimeterTangentDeg(w, h, 0.5f, eps))
        assertNear(0f, perimeterTangentDeg(w, h, 0.75f, eps))
    }

    @Test
    fun `转角处角度是渐变而非突跳`() {
        // 用割线求方向的全部意义在此：跨过右上角时应给出中间角度，
        // 若改成按边写死角度，这里会从 90 直接跳到 180，视觉上爪子会"啪"地翻转
        val eps = 0.01f
        val atCorner = perimeterTangentDeg(w, h, 0.1f, eps)
        assertTrue(atCorner > 90f && atCorner < 180f, "corner angle was $atCorner")
        assertNear(135f, atCorner)

        // 进入转角前后应单调过渡
        val before = perimeterTangentDeg(w, h, 0.1f - eps / 2f, eps)
        val after = perimeterTangentDeg(w, h, 0.1f + eps / 2f, eps)
        assertTrue(before in 90f..atCorner, "before=$before")
        assertTrue(after in atCorner..180f, "after=$after")
    }

    // —— 阵发步态的量化 ——

    @Test
    fun `两端对齐 起点在第零步 终点走满一圈`() {
        assertEquals(0, pawStepTarget(0f))
        assertEquals(33, pawStepTarget(1f))
        // 越界输入不应该把猫送出圈外
        assertEquals(0, pawStepTarget(-0.5f))
        assertEquals(33, pawStepTarget(2f))
    }

    @Test
    fun `按组推进 组内静止`() {
        // 一组 = 3 步；进度走完 1/11 圈目标才前进一组
        val oneBurst = 1f / 11f
        assertEquals(0, pawStepTarget(oneBurst * 0.99f), "还没到就不该抬脚")
        assertEquals(3, pawStepTarget(oneBurst))
        assertEquals(3, pawStepTarget(oneBurst * 1.99f), "组内应当停着不动")
        assertEquals(6, pawStepTarget(oneBurst * 2f))
    }

    @Test
    fun `目标单调不倒退 且永远落在合法落脚点上`() {
        var prev = 0
        for (i in 0..1000) {
            val v = pawStepTarget(i / 1000f)
            assertTrue(v >= prev, "progress=${i / 1000f} 时目标从 $prev 退到 $v")
            assertTrue(v % 3 == 0, "目标 $v 不是整组")
            assertTrue(v in 0..33, "目标 $v 越界")
            prev = v
        }
        assertEquals(33, prev)
    }

    // —— 圆角路径：2026-12-23 修「转弯不自然」后补的 ——

    @Test
    fun `圆角路径上单步转角不超过50度`() {
        // 这条才是真机上「拐弯是转还是跳」的判据。
        // 直角路径（r = 0）下实测：四个角里两个一步硬转 90°，
        // 另两个夹一枚 51° 的歪脚印而邻居全是轴对齐 —— 两种都读作「跳」。
        // 圆角把 90° 摊到一段有长度的弧上；r = 0.17 短边时单步最大 50°。
        val rw = 356f   // iPhone 17 Pro Max 上的内缩矩形实测值
        val rh = 803f
        val corner = 440f * PAW_CORNER

        var worst = 0f
        for (i in 0 until PAW_SLOTS) {
            val a = pawHeadingDeg(rw, rh, i, corner)
            val b = pawHeadingDeg(rw, rh, i + 1, corner)
            val turn = abs(((b - a + 540f) % 360f) - 180f)
            if (turn > worst) worst = turn
        }
        assertTrue(worst <= 52f, "单步最大转角 $worst°，拐弯又变成跳了")

        // 同时确认圆角真的生效了：直角路径下必定出现 90° 的硬转
        var worstSharp = 0f
        for (i in 0 until PAW_SLOTS) {
            val a = pawHeadingDeg(rw, rh, i, 0f)
            val b = pawHeadingDeg(rw, rh, i + 1, 0f)
            val turn = abs(((b - a + 540f) % 360f) - 180f)
            if (turn > worstSharp) worstSharp = turn
        }
        assertTrue(worstSharp > 80f, "直角路径本应有接近 90° 的硬转，实测 $worstSharp°")
    }

    @Test
    fun `圆角路径仍然闭合且处处等速`() {
        val corner = 60f
        val steps = 500
        var prev = perimeterPoint(w, h, 0f, corner)
        val ds = mutableListOf<Float>()
        for (i in 1..steps) {
            val cur = perimeterPoint(w, h, i.toFloat() / steps, corner)
            val dx = cur.x - prev.x
            val dy = cur.y - prev.y
            ds += kotlin.math.sqrt(dx * dx + dy * dy)
            prev = cur
        }
        // 弧长参数化：每一小步的欧氏位移都该一样（直边与圆弧段不得有快慢差）
        val mean = ds.average().toFloat()
        for ((i, d) in ds.withIndex()) {
            assertTrue(abs(d - mean) < mean * 0.05f, "第 $i 步走了 $d，均值 $mean —— 圆弧段与直边不等速")
        }
        // 闭合
        val a = perimeterPoint(w, h, 0f, corner)
        val b = perimeterPoint(w, h, 1f, corner)
        assertNear(a.x, b.x); assertNear(a.y, b.y)
    }

    @Test
    fun `脚印左右交替按绝对步数而不是拖尾序号`() {
        // 修掉的 bug：原先写 `if (i % 2 == 0)`，i 是「倒数第几枚」，
        // 每迈一步所有脚印的 i 都 +1 → 整条拖尾每一枚都镜像翻到路径另一侧。
        // 现在签名吃的是 step，同一枚物理脚印在任何一帧里侧别都一样。
        val physicalStep = 10
        val sides = (10..15).map { headStep ->
            @Suppress("UNUSED_VARIABLE") val trailIndex = headStep - physicalStep
            pawSide(physicalStep)   // 与 headStep / trailIndex 无关
        }
        assertTrue(sides.distinct().size == 1, "同一枚脚印在连续帧里换了边：$sides")

        // 相邻两步仍要左右交替 —— 这是「脚印」与「盖章」的区别
        for (i in 0 until 8) {
            assertTrue(pawSide(i) != pawSide(i + 1), "第 $i 步与第 ${i + 1} 步落在同一侧")
        }
    }
}
