package com.chaozheng.glim

import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.ui.skins.registry
import com.chaozheng.glim.ui.skins.skinLayerKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 钉住分层猫咪 registry 的两条约定。
 *
 * 背景（2026-12-21）：`skinLayerKey` 原本是 19 条
 * `SkinIds.X -> if (focus) "skin_x_focus" else "skin_x"` 的手写分支，
 * 改成了按命名推导。推导省掉了 34 行，但也把「漏写一条分支」这种**编译期**错误
 * 变成了**运行期静默回落**（查不到 key 就回落成长形态，画面上只是"皮肤没生效"，
 * 不会崩、不会报错，很容易一路混进发布包）。
 *
 * 所以这条测试是那次简化的前提：**每一款皮肤的常态与专注态都必须在 registry 里有对应项**。
 */
class CatStageRegistryTest {

    @Test
    fun 每款皮肤的常态都在registry里() {
        val missing = mutableListOf<String>()
        for (skin in SkinCatalog.all) {
            if (skin.id == SkinIds.MAINE_COON) continue // 默认猫走成长形态，不走皮肤层
            val key = skinLayerKey(skin.id)
            if (key !in registry) missing += key
        }
        assertTrue(
            missing.isEmpty(),
            "这些 key 不在 registry 里，画面上会静默回落成成长形态：$missing",
        )
    }

    @Test
    fun registry里不该再有专注态条目() {
        // 2026-12-23：专注页退回 #115 之前的渲染 —— 整幅不透明原画满屏，
        // 不画房间、不用分层图。于是 registry 不再需要 *_focus，19 张
        // layer_*_focus.png 也已删除（−2.25 MB）。
        //
        // 这条拦的是「哪天有人想让专注页再用回分层图」：那 19 张抠像没有一张干净
        // （六款成就皮肤每张 45–56 块孤立碎屑、半透明边缘占 3%；十张整版画
        // 根本没有可抠的轮廓），而首页看不出来、专注页一虚化就全浮出来。
        // 真要走回去，先把母图重画成「主体完整、四周留白」，别直接加 key。
        val focusKeys = registry.keys.filter { it.endsWith("_focus") }.sorted()
        assertTrue(focusKeys.isEmpty(), "registry 里又出现了专注态条目：$focusKeys")
    }

    @Test
    fun 成长形态与姿态的key都在registry里() {
        val keys = listOf(
            "cat_eyes_closed",
            "cat_form_1", "cat_form_2", "cat_form_3", "cat_form_4",
            "pose_back", "pose_back_rear", "pose_squint",
        )
        for (k in keys) assertTrue(k in registry, "registry 缺少 $k")
    }

    @Test
    fun 领口是否被占由锚点推导而不是手写() {
        // neckOccupied 现在是派生属性。这条测试保证它和锚点永远一致 ——
        // 两者写拧的后果是领结挂在披风上，或者该戴的猫戴不上，而编译器不会吭声。
        for ((key, asset) in registry) {
            assertEquals(
                asset.profile.neckAnchorX == null,
                asset.neckOccupied,
                "$key 的 neckOccupied 与领口锚点对不上",
            )
            // 锚点要么两个都有，要么两个都没有
            assertEquals(
                asset.profile.neckAnchorX == null,
                asset.profile.neckAnchorY == null,
                "$key 的领口锚点只写了一半",
            )
        }
    }

    @Test
    fun 能戴纪念日领结的条目是这几条() {
        // 这是**产品口径**，不是实现细节：100 天 / 365 天领结是免费奖励，
        // 而现在 51 条里只有 9 条领口是空的 —— 20 款皮肤里只有 3 款戴得上。
        // 新增皮肤时这条会挂，那时请**有意识地**决定：是给它留领口，还是接受戴不上。
        val wearable = registry.filterValues { !it.neckOccupied }.keys.sorted()
        assertEquals(
            listOf(
                "cat_form_1", "cat_form_2", "cat_form_3",
                "pose_back_rear", "pose_squint",
                "skin_american_shorthair", "skin_chinchilla",
                "skin_orange", "skin_orange_playing",
            ),
            wearable,
            "能戴领结的条目变了。确认是有意的，再改这条期望值",
        )
    }
}
