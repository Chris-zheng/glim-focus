package com.chaozheng.glim

import com.chaozheng.glim.model.FocusIntents
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.ui.skins.PROGRESSLESS_UNLOCK_KEYS
import com.chaozheng.glim.ui.skins.SkinProgressData
import com.chaozheng.glim.ui.skins.SKIN_CHIP_GAP_DP
import com.chaozheng.glim.ui.skins.WARDROBE_WIDE_COLUMNS
import com.chaozheng.glim.ui.skins.WARDROBE_WIDE_MIN_DP
import com.chaozheng.glim.ui.skins.skinArtHeightFor
import com.chaozheng.glim.ui.skins.skinChipArtWidthDp
import com.chaozheng.glim.ui.skins.skinChipWidthDp
import com.chaozheng.glim.ui.skins.skinProgress
import com.chaozheng.glim.ui.skins.wardrobePreviewWidthDp
import kotlin.math.abs
import kotlin.math.floor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SkinWardrobeTest {

    private fun data(
        totalSeconds: Long = 0,
        intentCounts: Map<String, Int> = emptyMap(),
        completedCount: Int = 0,
        activeDays: Int = 0,
        nightSeconds: Long = 0,
        morningDays: Int = 0,
        weekSeconds: Long = 0,
    ) = SkinProgressData(
        totalSeconds, intentCounts, completedCount,
        activeDays, nightSeconds, morningDays, weekSeconds,
    )

    /** 六个意图全部拉满 */
    private fun allIntents(n: Int) = FocusIntents.all.associate { it.id to n }

    @Test
    fun `每个解锁条件要么能算进度_要么登记在豁免清单里`() {
        // 这条挡的是「新增一款皮肤，带来一个新 unlockKey，两边都没登记」——
        // 后果不是崩溃，是那款皮肤永远显示一条没有进度的条件，
        // 用户看不出自己离它还有多远，而且没人会发现。
        val zero = data()
        val full = data(
            totalSeconds = 1_000_000, intentCounts = allIntents(999), completedCount = 999,
            activeDays = 999, nightSeconds = 1_000_000, morningDays = 999,
            weekSeconds = 1_000_000,
        )
        val uncovered = SkinCatalog.all
            .map { it.unlockKey }
            .distinct()
            .filter { key ->
                val spec = SkinCatalog.all.first { it.unlockKey == key }
                skinProgress(spec, zero) == null && skinProgress(spec, full) == null
            }
            .toSet()

        assertEquals(
            PROGRESSLESS_UNLOCK_KEYS, uncovered,
            "算不出进度的 unlockKey 必须与豁免清单完全一致。" +
                "多出来的要么补进 skinProgress，要么补进清单并写明理由；" +
                "少掉的说明清单过期了。",
        )
    }

    @Test
    fun `能算进度的条件_没做时为0_做满时为1`() {
        val zero = data()
        val full = data(
            totalSeconds = 1_000_000, intentCounts = allIntents(999), completedCount = 999,
            activeDays = 999, nightSeconds = 1_000_000, morningDays = 999,
            weekSeconds = 1_000_000,
        )
        SkinCatalog.all
            .filter { it.unlockKey !in PROGRESSLESS_UNLOCK_KEYS }
            .forEach { spec ->
                assertEquals(0f, skinProgress(spec, zero), "${spec.id} 零进度时应为 0")
                assertEquals(1f, skinProgress(spec, full), "${spec.id} 做满时应为 1")
            }
    }

    @Test
    fun `进度永远夹在0到1之间_不会因为超额而溢出`() {
        // 超额完成很常见（累计 300 小时的人看 200 小时那款）。
        // 不夹的话进度条会画到控件外面去。
        val over = data(
            totalSeconds = Long.MAX_VALUE / 4, intentCounts = allIntents(Int.MAX_VALUE / 2),
            completedCount = Int.MAX_VALUE / 2, activeDays = Int.MAX_VALUE / 2,
            nightSeconds = Long.MAX_VALUE / 4, morningDays = Int.MAX_VALUE / 2,
            weekSeconds = Long.MAX_VALUE / 4,
        )
        SkinCatalog.all.forEach { spec ->
            val p = skinProgress(spec, over) ?: return@forEach
            assertTrue(p in 0f..1f, "${spec.id} 超额时进度为 $p，越界了")
        }
    }

    @Test
    fun `两档深度工作都能算进度_30 档曾经被漏掉`() {
        // unlock_deep_work_20 一直有进度，unlock_deep_work_30 没有 ——
        // 同一个计数器、同一行代码旁边，纯属疏漏。拆分换装页时补上，这条钉住它。
        val specs20 = SkinCatalog.all.filter { it.unlockKey == "unlock_deep_work_20" }
        val specs30 = SkinCatalog.all.filter { it.unlockKey == "unlock_deep_work_30" }
        assertTrue(specs20.isNotEmpty() && specs30.isNotEmpty(), "两档条件都该存在于皮肤表")

        val d = data(intentCounts = mapOf("deep_work" to 15))
        assertEquals(0.75f, skinProgress(specs20.first(), d), "15/20 应为 0.75")
        assertEquals(0.5f, skinProgress(specs30.first(), d), "15/30 应为 0.5")
    }

    @Test
    fun `进度满必定意味着条件达成_不会给出走不通的希望`() {
        // 进度条画满却仍未解锁，是最伤的一种 UI 谎言。
        // 这里验证的是「满 = 达到阈值」这一半，阈值本身与 FocusSessionManager 共用。
        val thresholds = mapOf(
            "unlock_3h" to data(totalSeconds = 3L * 3600),
            "unlock_10h" to data(totalSeconds = 10L * 3600),
            "unlock_30h" to data(totalSeconds = 30L * 3600),
            "unlock_100h" to data(totalSeconds = 100L * 3600),
            "unlock_200h" to data(totalSeconds = 200L * 3600),
            "unlock_deep_work_20" to data(intentCounts = mapOf("deep_work" to 20)),
            "unlock_deep_work_30" to data(intentCounts = mapOf("deep_work" to 30)),
            "unlock_study_15" to data(intentCounts = mapOf("study" to 15)),
            "unlock_reading_15" to data(intentCounts = mapOf("reading" to 15)),
            "unlock_coding_15" to data(intentCounts = mapOf("coding" to 15)),
            "unlock_creative_15" to data(intentCounts = mapOf("creative" to 15)),
            "unlock_meditation_15" to data(intentCounts = mapOf("meditation" to 15)),
            "unlock_sessions_50" to data(completedCount = 50),
            "unlock_night_20h" to data(nightSeconds = 20L * 3600),
            "unlock_morning_15d" to data(morningDays = 15),
            "unlock_active_7d" to data(activeDays = 7),
            "unlock_active_30d" to data(activeDays = 30),
            "unlock_35h_7d" to data(weekSeconds = 35L * 3600),
        )
        thresholds.forEach { (key, d) ->
            val spec = SkinCatalog.all.firstOrNull { it.unlockKey == key }
                ?: error("皮肤表里找不到 $key —— 条件被改名了？")
            assertEquals(1f, skinProgress(spec, d), "$key 刚好到阈值时进度应为 1")
        }
        // 覆盖面要跟得上：有进度的条件都该在上表里被验过阈值
        val withProgress = SkinCatalog.all.map { it.unlockKey }.distinct()
            .filter { it !in PROGRESSLESS_UNLOCK_KEYS }
        assertEquals(
            withProgress.toSet(), thresholds.keys,
            "有进度条的条件都要在本测试里验一次阈值",
        )
    }

    @Test
    fun `五款意图皮肤各认各的意图_不会串台`() {
        // 统一成一张 intentCounts 表之后，最容易犯的错是键写错 ——
        // 「学习 15 次」却去读 study 以外的计数，进度条会一直是 0 或者莫名其妙地满。
        // 这里逐个验证：只喂它自己的意图才涨，喂别的意图一点都不涨。
        val pairs = mapOf(
            "unlock_study_15" to "study",
            "unlock_reading_15" to "reading",
            "unlock_coding_15" to "coding",
            "unlock_creative_15" to "creative",
            "unlock_meditation_15" to "meditation",
            "unlock_deep_work_20" to "deep_work",
            "unlock_deep_work_30" to "deep_work",
        )
        pairs.forEach { (key, intentId) ->
            val spec = SkinCatalog.all.firstOrNull { it.unlockKey == key }
                ?: error("皮肤表里找不到 $key")

            // 只喂它自己的意图 → 有进度
            val own = skinProgress(spec, data(intentCounts = mapOf(intentId to 7)))
            assertTrue(own != null && own > 0f, "$key 喂 $intentId 应该有进度，实际 $own")

            // 把其余五个意图全部拉满，唯独不给它自己的 → 必须仍是 0
            val others = FocusIntents.all.map { it.id }.filter { it != intentId }
                .associateWith { 999 }
            assertEquals(
                0f, skinProgress(spec, data(intentCounts = others)),
                "$key 读的应该只有 $intentId —— 别的意图拉满也不该让它涨",
            )
        }
    }

    @Test
    fun `FocusIntents 里的每个意图都能被统计到`() {
        // 换装页是 `FocusIntents.all.associate { ... }` 遍历查询的，
        // 所以新增意图会自动有计数。这条守的是反面：
        // 有人把 skinProgress 里的意图名写成 FocusIntents 里不存在的字符串，
        // 那个条件就永远读到 0，而且没有任何报错。
        val known = FocusIntents.all.map { it.id }.toSet()
        val used = setOf("study", "reading", "coding", "creative", "meditation", "deep_work")
        assertTrue(
            used.all { it in known },
            "skinProgress 用到的意图 ${used - known} 不在 FocusIntents 里",
        )
    }

    // —— 宽屏排布 ——

    @Test
    fun `手机上的卡片宽度一点没变_仍然是96dp`() {
        // 这条是护栏：修宽屏不该顺手把手机也改了。
        // 96dp 配 FlowRow 自动换行，从 iPhone SE 到 Pro Max 都已验证过。
        listOf(
            "iPhone SE" to 320f - 48f,
            "iPhone 17 Pro Max" to 440f - 48f,
            "窄到极限" to 200f,
        ).forEach { (name, w) ->
            assertEquals(96f, skinChipWidthDp(w), "$name（内容宽 ${w}dp）的卡片必须仍是 96dp")
        }
    }

    @Test
    fun `宽屏按列数铺满_不留右侧空档`() {
        val contentW = 1032f - 48f   // iPad 13" 竖屏
        val chip = skinChipWidthDp(contentW)
        val n = WARDROBE_WIDE_COLUMNS
        val used = chip * n + SKIN_CHIP_GAP_DP * (n - 1)
        // 必须「放得下」而不是「正好等于」：卡宽是向下取整的，
        // 否则渲染时每张各自进位，六张就多出几 dp，FlowRow 会挤成五列。
        assertTrue(used <= contentW, "$n 列共 ${used}dp，超出可用的 ${contentW}dp，会被挤到下一行")
        assertTrue(
            contentW - used < n,
            "剩余 ${contentW - used}dp 太多（每列不该浪费超过 1dp）",
        )
        assertEquals(chip, floor(chip), "卡宽必须是整数 dp，实际 $chip")
        assertTrue(chip > 140f, "iPad 上卡片应明显大于手机的 96dp，实际 ${chip}dp")
    }

    @Test
    fun `阈值落在手机与iPad之间的沟里_没有设备会摇摆`() {
        // 最宽的 iPhone 内容宽约 392dp，最小的 iPad（mini 竖屏）约 696dp。
        val widestPhone = 440f - 48f
        val narrowestIpad = 744f - 48f
        assertTrue(
            widestPhone < WARDROBE_WIDE_MIN_DP,
            "最宽的手机 ${widestPhone}dp 必须低于阈值 $WARDROBE_WIDE_MIN_DP",
        )
        assertTrue(
            narrowestIpad > WARDROBE_WIDE_MIN_DP,
            "最窄的 iPad ${narrowestIpad}dp 必须高于阈值 $WARDROBE_WIDE_MIN_DP",
        )
    }

    @Test
    fun `卡片越宽_里面的立绘也越宽_不会卡在64dp`() {
        // 原来的毛病就是卡片与立绘都写死：iPad 上 9 列 96dp 的小卡，
        // 底部空掉四成半。立绘宽度必须跟着卡片走。
        val phone = skinChipWidthDp(392f)
        val pad = skinChipWidthDp(984f)
        assertTrue(skinChipArtWidthDp(pad) > skinChipArtWidthDp(phone) * 1.8f,
            "iPad 的立绘应明显更宽：手机 ${skinChipArtWidthDp(phone)}dp vs iPad ${skinChipArtWidthDp(pad)}dp")
        assertTrue(skinChipArtWidthDp(phone) > 0f && skinChipArtWidthDp(pad) > 0f)
    }

    @Test
    fun `预览图在宽屏上放大_但不会把网格挤出首屏`() {
        val phone = wardrobePreviewWidthDp(392f)
        val pad = wardrobePreviewWidthDp(984f)
        assertTrue(pad > phone, "iPad 预览应更大：$phone → $pad")

        // 「选了当场看见」要求预览与网格同屏。按 iPad 13" 竖屏 1376pt 估算：
        // 页头约 190 + 预览高 + 名字 40 + 小标题 50，之后至少还要放得下两行卡片。
        val chip = skinChipWidthDp(984f)
        val rowH = skinArtHeightFor(skinChipArtWidthDp(chip)) + 65f
        val used = 190f + skinArtHeightFor(pad) + 40f + 50f + rowH * 2
        assertTrue(used < 1376f, "首屏要放得下预览 + 两行卡片，实际需要 ${used}pt")
    }
}
