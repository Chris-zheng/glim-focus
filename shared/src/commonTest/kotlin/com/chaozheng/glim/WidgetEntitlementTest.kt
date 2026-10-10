package com.chaozheng.glim

import com.chaozheng.glim.domain.widget.WidgetSnapshot
import com.chaozheng.glim.domain.widget.widgetSnapshotFor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 小组件的 Glim+ 权益门。
 *
 * 这里守的是一条容易被绕过的线：小组件跑在**独立进程**，读的是共享容器
 * （iOS AppGroup / Android SharedPreferences）。只要真实数据写进去了，
 * 未购买的人把小组件拖上桌面就能看到 —— 所以未解锁时根本不能写。
 */
class WidgetEntitlementTest {

    private val real = WidgetSnapshot(
        todayMinutes = 48,
        formLevel = 3,
        catName = "小满",
        awakened = true,
        todaySentence = "它在门口坐了一会儿。",
        currentStreakDays = 12,
        lastUpdatedMillis = 1_760_000_000_000L,
    )

    @Test
    fun 已购买时原样写入并标记解锁() {
        val out = widgetSnapshotFor(real, isPro = true)
        assertTrue(out.unlocked)
        assertEquals(48, out.todayMinutes)
        assertEquals("小满", out.catName)
        assertEquals(12, out.currentStreakDays)
    }

    @Test
    fun 未购买时共享容器里不留任何真实数据() {
        val out = widgetSnapshotFor(real, isPro = false)
        assertFalse(out.unlocked)
        assertEquals(0, out.todayMinutes)
        assertEquals("", out.catName)
        assertEquals("", out.todaySentence)
        assertEquals(0, out.currentStreakDays)
        assertEquals(0L, out.lastUpdatedMillis)
    }

    @Test
    fun 退款后不会留下上周的数据() {
        // 先买过、写过真实数据，再退款 —— 下一次结算必须把它擦掉，
        // 否则桌面上会一直停着购买期间的记录
        val whileOwned = widgetSnapshotFor(real, isPro = true)
        assertEquals(48, whileOwned.todayMinutes)
        val afterRefund = widgetSnapshotFor(real, isPro = false)
        assertEquals(0, afterRefund.todayMinutes)
        assertFalse(afterRefund.unlocked)
    }

    @Test
    fun 默认构造是锁着的() {
        // 共享容器被清空 / 首次安装读不到值时，缺省必须是"锁着"，不能默认放行
        assertFalse(WidgetSnapshot().unlocked)
    }
}
