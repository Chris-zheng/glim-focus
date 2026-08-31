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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.DiaryRepository
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.model.CatDiaryEntity
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.diary_back
import com.chaozheng.glim.shared.generated.resources.diary_empty
import com.chaozheng.glim.shared.generated.resources.diary_title
import org.jetbrains.compose.resources.stringResource

/**
 * 猫咪日记页（E-01）：猫的视角第一人称，按日期倒序。
 * 每完成一次专注/中断/未完成，结算后生成一条；纯本地。
 */
@Composable
fun DiaryScreen(
    diaryRepository: DiaryRepository,
    onBack: () -> Unit,
) {
    val entries by diaryRepository.observeAll().collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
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

        if (entries.isEmpty()) {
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
                items(entries, key = { it.id }) { entry ->
                    DiaryEntryCard(entry)
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun DiaryEntryCard(entry: CatDiaryEntity) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(GlimColors.PaperLight.copy(alpha = 0.5f))
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            text = entry.date,
            style = MaterialTheme.typography.labelSmall,
            color = GlimColors.InkSub,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = entry.sentence,
            style = MaterialTheme.typography.bodyLarge,
            color = GlimColors.Ink,
        )
    }
}
