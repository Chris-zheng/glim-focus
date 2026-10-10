package com.chaozheng.glim

import com.chaozheng.glim.domain.ambience.AmbienceCatalog
import com.chaozheng.glim.domain.ambience.AmbienceIds
import com.chaozheng.glim.domain.ambience.AmbienceKind
import com.chaozheng.glim.domain.ambience.canSelectAmbience
import com.chaozheng.glim.domain.ambience.resolveAmbienceId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * 氛围包的降级判定。
 *
 * 这里守的是两条红线：
 *  - 没买 / 数据坏了，一律落回"跟随昼夜"，**不能挡住专注**；
 *  - 卖环境不卖猫：目录里不许出现影响猫或进度的字段（靠下面最后两条钉住）。
 */
class AmbiencePackTest {

    @Test
    fun 没选过时跟随昼夜() {
        assertEquals(AmbienceIds.NONE, resolveAmbienceId(savedId = null, isPro = true))
    }

    @Test
    fun id认不出时跟随昼夜() {
        // 老版本写进去的 id、或 prefs 被外部篡改
        assertEquals(AmbienceIds.NONE, resolveAmbienceId(savedId = "thunderstorm", isPro = true))
    }

    @Test
    fun 没买时Pro包不生效() {
        assertEquals(AmbienceIds.NONE, resolveAmbienceId(savedId = AmbienceIds.RAIN, isPro = false))
    }

    @Test
    fun 买了就按所选生效() {
        assertEquals(AmbienceIds.RAIN, resolveAmbienceId(savedId = AmbienceIds.RAIN, isPro = true))
        assertEquals(AmbienceIds.FIREPLACE, resolveAmbienceId(AmbienceIds.FIREPLACE, isPro = true))
    }

    @Test
    fun 退款后自动落回而不是报错() {
        // 买过、选了雨、之后退款：选择本身留在 prefs（买回来不丢），但生效的是 none
        val saved = AmbienceIds.SNOW
        assertEquals(AmbienceIds.SNOW, resolveAmbienceId(saved, isPro = true))
        assertEquals(AmbienceIds.NONE, resolveAmbienceId(saved, isPro = false))
    }

    @Test
    fun 免费包任何时候都能选() {
        val none = AmbienceCatalog.none
        assertTrue(canSelectAmbience(none, isPro = false))
        assertTrue(canSelectAmbience(none, isPro = true))
    }

    @Test
    fun 锁着的包不能选但仍在目录里() {
        val rain = AmbienceCatalog.byId(AmbienceIds.RAIN)
        assertNotNull(rain)
        assertFalse(canSelectAmbience(rain, isPro = false))
        // 看得见才知道买了有什么：目录不因未购买而缩短
        assertEquals(5, AmbienceCatalog.all.size)
    }

    @Test
    fun 兜底包永远免费且无粒子() {
        assertFalse(AmbienceCatalog.none.isPro)
        assertEquals(AmbienceKind.NONE, AmbienceCatalog.none.kind)
        assertEquals(0f, AmbienceCatalog.none.density)
    }

    @Test
    fun 四套付费氛围各不相同() {
        val pro = AmbienceCatalog.all.filter { it.isPro }
        assertEquals(4, pro.size)
        assertEquals(4, pro.map { it.kind }.toSet().size)   // 形态不重复
        assertEquals(4, pro.map { it.tintHex }.toSet().size) // 颜色不重复
        assertTrue(pro.all { it.density > 0f })
    }

    @Test
    fun id唯一且都能按id取回() {
        val ids = AmbienceCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        ids.forEach { assertNotNull(AmbienceCatalog.byId(it)) }
    }
}
