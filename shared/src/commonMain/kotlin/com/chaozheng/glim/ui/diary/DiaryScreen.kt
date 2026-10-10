package com.chaozheng.glim.ui.diary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaozheng.glim.data.DiaryRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.LetterRepository
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.cozy.CozyCard
import com.chaozheng.glim.design.cozy.WashiTape
import com.chaozheng.glim.design.readableWidth
import com.chaozheng.glim.domain.review.reviewEligible
import com.chaozheng.glim.util.maybeRequestAppReview
import com.chaozheng.glim.util.nowMillis
import com.chaozheng.glim.model.CatDiaryEntity
import com.chaozheng.glim.model.CatLetterEntity
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.diary_back
import com.chaozheng.glim.shared.generated.resources.diary_empty
import com.chaozheng.glim.shared.generated.resources.diary_share
import com.chaozheng.glim.shared.generated.resources.diary_title
import com.chaozheng.glim.shared.generated.resources.letter_title
import org.jetbrains.compose.resources.stringResource

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.design.GlimIcons
import com.chaozheng.glim.model.SkinIds
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import com.chaozheng.glim.ui.share.ShareCardRenderer
import com.chaozheng.glim.ui.share.rememberShareCardRenderer
import com.chaozheng.glim.util.playSoftTapHaptic
import com.chaozheng.glim.util.shareImage
import com.chaozheng.glim.util.shareLogged
import org.jetbrains.compose.resources.imageResource

/** 统计「用过几天」的回看窗口。与 FocusSessionManager 里同口径（一年多），
 *  目的是把「跨了几天」数准，不是历史统计。 */
private const val ACTIVE_DAYS_WINDOW_MS = 400L * 24 * 3600 * 1000

/**
 * 猫咪日记页（E-01 + E-04）：顶部显示最新"灯下信"，下方为按日期倒序的日记。
 * 支持一键渲染手账拍立得卡片分享。
 */
@Composable
fun DiaryScreen(
    diaryRepository: DiaryRepository,
    letterRepository: LetterRepository,
    focusRepository: FocusRepository,
    catRepository: CatRepository? = null,
    onBack: () -> Unit,
) {
    val entries by diaryRepository.observeAll().collectAsState(initial = emptyList())
    val letters by letterRepository.observeAll().collectAsState(initial = emptyList())
    val cat by catRepository?.observeCat()?.collectAsState(initial = null) ?: remember { mutableStateOf(null) }
    val latestLetter = letters.firstOrNull()

    // 拍立得手账分享卡渲染器
    val form = cat?.formLevel ?: 1
    val awakened = cat?.awakened ?: false
    val skinId = cat?.currentSkinId ?: SkinIds.MAINE_COON
    val shareCatImage = imageResource(catDisplayImageRes(form, awakened, skinId))
    val shareRenderer = rememberShareCardRenderer(
        catImage = shareCatImage,
        headlineStyle = MaterialTheme.typography.titleLarge,
        markStyle = MaterialTheme.typography.bodyMedium,
    )

    // 评分引导：时机判断在 domain/review/ReviewTrigger.kt，
    // 这里只负责把「用户真的用到过」的证据取出来。
    // 放在日记页而不是专注结算页：结算是仪式的收尾，弹窗会把它打断，
    // 而「不打扰」正是这个 app 卖的东西。
    // 一生只问一次，平台自己还有频次限制，见 maybeRequestAppReview。
    var completedCount by remember { mutableStateOf(0) }
    var activeDays by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        completedCount = focusRepository.countCompleted()
        activeDays = focusRepository.dailySecondsSince(nowMillis() - ACTIVE_DAYS_WINDOW_MS).size
    }
    LaunchedEffect(latestLetter?.id, completedCount, activeDays) {
        maybeRequestAppReview(
            eligible = reviewEligible(
                completedCount = completedCount,
                activeDays = activeDays,
                hasLetter = latestLetter != null,
            ),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // 日记是长文，iPad 上不限宽会让一行跨到 900pt 以上，读起来累。
            // 这一屏是根容器，没有父级来居中，靠 wrapContentWidth 自己居中
            .wrapContentWidth(Alignment.CenterHorizontally)
            .readableWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) {
                Text(stringResource(Res.string.diary_back))
            }
        }
        Text(stringResource(Res.string.diary_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(20.dp))

        if (entries.isEmpty() && latestLetter == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(Res.string.diary_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (latestLetter != null) {
                    item { LetterCard(latestLetter) }
                    item { Spacer(Modifier.height(6.dp)) }
                }
                items(entries, key = { it.id }) { entry ->
                    DiaryEntryCard(
                        entry = entry,
                        onShare = {
                            playSoftTapHaptic()
                            shareLogged("diary_entry") {
                                val cardBitmap = shareRenderer.render(
                                    headline = entry.sentence,
                                    footnote = entry.date,
                                )
                                shareImage(cardBitmap, entry.sentence)
                            }
                        },
                    )
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

/** 灯下信卡片（E-04）：本周来信，猫的视角周报 */
@Composable
private fun LetterCard(letter: CatLetterEntity) {
    CozyCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        backgroundColor = GlimColors.CardWarm,
        borderColor = GlimColors.CreamOrange.copy(alpha = 0.40f),
        elevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.letter_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                    color = GlimColors.CreamOrangeDark,
                )
                WashiTape(
                    width = 44.dp,
                    height = 11.dp,
                    color = GlimColors.WashiOrange,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = letter.weekStart,
                style = MaterialTheme.typography.labelSmall,
                color = GlimColors.InkMuted,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = letter.content,
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 26.sp,
                    letterSpacing = 0.4.sp,
                ),
                color = GlimColors.Ink,
            )
        }
    }
}

@Composable
private fun DiaryEntryCard(
    entry: CatDiaryEntity,
    onShare: () -> Unit,
) {
    CozyCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        elevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = entry.date,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                    color = GlimColors.InkMuted,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WashiTape(
                        width = 36.dp,
                        height = 9.dp,
                        color = GlimColors.WashiGreen,
                    )
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(24.dp),
                    ) {
                        Icon(
                            imageVector = GlimIcons.Share,
                            contentDescription = stringResource(Res.string.diary_share),
                            tint = GlimColors.InkMuted,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = entry.sentence,
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 26.sp,
                    letterSpacing = 0.3.sp,
                ),
                color = GlimColors.Ink,
            )
        }
    }
}
