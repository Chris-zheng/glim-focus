package com.chaozheng.glim

import com.chaozheng.glim.domain.focus.FocusResult
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.ui.skins.catDisplayImagePath
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * 结算页画哪只猫。
 *
 * 现场问题（2026-12-22）：用户穿着某款皮肤，每次专注结束，结算页画的却是
 * **月亮上那只闭眼小猫**，而同一时刻首页显示正常。
 *
 * 成因是「同一只猫由两个来源拼出来」。结算页要靠 (formLevel, awakened, skinId)
 * 三个值决定画面，而当时只有 formLevel 走结算结果，另外两个在专注页用
 * `cat?.currentSkinId ?: MAINE_COON` / `cat?.awakened ?: false` 从
 * `catRepository.observeCat()` 里取。那个 Flow 的类型是 `Flow<CatProfileEntity?>`，
 * 首次发射到达之前给的就是 null —— 两个值于是**一起**退回默认值，正好凑齐
 * 「认不出皮肤」+「没睁眼」，落到 `cat_eyes_closed` 这一支。首页是另一处独立收集、
 * 早就发射过，所以只有结算这一屏错，更难被发现。
 *
 * 这与 [GrowthAdvanceTest] 记的是同一个坑的两半：那次修的是「它长大了」每次都弹，
 * 修法也一样 —— 把判定搬进 [FocusResult]，不让 UI 侧在 Compose 时序里猜。
 *
 * 真正的防线是 `SettlementScreen` 已经删掉了 form / skinId / awakened 三个参数，
 * 调用方无从传错。下面钉的是这条防线背后的口径。
 */
class SettlementCatArtTest {

    private val allForms = listOf(1, 2, 3, 4)

    @Test
    fun 穿着皮肤时任何形态都画皮肤本身() {
        // 皮肤图是一张固定原画，与成长档位无关。只要 skinId 传到了，
        // 形态和睁眼就都影响不了画面 —— 所以「穿着皮肤还画出幼猫」只可能是 skinId 丢了。
        for (skin in SkinCatalog.all) {
            if (skin.id == SkinIds.MAINE_COON) continue
            val expected = catDisplayImagePath(form = 3, awakened = true, skinId = skin.id)
            for (form in allForms) {
                for (awakened in listOf(false, true)) {
                    assertEquals(
                        expected,
                        catDisplayImagePath(form, awakened, skin.id),
                        "${skin.id} 在 form=$form awakened=$awakened 下画的不是自己",
                    )
                }
            }
        }
    }

    @Test
    fun 闭眼小猫只属于缅因猫的未睁眼幼猫() {
        val eyesClosed = catDisplayImagePath(form = 1, awakened = false, skinId = SkinIds.MAINE_COON)
        assertTrue(eyesClosed.endsWith("cat_eyes_closed.jpg"), "期望闭眼小猫，实际 $eyesClosed")

        // 任何一款皮肤、任何形态，都不该掉进这一支
        for (skin in SkinCatalog.all) {
            if (skin.id == SkinIds.MAINE_COON) continue
            for (form in allForms) {
                assertNotEquals(
                    eyesClosed,
                    catDisplayImagePath(form, awakened = false, skinId = skin.id),
                    "${skin.id}（form=$form）退化成了闭眼小猫",
                )
            }
        }
    }

    @Test
    fun 结算结果自带外观而不是让UI去猜() {
        // FocusResult 必须同时带着形态、皮肤与睁眼 —— 三个一起，才拼得出一只猫。
        // 这条会在有人把其中任何一个从 FocusResult 里拿掉时挂掉。
        val dressed = FocusResult(
            actualSeconds = 1500,
            expEarned = 25,
            unlockedSkinId = null,
            completed = true,
            formLevel = 1,          // 刻意用最小档位：皮肤必须压过它
            skinId = SkinIds.SCHOLAR,
            awakened = false,       // 刻意没睁眼：皮肤必须压过它
        )
        val art = catDisplayImagePath(dressed.formLevel, dressed.awakened, dressed.skinId)
        assertTrue(
            art.endsWith("skin_scholar.jpg"),
            "穿着学者猫、形态 1、未睁眼 —— 结算页仍必须画学者猫，实际画的是 $art",
        )
    }

    @Test
    fun 默认缅因猫仍按成长档位走() {
        // 修复不能顺手把默认猫的成长表现也压掉：没穿皮肤时，形态照常决定画面。
        val paths = allForms.map { catDisplayImagePath(it, awakened = true, skinId = SkinIds.MAINE_COON) }
        assertEquals(paths.distinct().size, paths.size, "四个形态应当画四张不同的图：$paths")
        assertTrue(paths[0].endsWith("cat_form_1.jpg"))
        assertTrue(paths[3].endsWith("cat_form_4.jpg"))
    }
}
