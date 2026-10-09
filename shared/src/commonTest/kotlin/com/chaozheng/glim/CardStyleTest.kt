package com.chaozheng.glim

import com.chaozheng.glim.domain.card.CardStyleCatalog
import com.chaozheng.glim.domain.card.CardStyleIds
import com.chaozheng.glim.domain.card.canSelectCardStyle
import com.chaozheng.glim.domain.card.resolveCardStyleId
import com.chaozheng.glim.domain.card.showStamp
import com.chaozheng.glim.ui.share.POLAROID_H
import com.chaozheng.glim.ui.share.POLAROID_W
import com.chaozheng.glim.ui.share.polaroidHeadlineSize
import com.chaozheng.glim.ui.share.polaroidWindow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * 拍立得日记卡的版式与印章判定。
 *
 * 最重要的一条在 [基础版式永远免费]：分享卡是唯一的零成本获客回路，
 * 任何一次重构都不许把它锁进 Pro。
 */
class CardStyleTest {

    @Test
    fun 基础版式永远免费() {
        val classic = CardStyleCatalog.classic
        assertFalse(classic.isPro)
        assertTrue(canSelectCardStyle(classic, isPro = false))
        // 没买的人拿到的就是它，而且拿得到
        assertEquals(CardStyleIds.CLASSIC, resolveCardStyleId(savedId = null, isPro = false))
    }

    @Test
    fun 没买时Pro版式落回经典() {
        assertEquals(CardStyleIds.CLASSIC, resolveCardStyleId(CardStyleIds.NIGHT, isPro = false))
        assertEquals(CardStyleIds.CLASSIC, resolveCardStyleId(CardStyleIds.FILM, isPro = false))
    }

    @Test
    fun 买了就按所选出图() {
        assertEquals(CardStyleIds.NIGHT, resolveCardStyleId(CardStyleIds.NIGHT, isPro = true))
        assertEquals(CardStyleIds.KRAFT, resolveCardStyleId(CardStyleIds.KRAFT, isPro = true))
    }

    @Test
    fun 版式认不出时也能出图() {
        assertEquals(CardStyleIds.CLASSIC, resolveCardStyleId("washi-tape", isPro = true))
    }

    @Test
    fun 未购买强制盖印章() {
        // 免费版式的代价写在明面上：想关也关不掉
        assertTrue(showStamp(isPro = false, wantStamp = false))
        assertTrue(showStamp(isPro = false, wantStamp = true))
    }

    @Test
    fun 购买后印章可开可关() {
        assertTrue(showStamp(isPro = true, wantStamp = true))
        assertFalse(showStamp(isPro = true, wantStamp = false))
    }

    @Test
    fun 三套付费版式各不相同() {
        val pro = CardStyleCatalog.all.filter { it.isPro }
        assertEquals(3, pro.size)
        assertEquals(3, pro.map { it.paperHex }.toSet().size)
        // 齿孔只属于胶片一款，否则"胶片"就不成其为一个版式
        assertEquals(listOf(CardStyleIds.FILM), pro.filter { it.sprockets }.map { it.id })
    }

    @Test
    fun 版式id唯一且都能取回() {
        val ids = CardStyleCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        ids.forEach { assertNotNull(CardStyleCatalog.byId(it)) }
    }

    @Test
    fun 卡片是三比四() {
        assertEquals(3f / 4f, POLAROID_W.toFloat() / POLAROID_H.toFloat())
    }

    @Test
    fun 照片窗口是正方形且下方留白最宽() {
        val win = polaroidWindow()
        assertEquals(win.width, win.height)
        // 拍立得的比例特征：下方那条白边明显宽过上方
        val bottom = POLAROID_H - win.bottom
        assertTrue(bottom > win.top * 2f, "下边距 $bottom 应明显宽于上边距 ${win.top}")
    }

    @Test
    fun 长句字号退让() {
        val short = polaroidHeadlineSize(10)
        val mid = polaroidHeadlineSize(30)
        val long = polaroidHeadlineSize(80)
        assertTrue(short > mid && mid > long, "字号应随句子变长而变小：$short / $mid / $long")
    }
}
