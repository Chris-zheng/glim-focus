package com.chaozheng.glim.ui.skins

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.DiaryRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.design.CatSilhouetteIcon
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.GlimSpacing
import com.chaozheng.glim.design.paperGrain
import com.chaozheng.glim.design.rememberPaperGrain
import com.chaozheng.glim.domain.FeatureFlags
import com.chaozheng.glim.model.FocusIntents
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.model.SkinSpec
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.wardrobe_back
import com.chaozheng.glim.shared.generated.resources.skin_default_badge
import com.chaozheng.glim.shared.generated.resources.skin_progress_inprogress
import com.chaozheng.glim.shared.generated.resources.skins_adult_progress
import com.chaozheng.glim.shared.generated.resources.skins_locked_until_adult
import com.chaozheng.glim.shared.generated.resources.stats_skins
import com.chaozheng.glim.shared.generated.resources.wardrobe_hint
import com.chaozheng.glim.shared.generated.resources.wardrobe_title
import androidx.compose.ui.draw.clip
import com.chaozheng.glim.domain.widget.refreshWidgetFromRepositories
import com.chaozheng.glim.util.DAY_MS
import com.chaozheng.glim.util.startOfTodayMillis
import kotlin.math.floor
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * 换装页。
 *
 * **为什么单独成页**：此前皮肤是成就页里的第 6 块（共 7 块），从页顶往下约
 * 1900pt ≈ 1.2 屏，上面压着统计三卡、专注指纹、热力图、周明细和三个分享按钮。
 * 换一次装要「首页 → 成就 → 滚 1.2 屏 → 点 → 返回」五步，
 * 而且**点完当场看不见效果** —— 成就页上只有一个边框挪了一格，
 * 真正换没换要回到首页才知道。皮肤是用户最在意的东西，却藏在统计页的腰部。
 *
 * 这一页解决的正是最后那条：**顶部常驻当前这只猫的大图，点哪款立刻变哪款**。
 * 选了马上看见，这是成就页结构上做不到的事。
 *
 * 入口没有新增控件：首页那行本来就写着「胡椒 · 缅因猫」的字变成可点
 * （`HomeScreen` 的 `onOpenWardrobe`）。点那个写着皮肤名字的东西去换皮肤，
 * 不需要教。
 *
 * 锁定的皮肤连同解锁条件也放在这里 —— 皮肤只在一个地方，成就页不再管皮肤。
 * 分散在两处等于没解决问题。
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun SkinWardrobeScreen(
    focusRepository: FocusRepository,
    skinRepository: SkinRepository,
    catRepository: CatRepository,
    diaryRepository: DiaryRepository,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val cat by catRepository.observeCat().collectAsState(initial = null)
    val owned by skinRepository.observeOwned().collectAsState(initial = emptyList())
    val ownedIds = owned.map { it.skinId }.toSet()
    val currentSkinId = cat?.currentSkinId ?: SkinIds.MAINE_COON
    val formLevel = cat?.formLevel ?: 1
    val awakened = cat?.awakened ?: false

    // 解锁进度的统计量。与成就页读的是同一批 repository 方法，
    // 口径一致才能保证「进度条满 = 一定解锁」。
    var totalSeconds by remember { mutableLongStateOf(0L) }
    var intentCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var completedCount by remember { mutableIntStateOf(0) }
    var activeDays by remember { mutableIntStateOf(0) }
    var nightSeconds by remember { mutableLongStateOf(0L) }
    var morningDays by remember { mutableIntStateOf(0) }
    var weekSeconds by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val dayStart = startOfTodayMillis()
        totalSeconds = focusRepository.totalSeconds()
        // 六个意图一次性全查。逐个硬编码 intentId 的写法已经漏过一次
        // （只查了 deep_work），遍历 FocusIntents 则加意图自动跟上。
        intentCounts = FocusIntents.all.associate { it.id to focusRepository.countCompletedByIntent(it.id) }
        completedCount = focusRepository.countCompleted()
        activeDays = focusRepository.activeDays()
        nightSeconds = focusRepository.nightSecondsSince(0L, 20, 6)
        morningDays = focusRepository.morningDaysSince(0L, 6, 9)
        weekSeconds = focusRepository.todaySeconds(dayStart - 6L * DAY_MS)
    }
    val progressData = SkinProgressData(
        totalSeconds = totalSeconds,
        intentCounts = intentCounts,
        completedCount = completedCount,
        activeDays = activeDays,
        nightSeconds = nightSeconds,
        morningDays = morningDays,
        weekSeconds = weekSeconds,
    )

    // 纸纹 + 状态栏内边距：与成就页/设置页同一套，否则这页看起来不像这个 app 的页面
    val grain = rememberPaperGrain()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .paperGrain(grain, alpha = 0.45f, dark = isSystemInDarkTheme())
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = GlimSpacing.gutter),
    ) {
        Spacer(Modifier.height(GlimSpacing.lg))
        TextButton(onClick = onBack) { Text(stringResource(Res.string.wardrobe_back)) }
        Spacer(Modifier.height(GlimSpacing.sm))
        Text(stringResource(Res.string.wardrobe_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(GlimSpacing.xs))
        Text(
            text = stringResource(Res.string.wardrobe_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )

        // —— 常驻预览：点下面任何一款，这里当场就变 ——
        // 整块套 BoxWithConstraints：卡片宽度与预览尺寸都要按**内容宽度**算，
        // 而内容宽度是父级 padding 之后才知道的。
        Spacer(Modifier.height(GlimSpacing.lg))
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val contentW = maxWidth.value
        val previewW = wardrobePreviewWidthDp(contentW)
        val chipW = skinChipWidthDp(contentW)
        Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(catDisplayImageRes(formLevel, awakened, currentSkinId)),
                contentDescription = stringResource(skinNameRes(currentSkinId)),
                modifier = Modifier
                    .width(previewW.dp)
                    .height(skinArtHeightFor(previewW).dp)
                    .clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Fit,
            )
        }
        Spacer(Modifier.height(GlimSpacing.sm))
        Text(
            text = stringResource(skinNameRes(currentSkinId)),
            style = MaterialTheme.typography.titleMedium,
            color = GlimColors.CreamOrangeDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(GlimSpacing.xl))
        Text(stringResource(Res.string.stats_skins), style = MaterialTheme.typography.titleMedium)

        // v1.0 隐藏 Pro 专属皮肤：未接 IAP 前展示为「锁定」等于给一条无法走通的路。
        // PRO_ENABLED 置为 true 后自动恢复展示。
        val visibleSkins = SkinCatalog.all.filter { FeatureFlags.PRO_ENABLED || !it.isPro }

        // 成年前皮肤一律不解锁，但必须说清楚为什么 ——
        // 只是「解锁不了」而不给理由，用户会以为是 bug 或者自己做得不够。
        val completedMinutes = cat?.completedMinutes ?: 0L
        if (!SkinCatalog.canUnlockSkins(completedMinutes)) {
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(GlimColors.CreamOrange.copy(alpha = 0.14f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    text = stringResource(Res.string.skins_locked_until_adult),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = pluralStringResource(
                        Res.plurals.skins_adult_progress,
                        (SkinCatalog.ADULT_COMPLETED_MINUTES - completedMinutes).coerceAtLeast(0L).toInt(),
                        (SkinCatalog.ADULT_COMPLETED_MINUTES - completedMinutes).coerceAtLeast(0L).toInt(),
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlimColors.CreamOrangeDark,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SKIN_CHIP_GAP_DP.dp),
            verticalArrangement = Arrangement.spacedBy(SKIN_CHIP_GAP_DP.dp),
        ) {
            visibleSkins.forEach { spec ->
                SkinChip(
                    spec = spec,
                    // 本体恒为已拥有：它是猫自己，不是解锁表里的一条记录。
                    // 此前依赖解锁表，全新安装且一次专注都没做时，
                    // 图鉴里当前正穿着的形态反而显示为「未解锁」。
                    owned = spec.isDefaultForm || spec.id in ownedIds,
                    current = spec.id == currentSkinId,
                    progress = skinProgress(spec, progressData),
                    formLevel = formLevel,
                    awakened = awakened,
                    widthDp = chipW,
                    onClick = {
                        scope.launch {
                            val c = catRepository.getOrCreate()
                            catRepository.update(c.copy(currentSkinId = spec.id))
                            // 桌面上画哪只猫也由 currentSkinId 决定。不在这里同步的话，
                            // 要等下一次专注结算 —— 换完装回到桌面，猫还是旧的。
                            refreshWidgetFromRepositories(focusRepository, catRepository, diaryRepository)
                        }
                    },
                )
            }
        }
        Spacer(Modifier.height(GlimSpacing.xxl))
        }
        }
    }
}

/**
 * 宽屏阈值（内容宽度，dp）。超过它就换成宽屏排布。
 *
 * 取 600：最宽的 iPhone 内容宽约 392dp，最小的 iPad（mini 竖屏）约 696dp ——
 * 阈值落在这条沟里，所有手机走手机排布、所有 iPad 走宽屏排布，不会有边界设备摇摆。
 */
internal const val WARDROBE_WIDE_MIN_DP = 600f

/** 宽屏下的列数。6 列在 iPad 13" 上得到约 157dp 的卡片，与手机 96dp 的疏密感接近 */
internal const val WARDROBE_WIDE_COLUMNS = 6

/** 卡片间距，与 FlowRow 的 spacedBy 一致 */
internal const val SKIN_CHIP_GAP_DP = 8f

/**
 * 卡片宽度：手机维持 96dp 原样，宽屏按列数铺满。
 *
 * 手机上**刻意不改**。96dp 配 FlowRow 自动换行，在 iPhone SE 到 Pro Max 之间
 * 都已验证过；改成按宽度计算会让 Pro Max 的卡从 96 涨到 125，
 * 那是另一件事，不该混在「修宽屏」里做。
 */
internal fun skinChipWidthDp(contentWidthDp: Float): Float =
    if (contentWidthDp < WARDROBE_WIDE_MIN_DP) {
        SKIN_CHIP_ART_WIDTH_DP + 32f  // 64 + 左右各 8dp 内边距 + 余量 = 96
    } else {
        val n = WARDROBE_WIDE_COLUMNS
        // **向下取整**。除出来的 157.33dp 在渲染时每张卡各自进位到 158，
        // 六张就多出 4dp，FlowRow 放不下第六张、挤成五列 ——
        // 实测 iPad 13" 第一版就是这样，算得出六列却只排了五列。
        floor((contentWidthDp - SKIN_CHIP_GAP_DP * (n - 1)) / n)
    }

/** 卡片里立绘的宽度：卡宽减去左右内边距 */
internal fun skinChipArtWidthDp(chipWidthDp: Float): Float = chipWidthDp - 32f

/**
 * 顶部预览图宽度；高度由 [skinArtHeightFor] 推出。
 *
 * 宽屏上放大到 220dp（iPad 13" 上约占内容宽的 22%）。
 * 不按比例无限放大：预览再大就把网格挤出首屏，而「选了当场看见」这件事
 * 需要预览和网格**同屏**才成立。
 */
internal fun wardrobePreviewWidthDp(contentWidthDp: Float): Float =
    if (contentWidthDp < WARDROBE_WIDE_MIN_DP) 150f else 220f

/** 皮肤解锁进度输入（与 FocusSessionManager.unlockRareAndLegend 共用同一批统计） */
internal data class SkinProgressData(
    val totalSeconds: Long,
    /**
     * 各意图的已完成次数，键是 [com.chaozheng.glim.model.FocusIntents] 的 id。
     *
     * 原先这里只有一个 `deepWorkCount`，而 `deep_work` 不过是六个意图之一 ——
     * `FocusSessionManager` 判定这六款皮肤用的是**同一个**
     * `countCompletedByIntent(intentId)`。两种写法并存的结果就是：
     * 深度工作那两档有进度条，另外五款（学习/阅读/编码/创作/冥想）只有一行条件，
     * 用户看不出自己离它们还有多远 —— 而这五款恰恰是最可行动的目标。
     * 统一成一张表之后，加意图不必再改这个数据类。
     */
    val intentCounts: Map<String, Int>,
    val completedCount: Int,
    val activeDays: Int,
    val nightSeconds: Long,
    val morningDays: Int,
    val weekSeconds: Long,
) {
    fun intent(id: String): Long = (intentCounts[id] ?: 0).toLong()
}

/**
 * 皮肤解锁进度（0..1），返回 null 时不显示进度条、只显示条件文案。
 * 与 FocusSessionManager 的解锁条件共用同一数据源，保证「进度满必解锁」。
 *
 * **没有覆盖的 unlockKey 见 [PROGRESSLESS_UNLOCK_KEYS]。** 新增皮肤若带来新的 key
 * 而两边都没登记，`SkinWardrobeTest` 会红 —— 否则那款皮肤会永远显示一条
 * 没有进度的条件，用户看不出自己离它还有多远。
 */
internal fun skinProgress(spec: SkinSpec, d: SkinProgressData): Float? {
    // 每个条件用同一单位的「当前值 / 目标值」，避免把天数再换算成小时。
    val pair: Pair<Long, Long> = when (spec.unlockKey) {
        "unlock_3h" -> d.totalSeconds to 3L * 3600
        "unlock_10h" -> d.totalSeconds to 10L * 3600
        "unlock_30h" -> d.totalSeconds to 30L * 3600
        "unlock_100h" -> d.totalSeconds to 100L * 3600
        "unlock_200h" -> d.totalSeconds to 200L * 3600
        "unlock_deep_work_20" -> d.intent("deep_work") to 20L
        "unlock_deep_work_30" -> d.intent("deep_work") to 30L
        "unlock_study_15" -> d.intent("study") to 15L
        "unlock_reading_15" -> d.intent("reading") to 15L
        "unlock_coding_15" -> d.intent("coding") to 15L
        "unlock_creative_15" -> d.intent("creative") to 15L
        "unlock_meditation_15" -> d.intent("meditation") to 15L
        "unlock_sessions_50" -> d.completedCount.toLong() to 50L
        "unlock_night_20h" -> d.nightSeconds to 20L * 3600
        "unlock_morning_15d" -> d.morningDays.toLong() to 15L
        "unlock_active_7d" -> d.activeDays.toLong() to 7L
        "unlock_active_30d" -> d.activeDays.toLong() to 30L
        "unlock_35h_7d" -> d.weekSeconds to 35L * 3600
        else -> return null
    }
    return (pair.first.toFloat() / pair.second.toFloat()).coerceIn(0f, 1f)
}

/** 单款皮肤：已解锁 → 缩略图 + 名称（点击换装，当前皮肤描边）；未解锁 → 猫头剪影 + 进度条/条件 */
@OptIn(ExperimentalResourceApi::class)
@Composable
internal fun SkinChip(
    spec: SkinSpec,
    owned: Boolean,
    current: Boolean,
    progress: Float?,
    /** 本体卡片按当前形态取图，故需要形态信息 */
    formLevel: Int,
    awakened: Boolean,
    /** 卡片宽度，由 [skinChipWidthDp] 按内容宽度算出 */
    widthDp: Float = SKIN_CHIP_ART_WIDTH_DP + 32f,
    onClick: () -> Unit,
) {
    val artW = skinChipArtWidthDp(widthDp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            // 定宽：保证与相邻 chip 对齐，且任何语言的标签都不会被压到换行。
            // 宽屏下这个宽度由列数反推，手机上恒为 96dp。
            .width(widthDp.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (owned) {
                    GlimColors.CreamOrange.copy(alpha = 0.30f)
                } else {
                    GlimColors.PaperDark.copy(alpha = 0.08f)
                }
            )
            .then(
                if (current) {
                    Modifier.border(2.dp, GlimColors.CreamOrangeDark, RoundedCornerShape(14.dp))
                } else {
                    Modifier
                }
            )
            .clickable(enabled = owned, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        if (owned) {
            // 缅因猫没有独立皮肤图（它的美术是分阶段成长图），
            // 直接用 skinImageRes 会得到 null，卡片就空了一块。
            // 本体按当前形态取图 —— 图鉴里它也该有张脸。
            val art = if (spec.isDefaultForm) {
                catDisplayImageRes(formLevel, awakened)
            } else {
                skinImageRes(spec.id)
            }
            art?.let { art ->
                Image(
                    painter = painterResource(art),
                    contentDescription = stringResource(skinNameRes(spec.id)),
                    modifier = Modifier
                        // 高度由立绘比例推出，不写死。原先是 64×88dp（比 0.727），
                        // 配 Crop 会把顶部 13dp 吃掉 —— 卡高的 15%，正好是耳朵。
                        // 详见 [SKIN_ART_ASPECT] 上的说明。
                        .width(artW.dp)
                        .height(skinArtHeightFor(artW).dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.height(6.dp))
            }
            Text(
                text = stringResource(skinNameRes(spec.id)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
            // 缅因猫是猫自己，不是收集来的皮肤 —— 标出来，
            // 否则用户会以为「还没长大就先解锁了一个皮肤」
            if (spec.isDefaultForm) {
                Text(
                    text = stringResource(Res.string.skin_default_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    maxLines = 1,
                )
            }
        } else {
            CatSilhouetteIcon(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.30f),
                modifier = Modifier.width(28.dp).height(24.dp),
            )
            Spacer(Modifier.height(6.dp))
            // 锁定态也报出名字：不写名字的剪影只是个谜，写了才是个目标
            Text(
                text = stringResource(skinNameRes(spec.id)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.width(44.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = GlimColors.CreamOrange,
                    trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f),
                )
                Spacer(Modifier.height(4.dp))
            }
            // 解锁条件。没有条件文案时退回旧的「进行中…」——
            // 宁可含糊，也不要显示一个与实际判定对不上的条件
            val cond = unlockConditionRes(spec)
            Text(
                text = if (cond != null) stringResource(cond) else stringResource(Res.string.skin_progress_inprogress),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

/** 图鉴卡里立绘的宽度；高度由 [skinArtHeightFor] 推出 */
internal const val SKIN_CHIP_ART_WIDTH_DP = 64f

/**
 * 明知故犯：这些解锁条件**不画进度条**，只显示条件文案。
 *
 * - `unlock_default`：缅因猫是猫自己，恒为已拥有，没有「进度」可言。
 * - `unlock_collection`：涅槃凤凰要求集齐其余全部。进度应为「已拥有数 / 应得数」，
 *   但那要把 ownedIds 传进这个纯函数。它与其余条件不同类 ——
 *   别的都是「再做多少」，它是「别的都拿到」，给个百分比反而会让人以为
 *   还差一点点就能靠专注拿到。留着不画。
 *
 * 登记在这里不是为了合理化，是为了让缺口有名字、能被测试看见：
 * 新增皮肤带来新 key 而两边都没登记，`SkinWardrobeTest` 会红。
 */
internal val PROGRESSLESS_UNLOCK_KEYS = setOf(
    "unlock_default",
    "unlock_collection",
)
