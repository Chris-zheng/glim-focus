package com.chaozheng.glim

import com.chaozheng.glim.design.CatPoseFamily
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
    fun 每款皮肤的常态与专注态都在registry里() {
        val missing = mutableListOf<String>()
        for (skin in SkinCatalog.all) {
            if (skin.id == SkinIds.MAINE_COON) continue // 默认猫走成长形态，不走皮肤层
            for (focus in listOf(false, true)) {
                val key = skinLayerKey(skin.id, focus)
                if (key !in registry) missing += key
            }
        }
        assertTrue(
            missing.isEmpty(),
            "这些 key 不在 registry 里，画面上会静默回落成成长形态：$missing",
        )
    }

    @Test
    fun 成长形态与姿态的key都在registry里() {
        val keys = listOf(
            "cat_eyes_closed",
            "cat_form_1", "cat_form_1_focus",
            "cat_form_2", "cat_form_2_focus",
            "cat_form_3", "cat_form_3_focus",
            "cat_form_4", "cat_form_4_focus",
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

    @Test
    fun 整版自带场景的条目是这十条() {
        // 这同样是**产品口径**：哪些专注态图「没有可抠的轮廓」。
        //
        // 背景（2026-12-22）：976a3b1 把 47 张猫图一次性批量抠了透明层，对真·猫咪有效，
        // 对整版画无效 —— 这 10 张的母图里，猫连同脚下的纸、阳光、花田、云、咖啡漩涡、
        // 五线谱一起画死。抠出来的 alpha 是一大团带毛边的色块：
        // skin_morning_glory_focus 有 800 块孤立碎屑（占 4.13% 不透明像素），
        // skin_focus_buddy_focus 下边 98% 实心（它就是个矩形）。
        // 贴到专注页虚化房间上，纸边和碎屑全浮出来 —— 而首页因为用的是另一套干净抠像，没事。
        //
        // **新增皮肤时这条会挂**，那时请先看一眼母图再决定：
        // 主体完整、四周留白 → 当精灵进房间；猫和场景画死在一起 → 走满幅，别抠。
        val plates = registry
            .filterValues { it.profile.poseFamily == CatPoseFamily.SELF_CONTAINED_PLATE }
            .keys.sorted()
        assertEquals(
            listOf(
                "cat_form_3_focus",
                "skin_american_shorthair_focus", "skin_angel_focus", "skin_chinchilla_focus",
                "skin_coffee_master_focus", "skin_focus_buddy_focus", "skin_misty_night_focus",
                "skin_morning_glory_focus", "skin_orange_focus", "skin_rhythm_focus",
            ),
            plates,
            "整版自带场景的条目变了。确认新图确实没有可抠的轮廓，再改这条期望值",
        )
    }

    @Test
    fun 满幅族不带舞台锚点() {
        // 满幅铺满整屏，widthFraction / stageX / stageY / spriteAnchor* 四个字段统统不参与绘制。
        // 这条拦的是「从精灵条目复制粘贴过来，顺手把一串旧锚点也带进来」——
        // 那些数字不会报错、不会生效，只会让下一个读 registry 的人以为它们有意义。
        for ((key, asset) in registry) {
            if (!asset.profile.poseFamily.isFullBleed) continue
            val p = asset.profile.placement
            assertEquals(1f, p.widthFraction, "$key 是满幅族，widthFraction 必须是 1f")
            assertEquals(0.5f, p.stageX, "$key 是满幅族，stageX 必须是 0.5f")
            assertEquals(0.5f, p.stageY, "$key 是满幅族，stageY 必须是 0.5f")
            assertEquals(0.5f, p.spriteAnchorX, "$key 是满幅族，spriteAnchorX 必须是 0.5f")
            assertEquals(0.5f, p.spriteAnchorY, "$key 是满幅族，spriteAnchorY 必须是 0.5f")
            assertTrue(asset.neckOccupied, "$key 是满幅族，画里没有可挂领结的领口")
        }
    }
}
